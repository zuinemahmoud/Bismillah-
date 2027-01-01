package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.catalog.IslamicCatalogExtras
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserSettings
import com.example.domain.AsrJuristic
import com.example.domain.HighLatitudeRule
import com.example.domain.PrayerMethod
import com.example.domain.PrayerName
import com.example.domain.PrayerTimeCalculator
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.ui.components.formatLocalizedDigits
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.Calendar
import java.util.TimeZone

/**
 * Shared glassmorphic styling, transparency, animated motif control, directionality,
 * prayer snapshot calculation, and refresh helper for all 10 Bismillah home screen widgets.
 */
object WidgetStyleHelper {

    const val THEME_EMERALD = "emerald_glass"
    const val THEME_MIDNIGHT = "midnight_glass"
    const val THEME_GOLD = "gold_glass"
    const val THEME_PEARL = "pearl_glass"
    const val THEME_OBSIDIAN_GOLD = "obsidian_gold"

    val OPACITY_PRESETS = listOf(20, 45, 70, 90)

    data class WidgetPalette(
        val bgTintDrawable: Int,
        val primaryTextColor: Int,
        val secondaryTextColor: Int,
        val accentTextColor: Int,
        val pillTextColor: Int,
    )

    fun resolvePalette(themeKey: String, highContrast: Boolean = false): WidgetPalette {
        val base = when (themeKey) {
            THEME_MIDNIGHT -> WidgetPalette(
                bgTintDrawable = R.drawable.bg_widget_tint_midnight,
                primaryTextColor = Color.parseColor("#FFFFFF"),
                secondaryTextColor = Color.parseColor("#D4DEEF"),
                accentTextColor = Color.parseColor("#E5C467"),
                pillTextColor = Color.parseColor("#FFFFFF"),
            )
            THEME_GOLD -> WidgetPalette(
                bgTintDrawable = R.drawable.bg_widget_tint_gold,
                primaryTextColor = Color.parseColor("#FFFDF7"),
                secondaryTextColor = Color.parseColor("#EFE3C8"),
                accentTextColor = Color.parseColor("#F5D376"),
                pillTextColor = Color.parseColor("#FFFDF7"),
            )
            THEME_PEARL -> WidgetPalette(
                bgTintDrawable = R.drawable.bg_widget_tint_pearl,
                primaryTextColor = Color.parseColor("#183229"),
                secondaryTextColor = Color.parseColor("#3B5248"),
                accentTextColor = Color.parseColor("#8C6214"),
                pillTextColor = Color.parseColor("#183229"),
            )
            THEME_OBSIDIAN_GOLD -> WidgetPalette(
                bgTintDrawable = R.drawable.bg_widget_tint_obsidian_gold,
                primaryTextColor = Color.parseColor("#FFFFFF"),
                secondaryTextColor = Color.parseColor("#C7CBD6"),
                accentTextColor = Color.parseColor("#E5BA47"),
                pillTextColor = Color.parseColor("#FFFFFF"),
            )
            else -> WidgetPalette(
                bgTintDrawable = R.drawable.bg_widget_tint_emerald,
                primaryTextColor = Color.parseColor("#FFFFFF"),
                secondaryTextColor = Color.parseColor("#D9EFE8"),
                accentTextColor = Color.parseColor("#DFB753"),
                pillTextColor = Color.parseColor("#FFFFFF"),
            )
        }
        if (highContrast) {
            return base.copy(
                primaryTextColor = Color.parseColor("#FFFFFF"),
                secondaryTextColor = Color.parseColor("#FFFF00"),
                accentTextColor = Color.parseColor("#00FFFF"),
                pillTextColor = Color.parseColor("#FFFFFF")
            )
        }
        return base
    }

    fun computeElapsedProgressPercent(nowMs: Long, prevMs: Long, nextMs: Long): Int {
        val span = (nextMs - prevMs).coerceAtLeast(1L)
        val elapsed = (nowMs - prevMs).coerceIn(0L, span)
        return ((elapsed * 100L) / span).toInt().coerceIn(5, 100)
    }

    fun computeElapsedProgressPercent(times: com.example.domain.DailyPrayerTimes, nowMs: Long): Int {
        val five = times.listOfFive()
        val nextIdx = five.indexOfFirst { it.second > nowMs }
        val (prevMs, nextMs) = when {
            nextIdx == 0 -> (times.fajrMillis - 6 * 3_600_000L) to times.fajrMillis
            nextIdx > 0 -> five[nextIdx - 1].second to five[nextIdx].second
            else -> times.ishaMillis to times.tomorrowFajrMillis
        }
        return computeElapsedProgressPercent(nowMs, prevMs, nextMs)
    }

