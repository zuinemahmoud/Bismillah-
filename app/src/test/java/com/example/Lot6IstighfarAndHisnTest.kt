package com.example

import com.example.data.catalog.HisnCategory
import com.example.data.catalog.IslamicCatalogExtras
import com.example.data.catalog.IstighfarAndHisnCatalog
import com.example.data.catalog.IstighfarCategory
import com.example.data.catalog.IstighfarHistoryCodec
import com.example.data.preferences.UserSettings
import com.example.domain.AutomationScheduler
import com.example.i18n.AppLanguage
import com.example.widget.IstighfarWidgetProvider
import com.example.widget.ShortcutsWidgetProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Lot6IstighfarAndHisnTest {

    private val latinRegex = Regex("[A-Za-z]")

    @Test
    fun historyCodec_upsertAggregateAndCapAt90Days() {
        var json = ""
        json = IstighfarHistoryCodec.upsertToday(json, "2026-12-20", 40, 100)
        json = IstighfarHistoryCodec.upsertToday(json, "2026-12-21", 100, 100)
        // Update same day replaces prior value rather than duplicating
        json = IstighfarHistoryCodec.upsertToday(json, "2026-12-20", 120, 100)
        val parsed = IstighfarHistoryCodec.decode(json)
        assertEquals(2, parsed.size)
        assertEquals(220, IstighfarHistoryCodec.totalCount(parsed))
        assertEquals(2, IstighfarHistoryCodec.completedDays(parsed))

        // Resetting count to zero removes that day's record cleanly
        json = IstighfarHistoryCodec.upsertToday(json, "2026-12-20", 0, 100)
        val afterReset = IstighfarHistoryCodec.decode(json)
        assertEquals(1, afterReset.size)
        assertEquals("2026-12-21", afterReset.first().isoDate)

        // Cap at 90 days
        var bulk = ""
        for (day in 1..105) {
            val date = "2026-%02d-%02d".format(((day - 1) / 28) + 1, ((day - 1) % 28) + 1)
            bulk = IstighfarHistoryCodec.upsertToday(bulk, date, 10, 33)
        }
        assertEquals(90, IstighfarHistoryCodec.decode(bulk).size)

        // Corrupt JSON never crashes
        assertTrue(IstighfarHistoryCodec.decode("{not-valid-json").isEmpty())
        assertTrue(IstighfarHistoryCodec.decode("").isEmpty())
    }

    @Test
    fun catalog_quranRefsAreValidAndNoDuplicates() {
        val refs = IstighfarAndHisnCatalog.quranVerseRefs
        assertTrue(refs.size >= 9)
        assertEquals(refs.size, refs.map { it.key }.toSet().size)
        refs.forEach { ref ->
            assertTrue("Surah out of range: ${ref.surah}", ref.surah in 1..114)
            assertTrue("Ayah must be positive: ${ref.ayah}", ref.ayah >= 1)
            assertTrue("Must have at least one category: ${ref.key}", ref.categories.isNotEmpty())
            assertFalse("Zero Latin chars in AR note for ${ref.key}", latinRegex.containsMatchIn(ref.noteAr))
        }
    }

    @Test
    fun catalog_pendingSourcesAndHisnIntegrity() {
        val pendingIds = IstighfarAndHisnCatalog.pendingReferences.map { it.id }.toSet()
        assertTrue(pendingIds.contains("sayyid_al_istighfar"))
        assertTrue(pendingIds.contains("sahar_istighfar_hadith"))
        assertTrue(pendingIds.contains("deceased_dua_bundle"))

        IstighfarAndHisnCatalog.pendingReferences.forEach { p ->
            assertFalse("Latin in AR title: ${p.titleAr}", latinRegex.containsMatchIn(p.titleAr))
            assertFalse("Latin in AR ref: ${p.referenceAr}", latinRegex.containsMatchIn(p.referenceAr))
            assertFalse("Latin in AR status: ${p.statusAr}", latinRegex.containsMatchIn(p.statusAr))
        }

        // Hisn wraps strictly the verified entries bundled in IslamicCatalogExtras.allAdhkar
        val hisn = IstighfarAndHisnCatalog.hisnEntries
        assertEquals(IslamicCatalogExtras.allAdhkar.size, hisn.size)
        assertEquals(hisn.size, hisn.map { it.id }.toSet().size)
        hisn.forEach { h ->
            assertFalse("Latin in AR auth: ${h.authenticityAr}", latinRegex.containsMatchIn(h.authenticityAr))
            assertFalse("Latin in AR context: ${h.contextAr}", latinRegex.containsMatchIn(h.contextAr))
            assertFalse("Latin in AR vocab: ${h.vocabularyAr}", latinRegex.containsMatchIn(h.vocabularyAr))
        }

        assertEquals(
            setOf(HisnCategory.MEALS, HisnCategory.HOME, HisnCategory.MOSQUE, HisnCategory.TRAVEL),
            IstighfarAndHisnCatalog.pendingHisnCategories
        )
    }

    @Test
    fun categoryLabels_zeroLatinInArabic() {
        IstighfarCategory.entries.forEach { cat ->
            assertFalse("Latin in AR Istighfar category: ${cat.labelAr}", latinRegex.containsMatchIn(cat.labelAr))
        }
        HisnCategory.entries.forEach { cat ->
            assertFalse("Latin in AR Hisn category: ${cat.labelAr}", latinRegex.containsMatchIn(cat.labelAr))
        }
    }

    @Test
    fun reminderCopy_istighfarDailyAllLanguagesAndZeroLatinInArabic() {
        AppLanguage.entries.forEach { lang ->
            val (title, body) = AutomationScheduler.reminderCopy(AutomationScheduler.TYPE_ISTIGHFAR_DAILY, lang)
            assertTrue(title.isNotBlank())
            assertTrue(body.isNotBlank())
            if (lang == AppLanguage.AR) {
                assertFalse("Latin in AR reminder title: $title", latinRegex.containsMatchIn(title))
                assertFalse("Latin in AR reminder body: $body", latinRegex.containsMatchIn(body))
            }
        }
    }

    @Test
    fun defaultsAndWidgetRoute_syncedToIstighfar() {
        val defaults = UserSettings()
        assertTrue(defaults.favoriteDhikrIds.isEmpty())
        assertTrue(defaults.istighfarHistoryJson.isBlank())
        assertFalse(defaults.showTransliterationInDhikr)
        assertFalse(defaults.autoIstighfarReminder)

        val istighfarShortcut = ShortcutsWidgetProvider.ITEMS.first { it.viewId == R.id.widget_sc_istighfar }
        assertEquals("istighfar", istighfarShortcut.route)
        assertTrue(IstighfarWidgetProvider.FORMULAS.isNotEmpty())
        assertEquals(listOf(33, 100, 500, 1000), IstighfarAndHisnCatalog.PERSONAL_GOAL_PRESETS)
    }
}
