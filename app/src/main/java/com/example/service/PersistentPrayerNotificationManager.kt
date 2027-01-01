package com.example.service

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.catalog.WorldRegionsCatalog
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserSettings
import com.example.data.remote.AlAdhanClient
import com.example.domain.AsrJuristic
import com.example.domain.DailyPrayerTimes
import com.example.domain.HighLatitudeRule
import com.example.domain.PrayerMethod
import com.example.domain.PrayerName
import com.example.domain.PrayerTimeCalculator
import com.example.i18n.AppLanguage
import com.example.i18n.convertDigits
import com.example.i18n.pickLang
import com.example.util.AndroidCompatHelper
import com.example.widget.WidgetStyleHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs

data class PersistentPrayerCountdownState(
    val nextPrayer: PrayerName,
    val nextPrayerMillis: Long,
    val followingPrayer: PrayerName,
    val followingPrayerMillis: Long,
    val remainingMillis: Long,
    val useChronometer: Boolean,
    val formattedPrayerTime: String,
    val formattedFollowingTime: String,
    val formattedStaticRemaining: String,
    val titleLine: String,
    val remainingPrefix: String,
    val followingLine: String,
    val followingCompactLine: String,
    val cityLabel: String,
    val showFollowing: Boolean,
    val showCity: Boolean,
    val isRtl: Boolean,
    val exactAlarmGranted: Boolean,
    val nextRefreshAtMillis: Long,
    val timeZoneId: String,
)

/**
 * LOT 1 — Persistent Pre-Prayer Countdown Notification.
 *
 * Uses [NotificationCompat.DecoratedCustomViewStyle] with [RemoteViews] and a native
 * [android.widget.Chronometer] in countdown mode (`setChronometerCountDown(true)`),
 * eliminating per-second wakeups and requiring no Foreground Service.
 *
 * - Silent channel ([NotificationManager.IMPORTANCE_LOW]), `setOngoing(true)`, `setOnlyAlertOnce(true)`.
 * - Remaining time is rendered in a fixed theme-independent green (#129444) readable in both light and dark.
 * - Never renders a negative countdown, even when exact alarms are denied on Android 12+.
 * - Recalculates automatically at each prayer transition, local midnight, reboot, time/timezone/date change,
 *   and any city/method/madhhab/format/language update.
 */
object PersistentPrayerNotificationManager {

    const val CHANNEL_PERSISTENT_COUNTDOWN = "bismillah_prayer_countdown_channel"
    const val PERSISTENT_NOTIFICATION_ID = 7000
    const val REQ_CODE_COUNTDOWN_REFRESH = 6100
    const val ACTION_REFRESH_PRAYER_COUNTDOWN = "com.example.bismillah.ACTION_REFRESH_PRAYER_COUNTDOWN"

    /** Fixed green color independent of system/app theme, high-contrast on both light and dark notification cards. */
    const val FIXED_COUNTDOWN_GREEN_HEX: Int = 0xFF129444.toInt()

