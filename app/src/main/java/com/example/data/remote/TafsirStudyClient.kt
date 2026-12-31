package com.example.data.remote

import com.example.data.local.TafsirCacheEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

data class TafsirEditionInfo(
    val id: String,
    val nameAr: String,
    val nameFr: String,
    val author: String,
    val language: String, // "ar" or "en"
    val cdnSlug: String, // spa5k/tafsir_api slug on jsDelivr
    val alQuranCloudEdition: String? = null,
    val licenseNote: String,
) {
    fun localizedName(lang: com.example.i18n.AppLanguage): String = when (lang) {
        com.example.i18n.AppLanguage.AR -> nameAr
        else -> nameFr
    }

    fun localizedAuthor(lang: com.example.i18n.AppLanguage): String = when (lang) {
        com.example.i18n.AppLanguage.AR -> when (id) {
            "ar_muyassar" -> "مجمع الملك فهد لطباعة المصحف الشريف"
            "ar_jalalayn" -> "جلال الدين المحلي وجلال الدين السيوطي"
            "ar_ibn_kathir" -> "الحافظ إسماعيل بن كثير"
            "en_ibn_kathir" -> "ابن كثير (النسخة الإنجليزية المختصرة)"
            "ar_sadi" -> "الشيخ عبد الرحمن بن ناصر السعدي"
            "ar_qurtubi" -> "الإمام محمد بن أحمد القرطبي"
            "ar_tabari" -> "الإمام محمد بن جرير الطبري"
            else -> "تفسير معتمد"
        }
        else -> author
    }

    fun localizedLicense(lang: com.example.i18n.AppLanguage): String = when (lang) {
        com.example.i18n.AppLanguage.AR -> "مرجع علمي موثق مع حفظ النسبة للمؤلف"
        com.example.i18n.AppLanguage.EN -> "Classical scholarly reference with attribution"
        com.example.i18n.AppLanguage.ES -> "Referencia clásica con atribución"
        com.example.i18n.AppLanguage.FR -> licenseNote
    }
}

/**
 * Fetches authentic scholarly Tafsir commentaries ON DEMAND (zero API key required)
 * using official public endpoints (Al-Quran Cloud REST API + spa5k/tafsir_api CDN).
 * Strips HTML tags safely and preserves scholar/source/license metadata.
 */
