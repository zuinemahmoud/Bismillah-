package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.R
import com.example.data.catalog.IslamicCatalogExtras
import com.example.data.catalog.QuranCatalog
import com.example.data.preferences.UserPreferencesRepository
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.ui.components.formatLocalizedDigits
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.Calendar

/**
 * Widget 2: Glassmorphic Animated Quran Resume Widget.
 * Respects Riwaya transparency (only displays Hafs page number when active Riwaya is Hafs).
 */
class QuranResumeWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        val appCtx = context.applicationContext
        Thread {
            try {
                runCatching {
                    val s = runBlocking { UserPreferencesRepository(appCtx).settingsFlow.first() }
                    val meta = QuranCatalog.surahByNumber(s.lastSurah)
                    val title = when (s.language) {
                        AppLanguage.AR -> "القرآن الكريم · متابعة القراءة"
                        AppLanguage.EN -> "Quran · Resume Reading"
                        AppLanguage.FR -> "Coran · Reprendre"
                        AppLanguage.ES -> "Corán · Continuar lectura"
                    }
                    val pageNote = if (s.activeRiwayaId == "hafs") {
                        when (s.language) {
                            AppLanguage.AR -> " · ص ${s.lastPage}"
                            AppLanguage.ES -> " · pág. ${s.lastPage}"
                            else -> " · p.${s.lastPage}"
                        }
                    } else ""
                    val posRaw = if (s.language == AppLanguage.AR) {
                        "سورة ${meta?.nameArabic ?: s.lastSurah} · آية ${s.lastAyah}$pageNote"
                    } else {
                        "${meta?.nameLatin ?: "Surah ${s.lastSurah}"} · v.${s.lastAyah}$pageNote"
                    }
                    val ctaRaw = when (s.language) {
                        AppLanguage.AR -> "اضغط للفتح · ${s.pagesReadToday} ص اليوم"
                        AppLanguage.EN -> "Tap to open · ${s.pagesReadToday} p. today"
                        AppLanguage.FR -> "Appuyez pour ouvrir · ${s.pagesReadToday} p. aujourd'hui"
                        AppLanguage.ES -> "Toca para abrir · ${s.pagesReadToday} pág. hoy"
                    }
                    val pos = formatLocalizedDigits(posRaw, s.useArabicIndicNumerals)
                    val cta = formatLocalizedDigits(ctaRaw, s.useArabicIndicNumerals)
                    val pi = WidgetStyleHelper.openRouteIntent(appCtx, 8101, "quran")
                    appWidgetIds.forEach { id ->
                        val views = RemoteViews(appCtx.packageName, R.layout.widget_quran_resume).apply {
                            val palette = WidgetStyleHelper.applyGlassBackground(this, s)
                            WidgetStyleHelper.applyDirection(this, R.id.widget_quran_root, s.language)
                            setTextViewText(R.id.widget_quran_title, title)
                            setTextColor(R.id.widget_quran_title, palette.accentTextColor)
                            setTextViewText(R.id.widget_quran_position, pos)
                            setTextColor(R.id.widget_quran_position, palette.primaryTextColor)
                            setTextViewText(R.id.widget_quran_ayah, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ")
                            setTextColor(R.id.widget_quran_ayah, palette.secondaryTextColor)
                            setTextViewText(R.id.widget_quran_cta, cta)
                            setTextColor(R.id.widget_quran_cta, palette.accentTextColor)
                            setOnClickPendingIntent(R.id.widget_quran_root, pi)
                        }
                        appWidgetManager.updateAppWidget(id, views)
                    }
                }
            } finally {
                pending.finish()
            }
        }.start()
    }
}

/**
 * Widget 3: Interactive Glassmorphic Tasbih Widget (+1 / Switch Dhikr / Reset persisted immediately).
 */
