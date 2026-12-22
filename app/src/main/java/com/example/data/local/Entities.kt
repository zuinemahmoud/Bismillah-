package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Metadata for each of the 114 Surahs of the Noble Quran.
 * Sum of ayahCount across all 114 rows MUST equal 6,236.
 */
@Entity(tableName = "surahs")
data class SurahEntity(
    @PrimaryKey val number: Int,
    val nameArabic: String,
    val nameLatin: String,
    val meaningFr: String,
    val meaningEn: String,
    val revelationType: String, // "meccan" or "medinan"
    val ayahCount: Int,
    val startPage: Int,
    val startJuz: Int,
    val startHizb: Int,
    val startGlobalAyah: Int,
    val isOfflineCached: Boolean = false,
)

/**
 * Protected Quran Ayah entity.
 * textUthmani is ALWAYS original Arabic and NEVER modified by AI or replaced by translations.
 * Provenance fields document exact source, edition, license, and verification date.
 */
@Entity(tableName = "ayahs", primaryKeys = ["surahNumber", "ayahNumber"])
data class AyahEntity(
    val surahNumber: Int,
    val ayahNumber: Int,
    val globalNumber: Int,
    val textUthmani: String,
    val translationFr: String,
    val translationEn: String,
    val juz: Int,
    val hizb: Int,
    val page: Int,
    val sajda: Boolean = false,
    val tafsirMuyassar: String = "",
    val tafsirIbnKathir: String = "",
    val tafsirSadi: String = "",
    val tafsirJalalayn: String = "",
    val keywords: String = "",
    val source: String = "King Fahd Complex / Al-Quran Cloud (Tanzil Uthmani)",
    val edition: String = "quran-uthmani | fr.hamidullah | en.sahih",
    val license: String = "Verified Reference / CC-BY Tanzil",
    val verificationStatus: String = "verified",
    val verifiedAt: String = "2026-12",
)

@Entity(tableName = "bookmarks", primaryKeys = ["surahNumber", "ayahNumber"])
data class BookmarkEntity(
    val surahNumber: Int,
    val ayahNumber: Int,
    val label: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surahNumber: Int,
    val ayahNumber: Int,
    val text: String,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "collections")
data class CollectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "collection_items", primaryKeys = ["collectionId", "surahNumber", "ayahNumber"])
data class CollectionItemEntity(
    val collectionId: Long,
    val surahNumber: Int,
    val ayahNumber: Int,
    val addedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "reading_history")
data class ReadingHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surahNumber: Int,
    val ayahNumber: Int,
    val page: Int,
    val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "memorization_progress")
data class MemorizationProgressEntity(
    @PrimaryKey val surahNumber: Int,
    val ayahsMemorized: Int,
    val totalAyahs: Int,
    val masteryLevel: Int = 1, // 1..5
    val lastReviewedAt: Long = System.currentTimeMillis(),
    val nextReviewAt: Long = System.currentTimeMillis() + 86_400_000L,
)

@Entity(tableName = "downloads")
data class DownloadItemEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val contentType: String, // "SURAH_TEXT", "SURAH_AUDIO", "TAFSIR_PACK", "HADITH_PACK"
    val language: String,
    val reciterId: String? = null,
    val surahNumber: Int? = null,
    val url: String,
    val estimatedBytes: Long,
    val downloadedBytes: Long = 0L,
    val progress: Int = 0, // 0..100
    val status: String = "IDLE", // IDLE, QUEUED, DOWNLOADING, PAUSED, COMPLETED, FAILED
    val localPath: String? = null,
    val sha256: String? = null,
    val verified: Boolean = false,
    val errorMessage: String? = null,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "correction_reports")
data class CorrectionReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reference: String,
    val fieldType: String,
    val description: String,
    val status: String = "SUBMITTED_LOCAL",
    val createdAt: Long = System.currentTimeMillis(),
)
