package com.example

import android.content.Context
import android.graphics.Color
import android.widget.Chronometer
import android.widget.FrameLayout
import android.widget.ProgressBar
import android.widget.RemoteViews
import android.widget.ViewFlipper
import androidx.test.core.app.ApplicationProvider
import com.example.data.catalog.UniversalLibrarySearch
import com.example.data.preferences.UserSettings
import com.example.domain.HijriDate
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.i18n.convertDigits
import com.example.i18n.formatLocalizedSize
import com.example.i18n.stringsFor
import com.example.service.AudioPlaybackState
import com.example.ui.components.formatLocalizedDigits
import com.example.widget.WidgetStyleHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ArabicAndWidgetTest {

    private val latinRegex = Regex("[A-Za-z]")

    @Test
    fun arabicIsPrimaryDefaultAndTranslationsAreOffByDefault() {
        val defaults = UserSettings()
        assertEquals(AppLanguage.AR, defaults.language)
        assertTrue(defaults.language.isRtl)
        assertFalse(defaults.showTranslationFr)
        assertFalse(defaults.showTranslationEn)
        assertFalse(defaults.useArabicIndicNumerals)
        assertFalse(defaults.muteAllNotifications)
        assertEquals(20, defaults.khatmaWirdPages)
        assertEquals(45, defaults.widgetOpacityPercent)
        assertEquals(WidgetStyleHelper.THEME_EMERALD, defaults.widgetThemeKey)
        assertTrue(defaults.widgetAnimatedMotifs)
        assertTrue(defaults.widgetShowCountdownSeconds)
    }

    @Test
    fun arabicStringsContainZeroLatinLetters() {
        val arStrings = stringsFor(AppLanguage.AR)
        AppStrings::class.java.declaredFields
            .filter { it.type == String::class.java }
            .forEach { field ->
                field.isAccessible = true
                val value = field.get(arStrings) as? String ?: ""
                assertFalse(
                    "Arabic AppStrings.${field.name} leaked Latin characters: '$value'",
                    latinRegex.containsMatchIn(value)
                )
            }
    }

    @Test
    fun spanishStringsArePopulatedAndDistinct() {
        val es = stringsFor(AppLanguage.ES)
        val en = stringsFor(AppLanguage.EN)
        assertEquals(AppLanguage.ES, es.lang)
        assertFalse(es.isBlankCheckFails(es.prayerTimes, es.libraryTitle, es.assistantTitle, es.navHome))
        assertNotEquals(en.navHome, es.navHome)
        assertNotEquals(en.prayerTimes, es.prayerTimes)
        assertEquals("Español", AppLanguage.ES.nativeName)
    }

    private fun AppStrings.isBlankCheckFails(vararg values: String): Boolean = values.any { it.isBlank() }

    @Test
    fun numeralLocalizationFormatsLatinAndArabicIndicDigits() {
        assertEquals("14:30", formatLocalizedDigits("14:30", useArabicIndic = false))
        assertEquals("١٤:٣٠", formatLocalizedDigits("14:30", useArabicIndic = true))
        assertEquals("05:12", formatLocalizedDigits("٠٥:١٢", useArabicIndic = false))
        assertEquals("١ ك.ب", formatLocalizedSize(250L, AppLanguage.AR, useArabicIndic = true))
        assertEquals("12 KB", formatLocalizedSize(12L * 1024L, AppLanguage.EN, useArabicIndic = false))
    }

    @Test
    fun hijriDateFormatsAcrossArabicIndicAndSpanish() {
        val date = HijriDate(day = 15, month = 9, year = 1448)
        val arIndic = date.format("ar", useArabicIndic = true)
        assertTrue(arIndic.contains("١٥") && arIndic.contains("١٤٤٨") && arIndic.contains("رمضان"))
        assertFalse(latinRegex.containsMatchIn(arIndic))

        val esDate = date.format("es", useArabicIndic = false)
        assertTrue(esDate.contains("15") && esDate.contains("1448") && esDate.contains("Ramadán"))
    }

    @Test
    fun universalSearchSupportsArabicIndicAyahJumpWithZeroLatinInArabicMode() {
        val arResults = UniversalLibrarySearch.search(
            query = "٢:٢٥٥",
            limit = 20,
            lang = AppLanguage.AR,
            useArabicIndic = true
        )
        assertTrue("Expected Ayat al-Kursi direct jump result", arResults.any { it.quranSurahRef == 2 && it.quranAyahRef == 255 })
        arResults.forEach { r ->
            assertFalse("Result ${r.id} titleAr leaked Latin: ${r.titleAr}", latinRegex.containsMatchIn(r.titleAr))
            assertFalse("Result ${r.id} titleFr leaked Latin: ${r.titleFr}", latinRegex.containsMatchIn(r.titleFr))
            assertFalse("Result ${r.id} subtitle leaked Latin: ${r.subtitle}", latinRegex.containsMatchIn(r.subtitle))
            assertFalse("Result ${r.id} reference leaked Latin: ${r.reference}", latinRegex.containsMatchIn(r.reference))
            assertFalse("Result ${r.id} type leaked Latin", latinRegex.containsMatchIn(r.type.label(AppLanguage.AR)))
        }

        val esResults = UniversalLibrarySearch.search(
            query = "2:255",
            limit = 20,
            lang = AppLanguage.ES,
            useArabicIndic = false
        )
        assertTrue("Expected Ayat al-Kursi direct jump result in ES", esResults.any { it.quranSurahRef == 2 && it.quranAyahRef == 255 })
    }

    @Test
    fun audioPlaybackStateDisplaysPureArabicWhenArabicSelected() {
        val state = AudioPlaybackState(
            title = "Al-Fatiha · الفاتحة",
            subtitle = "Alafasy · Offline",
            reciterId = "ar.alafasy",
            surahNumber = 1,
            currentAyahNumber = 3,
            isOffline = true
        )
        val titleAr = state.displayTitle(AppLanguage.AR, arabicDigits = true)
        val subtitleAr = state.displaySubtitle(AppLanguage.AR)
        assertFalse("Audio title leaked Latin in AR: $titleAr", latinRegex.containsMatchIn(titleAr))
        assertFalse("Audio subtitle leaked Latin in AR: $subtitleAr", latinRegex.containsMatchIn(subtitleAr))
        assertTrue(titleAr.contains("١:٣"))
        assertTrue(subtitleAr.contains("دون اتصال"))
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
        val obsidianGold = WidgetStyleHelper.resolvePalette(WidgetStyleHelper.THEME_OBSIDIAN_GOLD)
        val gold = WidgetStyleHelper.resolvePalette(WidgetStyleHelper.THEME_GOLD)
        val pearl = WidgetStyleHelper.resolvePalette(WidgetStyleHelper.THEME_PEARL)

        assertEquals(Color.WHITE, emerald.primaryTextColor)
        assertEquals(Color.WHITE, midnight.primaryTextColor)
        assertEquals(Color.WHITE, obsidianGold.primaryTextColor)
        assertNotNull(gold.accentTextColor)
        assertTrue("Pearl glass must use dark ink for readability", pearl.primaryTextColor != Color.WHITE)
    }

    @Test
    fun widgetElapsedProgressCalculatesBoundedPercentages() {
        assertEquals(50, WidgetStyleHelper.computeElapsedProgressPercent(150L, 100L, 200L))
        assertEquals(5, WidgetStyleHelper.computeElapsedProgressPercent(100L, 100L, 200L))
        assertEquals(100, WidgetStyleHelper.computeElapsedProgressPercent(250L, 100L, 200L))
    }

    @Test
    fun allSevenGlassmorphicWidgetsInflateWithAnimatedMotifsAndCountdown() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val parent = FrameLayout(ctx)
        val layouts = listOf(
            R.layout.widget_prayer,
            R.layout.widget_prayer_compact,
            R.layout.widget_prayer_circle,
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

        val prayerView = RemoteViews(ctx.packageName, R.layout.widget_prayer).apply(ctx, parent)
        assertNotNull(prayerView.findViewById<Chronometer>(R.id.widget_chronometer))
        assertNotNull(prayerView.findViewById<ProgressBar>(R.id.widget_prayer_progress))
        assertNotNull(prayerView.findViewById(R.id.widget_btn_opacity))
        assertNotNull(prayerView.findViewById(R.id.widget_btn_refresh))
        assertNotNull(prayerView.findViewById(R.id.widget_action_quran))
        assertNotNull(prayerView.findViewById(R.id.widget_action_qibla))
        assertNotNull(prayerView.findViewById(R.id.widget_action_adhkar))
        assertNotNull(prayerView.findViewById(R.id.widget_action_tasbih))

        val compactView = RemoteViews(ctx.packageName, R.layout.widget_prayer_compact).apply(ctx, parent)
        assertNotNull(compactView.findViewById<Chronometer>(R.id.widget_chronometer))
        assertNotNull(compactView.findViewById<ProgressBar>(R.id.widget_compact_progress))

        val circleView = RemoteViews(ctx.packageName, R.layout.widget_prayer_circle).apply(ctx, parent)
        assertNotNull(circleView.findViewById<Chronometer>(R.id.widget_chronometer))
        assertNotNull(circleView.findViewById<ProgressBar>(R.id.widget_circle_progress))
    }

    @Test
    fun newNotificationAndMushafDefaultsAreEnabled() {
        val defaults = UserSettings()
        assertTrue(defaults.floatingNotifEnabled)
        assertTrue(defaults.floatingNotifSoundEnabled)
        assertEquals("soft_chime", defaults.floatingNotifSoundStyle)
        assertFalse(defaults.mushafDarkInkStyle)
        assertTrue(defaults.mushafKeepScreenOn)
    }

    @Test
    fun soberBeepRespectsMuteToggleAndRingerMode() {
        val amNormal = android.media.AudioManager.RINGER_MODE_NORMAL
        val amVibrate = android.media.AudioManager.RINGER_MODE_VIBRATE
        val amSilent = android.media.AudioManager.RINGER_MODE_SILENT

        assertTrue(com.example.service.SoberSoundNotifier.shouldPlayBeep(false, true, amNormal))
        assertFalse(com.example.service.SoberSoundNotifier.shouldPlayBeep(true, true, amNormal))
        assertFalse(com.example.service.SoberSoundNotifier.shouldPlayBeep(false, false, amNormal))
        assertFalse(com.example.service.SoberSoundNotifier.shouldPlayBeep(false, true, amVibrate))
        assertFalse(com.example.service.SoberSoundNotifier.shouldPlayBeep(false, true, amSilent))
    }

    @Test
    fun floatingNotificationInfersTypeAcrossLanguages() {
        assertEquals(
            com.example.ui.components.FloatingNotifType.REMINDER,
            com.example.ui.components.FloatingNotification.inferNotifType("حان وقت صلاة المغرب")
        )
        assertEquals(
            com.example.ui.components.FloatingNotifType.REMINDER,
            com.example.ui.components.FloatingNotification.inferNotifType("Rappel de prière : Fajr")
        )
        assertEquals(
            com.example.ui.components.FloatingNotifType.WARNING,
            com.example.ui.components.FloatingNotification.inferNotifType("تعذر تحميل الملف")
        )
        assertEquals(
            com.example.ui.components.FloatingNotifType.SUCCESS,
            com.example.ui.components.FloatingNotification.inferNotifType("تم حفظ العلامة المرجعية")
        )
        assertEquals(
            com.example.ui.components.FloatingNotifType.INFO,
            com.example.ui.components.FloatingNotification.inferNotifType("مرحباً بك في بسم الله")
        )
    }

    @Test
    fun allQuickMenuItemsHaveUniqueKeysAndZeroLatinInArabic() {
        val items = com.example.ui.components.AllQuickMenuItems
        assertEquals("Quick menu keys must be unique", items.size, items.map { it.key }.toSet().size)
        assertTrue("Expected comprehensive hub of 20+ modules", items.size >= 20)
        items.forEach { item ->
            val arLabel = item.label(AppLanguage.AR)
            assertFalse(
                "QuickMenuItem '${item.key}' leaked Latin in AR: '$arLabel'",
                latinRegex.containsMatchIn(arLabel)
            )
            assertFalse("QuickMenuItem '${item.key}' ES label should not be blank", item.label(AppLanguage.ES).isBlank())
        }
    }

    @Test
    fun smartQuickActionsPrioritizePrayerProximityAndFridayContext() {
        val prayerSoon = com.example.ui.components.computeSmartQuickActions(
            com.example.ui.components.FloatingMenuContext(
                currentRoute = "home",
                minutesToNextPrayer = 12L,
                isFriday = false,
            )
        )
        val soonKeys = prayerSoon.map { it.key }
        assertTrue("Expected prayers/qibla prioritized when prayer is soon: $soonKeys", "prayers" in soonKeys && "qibla" in soonKeys)

        val friday = com.example.ui.components.computeSmartQuickActions(
            com.example.ui.components.FloatingMenuContext(
                currentRoute = "home",
                minutesToNextPrayer = 180L,
                isFriday = true,
            )
        )
        val fridayKeys = friday.map { it.key }
        assertTrue("Expected resume_quran prioritized on Friday: $fridayKeys", "resume_quran" in fridayKeys)

        val audioCtx = com.example.ui.components.computeSmartQuickActions(
            com.example.ui.components.FloatingMenuContext(
                currentRoute = "radio",
                minutesToNextPrayer = 180L,
                hasActiveAudio = true,
            )
        )
        val audioKeys = audioCtx.map { it.key }
        assertFalse("Current route should not duplicate in smart suggestions: $audioKeys", "radio" in audioKeys)
    }

    @Test
    fun hizbFooterLabelFormatsPureArabicAndSpanish() {
        val ar = com.example.ui.screens.formatHizbFooterLabel(hizb = 5, juz = 3, lang = AppLanguage.AR, arabicDigits = true)
        assertTrue(ar.contains("٥") && ar.contains("٣"))
        assertFalse("Hizb footer leaked Latin in AR: $ar", latinRegex.containsMatchIn(ar))

        val es = com.example.ui.screens.formatHizbFooterLabel(hizb = 5, juz = 3, lang = AppLanguage.ES, arabicDigits = false)
        assertTrue("Expected Spanish Yuz label: $es", es.contains("Yuz") && es.contains("5") && es.contains("3"))
    }

    @Test
    fun androidCompatProfileCoversAndroid8ThroughRecentVersions() {
        val api26 = com.example.util.AndroidCompatHelper.computeCompatProfile(26)
        assertEquals("8.0", api26.marketingVersion)
        assertTrue(api26.isSupportedRange)
        assertTrue(api26.notificationChannelsSupported)
        assertTrue(api26.pinWidgetSupportedApi)
        assertTrue(api26.vibrationEffectSupported)
        assertFalse(api26.runtimeNotificationPermissionRequired)
        assertFalse(api26.vibratorManagerSupported)
        assertFalse(api26.edgeToEdgeEnforcedByOs)

        val api31 = com.example.util.AndroidCompatHelper.computeCompatProfile(31)
        assertEquals("12", api31.marketingVersion)
        assertTrue(api31.vibratorManagerSupported)
        assertTrue(api31.scopedStorageActive)

        val api33 = com.example.util.AndroidCompatHelper.computeCompatProfile(33)
        assertEquals("13", api33.marketingVersion)
        assertTrue(api33.runtimeNotificationPermissionRequired)
        assertTrue(api33.predictiveBackSupported)

        val api35 = com.example.util.AndroidCompatHelper.computeCompatProfile(35)
        assertEquals("15", api35.marketingVersion)
        assertTrue(api35.fgsMediaPlaybackTypeRequired)
        assertTrue(api35.edgeToEdgeEnforcedByOs)

        val api36 = com.example.util.AndroidCompatHelper.computeCompatProfile(36)
        assertEquals("16", api36.marketingVersion)
        assertTrue(api36.isSupportedRange)

        val arBadge = com.example.util.AndroidCompatHelper.compatBadgeLabel(AppLanguage.AR, 35)
        assertFalse("Arabic compat badge leaked Latin: $arBadge", latinRegex.containsMatchIn(arBadge))
        assertEquals(8, com.example.ui.screens.ONBOARDING_TOTAL_STEPS)
    }

    @Test
    fun expandedThemePalettesAndSubtleCornersAreValid() {
        val palettes = com.example.ui.theme.ThemePalette.entries
        assertEquals(42, palettes.size)
        assertEquals("Theme palette keys must be unique", palettes.size, palettes.map { it.key }.toSet().size)
        palettes.forEach { p ->
            assertFalse("Theme '${p.key}' AR label leaked Latin: ${p.labelAr}", latinRegex.containsMatchIn(p.labelAr))
            assertFalse("Theme '${p.key}' AR description leaked Latin: ${p.descriptionAr}", latinRegex.containsMatchIn(p.descriptionAr))
            assertTrue("Theme '${p.key}' ES label blank", p.label("es").isNotBlank())
            assertTrue("Theme '${p.key}' ES description blank", p.description("es").isNotBlank())
        }
        val shapes = com.example.ui.theme.RafiqShapes
        assertNotNull(shapes.small)
        assertNotNull(shapes.medium)
        assertNotNull(shapes.large)
        assertNotNull(shapes.extraLarge)
    }

    @Test
    fun islamicRadioCatalogExpandedWithValidHttpsStreams() {
        val stations = com.example.data.catalog.IslamicRadioCatalog.bundledStations
        assertTrue("Expected at least 50 bundled HTTPS radio stations, got ${stations.size}", stations.size >= 50)
        assertEquals("Radio station IDs must be unique", stations.size, stations.map { it.id }.toSet().size)
        stations.forEach { st ->
            assertTrue(
                "Invalid HTTPS URL for station '${st.id}': ${st.streamUrl}",
                com.example.data.catalog.IslamicRadioCatalog.isValidHttpsStreamUrl(st.streamUrl)
            )
            assertFalse("Station '${st.id}' AR name leaked Latin: ${st.nameAr}", latinRegex.containsMatchIn(st.nameAr))
        }
    }

    @Test
    fun regionalMushafEditionsAndNewQuickMenuRoutesAreConfigured() {
        val editions = com.example.ui.screens.RegionalMushafEditions
        assertTrue("Expected at least 8 regional Mushaf editions, got ${editions.size}", editions.size >= 8)
        assertEquals("Mushaf edition IDs must be unique", editions.size, editions.map { it.id }.toSet().size)
        editions.forEach { ed ->
            assertFalse("Edition '${ed.id}' AR title leaked Latin: ${ed.titleAr}", latinRegex.containsMatchIn(ed.titleAr))
            assertFalse("Edition '${ed.id}' AR subtitle leaked Latin: ${ed.subtitleAr}", latinRegex.containsMatchIn(ed.subtitleAr))
        }

        val quickKeys = com.example.ui.components.AllQuickMenuItems.map { it.key }.toSet()
        assertTrue("hadith" in quickKeys)
        assertTrue("radio_popup" in quickKeys)
        assertTrue("quran_scripts" in quickKeys)
        assertTrue("library" in quickKeys)
        assertTrue("quick_themes" in quickKeys)
        assertTrue("quick_prayers" in quickKeys)
        assertTrue("quick_dua" in quickKeys)
        assertTrue("quick_ai" in quickKeys)
        assertTrue("smart_popup" in quickKeys)
    }
}
