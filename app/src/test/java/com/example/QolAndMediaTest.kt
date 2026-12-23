package com.example

import com.example.data.catalog.IslamicRadioCatalog
import com.example.data.catalog.RadioCategory
import com.example.data.remote.OnlineBookSearchClient
import com.example.i18n.AppLanguage
import com.example.i18n.formatLocalizedSize
import com.example.i18n.pickLang
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class QolAndMediaTest {

    @Test
    fun pickLangReturnsStrictlyChosenLanguage() {
        assertEquals("إذاعات", pickLang(AppLanguage.AR, "إذاعات", "Radios", "Radios"))
        assertEquals("Radios", pickLang(AppLanguage.FR, "إذاعات", "Radios", "Live Radio"))
        assertEquals("Live Radio", pickLang(AppLanguage.EN, "إذاعات", "Radios", "Live Radio"))
        assertTrue(formatLocalizedSize(2L * 1024L * 1024L, AppLanguage.AR).contains("م.ب"))
        assertTrue(formatLocalizedSize(2L * 1024L * 1024L, AppLanguage.FR).contains("Mo"))
        assertTrue(formatLocalizedSize(2L * 1024L * 1024L, AppLanguage.EN).contains("MB"))
    }

    @Test
    fun radioCatalogContainsVerifiedHttpsWorldStations() {
        val stations = IslamicRadioCatalog.bundledStations
        assertTrue("Expected at least 30 bundled stations", stations.size >= 30)
        assertTrue("All stations must use HTTPS", stations.all { it.streamUrl.startsWith("https://") })
        assertTrue("All stations must have AR/FR/EN labels", stations.all {
            it.nameAr.isNotBlank() && it.nameFr.isNotBlank() && it.nameEn.isNotBlank()
        })
        assertTrue(stations.any { it.category == RadioCategory.HARAMAIN })
        assertTrue(stations.any { it.category == RadioCategory.KNOWLEDGE })
        assertTrue(stations.any { it.category == RadioCategory.TRANSLATIONS })
        assertTrue(stations.any { it.category == RadioCategory.RECITERS })
    }

    @Test
    fun mp3QuranRadioParserAcceptsHttpsAndBlocksHttp() {
        val sampleJson = """
            {
              "radios": [
                {"id": 1, "name": "إذاعة القرآن الكريم", "url": "https://backup.qurango.net/radio/mix"},
                {"id": 2, "name": "Insecure stream", "url": "http://example.com/live.mp3"},
                {"id": 3, "name": "Duplicate URL", "url": "https://backup.qurango.net/radio/mix"},
                {"id": 4, "name": "Tafsir Live", "url": "https://backup.qurango.net/radio/tafseer"}
              ]
            }
        """.trimIndent()
        val parsed = IslamicRadioCatalog.parseMp3QuranRadiosJson(sampleJson, AppLanguage.AR)
        assertEquals(2, parsed.size)
        assertTrue(parsed.all { it.streamUrl.startsWith("https://") })
        assertEquals(RadioCategory.KNOWLEDGE, parsed[1].category)
    }

    @Test
    fun archiveBookSearchParserExtractsCleanMetadata() {
        val sample = """
            {
              "response": {
                "docs": [
                  {
                    "identifier": "tafsir-ibn-kathir-ar",
                    "title": ["تفسير ابن كثير"],
                    "creator": ["ابن كثير"],
                    "description": "<p>تفسير <b>القرآن</b> العظيم</p>",
                    "language": ["ara"],
                    "licenseurl": "https://creativecommons.org/publicdomain/mark/1.0/"
                  },
                  {
                    "identifier": "../evil-id",
                    "title": "Blocked"
                  }
                ]
              }
            }
        """.trimIndent()
        val results = OnlineBookSearchClient.parseArchiveBookSearchJson(sample)
        assertEquals(1, results.size)
        assertEquals("tafsir-ibn-kathir-ar", results[0].identifier)
        assertEquals("تفسير القرآن العظيم", results[0].description)
        assertTrue(results[0].detailsUrl.startsWith("https://archive.org/details/"))
    }

    @Test
    fun archiveBookFilesParserPrefersLightweightTxtAndEnforcesCap() {
        val sample = """
            {
              "files": [
                {"name": "book.pdf", "size": "15000000"},
                {"name": "huge.pdf", "size": "90000000"},
                {"name": "book.epub", "size": "2500000"},
                {"name": "book_djvu.txt", "size": "900000"},
                {"name": "ignored.zip", "size": "100000"}
              ]
            }
        """.trimIndent()
        val files = OnlineBookSearchClient.parseArchiveBookFilesJson("my-book", sample)
        assertEquals(3, files.size)
        assertEquals("TXT", files[0].format)
        assertEquals("EPUB", files[1].format)
        assertEquals("PDF", files[2].format)
        assertTrue(files.all { it.downloadUrl.startsWith("https://archive.org/download/") })
        assertTrue(files.all { it.sizeBytes <= OnlineBookSearchClient.MAX_BOOK_BYTES })
    }
}
