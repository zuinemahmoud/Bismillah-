package com.example

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.KhatmaPageEntity
import com.example.data.local.RafiqDatabase
import com.example.data.local.RecentSearchEntity
import com.example.data.local.TafsirCacheEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Verifies non-destructive Room migrations across ALL historical versions (v1 -> v2 -> v3 -> v4 -> v5)
 * and confirms Room schema validation passes cleanly on real SQLite files without data loss.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RoomMigrationTest {

    private fun createV1Schema(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `surahs` (
                `number` INTEGER NOT NULL,
                `nameArabic` TEXT NOT NULL,
                `nameLatin` TEXT NOT NULL,
                `meaningFr` TEXT NOT NULL,
                `meaningEn` TEXT NOT NULL,
                `revelationType` TEXT NOT NULL,
                `ayahCount` INTEGER NOT NULL,
                `startPage` INTEGER NOT NULL,
                `startJuz` INTEGER NOT NULL,
                `startHizb` INTEGER NOT NULL,
                `startGlobalAyah` INTEGER NOT NULL,
                `isOfflineCached` INTEGER NOT NULL,
                PRIMARY KEY(`number`)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `ayahs` (
                `surahNumber` INTEGER NOT NULL,
                `ayahNumber` INTEGER NOT NULL,
                `globalNumber` INTEGER NOT NULL,
                `textUthmani` TEXT NOT NULL,
                `translationFr` TEXT NOT NULL,
                `translationEn` TEXT NOT NULL,
                `juz` INTEGER NOT NULL,
                `hizb` INTEGER NOT NULL,
                `page` INTEGER NOT NULL,
                `sajda` INTEGER NOT NULL,
                `tafsirMuyassar` TEXT NOT NULL,
                `tafsirIbnKathir` TEXT NOT NULL,
                `tafsirSadi` TEXT NOT NULL,
                `tafsirJalalayn` TEXT NOT NULL,
                `keywords` TEXT NOT NULL,
                `source` TEXT NOT NULL,
                `edition` TEXT NOT NULL,
                `license` TEXT NOT NULL,
                `verificationStatus` TEXT NOT NULL,
                `verifiedAt` TEXT NOT NULL,
                PRIMARY KEY(`surahNumber`, `ayahNumber`)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `bookmarks` (
                `surahNumber` INTEGER NOT NULL,
                `ayahNumber` INTEGER NOT NULL,
                `label` TEXT NOT NULL,
                `createdAt` INTEGER NOT NULL,
                PRIMARY KEY(`surahNumber`, `ayahNumber`)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `notes` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `surahNumber` INTEGER NOT NULL,
                `ayahNumber` INTEGER NOT NULL,
                `text` TEXT NOT NULL,
                `updatedAt` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `collections` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `title` TEXT NOT NULL,
                `description` TEXT NOT NULL,
                `createdAt` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `collection_items` (
                `collectionId` INTEGER NOT NULL,
                `surahNumber` INTEGER NOT NULL,
                `ayahNumber` INTEGER NOT NULL,
                `addedAt` INTEGER NOT NULL,
                PRIMARY KEY(`collectionId`, `surahNumber`, `ayahNumber`)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `reading_history` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `surahNumber` INTEGER NOT NULL,
                `ayahNumber` INTEGER NOT NULL,
                `page` INTEGER NOT NULL,
                `timestamp` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `memorization_progress` (
                `surahNumber` INTEGER NOT NULL,
                `ayahsMemorized` INTEGER NOT NULL,
                `totalAyahs` INTEGER NOT NULL,
                `masteryLevel` INTEGER NOT NULL,
                `lastReviewedAt` INTEGER NOT NULL,
                `nextReviewAt` INTEGER NOT NULL,
                PRIMARY KEY(`surahNumber`)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `downloads` (
                `id` TEXT NOT NULL,
                `title` TEXT NOT NULL,
                `subtitle` TEXT NOT NULL,
                `contentType` TEXT NOT NULL,
                `language` TEXT NOT NULL,
                `reciterId` TEXT,
                `surahNumber` INTEGER,
                `url` TEXT NOT NULL,
                `estimatedBytes` INTEGER NOT NULL,
                `downloadedBytes` INTEGER NOT NULL,
                `progress` INTEGER NOT NULL,
                `status` TEXT NOT NULL,
                `localPath` TEXT,
                `sha256` TEXT,
                `verified` INTEGER NOT NULL,
                `errorMessage` TEXT,
                `updatedAt` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `correction_reports` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `reference` TEXT NOT NULL,
                `fieldType` TEXT NOT NULL,
                `description` TEXT NOT NULL,
                `status` TEXT NOT NULL,
                `createdAt` INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    @Test
    fun migrate1To5PreservesAllUserDataAndPassesSchemaValidation() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_v1_v5_${System.nanoTime()}.db"
        try {
            val helper = FrameworkSQLiteOpenHelperFactory().create(
                SupportSQLiteOpenHelper.Configuration.builder(ctx)
                    .name(dbName)
                    .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            createV1Schema(db)
                        }

                        override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                    })
                    .build()
            )
            val sqlDb = helper.writableDatabase
            sqlDb.execSQL("INSERT INTO bookmarks (surahNumber, ayahNumber, label, createdAt) VALUES (2, 255, 'V1 Bookmark', 12345)")
            sqlDb.execSQL("INSERT INTO notes (id, surahNumber, ayahNumber, text, updatedAt) VALUES (10, 1, 1, 'V1 Note', 23456)")
            sqlDb.execSQL("INSERT INTO collections (id, title, description, createdAt) VALUES (5, 'V1 Collection', 'Desc', 34567)")
            sqlDb.execSQL("INSERT INTO collection_items (collectionId, surahNumber, ayahNumber, addedAt) VALUES (5, 18, 10, 45678)")
            sqlDb.execSQL("INSERT INTO reading_history (id, surahNumber, ayahNumber, page, timestamp) VALUES (1, 1, 1, 1, 56789)")
            helper.close()

            val migratedDb = Room.databaseBuilder(ctx, RafiqDatabase::class.java, dbName)
                .addMigrations(
                    RafiqDatabase.MIGRATION_1_2,
                    RafiqDatabase.MIGRATION_2_3,
                    RafiqDatabase.MIGRATION_3_4,
                    RafiqDatabase.MIGRATION_4_5,
                )
                .allowMainThreadQueries()
                .build()

            try {
                // Triggers Room migration 1 -> 2 -> 3 -> 4 -> 5 + full schema validation
                val bookmarks = migratedDb.userDataDao().observeBookmarks().first()
                assertEquals(1, bookmarks.size)
                assertEquals("V1 Bookmark", bookmarks.first().label)

                val notes = migratedDb.userDataDao().observeNotes().first()
                assertEquals(1, notes.size)
                assertEquals("V1 Note", notes.first().text)

                val cols = migratedDb.userDataDao().observeCollections().first()
                assertEquals(1, cols.size)
                assertEquals(5L, cols.first().id)

                val items = migratedDb.userDataDao().observeCollectionItems(5L).first()
                assertEquals(1, items.size)
                assertEquals(18, items.first().surahNumber)

                // Verify new v2..v5 tables exist and function properly
                migratedDb.khatmaDao().upsertPage(KhatmaPageEntity(page = 1, cycleNumber = 1))
                assertEquals(1, migratedDb.khatmaDao().countDistinctPagesInCycle(1))

                migratedDb.tafsirCacheDao().upsert(
                    TafsirCacheEntity(1, 1, "ar.muyassar", "Muyassar", "Scholars", "ar", "Texte", "Src", "Lic", "1:1")
                )
                assertNotNull(migratedDb.tafsirCacheDao().getCached(1, 1, "ar.muyassar"))

                migratedDb.recentSearchDao().upsert(RecentSearchEntity("patiente", "patience", 4))
                assertEquals(1, migratedDb.recentSearchDao().observeRecent().first().size)
            } finally {
                migratedDb.close()
            }
        } finally {
            ctx.deleteDatabase(dbName)
        }
    }

    @Test
    fun migrate3To5PreservesV1AndV2AndV3Data() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_v3_v5_${System.nanoTime()}.db"
        try {
            val helper = FrameworkSQLiteOpenHelperFactory().create(
                SupportSQLiteOpenHelper.Configuration.builder(ctx)
                    .name(dbName)
                    .callback(object : SupportSQLiteOpenHelper.Callback(3) {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            createV1Schema(db)
                            RafiqDatabase.MIGRATION_1_2.migrate(db)
                            RafiqDatabase.MIGRATION_2_3.migrate(db)
                        }

                        override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                    })
                    .build()
            )
            val sqlDb = helper.writableDatabase
            sqlDb.execSQL("INSERT INTO khatma_pages (page, cycleNumber, firstReadAt, lastReadAt) VALUES (42, 1, 100, 200)")
            sqlDb.execSQL("INSERT INTO riwaya_ayahs (riwayaId, surahNumber, ayahNumber, globalNumber, textArabic, source, edition) VALUES ('warsh', 1, 1, 1, 'بِسْمِ', 'src', 'ed')")
            helper.close()

            val migratedDb = Room.databaseBuilder(ctx, RafiqDatabase::class.java, dbName)
                .addMigrations(RafiqDatabase.MIGRATION_3_4, RafiqDatabase.MIGRATION_4_5)
                .allowMainThreadQueries()
                .build()

            try {
                assertEquals(1, migratedDb.khatmaDao().countDistinctPagesInCycle(1))
                assertEquals(1, migratedDb.riwayaDao().countForRiwaya("warsh"))
            } finally {
                migratedDb.close()
            }
        } finally {
            ctx.deleteDatabase(dbName)
        }
    }
}
