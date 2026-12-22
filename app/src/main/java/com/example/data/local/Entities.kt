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

// ==================== V2: Universal Islamic Library & Accurate Khatma ====================

@Entity(
    tableName = "library_books",
    indices = [
        androidx.room.Index(value = ["category"]),
        androidx.room.Index(value = ["sourceId"]),
        androidx.room.Index(value = ["language"]),
    ]
)
data class LibraryBookEntity(
    @PrimaryKey val id: String,
    val titleAr: String,
    val titleLatin: String,
    val authorAr: String,
    val authorLatin: String,
    val category: String, // 14 standardized categories
    val language: String, // "ar", "fr", "en", "ar/fr"
    val sourceId: String, // "shamela", "openiti", "archive", "wikisource", "quranic_corpus", "local", "rafiq_core"
    val sourceName: String,
    val edition: String = "",
    val officialUrl: String = "",
    val downloadUrl: String = "",
    val license: String,
    val rightsNote: String = "",
    val accessType: String, // "OFFLINE_BUNDLED", "DOWNLOADABLE", "ONLINE_ONLY", "LOCAL_IMPORT"
    val format: String, // "TXT", "OPENITI_MD", "HTML", "JSON", "XML", "EPUB", "PDF", "REFERENCE"
    val description: String = "",
    val localPath: String? = null,
    val sha256: String? = null,
    val fileSizeBytes: Long = 0L,
    val totalChapters: Int = 0,
    val isDownloaded: Boolean = false,
    val isFavorite: Boolean = false,
    val verificationStatus: String = "verified",
    val addedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "library_chapters",
    primaryKeys = ["bookId", "chapterIndex"],
    indices = [androidx.room.Index(value = ["bookId"])]
)
data class LibraryChapterEntity(
    val bookId: String,
    val chapterIndex: Int,
    val title: String,
    val pageLabel: String = "",
    val content: String,
    val charCount: Int = content.length,
)

@Entity(
    tableName = "library_bookmarks",
    indices = [androidx.room.Index(value = ["bookId"])]
)
data class LibraryBookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookId: String,
    val chapterIndex: Int,
    val pageIndex: Int = 0,
    val label: String,
    val excerpt: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "library_progress")
data class LibraryProgressEntity(
    @PrimaryKey val bookId: String,
    val lastChapterIndex: Int = 0,
    val lastPageIndex: Int = 0,
    val scrollOffset: Int = 0,
    val readingTimeSeconds: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "khatma_pages")
data class KhatmaPageEntity(
    @PrimaryKey val page: Int,
    val cycleNumber: Int = 1,
    val firstReadAt: Long = System.currentTimeMillis(),
    val lastReadAt: Long = System.currentTimeMillis(),
)

// ==================== V3: Riwayat Corpus, Full Hadith Collections, Dual Backups ====================

@Entity(
    tableName = "riwaya_ayahs",
    primaryKeys = ["riwayaId", "surahNumber", "ayahNumber"],
    indices = [
        androidx.room.Index(value = ["riwayaId", "surahNumber"]),
        androidx.room.Index(value = ["riwayaId", "globalNumber"]),
    ]
)
data class RiwayaAyahEntity(
    val riwayaId: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val globalNumber: Int,
    val textArabic: String,
    val source: String,
    val edition: String,
)

@Entity(
    tableName = "hadith_entries",
    primaryKeys = ["collectionId", "language", "hadithNumber"],
    indices = [
        androidx.room.Index(value = ["collectionId", "language"]),
        androidx.room.Index(value = ["collectionId", "bookName"]),
    ]
)
data class HadithEntryEntity(
    val collectionId: String,
    val language: String, // "ar", "fr", "en"
    val hadithNumber: Int,
    val arabicNumber: Int = hadithNumber,
    val bookName: String = "",
    val text: String,
    val grading: String = "",
    val source: String = "fawazahmed0/hadith-api",
)

@Entity(tableName = "hadith_collections_meta")
data class HadithCollectionMetaEntity(
    @PrimaryKey val collectionId: String,
    val titleAr: String,
    val titleLatin: String,
    val downloadedLanguages: String = "", // comma-separated e.g. "ar,fr,en"
    val totalArabicCount: Int = 0,
    val totalFrCount: Int = 0,
    val totalEnCount: Int = 0,
    val sizeBytes: Long = 0L,
    val sha256: String? = null,
    val isComplete: Boolean = false,
    val source: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "backup_snapshots")
data class BackupSnapshotEntity(
    @PrimaryKey val slot: String, // "PRIMARY" or "SECONDARY"
    val label: String,
    val destinationPath: String,
    val sizeBytes: Long,
    val sha256: String,
    val itemSummary: String,
    val includeMediaRefs: Boolean,
    val status: String, // "OK", "FAILED"
    val errorMessage: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)