    fun applyGlassBackground(views: RemoteViews, settings: UserSettings): WidgetPalette {
        val palette = resolvePalette(settings.widgetThemeKey, settings.widgetHighContrast)
        val opacityInput = if (settings.widgetHighContrast) settings.widgetOpacityPercent.coerceAtLeast(65) else settings.widgetOpacityPercent
        val alpha255 = ((opacityInput.coerceIn(10, 95) / 100f) * 255f).toInt().coerceIn(26, 242)
        views.setImageViewResource(R.id.widget_bg_tint, palette.bgTintDrawable)
        views.setInt(R.id.widget_bg_tint, "setImageAlpha", alpha255)
        if (settings.widgetAnimatedMotifs) {
            views.setViewVisibility(R.id.widget_motif_flipper, View.VISIBLE)
            views.setViewVisibility(R.id.widget_motif_static, View.GONE)
        } else {
            views.setViewVisibility(R.id.widget_motif_flipper, View.GONE)
            views.setViewVisibility(R.id.widget_motif_static, View.VISIBLE)
        }
        return palette
    }

    fun applyScaledTextSize(views: RemoteViews, viewId: Int, baseSp: Float, textScale: Float) {
        views.setTextViewTextSize(viewId, android.util.TypedValue.COMPLEX_UNIT_SP, baseSp * textScale.coerceIn(0.85f, 1.4f))
    }

