package com.example.service

import android.content.Context
import android.os.StatFs
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.catalog.HadithCatalog
import com.example.data.catalog.QuranCatalog
import com.example.data.catalog.RiwayaCatalog
import com.example.data.local.DownloadItemEntity
import com.example.data.local.HadithCollectionMetaEntity
import com.example.data.local.HadithEntryEntity
import com.example.data.local.RafiqDatabase
import com.example.data.local.RiwayaAyahEntity
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.AlQuranCloudClient
import com.example.data.remote.PodcastRssParser
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

/**
 * Unified WorkManager download engine supporting:
 *  - SURAH_TEXT: single surah Hafs + Tafsir from Al-Quran Cloud
 *  - SURAH_AUDIO: MP3 with HTTP Range resume & local SHA-256 hash
 *  - FULL_QURAN_TAFSIR: complete 6,236-ayah Tafsir (ar.muyassar or ar.jalalayn)
 *  - RIWAYA_PACK: complete 6,236-ayah Riwaya corpus (qaloon, shuba, doori, soosi, bazzi, qumbul)
 *  - HADITH_PACK: complete Hadith collection JSON (AR + optional FR/EN) from fawazahmed0/hadith-api
 *
 * Writes large JSON corpora to Room in 500-row batches to avoid OOM on 4 GB RAM devices.
 * NOTE: SHA-256 hashes computed locally prove file completeness/integrity on disk,
 * NOT cryptographic authenticity unless compared against an official publisher hash.
 */
class DownloadWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    private val db = RafiqDatabase.getInstance(appContext)
    private val httpClient = com.example.data.remote.AppHttpClients.newBuilder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followSslRedirects(false)
        .addNetworkInterceptor { chain ->
            val req = chain.request()
            PodcastRssParser.validateHttpsAudioOrFeedUrl(req.url.toString()).getOrThrow()
            chain.proceed(req)
        }
        .build()

    private var currentLang: AppLanguage = AppLanguage.AR

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        currentLang = runCatching {
            UserPreferencesRepository(applicationContext).settingsFlow.first().language
        }.getOrDefault(AppLanguage.AR)
        val downloadId = inputData.getString(KEY_DOWNLOAD_ID) ?: return@withContext Result.failure()
        val existing = db.downloadDao().getDownload(downloadId) ?: return@withContext Result.failure()

        try {
            db.downloadDao().upsertDownload(
                existing.copy(status = "DOWNLOADING", errorMessage = null, updatedAt = System.currentTimeMillis())
            )

            when (existing.contentType) {
                "SURAH_TEXT" -> handleSurahText(existing)
                "SURAH_AUDIO" -> handleSurahAudio(existing)
                "FULL_QURAN_TAFSIR" -> handleFullTafsir(existing)
                "RIWAYA_PACK" -> handleRiwayaPack(existing)
                "HADITH_PACK" -> handleHadithPack(existing)
                else -> {
                    markFailed(
                        existing,
                        pickLang(
                            currentLang,
                            "نوع المحتوى غير مدعوم.",
                            "Type de contenu non pris en charge : ${existing.contentType}",
                            "Unsupported content type: ${existing.contentType}",
                            "Tipo de contenido no compatible: ${existing.contentType}",
                        )
                    )
                    Result.failure()
                }
            }
        } catch (e: Exception) {
            markFailed(
                existing,
                e.localizedMessage ?: pickLang(
                    currentLang,
                    "حدث خطأ أثناء التنزيل.",
                    "Erreur de téléchargement",
                    "Download error",
                    "Error de descarga",
                )
            )
            Result.failure()
        }
    }

    private suspend fun handleSurahText(existing: DownloadItemEntity): Result {
        val surahNum = existing.surahNumber ?: return Result.failure()
        val api = AlQuranCloudClient(httpClient)
        return api.fetchFullSurah(surahNum).fold(
            onSuccess = { ayahs ->
                db.quranDao().upsertAyahs(ayahs)
                db.quranDao().setSurahCached(surahNum, true)
                val approxBytes = ayahs.sumOf {
                    (it.textUthmani.length + it.translationFr.length + it.translationEn.length + it.tafsirMuyassar.length).toLong()
                } * 2L
                val digest = sha256(ayahs.joinToString("") { it.textUthmani }.toByteArray())
                db.downloadDao().upsertDownload(
                    existing.copy(
                        status = "COMPLETED",
                        downloadedBytes = approxBytes,
                        estimatedBytes = approxBytes,
                        progress = 100,
                        sha256 = digest,
                        verified = true,
                        localPath = "room://surah/$surahNum",
                        updatedAt = System.currentTimeMillis()
                    )
                )
                Result.success()
            },
            onFailure = { err ->
                markFailed(
                    existing,
                    err.localizedMessage ?: pickLang(
                        currentLang,
                        "تعذّر تحميل نص السورة.",
                        "Échec du texte",
                        "Failed to load surah text",
                        "Error al descargar el texto",
                    )
                )
                Result.failure()
            }
        )
    }

    private suspend fun handleSurahAudio(existing: DownloadItemEntity): Result {
        if (PodcastRssParser.validateHttpsAudioOrFeedUrl(existing.url).isFailure) {
            markFailed(
                existing,
                pickLang(
                    currentLang,
                    "رابط الصوت غير آمن (يتطلب اتصالاً مشفّراً).",
                    "URL audio non sécurisée (HTTPS requis)",
                    "Insecure audio URL (HTTPS required)",
                    "URL de audio no segura (se requiere HTTPS)",
                )
            )
            return Result.failure()
        }
        val reciterId = existing.reciterId ?: "ar.alafasy"
        val surahNum = existing.surahNumber ?: return Result.failure()
        val audioDir = File(applicationContext.filesDir, "audio").apply { mkdirs() }
        if (!hasFreeSpace(audioDir, existing.estimatedBytes)) {
            markFailed(
                existing,
                pickLang(
                    currentLang,
                    "المساحة التخزينية غير كافية لتنزيل هذه السورة الصوتية.",
                    "Espace de stockage insuffisant pour télécharger cette sourate audio.",
                    "Insufficient storage space to download this audio surah.",
                    "Espacio insuficiente para descargar este audio.",
                )
            )
            return Result.failure()
        }
        val destFile = File(audioDir, "${reciterId}_$surahNum.mp3")
        val tempFile = File(audioDir, "${reciterId}_$surahNum.mp3.part")

        val reqBuilder = Request.Builder().url(existing.url).get()
        val existingPartBytes = if (tempFile.exists() && tempFile.length() > 0L) tempFile.length() else 0L
        if (existingPartBytes > 0L) reqBuilder.header("Range", "bytes=$existingPartBytes-")

        httpClient.newCall(reqBuilder.build()).execute().use { resp ->
            if (!resp.isSuccessful && resp.code != 206) {
                markFailed(
                    existing,
                    pickLang(
                        currentLang,
                        "خطأ من الخادم (${resp.code})",
                        "HTTP ${resp.code}",
                        "HTTP ${resp.code}",
                        "HTTP ${resp.code}",
                    )
                )
                return Result.failure()
            }
            val body = resp.body ?: run {
                markFailed(
                    existing,
                    pickLang(
                        currentLang,
                        "استجابة صوتية فارغة.",
                        "Réponse audio vide",
                        "Empty audio response",
                        "Respuesta de audio vacía",
                    )
                )
                return Result.failure()
            }
            val contentRange = resp.header("Content-Range").orEmpty()
            val rangeMatchesOffset = existingPartBytes > 0L &&
                resp.code == 206 &&
                contentRange.startsWith("bytes $existingPartBytes-")
            val isResuming = rangeMatchesOffset
            val startOffset = if (isResuming) existingPartBytes else 0L
            val total = if (body.contentLength() > 0) startOffset + body.contentLength() else existing.estimatedBytes
            var copied = startOffset
            var lastReportedPct = -1

            body.byteStream().use { input ->
                FileOutputStream(tempFile, isResuming).use { output ->
                    val buf = ByteArray(16 * 1024)
                    var read: Int
                    while (input.read(buf).also { read = it } != -1) {
                        if (isStopped) {
                            db.downloadDao().upsertDownload(
                                existing.copy(
                                    status = "PAUSED",
                                    downloadedBytes = copied,
                                    estimatedBytes = total,
                                    progress = ((copied * 100L) / total.coerceAtLeast(1L)).toInt().coerceIn(0, 99),
                                    updatedAt = System.currentTimeMillis()
                                )
                            )
                            return Result.retry()
                        }
                        output.write(buf, 0, read)
                        copied += read
                        val pct = ((copied * 100L) / total.coerceAtLeast(1L)).toInt().coerceIn(0, 99)
                        if (pct != lastReportedPct && pct % 4 == 0) {
                            lastReportedPct = pct
                            db.downloadDao().upsertDownload(
                                existing.copy(
                                    status = "DOWNLOADING",
                                    downloadedBytes = copied,
                                    estimatedBytes = total,
                                    progress = pct,
                                    updatedAt = System.currentTimeMillis()
                                )
                            )
                        }
                    }
                }
            }

            if (!tempFile.renameTo(destFile)) {
                tempFile.copyTo(destFile, overwrite = true)
                tempFile.delete()
            }
            val hash = sha256File(destFile)
            db.downloadDao().upsertDownload(
                existing.copy(
                    status = "COMPLETED",
                    downloadedBytes = destFile.length(),
                    estimatedBytes = destFile.length(),
                    progress = 100,
                    localPath = destFile.absolutePath,
                    sha256 = hash,
                    verified = destFile.exists() && destFile.length() == copied,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
        return Result.success()
    }

    private suspend fun handleFullTafsir(existing: DownloadItemEntity): Result {
        val editionId = existing.url.substringAfterLast("/").ifBlank { "ar.muyassar" }
        val url = "https://api.alquran.cloud/v1/quran/$editionId"
        val raw = downloadToString(url, existing) ?: return Result.failure()
        val root = JSONObject(raw)
        val surahs = root.getJSONObject("data").getJSONArray("surahs")
        var totalUpdated = 0

        for (i in 0 until surahs.length()) {
            if (isStopped) {
                db.downloadDao().upsertDownload(existing.copy(status = "PAUSED", updatedAt = System.currentTimeMillis()))
                return Result.retry()
            }
            val sObj = surahs.getJSONObject(i)
            val sn = sObj.getInt("number")
            val ayahsArr = sObj.getJSONArray("ayahs")
            val existingRows = db.quranDao().getAyahsForSurah(sn).associateBy { it.ayahNumber }
            val updatedRows = ArrayList<com.example.data.local.AyahEntity>(ayahsArr.length())
            for (j in 0 until ayahsArr.length()) {
                val aObj = ayahsArr.getJSONObject(j)
                val an = aObj.getInt("numberInSurah")
                val tafsirText = aObj.optString("text").trim()
                val prev = existingRows[an] ?: continue
                updatedRows.add(
                    if (editionId == "ar.jalalayn") prev.copy(tafsirJalalayn = tafsirText)
                    else prev.copy(tafsirMuyassar = tafsirText)
                )
            }
            if (updatedRows.isNotEmpty()) {
                db.quranDao().upsertAyahs(updatedRows)
                totalUpdated += updatedRows.size
            }
            val pct = (((i + 1) * 100) / surahs.length()).coerceIn(1, 99)
            if (i % 6 == 0 || i == surahs.length() - 1) {
                db.downloadDao().upsertDownload(
                    existing.copy(
                        status = "DOWNLOADING",
                        progress = pct,
                        downloadedBytes = raw.length.toLong() * pct / 100L,
                        estimatedBytes = raw.length.toLong(),
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
        }

        val hash = sha256(raw.toByteArray(Charsets.UTF_8))
        db.downloadDao().upsertDownload(
            existing.copy(
                status = "COMPLETED",
                progress = 100,
                downloadedBytes = raw.length.toLong(),
                estimatedBytes = raw.length.toLong(),
                sha256 = hash,
                verified = totalUpdated == QuranCatalog.TOTAL_AYAHS,
                localPath = "room://tafsir/$editionId",
                updatedAt = System.currentTimeMillis()
            )
        )
        return Result.success()
    }

    private suspend fun handleRiwayaPack(existing: DownloadItemEntity): Result {
        val riwayaId = existing.id.removePrefix("riwaya_")
        val info = RiwayaCatalog.byId(riwayaId)
        val url = info.downloadUrl ?: run {
            markFailed(
                existing,
                pickLang(
                    currentLang,
                    "رابط تنزيل الرواية غير متاح حالياً.",
                    "URL de téléchargement absente pour $riwayaId",
                    "Download URL unavailable for $riwayaId",
                    "URL de descarga no disponible para $riwayaId",
                )
            )
            return Result.failure()
        }
        val raw = downloadToString(url, existing) ?: return Result.failure()
        val arr = JSONObject(raw).getJSONArray("quran")
        val batch = ArrayList<RiwayaAyahEntity>(BATCH_SIZE)
        var inserted = 0
        for (i in 0 until arr.length()) {
            if (isStopped) {
                db.downloadDao().upsertDownload(existing.copy(status = "PAUSED", updatedAt = System.currentTimeMillis()))
                return Result.retry()
            }
            val o = arr.getJSONObject(i)
            batch.add(
                RiwayaAyahEntity(
                    riwayaId = riwayaId,
                    surahNumber = o.getInt("chapter"),
                    ayahNumber = o.getInt("verse"),
                    globalNumber = i + 1,
                    textArabic = o.getString("text").trim(),
                    source = info.source,
                    edition = info.edition,
                )
            )
            if (batch.size >= BATCH_SIZE) {
                db.riwayaDao().upsertAll(batch)
                inserted += batch.size
                batch.clear()
                val pct = ((inserted * 100) / arr.length().coerceAtLeast(1)).coerceIn(1, 99)
                db.downloadDao().upsertDownload(existing.copy(status = "DOWNLOADING", progress = pct, updatedAt = System.currentTimeMillis()))
            }
        }
        if (batch.isNotEmpty()) {
            db.riwayaDao().upsertAll(batch)
            inserted += batch.size
            batch.clear()
        }
        val hash = sha256(raw.toByteArray(Charsets.UTF_8))
        db.downloadDao().upsertDownload(
            existing.copy(
                status = "COMPLETED",
                progress = 100,
                downloadedBytes = raw.length.toLong(),
                estimatedBytes = raw.length.toLong(),
                sha256 = hash,
                verified = inserted == QuranCatalog.TOTAL_AYAHS,
                localPath = "room://riwaya/$riwayaId",
                updatedAt = System.currentTimeMillis()
            )
        )
        return Result.success()
    }

    private suspend fun handleHadithPack(existing: DownloadItemEntity): Result {
        val collectionId = existing.id.removePrefix("hadith_")
        val info = HadithCatalog.byId(collectionId) ?: run {
            markFailed(
                existing,
                pickLang(
                    currentLang,
                    "المجموعة غير معروفة.",
                    "Collection inconnue : $collectionId",
                    "Unknown collection: $collectionId",
                    "Colección desconocida: $collectionId",
                )
            )
            return Result.failure()
        }
        if (info.availability != "FULL_DOWNLOADABLE") {
            markFailed(
                existing,
                pickLang(
                    currentLang,
                    "المصدر المفتوح الكامل غير متاح لـ ${info.titleAr}.",
                    "Source ouverte intégrale non disponible pour ${info.titleLatin}.",
                    "Full open source unavailable for ${info.titleLatin}.",
                    "Fuente abierta completa no disponible para ${info.titleLatin}.",
                )
            )
            return Result.failure()
        }

        val includeTranslations = existing.language.contains("fr") || existing.language.contains("en")
        val langsToFetch = info.availableLanguages.filter { lang ->
            lang == "ar" || includeTranslations
        }

        var totalBytes = 0L
        var arCount = 0
        var frCount = 0
        var enCount = 0
        val completedLangs = mutableListOf<String>()
        val combinedDigest = MessageDigest.getInstance("SHA-256")

        langsToFetch.forEachIndexed { langIdx, lang ->
            if (isStopped) {
                db.downloadDao().upsertDownload(existing.copy(status = "PAUSED", updatedAt = System.currentTimeMillis()))
                return Result.retry()
            }
            val url = info.editionUrl(lang) ?: return@forEachIndexed
            val raw = downloadToString(url, existing) ?: return Result.failure()
            val bytes = raw.toByteArray(Charsets.UTF_8)
            totalBytes += bytes.size
            combinedDigest.update(bytes)

            val root = JSONObject(raw)
            val sectionsObj = root.optJSONObject("metadata")?.optJSONObject("section")
            val detailsObj = root.optJSONObject("metadata")?.optJSONObject("section_detail")
            val sectionRanges = buildSectionRanges(sectionsObj, detailsObj)

            val arr = root.getJSONArray("hadiths")
            val batch = ArrayList<HadithEntryEntity>(BATCH_SIZE)
            var count = 0
            for (i in 0 until arr.length()) {
                if (isStopped) {
                    db.downloadDao().upsertDownload(existing.copy(status = "PAUSED", updatedAt = System.currentTimeMillis()))
                    return Result.retry()
                }
                val h = arr.getJSONObject(i)
                val hNum = h.optInt("hadithnumber", i + 1)
                val arNum = h.optInt("arabicnumber", hNum)
                val text = h.optString("text").trim()
                if (text.isBlank()) continue
                val gradesArr = h.optJSONArray("grades")
                val grade = if (gradesArr != null && gradesArr.length() > 0) {
                    gradesArr.optJSONObject(0)?.optString("grade").orEmpty()
                } else ""
                val bookName = sectionForHadith(hNum, sectionRanges)

                batch.add(
                    HadithEntryEntity(
                        collectionId = collectionId,
                        language = lang,
                        hadithNumber = hNum,
                        arabicNumber = arNum,
                        bookName = bookName,
                        text = text,
                        grading = grade,
                        source = info.source,
                    )
                )
                count++
                if (batch.size >= BATCH_SIZE) {
                    db.hadithDao().upsertHadiths(batch)
                    batch.clear()
                }
            }
            if (batch.isNotEmpty()) {
                db.hadithDao().upsertHadiths(batch)
                batch.clear()
            }

            when (lang) {
                "ar" -> arCount = count
                "fr" -> frCount = count
                "en" -> enCount = count
            }
            completedLangs.add(lang)
            val pct = (((langIdx + 1) * 100) / langsToFetch.size).coerceIn(1, 99)
            db.downloadDao().upsertDownload(
                existing.copy(
                    status = "DOWNLOADING",
                    progress = pct,
                    downloadedBytes = totalBytes,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }

        val hash = combinedDigest.digest().joinToString("") { "%02x".format(it) }
        db.hadithDao().upsertMeta(
            HadithCollectionMetaEntity(
                collectionId = collectionId,
                titleAr = info.titleAr,
                titleLatin = info.titleLatin,
                downloadedLanguages = completedLangs.joinToString(","),
                totalArabicCount = arCount,
                totalFrCount = frCount,
                totalEnCount = enCount,
                sizeBytes = totalBytes,
                sha256 = hash,
                isComplete = arCount > 0,
                source = info.source,
                updatedAt = System.currentTimeMillis(),
            )
        )
        db.downloadDao().upsertDownload(
            existing.copy(
                status = "COMPLETED",
                progress = 100,
                downloadedBytes = totalBytes,
                estimatedBytes = totalBytes,
                sha256 = hash,
                verified = arCount > 0,
                localPath = "room://hadith/$collectionId",
                subtitle = "$arCount hadiths AR" + (if (frCount > 0) " · $frCount FR" else "") + (if (enCount > 0) " · $enCount EN" else ""),
                updatedAt = System.currentTimeMillis()
            )
        )
        return Result.success()
    }

    private suspend fun downloadToString(url: String, existing: DownloadItemEntity): String? {
        if (PodcastRssParser.validateHttpsAudioOrFeedUrl(url).isFailure) {
            markFailed(
                existing,
                pickLang(
                    currentLang,
                    "الرابط غير آمن (يتطلب اتصالاً مشفّراً).",
                    "URL non sécurisée (HTTPS requis)",
                    "Insecure URL (HTTPS required)",
                    "URL no segura (se requiere HTTPS)",
                )
            )
            return null
        }
        if (!hasFreeSpace(applicationContext.filesDir, existing.estimatedBytes.coerceAtLeast(4L * 1024L * 1024L))) {
            markFailed(
                existing,
                pickLang(
                    currentLang,
                    "المساحة التخزينية الداخلية غير كافية.",
                    "Espace de stockage interne insuffisant.",
                    "Insufficient internal storage space.",
                    "Espacio de almacenamiento interno insuficiente.",
                )
            )
            return null
        }
        val req = Request.Builder().url(url).get().build()
        httpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                markFailed(
                    existing,
                    pickLang(
                        currentLang,
                        "خطأ من الخادم (${resp.code})",
                        "HTTP ${resp.code} ($url)",
                        "HTTP ${resp.code} ($url)",
                        "HTTP ${resp.code} ($url)",
                    )
                )
                return null
            }
            val body = resp.body ?: return null
            val out = ByteArrayOutputStream()
            body.byteStream().use { input ->
                val buf = ByteArray(16 * 1024)
                var total = 0L
                var read: Int
                while (input.read(buf).also { read = it } != -1) {
                    total += read
                    if (total > MAX_JSON_DOWNLOAD_BYTES) {
                        val maxMb = MAX_JSON_DOWNLOAD_BYTES / (1024 * 1024)
                        markFailed(
                            existing,
                            pickLang(
                                currentLang,
                                "حجم الملف يتجاوز حدّ الذاكرة المسموح ($maxMb ميجابايت).",
                                "Réponse JSON supérieure à la limite mémoire ($maxMb Mo)",
                                "JSON response exceeds memory limit ($maxMb MB)",
                                "La respuesta JSON supera el límite de memoria ($maxMb MB)",
                            )
                        )
                        return null
                    }
                    out.write(buf, 0, read)
                }
            }
            return out.toString(Charsets.UTF_8.name())
        }
    }

    private fun hasFreeSpace(dir: File, requiredBytes: Long): Boolean = runCatching {
        val stat = StatFs(dir.absolutePath)
        stat.availableBytes >= requiredBytes + STORAGE_SAFETY_HEADROOM_BYTES
    }.getOrDefault(true)

    private data class SectionRange(val first: Int, val last: Int, val title: String)

    private fun buildSectionRanges(sections: JSONObject?, details: JSONObject?): List<SectionRange> {
        if (sections == null || details == null) return emptyList()
        val list = mutableListOf<SectionRange>()
        val keys = details.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val d = details.optJSONObject(k) ?: continue
            val first = d.optInt("hadithnumber_first", -1)
            val last = d.optInt("hadithnumber_last", -1)
            val title = sections.optString(k, "").trim()
            if (first > 0 && last >= first && title.isNotBlank()) {
                list.add(SectionRange(first, last, title))
            }
        }
        return list.sortedBy { it.first }
    }

    private fun sectionForHadith(number: Int, ranges: List<SectionRange>): String =
        ranges.firstOrNull { number in it.first..it.last }?.title.orEmpty()

    private suspend fun markFailed(existing: DownloadItemEntity, msg: String) {
        db.downloadDao().upsertDownload(
            existing.copy(status = "FAILED", errorMessage = msg, updatedAt = System.currentTimeMillis())
        )
    }

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    private fun sha256File(file: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { fis ->
            val buf = ByteArray(16 * 1024)
            var r: Int
            while (fis.read(buf).also { r = it } != -1) md.update(buf, 0, r)
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    companion object {
        const val KEY_DOWNLOAD_ID = "download_id"
        private const val BATCH_SIZE = 500
        private const val MAX_JSON_DOWNLOAD_BYTES = 45L * 1024L * 1024L
        private const val STORAGE_SAFETY_HEADROOM_BYTES = 16L * 1024L * 1024L

        fun enqueue(context: Context, downloadId: String, wifiOnly: Boolean) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED)
                .build()
            val req = OneTimeWorkRequestBuilder<DownloadWorker>()
                .setConstraints(constraints)
                .setInputData(Data.Builder().putString(KEY_DOWNLOAD_ID, downloadId).build())
                .addTag("rafiq_download_$downloadId")
                .build()
            WorkManager.getInstance(context)
                .enqueueUniqueWork("dl_$downloadId", ExistingWorkPolicy.KEEP, req)
        }

        fun cancel(context: Context, downloadId: String) {
            WorkManager.getInstance(context).cancelUniqueWork("dl_$downloadId")
        }
    }
}
