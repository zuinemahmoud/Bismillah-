package com.example

import com.example.data.catalog.IslamicRadioCatalog
import com.example.data.catalog.RadioCategory
import com.example.data.remote.OnlineBookSearchClient
import com.example.i18n.AppLanguage
import com.example.i18n.formatLocalizedSize
import com.example.i18n.pickLang
import kotlinx.coroutines.flow.first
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

    @Test
    fun radioUrlValidatorEnforcesStrictHttpsUriRules() {
        assertTrue(IslamicRadioCatalog.isValidHttpsStreamUrl("https://backup.qurango.net/radio/mix"))
        assertTrue(IslamicRadioCatalog.isValidHttpsStreamUrl("https://backup.qurango.net/radio/nourin_siddig"))
        org.junit.Assert.assertFalse(IslamicRadioCatalog.isValidHttpsStreamUrl("http://backup.qurango.net/radio/mix"))
        org.junit.Assert.assertFalse(IslamicRadioCatalog.isValidHttpsStreamUrl(""))
        org.junit.Assert.assertFalse(IslamicRadioCatalog.isValidHttpsStreamUrl("https://backup.qurango.net/radio/with space"))
        org.junit.Assert.assertFalse(IslamicRadioCatalog.isValidHttpsStreamUrl("https://user:pass@backup.qurango.net/radio/mix"))
        org.junit.Assert.assertFalse(IslamicRadioCatalog.isValidHttpsStreamUrl("https://localhost/live.mp3"))
    }

    @Test
    fun bundledRadiosExcludeBrokenStreamsAndHaveUniqueIdsAndUrls() {
        val stations = IslamicRadioCatalog.bundledStations
        assertTrue("Expected at least 40 bundled stations, got ${stations.size}", stations.size >= 40)
        assertEquals("Station IDs must be unique", stations.size, stations.map { it.id }.toSet().size)
        assertEquals(
            "Stream URLs must be unique",
            stations.size,
            stations.map { it.streamUrl.lowercase() }.toSet().size
        )
        assertTrue("All bundled stations must pass strict URI check", stations.all {
            IslamicRadioCatalog.isValidHttpsStreamUrl(it.streamUrl)
        })
        assertTrue("At least 40 bundled stations are live-probed", stations.count { it.isLiveProbed } >= 40)
        assertTrue("Must not contain cleartext-downgrading radiojar host", stations.none {
            it.streamUrl.lowercase().contains("radiojar.com")
        })
        assertTrue("Must not contain dead 404 noreen_siddiq URL", stations.none {
            it.streamUrl.lowercase().contains("noreen_siddiq")
        })
        assertTrue("Must include working replacement nourin_siddig URL", stations.any {
            it.streamUrl.lowercase().contains("nourin_siddig")
        })
    }

    @Test
    fun trilingualRadioMergePreservesDistinctNamesAndBlocksRadiojar() {
        val arJson = """
            {"radios":[
              {"id":10,"name":"إذاعة التفسير","url":"https://backup.qurango.net/radio/tafseer"},
              {"id":11,"name":"قناة محظورة","url":"https://stream.radiojar.com/0tpy1h0kxtzuv"},
              {"id":12,"name":"غير آمن","url":"http://example.com/a.mp3"}
            ]}
        """.trimIndent()
        val frJson = """
            {"radios":[
              {"id":10,"name":"Radio Tafsir","url":"https://backup.qurango.net/radio/tafseer"},
              {"id":11,"name":"Bloquee","url":"https://stream.radiojar.com/0tpy1h0kxtzuv"}
            ]}
        """.trimIndent()
        val enJson = """
            {"radios":[
              {"id":10,"name":"Tafsir Radio","url":"https://backup.qurango.net/radio/tafseer"}
            ]}
        """.trimIndent()

        val merged = IslamicRadioCatalog.parseAndMergeMp3QuranJson(arJson, frJson, enJson, AppLanguage.FR)
        assertEquals(1, merged.size)
        val st = merged.first()
        assertEquals("mp3q_10", st.id)
        assertEquals("إذاعة التفسير", st.nameAr)
        assertEquals("Radio Tafsir", st.nameFr)
        assertEquals("Tafsir Radio", st.nameEn)
        org.junit.Assert.assertFalse("Remote directory stations must not claim isLiveProbed", st.isLiveProbed)
    }

    @Test
    fun radioFavoritesPersistAcrossRepositoryInstances() = kotlinx.coroutines.runBlocking {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val repo1 = com.example.data.preferences.UserPreferencesRepository(context)
        repo1.toggleFavoriteRadio("mp3q_test_fav")
        val afterAdd = repo1.settingsFlow.first()
        assertTrue("mp3q_test_fav" in afterAdd.favoriteRadioIds)

        val repo2 = com.example.data.preferences.UserPreferencesRepository(context)
        val reloaded = repo2.settingsFlow.first()
        assertTrue("mp3q_test_fav" in reloaded.favoriteRadioIds)

        repo2.toggleFavoriteRadio("mp3q_test_fav")
        val afterRemove = repo2.settingsFlow.first()
        org.junit.Assert.assertFalse("mp3q_test_fav" in afterRemove.favoriteRadioIds)
    }

    @Test
    fun onlineBookUrlValidatorAndFileParserBlockTraversalAndUnsafeUrls() {
        assertTrue(OnlineBookSearchClient.isValidHttpsUrl("https://archive.org/download/book/file.txt"))
        org.junit.Assert.assertFalse(OnlineBookSearchClient.isValidHttpsUrl("http://archive.org/download/book/file.txt"))
        org.junit.Assert.assertFalse(OnlineBookSearchClient.isValidHttpsUrl("https://user:pass@archive.org/file.pdf"))
        org.junit.Assert.assertFalse(OnlineBookSearchClient.isValidHttpsUrl("https://archive.org/with space.txt"))

        val filesJson = """
            {"files":[
              {"name":"../escape.txt","size":"5000"},
              {"name":"valid_book.txt","size":"12000"}
            ]}
        """.trimIndent()
        val parsed = OnlineBookSearchClient.parseArchiveBookFilesJson("safe-id", filesJson)
        assertEquals(1, parsed.size)
        assertEquals("valid_book.txt", parsed[0].fileName)
    }

    @Test
    fun prayerCalculatorHabousAsrMethodsAndDstStayConsistent() {
        val tz = java.util.TimeZone.getTimeZone("Africa/Casablanca")
        val cal = java.util.Calendar.getInstance(tz).apply {
            set(2026, java.util.Calendar.JUNE, 21, 12, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val std = com.example.domain.PrayerTimeCalculator.calculate(
            latitude = 34.0209,
            longitude = -6.8416,
            timeZoneId = "Africa/Casablanca",
            method = com.example.domain.PrayerMethod.HABOUS_MOROCCO,
            dateCalendar = cal,
            computeTomorrow = false,
            asrJuristic = com.example.domain.AsrJuristic.STANDARD,
        )
        val hanafi = com.example.domain.PrayerTimeCalculator.calculate(
            latitude = 34.0209,
            longitude = -6.8416,
            timeZoneId = "Africa/Casablanca",
            method = com.example.domain.PrayerMethod.HABOUS_MOROCCO,
            dateCalendar = cal,
            computeTomorrow = false,
            asrJuristic = com.example.domain.AsrJuristic.HANAFI,
        )
        assertTrue(std.fajrMillis < std.sunriseMillis)
        assertTrue(std.sunriseMillis < std.dhuhrMillis)
        assertTrue(std.dhuhrMillis < std.asrMillis)
        assertTrue(std.asrMillis < hanafi.asrMillis)
        assertTrue(hanafi.asrMillis < std.maghribMillis)
        assertTrue(std.maghribMillis < std.ishaMillis)
        val asrDiffMin = (hanafi.asrMillis - std.asrMillis) / 60_000L
        assertTrue("Expected Hanafi Asr 30-90 min later than Standard, got $asrDiffMin", asrDiffMin in 30L..90L)

        // Compare two days across a European DST transition (Paris, Mar 28 vs Mar 30, 2026)
        val parisTz = java.util.TimeZone.getTimeZone("Europe/Paris")
        val beforeDst = java.util.Calendar.getInstance(parisTz).apply {
            set(2026, java.util.Calendar.MARCH, 28, 12, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val afterDst = java.util.Calendar.getInstance(parisTz).apply {
            set(2026, java.util.Calendar.MARCH, 30, 12, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val tBefore = com.example.domain.PrayerTimeCalculator.calculate(
            48.8566, 2.3522, "Europe/Paris", com.example.domain.PrayerMethod.MWL, dateCalendar = beforeDst, computeTomorrow = false
        )
        val tAfter = com.example.domain.PrayerTimeCalculator.calculate(
            48.8566, 2.3522, "Europe/Paris", com.example.domain.PrayerMethod.MWL, dateCalendar = afterDst, computeTomorrow = false
        )
        val dhuhrHourBefore = java.util.Calendar.getInstance(parisTz).apply { timeInMillis = tBefore.dhuhrMillis }.get(java.util.Calendar.HOUR_OF_DAY)
        val dhuhrHourAfter = java.util.Calendar.getInstance(parisTz).apply { timeInMillis = tAfter.dhuhrMillis }.get(java.util.Calendar.HOUR_OF_DAY)
        assertEquals("Paris Dhuhr should shift by +1h wall clock after spring DST", dhuhrHourBefore + 1, dhuhrHourAfter)
    }

    @Test
    fun eventRemindersRespectExplicitCityTimezone() {
        val nowMs = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            set(2026, java.util.Calendar.JUNE, 21, 5, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis
        val settings = com.example.data.preferences.UserSettings(eventRemindFastingDays = true)
        val riyadhEvents = com.example.service.PrayerAlarmScheduler.computeEventReminders(settings, nowMs, "Asia/Riyadh")
        assertTrue(riyadhEvents.all { it.triggerAtMs > nowMs })
    }
}
