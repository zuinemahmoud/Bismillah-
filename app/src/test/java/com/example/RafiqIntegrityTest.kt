package com.example

import com.example.data.catalog.AsmaUlHusnaCatalog
import com.example.data.catalog.IslamicCatalog
import com.example.data.catalog.QuranCatalog
import com.example.data.catalog.SeedContent
import com.example.domain.PrayerMethod
import com.example.domain.PrayerTimeCalculator
import com.example.i18n.AppLanguage
import com.example.i18n.stringsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class RafiqIntegrityTest {

    @Test
    fun quranCatalog_hasExact114SurahsAnd6236Ayahs() {
        val surahs = QuranCatalog.allSurahs
        assertEquals("Must have exactly 114 surahs", 114, surahs.size)
        assertEquals("Must total exactly 6,236 ayat", 6236, surahs.sumOf { it.ayahCount })
        // Check sequential numbering and continuous global ayah indices
        var expectedGlobal = 1
        surahs.forEachIndexed { idx, s ->
            assertEquals("Surah number mismatch at index $idx", idx + 1, s.number)
            assertEquals("Global ayah cursor mismatch for surah ${s.number}", expectedGlobal, s.startGlobalAyah)
            assertTrue("Arabic name must not be blank for surah ${s.number}", s.nameArabic.isNotBlank())
            expectedGlobal += s.ayahCount
        }
        assertEquals(6237, expectedGlobal)
    }

    @Test
    fun seededOfflineSurahs_matchCanonicalCountsAndAreComplete() {
        SeedContent.seededSurahNumbers.forEach { num ->
            val meta = QuranCatalog.surahByNumber(num)!!
            val seeded = SeedContent.seedAyahs.filter { it.surahNumber == num }
            assertEquals("Seeded ayah count mismatch for surah $num", meta.ayahCount, seeded.size)
            seeded.forEach { a ->
                assertTrue("Uthmani Arabic missing in $num:${a.ayahNumber}", a.textUthmani.isNotBlank())
                assertTrue("French translation missing in $num:${a.ayahNumber}", a.translationFr.isNotBlank())
                assertTrue("English translation missing in $num:${a.ayahNumber}", a.translationEn.isNotBlank())
            }
        }
    }

    @Test
    fun asmaUlHusna_has99Names() {
        assertEquals(99, AsmaUlHusnaCatalog.names.size)
        assertTrue(AsmaUlHusnaCatalog.names.all { it.arabic.isNotBlank() && it.fr.isNotBlank() && it.en.isNotBlank() })
    }

    @Test
    fun prayerTimes_moroccoHabous_areChronological() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Africa/Casablanca")).apply {
            set(2026, Calendar.JUNE, 21, 12, 0, 0)
        }
        val times = PrayerTimeCalculator.calculate(
            latitude = 34.0209,
            longitude = -6.8416,
            timeZoneId = "Africa/Casablanca",
            method = PrayerMethod.HABOUS_MOROCCO,
            dateCalendar = cal
        )
        assertTrue(times.imsakMillis < times.fajrMillis)
        assertTrue(times.fajrMillis < times.sunriseMillis)
        assertTrue(times.sunriseMillis < times.dhuhrMillis)
        assertTrue(times.dhuhrMillis < times.asrMillis)
        assertTrue(times.asrMillis < times.maghribMillis)
        assertTrue(times.maghribMillis < times.ishaMillis)
    }

    @Test
    fun qiblaBearing_isAccurateForMajorCities() {
        val rabat = PrayerTimeCalculator.qiblaBearingDegrees(34.0209, -6.8416)
        assertTrue("Rabat Qibla should be ~94° (got $rabat)", rabat in 88.0..100.0)

        val paris = PrayerTimeCalculator.qiblaBearingDegrees(48.8566, 2.3522)
        assertTrue("Paris Qibla should be ~119° (got $paris)", paris in 113.0..125.0)

        val cairo = PrayerTimeCalculator.qiblaBearingDegrees(30.0444, 31.2357)
        assertTrue("Cairo Qibla should be ~136° (got $cairo)", cairo in 130.0..142.0)
    }

    @Test
    fun hijriDate_returnsValidRange() {
        val h = PrayerTimeCalculator.gregorianToHijri()
        assertTrue(h.day in 1..30)
        assertTrue(h.month in 1..12)
        assertTrue(h.year >= 1447)
    }

    @Test
    fun localization_respectsRtlIndependently() {
        val ar = stringsFor(AppLanguage.AR)
        val fr = stringsFor(AppLanguage.FR)
        val en = stringsFor(AppLanguage.EN)
        assertTrue(ar.lang.isRtl)
        assertFalse(fr.lang.isRtl)
        assertFalse(en.lang.isRtl)
        assertTrue(ar.appName.isNotBlank() && fr.appName.isNotBlank() && en.appName.isNotBlank())
        assertTrue(IslamicCatalog.reciters.size >= 7)
    }
}
