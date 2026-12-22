package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        SurahEntity::class,
        AyahEntity::class,
        BookmarkEntity::class,
        NoteEntity::class,
        CollectionEntity::class,
        CollectionItemEntity::class,
        ReadingHistoryEntity::class,
        MemorizationProgressEntity::class,
        DownloadItemEntity::class,
        CorrectionReportEntity::class,
        LibraryBookEntity::class,
        LibraryChapterEntity::class,
        LibraryBookmarkEntity::class,
        LibraryProgressEntity::class,
        KhatmaPageEntity::class,
        RiwayaAyahEntity::class,
        HadithEntryEntity::class,
        HadithCollectionMetaEntity::class,
        BackupSnapshotEntity::class,
        PodcastFeedEntity::class,
        PodcastEpisodeEntity::class,
        PodcastBookmarkEntity::class,
        EncyclopediaFavoriteEntity::class,
        EncyclopediaNoteEntity::class,
        EncyclopediaProgressEntity::class,
        TafsirCacheEntity::class,
        RecentSearchEntity::class,
    ],
    version = 5,
    exportSchema = false
)
abstract class RafiqDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao
    abstract fun userDataDao(): UserDataDao
    abstract fun downloadDao(): DownloadDao
    abstract fun libraryDao(): LibraryDao
    abstract fun khatmaDao(): KhatmaDao
    abstract fun riwayaDao(): RiwayaDao
    abstract fun hadithDao(): HadithDao
    abstract fun backupDao(): BackupDao
    abstract fun podcastDao(): PodcastDao
    abstract fun encyclopediaDao(): EncyclopediaDao
    abstract fun tafsirCacheDao(): TafsirCacheDao
    abstract fun recentSearchDao(): RecentSearchDao

    companion object {
        @Volatile
        private var INSTANCE: RafiqDatabase? = null

        /**
         * Non-destructive migration from v1 to v2.
         * Preserves ALL existing user bookmarks, notes, collections, history, memorization,
         * downloads, and cached Quran/Tafsir rows while adding Universal Islamic Library
         * and distinct Khatma page tracking tables.
         */
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `library_books` (
                        `id` TEXT NOT NULL,
                        `titleAr` TEXT NOT NULL,
                        `titleLatin` TEXT NOT NULL,
                        `authorAr` TEXT NOT NULL,
                        `authorLatin` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `language` TEXT NOT NULL,
                        `sourceId` TEXT NOT NULL,
                        `sourceName` TEXT NOT NULL,
                        `edition` TEXT NOT NULL,
                        `officialUrl` TEXT NOT NULL,
                        `downloadUrl` TEXT NOT NULL,
                        `license` TEXT NOT NULL,
                        `rightsNote` TEXT NOT NULL,
                        `accessType` TEXT NOT NULL,
                        `format` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `localPath` TEXT,
                        `sha256` TEXT,
                        `fileSizeBytes` INTEGER NOT NULL,
                        `totalChapters` INTEGER NOT NULL,
                        `isDownloaded` INTEGER NOT NULL,
                        `isFavorite` INTEGER NOT NULL,
                        `verificationStatus` TEXT NOT NULL,
                        `addedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_library_books_category` ON `library_books` (`category`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_library_books_sourceId` ON `library_books` (`sourceId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_library_books_language` ON `library_books` (`language`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `library_chapters` (
                        `bookId` TEXT NOT NULL,
                        `chapterIndex` INTEGER NOT NULL,
                        `title` TEXT NOT NULL,
                        `pageLabel` TEXT NOT NULL,
                        `content` TEXT NOT NULL,
                        `charCount` INTEGER NOT NULL,
                        PRIMARY KEY(`bookId`, `chapterIndex`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_library_chapters_bookId` ON `library_chapters` (`bookId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `library_bookmarks` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `bookId` TEXT NOT NULL,
                        `chapterIndex` INTEGER NOT NULL,
                        `pageIndex` INTEGER NOT NULL,
                        `label` TEXT NOT NULL,
                        `excerpt` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_library_bookmarks_bookId` ON `library_bookmarks` (`bookId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `library_progress` (
                        `bookId` TEXT NOT NULL,
                        `lastChapterIndex` INTEGER NOT NULL,
                        `lastPageIndex` INTEGER NOT NULL,
                        `scrollOffset` INTEGER NOT NULL,
                        `readingTimeSeconds` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`bookId`)
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `khatma_pages` (
                        `page` INTEGER NOT NULL,
                        `cycleNumber` INTEGER NOT NULL,
                        `firstReadAt` INTEGER NOT NULL,
                        `lastReadAt` INTEGER NOT NULL,
                        PRIMARY KEY(`page`)
                    )
                    """.trimIndent()
                )
            }
        }

        /**
         * Non-destructive migration from v2 to v3.
         * Adds canonical riwaya_ayahs (Warsh & downloadable readings),
         * paginated hadith_entries & hadith_collections_meta, and dual backup_snapshots.
         */
        val MIGRATION_2_3: Migration = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `riwaya_ayahs` (
                        `riwayaId` TEXT NOT NULL,
                        `surahNumber` INTEGER NOT NULL,
                        `ayahNumber` INTEGER NOT NULL,
                        `globalNumber` INTEGER NOT NULL,
                        `textArabic` TEXT NOT NULL,
                        `source` TEXT NOT NULL,
                        `edition` TEXT NOT NULL,
                        PRIMARY KEY(`riwayaId`, `surahNumber`, `ayahNumber`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_riwaya_ayahs_riwayaId_surahNumber` ON `riwaya_ayahs` (`riwayaId`, `surahNumber`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_riwaya_ayahs_riwayaId_globalNumber` ON `riwaya_ayahs` (`riwayaId`, `globalNumber`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `hadith_entries` (
                        `collectionId` TEXT NOT NULL,
                        `language` TEXT NOT NULL,
                        `hadithNumber` INTEGER NOT NULL,
                        `arabicNumber` INTEGER NOT NULL,
                        `bookName` TEXT NOT NULL,
                        `text` TEXT NOT NULL,
                        `grading` TEXT NOT NULL,
                        `source` TEXT NOT NULL,
                        PRIMARY KEY(`collectionId`, `language`, `hadithNumber`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_hadith_entries_collectionId_language` ON `hadith_entries` (`collectionId`, `language`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_hadith_entries_collectionId_bookName` ON `hadith_entries` (`collectionId`, `bookName`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `hadith_collections_meta` (
                        `collectionId` TEXT NOT NULL,
                        `titleAr` TEXT NOT NULL,
                        `titleLatin` TEXT NOT NULL,
                        `downloadedLanguages` TEXT NOT NULL,
                        `totalArabicCount` INTEGER NOT NULL,
                        `totalFrCount` INTEGER NOT NULL,
                        `totalEnCount` INTEGER NOT NULL,
                        `sizeBytes` INTEGER NOT NULL,
                        `sha256` TEXT,
                        `isComplete` INTEGER NOT NULL,
                        `source` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`collectionId`)
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `backup_snapshots` (
                        `slot` TEXT NOT NULL,
                        `label` TEXT NOT NULL,
                        `destinationPath` TEXT NOT NULL,
                        `sizeBytes` INTEGER NOT NULL,
                        `sha256` TEXT NOT NULL,
                        `itemSummary` TEXT NOT NULL,
                        `includeMediaRefs` INTEGER NOT NULL,
                        `status` TEXT NOT NULL,
                        `errorMessage` TEXT,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`slot`)
                    )
                    """.trimIndent()
                )
            }
        }

        /**
         * Non-destructive migration from v3 to v4.
         * Adds Podcasts & Islamic Stories tables (feeds, episodes, bookmarks)
         * and Encyclopedia user data tables (favorites, notes, reading progress).
         */
        val MIGRATION_3_4: Migration = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `podcast_feeds` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `author` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `rssUrl` TEXT NOT NULL,
                        `coverUrl` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `language` TEXT NOT NULL,
                        `license` TEXT NOT NULL,
                        `provenance` TEXT NOT NULL,
                        `isKidsSafe` INTEGER NOT NULL,
                        `isCustom` INTEGER NOT NULL,
                        `lastSyncedAt` INTEGER NOT NULL,
                        `addedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_podcast_feeds_category` ON `podcast_feeds` (`category`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_podcast_feeds_language` ON `podcast_feeds` (`language`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `podcast_episodes` (
                        `id` TEXT NOT NULL,
                        `feedId` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `author` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `contentKind` TEXT NOT NULL,
                        `language` TEXT NOT NULL,
                        `audioUrl` TEXT NOT NULL,
                        `coverUrl` TEXT NOT NULL,
                        `durationSec` INTEGER NOT NULL,
                        `publishedAt` TEXT NOT NULL,
                        `transcriptUrl` TEXT NOT NULL,
                        `transcriptText` TEXT NOT NULL,
                        `license` TEXT NOT NULL,
                        `provenance` TEXT NOT NULL,
                        `isKidsSafe` INTEGER NOT NULL,
                        `isFavorite` INTEGER NOT NULL,
                        `lastPositionMs` INTEGER NOT NULL,
                        `lastPlayedAt` INTEGER NOT NULL,
                        `isDownloaded` INTEGER NOT NULL,
                        `localPath` TEXT,
                        `localSizeBytes` INTEGER NOT NULL,
                        `downloadStatus` TEXT NOT NULL,
                        `downloadProgress` INTEGER NOT NULL,
                        `errorMessage` TEXT,
                        `addedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_podcast_episodes_feedId` ON `podcast_episodes` (`feedId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_podcast_episodes_category` ON `podcast_episodes` (`category`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_podcast_episodes_language` ON `podcast_episodes` (`language`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_podcast_episodes_isFavorite` ON `podcast_episodes` (`isFavorite`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_podcast_episodes_isDownloaded` ON `podcast_episodes` (`isDownloaded`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `podcast_bookmarks` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `episodeId` TEXT NOT NULL,
                        `positionMs` INTEGER NOT NULL,
                        `label` TEXT NOT NULL,
                        `excerpt` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_podcast_bookmarks_episodeId` ON `podcast_bookmarks` (`episodeId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `encyclopedia_favorites` (
                        `itemId` TEXT NOT NULL,
                        `section` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`itemId`)
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `encyclopedia_notes` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `itemId` TEXT NOT NULL,
                        `noteText` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_encyclopedia_notes_itemId` ON `encyclopedia_notes` (`itemId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `encyclopedia_progress` (
                        `itemId` TEXT NOT NULL,
                        `section` TEXT NOT NULL,
                        `lastSectionIndex` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`itemId`)
                    )
                    """.trimIndent()
                )
            }
        }

        /**
         * Non-destructive migration from v4 to v5.
         * Adds persistent offline tafsir_cache and local recent_searches history.
         */
        val MIGRATION_4_5: Migration = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `tafsir_cache` (
                        `surahNumber` INTEGER NOT NULL,
                        `ayahNumber` INTEGER NOT NULL,
                        `tafsirId` TEXT NOT NULL,
                        `tafsirName` TEXT NOT NULL,
                        `author` TEXT NOT NULL,
                        `language` TEXT NOT NULL,
                        `text` TEXT NOT NULL,
                        `source` TEXT NOT NULL,
                        `license` TEXT NOT NULL,
                        `referenceLabel` TEXT NOT NULL,
                        `fetchedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`surahNumber`, `ayahNumber`, `tafsirId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `recent_searches` (
                        `normalizedQuery` TEXT NOT NULL,
                        `displayQuery` TEXT NOT NULL,
                        `resultCount` INTEGER NOT NULL,
                        `searchedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`normalizedQuery`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): RafiqDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RafiqDatabase::class.java,
                    "rafiq_islam.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