    fun openRouteIntent(context: Context, reqCode: Int, route: String): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("extra_open_route", route)
        }
        return PendingIntent.getActivity(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    data class PrayerWidgetSnapshot(
        val locationLabel: String,
        val times: com.example.domain.DailyPrayerTimes,
        val nextName: PrayerName,
        val nextMillis: Long,
        val remainingMillis: Long,
        val hijriDate: com.example.domain.HijriDate,
        val hijriFormatted: String,
        val progressPercent: Int,
        val staticCountdown: String,
    )

    fun prayerLabel(p: PrayerName, lang: AppLanguage): String = when (p) {
        PrayerName.FAJR -> pickLang(lang, "الفجر", "Fajr", "Fajr", "Fajr")
        PrayerName.SUNRISE -> pickLang(lang, "الشروق", "Chorouq", "Sunrise", "Amanecer")
        PrayerName.DHUHR -> pickLang(lang, "الظهر", "Dhuhr", "Dhuhr", "Dhuhr")
        PrayerName.ASR -> pickLang(lang, "العصر", "Asr", "Asr", "Asr")
        PrayerName.MAGHRIB -> pickLang(lang, "المغرب", "Maghrib", "Maghrib", "Maghrib")
        PrayerName.ISHA -> pickLang(lang, "العشاء", "Isha", "Isha", "Isha")
    }

    fun resolvePrayerSnapshot(settings: UserSettings, nowMs: Long = System.currentTimeMillis()): PrayerWidgetSnapshot {
        val lang = settings.language
        val loc = com.example.data.catalog.WorldRegionsCatalog.resolveActiveLocation(settings)
        val times = com.example.service.PersistentPrayerNotificationManager
            .resolveTodayAndTomorrowTimes(settings, nowMs)
            .first
        val (nextName, nextMs) = times.nextPrayer(nowMs)
        val remainingMs = (nextMs - nowMs).coerceAtLeast(0L)
        val diffMin = remainingMs / 60_000L
        val useArDigits = settings.useArabicIndicNumerals
        val staticCountdown = formatLocalizedDigits(
            if (lang == AppLanguage.AR) "${diffMin / 60} س ${diffMin % 60} د"
            else "${diffMin / 60}h ${diffMin % 60}m",
            useArDigits
        )
        val cal = Calendar.getInstance(TimeZone.getTimeZone(loc.timeZoneId)).apply {
            timeInMillis = nowMs
            add(Calendar.DAY_OF_MONTH, settings.hijriOffsetDays)
        }
        val hijriDate = PrayerTimeCalculator.gregorianToHijri(cal)
        val hijriFormatted = formatLocalizedDigits(hijriDate.format(lang.code, useArDigits), useArDigits)
        return PrayerWidgetSnapshot(
            locationLabel = loc.locationWithMosqueLabel(lang, useArDigits),
            times = times,
            nextName = nextName,
            nextMillis = nextMs,
            remainingMillis = remainingMs,
            hijriDate = hijriDate,
            hijriFormatted = hijriFormatted,
            progressPercent = computeElapsedProgressPercent(times, nowMs),
            staticCountdown = staticCountdown,
        )
    }

    fun applyDirection(views: RemoteViews, rootViewId: Int, lang: AppLanguage) {
        val dir = if (lang.isRtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        views.setInt(rootViewId, "setLayoutDirection", dir)
    }

    fun nextOpacityPreset(currentPercent: Int): Int {
        return OPACITY_PRESETS.firstOrNull { it > currentPercent } ?: OPACITY_PRESETS.first()
    }

    fun refreshAllWidgets(context: Context) {
        val appCtx = context.applicationContext
        val mgr = AppWidgetManager.getInstance(appCtx)
        val providers = listOf(
            PrayerWidgetProvider::class.java,
            PrayerCompactWidgetProvider::class.java,
            PrayerCircleWidgetProvider::class.java,
            IstighfarWidgetProvider::class.java,
            ShortcutsWidgetProvider::class.java,
            QuranResumeWidgetProvider::class.java,
            TasbihWidgetProvider::class.java,
            AdhkarWidgetProvider::class.java,
            AlFaqihWidgetProvider::class.java,
            HadithOfDayWidgetProvider::class.java,
        )
        providers.forEach { cls ->
            val ids = mgr.getAppWidgetIds(ComponentName(appCtx, cls))
            if (ids.isNotEmpty()) {
                val intent = Intent(appCtx, cls).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                appCtx.sendBroadcast(intent)
            }
        }
    }
}

class PrayerWidgetProvider : AppWidgetProvider() {

    companion object {
        const val ACTION_REFRESH = "com.example.bismillah.WIDGET_PRAYER_REFRESH"
        const val ACTION_CYCLE_OPACITY = "com.example.bismillah.WIDGET_PRAYER_CYCLE_OPACITY"
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REFRESH -> {
                val pending = goAsync()
                val appCtx = context.applicationContext
                Thread {
                    try {
                        runCatching {
                            val mgr = AppWidgetManager.getInstance(appCtx)
                            val ids = mgr.getAppWidgetIds(ComponentName(appCtx, PrayerWidgetProvider::class.java))
                            renderWidgets(appCtx, mgr, ids)
                        }
                    } finally {
                        pending.finish()
                    }
                }.start()
            }
            ACTION_CYCLE_OPACITY -> {
                val pending = goAsync()
                val appCtx = context.applicationContext
                Thread {
                    try {
                        runCatching {
                            val repo = UserPreferencesRepository(appCtx)
                            runBlocking {
                                val current = repo.settingsFlow.first()
                                repo.setWidgetOpacityPercent(
                                    WidgetStyleHelper.nextOpacityPreset(current.widgetOpacityPercent)
                                )
                            }
                            WidgetStyleHelper.refreshAllWidgets(appCtx)
                        }
                    } finally {
                        pending.finish()
                    }
                }.start()
            }
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        val appCtx = context.applicationContext
        Thread {
            try {
                runCatching { renderWidgets(appCtx, appWidgetManager, appWidgetIds) }
            } finally {
                pending.finish()
            }
        }.start()
    }

    private fun renderWidgets(appCtx: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val settings = runBlocking { UserPreferencesRepository(appCtx).settingsFlow.first() }
        val lang = settings.language
        val now = System.currentTimeMillis()
        val snap = WidgetStyleHelper.resolvePrayerSnapshot(settings, now)
        val times = snap.times
        val nextName = snap.nextName
        val nextMs = snap.nextMillis
        val remainingMs = snap.remainingMillis
        val useArDigits = settings.useArabicIndicNumerals
        fun fmtDigits(raw: String): String = formatLocalizedDigits(raw, useArDigits)
        val staticCountdown = snap.staticCountdown
        val hijri = snap.hijriFormatted
        val cityLabel = snap.locationLabel
        val brandLabel = pickLang(lang, "بِسْمِ اللَّهِ", "BISMILLAH", "BISMILLAH", "BISMILLAH")
        val remainingLabel = pickLang(lang, "المتبقي", "Reste", "Left", "Restante")
        val quranLabel = pickLang(lang, "القرآن", "Coran", "Quran", "Corán")
        val qiblaLabel = pickLang(lang, "القبلة", "Qibla", "Qibla", "Alquibla")
        val companionLabel = pickLang(lang, "الحصن", "Hisn", "Hisn", "Hisn")
        val tasbihLabel = pickLang(lang, "الاستغفار", "Istighfar", "Istighfar", "Istighfar")

        val summary = listOf(
            PrayerName.FAJR to times.fajrMillis,
            PrayerName.DHUHR to times.dhuhrMillis,
            PrayerName.ASR to times.asrMillis,
            PrayerName.MAGHRIB to times.maghribMillis,
            PrayerName.ISHA to times.ishaMillis,
        ).joinToString(" · ") { (p, ms) -> "${WidgetStyleHelper.prayerLabel(p, lang)} ${times.formatTimeLocalized(ms, settings.use24HourFormat, lang.code)}" }

        val refreshPi = PendingIntent.getBroadcast(
            appCtx, 8001,
            Intent(appCtx, PrayerWidgetProvider::class.java).apply { action = ACTION_REFRESH },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val opacityPi = PendingIntent.getBroadcast(
            appCtx, 8002,
            Intent(appCtx, PrayerWidgetProvider::class.java).apply { action = ACTION_CYCLE_OPACITY },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val openPrayersPi = WidgetStyleHelper.openRouteIntent(appCtx, 8003, "prayer")
        val openQuranPi = WidgetStyleHelper.openRouteIntent(appCtx, 8004, "quran")
        val openQiblaPi = WidgetStyleHelper.openRouteIntent(appCtx, 8005, "qibla")
        val openCompanionPi = WidgetStyleHelper.openRouteIntent(appCtx, 8006, "hisn")
        val openTasbihPi = WidgetStyleHelper.openRouteIntent(appCtx, 8007, "tasbih")

        val chronoBase = SystemClock.elapsedRealtime() + remainingMs
        val progressPct = snap.progressPercent

        appWidgetIds.forEach { widgetId ->
            val views = RemoteViews(appCtx.packageName, R.layout.widget_prayer).apply {
                val palette = WidgetStyleHelper.applyGlassBackground(this, settings)
                WidgetStyleHelper.applyDirection(this, R.id.widget_root, lang)

                setTextViewText(R.id.widget_brand, brandLabel)
                setTextColor(R.id.widget_brand, palette.secondaryTextColor)

                setTextViewText(R.id.widget_city, cityLabel)
                setTextColor(R.id.widget_city, palette.accentTextColor)

                setTextViewText(R.id.widget_hijri, hijri)
                setTextColor(R.id.widget_hijri, palette.secondaryTextColor)

                setTextViewText(R.id.widget_next_prayer, fmtDigits("${WidgetStyleHelper.prayerLabel(nextName, lang)} · ${times.formatTimeLocalized(nextMs, settings.use24HourFormat, lang.code)}"))
                setTextColor(R.id.widget_next_prayer, palette.primaryTextColor)

                setTextViewText(R.id.widget_remaining_label, remainingLabel)
                setTextColor(R.id.widget_remaining_label, palette.accentTextColor)

                setProgressBar(R.id.widget_prayer_progress, 100, progressPct, false)

                setTextViewText(R.id.widget_all_prayers, fmtDigits(summary))
                setTextColor(R.id.widget_all_prayers, palette.secondaryTextColor)

                setTextColor(R.id.widget_btn_opacity, palette.accentTextColor)
                setTextColor(R.id.widget_btn_refresh, palette.primaryTextColor)

                setTextViewText(R.id.widget_action_quran, quranLabel)
                setTextColor(R.id.widget_action_quran, palette.pillTextColor)
                setTextViewText(R.id.widget_action_qibla, qiblaLabel)
                setTextColor(R.id.widget_action_qibla, palette.pillTextColor)
                setTextViewText(R.id.widget_action_adhkar, companionLabel)
                setTextColor(R.id.widget_action_adhkar, palette.pillTextColor)
                setTextViewText(R.id.widget_action_tasbih, tasbihLabel)
                setTextColor(R.id.widget_action_tasbih, palette.pillTextColor)

                if (settings.widgetShowCountdownSeconds && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    setViewVisibility(R.id.widget_chronometer, View.VISIBLE)
                    setViewVisibility(R.id.widget_countdown, View.GONE)
                    setChronometerCountDown(R.id.widget_chronometer, true)
                    setChronometer(R.id.widget_chronometer, chronoBase, null, true)
                    setTextColor(R.id.widget_chronometer, palette.primaryTextColor)
                } else {
                    setViewVisibility(R.id.widget_chronometer, View.GONE)
                    setViewVisibility(R.id.widget_countdown, View.VISIBLE)
                    setTextViewText(R.id.widget_countdown, staticCountdown)
                    setTextColor(R.id.widget_countdown, palette.primaryTextColor)
                }

                // Interactive actions
                setOnClickPendingIntent(R.id.widget_prayer_hero, openPrayersPi)
                setOnClickPendingIntent(R.id.widget_root, openPrayersPi)
                setOnClickPendingIntent(R.id.widget_btn_refresh, refreshPi)
                setOnClickPendingIntent(R.id.widget_btn_opacity, opacityPi)
                setOnClickPendingIntent(R.id.widget_action_quran, openQuranPi)
                setOnClickPendingIntent(R.id.widget_action_qibla, openQiblaPi)
                setOnClickPendingIntent(R.id.widget_action_adhkar, openCompanionPi)
                setOnClickPendingIntent(R.id.widget_action_tasbih, openTasbihPi)
            }
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }
}
