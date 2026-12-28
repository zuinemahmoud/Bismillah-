package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.catalog.AdhanAudioLicenseStatus
import com.example.data.catalog.CityPreset
import com.example.data.catalog.MuezzinCatalog
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserSettings
import com.example.domain.PrayerName
import com.example.i18n.AppLanguage
import com.example.service.PrayerAlarmScheduler
import com.example.util.MonthlyPrayerExporter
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
class Lot5CalendarAndAdhanTest {

    private val latinRegex = Regex("[A-Za-z]")

    private fun buildGregorianMonthDays(year: Int, monthZeroBased: Int, tzId: String): List<Calendar> {
        val tz = TimeZone.getTimeZone(tzId)
        val probe = Calendar.getInstance(tz).apply {
            set(year, monthZeroBased, 1, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val maxDay = probe.getActualMaximum(Calendar.DAY_OF_MONTH)
        return (1..maxDay).map { day ->
            (probe.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, day) }
        }
    }

    @Test
    fun monthlyRows_coverFullMonthsWithChronologicalOrderAndOffsets() {
        val city = CityPreset("paris", "باريس", "Paris", "France", 48.8566, 2.3522, "Europe/Paris", "UOIF_FRANCE")
        val settings = UserSettings(
            language = AppLanguage.FR,
            calculationMethodId = "UOIF_FRANCE",
            highLatitudeRule = "ANGLE_BASED",
            fajrOffsetMin = 2,
            maghribOffsetMin = -1,
            hijriOffsetDays = 1,
        )
        // March includes DST transition in Europe/Paris (31 days)
        val marchDays = buildGregorianMonthDays(2026, Calendar.MARCH, city.timeZoneId)
        val rows = MonthlyPrayerExporter.buildMonthlyRows(
            settings = settings,
            city = city,
            days = marchDays,
            todayKey = "2026-3-15",
            useArabicDigits = false,
        )

        assertEquals(31, rows.size)
        assertEquals(1, rows.count { it.isToday })
        rows.forEach { r ->
            assertTrue("Fajr < Sunrise on day ${r.gregorianDay}", r.fajrMillis < r.sunriseMillis)
            assertTrue("Sunrise < Dhuhr on day ${r.gregorianDay}", r.sunriseMillis < r.dhuhrMillis)
            assertTrue("Dhuhr < Asr on day ${r.gregorianDay}", r.dhuhrMillis < r.asrMillis)
            assertTrue("Asr < Maghrib on day ${r.gregorianDay}", r.asrMillis < r.maghribMillis)
            assertTrue("Maghrib < Isha on day ${r.gregorianDay}", r.maghribMillis < r.ishaMillis)
        }

        // February (non-leap year 2026 -> 28 days)
        val febDays = buildGregorianMonthDays(2026, Calendar.FEBRUARY, city.timeZoneId)
        val febRows = MonthlyPrayerExporter.buildMonthlyRows(settings, city, febDays, "2026-2-1", false)
        assertEquals(28, febRows.size)
    }

    @Test
    fun monthlyRows_highLatitudeOsloSummerRemainsOrdered() {
        val oslo = CityPreset("oslo", "أوسلو", "Oslo", "Norway", 59.9139, 10.7522, "Europe/Oslo", "MWL")
        val settings = UserSettings(
            language = AppLanguage.EN,
            calculationMethodId = "MWL",
            highLatitudeRule = "ONE_SEVENTH",
        )
        val juneDays = buildGregorianMonthDays(2026, Calendar.JUNE, oslo.timeZoneId)
        val rows = MonthlyPrayerExporter.buildMonthlyRows(settings, oslo, juneDays, "2026-6-21", false)

        assertEquals(30, rows.size)
        rows.forEach { r ->
            assertTrue("Oslo Fajr < Sunrise day ${r.gregorianDay}", r.fajrMillis < r.sunriseMillis)
            assertTrue("Oslo Sunrise < Dhuhr day ${r.gregorianDay}", r.sunriseMillis < r.dhuhrMillis)
            assertTrue("Oslo Dhuhr < Asr day ${r.gregorianDay}", r.dhuhrMillis < r.asrMillis)
            assertTrue("Oslo Asr < Maghrib day ${r.gregorianDay}", r.asrMillis < r.maghribMillis)
            assertTrue("Oslo Maghrib < Isha day ${r.gregorianDay}", r.maghribMillis < r.ishaMillis)
        }
    }

    @Test
    fun monthlyShareText_containsMetadataAndZeroLatinForArabic() {
        val city = CityPreset("makkah", "مكة المكرمة", "Makkah", "السعودية", 21.4225, 39.8262, "Asia/Riyadh", "UMM_AL_QURA")
        val arSettings = UserSettings(
            language = AppLanguage.AR,
            calculationMethodId = "UMM_AL_QURA",
            use24HourFormat = true,
        )
        val days = buildGregorianMonthDays(2026, Calendar.APRIL, city.timeZoneId).take(3)
        val rows = MonthlyPrayerExporter.buildMonthlyRows(arSettings, city, days, "2026-4-1", useArabicDigits = true)
        val meta = MonthlyPrayerExporter.buildMonthlyMeta(
            settings = arSettings,
            city = city,
            monthTitle = "رمضان ١٤٤٧",
            secondaryMonthTitle = "أبريل ٢٠٢٦",
            useArabicDigits = true,
        )
        val shareText = MonthlyPrayerExporter.formatMonthlyShareText(meta, rows, AppLanguage.AR)
        // Strip timezone ID token (e.g. Asia/Riyadh) before checking Arabic purity
        val withoutTz = shareText.replace(city.timeZoneId, "")
        assertFalse("Arabic share text must not leak Latin letters: $withoutTz", latinRegex.containsMatchIn(withoutTz))
        assertTrue(shareText.contains("مكة المكرمة"))
        assertTrue(shareText.contains("أم القرى"))
    }

    @Test
    fun muezzinCatalog_isInternationalUniqueHonestAndArabicPure() {
        val ids = MuezzinCatalog.entries.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue("Catalog must include at least 9 entries", MuezzinCatalog.entries.size >= 9)
        assertEquals(MuezzinCatalog.SYSTEM_TONE_ID, MuezzinCatalog.DEFAULT_MUEZZIN_ID)

        // Ensure regional entries honestly report LICENSE_PENDING_IMPORT (no bundled fake audio claim)
        val regional = MuezzinCatalog.entries.filter {
            it.id != MuezzinCatalog.SYSTEM_TONE_ID && it.id != MuezzinCatalog.USER_IMPORTED_ID
        }
        assertTrue(regional.size >= 8)
        assertTrue(regional.all { it.licenseStatus == AdhanAudioLicenseStatus.LICENSE_PENDING_IMPORT })

        MuezzinCatalog.entries.forEach { e ->
            assertFalse("Latin in AR region ${e.id}: ${e.regionAr}", latinRegex.containsMatchIn(e.regionAr))
            assertFalse("Latin in AR title ${e.id}: ${e.titleAr}", latinRegex.containsMatchIn(e.titleAr))
            assertFalse("Latin in AR style ${e.id}: ${e.styleAr}", latinRegex.containsMatchIn(e.styleAr))
        }
        AdhanAudioLicenseStatus.entries.forEach { status ->
            val arBadge = MuezzinCatalog.licenseBadge(status, AppLanguage.AR)
            assertFalse("Latin in AR badge $status: $arBadge", latinRegex.containsMatchIn(arBadge))
        }
    }

    @Test
    fun adhanPerPrayerModes_sanitizeAndReturnExpectedValues() {
        assertEquals("full", UserPreferencesRepository.sanitizeAdhanMode("invalid", legacyEnabled = true))
        assertEquals("silent", UserPreferencesRepository.sanitizeAdhanMode("invalid", legacyEnabled = false))
        assertEquals("vibrate", UserPreferencesRepository.sanitizeAdhanMode("vibrate", legacyEnabled = true))
        assertEquals("silent", UserPreferencesRepository.sanitizeAdhanMode("silent", legacyEnabled = true))

        val settings = UserSettings(
            adhanModeFajr = "full",
            adhanModeDhuhr = "vibrate",
            adhanModeAsr = "silent",
            adhanModeMaghrib = "full",
            adhanModeIsha = "vibrate",
        )
        assertEquals("full", settings.adhanModeFor(PrayerName.FAJR))
        assertEquals("vibrate", settings.adhanModeFor(PrayerName.DHUHR))
        assertEquals("silent", settings.adhanModeFor(PrayerName.ASR))
        assertEquals("full", settings.adhanModeFor(PrayerName.MAGHRIB))
        assertEquals("vibrate", settings.adhanModeFor(PrayerName.ISHA))
    }

    @Test
    fun adhanDiagnostic_reportsValidSnapshotAndGlobalMute() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val mutedSettings = UserSettings(silentMode = true, customAdhanFilePath = "/nonexistent/adhan.mp3")
        val diag = PrayerAlarmScheduler.inspectAdhanDiagnostic(context, mutedSettings)

        assertTrue(diag.globalMuted)
        assertFalse(diag.customAudioAvailable)
        assertEquals("", diag.customAudioName)
        assertEquals(MuezzinCatalog.DEFAULT_MUEZZIN_ID, diag.muezzinId)
    }
}
