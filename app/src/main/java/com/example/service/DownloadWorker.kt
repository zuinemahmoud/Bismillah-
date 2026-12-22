package com.example.service

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.local.DownloadItemEntity
import com.example.data.local.RafiqDatabase
import com.example.data.remote.AlQuranCloudClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

/**
 * WorkManager worker for real offline downloads (Quran Surah audio MP3s & full Surah text/Tafsir packages)
 * with progress tracking, SHA-256 integrity hashing, duplicate prevention, and Wi-Fi-only constraints.
 */
class DownloadWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    private val db = RafiqDatabase.getInstance(appContext)
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val downloadId = inputData.getString(KEY_DOWNLOAD_ID) ?: return@withContext Result.failure()
        val existing = db.downloadDao().getDownload(downloadId) ?: return@withContext Result.failure()

        try {
            db.downloadDao().upsertDownload(
                existing.copy(status = "DOWNLOADING", errorMessage = null, updatedAt = System.currentTimeMillis())
            )

            when (existing.contentType) {
                "SURAH_TEXT" -> {
                    val surahNum = existing.surahNumber ?: return@withContext Result.failure()
                    val api = AlQuranCloudClient(httpClient)
                    val fetched = api.fetchFullSurah(surahNum)
                    fetched.fold(
                        onSuccess = { ayahs ->
                            db.quranDao().upsertAyahs(ayahs)
                            db.quranDao().setSurahCached(surahNum, true)
                            val approxBytes = ayahs.sumOf { (it.textUthmani.length + it.translationFr.length + it.translationEn.length + it.tafsirMuyassar.length).toLong() } * 2L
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
                            markFailed(existing, err.localizedMessage ?: "Text download failed")
                            Result.failure()
                        }
                    )
                }

                "SURAH_AUDIO" -> {
                    val reciterId = existing.reciterId ?: "ar.alafasy"
                    val surahNum = existing.surahNumber ?: return@withContext Result.failure()
                    val audioDir = File(applicationContext.filesDir, "audio").apply { mkdirs() }
                    val destFile = File(audioDir, "${reciterId}_$surahNum.mp3")
                    val tempFile = File(audioDir, "${reciterId}_$surahNum.mp3.part")

                    val reqBuilder = Request.Builder().url(existing.url).get()
                    val existingPartBytes = if (tempFile.exists() && tempFile.length() > 0L) tempFile.length() else 0L
                    if (existingPartBytes > 0L) {
                        reqBuilder.header("Range", "bytes=$existingPartBytes-")
                    }
                    httpClient.newCall(reqBuilder.build()).execute().use { resp ->
                        if (!resp.isSuccessful && resp.code != 206) {
                            markFailed(existing, "HTTP ${resp.code}")
                            return@withContext Result.failure()
                        }
                        val body = resp.body ?: run {
                            markFailed(existing, "Empty audio body")
                            return@withContext Result.failure()
                        }
                        val isResuming = resp.code == 206 && existingPartBytes > 0L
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
                                        // Preserve .part file for HTTP Range resume
                                        db.downloadDao().upsertDownload(
                                            existing.copy(
                                                status = "PAUSED",
                                                downloadedBytes = copied,
                                                estimatedBytes = total,
                                                progress = ((copied * 100L) / total.coerceAtLeast(1L)).toInt().coerceIn(0, 99),
                                                updatedAt = System.currentTimeMillis()
                                            )
                                        )
                                        return@withContext Result.retry()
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
                        // Compute final SHA-256 over the full assembled file (works accurately even after resume)
                        val md = MessageDigest.getInstance("SHA-256")
                        destFile.inputStream().buffered().use { fis ->
                            val buf = ByteArray(16 * 1024)
                            var r: Int
                            while (fis.read(buf).also { r = it } != -1) md.update(buf, 0, r)
                        }
                        val hash = md.digest().joinToString("") { "%02x".format(it) }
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
                    Result.success()
                }

                else -> {
                    markFailed(existing, "Unsupported content type")
                    Result.failure()
                }
            }
        } catch (e: Exception) {
            markFailed(existing, e.localizedMessage ?: "Download error")
            Result.failure()
        }
    }

    private suspend fun markFailed(existing: DownloadItemEntity, msg: String) {
        db.downloadDao().upsertDownload(
            existing.copy(
                status = "FAILED",
                errorMessage = msg,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    companion object {
        const val KEY_DOWNLOAD_ID = "download_id"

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
