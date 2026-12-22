package com.example

import com.example.data.catalog.LibraryCatalog
import com.example.domain.PrayerMethod
import com.example.domain.PrayerName
import com.example.domain.PrayerTimeCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

/**
 * Unit tests for Rafiq Islam V7 core guarantees:
 * - Universal Islamic Library catalog (14 categories, audited licenses including Al-Shamela)
 * - Exact tomorrow Fajr calculation across midnight/DST rollovers
 * - Offline bundled public-domain starter chapters integrity
 */
class RafiqV7Test {

    @Test
    fun libraryCatalog_hasFourteenCategoriesAndAuditedSources() {
        assertEquals(14, LibraryCatalog.categories.size)
        val sourceIds = LibraryCatalog.sources.map { it.id }.toSet()
        assertTrue(sourceIds.contains("shamela"))
        assertTrue(sourceIds.contains("openiti"))
        assertTrue(sourceIds.contains("archive"))
        assertTrue(sourceIds.contains("wikisource"))
        assertTrue(sourceIds.contains("quranic_corpus"))
        // Shamela must not falsely claim open bulk redistribution
        val shamela = LibraryCatalog.sources.first { it.id == "shamela" }
        assertTrue(!shamela.allowDownload)
        assertTrue(shamela.officialUrl.startsWith("https://shamela.ws"))
    }

    @Test
    fun libraryCatalog_bundledBooksHaveChapters() {
        val books = LibraryCatalog.seedBooks()
        val chapters = LibraryCatalog.seedChapters()
        val bundled = books.filter { it.accessType == "OFFLINE_BUNDLED" }
        assertTrue(bundled.isNotEmpty())
        bundled.forEach { book ->
            val bookChapters = chapters.filter { it.bookId == book.id }
            assertTrue("Bundled book ${book.id} must include chapters", bookChapters.isNotEmpty())
        }
    }

    @Test
    fun prayerTimeCalculator_nextPrayerAfterIshaUsesExactTomorrowFajr() {
        val tz = TimeZone.getTimeZone("Africa/Casablanca")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 21, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val today = PrayerTimeCalculator.calculate(
            latitude = 34.0209,
            longitude = -6.8416,
            timeZoneId = "Africa/Casablanca",
            method = PrayerMethod.HABOUS_MOROCCO,
            dateCalendar = cal
        )
        val tomorrowCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
        val expectedTomorrowFajr = PrayerTimeCalculator.calculate(
            latitude = 34.0209,
            longitude = -6.8416,
            timeZoneId = "Africa/Casablanca",
            method = PrayerMethod.HABOUS_MOROCCO,
            dateCalendar = tomorrowCal
        ).fajrMillis

        val afterIsha = today.ishaMillis + 10 * 60_000L
        val (nextName, nextMs) = today.nextPrayer(afterIsha)
        assertEquals(PrayerName.FAJR, nextName)
        assertEquals(expectedTomorrowFajr, nextMs)
    }

    @Test
    fun prayerTimeCalculator_worksAcrossMoroccoEuropeAndSaudi() {
        val locations = listOf(
            Triple(34.0209, -6.8416, "Africa/Casablanca" to PrayerMethod.HABOUS_MOROCCO),
            Triple(48.8566, 2.3522, "Europe/Paris" to PrayerMethod.MWL),
            Triple(21.4225, 39.8262, "Asia/Riyadh" to PrayerMethod.UMM_AL_QURA),
        )
        for ((lat, lng, tzMethod) in locations) {
            val t = PrayerTimeCalculator.calculate(lat, lng, tzMethod.first, tzMethod.second)
            assertTrue(t.fajrMillis < t.sunriseMillis)
            assertTrue(t.sunriseMillis < t.dhuhrMillis)
            assertTrue(t.dhuhrMillis < t.asrMillis)
            assertTrue(t.asrMillis < t.maghribMillis)
            assertTrue(t.maghribMillis < t.ishaMillis)
            assertTrue(t.tomorrowFajrMillis > t.ishaMillis)
        }
    }
}
