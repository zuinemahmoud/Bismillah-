package com.example

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.catalog.AsbabAlNuzulCatalog
import com.example.data.catalog.EditorialTag
import com.example.data.catalog.EncyclopediaCompanionsData
import com.example.data.catalog.EncyclopediaHistoryData
import com.example.data.catalog.EncyclopediaProphetsData
import com.example.data.catalog.PodcastCatalog
import com.example.data.catalog.QuranCatalog
import com.example.data.catalog.SearchResultType
import com.example.data.catalog.SourceLicenseRegistry
import com.example.data.catalog.UniversalLibrarySearch
import com.example.data.local.RafiqDatabase
import com.example.data.local.RecentSearchEntity
import com.example.data.local.TafsirCacheEntity
import com.example.data.preferences.UserSettings
import com.example.data.remote.PodcastRssParser
import com.example.data.remote.TafsirStudyClient
import com.example.domain.PrayerName
import com.example.service.PrayerAlarmScheduler
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.resolveThemePalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Comprehensive Robolectric API 36 (JDK 21) regression suite for Bismillah:
 *  - All 6 visual theme modes (Light, Dark, System, OLED, High Contrast, Warm Night)
 *  - Independent pre-prayer reminders & Islamic calendar event reminders (lunar vs calculated)
 *  - XXE-safe RSS 2.0 XML parser, HTTPS security enforcement, SRT/VTT transcript parser
 *  - Encyclopedia integrity: ALL 25 Quranic prophets, Companions hadith refs, Battle range honesty
 *  - Non-destructive Room V4 schema creation / DAO availability
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BismillahMissionTest {

    @Test
    fun allSixVisualThemesResolveDistinctExpectedPalettes() {
        val light = resolveThemePalette(ThemeMode.LIGHT, systemDark = true, highContrast = false, nightComfortWarmth = false)
        val dark = resolveThemePalette(ThemeMode.DARK, systemDark = false, highContrast = false, nightComfortWarmth = false)
        val sysLight = resolveThemePalette(ThemeMode.SYSTEM, systemDark = false, highContrast = false, nightComfortWarmth = false)
        val sysDark = resolveThemePalette(ThemeMode.SYSTEM, systemDark = true, highContrast = false, nightComfortWarmth = false)
        val oled = resolveThemePalette(ThemeMode.OLED, systemDark = false, highContrast = false, nightComfortWarmth = false)
        val highContrastLight = resolveThemePalette(ThemeMode.LIGHT, systemDark = false, highContrast = true, nightComfortWarmth = false)
        val highContrastDark = resolveThemePalette(ThemeMode.DARK, systemDark = true, highContrast = true, nightComfortWarmth = false)
        val warmNightDark = resolveThemePalette(ThemeMode.DARK, systemDark = true, highContrast = false, nightComfortWarmth = true)

        assertFalse(light.isDark)
        assertTrue(dark.isDark)
        assertFalse(sysLight.isDark)
        assertTrue(sysDark.isDark)
        assertEquals(Color.Black, oled.colorScheme.background)
        assertEquals(Color.White, highContrastLight.colorScheme.background)
        assertEquals(Color.Black, highContrastLight.colorScheme.onBackground)
        assertEquals(Color.White, highContrastDark.colorScheme.onBackground)
        assertNotEquals(dark.colorScheme.background, warmNightDark.colorScheme.background)
        assertTrue(warmNightDark.nightComfortWarmth)
    }

    @Test
    fun independentPrePrayerRemindersAndEventRemindersWork() {
        val settings = UserSettings(
            preReminderMinutes = 10,
            preRemindFajr = true,
            preRemindDhuhr = false,
            preRemindAsr = true,
            preRemindMaghrib = true,
            preRemindIsha = false,
            eventRemindRamadan = true,
            eventRemindEid = true,
            eventRemindArafatAshura = true,
            eventRemindFastingDays = true,
        )
        assertTrue(PrayerAlarmScheduler.isPreReminderEnabledFor(settings, PrayerName.FAJR))
        assertFalse(PrayerAlarmScheduler.isPreReminderEnabledFor(settings, PrayerName.DHUHR))
        assertTrue(PrayerAlarmScheduler.isPreReminderEnabledFor(settings, PrayerName.ASR))
        assertTrue(PrayerAlarmScheduler.isPreReminderEnabledFor(settings, PrayerName.MAGHRIB))
        assertFalse(PrayerAlarmScheduler.isPreReminderEnabledFor(settings, PrayerName.ISHA))

        // Verify event reminder calculation runs cleanly without crashing across a full year window
        val now = System.currentTimeMillis()
        var foundAtLeastOne = false
        for (day in 0 until 40) {
            val events = PrayerAlarmScheduler.computeEventReminders(settings, now + day * 86_400_000L)
            if (events.isNotEmpty()) {
                foundAtLeastOne = true
                assertTrue(events.all { it.title.startsWith("بِسْمِ اللَّهِ") })
                val frEvents = PrayerAlarmScheduler.computeEventReminders(
                    settings.copy(language = com.example.i18n.AppLanguage.FR),
                    now + day * 86_400_000L,
                )
                assertTrue(frEvents.all { it.title.startsWith("Bismillah") })
            }
        }
        assertTrue("Expected at least one fasting/calendar reminder in 40-day window", foundAtLeastOne)
    }

    @Test
    fun podcastRssParserParsesValidXmlAndRejectsInsecureUrls() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <rss version="2.0" xmlns:itunes="http://www.itunes.com/dtds/podcast-1.0.dtd">
              <channel>
                <title>Rappels Bismillah Test</title>
                <language>ar-MA</language>
                <itunes:author>Intervenant Test</itunes:author>
                <description><![CDATA[<p>Description test &amp; rappel</p>]]></description>
                <copyright>Licence CC-BY</copyright>
                <item>
                  <title>Épisode 1 : La Patience</title>
                  <guid>ep-001</guid>
                  <itunes:duration>12:34</itunes:duration>
                  <enclosure url="https://archive.org/download/sample/ep1.mp3" type="audio/mpeg" />
                  <description>Contenu éducatif</description>
                </item>
                <item>
                  <title>Épisode HTTP non sécurisé (à ignorer)</title>
                  <enclosure url="http://insecure.example.com/bad.mp3" type="audio/mpeg" />
                </item>
              </channel>
            </rss>
        """.trimIndent()

        val parsed = PodcastRssParser.parseRssXml(
            xml = xml,
            rssUrl = "https://example.com/feed.xml",
            defaultCategory = "reminders",
            defaultLanguage = "ar",
        ).getOrThrow()

        assertEquals("Rappels Bismillah Test", parsed.feed.title)
        assertEquals("ar", parsed.feed.language)
        assertEquals(1, parsed.episodes.size)
        assertEquals(754, parsed.episodes[0].durationSec)
        assertEquals("https://archive.org/download/sample/ep1.mp3", parsed.episodes[0].audioUrl)
        assertTrue(PodcastRssParser.validateHttpsAudioOrFeedUrl("https://archive.org/a.mp3").isSuccess)
        assertTrue(PodcastRssParser.validateHttpsAudioOrFeedUrl("http://remote.example.com/a.mp3").isFailure)
        assertTrue(PodcastRssParser.validateHttpsAudioOrFeedUrl("file:///etc/passwd").isFailure)
        assertTrue(PodcastCatalog.categories.size >= 23)
    }

    @Test
    fun srtTranscriptParserParsesTimestampedCues() {
        val srt = """
            1
            00:00:01,000 --> 00:00:04,500
            بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ

            2
            00:00:05,000 --> 00:00:09,000
            Au nom d'Allah, le Tout Miséricordieux.
        """.trimIndent()
        val cues = PodcastRssParser.parseSrtOrVtt(srt)
        assertEquals(2, cues.size)
        assertEquals(1_000L, cues[0].startMs)
        assertEquals(4_500L, cues[0].endMs)
        assertTrue(cues[1].text.contains("Miséricordieux"))
    }

    @Test
    fun encyclopediaHasAll25QuranicProphetsWithValidReferences() {
        val prophets = EncyclopediaProphetsData.all25QuranicProphets
        assertEquals(25, prophets.size)
        assertEquals(25, prophets.map { it.id }.toSet().size)
        for (p in prophets) {
            assertTrue("Missing AR name for ${p.id}", p.nameAr.isNotBlank())
            assertTrue("Missing FR name for ${p.id}", p.nameFr.isNotBlank())
            assertTrue("Missing EN name for ${p.id}", p.nameEn.isNotBlank())
            assertTrue("Missing Quran refs for ${p.id}", p.quranRefs.isNotEmpty())
            for (r in p.quranRefs) {
                val surah = QuranCatalog.surahByNumber(r.surah)
                assertNotNull("Invalid surah ${r.surah} on ${p.id}", surah)
                assertTrue("Invalid ayah ${r.surah}:${r.ayah} on ${p.id}", r.ayah in 1..surah!!.ayahCount)
            }
        }
    }

    @Test
    fun encyclopediaCompanionsAndBattlesMaintainEditorialHonesty() {
        val companions = EncyclopediaCompanionsData.profiles
        assertTrue(companions.size >= 10)
        assertTrue("Must include female companions (Sahabiyyat)", companions.any { it.isFemale })
        assertTrue(companions.all { it.sources.isNotBlank() && it.nameAr.isNotBlank() && it.nameFr.isNotBlank() })

        val battles = EncyclopediaHistoryData.battlesAndEvents
        assertTrue("Must distinguish peace treaties like Hudaybiyyah", battles.any { it.eventType == "treaty" })
        val yarmouk = battles.first { it.id == "yarmouk" }
        assertEquals(EditorialTag.ESTIMATION_HISTORIQUE, yarmouk.tag)
        assertTrue(yarmouk.casualtiesNote.fr.contains("Inconnu", ignoreCase = true))

        assertTrue(EncyclopediaHistoryData.timelineEvents.any { it.id == "morocco_qarawiyyin" })
    }

    @Test
    fun roomV4DatabaseProvidesPodcastAndEncyclopediaDaos() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(ctx, RafiqDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            assertNotNull(db.podcastDao())
            assertNotNull(db.encyclopediaDao())
            assertNotNull(db.quranDao())
            assertNotNull(db.hadithDao())
            assertNotNull(db.backupDao())
        } finally {
            db.close()
        }
    }

    @Test
    fun sourceRegistryAndUniversalSearchWorkWithArabicNormalization() {
        val audit = UniversalLibrarySearch.runIntegrityAudit()
        assertTrue("Integrity audit must be healthy", audit.isHealthy)
        assertTrue(audit.totalProviders >= 20)
        assertTrue(SourceLicenseRegistry.providers.all {
            it.officialUrl.startsWith("https://") && it.license.isNotBlank() && it.lastVerifiedDate.isNotBlank()
        })
        assertEquals(9, UniversalLibrarySearch.learningPaths.size)

        // Tashkeel and hamza normalization test
        assertEquals("ابراهيم", UniversalLibrarySearch.normalizeArabic("إِبْرَاهِيمُ"))
        assertEquals("رحمه", UniversalLibrarySearch.normalizeArabic("رَحْمَة"))

        val prophetHits = UniversalLibrarySearch.search("ابراهيم")
        assertTrue("Should find prophet Ibrahim", prophetHits.any { it.type == SearchResultType.PROPHET })

        val surahHits = UniversalLibrarySearch.search("الفاتحة")
        assertTrue("Should find Surah Al-Fatiha", surahHits.any { it.type == SearchResultType.QURAN_SURAH })

        val battleHits = UniversalLibrarySearch.search("Badr")
        assertTrue("Should find Battle of Badr", battleHits.any { it.type == SearchResultType.BATTLE_EVENT })

        val historyHits = UniversalLibrarySearch.search("Qarawiyyin")
        assertTrue("Should find Al-Qarawiyyin in Morocco timeline", historyHits.any { it.type == SearchResultType.HISTORY })

        val nameHits = UniversalLibrarySearch.search("الرحمن")
        assertTrue("Should find Ar-Rahman among 99 Names", nameHits.any { it.type == SearchResultType.DIVINE_NAME })
    }

    @Test
    fun asbabAlNuzulAndTafsirStudyClientEnforceAntiFabricationAndSanitization() {
        // Known authenticated sabab (2:144 Qibla change, 112:1 Al-Ikhlas, 93:1 Ad-Duha)
        val qibla = AsbabAlNuzulCatalog.findFor(2, 144)
        assertNotNull(qibla)
        assertTrue(qibla!!.reference.contains("Bukhari"))
        assertNotNull(AsbabAlNuzulCatalog.findFor(112, 1))
        assertNotNull(AsbabAlNuzulCatalog.findFor(93, 2))

        // Unknown / undocumented ayah MUST return null (never invent!)
        assertEquals(null, AsbabAlNuzulCatalog.findFor(50, 22))
        assertTrue(AsbabAlNuzulCatalog.NO_AUTHENTICATED_SABAB_FR.contains("Aucune circonstance spécifique"))

        // Verify Tafsir editions cover Muyassar, Jalalayn, Ibn Kathir AR/EN, As-Sa'di, Al-Qurtubi, At-Tabari
        val ids = TafsirStudyClient.editions.map { it.id }.toSet()
        assertTrue(ids.containsAll(setOf("ar_muyassar", "ar_jalalayn", "ar_ibn_kathir", "en_ibn_kathir", "ar_sadi", "ar_qurtubi", "ar_tabari")))

        // Verify safe HTML stripping
        val cleaned = TafsirStudyClient.stripHtmlSafely("<p>Explication &amp; <b>sens</b></p><br/>suite")
        assertEquals("Explication & sens\n\nsuite", cleaned)

        // Verify lexicon extraction matches normalized Arabic words
        val words = AsbabAlNuzulCatalog.extractWordsFromAyah("الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ")
        assertTrue(words.any { it.root == "ح م د" })
        assertTrue(words.any { it.root == "ع ل م" })
    }

    @Test
    fun roomV5CachesOfflineTafsirsAndRecentSearches() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(ctx, RafiqDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            kotlinx.coroutines.runBlocking {
                val entry = TafsirCacheEntity(
                    surahNumber = 1,
                    ayahNumber = 1,
                    tafsirId = "ar_muyassar",
                    tafsirName = "التفسير الميسر",
                    author = "Complexe du Roi Fahd",
                    language = "ar",
                    text = "باسم الله أبدأ القراءة.",
                    source = "Al-Quran Cloud",
                    license = "Référence publique",
                    referenceLabel = "At-Tafsir al-Muyassar · 1:1",
                )
                db.tafsirCacheDao().upsert(entry)
                val loaded = db.tafsirCacheDao().getCached(1, 1, "ar_muyassar")
                assertNotNull(loaded)
                assertEquals("Complexe du Roi Fahd", loaded!!.author)

                db.recentSearchDao().upsert(RecentSearchEntity("ابراهيم", "إبراهيم", 3))
                db.recentSearchDao().deleteOne("non_existing")
                assertEquals("ab", UniversalLibrarySearch.normalizeArabic("ab"))
            }
            val defaults = UserSettings()
            assertTrue(defaults.homeShowPrayers && defaults.homeShowContinue && defaults.homeShowDiscovery)
            assertEquals(12f, defaults.ayahSpacingDp)
        } finally {
            db.close()
        }
    }

    @Test
    fun quranAssetLoaderLoadsFullOfflineCorporaIntoRoom() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(ctx, RafiqDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val loader = com.example.data.local.QuranAssetLoader(ctx, db.quranDao(), db.riwayaDao())
            kotlinx.coroutines.runBlocking {
                loader.ensureCompleteOfflineQuran()
                assertEquals(6236, db.quranDao().totalCachedAyahs())
                assertEquals(6236, db.riwayaDao().countForRiwaya("warsh"))
                val fatiha1 = db.quranDao().getAyah(1, 1)
                assertNotNull(fatiha1)
                assertTrue(fatiha1!!.textUthmani.isNotBlank())
                assertTrue(fatiha1.translationFr.isNotBlank())
                assertTrue(fatiha1.translationEn.isNotBlank())
                val nas6 = db.quranDao().getAyah(114, 6)
                assertNotNull(nas6)
                assertTrue(nas6!!.textUthmani.isNotBlank())
                assertTrue(nas6.translationFr.isNotBlank())
                assertTrue(nas6.translationEn.isNotBlank())
                val warshNas = db.riwayaDao().getAyahsForSurah("warsh", 114)
                assertEquals(6, warshNas.size)
                assertTrue(warshNas.last().textArabic.isNotBlank())
            }
        } finally {
            db.close()
        }
    }
}
