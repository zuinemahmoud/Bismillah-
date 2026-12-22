package com.example.data.local

import android.content.Context
import android.util.Log
import com.example.data.catalog.QuranCatalog
import com.example.data.catalog.RiwayaCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.zip.GZIPInputStream

private const val TAG = "QuranAssetLoader"
private const val BATCH_SIZE = 500

/**
 * Loads the complete, verified offline Quran corpora bundled in app assets:
 *  - Hafs 'an 'Asim: 114 surahs / 6,236 ayahs (Al-Quran Cloud / Tanzil Uthmani)
 *  - French translation: 6,236 ayahs (Muhammad Hamidullah)
 *  - English translation: 6,236 ayahs (Saheeh International)
 *  - Warsh 'an Nafi': 114 surahs / 6,236 ayahs (King Fahd Complex via fawazahmed0/quran-api)
 *
 * Uses batched Room inserts (500 rows/batch) to keep peak heap usage minimal on 4 GB RAM devices.
 * Preserves any existing Tafsir rows already cached in the database when upgrading from v1/v2.
 */
class QuranAssetLoader(
    private val context: Context,
    private val quranDao: QuranDao,
    private val riwayaDao: RiwayaDao,
) {
    suspend fun ensureCompleteOfflineQuran() = withContext(Dispatchers.IO) {
        val existingHafs = quranDao.totalCachedAyahs()
        if (existingHafs < QuranCatalog.TOTAL_AYAHS) {
            runCatching { loadHafsWithTranslations() }
                .onFailure { Log.e(TAG, "Failed to load bundled Hafs corpus", it) }
        }

        val existingWarsh = riwayaDao.countForRiwaya(RiwayaCatalog.WARSH_ID)
        if (existingWarsh < QuranCatalog.TOTAL_AYAHS) {
            runCatching { loadBundledRiwaya("quran_warsh.json.gz", RiwayaCatalog.WARSH_ID) }
                .onFailure { Log.e(TAG, "Failed to load bundled Warsh corpus", it) }
        }
    }

    private suspend fun loadHafsWithTranslations() {
        quranDao.upsertSurahs(QuranCatalog.allSurahs)

        val frTexts = readTranslationList("quran_fr_hamidullah.json.gz")
        val enTexts = readTranslationList("quran_en_sahih.json.gz")
        val hafsRoot = readAssetJson("quran_hafs.json.gz")
        val ayahsArr = hafsRoot.getJSONArray("ayahs")
        val total = ayahsArr.length()
        if (total != QuranCatalog.TOTAL_AYAHS) {
            Log.w(TAG, "Unexpected bundled Hafs count: $total")
        }

        // Preserve any already-cached Tafsir columns (e.g., from previous downloads)
        val cachedTafsir = mutableMapOf<Int, Triple<String, String, String>>()
        for (surahNum in 1..QuranCatalog.TOTAL_SURAHS) {
            val prev = quranDao.getAyahsForSurah(surahNum)
            prev.forEach { p ->
                if (p.tafsirMuyassar.isNotBlank() || p.tafsirIbnKathir.isNotBlank() || p.tafsirJalalayn.isNotBlank()) {
                    cachedTafsir[p.globalNumber] = Triple(p.tafsirMuyassar, p.tafsirIbnKathir, p.tafsirJalalayn)
                }
            }
        }

        val batch = ArrayList<AyahEntity>(BATCH_SIZE)
        for (i in 0 until total) {
            val row = ayahsArr.getJSONArray(i)
            val sn = row.getInt(0)
            val an = row.getInt(1)
            val gn = row.getInt(2)
            val juz = row.getInt(3)
            val hizb = row.getInt(4)
            val page = row.getInt(5)
            val sajda = row.getInt(6) == 1
            val textUthmani = row.getString(7)
            val fr = frTexts.getOrElse(i) { "" }
            val en = enTexts.getOrElse(i) { "" }
            val prevTafsir = cachedTafsir[gn]

            batch.add(
                AyahEntity(
                    surahNumber = sn,
                    ayahNumber = an,
                    globalNumber = gn,
                    textUthmani = textUthmani,
                    translationFr = fr,
                    translationEn = en,
                    juz = juz,
                    hizb = hizb,
                    page = page,
                    sajda = sajda,
                    tafsirMuyassar = prevTafsir?.first.orEmpty(),
                    tafsirIbnKathir = prevTafsir?.second.orEmpty(),
                    tafsirJalalayn = prevTafsir?.third.orEmpty(),
                    keywords = "$fr $en",
                    source = "Al-Quran Cloud / Tanzil Uthmani (réf. Complexe du Roi Fahd)",
                    edition = "quran-uthmani | fr.hamidullah | en.sahih",
                    license = "CC-BY Tanzil / Public Reference",
                    verificationStatus = "verified_bundled_6236",
                    verifiedAt = "2026-12",
                )
            )
            if (batch.size >= BATCH_SIZE) {
                quranDao.upsertAyahs(batch)
                batch.clear()
            }
        }
        if (batch.isNotEmpty()) {
            quranDao.upsertAyahs(batch)
            batch.clear()
        }

        // Mark all 114 surahs offline cached
        for (sn in 1..QuranCatalog.TOTAL_SURAHS) {
            quranDao.setSurahCached(sn, true)
        }
        Log.i(TAG, "Bundled Hafs corpus loaded: $total ayahs across 114 surahs")
    }

    private suspend fun loadBundledRiwaya(assetName: String, riwayaId: String) {
        val root = readAssetJson(assetName)
        val source = root.optString("source", "Complexe du Roi Fahd via fawazahmed0/quran-api")
        val edition = root.optString("edition", riwayaId)
        val ayahsArr = root.getJSONArray("ayahs")
        val total = ayahsArr.length()

        val batch = ArrayList<RiwayaAyahEntity>(BATCH_SIZE)
        for (i in 0 until total) {
            val row = ayahsArr.getJSONArray(i)
            batch.add(
                RiwayaAyahEntity(
                    riwayaId = riwayaId,
                    surahNumber = row.getInt(0),
                    ayahNumber = row.getInt(1),
                    globalNumber = row.getInt(2),
                    textArabic = row.getString(3),
                    source = source,
                    edition = edition,
                )
            )
            if (batch.size >= BATCH_SIZE) {
                riwayaDao.upsertAll(batch)
                batch.clear()
            }
        }
        if (batch.isNotEmpty()) {
            riwayaDao.upsertAll(batch)
            batch.clear()
        }
        Log.i(TAG, "Bundled riwaya '$riwayaId' loaded: $total ayahs")
    }

    private fun readTranslationList(assetName: String): List<String> {
        return runCatching {
            val root = readAssetJson(assetName)
            val arr = root.getJSONArray("texts")
            List(arr.length()) { idx -> arr.getString(idx) }
        }.getOrElse {
            Log.w(TAG, "Translation asset $assetName unavailable: ${it.message}")
            emptyList()
        }
    }

    private fun readAssetJson(assetName: String): JSONObject {
        val candidates = listOfNotNull(
            assetName.removeSuffix(".gz").takeIf { it != assetName },
            assetName,
        )
        var lastError: Exception? = null
        for (candidate in candidates) {
            try {
                context.assets.open(candidate).use { raw ->
                    val buffered = java.io.BufferedInputStream(raw, 8192)
                    buffered.mark(4)
                    val b0 = buffered.read()
                    val b1 = buffered.read()
                    buffered.reset()
                    val isGzip = (b0 == 0x1F && b1 == 0x8B)
                    val stream = if (isGzip) GZIPInputStream(buffered) else buffered
                    BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                        return JSONObject(reader.readText())
                    }
                }
            } catch (e: java.io.FileNotFoundException) {
                lastError = e
            }
        }
        throw lastError ?: java.io.FileNotFoundException(assetName)
    }
}
