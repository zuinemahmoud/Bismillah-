package com.example

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.View
import android.widget.Chronometer
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import androidx.test.core.app.ApplicationProvider
import com.example.data.preferences.UserSettings
import com.example.domain.DailyPrayerTimes
import com.example.domain.PrayerMethod
import com.example.domain.PrayerName
import com.example.domain.PrayerTimeCalculator
import com.example.i18n.AppLanguage
import com.example.service.BootReceiver
import com.example.service.PersistentPrayerNotificationManager
import com.example.service.PrayerCountdownRefreshReceiver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Lot1PersistentPrayerNotificationTest {

    private fun buildSampleDay(
        timeZoneId: String,
        year: Int = 2026,
        month: Int = Calendar.MAY,
        day: Int = 15,
        lat: Double = 21.4225, // Makkah (neutral international sample)
        lng: Double = 39.8262,
        method: PrayerMethod = PrayerMethod.UMM_AL_QURA,
    ): Pair<DailyPrayerTimes, DailyPrayerTimes> {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val todayCal = Calendar.getInstance(tz).apply {
            set(year, month, day, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val tomorrowCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
        val today = PrayerTimeCalculator.calculate(
            latitude = lat,
            longitude = lng,
            timeZoneId = timeZoneId,
            method = method,
            dateCalendar = todayCal,
            computeTomorrow = true,
        )
        val tomorrow = PrayerTimeCalculator.calculate(
            latitude = lat,
            longitude = lng,
            timeZoneId = timeZoneId,
            method = method,
            dateCalendar = tomorrowCal,
            computeTomorrow = false,
        )
        return today to tomorrow
    }

    @Test
    fun countdownBetweenDhuhrAndAsrMatchesArabicSpecAndContainsNoLatin() {
        val (today, tomorrow) = buildSampleDay("Asia/Riyadh")
        val nowMs = today.asrMillis - ((1 * 3600 + 24 * 60 + 35) * 1000L)
        val settings = UserSettings(
            language = AppLanguage.AR,
            useCustomLocation = true,
            customCountryCode = "SA",
            customCityName = "Makkah",
            customCityNameAr = "مكة المكرمة",
            customLat = 21.4225,
            customLng = 39.8262,
            customTimeZoneId = "Asia/Riyadh",
            calculationMethodId = PrayerMethod.UMM_AL_QURA.id,
            use24HourFormat = true,
            useArabicIndicNumerals = false,
        )

        val state = PersistentPrayerNotificationManager.computeCountdownState(
            settings = settings,
            nowMs = nowMs,
            exactAlarmGranted = true,
            precomputedToday = today,
            precomputedTomorrow = tomorrow,
        )

        assertEquals(PrayerName.ASR, state.nextPrayer)
        assertEquals(PrayerName.MAGHRIB, state.followingPrayer)
        assertEquals("الصلاة القادمة — العصر", state.titleLine)
        assertEquals("متبقي", state.remainingPrefix)
        assertEquals("ثم: المغرب", state.followingCompactLine)
        assertTrue(state.followingLine.startsWith("ثم: المغرب · "))
        assertEquals(5_075_000L, state.remainingMillis)
        assertEquals("01:24:35", state.formattedStaticRemaining)
        assertTrue(state.useChronometer)
        assertTrue(state.isRtl)

        // Ensure zero Latin characters leak into Arabic UI strings
        val arabicPayload = "${state.titleLine} ${state.remainingPrefix} ${state.followingLine} ${state.formattedPrayerTime}"
        assertFalse("Unexpected Latin letters in Arabic payload: $arabicPayload", arabicPayload.any { it in 'A'..'Z' || it in 'a'..'z' })
    }

    @Test
    fun countdownAfterIshaSelectsTomorrowFajrAndTomorrowDhuhr() {
        val (today, tomorrow) = buildSampleDay(
            timeZoneId = "America/New_York",
            lat = 40.7128,
            lng = -74.0060,
            method = PrayerMethod.ISNA,
        )
        val nowMs = today.ishaMillis + 15 * 60_000L // 15 min after Isha
        val settings = UserSettings(
            language = AppLanguage.FR,
            useCustomLocation = true,
            customCountryCode = "US",
            customCityName = "New York",
            customCityNameAr = "نيويورك",
            customLat = 40.7128,
            customLng = -74.0060,
            customTimeZoneId = "America/New_York",
            calculationMethodId = PrayerMethod.ISNA.id,
        )

        val state = PersistentPrayerNotificationManager.computeCountdownState(
            settings = settings,
            nowMs = nowMs,
            exactAlarmGranted = true,
            precomputedToday = today,
            precomputedTomorrow = tomorrow,
        )

        assertEquals(PrayerName.FAJR, state.nextPrayer)
        assertEquals(tomorrow.fajrMillis, state.nextPrayerMillis)
        assertEquals(PrayerName.DHUHR, state.followingPrayer)
        assertEquals(tomorrow.dhuhrMillis, state.followingPrayerMillis)
        assertEquals("Prochaine prière — Fajr", state.titleLine)
        assertTrue(state.followingLine.startsWith("Ensuite : Dhuhr · "))
        assertTrue(state.remainingMillis > 0L)
    }

    @Test
    fun countdownBeforeFajrAndBeforeMaghribTransitionFollowingCorrectly() {
        val (today, tomorrow) = buildSampleDay("Asia/Jakarta", lat = -6.2088, lng = 106.8456, method = PrayerMethod.KEMENAG_INDONESIA)
        val settings = UserSettings(
            language = AppLanguage.EN,
            useCustomLocation = true,
            customCountryCode = "ID",
            customCityName = "Jakarta",
            customCityNameAr = "جاكرتا",
            customLat = -6.2088,
            customLng = 106.8456,
            customTimeZoneId = "Asia/Jakarta",
            calculationMethodId = PrayerMethod.KEMENAG_INDONESIA.id,
        )

        // Before Fajr
        val beforeFajr = PersistentPrayerNotificationManager.computeCountdownState(
            settings = settings,
            nowMs = today.fajrMillis - 45 * 60_000L,
            exactAlarmGranted = true,
            precomputedToday = today,
            precomputedTomorrow = tomorrow,
        )
        assertEquals(PrayerName.FAJR, beforeFajr.nextPrayer)
        assertEquals(PrayerName.DHUHR, beforeFajr.followingPrayer)

        // Between Maghrib and Isha -> following should be tomorrow's Fajr
        val betweenMaghribIsha = PersistentPrayerNotificationManager.computeCountdownState(
            settings = settings,
            nowMs = today.maghribMillis + 10 * 60_000L,
            exactAlarmGranted = true,
            precomputedToday = today,
            precomputedTomorrow = tomorrow,
        )
        assertEquals(PrayerName.ISHA, betweenMaghribIsha.nextPrayer)
        assertEquals(PrayerName.FAJR, betweenMaghribIsha.followingPrayer)
        assertEquals(tomorrow.fajrMillis, betweenMaghribIsha.followingPrayerMillis)
    }

    @Test
    fun deniedExactAlarmNeverProducesNegativeCountdown() {
        val (today, tomorrow) = buildSampleDay("Europe/Paris", lat = 48.8566, lng = 2.3522, method = PrayerMethod.MWL)
        val settings = UserSettings(
            language = AppLanguage.FR,
            useCustomLocation = true,
            customCountryCode = "FR",
            customCityName = "Paris",
            customCityNameAr = "باريس",
            customLat = 48.8566,
            customLng = 2.3522,
            customTimeZoneId = "Europe/Paris",
            calculationMethodId = PrayerMethod.MWL.id,
            persistentPrayerNotifUseChronometer = true,
        )

        // Within final 20 seconds when exact alarms are denied -> Chronometer must pause/switch to non-negative static
        val nearBoundary = PersistentPrayerNotificationManager.computeCountdownState(
            settings = settings,
            nowMs = today.asrMillis - 20_000L,
            exactAlarmGranted = false,
            precomputedToday = today,
            precomputedTomorrow = tomorrow,
        )
        assertEquals(20_000L, nearBoundary.remainingMillis)
        assertFalse(nearBoundary.useChronometer)
        assertEquals("00:00:20", nearBoundary.formattedStaticRemaining)
        assertFalse(nearBoundary.formattedStaticRemaining.contains("-"))

        // At exact transition timestamp (or past), advances to next prayer and never goes negative
        val atExactTransition = PersistentPrayerNotificationManager.computeCountdownState(
            settings = settings,
            nowMs = today.asrMillis,
            exactAlarmGranted = false,
            precomputedToday = today,
            precomputedTomorrow = tomorrow,
        )
        assertEquals(PrayerName.MAGHRIB, atExactTransition.nextPrayer)
        assertTrue(atExactTransition.remainingMillis > 0L)

        // Farther away (> 30s) still uses smooth Chronometer even if exact alarms denied
        val normalWindow = PersistentPrayerNotificationManager.computeCountdownState(
            settings = settings,
            nowMs = today.asrMillis - 120_000L,
            exactAlarmGranted = false,
            precomputedToday = today,
            precomputedTomorrow = tomorrow,
        )
        assertTrue(normalWindow.useChronometer)
        assertTrue(normalWindow.remainingMillis == 120_000L)
    }

    @Test
    fun midnightRolloverSchedulesRefreshAcrossTimezonesAndDst() {
        val tzParis = TimeZone.getTimeZone("Europe/Paris")
        // Spring forward DST night: 2026-03-28 23:30 -> next midnight is 2026-03-29 00:00
        val calBeforeMidnight = Calendar.getInstance(tzParis).apply {
            set(2026, Calendar.MARCH, 28, 23, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val midnight = PersistentPrayerNotificationManager.computeNextLocalMidnightMillis("Europe/Paris", calBeforeMidnight.timeInMillis)
        assertEquals(30 * 60_000L, midnight - calBeforeMidnight.timeInMillis)

        // After Isha on 2026-03-28, nextRefreshAtMillis should pick midnight+5s before tomorrow Fajr
        val (today, tomorrow) = buildSampleDay("Europe/Paris", 2026, Calendar.MARCH, 28, 48.8566, 2.3522, PrayerMethod.MWL)
        val stateAfterIsha = PersistentPrayerNotificationManager.computeCountdownState(
            settings = UserSettings(
                language = AppLanguage.EN,
                useCustomLocation = true,
                customCountryCode = "FR",
                customCityName = "Paris",
                customLat = 48.8566,
                customLng = 2.3522,
                customTimeZoneId = "Europe/Paris",
            ),
            nowMs = calBeforeMidnight.timeInMillis,
            exactAlarmGranted = true,
            precomputedToday = today,
            precomputedTomorrow = tomorrow,
        )
        assertEquals(midnight + 5_000L, stateAfterIsha.nextRefreshAtMillis)
    }

    @Test
    fun remoteViewsAndNotificationPropertiesMatchLot1Specification() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        PersistentPrayerNotificationManager.ensureChannel(ctx)

        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = nm.getNotificationChannel(PersistentPrayerNotificationManager.CHANNEL_PERSISTENT_COUNTDOWN)
        assertNotNull(channel)
        assertEquals(NotificationManager.IMPORTANCE_LOW, channel.importance)
        assertNull(channel.sound)
        assertFalse(channel.shouldVibrate())
        assertFalse(channel.canShowBadge())

        val (today, tomorrow) = buildSampleDay("Asia/Riyadh")
        val settings = UserSettings(
            language = AppLanguage.AR,
            useCustomLocation = true,
            customCountryCode = "SA",
            customCityName = "Makkah",
            customCityNameAr = "مكة المكرمة",
            customLat = 21.4225,
            customLng = 39.8262,
            customTimeZoneId = "Asia/Riyadh",
            calculationMethodId = PrayerMethod.UMM_AL_QURA.id,
        )
        val state = PersistentPrayerNotificationManager.computeCountdownState(
            settings = settings,
            nowMs = today.asrMillis - 3_600_000L,
            exactAlarmGranted = true,
            precomputedToday = today,
            precomputedTomorrow = tomorrow,
        )

        val notif = PersistentPrayerNotificationManager.buildNotification(ctx, state, elapsedRealtimeMs = 100_000L)
        assertTrue((notif.flags and Notification.FLAG_ONGOING_EVENT) != 0)
        assertTrue((notif.flags and Notification.FLAG_ONLY_ALERT_ONCE) != 0)
        assertNotNull(notif.contentView)
        assertNotNull(notif.bigContentView)

        val container = FrameLayout(ctx)
        val expandedView = notif.bigContentView.apply(ctx, container)
        val chrono = expandedView.findViewById<Chronometer>(R.id.notif_chronometer)
        val staticView = expandedView.findViewById<TextView>(R.id.notif_countdown_static)
        val prefixRtl = expandedView.findViewById<TextView>(R.id.notif_prefix_rtl)
        val followingView = expandedView.findViewById<TextView>(R.id.notif_following)

        assertEquals(View.VISIBLE, chrono.visibility)
        assertEquals(View.GONE, staticView.visibility)
        assertEquals(PersistentPrayerNotificationManager.FIXED_COUNTDOWN_GREEN_HEX, chrono.currentTextColor)
        assertEquals(PersistentPrayerNotificationManager.FIXED_COUNTDOWN_GREEN_HEX, prefixRtl.currentTextColor)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            assertTrue(chrono.isCountDown)
        }
        assertEquals(100_000L + 3_600_000L, chrono.base)
        assertEquals(View.VISIBLE, followingView.visibility)
        assertTrue(followingView.text.toString().startsWith("ثم: المغرب"))

        // Also test static non-negative fallback when exact alarm denied near zero
        val staticState = PersistentPrayerNotificationManager.computeCountdownState(
            settings = settings.copy(language = AppLanguage.FR),
            nowMs = today.asrMillis - 12_000L,
            exactAlarmGranted = false,
            precomputedToday = today,
            precomputedTomorrow = tomorrow,
        )
        val staticNotif = PersistentPrayerNotificationManager.buildNotification(ctx, staticState, elapsedRealtimeMs = 100_000L)
        val staticExpanded = staticNotif.bigContentView.apply(ctx, FrameLayout(ctx))
        val staticChrono = staticExpanded.findViewById<Chronometer>(R.id.notif_chronometer)
        val staticFallbackText = staticExpanded.findViewById<TextView>(R.id.notif_countdown_static)
        assertEquals(View.GONE, staticChrono.visibility)
        assertEquals(View.VISIBLE, staticFallbackText.visibility)
        assertEquals("00:00:12", staticFallbackText.text.toString())
        assertEquals(PersistentPrayerNotificationManager.FIXED_COUNTDOWN_GREEN_HEX, staticFallbackText.currentTextColor)
    }

    @Test
    fun localizedLanguagesArabicIndicAnd12hFormatsRenderCleanly() {
        val (today, tomorrow) = buildSampleDay("Europe/London", lat = 51.5074, lng = -0.1278, method = PrayerMethod.MWL)
        val base = UserSettings(
            useCustomLocation = true,
            customCountryCode = "GB",
            customCityName = "London",
            customCityNameAr = "لندن",
            customLat = 51.5074,
            customLng = -0.1278,
            customTimeZoneId = "Europe/London",
            use24HourFormat = false,
            useArabicIndicNumerals = true,
        )

        val arState = PersistentPrayerNotificationManager.computeCountdownState(
            settings = base.copy(language = AppLanguage.AR),
            nowMs = today.dhuhrMillis + 60_000L,
            exactAlarmGranted = true,
            precomputedToday = today,
            precomputedTomorrow = tomorrow,
        )
        assertTrue(arState.formattedPrayerTime.contains('م') || arState.formattedPrayerTime.contains('ص'))
        assertTrue(arState.formattedStaticRemaining.any { it in '٠'..'٩' })

        val esState = PersistentPrayerNotificationManager.computeCountdownState(
            settings = base.copy(language = AppLanguage.ES, useArabicIndicNumerals = false),
            nowMs = today.dhuhrMillis + 60_000L,
            exactAlarmGranted = true,
            precomputedToday = today,
            precomputedTomorrow = tomorrow,
        )
        assertEquals("Próxima oración — Asr", esState.titleLine)
        assertEquals("Quedan", esState.remainingPrefix)
        assertTrue(esState.followingCompactLine.startsWith("Luego: Maghrib"))
    }

    @Test
    fun disabledOrMutedSettingsCancelNotificationAndReceiversRunCleanly() {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        Shadows.shadowOf(ctx).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        val shadowNm = Shadows.shadowOf(ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)

        val activeResult = PersistentPrayerNotificationManager.syncWithSettings(
            ctx,
            UserSettings(persistentPrayerNotifEnabled = true, muteAllNotifications = false, silentMode = false),
        )
        assertNotNull(activeResult)
        assertNotNull(shadowNm.getNotification(PersistentPrayerNotificationManager.PERSISTENT_NOTIFICATION_ID))

        val disabledResult = PersistentPrayerNotificationManager.syncWithSettings(
            ctx,
            UserSettings(persistentPrayerNotifEnabled = false),
        )
        assertNull(disabledResult)
        assertNull(shadowNm.getNotification(PersistentPrayerNotificationManager.PERSISTENT_NOTIFICATION_ID))

        val mutedResult = PersistentPrayerNotificationManager.syncWithSettings(
            ctx,
            UserSettings(persistentPrayerNotifEnabled = true, muteAllNotifications = true),
        )
        assertNull(mutedResult)

        // Receivers handle lifecycle broadcasts gracefully
        BootReceiver().onReceive(ctx, Intent(Intent.ACTION_MY_PACKAGE_REPLACED))
        BootReceiver().onReceive(ctx, Intent(Intent.ACTION_TIMEZONE_CHANGED))
        PrayerCountdownRefreshReceiver().onReceive(
            ctx,
            Intent(PersistentPrayerNotificationManager.ACTION_REFRESH_PRAYER_COUNTDOWN),
        )
    }
}
