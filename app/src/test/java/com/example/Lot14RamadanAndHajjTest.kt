package com.example

import com.example.domain.DailyPrayerTimes
import com.example.domain.HajjForm
import com.example.domain.HajjUmrahCatalog
import com.example.domain.HajjUmrahStateCodec
import com.example.domain.HajjUmrahTrackerState
import com.example.domain.PrayerMethod
import com.example.domain.RamadanCalculator
import com.example.domain.RamadanDayStatus
import com.example.domain.RamadanStateCodec
import com.example.domain.RamadanTrackerState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Lot14RamadanAndHajjTest {

    private fun samplePrayerTimes(baseMs: Long): DailyPrayerTimes = DailyPrayerTimes(
        imsakMillis = baseMs + 5 * 3_600_000L + 20 * 60_000L,
        fajrMillis = baseMs + 5 * 3_600_000L + 30 * 60_000L,
        sunriseMillis = baseMs + 7 * 3_600_000L,
        dhuhrMillis = baseMs + 12 * 3_600_000L + 30 * 60_000L,
        asrMillis = baseMs + 15 * 3_600_000L + 45 * 60_000L,
        maghribMillis = baseMs + 18 * 3_600_000L + 30 * 60_000L,
        ishaMillis = baseMs + 20 * 3_600_000L,
        iftarMillis = baseMs + 18 * 3_600_000L + 30 * 60_000L,
        timeZoneId = "UTC",
        method = PrayerMethod.MWL,
    )

    @Test
    fun ramadanStateCodec_roundTripsAndGuardsMalformedJson() {
        val original = RamadanTrackerState(
            hijriYear = 1448,
            fastedDays = setOf(1, 2, 15, 30),
            missedDays = setOf(4, 2), // day 2 overlaps fasted -> should drop on decode
            taraweehDays = setOf(1, 27),
            khatmJuzDone = setOf(1, 2, 3),
            nightChecklist = mapOf(27 to setOf("qiyam", "dua_qadr")),
            zakatFitrPeopleCount = 4,
            zakatFitrAmountPerPerson = 7.5,
            zakatFitrCurrency = "€",
            zakatFitrPaid = true,
        )
        val encoded = RamadanStateCodec.encode(original)
        val decoded = RamadanStateCodec.decode(encoded)

        assertEquals(1448, decoded.hijriYear)
        assertEquals(setOf(1, 2, 15, 30), decoded.fastedDays)
        assertEquals(setOf(4), decoded.missedDays)
        assertEquals(setOf(1, 27), decoded.taraweehDays)
        assertEquals(setOf(1, 2, 3), decoded.khatmJuzDone)
        assertEquals(setOf("qiyam", "dua_qadr"), decoded.checklistForNight(27))
        assertEquals(4, decoded.zakatFitrPeopleCount)
        assertEquals(30.0, decoded.totalZakatFitr, 0.001)
        assertTrue(decoded.zakatFitrPaid)
        assertEquals(RamadanDayStatus.FASTED, decoded.statusForDay(1))
        assertEquals(RamadanDayStatus.MISSED_QADA, decoded.statusForDay(4))
        assertEquals(RamadanDayStatus.NONE, decoded.statusForDay(10))

        // Corrupted JSON falls back cleanly
        val fallback = RamadanStateCodec.decode("{not-json")
        assertEquals(RamadanTrackerState(), fallback)
    }

    @Test
    fun ramadanCalculator_juzPlanAndLastThirdAndOddNights() {
        assertEquals(30, RamadanCalculator.JUZ_PLAN.size)
        RamadanCalculator.JUZ_PLAN.forEachIndexed { idx, entry ->
            assertEquals(idx + 1, entry.juz)
            assertTrue(entry.startSurah in 1..114)
            assertTrue(entry.startAyah >= 1)
        }

        assertTrue(RamadanCalculator.isOddNight(21))
        assertTrue(RamadanCalculator.isOddNight(27))
        assertFalse(RamadanCalculator.isOddNight(22))
        assertFalse(RamadanCalculator.isOddNight(15))

        // Night from 18:00 to 06:00 next day = 12h -> last third begins at 02:00 (maghrib + 8h)
        val base = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2027, Calendar.FEBRUARY, 10, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val maghrib = base + 18 * 3_600_000L
        val fajrNext = base + 30 * 3_600_000L
        val lastThird = RamadanCalculator.computeLastThirdStartMillis(maghrib, fajrNext)
        assertEquals(maghrib + 8 * 3_600_000L, lastThird)

        val moment = RamadanCalculator.computeMoment(samplePrayerTimes(base), base + 10 * 3_600_000L, "UTC", 0)
        assertTrue(moment.targetRamadanYear >= 1447)
    }

    @Test
    fun hajjUmrahCodecAndCatalog_roundTripsAndValidatesSteps() {
        val st = HajjUmrahTrackerState(
            selectedHajjForm = HajjForm.QIRAN.id,
            completedUmrahSteps = setOf("u_ihram", "u_tawaf"),
            completedHajjSteps = setOf("h_arafat"),
            tawafCount = 5,
            saiCount = 9, // coerced to 7 on encode/decode
            checkedPackItems = setOf("p_ihram", "p_docs"),
        )
        val decoded = HajjUmrahStateCodec.decode(HajjUmrahStateCodec.encode(st))
        assertEquals(HajjForm.QIRAN, decoded.currentForm)
        assertEquals(setOf("u_ihram", "u_tawaf"), decoded.completedUmrahSteps)
        assertEquals(setOf("h_arafat"), decoded.completedHajjSteps)
        assertEquals(5, decoded.tawafCount)
        assertEquals(7, decoded.saiCount)
        assertEquals(setOf("p_ihram", "p_docs"), decoded.checkedPackItems)

        assertEquals(5, HajjUmrahCatalog.UMRAH_STEPS.size)
        assertEquals(8, HajjUmrahCatalog.HAJJ_STEPS.size)
        assertEquals(5, HajjUmrahCatalog.MIQATS.size)
        assertTrue(HajjUmrahCatalog.saiDirectionLabel(0, "fr").contains("Safa → Marwa"))
        assertTrue(HajjUmrahCatalog.saiDirectionLabel(1, "fr").contains("Marwa → Safa"))
        // Only Qur'an 2:201 is marked as a Quran verse for AmiriFontFamily restriction
        assertEquals(1, HajjUmrahCatalog.DUAS.count { it.isQuranVerse })
    }
}
