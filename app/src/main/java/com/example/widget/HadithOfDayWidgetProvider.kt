package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.R
import com.example.data.catalog.HadithEntry
import com.example.data.catalog.IslamicCatalog
import com.example.data.catalog.WorldRegionsCatalog
import com.example.data.preferences.UserPreferencesRepository
import com.example.domain.PrayerTimeCalculator
import com.example.i18n.AppLanguage
import com.example.i18n.convertDigits
import com.example.i18n.pickLang
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.Calendar
import java.util.TimeZone

/**
 * Widget 8: Verified Hadith of the Day + Hijri date widget.
 * Never fabricates or paraphrases religious text — always displays exact source & grading
 * directly from IslamicCatalog.hadiths.
 */
class HadithOfDayWidgetProvider : AppWidgetProvider() {

    companion object {
        const val ACTION_NEXT_HADITH = "com.example.bismillah.WIDGET_HADITH_NEXT"
        private const val PREFS_NAME = "bismillah_widget_prefs"
        private const val KEY_OFFSET = "hadith_widget_offset"

        fun selectDailyHadith(
            dayOfYear: Int,
            manualOffset: Int = 0,
            pool: List<HadithEntry> = IslamicCatalog.hadiths,
        ): HadithEntry? {
            if (pool.isEmpty()) return null
            val idx = ((dayOfYear + manualOffset) % pool.size + pool.size) % pool.size
            return pool[idx]
        }

        fun formatWidgetCitation(
            hadith: HadithEntry,
            lang: AppLanguage,
            useArabicIndic: Boolean,
        ): String {
            return if (lang == AppLanguage.AR) {
                val numericRef = hadith.reference.replace(Regex("[^0-9\\-]"), " ").replace(Regex("\\s+"), " ").trim()
                val raw = buildString {
                    append(hadith.collectionAr.replace(Regex("[A-Za-z]"), "").trim())
                    if (numericRef.isNotEmpty()) append(" ($numericRef)")
                    append(" · ")
                    append(hadith.gradingLabel(AppLanguage.AR))
                }
                convertDigits(raw, useArabicIndic)
            } else {
                val raw = "${hadith.reference} · ${hadith.gradingLabel(lang)}"
                convertDigits(raw, useArabicIndic)
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_NEXT_HADITH) {
            val pending = goAsync()
            val appCtx = context.applicationContext
            Thread {
                try {
                    runCatching {
                        val sp = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        val nextOffset = sp.getInt(KEY_OFFSET, 0) + 1
                        sp.edit().putInt(KEY_OFFSET, nextOffset).apply()
                        val mgr = AppWidgetManager.getInstance(appCtx)
                        val ids = mgr.getAppWidgetIds(ComponentName(appCtx, HadithOfDayWidgetProvider::class.java))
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
        val settings = runBlocking { UserPreferencesRepository(ctx).settingsFlow.first() }
        val lang = settings.language
        val useArDigits = settings.useArabicIndicNumerals
        val loc = WorldRegionsCatalog.resolveActiveLocation(settings)
        val cal = Calendar.getInstance(TimeZone.getTimeZone(loc.timeZoneId))
            .apply { add(Calendar.DAY_OF_MONTH, settings.hijriOffsetDays) }
        val hijri = PrayerTimeCalculator.gregorianToHijri(cal).format(lang.code, useArDigits)
        val offset = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getInt(KEY_OFFSET, 0)
        val hadith = selectDailyHadith(cal.get(Calendar.DAY_OF_YEAR), offset)

        val badgeLabel = pickLang(lang, "حديث اليوم", "Hadith du jour", "Hadith of the Day", "Hadiz del día")
        val bodyText = if (hadith != null) {
            when (lang) {
                AppLanguage.AR -> hadith.arabic
                AppLanguage.FR -> hadith.fr
                AppLanguage.EN, AppLanguage.ES -> hadith.en
            }
        } else {
            pickLang(lang, "لا يتوفر مصدر محلي حالياً.", "Aucune source locale disponible.", "No local source available.", "Sin fuente local.")
        }
        val sourceText = if (hadith != null) formatWidgetCitation(hadith, lang, useArDigits) else ""

        val nextPi = PendingIntent.getBroadcast(
            ctx, 8601,
            Intent(ctx, HadithOfDayWidgetProvider::class.java).apply { action = ACTION_NEXT_HADITH },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val openHadithPi = WidgetStyleHelper.openRouteIntent(ctx, 8602, "hadith")

        ids.forEach { id ->
            val views = RemoteViews(ctx.packageName, R.layout.widget_hadith_day).apply {
                val palette = WidgetStyleHelper.applyGlassBackground(this, settings)
                WidgetStyleHelper.applyDirection(this, R.id.widget_hadith_root, lang)
                setTextViewText(R.id.widget_hadith_badge, badgeLabel)
                setTextColor(R.id.widget_hadith_badge, palette.accentTextColor)
                setTextViewText(R.id.widget_hadith_hijri, hijri)
                setTextColor(R.id.widget_hadith_hijri, palette.secondaryTextColor)
                setTextViewText(R.id.widget_hadith_body, bodyText)
                setTextColor(R.id.widget_hadith_body, palette.primaryTextColor)
                setTextViewText(R.id.widget_hadith_source, sourceText)
                setTextColor(R.id.widget_hadith_source, palette.accentTextColor)
                setTextColor(R.id.widget_hadith_next, palette.accentTextColor)
                setOnClickPendingIntent(R.id.widget_hadith_next, nextPi)
                setOnClickPendingIntent(R.id.widget_hadith_root, openHadithPi)
            }
            mgr.updateAppWidget(id, views)
        }
    }
}