class TasbihWidgetProvider : AppWidgetProvider() {
    companion object {
        const val ACTION_INC = "com.example.bismillah.WIDGET_TASBIH_INC"
        const val ACTION_RESET = "com.example.bismillah.WIDGET_TASBIH_RESET"
        const val ACTION_NEXT_PHRASE = "com.example.bismillah.WIDGET_TASBIH_NEXT_PHRASE"
        internal val PHRASES = listOf(
            "سُبْحَانَ اللَّهِ",
            "الْحَمْدُ لِلَّهِ",
            "اللَّهُ أَكْبَرُ",
            "لَا إِلَهَ إِلَّا اللَّهُ",
            "أَسْتَغْفِرُ اللَّهَ",
            "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ"
        )
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_INC || intent.action == ACTION_RESET || intent.action == ACTION_NEXT_PHRASE) {
            val pending = goAsync()
            val appCtx = context.applicationContext
            Thread {
                try {
                    runCatching {
                        val repo = UserPreferencesRepository(appCtx)
                        runBlocking {
                            val current = repo.settingsFlow.first()
                            when (intent.action) {
                                ACTION_RESET -> repo.saveTasbih(0, current.tasbihTarget, current.tasbihPhraseIndex)
                                ACTION_NEXT_PHRASE -> repo.saveTasbih(
                                    0,
                                    current.tasbihTarget,
                                    (current.tasbihPhraseIndex + 1) % PHRASES.size
                                )
                                else -> repo.saveTasbih(
                                    current.tasbihCount + 1,
                                    current.tasbihTarget,
                                    current.tasbihPhraseIndex
                                )
                            }
                        }
                        val mgr = AppWidgetManager.getInstance(appCtx)
                        val ids = mgr.getAppWidgetIds(ComponentName(appCtx, TasbihWidgetProvider::class.java))
                        renderAll(appCtx, mgr, ids)
                    }
                } finally {
                    pending.finish()
                }
            }.start()
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        val appCtx = context.applicationContext
        Thread {
            try {
                runCatching { renderAll(appCtx, appWidgetManager, appWidgetIds) }
            } finally {
                pending.finish()
            }
        }.start()
    }

