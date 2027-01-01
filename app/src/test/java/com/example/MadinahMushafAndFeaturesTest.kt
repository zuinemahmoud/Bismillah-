package com.example

import com.example.data.catalog.HisnCategory
import com.example.data.catalog.MutunCatalog
import com.example.data.catalog.SurahSciencesCatalog
import com.example.data.preferences.UserSettings
import com.example.domain.DailyPrayerTimes
import com.example.domain.PrayerMethod
import com.example.i18n.AppLanguage
import com.example.ui.components.AdhkarWindowCalculator
import com.example.ui.components.ThematicTafsirHelper
import com.example.ui.theme.ArabicFontChoice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MadinahMushafAndFeaturesTest {

    private val latinRegex = Regex("[A-Za-z]")

    @Test
    fun defaultMushafUsesClassicCreamMadinahParchmentAndAmiriQuran() {
        val defaults = UserSettings()
        assertFalse("Classic Madinah cream parchment should be default", defaults.mushafDarkInkStyle)
        assertEquals(ArabicFontChoice.AMIRI_QURAN, defaults.arabicFont)
    }

    @Test
    fun surahSciencesCatalogIsPureArabicAndLocalizedAcrossAllLanguages() {
        val checkSurahs = (SurahSciencesCatalog.detailedSurahNumbers + setOf(3, 55, 78, 100)).toList()
        checkSurahs.forEach { sn ->
            val entry = SurahSciencesCatalog.forSurah(sn)
            val arFields = listOf(
                entry.namesTawqifi(AppLanguage.AR),
                entry.namesIjtihadi(AppLanguage.AR),
                entry.revelation(AppLanguage.AR),
                entry.objectives(AppLanguage.AR),
                entry.virtues(AppLanguage.AR),
                entry.sources(AppLanguage.AR),
            )
            arFields.forEach { text ->
                assertTrue("Surah $sn AR field should not be blank", text.isNotBlank())
                assertFalse("Surah $sn AR field leaked Latin text: $text", latinRegex.containsMatchIn(text))
            }
            listOf(AppLanguage.FR, AppLanguage.EN, AppLanguage.ES).forEach { lang ->
                assertTrue(entry.namesTawqifi(lang).isNotBlank())
                assertTrue(entry.revelation(lang).isNotBlank())
                assertTrue(entry.objectives(lang).isNotBlank())
                assertTrue(entry.virtues(lang).isNotBlank())
            }
        }
    }

    @Test
    fun mutunCatalogContainsAllSevenFoundationalHardcoverTexts() {
        assertEquals(7, MutunCatalog.allMutun.size)
        val expectedIds = setOf(
            "tuhfat_al_atfal",
            "salsabil_shafi",
            "al_jazariyyah",
            "al_qawaid_al_fiqhiyyah",
            "al_bayquniyyah",
            "ash_shatibiyyah",
            "ar_rahabiyyah",
        )
        assertEquals(expectedIds, MutunCatalog.allMutun.map { it.id }.toSet())
        MutunCatalog.allMutun.forEach { matn ->
            assertFalse("AR title leaked Latin: ${matn.titleAr}", latinRegex.containsMatchIn(matn.titleAr))
            assertFalse("AR cover leaked Latin: ${matn.shortCoverAr}", latinRegex.containsMatchIn(matn.shortCoverAr))
            assertFalse("AR author leaked Latin: ${matn.authorAr}", latinRegex.containsMatchIn(matn.authorAr))
            assertFalse("AR overview leaked Latin: ${matn.overviewAr}", latinRegex.containsMatchIn(matn.overviewAr))
            assertTrue(matn.openingVersesAr.isNotEmpty())
            assertTrue(matn.verseCount > 0)
            assertTrue(matn.title(AppLanguage.FR).isNotBlank())
            assertTrue(matn.title(AppLanguage.EN).isNotBlank())
            assertTrue(matn.title(AppLanguage.ES).isNotBlank())
        }
    }

    @Test
    fun thematicTafsirSegmentsCoverAyahsWithValidPaletteIndices() {
        val segs101 = ThematicTafsirHelper.segmentsForSurahAyahs(101, (1..11).toList())
        assertEquals(3, segs101.size)
        assertEquals(0, ThematicTafsirHelper.colorIndexForAyah(segs101, 2))
        assertEquals(1, ThematicTafsirHelper.colorIndexForAyah(segs101, 7))
        assertEquals(2, ThematicTafsirHelper.colorIndexForAyah(segs101, 10))
        segs101.forEach { seg ->
            assertTrue(seg.colorIndex in 0..3)
            assertFalse("AR thematic label leaked Latin: ${seg.titleAr}", latinRegex.containsMatchIn(seg.titleAr))
            assertTrue(seg.title(AppLanguage.FR).isNotBlank())
            assertTrue(seg.title(AppLanguage.EN).isNotBlank())
            assertTrue(seg.title(AppLanguage.ES).isNotBlank())
        }

        val fallback = ThematicTafsirHelper.segmentsForSurahAyahs(50, (1..9).toList())
        assertTrue(fallback.isNotEmpty())
        fallback.forEach { seg ->
            assertFalse("Fallback AR leaked Latin: ${seg.titleAr}", latinRegex.containsMatchIn(seg.titleAr))
        }
    }

    @Test
    fun adhkarWindowCalculatorHandlesMorningEveningAndSleepStatesInPureArabic() {
        val base = 1_700_000_000_000L
        val prayers = DailyPrayerTimes(
            imsakMillis = base + 5 * 3_600_000L,
            fajrMillis = base + 5 * 3_600_000L + 10 * 60_000L,
            sunriseMillis = base + 6 * 3_600_000L + 30 * 60_000L,
            dhuhrMillis = base + 12 * 3_600_000L + 30 * 60_000L,
            asrMillis = base + 15 * 3_600_000L + 30 * 60_000L,
            maghribMillis = base + 18 * 3_600_000L,
            ishaMillis = base + 19 * 3_600_000L + 30 * 60_000L,
            iftarMillis = base + 18 * 3_600_000L,
            timeZoneId = "UTC",
            method = PrayerMethod.MWL,
        )

        // Morning window active with 10 min left
        val morningNow = prayers.sunriseMillis - 10 * 60_000L
        val mWindows = AdhkarWindowCalculator.buildWindows(morningNow, prayers, AppLanguage.AR, true)
        val morningCard = mWindows.first { it.category == HisnCategory.MORNING }
        assertTrue(morningCard.isActive)
        val mBadge = morningCard.badge(AppLanguage.AR)
        assertNotNull(mBadge)
        assertFalse("Morning badge leaked Latin: $mBadge", latinRegex.containsMatchIn(mBadge!!))

        // Evening window active
        val eveningNow = prayers.maghribMillis - 45 * 60_000L
        val eWindows = AdhkarWindowCalculator.buildWindows(eveningNow, prayers, AppLanguage.AR, true)
        val eveningCard = eWindows.first { it.category == HisnCategory.EVENING }
        assertTrue(eveningCard.isActive)
        val eBadge = eveningCard.badge(AppLanguage.AR)
        assertNotNull(eBadge)
        assertFalse("Evening badge leaked Latin: $eBadge", latinRegex.containsMatchIn(eBadge!!))

        // Sleep window active after Isha
        val sleepNow = prayers.ishaMillis + 30 * 60_000L
        val sWindows = AdhkarWindowCalculator.buildWindows(sleepNow, prayers, AppLanguage.AR, true)
        val sleepCard = sWindows.first { it.category == HisnCategory.SLEEP }
        assertTrue(sleepCard.isActive)
        val sBadge = sleepCard.badge(AppLanguage.AR)
        assertNotNull(sBadge)
        assertFalse("Sleep badge leaked Latin: $sBadge", latinRegex.containsMatchIn(sBadge!!))

        // FR check
        val frEvening = AdhkarWindowCalculator.buildWindows(eveningNow, prayers, AppLanguage.FR, false)
            .first { it.category == HisnCategory.EVENING }
        assertTrue(frEvening.badge(AppLanguage.FR)?.contains("45") == true)
    }
}
