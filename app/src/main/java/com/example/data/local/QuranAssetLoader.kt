package com.example.data.local

import android.content.Context
import android.util.Log
import com.example.data.catalog.QuranCatalog
import com.example.data.catalog.RiwayaCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedReader
import java.io.FileNotFoundException
import java.io.InputStreamReader
import java.util.zip.GZIPInputStream

private const val TAG = "QuranAssetLoader"
private const val BATCH_SIZE = 500

private data class PreservedTafsir(
    val muyassar: String,
    val ibnKathir: String,
    val sadi: String,
    val jalalayn: String,
)

/**
 * Loads the complete, verified offline Quran corpora bundled in app assets:
 *  - Hafs 'an 'Asim: 114 surahs / 6,236 ayahs (Al-Quran Cloud / Tanzil Uthmani)
 *  - French translation: 6,236 ayahs (Muhammad Hamidullah)
 *  - English translation: 6,236 ayahs (Saheeh International)
 *  - Warsh 'an Nafi': 114 surahs / 6,236 ayahs (King Fahd Complex via fawazahmed0/quran-api)
 *
 * Uses batched Room inserts (500 rows/batch) to keep peak heap usage minimal on 4 GB RAM devices.
 * Preserves any existing Tafsir rows already cached in the database when upgrading.
 * Fails explicitly with exact asset filename diagnostics if any bundled corpus is missing or incomplete.
 */
