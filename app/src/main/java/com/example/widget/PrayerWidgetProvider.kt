package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.catalog.IslamicCatalog
import com.example.data.preferences.UserPreferencesRepository
import com.example.domain.AsrJuristic
import com.example.domain.PrayerMethod
import com.example.domain.PrayerTimeCalculator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class PrayerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        val appCtx = context.applicationContext
        Thread {
            try {
                runCatching {
                    val settings = runBlocking { UserPreferencesRepository(appCtx).settingsFlow.first() }
                    val lang = settings.language
                    val allCities = com.example.data.catalog.IslamicCatalogExtras.allCities
                    val city = allCities.find { it.id == settings.selectedCityId } ?: allCities.first()
                    val method = PrayerMethod.fromId(settings.calculationMethodId)
                    val juristic = AsrJuristic.fromId(settings.asrJuristic)
                    val times = PrayerTimeCalculator.calculate(
                        latitude = city.latitude,
                        longitude = city.longitude,
                        timeZoneId = city.timeZoneId,
                        method = method,
                        fajrOffsetMin = settings.fajrOffsetMin,
                        dhuhrOffsetMin = settings.dhuhrOffsetMin,
                        asrOffsetMin = settings.asrOffsetMin,
                        maghribOffsetMin = settings.maghribOffsetMin,
                        ishaOffsetMin = settings.ishaOffsetMin,
                        asrJuristic = juristic,
                    )
                    val now = System.currentTimeMillis()
                    val (nextName, nextMs) = times.nextPrayer(now)
                    val diffMin = ((nextMs - now).coerceAtLeast(0L) / 60_000L)
                    val countdown = if (lang == com.example.i18n.AppLanguage.AR) {
                        "${diffMin / 60} س ${diffMin % 60} د"
                    } else {
                        "${diffMin / 60}h ${diffMin % 60}m"
                    }
                    val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone(city.timeZoneId))
                        .apply { add(java.util.Calendar.DAY_OF_MONTH, settings.hijriOffsetDays) }
                    val hijri = PrayerTimeCalculator.gregorianToHijri(cal).format(lang.code)

                    fun prayerLabel(p: com.example.domain.PrayerName): String = when (p) {
                        com.example.domain.PrayerName.FAJR -> com.example.i18n.pickLang(lang, "الفجر", "Fajr", "Fajr")
                        com.example.domain.PrayerName.SUNRISE -> com.example.i18n.pickLang(lang, "الشروق", "Chorouq", "Sunrise")
                        com.example.domain.PrayerName.DHUHR -> com.example.i18n.pickLang(lang, "الظهر", "Dhuhr", "Dhuhr")
                        com.example.domain.PrayerName.ASR -> com.example.i18n.pickLang(lang, "العصر", "Asr", "Asr")
                        com.example.domain.PrayerName.MAGHRIB -> com.example.i18n.pickLang(lang, "المغرب", "Maghrib", "Maghrib")
                        com.example.domain.PrayerName.ISHA -> com.example.i18n.pickLang(lang, "العشاء", "Isha", "Isha")
                    }

                    val cityLabel = if (lang == com.example.i18n.AppLanguage.AR) city.nameAr else city.nameLatin
                    val summary = listOf(
                        com.example.domain.PrayerName.FAJR to times.fajrMillis,
                        com.example.domain.PrayerName.DHUHR to times.dhuhrMillis,
                        com.example.domain.PrayerName.ASR to times.asrMillis,
                        com.example.domain.PrayerName.MAGHRIB to times.maghribMillis,
                        com.example.domain.PrayerName.ISHA to times.ishaMillis,
                    ).joinToString(" · ") { (p, ms) -> "${prayerLabel(p)} ${times.formatTime(ms)}" }

                    val clickIntent = Intent(appCtx, MainActivity::class.java)
                    val pendingIntent = PendingIntent.getActivity(
                        appCtx, 0, clickIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )

                    appWidgetIds.forEach { widgetId ->
                        val views = RemoteViews(appCtx.packageName, R.layout.widget_prayer).apply {
                            setTextViewText(R.id.widget_city, cityLabel)
                            setTextViewText(R.id.widget_hijri, hijri)
                            setTextViewText(R.id.widget_next_prayer, "${prayerLabel(nextName)} · ${times.formatTime(nextMs)}")
                            setTextViewText(R.id.widget_countdown, countdown)
                            setTextViewText(R.id.widget_all_prayers, summary)
                            setOnClickPendingIntent(R.id.widget_root, pendingIntent)
                        }
                        appWidgetManager.updateAppWidget(widgetId, views)
                    }
                }
            } finally {
                pending.finish()
            }
        }.start()
    }
}
