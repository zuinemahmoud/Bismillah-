package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.ai.OpenAiCompatibleClient
import com.example.data.backup.BackupManager
import com.example.data.catalog.HadithCatalog
import com.example.data.catalog.QuranCatalog
import com.example.data.catalog.RiwayaCatalog
import com.example.data.local.BookmarkEntity
import com.example.data.local.NoteEntity
import com.example.data.local.QuranAssetLoader
import com.example.data.local.RafiqDatabase
import com.example.data.preferences.UserSettings
import com.example.data.remote.ShamelaMcpClient
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import java.util.zip.GZIPInputStream

/**
 * V9/V10 comprehensive offline integrity & unit tests:
 *  - Verifies ALL 114 surahs and ALL 6,236 ayahs in bundled Hafs & Warsh assets via AssetManager (with GZIP/stripped JSON detection) + File fallback
 *  - Verifies FR & EN translation coverage (6,236 non-blank entries each, aligned 1:1 .. 114:6)
 *  - Verifies Room persistence across DB reopen without data loss
 *  - Verifies HadithCatalog honesty (no fabricated FR for Tirmidhi; SAMPLE_ONLY properly labeled)
 *  - Verifies Shamela MCP real response parsing (shamela_find & shamela_open)
 *  - Verifies OpenAiCompatibleClient URL security & transient failover classification
 *  - Verifies BackupManager serialization never leaks API keys & computes stable SHA-256
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RafiqV9Test {

    private fun readAssetJson(filename: String): JSONObject {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val assetCandidates = listOfNotNull(
            filename.removeSuffix(".gz").takeIf { it != filename },
            filename,
        )
        for (candidate in assetCandidates) {
            val stream = runCatching { ctx.assets.open(candidate) }.getOrNull()
            if (stream != null) {
                stream.use { return decodeMaybeGzipJson(it) }
            }
        }

        val diskCandidates = listOf(
            File("src/main/assets/$filename"),
            File("app/src/main/assets/$filename"),
        )
        val file = diskCandidates.firstOrNull { it.exists() }
            ?: error("Asset $filename not found in Android AssetManager or disk from cwd=${File(".").absolutePath}")
        FileInputStream(file).use { return decodeMaybeGzipJson(it) }
    }

    private fun decodeMaybeGzipJson(rawStream: InputStream): JSONObject {
        val buffered = BufferedInputStream(rawStream, 8192)
        buffered.mark(4)
        val b0 = buffered.read()
        val b1 = buffered.read()
        buffered.reset()
        val isGzip = (b0 == 0x1F && b1 == 0x8B)
        val stream = if (isGzip) GZIPInputStream(buffered) else buffered
        val raw = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        return JSONObject(raw)
    }

    @Test
    fun quranHafsBundledAssetHasAll114SurahsAnd6236Ayahs() {
        val json = readAssetJson("quran_hafs.json.gz")
        val ayahs = json.optJSONArray("ayahs")
        assertNotNull("Expected 'ayahs' array in quran_hafs.json.gz", ayahs)
        assertEquals(6236, ayahs!!.length())

        val seenKeys = HashSet<String>(6236)
        val countBySurah = HashMap<Int, Int>(114)
        for (i in 0 until ayahs.length()) {
            val row = ayahs.getJSONArray(i)
            val sNum = row.getInt(0)
            val aNum = row.getInt(1)
            val gNum = row.getInt(2)
            val text = row.getString(7)
            assertEquals("Global number mismatch at index $i", i + 1, gNum)
            assertTrue("Blank Hafs text at $sNum:$aNum", text.isNotBlank())
            assertTrue("Duplicate Hafs key $sNum:$aNum", seenKeys.add("$sNum:$aNum"))
            countBySurah[sNum] = (countBySurah[sNum] ?: 0) + 1
        }
        assertEquals(114, countBySurah.size)
        for (sNum in 1..114) {
            val expectedCount = QuranCatalog.surahByNumber(sNum)!!.ayahCount
            assertEquals("Mismatch ayah count for Hafs surah $sNum", expectedCount, countBySurah[sNum])
        }
        // Check first (1:1) and last (114:6)
        assertTrue(ayahs.getJSONArray(0).getString(7).contains("بِسْمِ"))
        assertEquals(114, ayahs.getJSONArray(6235).getInt(0))
        assertEquals(6, ayahs.getJSONArray(6235).getInt(1))
    }

    @Test
    fun quranWarshBundledAssetHasAll114SurahsAnd6236Ayahs() {
        val json = readAssetJson("quran_warsh.json.gz")
        val ayahs = json.optJSONArray("ayahs")
        assertNotNull("Expected 'ayahs' array in quran_warsh.json.gz", ayahs)
        assertEquals(6236, ayahs!!.length())

        val countBySurah = HashMap<Int, Int>(114)
        val seenKeys = HashSet<String>(6236)
        for (i in 0 until ayahs.length()) {
            val row = ayahs.getJSONArray(i)
            val ch = row.getInt(0)
            val v = row.getInt(1)
            val g = row.getInt(2)
            val text = row.getString(3)
            assertEquals("Warsh global number mismatch at index $i", i + 1, g)
            assertTrue("Blank Warsh text at $ch:$v", text.isNotBlank())
            assertTrue("Duplicate Warsh key $ch:$v", seenKeys.add("$ch:$v"))
            countBySurah[ch] = (countBySurah[ch] ?: 0) + 1
        }
        assertEquals(114, countBySurah.size)
        for (sNum in 1..114) {
            val expectedCount = QuranCatalog.surahByNumber(sNum)!!.ayahCount
            assertEquals("Mismatch ayah count for Warsh surah $sNum", expectedCount, countBySurah[sNum])
        }
        assertTrue(ayahs.getJSONArray(0).getString(3).contains("بِسْمِ"))
        assertEquals(114, ayahs.getJSONArray(6235).getInt(0))
        assertEquals(6, ayahs.getJSONArray(6235).getInt(1))
    }

    @Test
    fun quranTranslationsFrAndEnCover6236Ayahs() {
        listOf("quran_fr_hamidullah.json.gz", "quran_en_sahih.json.gz").forEach { file ->
            val obj = readAssetJson(file)
            val texts = obj.optJSONArray("texts")
            assertNotNull("Expected 'texts' array in $file", texts)
            assertEquals("Expected 6236 translations in $file", 6236, texts!!.length())
            for (i in 0 until texts.length()) {
                assertTrue("Blank translation in $file at index $i", texts.getString(i).isNotBlank())
            }
            assertTrue("First entry in $file invalid", texts.getString(0).length > 10)
            assertTrue("Last entry in $file invalid", texts.getString(6235).length > 10)
        }
    }

    @Test
    fun quranCorporaPersistAcrossRoomDatabaseReopen() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "test_quran_persist_${System.nanoTime()}.db"
        try {
            val db1 = Room.databaseBuilder(ctx, RafiqDatabase::class.java, dbName)
                .allowMainThreadQueries()
                .build()
            runBlocking {
                QuranAssetLoader(ctx, db1.quranDao(), db1.riwayaDao()).ensureCompleteOfflineQuran()
                assertEquals(6236, db1.quranDao().totalCachedAyahs())
                assertEquals(6236, db1.riwayaDao().countForRiwaya(RiwayaCatalog.WARSH_ID))
            }
            db1.close()

            val db2 = Room.databaseBuilder(ctx, RafiqDatabase::class.java, dbName)
                .allowMainThreadQueries()
                .build()
            runBlocking {
                assertEquals(6236, db2.quranDao().totalCachedAyahs())
                assertEquals(6236, db2.riwayaDao().countForRiwaya(RiwayaCatalog.WARSH_ID))
                val last = db2.quranDao().getAyah(114, 6)
                assertNotNull(last)
                assertTrue(last!!.translationFr.isNotBlank())
                assertTrue(last.translationEn.isNotBlank())
            }
            db2.close()
        } finally {
            ctx.deleteDatabase(dbName)
        }
    }

    @Test
    fun riwayaAndHadithCatalogsAreHonest() {
        assertEquals("BUNDLED_OFFLINE", RiwayaCatalog.byId("hafs").availability)
        assertEquals("BUNDLED_OFFLINE", RiwayaCatalog.byId("warsh").availability)
        assertTrue(RiwayaCatalog.allRiwayat.size >= 8)

        val tirmidhi = HadithCatalog.byId("tirmidhi")!!
        assertFalse("Tirmidhi must not claim FR edition unavailable on CDN", tirmidhi.availableLanguages.contains("fr"))
        assertTrue(tirmidhi.availableLanguages.contains("ar"))

        listOf("riyad", "bulugh", "adab").forEach { id ->
            val col = HadithCatalog.byId(id)!!
            assertEquals("$id must stay labeled SAMPLE_ONLY", "SAMPLE_ONLY", col.availability)
        }
        assertTrue(HadithCatalog.downloadableCollections.size >= 10)
    }

    @Test
    fun shamelaMcpParserHandlesRealFindAndOpenPayloads() {
        val findJson = JSONObject(
            """
            {
              "evidence": {
                "sources": [
                  {
                    "book_id": 145,
                    "page_id": 23,
                    "text": "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ",
                    "citation": { "markdown": "[صحيح البخاري](https://shamela.ws/book/145/23)" },
                    "navigation": { "previous_page_id": 22, "next_page_id": 24 }
                  }
                ]
              }
            }
            """.trimIndent()
        )
        val hits = ShamelaMcpClient.parseFindResponse(findJson)
        assertEquals(1, hits.size)
        assertEquals(145, hits[0].bookId)
        assertEquals(23, hits[0].pageId)
        assertEquals("صحيح البخاري", hits[0].citationLabel)
        assertEquals(22, hits[0].prevPageId)
        assertEquals(24, hits[0].nextPageId)

        val openJson = JSONObject(
            """
            {
              "book_id": 145,
              "page_id": 23,
              "text": "النص الكامل للصفحة",
              "citation": { "markdown": "[صحيح البخاري ص23](https://shamela.ws/book/145/23)" },
              "navigation": { "previous_page_id": 22, "next_page_id": 24 }
            }
            """.trimIndent()
        )
        val page = ShamelaMcpClient.parseOpenResponse(145, 23, openJson)
        assertEquals("النص الكامل للصفحة", page.text)
        assertEquals("https://shamela.ws/book/145/23", page.citationUrl)
    }

    @Test
    fun openAiClientValidatesHttpsAndClassifiesTransientErrors() {
        val client = OpenAiCompatibleClient()
        assertTrue(client.validateEndpointUrl("https://api.example.com/v1", "/chat/completions").isSuccess)
        assertTrue(client.validateEndpointUrl("http://192.168.1.50:11434/v1", "chat/completions").isSuccess)
        assertTrue(client.validateEndpointUrl("http://localhost:8080/v1", "/chat/completions").isSuccess)
        assertTrue(client.validateEndpointUrl("http://remote.example.com/v1", "/chat/completions").isFailure)
        assertTrue(client.validateEndpointUrl("ftp://example.com", "/chat/completions").isFailure)

        assertTrue(OpenAiCompatibleClient.isTransientHttpStatus(429))
        assertTrue(OpenAiCompatibleClient.isTransientHttpStatus(503))
        assertTrue(OpenAiCompatibleClient.isTransientHttpStatus(504))
        assertFalse(OpenAiCompatibleClient.isTransientHttpStatus(400))
        assertFalse(OpenAiCompatibleClient.isTransientHttpStatus(401))
        assertFalse(OpenAiCompatibleClient.isTransientHttpStatus(403))
        assertFalse(OpenAiCompatibleClient.isTransientHttpStatus(404))

        val parsed = OpenAiCompatibleClient.parseChatCompletionText(
            """{"choices":[{"message":{"content":"  Wa alaykum as-salam  "}}]}"""
        )
        assertEquals("Wa alaykum as-salam", parsed)
    }

    @Test
    fun backupSerializationExcludesSecretsAndProducesStableSha256() {
        val payload = BackupManager.serializePayload(
            settings = UserSettings(activeRiwayaId = "warsh", lastSurah = 2, lastAyah = 255),
            bookmarks = listOf(BookmarkEntity(surahNumber = 2, ayahNumber = 255, label = "Ayat al-Kursi", createdAt = 1L)),
            notes = listOf(NoteEntity(id = 1L, surahNumber = 1, ayahNumber = 1, text = "Note test", updatedAt = 1L)),
            collections = emptyList(),
            collectionItems = emptyList(),
            history = emptyList(),
            memorization = emptyList(),
            libraryBookmarks = emptyList(),
            libraryProgress = emptyList(),
            mediaRefs = listOf("audio/ar.alafasy/1.mp3")
        )
        val raw = payload.toString()
        assertFalse("Backup must never include apiKey", raw.contains("apiKey", ignoreCase = true))
        assertFalse("Backup must never include secret/token", raw.contains("Bearer", ignoreCase = true))
        assertTrue(raw.contains("warsh"))
        assertTrue(raw.contains("Ayat al-Kursi"))

        val h1 = BackupManager.sha256Hex(raw.toByteArray(Charsets.UTF_8))
        val h2 = BackupManager.sha256Hex(raw.toByteArray(Charsets.UTF_8))
        assertEquals(64, h1.length)
        assertEquals(h1, h2)
    }
}
