package com.example.service

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.provider.Settings
import androidx.core.content.edit

/**
 * Opt-in Prayer Quiet Mode (وضع الهدوء للصلاة).
 *
 * Respects Android Do Not Disturb (DND) consent strictly:
 * - Never activates silently without explicit user enablement.
 * - Requires NotificationManager.isNotificationPolicyAccessGranted before modifying interruptionFilter
 *   or ringer mode on API 23+.
 * - Saves previous state in SharedPreferences and safely restores it after the prayer window,
 *   unless the user manually changed their sound profile in the meantime.
 */
object PrayerQuietModeManager {
    private const val PREFS_NAME = "bismillah_quiet_mode"
    private const val KEY_ACTIVE = "quiet_active"
    private const val KEY_PREV_FILTER = "prev_filter"
    private const val KEY_PREV_RINGER = "prev_ringer"
    private const val KEY_APPLIED_FILTER = "applied_filter"
    private const val KEY_APPLIED_RINGER = "applied_ringer"
    private const val KEY_RESTORE_AT = "restore_at_ms"

    const val ACTION_START_QUIET = "com.example.bismillah.ACTION_START_QUIET"
    const val ACTION_RESTORE_QUIET = "com.example.bismillah.ACTION_RESTORE_QUIET"
    const val EXTRA_DURATION_MIN = "duration_min"
    const val EXTRA_USE_DND = "use_dnd"

    fun hasPolicyAccess(context: Context): Boolean {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        return nm?.isNotificationPolicyAccessGranted == true
    }

    fun openPolicyAccessSettings(context: Context): Intent =
        Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    fun isQuietWindowActive(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean(KEY_ACTIVE, false)

    fun activateQuietMode(context: Context, durationMinutes: Int, useDnd: Boolean): Boolean {
        if (!hasPolicyAccess(context)) return false
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return false
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // Avoid overwriting original saved state if a window is already active
        if (!prefs.getBoolean(KEY_ACTIVE, false)) {
            prefs.edit {
                putInt(KEY_PREV_FILTER, nm.currentInterruptionFilter)
                putInt(KEY_PREV_RINGER, am.ringerMode)
            }
        }

        val targetFilter = if (useDnd) NotificationManager.INTERRUPTION_FILTER_PRIORITY else nm.currentInterruptionFilter
        val targetRinger = AudioManager.RINGER_MODE_SILENT

        val applied = runCatching {
            if (useDnd) nm.setInterruptionFilter(targetFilter)
            am.ringerMode = targetRinger
            true
        }.getOrDefault(false)

        if (!applied) return false

        val safeMin = durationMinutes.coerceIn(5, 60)
        val restoreAtMs = System.currentTimeMillis() + safeMin * 60_000L
        prefs.edit {
            putBoolean(KEY_ACTIVE, true)
            putInt(KEY_APPLIED_FILTER, targetFilter)
            putInt(KEY_APPLIED_RINGER, targetRinger)
            putLong(KEY_RESTORE_AT, restoreAtMs)
        }
        scheduleRestore(context, restoreAtMs)
        return true
    }

    fun restorePreviousMode(context: Context, force: Boolean = false): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_ACTIVE, false)) return false

        val prevFilter = prefs.getInt(KEY_PREV_FILTER, NotificationManager.INTERRUPTION_FILTER_ALL)
        val prevRinger = prefs.getInt(KEY_PREV_RINGER, AudioManager.RINGER_MODE_NORMAL)
        val appliedFilter = prefs.getInt(KEY_APPLIED_FILTER, NotificationManager.INTERRUPTION_FILTER_PRIORITY)
        val appliedRinger = prefs.getInt(KEY_APPLIED_RINGER, AudioManager.RINGER_MODE_SILENT)

        cancelRestoreAlarm(context)

        val restored = if (hasPolicyAccess(context)) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            runCatching {
                if (nm != null && (force || nm.currentInterruptionFilter == appliedFilter)) {
                    nm.setInterruptionFilter(prevFilter)
                }
                if (am != null && (force || am.ringerMode == appliedRinger)) {
                    am.ringerMode = prevRinger
                }
                true
            }.getOrDefault(false)
        } else false

        prefs.edit {
            putBoolean(KEY_ACTIVE, false)
            putLong(KEY_RESTORE_AT, 0L)
        }
        return restored
    }

    fun scheduleQuietWindow(context: Context, triggerAtMs: Long, prayerKey: String, durationMin: Int, useDnd: Boolean) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, PrayerQuietModeReceiver::class.java).apply {
            action = ACTION_START_QUIET
            putExtra(EXTRA_DURATION_MIN, durationMin.coerceIn(5, 60))
            putExtra(EXTRA_USE_DND, useDnd)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            ("quiet_$prayerKey").hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        setInexactSafeAlarm(am, triggerAtMs, pi)
    }

    private fun scheduleRestore(context: Context, restoreAtMs: Long) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, PrayerQuietModeReceiver::class.java).apply {
            action = ACTION_RESTORE_QUIET
        }
        val pi = PendingIntent.getBroadcast(
            context,
            99401,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        setInexactSafeAlarm(am, restoreAtMs, pi)
    }

    private fun cancelRestoreAlarm(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, PrayerQuietModeReceiver::class.java).apply {
            action = ACTION_RESTORE_QUIET
        }
        val pi = PendingIntent.getBroadcast(
            context,
            99401,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        am.cancel(pi)
    }

    private fun setInexactSafeAlarm(am: AlarmManager, triggerAtMs: Long, pi: PendingIntent) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
            } else {
                am.set(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
            }
        }.onFailure {
            runCatching { am.set(AlarmManager.RTC_WAKEUP, triggerAtMs, pi) }
        }
    }
}

class PrayerQuietModeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            PrayerQuietModeManager.ACTION_START_QUIET -> {
                val durationMin = intent.getIntExtra(PrayerQuietModeManager.EXTRA_DURATION_MIN, 20)
                val useDnd = intent.getBooleanExtra(PrayerQuietModeManager.EXTRA_USE_DND, true)
                PrayerQuietModeManager.activateQuietMode(context, durationMin, useDnd)
            }
            PrayerQuietModeManager.ACTION_RESTORE_QUIET -> {
                PrayerQuietModeManager.restorePreviousMode(context, force = false)
            }
        }
    }
}
