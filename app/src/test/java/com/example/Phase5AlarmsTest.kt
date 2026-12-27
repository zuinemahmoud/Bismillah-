package com.example

import com.example.data.preferences.UserSettings
import com.example.domain.CustomAlarmEntry
import com.example.domain.CustomAlarmsCodec
import com.example.domain.PrayerMethod
import com.example.domain.PrayerTimeCalculator
import com.example.domain.SmartAlarmCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Phase5AlarmsTest {

    @Test
    fun customAlarmsCodecRoundTripsEntriesSafely() {
        val sample = listOf(
            CustomAlarmEntry(
                id = "a1",
                label = "Lecture Matin",
                hour = 7,
                minute = 15,
                daysOfWeek = setOf(Calendar.MONDAY, Calendar.THURSDAY),
                soundMode = "alarm",
                vibrate = true,
                enabled = true,
            ),
            CustomAlarmEntry(
                id = "a2",
                label = "Silencieux",
                hour = 22,
                minute = 30,
                daysOfWeek = emptySet(),
                soundMode = "silent",
                vibrate = false,
                enabled = false,
            )
        )
        val encoded = CustomAlarmsCodec.encode(sample)
        val decoded = CustomAlarmsCodec.decode(encoded)
        assertEquals(2, decoded.size)
        assertEquals(sample[0], decoded[0])
        assertEquals(sample[1], decoded[1])
        assertTrue(CustomAlarmsCodec.decode("not json").isEmpty())
    }

    @Test
    fun customAlarmNextTriggerRespectsWeekdayAndTimeZone() {
        val tz = TimeZone.getTimeZone("Africa/Casablanca")
        // Monday 2026-12-21 09:00 local
        val nowCal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 21, 9, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val alarmSameDay = CustomAlarmEntry(id = "d1", hour = 10, minute = 30, daysOfWeek = setOf(Calendar.MONDAY))
        val trigger1 = alarmSameDay.nextTriggerMillis(nowCal.timeInMillis, "Africa/Casablanca")
        assertNotNull(trigger1)
        val check1 = Calendar.getInstance(tz).apply { timeInMillis = trigger1!! }
        assertEquals(21, check1.get(Calendar.DAY_OF_MONTH))
        assertEquals(10, check1.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, check1.get(Calendar.MINUTE))

        val alarmDisabled = alarmSameDay.copy(enabled = false)
        assertNull(alarmDisabled.nextTriggerMillis(nowCal.timeInMillis, "Africa/Casablanca"))

        val alarmNextFriday = CustomAlarmEntry(id = "d2", hour = 10, minute = 0, daysOfWeek = setOf(Calendar.FRIDAY))
        val trigger2 = alarmNextFriday.nextTriggerMillis(nowCal.timeInMillis, "Africa/Casablanca")
        val check2 = Calendar.getInstance(tz).apply { timeInMillis = trigger2!! }
        assertEquals(Calendar.FRIDAY, check2.get(Calendar.DAY_OF_WEEK))
    }

    @Test
    fun smartAlarmCalculatorComputesFajrWakeAndLastThirdAndWeekly() {
        val tz = TimeZone.getTimeZone("Africa/Casablanca")
        val todayCal = Calendar.getInstance(tz).apply { set(2026, Calendar.DECEMBER, 21, 1, 0, 0) }
        val tomorrowCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
        val today = PrayerTimeCalculator.calculate(34.0209, -6.8416, "Africa/Casablanca", PrayerMethod.HABOUS_MOROCCO, dateCalendar = todayCal)
        val tomorrow = PrayerTimeCalculator.calculate(34.0209, -6.8416, "Africa/Casablanca", PrayerMethod.HABOUS_MOROCCO, dateCalendar = tomorrowCal, computeTomorrow = false)

        val fajrWake = SmartAlarmCalculator.nextFajrWakeMillis(today, tomorrow, minutesBefore = 20, nowMs = todayCal.timeInMillis)
        assertNotNull(fajrWake)
        assertEquals(today.fajrMillis - 20 * 60_000L, fajrWake)

        val lastThird = SmartAlarmCalculator.nextLastThirdWakeMillis(today, tomorrow, offsetMinutes = 0, nowMs = todayCal.timeInMillis)
        assertNotNull(lastThird)
        assertTrue(lastThird!! > todayCal.timeInMillis)

        val friKahf = SmartAlarmCalculator.nextWeeklyDaysMillis(setOf(Calendar.FRIDAY), 10, 0, todayCal.timeInMillis, "Africa/Casablanca")
        assertNotNull(friKahf)
        val friCal = Calendar.getInstance(tz).apply { timeInMillis = friKahf!! }
        assertEquals(Calendar.FRIDAY, friCal.get(Calendar.DAY_OF_WEEK))
        assertEquals(10, friCal.get(Calendar.HOUR_OF_DAY))
    }

    @Test
    fun defaultUserSettingsConfigurePhase5Safely() {
        val defaults = UserSettings()
        assertTrue(defaults.useExactAlarms)
        assertEquals("alarm", defaults.smartAlarmSoundMode)
        assertEquals(20, defaults.smartFajrWakeMinutesBefore)
        assertEquals("", defaults.customAlarmsJson)
    }
}