class TafsirStudyClient(
    private val httpClient: OkHttpClient = AppHttpClients.newBuilder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()
) {
    suspend fun fetchTafsirForAyah(
        surahNumber: Int,
        ayahNumber: Int,
        edition: TafsirEditionInfo,
    ): Result<TafsirCacheEntity> = withContext(Dispatchers.IO) {
        if (surahNumber !in 1..114 || ayahNumber < 1) {
            return@withContext Result.failure(IllegalArgumentException("Référence invalide : $surahNumber:$ayahNumber"))
        }

        // 1. Primary: Al-Quran Cloud REST API when available for the edition (very reliable & fast)
        if (edition.alQuranCloudEdition != null) {
            val apiUrl = "https://api.alquran.cloud/v1/ayah/$surahNumber:$ayahNumber/${edition.alQuranCloudEdition}"
            val apiResult = fetchAlQuranCloudText(apiUrl)
            if (apiResult != null && apiResult.isNotBlank()) {
                return@withContext Result.success(
                    TafsirCacheEntity(
                        surahNumber = surahNumber,
                        ayahNumber = ayahNumber,
                        tafsirId = edition.id,
                        tafsirName = "${edition.nameAr} — ${edition.nameFr}",
                        author = edition.author,
                        language = edition.language,
                        text = stripHtmlSafely(apiResult),
                        source = "Al-Quran Cloud (${edition.alQuranCloudEdition})",
                        license = edition.licenseNote,
                        referenceLabel = "${edition.nameFr} · Coran $surahNumber:$ayahNumber",
                    )
                )
            }
        }

        // 2. Secondary / Full classical editions: spa5k/tafsir_api via jsDelivr HTTPS CDN
        val cdnUrl = "https://cdn.jsdelivr.net/gh/spa5k/tafsir_api@main/tafsir/${edition.cdnSlug}/$surahNumber/$ayahNumber.json"
        try {
            val req = Request.Builder().url(cdnUrl).get().build()
            val body = httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(
                        IOException("HTTP ${resp.code} lors du chargement de ${edition.nameFr} ($surahNumber:$ayahNumber)")
                    )
                }
                resp.body?.string() ?: return@withContext Result.failure(IOException("Réponse vide"))
            }
            val json = JSONObject(body)
            val rawText = json.optString("text", "").trim()
            if (rawText.isBlank()) {
                return@withContext Result.failure(IOException("Aucun texte disponible pour ce verset dans ${edition.nameFr}"))
            }
            Result.success(
                TafsirCacheEntity(
                    surahNumber = surahNumber,
                    ayahNumber = ayahNumber,
                    tafsirId = edition.id,
                    tafsirName = "${edition.nameAr} — ${edition.nameFr}",
                    author = edition.author,
                    language = edition.language,
                    text = stripHtmlSafely(rawText),
                    source = "spa5k/tafsir_api (${edition.cdnSlug})",
                    license = edition.licenseNote,
                    referenceLabel = "${edition.nameFr} · Coran $surahNumber:$ayahNumber",
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun fetchAlQuranCloudText(url: String): String? = runCatching {
        val req = Request.Builder().url(url).get().build()
        httpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return null
            val body = resp.body?.string() ?: return null
            val data = JSONObject(body).optJSONObject("data") ?: return null
            data.optString("text", "").trim().takeIf { it.isNotBlank() }
        }
    }.getOrNull()

    companion object {
        val editions: List<TafsirEditionInfo> = listOf(
            TafsirEditionInfo(
                id = "ar_muyassar",
                nameAr = "التفسير الميسر",
                nameFr = "At-Tafsir al-Muyassar",
                author = "Complexe du Roi Fahd (مجمع الملك فهد)",
                language = "ar",
                cdnSlug = "ar-tafsir-muyassar",
                alQuranCloudEdition = "ar.muyassar",
                licenseNote = "Référence publique (attribution obligatoire, texte intact)"
            ),
            TafsirEditionInfo(
                id = "ar_jalalayn",
                nameAr = "تفسير الجلالين",
                nameFr = "Tafsir al-Jalalayn",
                author = "Jalal ad-Din al-Mahalli & As-Suyuti",
                language = "ar",
                cdnSlug = "ar-tafseer-al-jalalayn",
                alQuranCloudEdition = "ar.jalalayn",
                licenseNote = "Patrimoine classique — attribution obligatoire"
            ),
            TafsirEditionInfo(
                id = "ar_ibn_kathir",
                nameAr = "تفسير ابن كثير",
                nameFr = "Tafsir Ibn Kathir (AR)",
                author = "Imam Isma'il ibn Kathir (m. 774 H)",
                language = "ar",
                cdnSlug = "ar-tafsir-ibn-kathir",
                licenseNote = "Patrimoine classique — édition numérique ouverte (vérifier droits par éditeur)"
            ),
            TafsirEditionInfo(
                id = "en_ibn_kathir",
                nameAr = "تفسير ابن كثير (EN)",
                nameFr = "Tafsir Ibn Kathir (EN abrégé)",
                author = "Imam Ibn Kathir (trad. Darussalam abrégée)",
                language = "en",
                cdnSlug = "en-tafisr-ibn-kathir",
                licenseNote = "Droits distincts sur la traduction anglaise — consultation personnelle"
            ),
            TafsirEditionInfo(
                id = "ar_sadi",
                nameAr = "تيسير الكريم الرحمن",
                nameFr = "Tafsir As-Sa'di",
                author = "Cheikh 'Abd ar-Rahman as-Sa'di (m. 1376 H)",
                language = "ar",
                cdnSlug = "ar-tafsir-al-saddi",
                licenseNote = "Référence éducative ouverte — attribution obligatoire"
            ),
            TafsirEditionInfo(
                id = "ar_qurtubi",
                nameAr = "الجامع لأحكام القرآن",
                nameFr = "Tafsir Al-Qurtubi",
                author = "Imam Muhammad al-Qurtubi (m. 671 H)",
                language = "ar",
                cdnSlug = "ar-tafseer-al-qurtubi",
                licenseNote = "Patrimoine classique (Ahkam) — attribution obligatoire"
            ),
            TafsirEditionInfo(
                id = "ar_tabari",
                nameAr = "جامع البيان عن تأويل آي القرآن",
                nameFr = "Tafsir At-Tabari",
                author = "Imam Ibn Jarir at-Tabari (m. 310 H)",
                language = "ar",
                cdnSlug = "ar-tafsir-al-tabari",
                licenseNote = "Patrimoine classique — attribution obligatoire"
            ),
        )

        fun byId(id: String): TafsirEditionInfo = editions.find { it.id == id } ?: editions.first()

        private val HTML_TAG_REGEX = Regex("<[^>]+>")

        fun stripHtmlSafely(raw: String): String {
            return raw
                .replace("<br>", "\n", ignoreCase = true)
                .replace("<br/>", "\n", ignoreCase = true)
                .replace("<br />", "\n", ignoreCase = true)
                .replace("</p>", "\n\n", ignoreCase = true)
                .replace(HTML_TAG_REGEX, "")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&nbsp;", " ")
                .replace(Regex("\n{3,}"), "\n\n")
                .trim()
        }
    }
}
