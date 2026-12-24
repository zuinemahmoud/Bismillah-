package com.example

import com.example.domain.DailyPrayerTimes
import com.example.domain.PrayerMethod
import com.example.domain.PropheticCompanionModel
import com.example.domain.PropheticCompanionModel.PropheticMoment
import com.example.domain.PropheticCompanionModel.PropheticSunnahCategory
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
@Config(sdk = [35])
class PropheticCompanionTest {

    @Test
    fun propheticMomentsResolveCorrectlyByHourAndByAstronomicalPrayers() {
        // Fallback by hour testing
        val calFajr = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 5) }
        assertEquals(PropheticMoment.FAJR_BUKUR, PropheticCompanionModel.resolveCurrentMoment(calFajr))

        val calDuha = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 9) }
        assertEquals(PropheticMoment.DUHA_KASB, PropheticCompanionModel.resolveCurrentMoment(calDuha))

        val calDhuhr = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 13) }
        assertEquals(PropheticMoment.ZAWAL_QAYLULA, PropheticCompanionModel.resolveCurrentMoment(calDhuhr))

        val calAsr = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 17) }
        assertEquals(PropheticMoment.ASR_MASA, PropheticCompanionModel.resolveCurrentMoment(calAsr))

        val calMaghrib = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 20) }
        assertEquals(PropheticMoment.MAGHRIB_ISHA, PropheticCompanionModel.resolveCurrentMoment(calMaghrib))

        val calNight = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 23) }
        assertEquals(PropheticMoment.LAYL_WITR, PropheticCompanionModel.resolveCurrentMoment(calNight))

        // Precision astronomical test with DailyPrayerTimes
        val baseMs = 1_700_000_000_000L
        val mockPrayers = DailyPrayerTimes(
            imsakMillis = baseMs,
            fajrMillis = baseMs + 3_600_000L,       // +1h
            sunriseMillis = baseMs + 7_200_000L,    // +2h
            dhuhrMillis = baseMs + 18_000_000L,     // +5h
            asrMillis = baseMs + 28_800_000L,       // +8h
            maghribMillis = baseMs + 36_000_000L,   // +10h
            ishaMillis = baseMs + 43_200_000L,      // +12h
            iftarMillis = baseMs + 36_000_000L,
            timeZoneId = "UTC",
            method = PrayerMethod.HABOUS_MOROCCO
        )

        // Exactly at sunrise + 1ms -> DUHA_KASB
        val calDuhaAstro = Calendar.getInstance().apply { timeInMillis = baseMs + 7_200_001L }
        assertEquals(PropheticMoment.DUHA_KASB, PropheticCompanionModel.resolveCurrentMoment(calDuhaAstro, mockPrayers))

        // Before fajr -> LAYL_WITR
        val calNightAstro = Calendar.getInstance().apply { timeInMillis = baseMs + 1000L }
        assertEquals(PropheticMoment.LAYL_WITR, PropheticCompanionModel.resolveCurrentMoment(calNightAstro, mockPrayers))
    }

    @Test
    fun allPropheticSunanItemsAreDistinctAuthenticAndTrilingual() {
        val items = PropheticCompanionModel.allSunanItems
        assertTrue("Expected at least 20 Sunan items", items.size >= 20)

        val ids = items.map { it.id }
        assertEquals("All Sunan items must have unique IDs", ids.toSet().size, ids.size)

        for (item in items) {
            assertTrue("ID must not be blank", item.id.isNotBlank())
            assertTrue("Title AR must not be blank: ${item.id}", item.title(AppLanguage.AR).isNotBlank())
            assertTrue("Title FR must not be blank: ${item.id}", item.title(AppLanguage.FR).isNotBlank())
            assertTrue("Title EN must not be blank: ${item.id}", item.title(AppLanguage.EN).isNotBlank())
            assertTrue("Description AR must not be blank: ${item.id}", item.description(AppLanguage.AR).isNotBlank())
            assertTrue("Description FR must not be blank: ${item.id}", item.description(AppLanguage.FR).isNotBlank())
            assertTrue("Hadith proof must not be blank: ${item.id}", item.hadithProof.isNotBlank())
        }
    }

    @Test
    fun rawatibPalaceInJannahRuleIsStrictlyCalculated() {
        val rawatib = PropheticCompanionModel.allSunanItems.filter { it.isRawatib }
        assertTrue("Expected at least 5 Rawatib items (12 units total)", rawatib.size >= 5)

        val rawatibIds = rawatib.map { it.id }.toSet()
        assertTrue(rawatibIds.contains("sunnah_fajr_2"))
        assertTrue(rawatibIds.contains("sunnah_dhuhr_before_4"))
        assertTrue(rawatibIds.contains("sunnah_dhuhr_after_2"))
        assertTrue(rawatibIds.contains("sunnah_maghrib_after_2"))
        assertTrue(rawatibIds.contains("sunnah_isha_after_2"))

        // Emulation score without Rawatib complete
        val partialScore = PropheticCompanionModel.computeEmulationScore(
            checkedTaskKeys = setOf("sunnah_fajr_2", "adhkar_morning"),
            relevantSunan = PropheticCompanionModel.allSunanItems
        )
        assertFalse(partialScore.hasCompletedRawatibPalace)
        assertEquals(1, partialScore.rawatibCompleted)

        // Emulation score with ALL Rawatib complete
        val fullRawatibScore = PropheticCompanionModel.computeEmulationScore(
            checkedTaskKeys = rawatibIds + setOf("adhkar_morning"),
            relevantSunan = PropheticCompanionModel.allSunanItems
        )
        assertTrue(fullRawatibScore.hasCompletedRawatibPalace)
        assertEquals(rawatib.size, fullRawatibScore.rawatibCompleted)
        assertTrue(fullRawatibScore.encouragement(AppLanguage.FR).contains("12 Rawatib"))
    }

    @Test
    fun instantSunanInspirationsAreDiverseAndHaveHadithProofs() {
        val list = PropheticCompanionModel.instantSunanList
        assertTrue("Expected at least 6 instant Sunan inspirations", list.size >= 6)

        for (inst in list) {
            assertTrue("Title AR not blank", inst.title(AppLanguage.AR).isNotBlank())
            assertTrue("Title FR not blank", inst.title(AppLanguage.FR).isNotBlank())
            assertTrue("Prompt FR not blank", inst.prompt(AppLanguage.FR).isNotBlank())
            assertTrue("Hadith proof not blank", inst.hadithProof.isNotBlank())
        }
    }

    @Test
    fun guidedRitualsHaveOrderedStepsAndValidDuaReferences() {
        val sleepSteps = PropheticCompanionModel.sleepRitualSteps
        assertEquals(6, sleepSteps.size)
        assertEquals(listOf(1, 2, 3, 4, 5, 6), sleepSteps.map { it.order })

        val fridaySteps = PropheticCompanionModel.fridayRitualSteps
        assertEquals(5, fridaySteps.size)
        assertEquals(listOf(1, 2, 3, 4, 5), fridaySteps.map { it.order })

        for (step in sleepSteps + fridaySteps) {
            assertTrue(step.title(AppLanguage.FR).isNotBlank())
            assertTrue(step.detail(AppLanguage.FR).isNotBlank())
            assertTrue(step.source.isNotBlank())
        }
    }

    @Test
    fun daySpecificFilteringRespectsFridayAndFastingDays() {
        val fridaySunan = PropheticCompanionModel.getRelevantSunanForToday(isFriday = true, isMondayOrThursday = false)
        assertTrue(fridaySunan.any { it.id == "friday_surah_kahf" })
        assertFalse(fridaySunan.any { it.id == "fasting_monday_thursday" })

        val mondaySunan = PropheticCompanionModel.getRelevantSunanForToday(isFriday = false, isMondayOrThursday = true)
        assertFalse(mondaySunan.any { it.id == "friday_surah_kahf" })
        assertTrue(mondaySunan.any { it.id == "fasting_monday_thursday" })

        val regularDaySunan = PropheticCompanionModel.getRelevantSunanForToday(isFriday = false, isMondayOrThursday = false)
        assertFalse(regularDaySunan.any { it.id == "friday_surah_kahf" })
        assertFalse(regularDaySunan.any { it.id == "fasting_monday_thursday" })
    }
}
