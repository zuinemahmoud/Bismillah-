package com.example.service

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.catalog.IslamicCatalog
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserSettings
import com.example.domain.AsrJuristic
import com.example.domain.PrayerMethod
import com.example.domain.PrayerName
import com.example.domain.PrayerTimeCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.Calendar

data class ScheduledIslamicEvent(
    val id: String,
    val title: String,
    val body: String,
    val lunarDependent: Boolean,
    val triggerAtMs: Long,
)

object PrayerAlarmScheduler {
    const val CHANNEL_ADHAN = "rafiq_adhan_channel" // preserved ID for upgrade continuity
    const val CHANNEL_FAJR = "rafiq_fajr_adhan_channel"
    const val CHANNEL_PRE_REMINDER = "bismillah_pre_reminder_channel"
    const val CHANNEL_ISLAMIC_EVENTS = "bismillah_islamic_events_channel"

    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val EXTRA_IS_FAJR = "extra_is_fajr"
    const val EXTRA_IS_REMINDER = "extra_is_reminder"
    const val EXTRA_CUSTOM_TITLE = "extra_custom_title"
    const val EXTRA_CUSTOM_BODY = "extra_custom_body"
    const val EXTRA_ALERT_KIND = "extra_alert_kind" // "adhan", "pre_reminder", "event"
    const val EXTRA_SOUND_MODE = "extra_sound_mode"
    const val EXTRA_VIBRATE = "extra_vibrate"
    const val EXTRA_REMINDER_MIN = "extra_reminder_min"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val adhanChannel = NotificationChannel(
                CHANNEL_ADHAN,
                "Bismillah · Adhan & Heure de prière",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerte à l'heure exacte de Dhuhr, Asr, Maghrib et Isha"
                enableVibration(true)
            }
            val fajrChannel = NotificationChannel(
                CHANNEL_FAJR,
                "Bismillah · Adhan Fajr",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerte dédiée pour la prière de l'aube (Fajr)"
                enableVibration(true)
            }
            val reminderChannel = NotificationChannel(
                CHANNEL_PRE_REMINDER,
                "Bismillah · Rappels avant prière",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Rappel configurable quelques minutes avant chaque prière"
                enableVibration(true)
            }
            val eventChannel = NotificationChannel(
                CHANNEL_ISLAMIC_EVENTS,
                "Bismillah · Calendrier & jeûnes",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Rappels Ramadan, Suhur/Iftar, Aïd, Arafat, Achoura et jeûnes recommandés"
                enableVibration(true)
            }
            nm.createNotificationChannels(listOf(adhanChannel, fajrChannel, reminderChannel, eventChannel))
        }
    }

    /**
     * Pure helper returning upcoming Islamic calendar & fasting reminders for the next day.
     * Clearly labels dates dependent on local lunar sighting vs calculated tabular dates.
     */
    fun computeEventReminders(
        settings: UserSettings,
        nowMs: Long = System.currentTimeMillis(),
        timeZoneId: String? = null,
    ): List<ScheduledIslamicEvent> {
        val result = mutableListOf<ScheduledIslamicEvent>()
        val tz = if (!timeZoneId.isNullOrBlank()) {
            java.util.TimeZone.getTimeZone(timeZoneId)
        } else {
            java.util.TimeZone.getDefault()
        }
        val todayAdjusted = Calendar.getInstance(tz).apply {
            timeInMillis = nowMs
            add(Calendar.DAY_OF_MONTH, settings.hijriOffsetDays)
        }
        val tomorrowAdjusted = (todayAdjusted.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, 1)
        }
        val hijriTomorrow = PrayerTimeCalculator.gregorianToHijri(tomorrowAdjusted)
        val reminderMorning = Calendar.getInstance(tz).apply {
            timeInMillis = nowMs
            add(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 7)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        if (settings.eventRemindRamadan && hijriTomorrow.month == 9 && hijriTomorrow.day == 1) {
            result.add(
                ScheduledIslamicEvent(
                    id = "ramadan_start",
                    title = "Bismillah · 1er Ramadan (date estimée)",
                    body = "Début estimé du mois de Ramadan. Vérifiez l'annonce officielle de l'observation lunaire locale.",
                    lunarDependent = true,
                    triggerAtMs = reminderMorning,
                )
            )
        }
        if (settings.eventRemindEid && hijriTomorrow.month == 10 && hijriTomorrow.day == 1) {
            result.add(
                ScheduledIslamicEvent(
                    id = "eid_fitr",
                    title = "Bismillah · Aïd al-Fitr (date estimée)",
                    body = "1er Chawwal estimé. À confirmer selon l'observation lunaire locale.",
                    lunarDependent = true,
                    triggerAtMs = reminderMorning,
                )
            )
        }
        if (settings.eventRemindEid && hijriTomorrow.month == 12 && hijriTomorrow.day == 10) {
            result.add(
                ScheduledIslamicEvent(
                    id = "eid_adha",
                    title = "Bismillah · Aïd al-Adha (date estimée)",
                    body = "10 Dhou al-Hijja estimé. À confirmer selon l'observation lunaire locale.",
                    lunarDependent = true,
                    triggerAtMs = reminderMorning,
                )
            )
        }
        if (settings.eventRemindArafatAshura && hijriTomorrow.month == 12 && hijriTomorrow.day == 9) {
            result.add(
                ScheduledIslamicEvent(
                    id = "arafat",
                    title = "Bismillah · Jour d'Arafat (date estimée)",
                    body = "9 Dhou al-Hijja : jeûne recommandé pour les non-pèlerins (Sahih Muslim 1162).",
                    lunarDependent = true,
                    triggerAtMs = reminderMorning,
                )
            )
        }
        if (settings.eventRemindArafatAshura && hijriTomorrow.month == 1 && (hijriTomorrow.day == 9 || hijriTomorrow.day == 10)) {
            result.add(
                ScheduledIslamicEvent(
                    id = "ashura_${hijriTomorrow.day}",
                    title = "Bismillah · ${hijriTomorrow.day} Mouharram (Achoura)",
                    body = "Jeûne recommandé (Sahih Muslim 1134 / 1162).",
                    lunarDependent = false,
                    triggerAtMs = reminderMorning,
                )
            )
        }
        if (settings.eventRemindFastingDays) {
            val dow = tomorrowAdjusted.get(Calendar.DAY_OF_WEEK)
            val isWhiteDay = hijriTomorrow.day in 13..15
            val isMonThu = dow == Calendar.MONDAY || dow == Calendar.THURSDAY
            if (isWhiteDay || isMonThu) {
                val reason = when {
                    isWhiteDay && isMonThu -> "Jour blanc (${hijriTomorrow.day}e) et Lundi/Jeudi"
                    isWhiteDay -> "Jour blanc (${hijriTomorrow.day}e jour lunaire estimé)"
                    else -> "Jeûne surérogatoire du Lundi/Jeudi (Tirmidhi 747)"
                }
                result.add(
                    ScheduledIslamicEvent(
                        id = "fasting_day",
                        title = "Bismillah · Jeûne recommandé demain",
                        body = reason,
                        lunarDependent = isWhiteDay,
                        triggerAtMs = reminderMorning,
                    )
                )
            }
        }
        return result.filter { it.triggerAtMs > nowMs }
    }

    fun isPreReminderEnabledFor(settings: UserSettings, prayer: PrayerName): Boolean = when (prayer) {
        PrayerName.FAJR -> settings.preRemindFajr
        PrayerName.DHUHR -> settings.preRemindDhuhr
        PrayerName.ASR -> settings.preRemindAsr
        PrayerName.MAGHRIB -> settings.preRemindMaghrib
        PrayerName.ISHA -> settings.preRemindIsha
        else -> false
    }

    fun scheduleDailyPrayers(context: Context) {
        ensureChannels(context)
        val prefs = UserPreferencesRepository(context)
        val settings = runBlocking { prefs.settingsFlow.first() }
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Cancel existing alarms (prayer time, pre-reminder, events, suhur/iftar) to prevent duplicates
        PrayerName.entries.forEachIndexed { idx, _ ->
            cancelPending(context, am, 1000 + idx)
            cancelPending(context, am, 2000 + idx)
        }
        for (i in 0..7) cancelPending(context, am, 3000 + i)
        cancelPending(context, am, 3100)
        cancelPending(context, am, 3101)

        if (settings.silentMode || settings.muteAllNotifications) return

        val city = com.example.data.catalog.IslamicCatalogExtras.allCities.find { it.id == settings.selectedCityId }
            ?: com.example.data.catalog.IslamicCatalogExtras.allCities.first()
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
        val tomorrowCal = Calendar.getInstance(java.util.TimeZone.getTimeZone(city.timeZoneId)).apply {
            add(Calendar.DAY_OF_MONTH, 1)
        }
        val tomorrowTimes = PrayerTimeCalculator.calculate(
            latitude = city.latitude,
            longitude = city.longitude,
            timeZoneId = city.timeZoneId,
            method = method,
            fajrOffsetMin = settings.fajrOffsetMin,
            dhuhrOffsetMin = settings.dhuhrOffsetMin,
            asrOffsetMin = settings.asrOffsetMin,
            maghribOffsetMin = settings.maghribOffsetMin,
            ishaOffsetMin = settings.ishaOffsetMin,
            dateCalendar = tomorrowCal,
            computeTomorrow = false,
            asrJuristic = juristic,
        )
        val tomorrowByName = tomorrowTimes.listOfFive().toMap()
        val now = System.currentTimeMillis()
        times.listOfFive().forEachIndexed { idx, (name, timeMs) ->
            val adhanForPrayer = settings.adhanEnabled && when (name) {
                PrayerName.FAJR -> settings.adhanFajr
                PrayerName.DHUHR -> settings.adhanDhuhr
                PrayerName.ASR -> settings.adhanAsr
                PrayerName.MAGHRIB -> settings.adhanMaghrib
                PrayerName.ISHA -> settings.adhanIsha
                else -> false
            }
            val targetMs = if (timeMs > now) timeMs else (tomorrowByName[name] ?: (timeMs + 86_400_000L))

            if (adhanForPrayer) {
                scheduleSingle(
                    context, am, 1000 + idx, targetMs,
                    name, name == PrayerName.FAJR && settings.fajrAdhanSpecial,
                    alertKind = "adhan",
                    soundMode = settings.prayerSoundMode,
                    vibrate = settings.prayerVibrate,
                )
            }

            // Independent pre-prayer reminder (distinct from Adhan & prayer-time alert)
            if (settings.preReminderMinutes > 0 && isPreReminderEnabledFor(settings, name)) {
                val reminderMs = targetMs - settings.preReminderMinutes * 60_000L
                if (reminderMs > now) {
                    scheduleSingle(
                        context, am, 2000 + idx, reminderMs,
                        name, false,
                        alertKind = "pre_reminder",
                        soundMode = settings.prayerSoundMode,
                        vibrate = settings.prayerVibrate,
                        reminderMin = settings.preReminderMinutes,
                    )
                }
            }
        }

        // Optional Suhur & Iftar reminders during Ramadan
        val cityTz = java.util.TimeZone.getTimeZone(city.timeZoneId)
        val todayAdj = Calendar.getInstance(cityTz).apply { add(Calendar.DAY_OF_MONTH, settings.hijriOffsetDays) }
        val hijriToday = PrayerTimeCalculator.gregorianToHijri(todayAdj)
        if (settings.eventRemindSuhurIftar && hijriToday.month == 9) {
            val suhurMs = times.imsakMillis - 20 * 60_000L
            if (suhurMs > now) {
                scheduleEventAlarm(
                    context, am, 3100, suhurMs,
                    "Bismillah · Rappel Suhur",
                    "Imsak approche dans 20 min (date Ramadan selon votre réglage lunaire).",
                    settings.prayerSoundMode, settings.prayerVibrate
                )
            }
            val iftarMs = times.iftarMillis - 10 * 60_000L
            if (iftarMs > now) {
                scheduleEventAlarm(
                    context, am, 3101, iftarMs,
                    "Bismillah · Rappel Iftar",
                    "Maghrib / rupture du jeûne dans environ 10 minutes.",
                    settings.prayerSoundMode, settings.prayerVibrate
                )
            }
        }

        // Islamic calendar & recommended fasting reminders
        computeEventReminders(settings, now, city.timeZoneId).take(8).forEachIndexed { i, ev ->
            scheduleEventAlarm(
                context, am, 3000 + i, ev.triggerAtMs,
                ev.title, ev.body, settings.prayerSoundMode, settings.prayerVibrate
            )
        }
    }

    private fun scheduleSingle(
        context: Context,
        am: AlarmManager,
        reqCode: Int,
        triggerAtMs: Long,
        prayerName: PrayerName,
        isFajrSpecial: Boolean,
        alertKind: String,
        soundMode: String,
        vibrate: Boolean,
        reminderMin: Int = 0,
    ) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_NAME, prayerName.name)
            putExtra(EXTRA_IS_FAJR, isFajrSpecial)
            putExtra(EXTRA_IS_REMINDER, alertKind == "pre_reminder")
            putExtra(EXTRA_ALERT_KIND, alertKind)
            putExtra(EXTRA_SOUND_MODE, soundMode)
            putExtra(EXTRA_VIBRATE, vibrate)
            putExtra(EXTRA_REMINDER_MIN, reminderMin)
        }
        val pi = PendingIntent.getBroadcast(
            context, reqCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // Play-compliant alarm scheduling without restricted exact-alarm permissions
        runCatching {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
        }.onFailure {
            runCatching { am.set(AlarmManager.RTC_WAKEUP, triggerAtMs, pi) }
        }
    }

    private fun scheduleEventAlarm(
        context: Context,
        am: AlarmManager,
        reqCode: Int,
        triggerAtMs: Long,
        title: String,
        body: String,
        soundMode: String,
        vibrate: Boolean,
    ) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_ALERT_KIND, "event")
            putExtra(EXTRA_CUSTOM_TITLE, title)
            putExtra(EXTRA_CUSTOM_BODY, body)
            putExtra(EXTRA_SOUND_MODE, soundMode)
            putExtra(EXTRA_VIBRATE, vibrate)
        }
        val pi = PendingIntent.getBroadcast(
            context, reqCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
        }.onFailure {
            runCatching { am.set(AlarmManager.RTC_WAKEUP, triggerAtMs, pi) }
        }
    }

    private fun cancelPending(context: Context, am: AlarmManager, reqCode: Int) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context, reqCode, intent, PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) am.cancel(pi)
    }

    fun showNotification(
        context: Context,
        title: String,
        body: String,
        isFajrSpecial: Boolean = false,
        notificationId: Int = 7001,
        alertKind: String = "adhan",
        soundMode: String = "default",
        vibrate: Boolean = true,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = androidx.core.content.ContextCompat.checkSelfPermission(
                context, android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        ensureChannels(context)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            context, 0, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val channel = when {
            alertKind == "pre_reminder" -> CHANNEL_PRE_REMINDER
            alertKind == "event" -> CHANNEL_ISLAMIC_EVENTS
            isFajrSpecial -> CHANNEL_FAJR
            else -> CHANNEL_ADHAN
        }
        val builder = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(if (alertKind == "adhan") NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPi)

        when (soundMode) {
            "silent" -> builder.setSilent(true)
            "alarm" -> builder.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))
            else -> builder.setSound(
                RingtoneManager.getDefaultUri(
                    if (isFajrSpecial) RingtoneManager.TYPE_ALARM else RingtoneManager.TYPE_NOTIFICATION
                )
            )
        }
        if (!vibrate) {
            builder.setVibrate(longArrayOf(0L))
        }

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        runCatching { nm.notify(notificationId, builder.build()) }
    }
}

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val alertKind = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_ALERT_KIND)
            ?: if (intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_IS_REMINDER, false)) "pre_reminder" else "adhan"
        val soundMode = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_SOUND_MODE) ?: "default"
        val vibrate = intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_VIBRATE, true)

        if (alertKind == "event") {
            val title = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_CUSTOM_TITLE) ?: "Bismillah · Rappel"
            val body = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_CUSTOM_BODY) ?: ""
            PrayerAlarmScheduler.showNotification(
                context = context,
                title = title,
                body = body,
                isFajrSpecial = false,
                notificationId = 7300 + (title.hashCode() and 0x0FFF),
                alertKind = "event",
                soundMode = soundMode,
                vibrate = vibrate,
            )
        } else {
            val prayer = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME) ?: "Prayer"
            val isFajr = intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_IS_FAJR, false)
            val reminderMin = intent.getIntExtra(PrayerAlarmScheduler.EXTRA_REMINDER_MIN, 0)
            val title = if (alertKind == "pre_reminder") {
                "Bismillah · Rappel $prayer${if (reminderMin > 0) " (-${reminderMin} min)" else ""}"
            } else {
                "Bismillah · Adhan $prayer"
            }
            val body = if (alertKind == "pre_reminder") {
                "La prière de $prayer approche."
            } else {
                "Hayya 'ala as-Salah · C'est l'heure de la prière de $prayer."
            }
            val prayerIdx = PrayerName.entries.indexOfFirst { it.name == prayer }.coerceAtLeast(0)
            PrayerAlarmScheduler.showNotification(
                context = context,
                title = title,
                body = body,
                isFajrSpecial = isFajr,
                notificationId = (if (alertKind == "pre_reminder") 7200 else 7100) + prayerIdx,
                alertKind = alertKind,
                soundMode = soundMode,
                vibrate = vibrate,
            )
        }
        val pending = goAsync()
        val appCtx = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                PrayerAlarmScheduler.scheduleDailyPrayers(appCtx)
            } finally {
                pending.finish()
            }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_DATE_CHANGED
        ) {
            val pending = goAsync()
            val appCtx = context.applicationContext
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    PrayerAlarmScheduler.scheduleDailyPrayers(appCtx)
                    val appWidgetManager = android.appwidget.AppWidgetManager.getInstance(appCtx)
                    val component = android.content.ComponentName(appCtx, com.example.widget.PrayerWidgetProvider::class.java)
                    val ids = appWidgetManager.getAppWidgetIds(component)
                    if (ids.isNotEmpty()) {
                        val updateIntent = Intent(appCtx, com.example.widget.PrayerWidgetProvider::class.java).apply {
                            this.action = android.appwidget.AppWidgetManager.ACTION_APPWIDGET_UPDATE
                            putExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                        }
                        appCtx.sendBroadcast(updateIntent)
                    }
                } finally {
                    pending.finish()
                }
            }
        }
    }
}
