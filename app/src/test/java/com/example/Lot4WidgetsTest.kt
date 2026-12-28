package com.example

import android.content.Context
import android.widget.FrameLayout
import android.widget.ProgressBar
import android.widget.RemoteViews
import android.widget.ViewFlipper
import androidx.test.core.app.ApplicationProvider
import com.example.data.catalog.IslamicCatalogExtras
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.widget.AdhkarWidgetProvider
import com.example.widget.IstighfarWidgetProvider
import com.example.widget.ShortcutsWidgetProvider
import com.example.widget.WidgetStyleHelper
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
class Lot4WidgetsTest {

    private val latinRegex = Regex("[A-Za-z]")

    @Test
    fun allTenWidgetLayoutsInflateWithGlassAndMotifLayers() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val parent = FrameLayout(ctx)
        val layouts = listOf(
            R.layout.widget_prayer,
            R.layout.widget_prayer_compact,
            R.layout.widget_prayer_circle,
            R.layout.widget_istighfar,
            R.layout.widget_shortcuts,
            R.layout.widget_adhkar,
            R.layout.widget_quran_resume,
            R.layout.widget_tasbih,
            R.layout.widget_al_faqih,
            R.layout.widget_hadith_day,
        )

        layouts.forEach { layoutId ->
            val views = RemoteViews(ctx.packageName, layoutId)
            val palette = WidgetStyleHelper.applyGlassBackground(views, UserSettings(widgetOpacityPercent = 50))
            assertNotNull(palette)
            val inflated = views.apply(ctx, parent)
            assertNotNull("Missing bg tint in $layoutId", inflated.findViewById(R.id.widget_bg_tint))
            val flipper = inflated.findViewById<ViewFlipper>(R.id.widget_motif_flipper)
            assertNotNull("Missing ViewFlipper in $layoutId", flipper)
            assertEquals("Expected 4 motif frames in $layoutId", 4, flipper.childCount)
            assertNotNull("Missing static motif in $layoutId", inflated.findViewById(R.id.widget_motif_static))
        }

        val istighfarView = RemoteViews(ctx.packageName, R.layout.widget_istighfar).apply(ctx, parent)
        assertNotNull(istighfarView.findViewById<ProgressBar>(R.id.widget_istighfar_progress))
        assertNotNull(istighfarView.findViewById(R.id.widget_istighfar_inc))
        assertNotNull(istighfarView.findViewById(R.id.widget_istighfar_next))
        assertNotNull(istighfarView.findViewById(R.id.widget_istighfar_reset))
        assertNotNull(istighfarView.findViewById(R.id.widget_istighfar_goal_btn))

        val shortcutsView = RemoteViews(ctx.packageName, R.layout.widget_shortcuts).apply(ctx, parent)
        ShortcutsWidgetProvider.ITEMS.forEach { item ->
            assertNotNull("Missing shortcut view for ${item.route}", shortcutsView.findViewById(item.viewId))
        }

