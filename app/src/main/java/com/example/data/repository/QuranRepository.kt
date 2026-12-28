package com.example.data.repository

import com.example.data.catalog.QuranCatalog
import com.example.data.catalog.SeedContent
import com.example.data.local.AyahEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.CollectionEntity
import com.example.data.local.CollectionItemEntity
import com.example.data.local.CorrectionReportEntity
import com.example.data.local.DownloadDao
import com.example.data.local.DownloadItemEntity
import com.example.data.local.MemorizationProgressEntity
import com.example.data.local.NoteEntity
import com.example.data.local.QuranDao
import com.example.data.local.ReadingHistoryEntity
import com.example.data.local.SurahEntity
import com.example.data.local.UserDataDao
import com.example.data.remote.AlQuranCloudClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class QuranRepository(
    private val quranDao: QuranDao,
    private val userDataDao: UserDataDao,
    private val downloadDao: DownloadDao,
    private val apiClient: AlQuranCloudClient = AlQuranCloudClient(),
) {
    val surahs: Flow<List<SurahEntity>> = quranDao.observeAllSurahs()
    val bookmarks: Flow<List<BookmarkEntity>> = userDataDao.observeBookmarks()
    val notes: Flow<List<NoteEntity>> = userDataDao.observeNotes()
    val collections: Flow<List<CollectionEntity>> = userDataDao.observeCollections()
    val history: Flow<List<ReadingHistoryEntity>> = userDataDao.observeHistory()
    val memorization: Flow<List<MemorizationProgressEntity>> = userDataDao.observeMemorization()
    val reports: Flow<List<CorrectionReportEntity>> = userDataDao.observeReports()
    val downloads: Flow<List<DownloadItemEntity>> = downloadDao.observeDownloads()
    val totalDownloadBytes: Flow<Long> = downloadDao.observeTotalBytesUsed()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        val existingCount = quranDao.totalCachedAyahs()
        if (existingCount == 0) {
            quranDao.upsertSurahs(QuranCatalog.allSurahs)
            quranDao.upsertAyahs(SeedContent.seedAyahs)
            // Keep seeded surahs marked cached
            SeedContent.seededSurahNumbers.forEach { n ->
                quranDao.setSurahCached(n, true)
            }
        }
    }

    fun observeAyahsForSurah(surahNumber: Int): Flow<List<AyahEntity>> =
        quranDao.observeAyahsForSurah(surahNumber)

    fun observeAyahsForPage(page: Int): Flow<List<AyahEntity>> =
        quranDao.observeAyahsForPage(page)

    suspend fun getAyahsForPage(page: Int): List<AyahEntity> =
        quranDao.getAyahsForPage(page)

    suspend fun getPageForAyah(surahNumber: Int, ayahNumber: Int): Int? =
        quranDao.getPageForAyah(surahNumber, ayahNumber)

    suspend fun getFirstPageForJuz(juz: Int): Int? =
        quranDao.getFirstPageForJuz(juz)

    suspend fun getFirstPageForHizb(hizb: Int): Int? =
        quranDao.getFirstPageForHizb(hizb)

    suspend fun getSurah(surahNumber: Int): SurahEntity? =
        quranDao.getSurah(surahNumber) ?: QuranCatalog.surahByNumber(surahNumber)

    suspend fun isSurahComplete(surahNumber: Int): Boolean {
        val meta = QuranCatalog.surahByNumber(surahNumber) ?: return false
        return quranDao.countAyahsForSurah(surahNumber) >= meta.ayahCount
    }

    suspend fun fetchAndCacheSurah(surahNumber: Int): Result<Int> {
        val result = apiClient.fetchFullSurah(surahNumber)
        return result.map { fetched ->
            // Merge any curated local Ibn Kathir / As-Sa'di notes if already present
            val existingByAyah = quranDao.getAyahsForSurah(surahNumber).associateBy { it.ayahNumber }
            val merged = fetched.map { a ->
                val prev = existingByAyah[a.ayahNumber]
                if (prev != null) {
                    a.copy(
                        tafsirIbnKathir = prev.tafsirIbnKathir.ifBlank { a.tafsirIbnKathir },
                        tafsirSadi = prev.tafsirSadi.ifBlank { a.tafsirSadi },
                        tafsirMuyassar = a.tafsirMuyassar.ifBlank { prev.tafsirMuyassar },
                        tafsirJalalayn = a.tafsirJalalayn.ifBlank { prev.tafsirJalalayn },
                        keywords = "${a.keywords} ${prev.keywords}".trim()
                    )
                } else a
            }
            quranDao.upsertAyahs(merged)
            quranDao.setSurahCached(surahNumber, true)
            merged.size
        }
    }

    suspend fun searchAyahs(query: String): List<AyahEntity> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return@withContext emptyList()
        // Support "2:255" direct reference lookup
        val refMatch = Regex("^(\\d{1,3}):(\\d{1,3})$").matchEntire(trimmed)
        if (refMatch != null) {
            val s = refMatch.groupValues[1].toInt()
            val a = refMatch.groupValues[2].toInt()
            val exact = quranDao.getAyah(s, a)
            return@withContext if (exact != null) listOf(exact) else emptyList()
        }
        quranDao.searchAyahs(trimmed)
    }

    suspend fun getAyah(surahNumber: Int, ayahNumber: Int): AyahEntity? = withContext(Dispatchers.IO) {
        quranDao.getAyah(surahNumber, ayahNumber)
    }

    suspend fun toggleBookmark(surahNumber: Int, ayahNumber: Int, label: String, currentlySaved: Boolean) {
        if (currentlySaved) {
            userDataDao.deleteBookmark(surahNumber, ayahNumber)
        } else {
            userDataDao.insertBookmark(BookmarkEntity(surahNumber, ayahNumber, label))
        }
    }

    suspend fun saveNote(surahNumber: Int, ayahNumber: Int, text: String) {
        if (text.isNotBlank()) {
            userDataDao.upsertNote(NoteEntity(surahNumber = surahNumber, ayahNumber = ayahNumber, text = text.trim()))
        }
    }

    suspend fun deleteNote(id: Long) = userDataDao.deleteNote(id)

    suspend fun createCollection(title: String, desc: String = ""): Long =
        userDataDao.insertCollection(CollectionEntity(title = title.trim(), description = desc.trim()))

    suspend fun deleteCollection(id: Long) = userDataDao.deleteCollection(id)

    suspend fun addAyahToCollection(collectionId: Long, surahNumber: Int, ayahNumber: Int) =
        userDataDao.addToCollection(CollectionItemEntity(collectionId, surahNumber, ayahNumber))

    fun observeCollectionItems(collectionId: Long): Flow<List<CollectionItemEntity>> =
        userDataDao.observeCollectionItems(collectionId)

    suspend fun logReading(surahNumber: Int, ayahNumber: Int, page: Int) =
        userDataDao.addHistory(ReadingHistoryEntity(surahNumber = surahNumber, ayahNumber = ayahNumber, page = page))

    suspend fun updateMemorization(surahNumber: Int, memorizedCount: Int, totalAyahs: Int, mastery: Int) {
        val nextDays = when (mastery) {
            1 -> 1L
            2 -> 2L
            3 -> 4L
            4 -> 7L
            else -> 14L
        }
        userDataDao.upsertMemorization(
            MemorizationProgressEntity(
                surahNumber = surahNumber,
                ayahsMemorized = memorizedCount.coerceIn(0, totalAyahs),
                totalAyahs = totalAyahs,
                masteryLevel = mastery.coerceIn(1, 5),
                lastReviewedAt = System.currentTimeMillis(),
                nextReviewAt = System.currentTimeMillis() + nextDays * 86_400_000L
            )
        )
    }

    suspend fun submitCorrectionReport(reference: String, fieldType: String, description: String) {
        userDataDao.insertReport(
            CorrectionReportEntity(
                reference = reference,
                fieldType = fieldType,
                description = description.trim()
            )
        )
    }

    suspend fun clearPersonalData() {
        userDataDao.clearBookmarks()
        userDataDao.clearNotes()
        userDataDao.clearHistory()
    }

    suspend fun upsertDownload(item: DownloadItemEntity) = downloadDao.upsertDownload(item)
    suspend fun deleteDownload(id: String) = downloadDao.deleteDownload(id)
}
