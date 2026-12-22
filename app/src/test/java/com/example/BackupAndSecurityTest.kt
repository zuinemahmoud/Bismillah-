package com.example

import android.content.Context
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.ai.ApiKeyStore
import com.example.data.backup.BackupManager
import com.example.data.library.BookImporter
import com.example.data.local.BookmarkEntity
import com.example.data.local.CollectionEntity
import com.example.data.local.CollectionItemEntity
import com.example.data.local.DownloadItemEntity
import com.example.data.local.KhatmaPageEntity
import com.example.data.local.LibraryBookmarkEntity
import com.example.data.local.LibraryProgressEntity
import com.example.data.local.MemorizationProgressEntity
import com.example.data.local.NoteEntity
import com.example.data.local.RafiqDatabase
import com.example.data.local.ReadingHistoryEntity
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.PodcastRssParser
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BackupAndSecurityTest {

    @Test
    fun backupRoundtripRestoresAllEntitiesRemapsCollectionsAndIsIdempotent() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(ctx, RafiqDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val prefs = UserPreferencesRepository(ctx)
        val mgr = BackupManager(ctx, db, db.backupDao(), db.userDataDao(), db.libraryDao(), prefs)

        try {
            // Seed settings & non-trivial data where collection ID != 1
            prefs.setActiveRiwaya("warsh")
            prefs.setArabicFontSize(34f)
            prefs.setCity("casablanca")

            db.userDataDao().insertBookmark(BookmarkEntity(2, 255, "Ayat al-Kursi", 1000L))
            db.userDataDao().upsertNote(NoteEntity(surahNumber = 2, ayahNumber = 255, text = "Note importante", updatedAt = 2000L))

            val tempColId = db.userDataDao().insertCollection(CollectionEntity(title = "À supprimer"))
            val keptColId = db.userDataDao().insertCollection(CollectionEntity(title = "Tafsir favori", description = "Mes notes"))
            db.userDataDao().deleteCollection(tempColId)
            db.userDataDao().addToCollection(CollectionItemEntity(collectionId = keptColId, surahNumber = 18, ayahNumber = 10, addedAt = 3000L))

            db.userDataDao().addHistory(ReadingHistoryEntity(surahNumber = 36, ayahNumber = 1, page = 440, timestamp = 4000L))
            db.khatmaDao().upsertPage(KhatmaPageEntity(page = 1, cycleNumber = 1, firstReadAt = 100L, lastReadAt = 200L))
            db.khatmaDao().upsertPage(KhatmaPageEntity(page = 440, cycleNumber = 1, firstReadAt = 300L, lastReadAt = 400L))
            db.userDataDao().upsertMemorization(MemorizationProgressEntity(surahNumber = 112, ayahsMemorized = 4, totalAyahs = 4, masteryLevel = 5))
            db.libraryDao().insertBookmark(LibraryBookmarkEntity(bookId = "nawawi_40", chapterIndex = 0, pageIndex = 1, label = "Hadith 1"))
            db.libraryDao().upsertProgress(LibraryProgressEntity(bookId = "nawawi_40", lastChapterIndex = 2, lastPageIndex = 1, readingTimeSeconds = 120L))
            db.downloadDao().upsertDownload(
                DownloadItemEntity(
                    id = "surah_ar.alafasy_1",
                    title = "Al-Fatiha",
                    subtitle = "Audio",
                    contentType = "SURAH_AUDIO",
                    language = "ar",
                    url = "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/1.mp3",
                    estimatedBytes = 1024L,
                    downloadedBytes = 1024L,
                    progress = 100,
                    status = "COMPLETED",
                )
            )

            val snap = mgr.createInternalBackup(BackupManager.SLOT_PRIMARY, includeMediaRefs = true).getOrThrow()
            assertEquals("OK", snap.status)
            assertEquals(64, snap.sha256.length)

            val preview = mgr.inspectInternalSlot(BackupManager.SLOT_PRIMARY).getOrThrow()
            assertEquals(snap.sha256, preview.sha256)
            assertTrue(preview.rawEnvelope.contains("Tafsir favori"))
            assertFalse(preview.rawEnvelope.contains("enc_api_key"))

            // Wipe local state & alter prefs to simulate device change
            db.userDataDao().clearCollectionItems()
            db.userDataDao().clearCollections()
            db.userDataDao().clearBookmarks()
            db.userDataDao().clearNotes()
            db.userDataDao().clearHistory()
            db.khatmaDao().clearAll()
            db.libraryDao().clearAllBookmarks()
            prefs.setActiveRiwaya("hafs")
            prefs.setCity("paris")

            // Restore TWICE to verify idempotency and new collection ID remapping
            val msg1 = mgr.restoreFromInternalSlot(BackupManager.SLOT_PRIMARY).getOrThrow()
            val msg2 = mgr.restoreFromInternalSlot(BackupManager.SLOT_PRIMARY).getOrThrow()
            assertTrue(msg1.contains("SHA-256 vérifié"))
            assertTrue(msg2.contains("1/1 médias vérifiés"))

            val restoredBm = db.userDataDao().observeBookmarks().first()
            assertEquals(1, restoredBm.size)
            assertEquals(255, restoredBm.first().ayahNumber)

            val restoredNotes = db.userDataDao().observeNotes().first()
            assertEquals(1, restoredNotes.size)
            assertEquals("Note importante", restoredNotes.first().text)

            val restoredCols = db.userDataDao().observeCollections().first()
            assertEquals(1, restoredCols.size)
            val newColId = restoredCols.first().id
            val restoredItems = db.userDataDao().observeCollectionItems(newColId).first()
            assertEquals(1, restoredItems.size)
            assertEquals(18, restoredItems.first().surahNumber)

            assertEquals(2, db.khatmaDao().countDistinctPagesInCycle(1))
            assertEquals(1, db.userDataDao().observeHistory().first().size)
            assertEquals(1, db.libraryDao().observeBookmarksForBook("nawawi_40").first().size)

            val restoredSettings = prefs.settingsFlow.first()
            assertEquals("warsh", restoredSettings.activeRiwayaId)
            assertEquals("casablanca", restoredSettings.selectedCityId)
            assertEquals(34f, restoredSettings.arabicFontSizeSp, 0.01f)
        } finally {
            db.close()
        }
    }

    @Test
    fun backupRestoreFailsClosedOnMissingOrTamperedSha256WithoutMutatingState() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(ctx, RafiqDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val prefs = UserPreferencesRepository(ctx)
        val mgr = BackupManager(ctx, db, db.backupDao(), db.userDataDao(), db.libraryDao(), prefs)

        try {
            db.userDataDao().insertBookmark(BookmarkEntity(1, 1, "SentinelKeep", 999L))
            val validBuilt = mgr.buildBackupEnvelope(includeMediaRefs = false)
            val validJson = JSONObject(validBuilt.fullJson)

            // 1. Missing sha256
            val noHash = JSONObject(validJson.toString()).apply { remove("sha256") }.toString()
            assertTrue(mgr.restoreFromJson(noHash).isFailure)

            // 2. Short invalid sha256
            val shortHash = JSONObject(validJson.toString()).apply { put("sha256", "abcd1234") }.toString()
            assertTrue(mgr.restoreFromJson(shortHash).isFailure)

            // 3. Tampered payload
            val tampered = JSONObject(validJson.toString()).apply {
                getJSONObject("payload").getJSONObject("preferences").put("selectedCityId", "tampered")
            }.toString()
            assertTrue(mgr.restoreFromJson(tampered).isFailure)

            // 4. Unsupported schema version
            val badVer = JSONObject(validJson.toString()).apply { put("schemaVersion", 99) }.toString()
            assertTrue(mgr.restoreFromJson(badVer).isFailure)

            // Sentinel bookmark MUST still be intact
            val bm = db.userDataDao().observeBookmarks().first()
            assertEquals(1, bm.size)
            assertEquals("SentinelKeep", bm.first().label)
        } finally {
            db.close()
        }
    }

    @Test
    fun xmlAndEpubParsersRejectXxeAndZipSlipPayloads() = runBlocking {
        val xxeRss = """
            <?xml version="1.0" encoding="UTF-8"?>
            <!DOCTYPE rss [ <!ENTITY xxe SYSTEM "file:///etc/passwd"> ]>
            <rss version="2.0"><channel><title>&xxe;</title></channel></rss>
        """.trimIndent()
        val rssRes = PodcastRssParser.parseRssXml(xxeRss, "https://example.com/feed.xml")
        assertTrue("XXE DOCTYPE/ENTITY must be rejected", rssRes.isFailure)

        assertTrue(PodcastRssParser.validateHttpsAudioOrFeedUrl("https://cdn.example.com/feed.xml").isSuccess)
        assertTrue(PodcastRssParser.validateHttpsAudioOrFeedUrl("http://cdn.example.com/feed.xml").isFailure)

        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val importer = BookImporter(ctx)
        val tmpDir = File(ctx.cacheDir, "sec_test").apply { mkdirs() }

        // Test XML XXE in BookImporter
        val xxeXmlFile = File(tmpDir, "evil.xml")
        xxeXmlFile.writeText(
            """<?xml version="1.0"?><!DOCTYPE book [<!ENTITY e SYSTEM "file:///etc/hosts">]><book>&e;</book>"""
        )
        assertTrue(importer.importFromUri(Uri.fromFile(xxeXmlFile)).isFailure)

        // Test EPUB with Zip-Slip path traversal entry + legitimate chapter
        val epubFile = File(tmpDir, "safe_test.epub")
        ZipOutputStream(FileOutputStream(epubFile)).use { zos ->
            zos.putNextEntry(ZipEntry("../../etc/passwd.xhtml"))
            zos.write("<html><body>MALICIOUS_TRAVERSAL_SHOULD_BE_SKIPPED</body></html>".toByteArray())
            zos.closeEntry()

            zos.putNextEntry(ZipEntry("..\\win_escape.xhtml"))
            zos.write("<html><body>BACKSLASH_TRAVERSAL_SHOULD_BE_SKIPPED</body></html>".toByteArray())
            zos.closeEntry()

            zos.putNextEntry(ZipEntry("OEBPS/ch1.xhtml"))
            zos.write("<html><body><p>Kitab al-Ilm valid chapter text for testing offline EPUB import.</p></body></html>".toByteArray())
            zos.closeEntry()
        }
        val epubRes = importer.importFromUri(Uri.fromFile(epubFile)).getOrThrow()
        assertEquals("EPUB", epubRes.book.format)
        val combinedText = epubRes.chapters.joinToString("\n") { it.content }
        assertFalse(combinedText.contains("MALICIOUS_TRAVERSAL"))
        assertFalse(combinedText.contains("BACKSLASH_TRAVERSAL"))
        assertTrue(combinedText.contains("Kitab al-Ilm"))
    }

    @Test
    fun apiKeyStoreDetectsCorruptUnreadableKeystoreMaterial() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val prefs = ctx.getSharedPreferences("rafiq_ai_keystore_vault", Context.MODE_PRIVATE)
        prefs.edit().putString("enc_api_key_broken_slot", "invalidBase64Iv:invalidBase64Ciphertext").commit()

        val store = ApiKeyStore(ctx)
        assertTrue(store.isKeyUnreadable("broken_slot"))
        assertFalse(store.hasReadableApiKey("broken_slot"))
        assertFalse(store.hasApiKey("broken_slot"))
        assertEquals("", store.getMaskedPreview("broken_slot"))
    }

    @Test
    fun backupRulesExcludeKeystoreVaultAndLocalBackups() {
        val ruleFiles = listOf(
            File("src/main/res/xml/backup_rules.xml"),
            File("app/src/main/res/xml/backup_rules.xml"),
            File("src/main/res/xml/data_extraction_rules.xml"),
            File("app/src/main/res/xml/data_extraction_rules.xml"),
        ).filter { it.exists() }
        assertTrue("Expected XML backup rule files on disk", ruleFiles.isNotEmpty())
        ruleFiles.forEach { file ->
            val content = file.readText()
            assertTrue("${file.name} must exclude rafiq_ai_keystore_vault.xml", content.contains("rafiq_ai_keystore_vault.xml"))
            assertFalse("${file.name} must not contain template TODO", content.contains("TODO:"))
        }
    }
}
