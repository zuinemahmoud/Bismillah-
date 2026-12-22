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
import com.example.domain.PrayerMethod
import com.example.domain.PrayerTimeCalculator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class PrayerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val settings = runBlocking { UserPreferencesRepository(context).settingsFlow.first() }
        val city = IslamicCatalog.cities.find { it.id == settings.selectedCityId } ?: IslamicCatalog.cities.first()
        val method = PrayerMethod.fromId(settings.calculationMethodId)
        val times = PrayerTimeCalculator.calculate(
            city.latitude, city.longitude, city.timeZoneId, method,
            settings.fajrOffsetMin, settings.dhuhrOffsetMin, settings.asrOffsetMin, settings.maghribOffsetMin, settings.ishaOffsetMin
        )
        val now = System.currentTimeMillis()
        val (nextName, nextMs) = times.nextPrayer(now)
        val diffMin = ((nextMs - now).coerceAtLeast(0L) / 60_000L)
        val countdown = "${diffMin / 60}h ${diffMin % 60}m"
        val cal = java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_MONTH, settings.hijriOffsetDays) }
        val hijri = PrayerTimeCalculator.gregorianToHijri(cal).format(settings.language.code)
        val summary = "Fajr ${times.formatTime(times.fajrMillis)} · Dhuhr ${times.formatTime(times.dhuhrMillis)} · Asr ${times.formatTime(times.asrMillis)} · Maghrib ${times.formatTime(times.maghribMillis)} · Isha ${times.formatTime(times.ishaMillis)}"

        val clickIntent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context, 0, clickIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        appWidgetIds.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_prayer).apply {
                setTextViewText(R.id.widget_city, "${city.nameLatin} · ${city.nameAr}")
                setTextViewText(R.id.widget_hijri, hijri)
                setTextViewText(R.id.widget_next_prayer, "${nextName.name.lowercase().replaceFirstChar { it.uppercase() }} · ${times.formatTime(nextMs)}")
                setTextViewText(R.id.widget_countdown, countdown)
                setTextViewText(R.id.widget_all_prayers, summary)
                setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            }
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }
}