    fun ensureChannel(context: Context, lang: AppLanguage? = null) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val resolvedLang = lang ?: runCatching {
                val prefs = UserPreferencesRepository(context)
                runBlocking { prefs.settingsFlow.first() }.language
            }.getOrDefault(AppLanguage.AR)
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channel = NotificationChannel(
                CHANNEL_PERSISTENT_COUNTDOWN,
                pickLang(
                    resolvedLang,
                    "بِسْمِ اللَّهِ · العدّ التنازلي للصلاة",
                    "Bismillah · Compte à rebours prière",
                    "Bismillah · Prayer countdown",
                    "Bismillah · Cuenta atrás de oración",
                ),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = pickLang(
                    resolvedLang,
                    "إشعار دائم صامت يعرض الوقت المتبقي للصلاة القادمة",
                    "Notification permanente silencieuse indiquant le temps restant avant la prochaine prière",
                    "Silent ongoing notification showing time remaining until the next prayer",
                    "Notificación permanente silenciosa con el tiempo restante para la próxima oración",
                )
                setSound(null, null)
                enableVibration(false)
                enableLights(false)
                setShowBadge(false)
            }
            nm.createNotificationChannel(channel)
        }
    }

    fun prayerLocalizedName(prayer: PrayerName, lang: AppLanguage): String = when (prayer) {
        PrayerName.FAJR -> pickLang(lang, "الفجر", "Fajr", "Fajr", "Fajr")
        PrayerName.SUNRISE -> pickLang(lang, "الشروق", "Chorouq", "Sunrise", "Amanecer")
        PrayerName.DHUHR -> pickLang(lang, "الظهر", "Dhuhr", "Dhuhr", "Dhuhr")
        PrayerName.ASR -> pickLang(lang, "العصر", "Asr", "Asr", "Asr")
        PrayerName.MAGHRIB -> pickLang(lang, "المغرب", "Maghrib", "Maghrib", "Maghrib")
        PrayerName.ISHA -> pickLang(lang, "العشاء", "Isha", "Isha", "Isha")
    }

    fun formatRemainingHms(remainingMs: Long, useArabicIndic: Boolean): String {
        val safeMs = remainingMs.coerceAtLeast(0L)
        val totalSec = safeMs / 1000L
        val hours = totalSec / 3600L
        val minutes = (totalSec % 3600L) / 60L
        val seconds = totalSec % 60L
        val raw = "%02d:%02d:%02d".format(hours, minutes, seconds)
        return convertDigits(raw, useArabicIndic)
    }

    fun computeNextLocalMidnightMillis(timeZoneId: String, nowMs: Long): Long {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val cal = Calendar.getInstance(tz).apply {
            timeInMillis = nowMs
            add(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun resolveTodayAndTomorrowTimes(
        settings: UserSettings,
        nowMs: Long = System.currentTimeMillis(),
    ): Pair<DailyPrayerTimes, DailyPrayerTimes> {
        val loc = WorldRegionsCatalog.resolveActiveLocation(settings)
        val method = PrayerMethod.fromId(settings.calculationMethodId)
        val juristic = AsrJuristic.fromId(settings.asrJuristic)
        val highLatRule = HighLatitudeRule.fromId(settings.highLatitudeRule)
        val tz = TimeZone.getTimeZone(loc.timeZoneId)
        val todayCal = Calendar.getInstance(tz).apply { timeInMillis = nowMs }
        val tomorrowCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }

        val todayTimes = run {
            if (settings.prayerSource == "aladhan" && settings.alAdhanCachedJson.isNotBlank()) {
                val todayIso = "%04d-%02d-%02d".format(
                    todayCal.get(Calendar.YEAR),
                    todayCal.get(Calendar.MONTH) + 1,
                    todayCal.get(Calendar.DAY_OF_MONTH),
                )
                val cached = AlAdhanClient.decodeCachedJson(settings.alAdhanCachedJson)
                if (cached != null &&
                    cached.isoDate == todayIso &&
                    cached.methodId == method.id &&
                    cached.asrJuristicId.equals(juristic.id, ignoreCase = true) &&
                    abs(cached.lat - loc.latitude) < 0.05 &&
                    abs(cached.lng - loc.longitude) < 0.05
                ) {
                    return@run AlAdhanClient.toDailyPrayerTimes(
                        cached = cached,
                        fajrOffsetMin = settings.fajrOffsetMin,
                        dhuhrOffsetMin = settings.dhuhrOffsetMin,
                        asrOffsetMin = settings.asrOffsetMin,
                        maghribOffsetMin = settings.maghribOffsetMin,
                        ishaOffsetMin = settings.ishaOffsetMin,
                        dateCalendar = todayCal,
                        highLatitudeRule = highLatRule,
                    )
                }
            }
            PrayerTimeCalculator.calculate(
                latitude = loc.latitude,
                longitude = loc.longitude,
                timeZoneId = loc.timeZoneId,
                method = method,
                fajrOffsetMin = settings.fajrOffsetMin,
                dhuhrOffsetMin = settings.dhuhrOffsetMin,
                asrOffsetMin = settings.asrOffsetMin,
                maghribOffsetMin = settings.maghribOffsetMin,
                ishaOffsetMin = settings.ishaOffsetMin,
                dateCalendar = todayCal,
                computeTomorrow = true,
                asrJuristic = juristic,
                highLatitudeRule = highLatRule,
            )
        }

        val tomorrowTimes = PrayerTimeCalculator.calculate(
            latitude = loc.latitude,
            longitude = loc.longitude,
            timeZoneId = loc.timeZoneId,
            method = method,
            fajrOffsetMin = settings.fajrOffsetMin,
            dhuhrOffsetMin = settings.dhuhrOffsetMin,
            asrOffsetMin = settings.asrOffsetMin,
            maghribOffsetMin = settings.maghribOffsetMin,
            ishaOffsetMin = settings.ishaOffsetMin,
            dateCalendar = tomorrowCal,
            computeTomorrow = false,
            asrJuristic = juristic,
            highLatitudeRule = highLatRule,
        )
        return todayTimes to tomorrowTimes
    }

    /**
     * Pure deterministic calculation of the persistent notification countdown state.
     * Guarantees [PersistentPrayerCountdownState.remainingMillis] >= 0 and selects
     * tomorrow's Fajr after Isha (with tomorrow's Dhuhr as following prayer).
     */
    fun computeCountdownState(
        settings: UserSettings,
        nowMs: Long = System.currentTimeMillis(),
        exactAlarmGranted: Boolean = true,
        precomputedToday: DailyPrayerTimes? = null,
        precomputedTomorrow: DailyPrayerTimes? = null,
    ): PersistentPrayerCountdownState {
        val loc = WorldRegionsCatalog.resolveActiveLocation(settings)
        val (today, tomorrow) = if (precomputedToday != null && precomputedTomorrow != null) {
            precomputedToday to precomputedTomorrow
        } else {
            resolveTodayAndTomorrowTimes(settings, nowMs)
        }

        val candidates = buildList {
            addAll(today.listOfFive())
            addAll(tomorrow.listOfFive())
            add(PrayerName.FAJR to (tomorrow.fajrMillis + 86_400_000L))
        }

        val nextIdx = candidates.indexOfFirst { it.second > nowMs }
            .let { if (it >= 0) it else candidates.lastIndex }
        val (nextPrayer, nextMs) = candidates[nextIdx]
        val followingIdx = (nextIdx + 1).coerceAtMost(candidates.lastIndex)
        val (followingPrayer, followingMs) = candidates[followingIdx]

        val remainingMs = (nextMs - nowMs).coerceAtLeast(0L)
        val lang = settings.language
        val useArDigits = settings.useArabicIndicNumerals

        // Never risk a negative Chronometer display when exact alarm is denied and we are right at 00:00
        val useChrono = settings.persistentPrayerNotifUseChronometer &&
            remainingMs > 0L &&
            (exactAlarmGranted || remainingMs > 30_000L)

        val formattedPrayerTime = convertDigits(
            today.formatTimeLocalized(nextMs, settings.use24HourFormat, lang.code),
            useArDigits,
        )
        val formattedFollowingTime = convertDigits(
            tomorrow.formatTimeLocalized(followingMs, settings.use24HourFormat, lang.code),
            useArDigits,
        )
        val formattedStatic = if (remainingMs == 0L) {
            pickLang(lang, "الآن", "Maintenant", "Now", "Ahora")
        } else {
            formatRemainingHms(remainingMs, useArDigits)
        }

        val nextLabel = prayerLocalizedName(nextPrayer, lang)
        val followingLabel = prayerLocalizedName(followingPrayer, lang)

        val titleLine = when (lang) {
            AppLanguage.AR -> "الصلاة القادمة — $nextLabel"
            AppLanguage.FR -> "Prochaine prière — $nextLabel"
            AppLanguage.EN -> "Next prayer — $nextLabel"
            AppLanguage.ES -> "Próxima oración — $nextLabel"
        }
        val remainingPrefix = when (lang) {
            AppLanguage.AR -> "متبقي"
            AppLanguage.FR -> "Reste"
            AppLanguage.EN -> "Left"
            AppLanguage.ES -> "Quedan"
        }
        val followingCompact = when (lang) {
            AppLanguage.AR -> "ثم: $followingLabel"
            AppLanguage.FR -> "Ensuite : $followingLabel"
            AppLanguage.EN -> "Then: $followingLabel"
            AppLanguage.ES -> "Luego: $followingLabel"
        }
        val followingExpanded = "$followingCompact · $formattedFollowingTime"

        val nextMidnightMs = computeNextLocalMidnightMillis(today.timeZoneId, nowMs) + 5_000L
        val nextPrayerBoundaryMs = (nextMs + 1_000L).coerceAtLeast(nowMs + 5_000L)
        val nextRefreshAt = minOf(nextPrayerBoundaryMs, nextMidnightMs).coerceAtLeast(nowMs + 5_000L)

        return PersistentPrayerCountdownState(
            nextPrayer = nextPrayer,
            nextPrayerMillis = nextMs,
            followingPrayer = followingPrayer,
            followingPrayerMillis = followingMs,
            remainingMillis = remainingMs,
            useChronometer = useChrono,
            formattedPrayerTime = formattedPrayerTime,
            formattedFollowingTime = formattedFollowingTime,
            formattedStaticRemaining = formattedStatic,
            titleLine = titleLine,
            remainingPrefix = remainingPrefix,
            followingLine = followingExpanded,
            followingCompactLine = followingCompact,
            cityLabel = loc.locationWithMosqueLabel(lang, useArDigits),
            showFollowing = settings.persistentPrayerNotifShowFollowing,
            showCity = settings.persistentPrayerNotifShowCity,
            isRtl = lang.isRtl,
            exactAlarmGranted = exactAlarmGranted,
            nextRefreshAtMillis = nextRefreshAt,
            timeZoneId = today.timeZoneId,
        )
    }

    fun buildCompactRemoteViews(
        context: Context,
        state: PersistentPrayerCountdownState,
        elapsedRealtimeMs: Long = SystemClock.elapsedRealtime(),
    ): RemoteViews {
        val chronoBase = elapsedRealtimeMs + state.remainingMillis.coerceAtLeast(0L)
        return RemoteViews(context.packageName, R.layout.notification_prayer_countdown_compact).apply {
            setTextViewText(R.id.notif_title, state.titleLine)
            if (state.isRtl) {
                setViewVisibility(R.id.notif_prayer_time_rtl, View.VISIBLE)
                setTextViewText(R.id.notif_prayer_time_rtl, state.formattedPrayerTime)
                setViewVisibility(R.id.notif_prayer_time, View.GONE)

                setViewVisibility(R.id.notif_prefix_ltr, View.GONE)
                setViewVisibility(R.id.notif_prefix_rtl, View.VISIBLE)
                setTextViewText(R.id.notif_prefix_rtl, state.remainingPrefix)

                setViewVisibility(R.id.notif_following_compact, View.GONE)
                if (state.showFollowing) {
                    setViewVisibility(R.id.notif_following_compact_rtl, View.VISIBLE)
                    setTextViewText(R.id.notif_following_compact_rtl, state.followingCompactLine)
                } else {
                    setViewVisibility(R.id.notif_following_compact_rtl, View.GONE)
                }
            } else {
                setViewVisibility(R.id.notif_prayer_time_rtl, View.GONE)
                setViewVisibility(R.id.notif_prayer_time, View.VISIBLE)
                setTextViewText(R.id.notif_prayer_time, state.formattedPrayerTime)

                setViewVisibility(R.id.notif_prefix_rtl, View.GONE)
                setViewVisibility(R.id.notif_prefix_ltr, View.VISIBLE)
                setTextViewText(R.id.notif_prefix_ltr, state.remainingPrefix)

                setViewVisibility(R.id.notif_following_compact_rtl, View.GONE)
                if (state.showFollowing) {
                    setViewVisibility(R.id.notif_following_compact, View.VISIBLE)
                    setTextViewText(R.id.notif_following_compact, state.followingCompactLine)
                } else {
                    setViewVisibility(R.id.notif_following_compact, View.GONE)
                }
            }

            setTextColor(R.id.notif_prefix_ltr, FIXED_COUNTDOWN_GREEN_HEX)
            setTextColor(R.id.notif_prefix_rtl, FIXED_COUNTDOWN_GREEN_HEX)
            setTextColor(R.id.notif_chronometer, FIXED_COUNTDOWN_GREEN_HEX)
            setTextColor(R.id.notif_countdown_static, FIXED_COUNTDOWN_GREEN_HEX)

            if (state.useChronometer && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                setViewVisibility(R.id.notif_chronometer, View.VISIBLE)
                setViewVisibility(R.id.notif_countdown_static, View.GONE)
                setChronometerCountDown(R.id.notif_chronometer, true)
                setChronometer(R.id.notif_chronometer, chronoBase, null, true)
            } else {
                setViewVisibility(R.id.notif_chronometer, View.GONE)
                setViewVisibility(R.id.notif_countdown_static, View.VISIBLE)
                setTextViewText(R.id.notif_countdown_static, state.formattedStaticRemaining)
            }
        }
    }

    fun buildExpandedRemoteViews(
        context: Context,
        state: PersistentPrayerCountdownState,
        elapsedRealtimeMs: Long = SystemClock.elapsedRealtime(),
    ): RemoteViews {
        val chronoBase = elapsedRealtimeMs + state.remainingMillis.coerceAtLeast(0L)
        return RemoteViews(context.packageName, R.layout.notification_prayer_countdown_expanded).apply {
            setTextViewText(R.id.notif_title, state.titleLine)
            setTextViewText(R.id.notif_prayer_time, state.formattedPrayerTime)

            if (state.isRtl) {
                setViewVisibility(R.id.notif_rtl_push, View.VISIBLE)
                setViewVisibility(R.id.notif_time_rtl_push, View.VISIBLE)
                setViewVisibility(R.id.notif_prefix_ltr, View.GONE)
                setViewVisibility(R.id.notif_prefix_rtl, View.VISIBLE)
                setTextViewText(R.id.notif_prefix_rtl, state.remainingPrefix)

                setViewVisibility(R.id.notif_city, View.GONE)
                if (state.showCity && state.cityLabel.isNotBlank()) {
                    setViewVisibility(R.id.notif_city_rtl, View.VISIBLE)
                    setTextViewText(R.id.notif_city_rtl, state.cityLabel)
                } else {
                    setViewVisibility(R.id.notif_city_rtl, View.GONE)
                }
            } else {
                setViewVisibility(R.id.notif_rtl_push, View.GONE)
                setViewVisibility(R.id.notif_time_rtl_push, View.GONE)
                setViewVisibility(R.id.notif_prefix_rtl, View.GONE)
                setViewVisibility(R.id.notif_prefix_ltr, View.VISIBLE)
                setTextViewText(R.id.notif_prefix_ltr, state.remainingPrefix)

                setViewVisibility(R.id.notif_city_rtl, View.GONE)
                if (state.showCity && state.cityLabel.isNotBlank()) {
                    setViewVisibility(R.id.notif_city, View.VISIBLE)
                    setTextViewText(R.id.notif_city, state.cityLabel)
                } else {
                    setViewVisibility(R.id.notif_city, View.GONE)
                }
            }

            if (state.showFollowing) {
                setViewVisibility(R.id.notif_following, View.VISIBLE)
                setTextViewText(R.id.notif_following, state.followingLine)
            } else {
                setViewVisibility(R.id.notif_following, View.GONE)
            }

            setTextColor(R.id.notif_prefix_ltr, FIXED_COUNTDOWN_GREEN_HEX)
            setTextColor(R.id.notif_prefix_rtl, FIXED_COUNTDOWN_GREEN_HEX)
            setTextColor(R.id.notif_chronometer, FIXED_COUNTDOWN_GREEN_HEX)
            setTextColor(R.id.notif_countdown_static, FIXED_COUNTDOWN_GREEN_HEX)

            if (state.useChronometer && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                setViewVisibility(R.id.notif_chronometer, View.VISIBLE)
                setViewVisibility(R.id.notif_countdown_static, View.GONE)
                setChronometerCountDown(R.id.notif_chronometer, true)
                setChronometer(R.id.notif_chronometer, chronoBase, null, true)
            } else {
                setViewVisibility(R.id.notif_chronometer, View.GONE)
                setViewVisibility(R.id.notif_countdown_static, View.VISIBLE)
                setTextViewText(R.id.notif_countdown_static, state.formattedStaticRemaining)
            }
        }
    }

    fun buildNotification(
        context: Context,
        state: PersistentPrayerCountdownState,
        elapsedRealtimeMs: Long = SystemClock.elapsedRealtime(),
    ): Notification {
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("extra_open_route", "prayer")
        }
        val contentPi = PendingIntent.getActivity(
            context,
            REQ_CODE_COUNTDOWN_REFRESH + 1,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val compactViews = buildCompactRemoteViews(context, state, elapsedRealtimeMs)
        val expandedViews = buildExpandedRemoteViews(context, state, elapsedRealtimeMs)
        val summaryText = buildString {
            append(state.remainingPrefix)
            append(' ')
            append(state.formattedStaticRemaining)
            append(" · ")
            append(state.formattedPrayerTime)
            if (state.showFollowing) {
                append(" · ")
                append(state.followingCompactLine)
            }
        }

        return NotificationCompat.Builder(context, CHANNEL_PERSISTENT_COUNTDOWN)
            .setSmallIcon(R.drawable.ic_stat_prayer)
            .setContentTitle(state.titleLine)
            .setContentText(summaryText)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setCustomContentView(compactViews)
            .setCustomBigContentView(expandedViews)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setShowWhen(false)
            .setAutoCancel(false)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setLocalOnly(true)
            .setContentIntent(contentPi)
            .build()
    }

    fun cancelNotificationAndRefresh(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        runCatching { nm?.cancel(PERSISTENT_NOTIFICATION_ID) }
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_CODE_COUNTDOWN_REFRESH,
            Intent(context, PrayerCountdownRefreshReceiver::class.java).apply {
                action = ACTION_REFRESH_PRAYER_COUNTDOWN
            },
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        if (pi != null) {
            runCatching { am.cancel(pi) }
        }
    }

    fun syncNotificationAndSchedule(
        context: Context,
        nowMs: Long = System.currentTimeMillis(),
    ): PersistentPrayerCountdownState? {
        val appCtx = context.applicationContext
        ensureChannel(appCtx)
        val settings = runBlocking { UserPreferencesRepository(appCtx).settingsFlow.first() }
        return syncWithSettings(appCtx, settings, nowMs)
    }

    fun syncWithSettings(
        context: Context,
        settings: UserSettings,
        nowMs: Long = System.currentTimeMillis(),
    ): PersistentPrayerCountdownState? {
        val appCtx = context.applicationContext
        ensureChannel(appCtx)
        if (!settings.persistentPrayerNotifEnabled || settings.silentMode || settings.muteAllNotifications) {
            cancelNotificationAndRefresh(appCtx)
            return null
        }

        val exactGranted = PrayerAlarmScheduler.canScheduleExactAlarms(appCtx)
        val state = computeCountdownState(
            settings = settings,
            nowMs = nowMs,
            exactAlarmGranted = exactGranted,
        )

        if (AndroidCompatHelper.hasNotificationPermission(appCtx)) {
            val nm = appCtx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            val notification = buildNotification(appCtx, state)
            runCatching { nm?.notify(PERSISTENT_NOTIFICATION_ID, notification) }
        }

        scheduleNextRefreshAlarm(
            context = appCtx,
            triggerAtMs = state.nextRefreshAtMillis,
            preferExact = settings.useExactAlarms && exactGranted,
        )
        return state
    }

    private fun scheduleNextRefreshAlarm(
        context: Context,
        triggerAtMs: Long,
        preferExact: Boolean,
    ) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, PrayerCountdownRefreshReceiver::class.java).apply {
            action = ACTION_REFRESH_PRAYER_COUNTDOWN
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_CODE_COUNTDOWN_REFRESH,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val useExact = preferExact && (
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                runCatching { am.canScheduleExactAlarms() }.getOrDefault(false)
            )
        if (useExact) {
            val ok = runCatching {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
            }.isSuccess
            if (ok) return
        }
        runCatching {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
        }.onFailure {
            runCatching { am.set(AlarmManager.RTC_WAKEUP, triggerAtMs, pi) }
        }
    }
}

class PrayerCountdownRefreshReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        val appCtx = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                PersistentPrayerNotificationManager.syncNotificationAndSchedule(appCtx)
                WidgetStyleHelper.refreshAllWidgets(appCtx)
            } finally {
                pending.finish()
            }
        }
    }
}
