package com.example

import android.content.Context
import android.graphics.Color
import android.widget.Chronometer
import android.widget.FrameLayout
import android.widget.RemoteViews
import android.widget.ViewFlipper
import androidx.test.core.app.ApplicationProvider
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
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
@Config(sdk = [35])
class ArabicAndWidgetTest {

    @Test
    fun arabicIsPrimaryDefaultAndTranslationsAreOffByDefault() {
        val defaults = UserSettings()
        assertEquals(AppLanguage.AR, defaults.language)
        assertTrue(defaults.language.isRtl)
        assertFalse(defaults.showTranslationFr)
        assertFalse(defaults.showTranslationEn)
        assertEquals(45, defaults.widgetOpacityPercent)
        assertEquals(WidgetStyleHelper.THEME_EMERALD, defaults.widgetThemeKey)
        assertTrue(defaults.widgetAnimatedMotifs)
        assertTrue(defaults.widgetShowCountdownSeconds)
    }

    @Test
    fun widgetOpacityPresetsCycleSmoothly() {
        assertEquals(45, WidgetStyleHelper.nextOpacityPreset(20))
        assertEquals(70, WidgetStyleHelper.nextOpacityPreset(45))
        assertEquals(90, WidgetStyleHelper.nextOpacityPreset(70))
        assertEquals(20, WidgetStyleHelper.nextOpacityPreset(90))
        assertEquals(20, WidgetStyleHelper.nextOpacityPreset(95))
        assertEquals(20, WidgetStyleHelper.nextOpacityPreset(10))
    }

    @Test
    fun widgetPalettesMaintainHighContrastText() {
        val emerald = WidgetStyleHelper.resolvePalette(WidgetStyleHelper.THEME_EMERALD)
        val midnight = WidgetStyleHelper.resolvePalette(WidgetStyleHelper.THEME_MIDNIGHT)
        val gold = WidgetStyleHelper.resolvePalette(WidgetStyleHelper.THEME_GOLD)
        val pearl = WidgetStyleHelper.resolvePalette(WidgetStyleHelper.THEME_PEARL)

        assertEquals(Color.WHITE, emerald.primaryTextColor)
        assertEquals(Color.WHITE, midnight.primaryTextColor)
        assertNotNull(gold.accentTextColor)
        assertTrue("Pearl glass must use dark ink for readability", pearl.primaryTextColor != Color.WHITE)
    }

    @Test
    fun allFiveGlassmorphicWidgetsInflateWithAnimatedMotifsAndCountdown() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val parent = FrameLayout(ctx)
        val layouts = listOf(
            R.layout.widget_prayer,
            R.layout.widget_quran_resume,
            R.layout.widget_tasbih,
            R.layout.widget_adhkar,
            R.layout.widget_al_faqih,
        )

        layouts.forEach { layoutId ->
            val views = RemoteViews(ctx.packageName, layoutId)
            val palette = WidgetStyleHelper.applyGlassBackground(views, UserSettings(widgetOpacityPercent = 40))
            assertNotNull(palette)
            val inflated = views.apply(ctx, parent)
            assertNotNull("bg tint layer missing in $layoutId", inflated.findViewById(R.id.widget_bg_tint))
            val flipper = inflated.findViewById<ViewFlipper>(R.id.widget_motif_flipper)
            assertNotNull("animated motif ViewFlipper missing in $layoutId", flipper)
            assertEquals("Expected 4 rotating geometric frames in $layoutId", 4, flipper.childCount)
            assertNotNull("static fallback missing in $layoutId", inflated.findViewById(R.id.widget_motif_static))
        }

        // Verify live countdown Chronometer exists on main prayer widget
        val prayerView = RemoteViews(ctx.packageName, R.layout.widget_prayer).apply(ctx, parent)
        assertNotNull(prayerView.findViewById<Chronometer>(R.id.widget_chronometer))
        assertNotNull(prayerView.findViewById(R.id.widget_btn_opacity))
        assertNotNull(prayerView.findViewById(R.id.widget_btn_refresh))
        assertNotNull(prayerView.findViewById(R.id.widget_action_quran))
        assertNotNull(prayerView.findViewById(R.id.widget_action_qibla))
        assertNotNull(prayerView.findViewById(R.id.widget_action_adhkar))
        assertNotNull(prayerView.findViewById(R.id.widget_action_tasbih))
    }
}