        val hisnView = RemoteViews(ctx.packageName, R.layout.widget_adhkar).apply(ctx, parent)
        assertNotNull(hisnView.findViewById(R.id.widget_adhkar_next))
        assertNotNull(hisnView.findViewById(R.id.widget_adhkar_translation))
    }

    @Test
    fun istighfarFormulasGoalsAndProgressAreValidAndZeroLatinInArabic() {
        assertTrue(IstighfarWidgetProvider.FORMULAS.size >= 3)
        IstighfarWidgetProvider.FORMULAS.forEach { f ->
            assertTrue(f.arabic.isNotBlank())
            assertTrue(f.sourceAr.isNotBlank())
            assertTrue(f.sourceLatin.isNotBlank())
            assertFalse("Latin leaked in Arabic source: ${f.sourceAr}", latinRegex.containsMatchIn(f.sourceAr))
            assertFalse("Latin leaked in Arabic note: ${f.noteAr}", latinRegex.containsMatchIn(f.noteAr))
        }

        assertEquals(100, IstighfarWidgetProvider.nextGoalPreset(33))
        assertEquals(500, IstighfarWidgetProvider.nextGoalPreset(100))
        assertEquals(33, IstighfarWidgetProvider.nextGoalPreset(500))
        assertEquals(33, IstighfarWidgetProvider.nextGoalPreset(999))

        assertEquals(0, IstighfarWidgetProvider.progressPercent(0, 100))
        assertEquals(50, IstighfarWidgetProvider.progressPercent(50, 100))
        assertEquals(100, IstighfarWidgetProvider.progressPercent(150, 100))
        assertEquals(0, IstighfarWidgetProvider.progressPercent(5, 0) - 100) // safe target coerced to 1

        assertEquals(IstighfarWidgetProvider.FORMULAS.first(), IstighfarWidgetProvider.formulaAt(0))
        assertEquals(IstighfarWidgetProvider.FORMULAS.last(), IstighfarWidgetProvider.formulaAt(-1))
        assertEquals(IstighfarWidgetProvider.FORMULAS.first(), IstighfarWidgetProvider.formulaAt(IstighfarWidgetProvider.FORMULAS.size))
    }

    @Test
    fun shortcutsWidgetDefinesSixUniqueOfflineRoutes() {
        val items = ShortcutsWidgetProvider.ITEMS
        assertEquals(6, items.size)
        assertEquals(items.size, items.map { it.route }.toSet().size)
        assertEquals(items.size, items.map { it.viewId }.toSet().size)
        assertEquals(items.size, items.map { it.reqCode }.toSet().size)
        items.forEach { item ->
            assertFalse("Latin leaked in Arabic shortcut: ${item.ar}", latinRegex.containsMatchIn(item.ar))
            assertTrue(item.fr.isNotBlank() && item.en.isNotBlank() && item.es.isNotBlank())
        }
    }

    @Test
    fun hisnWidgetCyclesVerifiedAdhkarWithZeroLatinInArabicLabels() {
        val categories = listOf("morning", "evening", "sleep", "after_prayer", "ruqya", "dua")
        categories.forEach { cat ->
            val arLabel = AdhkarWidgetProvider.formatCategoryLabel(cat, AppLanguage.AR)
            assertFalse("Latin leaked in Arabic Hisn label: $arLabel", latinRegex.containsMatchIn(arLabel))
            assertTrue(AdhkarWidgetProvider.formatCategoryLabel(cat, AppLanguage.FR).isNotBlank())
            assertTrue(AdhkarWidgetProvider.formatCategoryLabel(cat, AppLanguage.EN).isNotBlank())
            assertTrue(AdhkarWidgetProvider.formatCategoryLabel(cat, AppLanguage.ES).isNotBlank())
        }

        val morningEntry = AdhkarWidgetProvider.selectDailyDhikr(dayOfYear = 10, category = "morning", manualOffset = 0)
        assertNotNull(morningEntry)
        assertEquals("morning", morningEntry?.category)

        val nextEntry = AdhkarWidgetProvider.selectDailyDhikr(dayOfYear = 10, category = "morning", manualOffset = 1)
        val wrapped = AdhkarWidgetProvider.selectDailyDhikr(
            dayOfYear = 10,
            category = "morning",
            manualOffset = 1 + IslamicCatalogExtras.allAdhkar.size
        )
        assertNotNull(nextEntry)
        assertEquals(nextEntry, wrapped)
    }

    @Test
    fun prayerWidgetSnapshotComputesConsistentTimesAndZeroLatinInArabic() {
        val settingsAr = UserSettings(
            language = AppLanguage.AR,
            useArabicIndicNumerals = true,
            useCustomLocation = true,
            customCityName = "Oslo",
            customCityNameAr = "أوسلو",
            customCountryCode = "NO",
            customLat = 59.9139,
            customLng = 10.7522,
            customTimeZoneId = "Europe/Oslo",
            highLatitudeRule = "ANGLE_BASED",
        )
        val snap = WidgetStyleHelper.resolvePrayerSnapshot(settingsAr, nowMs = 1_766_836_800_000L)
        assertTrue(snap.remainingMillis >= 0L)
        assertTrue(snap.progressPercent in 5..100)
        assertFalse("Arabic hijri leaked Latin: ${snap.hijriFormatted}", latinRegex.containsMatchIn(snap.hijriFormatted))
        assertFalse("Arabic countdown leaked Latin: ${snap.staticCountdown}", latinRegex.containsMatchIn(snap.staticCountdown))
        assertFalse("Arabic prayer label leaked Latin", latinRegex.containsMatchIn(WidgetStyleHelper.prayerLabel(snap.nextName, AppLanguage.AR)))
    }
}
