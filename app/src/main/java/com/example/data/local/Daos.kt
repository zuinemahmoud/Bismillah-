package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {
    @Query("SELECT * FROM surahs ORDER BY number ASC")
    fun observeAllSurahs(): Flow<List<SurahEntity>>

    @Query("SELECT * FROM surahs WHERE number = :number LIMIT 1")
    suspend fun getSurah(number: Int): SurahEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSurahs(surahs: List<SurahEntity>)

    @Query("UPDATE surahs SET isOfflineCached = :cached WHERE number = :number")
    suspend fun setSurahCached(number: Int, cached: Boolean)

    @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
    fun observeAyahsForSurah(surahNumber: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
    suspend fun getAyahsForSurah(surahNumber: Int): List<AyahEntity>

    @Query("SELECT * FROM ayahs WHERE page = :page ORDER BY globalNumber ASC")
    fun observeAyahsForPage(page: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber LIMIT 1")
    suspend fun getAyah(surahNumber: Int, ayahNumber: Int): AyahEntity?

    @Query("SELECT COUNT(*) FROM ayahs WHERE surahNumber = :surahNumber")
    suspend fun countAyahsForSurah(surahNumber: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAyahs(ayahs: List<AyahEntity>)

    @Query(
        """
        SELECT * FROM ayahs 
        WHERE textUthmani LIKE '%' || :query || '%'
           OR translationFr LIKE '%' || :query || '%'
           OR translationEn LIKE '%' || :query || '%'
           OR keywords LIKE '%' || :query || '%'
           OR tafsirMuyassar LIKE '%' || :query || '%'
           OR tafsirIbnKathir LIKE '%' || :query || '%'
        ORDER BY globalNumber ASC LIMIT 60
        """
    )
    suspend fun searchAyahs(query: String): List<AyahEntity>

    @Query("SELECT COUNT(*) FROM ayahs")
    suspend fun totalCachedAyahs(): Int
}

@Dao
interface UserDataDao {
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE surahNumber = :surah AND ayahNumber = :ayah")
    suspend fun deleteBookmark(surah: Int, ayah: Int)

    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun observeNotes(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNote(id: Long)

    @Query("SELECT * FROM collections ORDER BY createdAt DESC")
    fun observeCollections(): Flow<List<CollectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollection(collection: CollectionEntity): Long

    @Query("DELETE FROM collections WHERE id = :id")
    suspend fun deleteCollection(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToCollection(item: CollectionItemEntity)

    @Query("SELECT * FROM collection_items WHERE collectionId = :collectionId")
    fun observeCollectionItems(collectionId: Long): Flow<List<CollectionItemEntity>>

    @Query("SELECT * FROM reading_history ORDER BY timestamp DESC LIMIT 40")
    fun observeHistory(): Flow<List<ReadingHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addHistory(entry: ReadingHistoryEntity)

    @Query("SELECT * FROM memorization_progress ORDER BY surahNumber ASC")
    fun observeMemorization(): Flow<List<MemorizationProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMemorization(progress: MemorizationProgressEntity)

    @Query("SELECT * FROM correction_reports ORDER BY createdAt DESC")
    fun observeReports(): Flow<List<CorrectionReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: CorrectionReportEntity)

    @Query("DELETE FROM bookmarks")
    suspend fun clearBookmarks()

    @Query("DELETE FROM notes")
    suspend fun clearNotes()

    @Query("DELETE FROM reading_history")
    suspend fun clearHistory()
}

@Dao
interface DownloadDao {
    @Query("SELECT * FROM downloads ORDER BY updatedAt DESC")
    fun observeDownloads(): Flow<List<DownloadItemEntity>>

    @Query("SELECT * FROM downloads WHERE id = :id LIMIT 1")
    suspend fun getDownload(id: String): DownloadItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownload(item: DownloadItemEntity)

    @Query("DELETE FROM downloads WHERE id = :id")
    suspend fun deleteDownload(id: String)

    @Query("SELECT COALESCE(SUM(downloadedBytes), 0) FROM downloads WHERE status = 'COMPLETED'")
    fun observeTotalBytesUsed(): Flow<Long>
}