    private fun renderAll(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        val s = runBlocking { UserPreferencesRepository(ctx).settingsFlow.first() }
        val phrase = PHRASES.getOrElse(s.tasbihPhraseIndex % PHRASES.size) { PHRASES.first() }
        val incPi = PendingIntent.getBroadcast(
            ctx, 8201,
            Intent(ctx, TasbihWidgetProvider::class.java).apply { action = ACTION_INC },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val resetPi = PendingIntent.getBroadcast(
            ctx, 8202,
            Intent(ctx, TasbihWidgetProvider::class.java).apply { action = ACTION_RESET },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val nextPhrasePi = PendingIntent.getBroadcast(
            ctx, 8204,
            Intent(ctx, TasbihWidgetProvider::class.java).apply { action = ACTION_NEXT_PHRASE },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val openPi = WidgetStyleHelper.openRouteIntent(ctx, 8203, "tasbih")
        ids.forEach { id ->
            val views = RemoteViews(ctx.packageName, R.layout.widget_tasbih).apply {
                val palette = WidgetStyleHelper.applyGlassBackground(this, s)
                WidgetStyleHelper.applyDirection(this, R.id.widget_tasbih_root, s.language)
                setTextViewText(R.id.widget_tasbih_phrase, phrase)
                setTextColor(R.id.widget_tasbih_phrase, palette.accentTextColor)
                setTextViewText(
                    R.id.widget_tasbih_count,
                    formatLocalizedDigits("${s.tasbihCount} / ${s.tasbihTarget}", s.useArabicIndicNumerals)
                )
                setTextColor(R.id.widget_tasbih_count, palette.primaryTextColor)
                setTextColor(R.id.widget_tasbih_inc, palette.primaryTextColor)
                setTextColor(R.id.widget_tasbih_next, palette.accentTextColor)
                setTextColor(R.id.widget_tasbih_reset, palette.pillTextColor)
                setOnClickPendingIntent(R.id.widget_tasbih_inc, incPi)
                setOnClickPendingIntent(R.id.widget_tasbih_next, nextPhrasePi)
                setOnClickPendingIntent(R.id.widget_tasbih_reset, resetPi)
                setOnClickPendingIntent(R.id.widget_tasbih_root, openPi)
            }
            mgr.updateAppWidget(id, views)
        }
    }
}

/**
 * Widget 4: Glassmorphic Animated Hisn al-Muslim / Adhkar of the moment (Morning / Evening / Sleep / All).
 * Supports offline cycling (⇄) through verified entries with exact source citations.
 */
class AdhkarWidgetProvider : AppWidgetProvider() {

    companion object {
        const val ACTION_NEXT_DHIKR = "com.example.bismillah.WIDGET_ADHKAR_NEXT"
        private const val PREFS_NAME = "bismillah_widget_prefs"
        private const val KEY_OFFSET = "adhkar_widget_offset"

        fun selectDailyDhikr(
            dayOfYear: Int,
            category: String,
            manualOffset: Int = 0,
            pool: List<com.example.data.catalog.DhikrEntry> = IslamicCatalogExtras.allAdhkar,
        ): com.example.data.catalog.DhikrEntry? {
            if (pool.isEmpty()) return null
            val filtered = pool.filter { it.category == category }.ifEmpty { pool }
            val sourcePool = if (manualOffset == 0) filtered else pool
            val idx = ((dayOfYear + manualOffset) % sourcePool.size + sourcePool.size) % sourcePool.size
            return sourcePool[idx]
        }

        fun formatCategoryLabel(category: String, lang: AppLanguage): String = when (category) {
            "morning" -> pickLang(lang, "حصن المسلم · أذكار الصباح", "Hisn · Matin", "Hisn · Morning", "Hisn · Mañana")
            "evening" -> pickLang(lang, "حصن المسلم · أذكار المساء", "Hisn · Soir", "Hisn · Evening", "Hisn · Tarde")
            "sleep" -> pickLang(lang, "حصن المسلم · أذكار النوم", "Hisn · Sommeil", "Hisn · Sleep", "Hisn · Sueño")
            "after_prayer" -> pickLang(lang, "حصن المسلم · بعد الصلاة", "Hisn · Après la prière", "Hisn · After prayer", "Hisn · Tras orar")
            "ruqya" -> pickLang(lang, "حصن المسلم · الرقية", "Hisn · Ruqya", "Hisn · Ruqya", "Hisn · Ruqya")
            else -> pickLang(lang, "حصن المسلم · دعاء اليوم", "Hisn · Invocation du jour", "Hisn · Dua of the day", "Hisn · Súplica del día")
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_NEXT_DHIKR) {
            val pending = goAsync()
            val appCtx = context.applicationContext
            Thread {
                try {
                    runCatching {
                        val sp = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        val nextOffset = sp.getInt(KEY_OFFSET, 0) + 1
                        sp.edit().putInt(KEY_OFFSET, nextOffset).apply()
                        val mgr = AppWidgetManager.getInstance(appCtx)
                        val ids = mgr.getAppWidgetIds(ComponentName(appCtx, AdhkarWidgetProvider::class.java))
                        renderAll(appCtx, mgr, ids)
                    }
                } finally {
                    pending.finish()
                }
            }.start()
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        val appCtx = context.applicationContext
        Thread {
            try {
                runCatching { renderAll(appCtx, appWidgetManager, appWidgetIds) }
            } finally {
                pending.finish()
            }
        }.start()
    }

    private fun renderAll(appCtx: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val s = runBlocking { UserPreferencesRepository(appCtx).settingsFlow.first() }
        val lang = s.language
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val defaultCategory = when {
            hour in 4..11 -> "morning"
            hour in 12..20 -> "evening"
            else -> "sleep"
        }
        val offset = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getInt(KEY_OFFSET, 0)
        val entry = selectDailyDhikr(cal.get(Calendar.DAY_OF_YEAR), defaultCategory, offset) ?: return
        val label = formatCategoryLabel(entry.category, lang)
        val repeatSuffix = if (entry.repeatCount > 1) {
            formatLocalizedDigits(
                if (lang == AppLanguage.AR) " · ${entry.repeatCount} مرات" else " · ${entry.repeatCount}×",
                s.useArabicIndicNumerals
            )
        } else ""
        val sourceText = entry.sourceLabel(lang, s.useArabicIndicNumerals) + repeatSuffix
        val translationText = when (lang) {
            AppLanguage.AR -> ""
            AppLanguage.FR -> entry.fr
            AppLanguage.EN, AppLanguage.ES -> entry.en
        }
        val nextPi = PendingIntent.getBroadcast(
            appCtx, 8302,
            Intent(appCtx, AdhkarWidgetProvider::class.java).apply { action = ACTION_NEXT_DHIKR },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val pi = WidgetStyleHelper.openRouteIntent(appCtx, 8301, "hisn")
        appWidgetIds.forEach { id ->
            val views = RemoteViews(appCtx.packageName, R.layout.widget_adhkar).apply {
                val palette = WidgetStyleHelper.applyGlassBackground(this, s)
                WidgetStyleHelper.applyDirection(this, R.id.widget_adhkar_root, lang)
                setTextViewText(R.id.widget_adhkar_label, label)
                setTextColor(R.id.widget_adhkar_label, palette.accentTextColor)
                setTextViewText(R.id.widget_adhkar_text, entry.arabic)
                setTextColor(R.id.widget_adhkar_text, palette.primaryTextColor)
                if (translationText.isNotBlank()) {
                    setViewVisibility(R.id.widget_adhkar_translation, android.view.View.VISIBLE)
                    setTextViewText(R.id.widget_adhkar_translation, translationText)
                    setTextColor(R.id.widget_adhkar_translation, palette.secondaryTextColor)
                } else {
                    setViewVisibility(R.id.widget_adhkar_translation, android.view.View.GONE)
                }
                setTextViewText(R.id.widget_adhkar_source, sourceText)
                setTextColor(R.id.widget_adhkar_source, palette.accentTextColor)
                setTextColor(R.id.widget_adhkar_next, palette.accentTextColor)
                setOnClickPendingIntent(R.id.widget_adhkar_next, nextPi)
                setOnClickPendingIntent(R.id.widget_adhkar_root, pi)
            }
            appWidgetManager.updateAppWidget(id, views)
        }
    }
}

/**
 * Widget 5: Glassmorphic Animated Al-Faqih Quick Access (opens screen directly; never starts mic automatically).
 */
class AlFaqihWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        val appCtx = context.applicationContext
        Thread {
            try {
                runCatching {
                    val s = runBlocking { UserPreferencesRepository(appCtx).settingsFlow.first() }
                    val title = when (s.language) {
                        AppLanguage.AR -> "الفقيه · مساعد توثيقي"
                        AppLanguage.EN -> "Al-Faqih · Reference Guide"
                        AppLanguage.FR -> "Al-Faqih · Guide documentaire"
                        AppLanguage.ES -> "Al-Faqih · Guía de consulta"
                    }
                    val sub = when (s.language) {
                        AppLanguage.AR -> "اضغط لطرح سؤال موثق (دون تشغيل الميكروفون تلقائيًا)"
                        AppLanguage.EN -> "Tap to ask a documented question"
                        AppLanguage.FR -> "Appuyez pour ouvrir Al-Faqih"
                        AppLanguage.ES -> "Toca para hacer una pregunta documentada"
                    }
                    val pi = WidgetStyleHelper.openRouteIntent(appCtx, 8401, "assistant")
                    appWidgetIds.forEach { id ->
                        val views = RemoteViews(appCtx.packageName, R.layout.widget_al_faqih).apply {
                            val palette = WidgetStyleHelper.applyGlassBackground(this, s)
                            WidgetStyleHelper.applyDirection(this, R.id.widget_faqih_root, s.language)
                            setTextViewText(R.id.widget_faqih_title, title)
                            setTextColor(R.id.widget_faqih_title, palette.accentTextColor)
                            setTextViewText(R.id.widget_faqih_sub, sub)
                            setTextColor(R.id.widget_faqih_sub, palette.secondaryTextColor)
                            setOnClickPendingIntent(R.id.widget_faqih_root, pi)
                        }
                        appWidgetManager.updateAppWidget(id, views)
                    }
                }
            } finally {
                pending.finish()
            }
        }.start()
    }
}

/**
 * Widget 6: Compact 4x1 Split Glass Prayer Strip with Amber-Gold Elapsed Progress & Side Hijri Pill (232704).
 */
class PrayerCompactWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        val appCtx = context.applicationContext
        Thread {
            try {
                runCatching {
                    val s = runBlocking { UserPreferencesRepository(appCtx).settingsFlow.first() }
                    val lang = s.language
                    val now = System.currentTimeMillis()
                    val snap = WidgetStyleHelper.resolvePrayerSnapshot(s, now)
                    val times = snap.times
                    val nextName = snap.nextName
                    val nextMs = snap.nextMillis
                    val remainingMs = snap.remainingMillis
                    val staticCountdown = snap.staticCountdown
                    val hijri = snap.hijriDate
                    val nextLbl = WidgetStyleHelper.prayerLabel(nextName, lang)
                    val progressPct = snap.progressPercent
                    val chronoBase = android.os.SystemClock.elapsedRealtime() + remainingMs
                    val openPi = WidgetStyleHelper.openRouteIntent(appCtx, 8501, "prayer")
                    val fmt = { raw: String -> formatLocalizedDigits(raw, s.useArabicIndicNumerals) }
                    val cityLbl = snap.locationLabel

                    appWidgetIds.forEach { id ->
                        val views = RemoteViews(appCtx.packageName, R.layout.widget_prayer_compact).apply {
                            val palette = WidgetStyleHelper.applyGlassBackground(this, s)
                            WidgetStyleHelper.applyDirection(this, R.id.widget_compact_root, lang)
                            setTextViewText(R.id.widget_compact_next_prayer, fmt("$nextLbl · ${times.formatTimeLocalized(nextMs, s.use24HourFormat, lang.code)}"))
                            setTextColor(R.id.widget_compact_next_prayer, palette.primaryTextColor)
                            setProgressBar(R.id.widget_compact_progress, 100, progressPct, false)
                            setTextViewText(R.id.widget_compact_city, cityLbl)
                            setTextColor(R.id.widget_compact_city, palette.secondaryTextColor)
                            setTextViewText(R.id.widget_compact_hijri_day, fmt("${hijri.day} ${hijri.monthName(lang.code)}"))
                            setTextColor(R.id.widget_compact_hijri_day, palette.accentTextColor)
                            setTextViewText(R.id.widget_compact_hijri_year, fmt("${hijri.year} " + if (lang == AppLanguage.AR) "هـ" else "H"))
                            setTextColor(R.id.widget_compact_hijri_year, palette.secondaryTextColor)

                            if (s.widgetShowCountdownSeconds && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                                setViewVisibility(R.id.widget_chronometer, android.view.View.VISIBLE)
                                setViewVisibility(R.id.widget_compact_countdown, android.view.View.GONE)
                                setChronometerCountDown(R.id.widget_chronometer, true)
                                setChronometer(R.id.widget_chronometer, chronoBase, null, true)
                                setTextColor(R.id.widget_chronometer, palette.accentTextColor)
                            } else {
                                setViewVisibility(R.id.widget_chronometer, android.view.View.GONE)
                                setViewVisibility(R.id.widget_compact_countdown, android.view.View.VISIBLE)
                                setTextViewText(R.id.widget_compact_countdown, staticCountdown)
                                setTextColor(R.id.widget_compact_countdown, palette.accentTextColor)
                            }
                            setOnClickPendingIntent(R.id.widget_compact_root, openPi)
                        }
                        appWidgetManager.updateAppWidget(id, views)
                    }
                }
            } finally {
                pending.finish()
            }
        }.start()
    }
}

/**
 * Widget 7: Circular 3x3 Glassmorphic Clock & Outer Prayer Progress Ring (232651).
 */
class PrayerCircleWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        val appCtx = context.applicationContext
        Thread {
            try {
                runCatching {
                    val s = runBlocking { UserPreferencesRepository(appCtx).settingsFlow.first() }
                    val lang = s.language
                    val now = System.currentTimeMillis()
                    val snap = WidgetStyleHelper.resolvePrayerSnapshot(s, now)
                    val times = snap.times
                    val nextName = snap.nextName
                    val nextMs = snap.nextMillis
                    val remainingMs = snap.remainingMillis
                    val staticCountdown = snap.staticCountdown
                    val hijri = snap.hijriFormatted
                    val nextLbl = WidgetStyleHelper.prayerLabel(nextName, lang)
                    val progressPct = snap.progressPercent
                    val chronoBase = android.os.SystemClock.elapsedRealtime() + remainingMs
                    val openPi = WidgetStyleHelper.openRouteIntent(appCtx, 8601, "prayer")
                    val fmt = { raw: String -> formatLocalizedDigits(raw, s.useArabicIndicNumerals) }
                    val alpha255 = ((s.widgetOpacityPercent.coerceIn(10, 95) / 100f) * 255f).toInt().coerceIn(26, 242)

                    appWidgetIds.forEach { id ->
                        val views = RemoteViews(appCtx.packageName, R.layout.widget_prayer_circle).apply {
                            val palette = WidgetStyleHelper.resolvePalette(s.widgetThemeKey)
                            WidgetStyleHelper.applyDirection(this, R.id.widget_circle_root, lang)
                            setImageViewResource(R.id.widget_bg_tint, R.drawable.bg_widget_circle_tint)
                            setInt(R.id.widget_bg_tint, "setImageAlpha", alpha255)
                            if (s.widgetAnimatedMotifs) {
                                setViewVisibility(R.id.widget_motif_flipper, android.view.View.VISIBLE)
                                setViewVisibility(R.id.widget_motif_static, android.view.View.GONE)
                            } else {
                                setViewVisibility(R.id.widget_motif_flipper, android.view.View.GONE)
                                setViewVisibility(R.id.widget_motif_static, android.view.View.VISIBLE)
                            }
                            setProgressBar(R.id.widget_circle_progress, 100, progressPct, false)
                            setTextViewText(R.id.widget_circle_hijri, hijri)
                            setTextColor(R.id.widget_circle_hijri, palette.accentTextColor)
                            setTextViewText(R.id.widget_circle_next_prayer, fmt("$nextLbl · ${times.formatTimeLocalized(nextMs, s.use24HourFormat, lang.code)}"))
                            setTextColor(R.id.widget_circle_next_prayer, palette.accentTextColor)
                            setTextColor(R.id.widget_circle_clock, palette.primaryTextColor)

                            if (s.widgetShowCountdownSeconds && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                                setViewVisibility(R.id.widget_chronometer, android.view.View.VISIBLE)
                                setViewVisibility(R.id.widget_circle_countdown, android.view.View.GONE)
                                setChronometerCountDown(R.id.widget_chronometer, true)
                                setChronometer(R.id.widget_chronometer, chronoBase, null, true)
                                setTextColor(R.id.widget_chronometer, palette.primaryTextColor)
                            } else {
                                setViewVisibility(R.id.widget_chronometer, android.view.View.GONE)
                                setViewVisibility(R.id.widget_circle_countdown, android.view.View.VISIBLE)
                                setTextViewText(R.id.widget_circle_countdown, staticCountdown)
                                setTextColor(R.id.widget_circle_countdown, palette.primaryTextColor)
                            }
                            setOnClickPendingIntent(R.id.widget_circle_root, openPi)
                        }
                        appWidgetManager.updateAppWidget(id, views)
                    }
                }
            } finally {
                pending.finish()
            }
        }.start()
    }
}
