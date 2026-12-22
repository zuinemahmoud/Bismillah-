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
import com.example.domain.PrayerMethod
import com.example.domain.PrayerName
import com.example.domain.PrayerTimeCalculator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

object PrayerAlarmScheduler {
    const val CHANNEL_ADHAN = "rafiq_adhan_channel"
    const val CHANNEL_FAJR = "rafiq_fajr_adhan_channel"
    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val EXTRA_IS_FAJR = "extra_is_fajr"
    const val EXTRA_IS_REMINDER = "extra_is_reminder"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val adhanChannel = NotificationChannel(
                CHANNEL_ADHAN,
                "Adhan & Prayer Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Prayer time alerts for Dhuhr, Asr, Maghrib, and Isha"
                enableVibration(true)
            }
            val fajrChannel = NotificationChannel(
                CHANNEL_FAJR,
                "Fajr Adhan",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Dedicated alert for Fajr dawn prayer"
                enableVibration(true)
            }
            nm.createNotificationChannel(adhanChannel)
            nm.createNotificationChannel(fajrChannel)
        }
    }

    fun scheduleDailyPrayers(context: Context) {
        ensureChannels(context)
        val prefs = UserPreferencesRepository(context)
        val settings = runBlocking { prefs.settingsFlow.first() }
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Cancel existing alarms to avoid duplicates
        PrayerName.entries.forEachIndexed { idx, _ ->
            cancelPending(context, am, 1000 + idx)
            cancelPending(context, am, 2000 + idx)
        }
        if (!settings.adhanEnabled || settings.silentMode) return

        val city = IslamicCatalog.cities.find { it.id == settings.selectedCityId } ?: IslamicCatalog.cities.first()
        val method = PrayerMethod.fromId(settings.calculationMethodId)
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
        )
        val now = System.currentTimeMillis()
        times.listOfFive().forEachIndexed { idx, (name, timeMs) ->
            val enabledForPrayer = when (name) {
                PrayerName.FAJR -> settings.adhanFajr
                PrayerName.DHUHR -> settings.adhanDhuhr
                PrayerName.ASR -> settings.adhanAsr
                PrayerName.MAGHRIB -> settings.adhanMaghrib
                PrayerName.ISHA -> settings.adhanIsha
                else -> false
            }
            if (!enabledForPrayer) return@forEachIndexed
            val targetMs = if (timeMs > now) timeMs else if (name == PrayerName.FAJR) times.tomorrowFajrMillis else timeMs + 86_400_000L
            scheduleSingle(context, am, 1000 + idx, targetMs, name, name == PrayerName.FAJR && settings.fajrAdhanSpecial, false)
            if (settings.preReminderMinutes > 0) {
                val reminderMs = targetMs - settings.preReminderMinutes * 60_000L
                if (reminderMs > now) {
                    scheduleSingle(context, am, 2000 + idx, reminderMs, name, false, true)
                }
            }
        }
    }

    private fun scheduleSingle(
        context: Context,
        am: AlarmManager,
        reqCode: Int,
        triggerAtMs: Long,
        prayerName: PrayerName,
        isFajrSpecial: Boolean,
        isReminder: Boolean,
    ) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_NAME, prayerName.name)
            putExtra(EXTRA_IS_FAJR, isFajrSpecial)
            putExtra(EXTRA_IS_REMINDER, isReminder)
        }
        val pi = PendingIntent.getBroadcast(
            context, reqCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // Play-compliant alarm scheduling without restricted exact-alarm permissions
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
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
        val channel = if (isFajrSpecial) CHANNEL_FAJR else CHANNEL_ADHAN
        val sound = RingtoneManager.getDefaultUri(
            if (isFajrSpecial) RingtoneManager.TYPE_ALARM else RingtoneManager.TYPE_NOTIFICATION
        )
        val notif = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setSound(sound)
            .setContentIntent(contentPi)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(notificationId, notif)
    }
}

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayer = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME) ?: "Prayer"
        val isFajr = intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_IS_FAJR, false)
        val isReminder = intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_IS_REMINDER, false)
        val title = if (isReminder) "Rafiq Islam · Rappel $prayer" else "Hayya 'ala as-Salah · $prayer"
        val body = if (isReminder) "La prière de $prayer approche." else "C'est l'heure de la prière de $prayer."
        PrayerAlarmScheduler.showNotification(
            context = context,
            title = title,
            body = body,
            isFajrSpecial = isFajr,
            notificationId = prayer.hashCode() + if (isReminder) 10 else 0
        )
        PrayerAlarmScheduler.scheduleDailyPrayers(context)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            PrayerAlarmScheduler.scheduleDailyPrayers(context)
        }
    }
}
