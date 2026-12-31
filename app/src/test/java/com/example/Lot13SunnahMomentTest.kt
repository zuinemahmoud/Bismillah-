package com.example

import com.example.domain.DailyPrayerTimes
import com.example.domain.SunnahMomentKind
import com.example.domain.SunnahMomentProvider
import com.example.i18n.AppLanguage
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
class Lot13SunnahMomentTest {

    private val tz = "UTC"

    private fun ms(year: Int, monthOneBased: Int, day: Int, hour: Int, min: Int): Long =
        Calendar.getInstance(TimeZone.getTimeZone(tz)).apply {
            set(year, monthOneBased - 1, day, hour, min, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    private fun sampleDay(year: Int, monthOneBased: Int, day: Int): DailyPrayerTimes =
        DailyPrayerTimes(
            imsakMillis = ms(year, monthOneBased, day, 5, 50),
            fajrMillis = ms(year, monthOneBased, day, 6, 0),
            sunriseMillis = ms(year, monthOneBased, day, 7, 45),
            dhuhrMillis = ms(year, monthOneBased, day, 12, 45),
            asrMillis = ms(year, monthOneBased, day, 15, 0),
            maghribMillis = ms(year, monthOneBased, day, 17, 15),
            ishaMillis = ms(year, monthOneBased, day, 18, 45),
            iftarMillis = ms(year, monthOneBased, day, 17, 15),
            timeZoneId = tz,
            method = com.example.domain.PrayerMethod.MWL,
        )

    @Test
    fun classifiesMorningMiddayEveningAndNightWindowsAccurately() {
        // Tuesday 2026-12-29
        val pt = sampleDay(2026, 12, 29)

        assertEquals(
            SunnahMomentKind.MORNING_ADHKAR,
            SunnahMomentProvider.currentMoment(pt, ms(2026, 12, 29, 8, 30), tz).kind,
        )
        assertEquals(
            SunnahMomentKind.MIDDAY_DHIKR,
            SunnahMomentProvider.currentMoment(pt, ms(2026, 12, 29, 13, 30), tz).kind,
        )
        assertEquals(
            SunnahMomentKind.EVENING_ADHKAR,
            SunnahMomentProvider.currentMoment(pt, ms(2026, 12, 29, 16, 0), tz).kind,
        )
        assertEquals(
            SunnahMomentKind.NIGHT_WITR,
            SunnahMomentProvider.currentMoment(pt, ms(2026, 12, 29, 22, 0), tz).kind,
        )
        assertEquals(
            SunnahMomentKind.NIGHT_WITR,
            SunnahMomentProvider.currentMoment(pt, ms(2026, 12, 29, 4, 30), tz).kind,
        )
    }

    @Test
    fun fridayWindowFollowsMaghribBoundaryAndLinksSurahAlKahf() {
        // Thursday 2026-12-31
        val thu = sampleDay(2026, 12, 31)
        assertEquals(
            SunnahMomentKind.EVENING_ADHKAR,
            SunnahMomentProvider.currentMoment(thu, ms(2026, 12, 31, 16, 0), tz).kind,
        )
        val thuNight = SunnahMomentProvider.currentMoment(thu, ms(2026, 12, 31, 18, 0), tz)
        assertEquals(SunnahMomentKind.FRIDAY_KAHF, thuNight.kind)
        assertEquals(18 to 1, thuNight.primaryQuranTarget)
        assertTrue(thuNight.reference(AppLanguage.FR).contains("18:1"))

        // Friday 2027-01-01
        val fri = sampleDay(2027, 1, 1)
        val friMorning = SunnahMomentProvider.currentMoment(fri, ms(2027, 1, 1, 10, 0), tz)
        assertEquals(SunnahMomentKind.FRIDAY_KAHF, friMorning.kind)
        assertEquals("tasbih", friMorning.secondaryActionRoute)

        // Friday after Maghrib transitions out of Jumu'ah window
        assertEquals(
            SunnahMomentKind.EVENING_ADHKAR,
            SunnahMomentProvider.currentMoment(fri, ms(2027, 1, 1, 17, 30), tz).kind,
        )
    }
}
