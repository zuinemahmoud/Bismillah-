package com.example.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Persistent offline cache for scholarly Tafsir explanations fetched on demand
 * per (surahNumber, ayahNumber, tafsirId).
 * Strictly stores scholar/edition/license provenance — NEVER alters Quran text.
 */
@Entity(tableName = "tafsir_cache", primaryKeys = ["surahNumber", "ayahNumber", "tafsirId"])
data class TafsirCacheEntity(
    val surahNumber: Int,
    val ayahNumber: Int,
    val tafsirId: String,
    val tafsirName: String,
    val author: String,
    val language: String, // "ar", "en", "fr"
    val text: String,
    val source: String,
    val license: String,
    val referenceLabel: String,
    val fetchedAt: Long = System.currentTimeMillis(),
)

/**
 * Local recent search queries for Universal Search (separate from Favorites).
 */
@Entity(tableName = "recent_searches")
data class RecentSearchEntity(
    @PrimaryKey val normalizedQuery: String,
    val displayQuery: String,
    val resultCount: Int,
    val searchedAt: Long = System.currentTimeMillis(),
)

@Dao
interface TafsirCacheDao {
    @Query("SELECT * FROM tafsir_cache WHERE surahNumber = :surah AND ayahNumber = :ayah AND tafsirId = :tafsirId LIMIT 1")
    suspend fun getCached(surah: Int, ayah: Int, tafsirId: String): TafsirCacheEntity?

    @Query("SELECT * FROM tafsir_cache WHERE surahNumber = :surah AND ayahNumber = :ayah ORDER BY fetchedAt DESC")
    fun observeForAyah(surah: Int, ayah: Int): Flow<List<TafsirCacheEntity>>

    @Query("SELECT COUNT(*) FROM tafsir_cache")
    fun observeCachedCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: TafsirCacheEntity)

    @Query("DELETE FROM tafsir_cache WHERE surahNumber = :surah AND ayahNumber = :ayah AND tafsirId = :tafsirId")
    suspend fun deleteEntry(surah: Int, ayah: Int, tafsirId: String)

    @Query("DELETE FROM tafsir_cache")
    suspend fun clearAll()
}

@Dao
interface RecentSearchDao {
    @Query("SELECT * FROM recent_searches ORDER BY searchedAt DESC LIMIT 20")
    fun observeRecent(): Flow<List<RecentSearchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: RecentSearchEntity)

    @Query("DELETE FROM recent_searches WHERE normalizedQuery = :normalized")
    suspend fun deleteOne(normalized: String)

    @Query("DELETE FROM recent_searches")
    suspend fun clearAll()
}
