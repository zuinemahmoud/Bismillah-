package com.example.data.remote

import com.example.data.catalog.QuranCatalog
import com.example.data.local.AyahEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Fetches verified Quran text (Uthmani Arabic), translations (Hamidullah FR, Saheeh EN),
 * and classical Tafsirs (Al-Muyassar, Al-Jalalayn) from the public Al-Quran Cloud API.
 * Every downloaded Surah is verified against the canonical ayah count in QuranCatalog.
 */
class AlQuranCloudClient(
    private val httpClient: OkHttpClient = AppHttpClients.newBuilder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()
) {
    suspend fun fetchFullSurah(surahNumber: Int): Result<List<AyahEntity>> = withContext(Dispatchers.IO) {
        val meta = QuranCatalog.surahByNumber(surahNumber)
            ?: return@withContext Result.failure(IllegalArgumentException("Invalid surah number: $surahNumber"))

        val url = "https://api.alquran.cloud/v1/surah/$surahNumber/editions/quran-uthmani,fr.hamidullah,en.sahih,ar.muyassar,ar.jalalayn"
        try {
            val req = Request.Builder().url(url).get().build()
            val body = httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(IOException("HTTP ${resp.code} while fetching surah $surahNumber"))
                }
                resp.body?.string() ?: return@withContext Result.failure(IOException("Empty response body"))
            }

            val root = JSONObject(body)
            val dataArr = root.getJSONArray("data")
            if (dataArr.length() < 3) {
                return@withContext Result.failure(IOException("Incomplete editions returned for surah $surahNumber"))
            }

            val uthmani = dataArr.getJSONObject(0).getJSONArray("ayahs")
            val frArr = dataArr.getJSONObject(1).getJSONArray("ayahs")
            val enArr = dataArr.getJSONObject(2).getJSONArray("ayahs")
            val muyassarArr = if (dataArr.length() > 3) dataArr.getJSONObject(3).getJSONArray("ayahs") else null
            val jalalaynArr = if (dataArr.length() > 4) dataArr.getJSONObject(4).getJSONArray("ayahs") else null

            // Strict integrity check: ayah count must match canonical count
            if (uthmani.length() != meta.ayahCount) {
                return@withContext Result.failure(
                    IOException("Integrity mismatch for Surah $surahNumber: expected ${meta.ayahCount} ayat, got ${uthmani.length()}")
                )
            }

            val ayahs = (0 until uthmani.length()).map { i ->
                val a = uthmani.getJSONObject(i)
                val fr = frArr.optJSONObject(i)?.optString("text").orEmpty()
                val en = enArr.optJSONObject(i)?.optString("text").orEmpty()
                val muy = muyassarArr?.optJSONObject(i)?.optString("text").orEmpty()
                val jal = jalalaynArr?.optJSONObject(i)?.optString("text").orEmpty()
                val sajdaVal = a.opt("sajda")
                val hasSajda = sajdaVal is Boolean && sajdaVal || sajdaVal is JSONObject

                AyahEntity(
                    surahNumber = surahNumber,
                    ayahNumber = a.getInt("numberInSurah"),
                    globalNumber = a.getInt("number"),
                    textUthmani = a.getString("text"),
                    translationFr = fr,
                    translationEn = en,
                    juz = a.optInt("juz", meta.startJuz),
                    hizb = ((a.optInt("hizbQuarter", 1) - 1) / 4) + 1,
                    page = a.optInt("page", meta.startPage),
                    sajda = hasSajda,
                    tafsirMuyassar = muy,
                    tafsirJalalayn = jal,
                    keywords = "$fr $en",
                    source = "Al-Quran Cloud (Tanzil Uthmani)",
                    edition = "quran-uthmani | fr.hamidullah | en.sahih | ar.muyassar | ar.jalalayn",
                    license = "CC-BY Tanzil / Public Reference",
                    verificationStatus = "verified_count_${meta.ayahCount}",
                )
            }
            Result.success(ayahs)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
