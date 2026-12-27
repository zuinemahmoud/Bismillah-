package com.example

import com.example.data.catalog.IslamicCatalog
import com.example.i18n.AppLanguage
import com.example.widget.HadithOfDayWidgetProvider
import com.example.widget.TasbihWidgetProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase6WidgetsTest {

    @Test
    fun hadithWidgetSelectsVerifiedEntryAndWrapsSafely() {
        val pool = IslamicCatalog.hadiths
        assertTrue(pool.isNotEmpty())
        val first = HadithOfDayWidgetProvider.selectDailyHadith(dayOfYear = 0, manualOffset = 0, pool = pool)
        val wrapped = HadithOfDayWidgetProvider.selectDailyHadith(dayOfYear = pool.size, manualOffset = 0, pool = pool)
        val negative = HadithOfDayWidgetProvider.selectDailyHadith(dayOfYear = -1, manualOffset = 0, pool = pool)
        assertNotNull(first)
        assertEquals(first, wrapped)
        assertEquals(pool.last(), negative)
    }

    @Test
    fun hadithWidgetCitationAlwaysIncludesSourceAndZeroLatinInArabic() {
        val latin = Regex("[A-Za-z]")
        IslamicCatalog.hadiths.forEach { h ->
            assertTrue("Hadith '${h.id}' must have non-blank reference", h.reference.isNotBlank())
            assertTrue("Hadith '${h.id}' must have non-blank grading", h.grading.isNotBlank())

            val arCite = HadithOfDayWidgetProvider.formatWidgetCitation(h, AppLanguage.AR, useArabicIndic = true)
            assertFalse(
                "Arabic widget citation for '${h.id}' must not contain Latin letters: '$arCite'",
                latin.containsMatchIn(arCite)
            )
            assertTrue(arCite.contains("·"))

            val frCite = HadithOfDayWidgetProvider.formatWidgetCitation(h, AppLanguage.FR, useArabicIndic = false)
            assertTrue(frCite.contains(h.reference))
            assertTrue(frCite.contains(h.grading))
        }
    }

    @Test
    fun tasbihWidgetIncludesIstighfarPhrase() {
        assertTrue(TasbihWidgetProvider.PHRASES.any { it.contains("أَسْتَغْفِرُ") })
    }
}
