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
    ],
    version = 2,
    exportSchema = false
)
abstract class RafiqDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao
    abstract fun userDataDao(): UserDataDao
    abstract fun downloadDao(): DownloadDao
    abstract fun libraryDao(): LibraryDao
    abstract fun khatmaDao(): KhatmaDao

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

        fun getInstance(context: Context): RafiqDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RafiqDatabase::class.java,
                    "rafiq_islam.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

