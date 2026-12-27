package com.example

import com.example.data.catalog.WorldRegionsCatalog
import com.example.data.preferences.UserSettings
import com.example.data.remote.AlAdhanClient
import com.example.domain.AsrJuristic
import com.example.domain.PrayerMethod
import com.example.domain.PrayerTimeCalculator
import com.example.i18n.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Phase1WorldRegionsTest {

    @Test
    fun allIsoCountriesAreCovered() {
        val isoCount = Locale.getISOCountries().size
        val catalog = WorldRegionsCatalog.allCountries
        assertTrue("Expected at least $isoCount ISO countries, got ${catalog.size}", catalog.size >= isoCount)
        assertTrue(catalog.any { it.isoCode == "MA" })
        assertTrue(catalog.any { it.isoCode == "FR" })
        assertTrue(catalog.any { it.isoCode == "US" })
        assertTrue(catalog.any { it.isoCode == "SA" })
        assertTrue(catalog.any { it.isoCode == "PK" })
        assertTrue(catalog.any { it.isoCode == "ID" })
        assertTrue(catalog.any { it.isoCode == "JP" })
    }

    @Test
    fun moroccoAutoConfigUsesHabousOfficialMethodAnd24Hour() {
        val cfg = WorldRegionsCatalog.autoConfigForCountry("MA")
        assertEquals("MA", cfg.countryCode)
        assertEquals("HABOUS_MOROCCO", cfg.defaultMethodId)
        assertEquals("Africa/Casablanca", cfg.timeZoneId)
        assertEquals("STANDARD", cfg.defaultAsrJuristic)
        assertTrue(cfg.defaultUse24Hour)
        assertEquals(21, PrayerMethod.HABOUS_MOROCCO.alAdhanMethodId)

        val ma = WorldRegionsCatalog.findCountry("MA")!!
        assertTrue("Expected detailed Moroccan regions/cities", ma.cities.size >= 20)
        assertTrue(ma.distinctRegions().size >= 10)
    }

    @Test
    fun regionalAutoConfigAdaptsMadhhabAndClockFormat() {
        val pk = WorldRegionsCatalog.autoConfigForCountry("PK")
        assertEquals("KARACHI", pk.defaultMethodId)
        assertEquals("HANAFI", pk.defaultAsrJuristic)
        assertFalse(pk.defaultUse24Hour)

        val us = WorldRegionsCatalog.autoConfigForCountry("US")
        assertEquals("ISNA", us.defaultMethodId)
        assertFalse(us.defaultUse24Hour)

        val fr = WorldRegionsCatalog.autoConfigForCountry("FR")
        assertEquals("UOIF_FRANCE", fr.defaultMethodId)
        assertTrue(fr.defaultUse24Hour)
    }

    @Test
    fun nearestLocationFindsAccurateCityForCoordinates() {
        val (countryMa, cityRabat) = WorldRegionsCatalog.nearestLocation(34.02, -6.84)
        assertEquals("MA", countryMa.isoCode)
        assertEquals("Rabat", cityRabat.nameLatin)

        val (countryFr, cityParis) = WorldRegionsCatalog.nearestLocation(48.86, 2.35)
        assertEquals("FR", countryFr.isoCode)
        assertEquals("Paris", cityParis.nameLatin)

        val (countrySa, cityMakkah) = WorldRegionsCatalog.nearestLocation(21.4225, 39.8262)
        assertEquals("SA", countrySa.isoCode)
        assertEquals("Makkah", cityMakkah.nameLatin)
    }

    @Test
    fun formatTimeSupports24hAnd12hLocalized() {
        val tz = TimeZone.getTimeZone("Africa/Casablanca")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.JUNE, 15, 18, 35, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val times = PrayerTimeCalculator.calculate(
            latitude = 34.0209,
            longitude = -6.8416,
            timeZoneId = "Africa/Casablanca",
            method = PrayerMethod.HABOUS_MOROCCO,
            dateCalendar = cal,
        )
        assertEquals("18:35", times.formatTime(cal.timeInMillis, use24Hour = true))
        assertEquals("6:35 PM", times.formatTime(cal.timeInMillis, use24Hour = false))
        assertEquals("6:35 م", times.formatTimeLocalized(cal.timeInMillis, use24Hour = false, langCode = "ar"))
        assertTrue(times.lastThirdOfNightMillis() > times.maghribMillis)
        assertTrue(times.lastThirdOfNightMillis() < times.tomorrowFajrMillis)
    }

    @Test
    fun dstAndUtcOffsetHelpersWorkAcrossSeasons() {
        val winter = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2026, Calendar.JANUARY, 15, 12, 0, 0)
        }.timeInMillis
        val summer = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2026, Calendar.JULY, 15, 12, 0, 0)
        }.timeInMillis
        assertFalse(PrayerTimeCalculator.isDstActive("Europe/Paris", winter))
        assertTrue(PrayerTimeCalculator.isDstActive("Europe/Paris", summer))
        assertEquals("UTC+1", PrayerTimeCalculator.timeZoneOffsetLabel("Europe/Paris", winter))
        assertEquals("UTC+2", PrayerTimeCalculator.timeZoneOffsetLabel("Europe/Paris", summer))
    }

    @Test
    fun resolveActiveLocationSupportsLegacyAndCustomCoords() {
        val legacy = WorldRegionsCatalog.resolveActiveLocation(UserSettings(selectedCityId = "rabat", useCustomLocation = false))
        assertEquals("MA", legacy.countryCode)
        assertEquals("Rabat", legacy.cityNameLatin)

        val custom = WorldRegionsCatalog.resolveActiveLocation(
            UserSettings(
                useCustomLocation = true,
                customCountryCode = "FR",
                customRegionName = "Île-de-France",
                customCityName = "Paris",
                customCityNameAr = "باريس",
                customLat = 48.8566,
                customLng = 2.3522,
                customTimeZoneId = "Europe/Paris",
            )
        )
        assertEquals("FR", custom.countryCode)
        assertEquals("باريس", custom.cityLabel(AppLanguage.AR))
        assertEquals("Paris", custom.cityLabel(AppLanguage.FR))
        assertEquals("Europe/Paris", custom.timeZoneId)
    }

    @Test
    fun alAdhanJsonParserValidatesAndConvertsToDailyPrayerTimes() {
        val sampleJson = """
            {
              "code": 200,
              "status": "OK",
              "data": {
                "timings": {
                  "Fajr": "05:12 (+01)",
                  "Sunrise": "06:40 (+01)",
                  "Dhuhr": "13:30 (+01)",
                  "Asr": "17:05 (+01)",
                  "Maghrib": "20:14 (+01)",
                  "Isha": "21:42 (+01)",
                  "Imsak": "05:02 (+01)"
                },
                "meta": {
                  "timezone": "Africa/Casablanca"
                }
              }
            }
        """.trimIndent()
        val parsed = AlAdhanClient.parseTimingsJson(
            rawJson = sampleJson,
            fallbackDate = "2026-05-10",
            fallbackTimeZoneId = "Africa/Casablanca",
            lat = 34.0209,
            lng = -6.8416,
            methodId = PrayerMethod.HABOUS_MOROCCO.id,
            asrJuristicId = AsrJuristic.STANDARD.id,
        )
        assertNotNull(parsed)
        val decoded = AlAdhanClient.decodeCachedJson(parsed!!.rawJson)
        assertNotNull(decoded)
        val times = AlAdhanClient.toDailyPrayerTimes(decoded!!)
        assertEquals("aladhan", times.sourceTag)
        assertEquals("05:12", times.formatTime(times.fajrMillis, true))
        assertEquals("20:14", times.formatTime(times.maghribMillis, true))
    }

    @Test
    fun pureArabicLabelsContainNoLatinLetters() {
        val latin = Regex("[A-Za-z]")
        PrayerMethod.entries.forEach { method ->
            assertFalse(
                "Latin letter found in Arabic label for ${method.id}: ${method.labelAr}",
                latin.containsMatchIn(method.labelAr)
            )
        }
        WorldRegionsCatalog.allCountries.forEach { c ->
            assertFalse(
                "Latin letter found in Arabic country name for ${c.isoCode}: ${c.nameAr}",
                latin.containsMatchIn(c.nameAr)
            )
        }
    }
}