class QuranAssetLoader(
    private val context: Context,
    private val quranDao: QuranDao,
    private val riwayaDao: RiwayaDao,
) {
    suspend fun ensureCompleteOfflineQuran() = withContext(Dispatchers.IO) {
        val existingHafs = quranDao.totalCachedAyahs()
        val firstAyah = if (existingHafs == QuranCatalog.TOTAL_AYAHS) quranDao.getAyah(1, 1) else null
        val lastAyah = if (existingHafs == QuranCatalog.TOTAL_AYAHS) quranDao.getAyah(114, 6) else null
        val translationsIntact = firstAyah != null && lastAyah != null &&
            firstAyah.translationFr.isNotBlank() && firstAyah.translationEn.isNotBlank() &&
            lastAyah.translationFr.isNotBlank() && lastAyah.translationEn.isNotBlank()

        if (existingHafs != QuranCatalog.TOTAL_AYAHS || !translationsIntact) {
            loadHafsWithTranslations()
        }

        val existingWarsh = riwayaDao.countForRiwaya(RiwayaCatalog.WARSH_ID)
        val firstWarsh = if (existingWarsh == QuranCatalog.TOTAL_AYAHS) {
            riwayaDao.getAyahsForSurah(RiwayaCatalog.WARSH_ID, 1).firstOrNull()
        } else null
        val lastWarsh = if (existingWarsh == QuranCatalog.TOTAL_AYAHS) {
            riwayaDao.getAyahsForSurah(RiwayaCatalog.WARSH_ID, 114).lastOrNull()
        } else null
        val warshIntact = firstWarsh != null && lastWarsh != null &&
            firstWarsh.textArabic.isNotBlank() && lastWarsh.textArabic.isNotBlank()

        if (existingWarsh != QuranCatalog.TOTAL_AYAHS || !warshIntact) {
            loadBundledRiwaya("quran_warsh.json.gz", RiwayaCatalog.WARSH_ID)
        }

        val finalHafs = quranDao.totalCachedAyahs()
        check(finalHafs == QuranCatalog.TOTAL_AYAHS) {
            "Incohérence Room après chargement Hafs : $finalHafs/${QuranCatalog.TOTAL_AYAHS} versets."
        }
        val finalWarsh = riwayaDao.countForRiwaya(RiwayaCatalog.WARSH_ID)
        check(finalWarsh == QuranCatalog.TOTAL_AYAHS) {
            "Incohérence Room après chargement Warsh : $finalWarsh/${QuranCatalog.TOTAL_AYAHS} versets."
        }
    }

    private suspend fun loadHafsWithTranslations() {
        quranDao.upsertSurahs(QuranCatalog.allSurahs)

        val frTexts = readValidatedTranslationList("quran_fr_hamidullah.json.gz")
        val enTexts = readValidatedTranslationList("quran_en_sahih.json.gz")
        val hafsRoot = readAssetJson("quran_hafs.json.gz")
        val ayahsArr = hafsRoot.optJSONArray("ayahs")
            ?: throw IllegalStateException("Tableau 'ayahs' manquant dans quran_hafs.json.gz")
        val total = ayahsArr.length()
        check(total == QuranCatalog.TOTAL_AYAHS) {
            "Nombre de versets invalide dans quran_hafs.json.gz : $total (attendu ${QuranCatalog.TOTAL_AYAHS})."
        }

        // Preserve any already-cached Tafsir columns (e.g., from previous downloads)
        val cachedTafsir = mutableMapOf<Int, PreservedTafsir>()
        for (surahNum in 1..QuranCatalog.TOTAL_SURAHS) {
            val prev = quranDao.getAyahsForSurah(surahNum)
            prev.forEach { p ->
                if (p.tafsirMuyassar.isNotBlank() || p.tafsirIbnKathir.isNotBlank() || p.tafsirSadi.isNotBlank() || p.tafsirJalalayn.isNotBlank()) {
                    cachedTafsir[p.globalNumber] = PreservedTafsir(
                        muyassar = p.tafsirMuyassar,
                        ibnKathir = p.tafsirIbnKathir,
                        sadi = p.tafsirSadi,
                        jalalayn = p.tafsirJalalayn,
                    )
                }
            }
        }

        val seenKeys = HashSet<String>(QuranCatalog.TOTAL_AYAHS)
        val countBySurah = HashMap<Int, Int>(QuranCatalog.TOTAL_SURAHS)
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

            check(gn == i + 1) { "Numéro global Hafs invalide à l'index $i : $gn (attendu ${i + 1})." }
            check(textUthmani.isNotBlank()) { "Texte arabe Hafs vide pour $sn:$an dans quran_hafs.json.gz." }
            check(seenKeys.add("$sn:$an")) { "Doublon Hafs détecté : $sn:$an." }
            countBySurah[sn] = (countBySurah[sn] ?: 0) + 1

            val fr = frTexts[i]
            val en = enTexts[i]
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
                    tafsirMuyassar = prevTafsir?.muyassar.orEmpty(),
                    tafsirIbnKathir = prevTafsir?.ibnKathir.orEmpty(),
                    tafsirSadi = prevTafsir?.sadi.orEmpty(),
                    tafsirJalalayn = prevTafsir?.jalalayn.orEmpty(),
                    keywords = "$fr $en",
                    source = "Tanzil Project (quran-uthmani) · Fr: M. Hamidullah · En: Saheeh Int.",
                    edition = "quran-uthmani (Tanzil) | fr.hamidullah | en.sahih",
                    license = "CC BY 3.0 (Tanzil Uthmani) / Éditions publiques distinctes",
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

        check(countBySurah.size == QuranCatalog.TOTAL_SURAHS) {
            "Nombre de sourates Hafs invalide : ${countBySurah.size} (attendu ${QuranCatalog.TOTAL_SURAHS})."
        }
        for (sn in 1..QuranCatalog.TOTAL_SURAHS) {
            val expected = QuranCatalog.surahByNumber(sn)?.ayahCount ?: 0
            val actual = countBySurah[sn] ?: 0
            check(actual == expected) {
                "Décompte versets Hafs incorrect pour sourate $sn : $actual (attendu $expected)."
            }
            quranDao.setSurahCached(sn, true)
        }
        Log.i(TAG, "Bundled Hafs corpus loaded: $total ayahs across 114 surahs")
    }

    private suspend fun loadBundledRiwaya(assetName: String, riwayaId: String) {
        val root = readAssetJson(assetName)
        val source = root.optString("source", "Complexe du Roi Fahd via fawazahmed0/quran-api")
        val edition = root.optString("edition", riwayaId)
        val ayahsArr = root.optJSONArray("ayahs")
            ?: throw IllegalStateException("Tableau 'ayahs' manquant dans $assetName")
        val total = ayahsArr.length()
        check(total == QuranCatalog.TOTAL_AYAHS) {
            "Nombre de versets invalide dans $assetName : $total (attendu ${QuranCatalog.TOTAL_AYAHS})."
        }

        val seenKeys = HashSet<String>(QuranCatalog.TOTAL_AYAHS)
        val countBySurah = HashMap<Int, Int>(QuranCatalog.TOTAL_SURAHS)
        val batch = ArrayList<RiwayaAyahEntity>(BATCH_SIZE)

        for (i in 0 until total) {
            val row = ayahsArr.getJSONArray(i)
            val sn = row.getInt(0)
            val an = row.getInt(1)
            val gn = row.getInt(2)
            val text = row.getString(3)

            check(gn == i + 1) { "Numéro global invalide dans $assetName à l'index $i : $gn (attendu ${i + 1})." }
            check(text.isNotBlank()) { "Texte arabe vide pour $sn:$an dans $assetName." }
            check(seenKeys.add("$sn:$an")) { "Doublon détecté dans $assetName : $sn:$an." }
            countBySurah[sn] = (countBySurah[sn] ?: 0) + 1

            batch.add(
                RiwayaAyahEntity(
                    riwayaId = riwayaId,
                    surahNumber = sn,
                    ayahNumber = an,
                    globalNumber = gn,
                    textArabic = text,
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

        check(countBySurah.size == QuranCatalog.TOTAL_SURAHS) {
            "Nombre de sourates invalide dans $assetName : ${countBySurah.size} (attendu ${QuranCatalog.TOTAL_SURAHS})."
        }
        for (sn in 1..QuranCatalog.TOTAL_SURAHS) {
            val expected = QuranCatalog.surahByNumber(sn)?.ayahCount ?: 0
            val actual = countBySurah[sn] ?: 0
            check(actual == expected) {
                "Décompte versets incorrect pour sourate $sn dans $assetName : $actual (attendu $expected)."
            }
        }
        Log.i(TAG, "Bundled riwaya '$riwayaId' loaded: $total ayahs across 114 surahs")
    }

    private fun readValidatedTranslationList(assetName: String): List<String> {
        val root = readAssetJson(assetName)
        val arr = root.optJSONArray("texts")
            ?: throw IllegalStateException("Tableau 'texts' manquant dans $assetName")
        val count = arr.length()
        check(count == QuranCatalog.TOTAL_AYAHS) {
            "Nombre de traductions invalide dans $assetName : $count (attendu ${QuranCatalog.TOTAL_AYAHS})."
        }
        return List(count) { idx ->
            val txt = arr.getString(idx)
            check(txt.isNotBlank()) { "Traduction vide à l'index $idx dans $assetName." }
            txt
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
                    val buffered = BufferedInputStream(raw, 8192)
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
            } catch (e: FileNotFoundException) {
                lastError = e
            }
        }
        throw IllegalStateException(
            "Corpus coranique introuvable dans assets/ : '$assetName' (candidats testés : ${candidates.joinToString()}).",
            lastError
        )
    }
}
