package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.backup.BackupManager
import com.example.data.catalog.WorldRegionsCatalog
import com.example.data.local.RafiqDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserSettings
import com.example.domain.HighLatitudeRule
import com.example.domain.PrayerMethod
import com.example.domain.PrayerTimeCalculator
import com.example.service.PersistentPrayerNotificationManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Lot2InternationalGeneralizationTest {

    @Test
    fun userSettingsAndFallbacksAreInternationallyNeutral() {
        val defaults = UserSettings()
        assertEquals("makkah", defaults.selectedCityId)
        assertEquals("MWL", defaults.calculationMethodId)
        assertEquals("ANGLE_BASED", defaults.highLatitudeRule)
        assertEquals("SA", defaults.customCountryCode)

        assertEquals(PrayerMethod.MWL, PrayerMethod.fromId("unknown_method"))
        assertEquals(PrayerMethod.MWL, PrayerMethod.fromAlAdhanId(-999))

        val unknownCfg = WorldRegionsCatalog.autoConfigForCountry("XX")
        assertEquals("MWL", unknownCfg.defaultMethodId)
        assertNotEquals("HABOUS_MOROCCO", unknownCfg.defaultMethodId)
        assertNotEquals("MA", unknownCfg.countryCode)

        val resolvedEmpty = WorldRegionsCatalog.resolveActiveLocation(
            UserSettings(selectedCityId = "unknown_legacy_city", useCustomLocation = false)
        )
        assertEquals("makkah", resolvedEmpty.countryCode.lowercase().let { if (it == "sa") "makkah" else it })
        assertEquals("Makkah", resolvedEmpty.cityNameLatin)
    }

    @Test
    fun worldCountriesSortedAlphabeticallyWithoutSingleCountryPinnedFirst() {
        val countries = WorldRegionsCatalog.allCountries
        assertTrue(countries.size >= 240)
        // Morocco remains fully supported without being pinned above alphabetical order
        val maIndex = countries.indexOfFirst { it.isoCode == "MA" }
        assertTrue("Expected MA in catalog", maIndex > 0)
        assertEquals(countries.sortedBy { it.nameFr }.map { it.isoCode }, countries.map { it.isoCode })

        // Verify regional auto-config presets across continents still work accurately
        assertEquals("HABOUS_MOROCCO", WorldRegionsCatalog.autoConfigForCountry("MA").defaultMethodId)
        assertEquals("DIYANET_TURKEY", WorldRegionsCatalog.autoConfigForCountry("TR").defaultMethodId)
        assertEquals("KEMENAG_INDONESIA", WorldRegionsCatalog.autoConfigForCountry("ID").defaultMethodId)
        assertEquals("UOIF_FRANCE", WorldRegionsCatalog.autoConfigForCountry("FR").defaultMethodId)
        assertEquals("UMM_AL_QURA", WorldRegionsCatalog.autoConfigForCountry("SA").defaultMethodId)
        assertEquals("ISNA", WorldRegionsCatalog.autoConfigForCountry("US").defaultMethodId)
    }

    @Test
    fun highLatitudeRuleLabelsContainZeroLatinInArabic() {
        val latin = Regex("[A-Za-z]")
        HighLatitudeRule.entries.forEach { rule ->
            assertFalse(
                "Latin letter found in Arabic label for ${rule.id}: ${rule.labelAr}",
                latin.containsMatchIn(rule.labelAr)
            )
            assertTrue(rule.label("fr").isNotBlank())
            assertTrue(rule.label("en").isNotBlank())
            assertTrue(rule.label("es").isNotBlank())
        }
    }

    @Test
    fun highLatitudeCalculationMaintainsValidOrderedTimesAcrossNordicSolstices() {
        val locations = listOf(
            Triple(59.9139, 10.7522, "Europe/Oslo"),
            Triple(64.1466, -21.9426, "Atlantic/Reykjavik"),
        )
        val dates = listOf(
            Calendar.JUNE to 21,
            Calendar.DECEMBER to 21,
        )

        locations.forEach { (lat, lng, tzId) ->
            val tz = TimeZone.getTimeZone(tzId)
            dates.forEach { (month, day) ->
                val cal = Calendar.getInstance(tz).apply {
                    set(2026, month, day, 12, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val resultsByRule = HighLatitudeRule.entries.associateWith { rule ->
                    PrayerTimeCalculator.calculate(
                        latitude = lat,
                        longitude = lng,
                        timeZoneId = tzId,
                        method = PrayerMethod.MWL,
                        dateCalendar = cal,
                        asrJuristic = com.example.domain.AsrJuristic.STANDARD,
                        highLatitudeRule = rule,
                    )
                }

                resultsByRule.forEach { (rule, times) ->
                    assertTrue("$tzId $month/$day $rule: fajr < sunrise", times.fajrMillis < times.sunriseMillis)
                    assertTrue("$tzId $month/$day $rule: sunrise < dhuhr", times.sunriseMillis < times.dhuhrMillis)
                    assertTrue("$tzId $month/$day $rule: dhuhr < asr", times.dhuhrMillis < times.asrMillis)
                    assertTrue("$tzId $month/$day $rule: asr < maghrib", times.asrMillis < times.maghribMillis)
                    assertTrue("$tzId $month/$day $rule: maghrib < isha", times.maghribMillis < times.ishaMillis)
                    assertTrue("$tzId $month/$day $rule: isha < tomorrowFajr", times.ishaMillis < times.tomorrowFajrMillis)
                }

                // In summer solstice at >= 59°N, 1/7 vs 1/2 vs Angle-Based produce distinct Fajr/Isha bounds
                if (month == Calendar.JUNE) {
                    val angleFajr = resultsByRule.getValue(HighLatitudeRule.ANGLE_BASED).fajrMillis
                    val oneSeventhFajr = resultsByRule.getValue(HighLatitudeRule.ONE_SEVENTH).fajrMillis
                    val midNightFajr = resultsByRule.getValue(HighLatitudeRule.MIDDLE_OF_NIGHT).fajrMillis
                    assertNotEquals("Expected ONE_SEVENTH to differ from MIDDLE_OF_NIGHT in summer high latitude", oneSeventhFajr, midNightFajr)
                    assertNotEquals("Expected ANGLE_BASED to differ from MIDDLE_OF_NIGHT in summer high latitude", angleFajr, midNightFajr)
                }
            }
        }
    }

    @Test
    fun lowAndMidLatitudesRemainInvariantAcrossHighLatitudeRules() {
        val tz = TimeZone.getTimeZone("Asia/Riyadh")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.MARCH, 21, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val angleTimes = PrayerTimeCalculator.calculate(
            latitude = 21.4225,
            longitude = 39.8262,
            timeZoneId = "Asia/Riyadh",
            method = PrayerMethod.UMM_AL_QURA,
            dateCalendar = cal,
            highLatitudeRule = HighLatitudeRule.ANGLE_BASED,
        )
        val midNightTimes = PrayerTimeCalculator.calculate(
            latitude = 21.4225,
            longitude = 39.8262,
            timeZoneId = "Asia/Riyadh",
            method = PrayerMethod.UMM_AL_QURA,
            dateCalendar = cal,
            highLatitudeRule = HighLatitudeRule.MIDDLE_OF_NIGHT,
        )
        assertEquals(angleTimes.fajrMillis, midNightTimes.fajrMillis)
        assertEquals(angleTimes.ishaMillis, midNightTimes.ishaMillis)
    }

    @Test
    fun highLatitudeRulePersistsInDataStoreBackupAndCountdownNotification() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(ctx, RafiqDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val prefs = UserPreferencesRepository(ctx)
        val mgr = BackupManager(ctx, db, db.backupDao(), db.userDataDao(), db.libraryDao(), prefs)

        try {
            prefs.setHighLatitudeRule(HighLatitudeRule.ONE_SEVENTH.id)
            assertEquals("ONE_SEVENTH", prefs.settingsFlow.first().highLatitudeRule)

            val snap = mgr.createInternalBackup(BackupManager.SLOT_PRIMARY, includeMediaRefs = false).getOrThrow()
            assertEquals("OK", snap.status)

            prefs.setHighLatitudeRule(HighLatitudeRule.MIDDLE_OF_NIGHT.id)
            assertEquals("MIDDLE_OF_NIGHT", prefs.settingsFlow.first().highLatitudeRule)

            mgr.restoreFromInternalSlot(BackupManager.SLOT_PRIMARY).getOrThrow()
            assertEquals("ONE_SEVENTH", prefs.settingsFlow.first().highLatitudeRule)

            val osloSettings = UserSettings(
                useCustomLocation = true,
                customCountryCode = "NO",
                customCityName = "Oslo",
                customCityNameAr = "أوسلو",
                customLat = 59.9139,
                customLng = 10.7522,
                customTimeZoneId = "Europe/Oslo",
                calculationMethodId = PrayerMethod.MWL.id,
                highLatitudeRule = HighLatitudeRule.ONE_SEVENTH.id,
            )
            val juneNoon = Calendar.getInstance(TimeZone.getTimeZone("Europe/Oslo")).apply {
                set(2026, Calendar.JUNE, 21, 14, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            val notifState = PersistentPrayerNotificationManager.computeCountdownState(
                settings = osloSettings,
                nowMs = juneNoon,
                exactAlarmGranted = true,
            )
            assertTrue(notifState.remainingMillis >= 0L)
            assertTrue(notifState.nextPrayerMillis > juneNoon)
        } finally {
            db.close()
        }
    }
}
