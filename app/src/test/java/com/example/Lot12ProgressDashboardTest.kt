package com.example

import com.example.data.catalog.EncyclopediaProphetsData
import com.example.data.catalog.IstighfarHistoryCodec
import com.example.data.catalog.IstighfarHistoryEntry
import com.example.data.preferences.UserSettings
import com.example.domain.DailyProgressEntry
import com.example.domain.ProgressDashboardBuilder
import com.example.domain.ProgressHistoryCodec
import com.example.i18n.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Lot12ProgressDashboardTest {

    private fun fixedCalendar(year: Int, monthOneBased: Int, day: Int): Calendar =
        Calendar.getInstance(Locale.US).apply {
            set(year, monthOneBased - 1, day, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }

    @Test
    fun codecRoundTripAndCorruptSafety() {
        assertTrue(ProgressHistoryCodec.decode("").isEmpty())
        assertTrue(ProgressHistoryCodec.decode("not-json{").isEmpty())

        val input = listOf(
            DailyProgressEntry(
                isoDate = "2026-12-28",
                prayersDone = setOf("fajr", "DHUHR", "INVALID"),
                quranPages = 4,
                storiesReadIds = setOf("prophet_adam", "prophet_nuh"),
                tasbihCount = 33,
            ),
            DailyProgressEntry(
                isoDate = "2026-12-29",
                prayersDone = setOf("FAJR"),
                quranPages = -2,
                storiesReadIds = setOf(" ", "prophet_ibrahim"),
                tasbihCount = -5,
            ),
        )
        val encoded = ProgressHistoryCodec.encode(input)
        val decoded = ProgressHistoryCodec.decode(encoded)

        assertEquals(2, decoded.size)
        // Sorted newest first
        assertEquals("2026-12-29", decoded[0].isoDate)
        assertEquals(setOf("FAJR"), decoded[0].prayersDone)
        assertEquals(0, decoded[0].quranPages)
        assertEquals(0, decoded[0].tasbihCount)
        assertEquals(setOf("prophet_ibrahim"), decoded[0].storiesReadIds)

        assertEquals("2026-12-28", decoded[1].isoDate)
        assertEquals(setOf("DHUHR"), decoded[1].prayersDone)
        assertEquals(4, decoded[1].quranPages)
        assertEquals(33, decoded[1].tasbihCount)
        assertEquals(setOf("prophet_adam", "prophet_nuh"), decoded[1].storiesReadIds)
    }

    @Test
    fun codecCapsAt90Days() {
        val base = fixedCalendar(2026, 12, 29)
        val entries = (0 until 120).map { offset ->
            val c = (base.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, -offset) }
            DailyProgressEntry(
                isoDate = ProgressDashboardBuilder.currentIsoDate(c),
                prayersDone = setOf("FAJR"),
            )
        }
        val decoded = ProgressHistoryCodec.decode(ProgressHistoryCodec.encode(entries))
        assertEquals(90, decoded.size)
        assertEquals("2026-12-29", decoded.first().isoDate)
    }

    @Test
    fun codecUpsertsAndRemovesEmptyEntries() {
        var json = ""
        json = ProgressHistoryCodec.upsertPrayerSet(json, "2026-12-29", setOf("fajr", "asr", "BOGUS"))
        json = ProgressHistoryCodec.upsertQuranPages(json, "2026-12-29", 6)
        json = ProgressHistoryCodec.recordStoryRead(json, "2026-12-29", "prophet_yusuf")
        json = ProgressHistoryCodec.upsertTasbihCount(json, "2026-12-29", 66)
        json = ProgressHistoryCodec.recordStoryRead(json, "2026-12-29", "   ") // ignored

        val entry = ProgressHistoryCodec.decode(json).single()
        assertEquals(setOf("FAJR", "ASR"), entry.prayersDone)
        assertEquals(6, entry.quranPages)
        assertEquals(setOf("prophet_yusuf"), entry.storiesReadIds)
        assertEquals(66, entry.tasbihCount)

        // Clearing all fields removes the day entry cleanly
        json = ProgressHistoryCodec.upsertPrayerSet(json, "2026-12-29", emptySet())
        json = ProgressHistoryCodec.upsertQuranPages(json, "2026-12-29", 0)
        json = ProgressHistoryCodec.upsertTasbihCount(json, "2026-12-29", 0)
        // Story ID still present -> kept
        assertEquals(1, ProgressHistoryCodec.decode(json).size)

        val cleaned = ProgressHistoryCodec.upsertPrayerSet(
            ProgressHistoryCodec.encode(
                listOf(DailyProgressEntry("2026-12-29", prayersDone = setOf("FAJR")))
            ),
            "2026-12-29",
            emptySet(),
        )
        assertTrue(ProgressHistoryCodec.decode(cleaned).isEmpty())
    }

    @Test
    fun emptySettingsProduceStrictlyZeroRealStats() {
        val snap7 = ProgressDashboardBuilder.buildSnapshot(
            settings = UserSettings(language = AppLanguage.FR),
            windowDays = 7,
            nowCal = fixedCalendar(2026, 12, 29),
        )
        assertEquals(7, snap7.dayPoints.size)
        assertFalse(snap7.hasAnyHistory)
        assertEquals(0, snap7.activeDaysCount)
        assertEquals(0, snap7.totalPrayersCompleted)
        assertEquals(0f, snap7.prayerRegularityFraction, 0.0001f)
        assertEquals(0, snap7.prayerPerfectDays)
        assertEquals(0, snap7.prayerStreakDays)
        assertEquals(0, snap7.totalDhikrInWindow)
        assertEquals(0, snap7.averageDhikrPerActiveDay)
        assertEquals(0, snap7.dhikrGoalDays)
        assertEquals(0, snap7.dhikrStreakDays)
        assertEquals(0, snap7.dhikrPeakDayCount)
        assertEquals(0, snap7.storiesReadTotal)
        assertEquals(EncyclopediaProphetsData.all25QuranicProphets.size, snap7.storiesCatalogTotal)
        assertEquals(0, snap7.totalQuranPagesInWindow)
        assertEquals(0, snap7.khatmaPagesTotal)

        val snap30 = ProgressDashboardBuilder.buildSnapshot(
            settings = UserSettings(language = AppLanguage.FR),
            windowDays = 30,
            nowCal = fixedCalendar(2026, 12, 29),
        )
        assertEquals(30, snap30.dayPoints.size)
        assertEquals(30, snap30.windowDays)
    }

    @Test
    fun builderMergesRealHistoryWithoutDoubleCountingStories() {
        val today = "2026-12-29"
        val yesterday = "2026-12-28"
        val twoDaysAgo = "2026-12-27"

        var progressJson = ""
        progressJson = ProgressHistoryCodec.upsertPrayerSet(progressJson, twoDaysAgo, setOf("FAJR", "DHUHR", "ASR", "MAGHRIB", "ISHA"))
        progressJson = ProgressHistoryCodec.upsertPrayerSet(progressJson, yesterday, setOf("FAJR", "DHUHR", "ASR", "MAGHRIB", "ISHA"))
        progressJson = ProgressHistoryCodec.upsertPrayerSet(progressJson, today, setOf("FAJR", "DHUHR"))
        progressJson = ProgressHistoryCodec.upsertQuranPages(progressJson, yesterday, 5)
        progressJson = ProgressHistoryCodec.upsertTasbihCount(progressJson, yesterday, 33)
        progressJson = ProgressHistoryCodec.recordStoryRead(progressJson, yesterday, "prophet_1")
        progressJson = ProgressHistoryCodec.recordStoryRead(progressJson, today, "prophet_2")

        val istJson = IstighfarHistoryCodec.encode(
            listOf(
                IstighfarHistoryEntry(isoDate = yesterday, count = 100, target = 100),
                IstighfarHistoryEntry(isoDate = twoDaysAgo, count = 40, target = 100),
            )
        )

        val settings = UserSettings(
            language = AppLanguage.FR,
            progressHistoryJson = progressJson,
            istighfarHistoryJson = istJson,
            dailyPrayersChecked = setOf("FAJR", "DHUHR", "ASR"), // adds ASR live for today
            istighfarCount = 50,
            istighfarTarget = 100,
            tasbihCount = 20,
            pagesReadToday = 3,
            dailyGoalPages = 4,
            totalPagesRead = 650, // clamped to 604
            khatmaCount = 2,
            readQuranStoryIds = setOf("prophet_1", "prophet_2"),
        )

        val snap = ProgressDashboardBuilder.buildSnapshot(
            settings = settings,
            // Duplicate prophet_1 from Room should NOT be double-counted; prophet_3 is new
            encyclopediaReadProphetIds = setOf("prophet_1", "prophet_3"),
            windowDays = 7,
            nowCal = fixedCalendar(2026, 12, 29),
        )

        assertTrue(snap.hasAnyHistory)
        assertEquals(3, snap.activeDaysCount)

        // Prayers: 5 + 5 + 3 = 13 out of 35
        assertEquals(3, snap.todayPrayersCount)
        assertEquals(13, snap.totalPrayersCompleted)
        assertEquals(13f / 35f, snap.prayerRegularityFraction, 0.001f)
        assertEquals(2, snap.prayerPerfectDays)
        // Trailing streak stays 2 because today isn't 5/5 yet
        assertEquals(2, snap.prayerStreakDays)
        assertEquals(5, snap.perPrayerStats.size)
        val fajrStat = snap.perPrayerStats.first { it.prayerKey == "FAJR" }
        assertEquals(3, fajrStat.completedDays)
        val ishaStat = snap.perPrayerStats.first { it.prayerKey == "ISHA" }
        assertEquals(2, ishaStat.completedDays)

        // Dhikr: twoDaysAgo=40, yesterday=100+33=133, today=50+20=70 => total=243, avg=81, peak=133, goalDays=1, streak=3
        assertEquals(70, snap.todayDhikrCount)
        assertEquals(243, snap.totalDhikrInWindow)
        assertEquals(81, snap.averageDhikrPerActiveDay)
        assertEquals(133, snap.dhikrPeakDayCount)
        assertEquals(1, snap.dhikrGoalDays)
        assertEquals(3, snap.dhikrStreakDays)

        // Stories: union {prophet_1, prophet_2, prophet_3} = 3 (no double-count)
        assertEquals(3, snap.storiesReadTotal)
        assertEquals(2, snap.totalStoriesInWindow)

        // Quran pages & Khatma
        assertEquals(3, snap.todayQuranPages)
        assertEquals(8, snap.totalQuranPagesInWindow)
        assertEquals(604, snap.khatmaPagesTotal)
        assertEquals(2, snap.khatmaCount)
    }

    @Test
    fun shareSummaryHelperRendersValid1080x1350BitmapAndRealText() {
        val snap = ProgressDashboardBuilder.buildSnapshot(
            settings = UserSettings(
                language = AppLanguage.FR,
                dailyPrayersChecked = setOf("FAJR", "DHUHR"),
                istighfarCount = 33,
                istighfarTarget = 100,
                tasbihCount = 17,
                readQuranStoryIds = setOf("prophet_1"),
                totalPagesRead = 120,
            ),
            windowDays = 7,
            nowCal = fixedCalendar(2026, 12, 29),
        )

        val textFr = com.example.util.ProgressSummaryShareHelper.buildPlainTextSummary(
            snapshot = snap,
            lang = AppLanguage.FR,
            useArabicDigits = false,
            dateLabel = "2026-12-29",
        )
        assertTrue(textFr.contains("2/35"))
        assertTrue(textFr.contains("50"))
        assertTrue(textFr.contains("1/25"))
        assertTrue(textFr.contains("120/604"))

        val bmp = com.example.util.ProgressSummaryShareHelper.renderSummaryBitmap(
            snapshot = snap,
            lang = AppLanguage.FR,
            useArabicDigits = false,
            dateLabel = "2026-12-29",
        )
        assertEquals(1080, bmp.width)
        assertEquals(1350, bmp.height)
        bmp.recycle()
    }
}
