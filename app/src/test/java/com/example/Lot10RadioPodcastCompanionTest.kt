package com.example

import com.example.data.catalog.IslamicRadioCatalog
import com.example.data.catalog.PodcastCatalog
import com.example.data.catalog.RadioCategory
import com.example.domain.DailyPrayerTimes
import com.example.domain.PrayerMethod
import com.example.domain.PropheticCompanionModel
import com.example.domain.PropheticCompanionModel.PropheticMoment
import com.example.i18n.AppLanguage
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Lot10RadioPodcastCompanionTest {

    @Test
    fun radioCatalogHttpsUrlsAndCategoriesAreStrict() {
        assertTrue(IslamicRadioCatalog.isValidHttpsStreamUrl("https://backup.qurango.net/radio/mix"))
        assertFalse(IslamicRadioCatalog.isValidHttpsStreamUrl("http://backup.qurango.net/radio/mix")) // HTTP denied
        assertFalse(IslamicRadioCatalog.isValidHttpsStreamUrl("not_a_url")) // Malformed URL denied

        val stations = IslamicRadioCatalog.bundledStations
        assertTrue("Expected at least 35 bundled radio stations", stations.size >= 35)

        for (st in stations) {
            assertTrue("Station ID not blank", st.id.isNotBlank())
            assertTrue("Stream URL must be HTTPS", st.streamUrl.startsWith("https://"))
            assertTrue("Name AR not blank", st.nameAr.isNotBlank())
            assertTrue("Name FR not blank", st.nameFr.isNotBlank())
        }

        // Test JSON parser with mocked sample
        val sampleJson = """
            {
              "radios": [
                {
                  "id": 108,
                  "name": "الإذاعة العامة",
                  "url": "https://backup.qurango.net/radio/mix"
                },
                {
                  "id": 999,
                  "name": "Insecure Radio",
                  "url": "http://insecure.net/stream"
                }
              ]
            }
        """.trimIndent()

        val parsed = IslamicRadioCatalog.parseMp3QuranRadiosJson(sampleJson, AppLanguage.FR)
        assertEquals(1, parsed.size)
        assertEquals("mp3q_108", parsed[0].id)
        assertTrue(parsed[0].streamUrl.startsWith("https://"))
    }

    @Test
    fun podcastCatalogPresetsAndCategoriesAreValid() {
        val categories = PodcastCatalog.categories
        assertTrue("Expected podcast categories", categories.isNotEmpty())
        assertTrue(categories.any { it.id == "reminders" })
        assertTrue(categories.any { it.id == "stories_prophets" })
        assertTrue(categories.any { it.id == "lang_fusha" })

        val presets = PodcastCatalog.archivePresets
        assertTrue("Expected archive presets", presets.isNotEmpty())
        assertTrue(presets.any { it.query.contains("قصص الأنبياء") })

        val guideSources = PodcastCatalog.rssGuideItems
        assertTrue("Expected RSS guide sources", guideSources.isNotEmpty())
        assertTrue(guideSources.any { it.titleLatin == "Muslim Central" })
    }

    @Test
    fun propheticCompanionComprehensiveVerification() {
        // Test moment resolution
        val calDhuhr = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 13) }
        assertEquals(PropheticMoment.ZAWAL_QAYLULA, PropheticCompanionModel.resolveCurrentMoment(calDhuhr))

        val sunan = PropheticCompanionModel.allSunanItems
        assertTrue("Expected >= 20 Sunan items", sunan.size >= 20)

        // Test Rawatib palace rule
        val rawatibIds = sunan.filter { it.isRawatib }.map { it.id }.toSet()
        val score = PropheticCompanionModel.computeEmulationScore(rawatibIds, sunan)
        assertTrue(score.hasCompletedRawatibPalace)
        assertEquals(rawatibIds.size, score.rawatibCompleted)

        // Test instant Sunan
        val instant = PropheticCompanionModel.instantSunanList
        assertTrue(instant.isNotEmpty())
        assertTrue(instant[0].hadithProof.isNotBlank())
    }
}
