package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.backup.BackupManager
import com.example.data.catalog.EncyclopediaHistoryData
import com.example.data.catalog.FiqhSchoolCatalog
import com.example.data.catalog.SearchResultType
import com.example.data.catalog.SourceCoverageStatus
import com.example.data.catalog.UniversalLibrarySearch
import com.example.data.catalog.WorldHeritageCatalog
import com.example.data.local.RafiqDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Lot3HeritageAndFiqhTest {

    private val latinRegex = Regex("[A-Za-z]")

    @Test
    fun worldHeritageCoversAll20RegionsWithEqualStructuredSchemaAndSourceTransparency() {
        val expectedIds = setOf(
            "arabian_peninsula", "levant", "iraq", "egypt", "sudan",
            "maghreb", "west_africa", "east_africa", "southern_africa", "turkey",
            "balkans", "caucasus", "iran", "central_asia", "south_asia",
            "southeast_asia", "china", "europe", "americas", "oceania",
        )
        assertEquals(20, WorldHeritageCatalog.regions.size)
        assertEquals(expectedIds, WorldHeritageCatalog.regions.map { it.id }.toSet())

        WorldHeritageCatalog.regions.forEach { r ->
            AppLanguage.entries.forEach { lang ->
                assertTrue("Blank name for ${r.id} in $lang", r.name.get(lang).isNotBlank())
                assertTrue("Blank anchor for ${r.id} in $lang", r.historicalAnchor.get(lang).isNotBlank())
                assertTrue("Blank centers for ${r.id} in $lang", r.scholarlyCenters.get(lang).isNotBlank())
                assertTrue("Blank scholars for ${r.id} in $lang", r.notableScholarsAndWorks.get(lang).isNotBlank())
                assertTrue("Blank architecture for ${r.id} in $lang", r.manuscriptAndArchitecture.get(lang).isNotBlank())
                assertTrue("Blank sources for ${r.id} in $lang", r.sources.get(lang).isNotBlank())
                assertTrue("Blank sourceGapNote for ${r.id} in $lang", r.sourceGapNote.get(lang).isNotBlank())
            }
        }

        // Honest partial-source disclosure must exist where historical archives are fragmented
        assertTrue(
            "Expected PARTIAL_SOURCES flag for fragmented regional archives",
            WorldHeritageCatalog.regions.any { it.sourceCoverageStatus == SourceCoverageStatus.PARTIAL_SOURCES }
        )
        assertTrue(
            "Expected DOCUMENTED flag for richly catalogued regions",
            WorldHeritageCatalog.regions.any { it.sourceCoverageStatus == SourceCoverageStatus.DOCUMENTED }
        )
    }

    @Test
    fun all4SunniFiqhSchoolsAndComparativeTopicsAreDocumented() {
        val expectedSchools = setOf(
            "hanafi", "maliki", "shafii", "hanbali"
        )
        assertEquals(4, FiqhSchoolCatalog.schools.size)
        assertEquals(expectedSchools, FiqhSchoolCatalog.schools.map { it.id }.toSet())
        assertTrue(FiqhSchoolCatalog.byId("jafari") == null)
        assertTrue(FiqhSchoolCatalog.byId("ibadi") == null)
        assertTrue(FiqhSchoolCatalog.byId("zaydi") == null)

        FiqhSchoolCatalog.schools.forEach { s ->
            AppLanguage.entries.forEach { lang ->
                assertTrue("Blank school name ${s.id} in $lang", s.name.get(lang).isNotBlank())
                assertTrue("Blank eponym ${s.id} in $lang", s.eponymAndEra.get(lang).isNotBlank())
                assertTrue("Blank usul ${s.id} in $lang", s.usulMethodology.get(lang).isNotBlank())
                assertTrue("Blank spread ${s.id} in $lang", s.historicalSpread.get(lang).isNotBlank())
                assertTrue("Blank primarySources ${s.id} in $lang", s.primarySources.get(lang).isNotBlank())
            }
        }

        assertTrue(FiqhSchoolCatalog.comparativeTopics.size >= 5)
        FiqhSchoolCatalog.comparativeTopics.forEach { topic ->
            val coveredSchools = topic.positions.map { it.schoolId }.toSet()
            assertEquals("Topic ${topic.id} must cover all 4 Sunni schools equally", expectedSchools, coveredSchools)
            topic.positions.forEach { pos ->
                AppLanguage.entries.forEach { lang ->
                    assertTrue(pos.summary.get(lang).isNotBlank())
                    assertTrue(pos.sourceRef.get(lang).isNotBlank())
                }
            }
        }
    }

    @Test
    fun arabicStringsInHeritageFiqhAndHistoryContainZeroLatinLetters() {
        WorldHeritageCatalog.continentFilters.forEach { (_, text) ->
            assertFalse("Continent filter AR leaked Latin: ${text.ar}", latinRegex.containsMatchIn(text.ar))
        }
        SourceCoverageStatus.entries.forEach { st ->
            assertFalse("SourceCoverageStatus AR leaked Latin", latinRegex.containsMatchIn(st.label(AppLanguage.AR)))
        }
        WorldHeritageCatalog.regions.forEach { r ->
            listOf(
                r.name.ar,
                r.historicalAnchor.ar,
                r.scholarlyCenters.ar,
                r.notableScholarsAndWorks.ar,
                r.manuscriptAndArchitecture.ar,
                r.sources.ar,
                r.sourceGapNote.ar,
            ).forEach { ar ->
                assertFalse("WorldHeritage ${r.id} AR leaked Latin: $ar", latinRegex.containsMatchIn(ar))
            }
        }

        assertFalse(latinRegex.containsMatchIn(FiqhSchoolCatalog.unspecifiedLabel.ar))
        assertFalse(latinRegex.containsMatchIn(FiqhSchoolCatalog.educationalDisclaimer.ar))
        FiqhSchoolCatalog.schools.forEach { s ->
            listOf(s.name.ar, s.eponymAndEra.ar, s.usulMethodology.ar, s.historicalSpread.ar, s.primarySources.ar)
                .forEach { ar ->
                    assertFalse("FiqhSchool ${s.id} AR leaked Latin: $ar", latinRegex.containsMatchIn(ar))
                }
        }
        FiqhSchoolCatalog.comparativeTopics.forEach { t ->
            assertFalse(latinRegex.containsMatchIn(t.title.ar))
            assertFalse(latinRegex.containsMatchIn(t.sharedFoundation.ar))
            assertFalse(latinRegex.containsMatchIn(t.scholarlyNote.ar))
            t.positions.forEach { p ->
                assertFalse("Position ${t.id}/${p.schoolId} summary AR leaked Latin: ${p.summary.ar}", latinRegex.containsMatchIn(p.summary.ar))
                assertFalse("Position ${t.id}/${p.schoolId} sourceRef AR leaked Latin: ${p.sourceRef.ar}", latinRegex.containsMatchIn(p.sourceRef.ar))
            }
        }

        EncyclopediaHistoryData.periodLabels.forEach { (_, t) ->
            assertFalse("Period label AR leaked Latin: ${t.ar}", latinRegex.containsMatchIn(t.ar))
        }
        EncyclopediaHistoryData.timelineEvents.forEach { ev ->
            assertFalse("Timeline ${ev.id} title AR leaked Latin: ${ev.title.ar}", latinRegex.containsMatchIn(ev.title.ar))
            assertFalse("Timeline ${ev.id} summary AR leaked Latin: ${ev.summary.ar}", latinRegex.containsMatchIn(ev.summary.ar))
            assertFalse("Timeline ${ev.id} impact AR leaked Latin: ${ev.contextAndImpact.ar}", latinRegex.containsMatchIn(ev.contextAndImpact.ar))
        }
    }

    @Test
    fun selectedMadhhabIsNeutralByDefaultAndRoundTripsInDataStoreAndBackup() = runBlocking {
        val defaults = UserSettings()
        assertEquals(FiqhSchoolCatalog.DEFAULT_MADHHAB_ID, defaults.selectedMadhhabId)
        assertEquals("unspecified", defaults.selectedMadhhabId)

        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val prefs = UserPreferencesRepository(ctx)
        prefs.setSelectedMadhhab("maliki")
        assertEquals("maliki", prefs.settingsFlow.first().selectedMadhhabId)

        prefs.setSelectedMadhhab("shafii")
        assertEquals("shafii", prefs.settingsFlow.first().selectedMadhhabId)

        // Legacy non-Sunni or invalid madhhabs fall back safely to neutral unspecified
        listOf("jafari", "ibadi", "zaydi", "nonexistent_school").forEach { removed ->
            prefs.setSelectedMadhhab(removed)
            assertEquals("unspecified", prefs.settingsFlow.first().selectedMadhhabId)
        }

        // BackupManager payload serialization + restore round-trip
        val payload = BackupManager.serializePayload(
            settings = UserSettings(selectedMadhhabId = "hanbali"),
            bookmarks = emptyList(),
            notes = emptyList(),
            collections = emptyList(),
            collectionItems = emptyList(),
            history = emptyList(),
            memorization = emptyList(),
            libraryBookmarks = emptyList(),
            libraryProgress = emptyList(),
            mediaRefs = emptyList(),
        )
        val db = Room.inMemoryDatabaseBuilder(ctx, RafiqDatabase::class.java).allowMainThreadQueries().build()
        try {
            val prefsObj = payload.getJSONObject("preferences")
            assertEquals("hanbali", prefsObj.getString("selectedMadhhabId"))
            prefs.restoreBackupPreferences(prefsObj)
            assertEquals("hanbali", prefs.settingsFlow.first().selectedMadhhabId)
        } finally {
            db.close()
        }
    }

    @Test
    fun universalSearchFindsGlobalHeritageRegionsAnd4SunniSchoolsWithPureArabicMode() {
        assertEquals(12, SearchResultType.entries.size)

        val samarkand = UniversalLibrarySearch.search("Samarcande", limit = 30, lang = AppLanguage.FR)
        assertTrue(samarkand.any { it.id == "heritage_central_asia" && it.type == SearchResultType.HISTORY })

        val timbuktu = UniversalLibrarySearch.search("Tombouctou", limit = 30, lang = AppLanguage.FR)
        assertTrue(timbuktu.any { it.id == "heritage_west_africa" && it.type == SearchResultType.HISTORY })

        val sarajevo = UniversalLibrarySearch.search("Sarajevo", limit = 30, lang = AppLanguage.EN)
        assertTrue(sarajevo.any { it.id == "heritage_balkans" && it.type == SearchResultType.HISTORY })

        val malikiHits = UniversalLibrarySearch.search("المالكي", limit = 30, lang = AppLanguage.AR, useArabicIndic = true)
        assertTrue(malikiHits.any { it.id == "madhhab_maliki" && it.type == SearchResultType.LEARNING_PATH })
        malikiHits.forEach { hit ->
            assertFalse("Arabic search leaked Latin in titleAr: ${hit.titleAr}", latinRegex.containsMatchIn(hit.titleAr))
            assertFalse("Arabic search leaked Latin in subtitle: ${hit.subtitle}", latinRegex.containsMatchIn(hit.subtitle))
            assertFalse("Arabic search leaked Latin in reference: ${hit.reference}", latinRegex.containsMatchIn(hit.reference))
        }
        assertFalse(UniversalLibrarySearch.search("الإباضي", limit = 30, lang = AppLanguage.AR).any { it.id == "madhhab_ibadi" })

        // Generalized encyclopedia timeline retains Qarawiyyin and removes single-country filter bias
        assertFalse(EncyclopediaHistoryData.periodLabels.any { it.first == "morocco_maghreb" })
        assertTrue(EncyclopediaHistoryData.timelineEvents.any { it.id == "morocco_qarawiyyin" })
        assertTrue(EncyclopediaHistoryData.timelineEvents.any { it.id == "cairo_azhar_milestone" })
        assertTrue(EncyclopediaHistoryData.timelineEvents.any { it.id == "timbuktu_sahel_milestone" })
        assertTrue(EncyclopediaHistoryData.timelineEvents.any { it.id == "anatolia_asia_milestone" })
    }
}
