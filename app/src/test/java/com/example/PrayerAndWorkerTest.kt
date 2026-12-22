package com.example

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.example.data.preferences.UserSettings
import com.example.domain.PrayerMethod
import com.example.domain.PrayerTimeCalculator
import com.example.service.BootReceiver
import com.example.service.PrayerAlarmScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PrayerAndWorkerTest {

    @Test
    fun prayerCalculatorIsConsistentAcrossDstTransitionHours() {
        val parisTz = TimeZone.getTimeZone("Europe/Paris")

        // 2026-03-29 is spring-forward DST transition day in Europe/Paris (02:00 -> 03:00)
        val earlyMorning = Calendar.getInstance(parisTz).apply { set(2026, Calendar.MARCH, 29, 0, 30, 0) }
        val midAfternoon = Calendar.getInstance(parisTz).apply { set(2026, Calendar.MARCH, 29, 14, 0, 0) }

        val t1 = PrayerTimeCalculator.calculate(48.8566, 2.3522, "Europe/Paris", PrayerMethod.MWL, dateCalendar = earlyMorning)
        val t2 = PrayerTimeCalculator.calculate(48.8566, 2.3522, "Europe/Paris", PrayerMethod.MWL, dateCalendar = midAfternoon)

        assertEquals(t1.fajrMillis, t2.fajrMillis)
        assertEquals(t1.dhuhrMillis, t2.dhuhrMillis)
        assertEquals(t1.asrMillis, t2.asrMillis)
        assertEquals(t1.maghribMillis, t2.maghribMillis)
        assertEquals(t1.ishaMillis, t2.ishaMillis)
        assertTrue(t1.fajrMillis < t1.sunriseMillis)
        assertTrue(t1.sunriseMillis < t1.dhuhrMillis)
        assertTrue(t1.dhuhrMillis < t1.asrMillis)
        assertTrue(t1.asrMillis < t1.maghribMillis)
        assertTrue(t1.maghribMillis < t1.ishaMillis)

        // 2026-10-25 is fall-back DST transition day in Europe/Paris (03:00 -> 02:00)
        val octEarly = Calendar.getInstance(parisTz).apply { set(2026, Calendar.OCTOBER, 25, 0, 15, 0) }
        val octLate = Calendar.getInstance(parisTz).apply { set(2026, Calendar.OCTOBER, 25, 22, 15, 0) }
        val f1 = PrayerTimeCalculator.calculate(48.8566, 2.3522, "Europe/Paris", PrayerMethod.MWL, dateCalendar = octEarly)
        val f2 = PrayerTimeCalculator.calculate(48.8566, 2.3522, "Europe/Paris", PrayerMethod.MWL, dateCalendar = octLate)
        assertEquals(f1.fajrMillis, f2.fajrMillis)
        assertEquals(f1.maghribMillis, f2.maghribMillis)
    }

    @Test
    fun habousMethodAppliesOfficialDhuhrAndMaghribMargins() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Africa/Casablanca")).apply {
            set(2026, Calendar.MAY, 15, 12, 0, 0)
        }
        val habous = PrayerTimeCalculator.calculate(
            latitude = 34.0209,
            longitude = -6.8416,
            timeZoneId = "Africa/Casablanca",
            method = PrayerMethod.HABOUS_MOROCCO,
            dateCalendar = cal,
        )
        val noMargin = PrayerTimeCalculator.calculate(
            latitude = 34.0209,
            longitude = -6.8416,
            timeZoneId = "Africa/Casablanca",
            method = PrayerMethod.MWL,
            dateCalendar = cal,
        )
        assertEquals(5 * 60_000L, habous.dhuhrMillis - noMargin.dhuhrMillis)
        assertEquals(5 * 60_000L, habous.maghribMillis - noMargin.maghribMillis)
    }

    @Test
    fun qiblaBearingAndBootReceiverWorkCleanly() {
        val rabatBearing = PrayerTimeCalculator.qiblaBearingDegrees(34.0209, -6.8416)
        val parisBearing = PrayerTimeCalculator.qiblaBearingDegrees(48.8566, 2.3522)
        assertTrue("Expected Rabat Qibla ~95 deg, was $rabatBearing", rabatBearing in 90.0..100.0)
        assertTrue("Expected Paris Qibla ~119 deg, was $parisBearing", parisBearing in 115.0..123.0)

        val ctx = ApplicationProvider.getApplicationContext<Context>()
        BootReceiver().onReceive(ctx, Intent(Intent.ACTION_BOOT_COMPLETED))
        PrayerAlarmScheduler.computeEventReminders(
            UserSettings(eventRemindFastingDays = true, eventRemindRamadan = true),
            nowMs = System.currentTimeMillis()
        )
    }
}
