package com.example

import com.example.data.catalog.CityPreset
import com.example.data.catalog.WorldRegionsCatalog
import com.example.data.preferences.UserSettings
import com.example.data.remote.NearestMosqueClient
import com.example.i18n.AppLanguage
import com.example.service.PersistentPrayerNotificationManager
import com.example.util.MonthlyPrayerExporter
import com.example.widget.WidgetStyleHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Lot11NearestMosqueSyncTest {

    @Test
    fun haversineMetersComputesAccurateDistances() {
        val zero = NearestMosqueClient.haversineMeters(48.8566, 2.3522, 48.8566, 2.3522)
        assertEquals(0.0, zero, 0.5)

        // Eiffel Tower to Louvre Museum (~3.4 - 3.6 km)
        val dist = NearestMosqueClient.haversineMeters(48.8584, 2.2945, 48.8606, 2.3376)
        assertTrue("Expected ~3.1-3.3km, got $dist", dist in 3000.0..3400.0)
    }

    @Test
    fun buildOverpassQueryTargetsOnlyMuslimPlacesOfWorship() {
        val query = NearestMosqueClient.buildOverpassQuery(48.8566, 2.3522, 4000)
        assertTrue(query.contains("\"amenity\"=\"place_of_worship\""))
        assertTrue(query.contains("\"religion\"=\"muslim\""))
        assertTrue(query.contains("node["))
        assertTrue(query.contains("way["))
        assertTrue(query.contains("relation["))
        assertTrue(query.contains("out center tags"))
    }

    @Test
    fun parseOverpassJsonHandlesNodesWaysDeduplicationAndSorting() {
        val json = """
            {
              "elements": [
                {
                  "type": "way",
                  "id": 100,
                  "center": { "lat": 48.8421, "lon": 2.3551 },
                  "tags": {
                    "amenity": "place_of_worship",
                    "religion": "muslim",
                    "name": "Grande Mosquée de Paris",
                    "name:ar": "مسجد باريس الكبير",
                    "addr:street": "Place du Puits de l'Ermite",
                    "addr:city": "Paris"
                  }
                },
                {
                  "type": "node",
                  "id": 101,
                  "lat": 48.84215,
                  "lon": 2.35515,
                  "tags": {
                    "amenity": "place_of_worship",
                    "religion": "muslim",
                    "name": "Grande Mosquée de Paris"
                  }
                },
                {
                  "type": "node",
                  "id": 102,
                  "lat": 48.8569,
                  "lon": 2.3524,
                  "tags": {
                    "amenity": "place_of_worship",
                    "religion": "muslim",
                    "name:fr": "Mosquée Al-Rahma",
                    "name:ar": "مسجد الرحمة"
                  }
                },
                {
                  "type": "node",
                  "id": 103,
                  "tags": { "name": "Missing coords" }
                }
              ]
            }
        """.trimIndent()

        val results = NearestMosqueClient.parseOverpassJson(json, 48.8566, 2.3522)
        // Corrupt entry ignored, duplicate node+way merged -> 2 results sorted nearest first
        assertEquals(2, results.size)
        assertEquals("Mosquée Al-Rahma", results[0].name)
        assertEquals("مسجد الرحمة", results[0].nameAr)
        assertEquals("Grande Mosquée de Paris", results[1].name)
        assertTrue(results[0].distanceMeters < results[1].distanceMeters)
        assertTrue(results[1].address.contains("Paris"))
    }

    @Test
    fun parseOverpassJsonSafelyHandlesEmptyAndInvalidPayload() {
        assertTrue(NearestMosqueClient.parseOverpassJson("", 0.0, 0.0).isEmpty())
        assertTrue(NearestMosqueClient.parseOverpassJson("{not-json", 0.0, 0.0).isEmpty())
        assertTrue(NearestMosqueClient.parseOverpassJson("""{"elements":[]}""", 0.0, 0.0).isEmpty())
    }

    @Test
    fun formatDistanceHandlesMetersAndKilometers() {
        assertEquals("350 m", NearestMosqueClient.formatDistance(348, AppLanguage.FR, false))
        assertEquals("1.4 km", NearestMosqueClient.formatDistance(1420, AppLanguage.FR, false))
        assertEquals("٢.٠ كم", NearestMosqueClient.formatDistance(2010, AppLanguage.AR, true))
        assertEquals("", NearestMosqueClient.formatDistance(-1, AppLanguage.EN, false))
    }

    @Test
    fun resolveActiveLocationPropagatesNearestMosqueEverywhere() {
        val synced = UserSettings(
            language = AppLanguage.FR,
            selectedCityId = "makkah",
            autoSyncNearestMosque = true,
            nearestMosqueActive = true,
            nearestMosqueName = "Grande Mosquée de Paris",
            nearestMosqueNameAr = "مسجد باريس الكبير",
            nearestMosqueLat = 48.8421,
            nearestMosqueLng = 2.3551,
            nearestMosqueDistanceMeters = 420,
            nearestMosqueUpdatedAtMs = 1_700_000_000_000L,
        )
        assertTrue(synced.isNearestMosqueSynced())
        val loc = WorldRegionsCatalog.resolveActiveLocation(synced)
        assertTrue(loc.isNearestMosqueSynced)
        assertEquals(48.8421, loc.latitude, 0.0001)
        assertEquals(2.3551, loc.longitude, 0.0001)
        assertTrue(loc.locationWithMosqueLabel(AppLanguage.FR).contains("Grande Mosquée de Paris"))
        assertTrue(loc.locationWithMosqueLabel(AppLanguage.FR).contains("420 m"))

        // Persistent notification uses synced mosque label
        val notifState = PersistentPrayerNotificationManager.computeCountdownState(synced)
        assertTrue(notifState.cityLabel.contains("Grande Mosquée de Paris"))

        // Widgets use synced mosque label
        val widgetSnap = WidgetStyleHelper.resolvePrayerSnapshot(synced)
        assertTrue(widgetSnap.locationLabel.contains("Grande Mosquée de Paris"))

        // Monthly PDF/text metadata reflects synced mosque and honest iqamah note
        val city = CityPreset(
            id = "custom",
            nameAr = loc.cityNameAr,
            nameLatin = loc.cityNameLatin,
            country = loc.countryNameLatin,
            latitude = loc.latitude,
            longitude = loc.longitude,
            timeZoneId = loc.timeZoneId,
            defaultMethodId = synced.calculationMethodId,
        )
        val meta = MonthlyPrayerExporter.buildMonthlyMeta(synced, city, "Mai", "Dhul Hijjah", false)
        assertTrue(meta.cityLabel.contains("Grande Mosquée de Paris"))
        assertTrue(meta.offlineNote.contains("iqamah"))

        // Disabling auto-sync reverts cleanly back to selected city
        val disabled = synced.copy(autoSyncNearestMosque = false)
        assertFalse(disabled.isNearestMosqueSynced())
        val fallbackLoc = WorldRegionsCatalog.resolveActiveLocation(disabled)
        assertFalse(fallbackLoc.isNearestMosqueSynced)
        assertEquals("Makkah", fallbackLoc.cityNameLatin)
    }
}
