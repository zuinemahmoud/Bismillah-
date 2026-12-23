package com.example

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.backup.BackupManager
import com.example.data.catalog.SourceLicenseRegistry
import com.example.data.local.QuranAssetLoader
import com.example.data.local.RafiqDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.domain.AsrJuristic
import com.example.domain.PrayerMethod
import com.example.domain.PrayerTimeCalculator
import com.example.ui.screens.maskAyahForHifz
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ThemePalette
import com.example.ui.theme.resolveThemePalette
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.security.MessageDigest
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.pow

/**
 * Global audit regression suite covering:
 *  - Soft ThemePalettes (Vert/Orange/Bleu/Marron doux) × Light/Dark/OLED/HighContrast/WarmNight + WCAG AA contrast
 *  - DataStore persistence of themePalette, mushafModeEnabled, and asrJuristic
 *  - Authentic 604-page Hafs Madani Mushaf coverage, Juz/Hizb lookup, cross-riwaya separation, and Hifz masking
 *  - Prayer DST transition accuracy (no 1-hour shift) & Standard vs Hanafi Asr ordering
 *  - BackupManager round-trip preserving new theme/Mushaf/Asr settings, tamper rejection, and secret exclusion
 *  - Bundled Quran corpus GZIP integrity, pinned SHA-256 checksums, and honest SourceLicenseRegistry metadata
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GlobalAuditAndMissionTest {

    private fun relativeLuminance(c: Color): Double {
        fun ch(v: Float): Double {
            val d = v.toDouble()
            return if (d <= 0.03928) d / 12.92 else ((d + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * ch(c.red) + 0.7152 * ch(c.green) + 0.0722 * ch(c.blue)
    }

    private fun contrastRatio(fg: Color, bg: Color): Double {
        val l1 = relativeLuminance(fg)
        val l2 = relativeLuminance(bg)
        val hi = maxOf(l1, l2)
        val lo = minOf(l1, l2)
        return (hi + 0.05) / (lo + 0.05)
    }

    @Test
    fun allFourSoftPalettesMeetWcagAaAndStayDistinct() {
        val seenLightPrimary = mutableSetOf<Color>()
        val seenDarkPrimary = mutableSetOf<Color>()

        for (palette in ThemePalette.entries) {
            val light = resolveThemePalette(ThemeMode.LIGHT, systemDark = false, highContrast = false, nightComfortWarmth = false, palette = palette)
            val dark = resolveThemePalette(ThemeMode.DARK, systemDark = true, highContrast = false, nightComfortWarmth = false, palette = palette)
            val oled = resolveThemePalette(ThemeMode.OLED, systemDark = false, highContrast = false, nightComfortWarmth = false, palette = palette)
            val hcLight = resolveThemePalette(ThemeMode.LIGHT, systemDark = false, highContrast = true, nightComfortWarmth = false, palette = palette)
            val hcDark = resolveThemePalette(ThemeMode.DARK, systemDark = true, highContrast = true, nightComfortWarmth = false, palette = palette)
            val warmDark = resolveThemePalette(ThemeMode.DARK, systemDark = true, highContrast = false, nightComfortWarmth = true, palette = palette)

            assertEquals(palette, light.palette)
            assertEquals(palette, dark.palette)
            assertEquals(Color.Black, oled.colorScheme.background)
            assertTrue(hcLight.highContrast && hcDark.highContrast)
            assertTrue(warmDark.nightComfortWarmth)
            assertNotEquals(dark.colorScheme.background, warmDark.colorScheme.background)

            assertTrue("${palette.key} light primary duplicated", seenLightPrimary.add(light.colorScheme.primary))
            assertTrue("${palette.key} dark primary duplicated", seenDarkPrimary.add(dark.colorScheme.primary))

            listOf("light" to light.colorScheme, "dark" to dark.colorScheme, "oled" to oled.colorScheme).forEach { (label, cs) ->
                val bgRatio = contrastRatio(cs.onBackground, cs.background)
                val surfRatio = contrastRatio(cs.onSurface, cs.surface)
                val priRatio = contrastRatio(cs.onPrimary, cs.primary)
                val priContRatio = contrastRatio(cs.onPrimaryContainer, cs.primaryContainer)
                assertTrue("${palette.key}/$label onBackground/background=$bgRatio < 4.5", bgRatio >= 4.5)
                assertTrue("${palette.key}/$label onSurface/surface=$surfRatio < 4.5", surfRatio >= 4.5)
                assertTrue("${palette.key}/$label onPrimary/primary=$priRatio < 4.5", priRatio >= 4.5)
                assertTrue("${palette.key}/$label onPrimaryContainer/primaryContainer=$priContRatio < 4.5", priContRatio >= 4.5)
            }
        }
    }

    @Test
    fun mushaf604PagesCoverAll6236AyahsWithNoGapsAndKeepWarshSeparate() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(ctx, RafiqDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val loader = QuranAssetLoader(ctx, db.quranDao(), db.riwayaDao())
            runBlocking {
                loader.ensureCompleteOfflineQuran()

                val allPages = HashSet<Int>(604)
                var totalCount = 0
                for (p in 1..604) {
                    val rows = db.quranDao().getAyahsForPage(p)
                    assertTrue("Page $p must not be empty", rows.isNotEmpty())
                    allPages.add(p)
                    totalCount += rows.size
                }
                assertEquals(604, allPages.size)
                assertEquals(6236, totalCount)

                val page1 = db.quranDao().getAyahsForPage(1)
                assertEquals(1, page1.first().surahNumber)
                assertEquals(1, page1.first().ayahNumber)
                assertEquals(7, page1.last().ayahNumber)

                val page604 = db.quranDao().getAyahsForPage(604)
                assertEquals(114, page604.last().surahNumber)
                assertEquals(6, page604.last().ayahNumber)

                assertEquals(1, db.quranDao().getPageForAyah(1, 1))
                assertEquals(604, db.quranDao().getPageForAyah(114, 6))
                assertEquals(1, db.quranDao().getFirstPageForJuz(1))
                assertEquals(582, db.quranDao().getFirstPageForJuz(30))
                assertEquals(1, db.quranDao().getFirstPageForHizb(1))

                // Verify Hafs and Warsh rows are stored independently and differ in orthography/riwaya text
                val hafsBaqara = db.quranDao().getAyah(2, 10)!!.textUthmani
                val warshBaqara = db.riwayaDao().getAyahsForSurah("warsh", 2).first { it.ayahNumber == 10 }.textArabic
                assertTrue(hafsBaqara.isNotBlank() && warshBaqara.isNotBlank())
                assertNotEquals("Hafs and Warsh must remain distinct texts", hafsBaqara, warshBaqara)
            }
        } finally {
            db.close()
        }
    }

    @Test
    fun hifzMaskingSupportsThreeProgressiveLevels() {
        val ayah = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ"
        assertEquals(ayah, maskAyahForHifz(ayah, 0))
        val level1 = maskAyahForHifz(ayah, 1)
        assertTrue(level1.startsWith("الْحَمْدُ لِلَّهِ"))
        assertTrue(level1.contains("•••"))
        assertFalse(level1.contains("الْعَالَمِينَ"))
        assertEquals("••••••", maskAyahForHifz(ayah, 2))
        assertEquals("••••", maskAyahForHifz("طه", 1))
    }

    @Test
    fun prayerTimesHandleDstTransitionsAndHanafiAsrWithoutHourShift() {
        val parisTzId = "Europe/Paris"
        val parisTz = TimeZone.getTimeZone(parisTzId)
        fun dayCal(year: Int, monthZeroBased: Int, day: Int): Calendar {
            return Calendar.getInstance(parisTz).apply {
                set(year, monthZeroBased, day, 12, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }
        fun localMinuteOfDay(ms: Long): Int {
            val c = Calendar.getInstance(parisTz).apply { timeInMillis = ms }
            return c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)
        }

        // Standard vs Hanafi Asr ordering in Paris
        val normalDay = dayCal(2026, Calendar.MAY, 15)
        val standard = PrayerTimeCalculator.calculate(
            latitude = 48.8566, longitude = 2.3522, timeZoneId = parisTzId,
            method = PrayerMethod.MWL, dateCalendar = normalDay, asrJuristic = AsrJuristic.STANDARD,
        )
        val hanafi = PrayerTimeCalculator.calculate(
            latitude = 48.8566, longitude = 2.3522, timeZoneId = parisTzId,
            method = PrayerMethod.MWL, dateCalendar = normalDay, asrJuristic = AsrJuristic.HANAFI,
        )
        assertTrue("Hanafi Asr must be later than Standard Asr", hanafi.asrMillis > standard.asrMillis)

        // Spring DST jump (Europe/Paris: 29 March 2026, 02:00 -> 03:00 CEST)
        val beforeSpring = PrayerTimeCalculator.calculate(
            latitude = 48.8566, longitude = 2.3522, timeZoneId = parisTzId,
            method = PrayerMethod.MWL, dateCalendar = dayCal(2026, Calendar.MARCH, 28),
        )
        val onSpring = PrayerTimeCalculator.calculate(
            latitude = 48.8566, longitude = 2.3522, timeZoneId = parisTzId,
            method = PrayerMethod.MWL, dateCalendar = dayCal(2026, Calendar.MARCH, 29),
        )
        // Expect ~+60 min civil time shift (+1..+3 min solar drift), NOT +120 min double-DST bug!
        val springDelta = localMinuteOfDay(onSpring.maghribMillis) - localMinuteOfDay(beforeSpring.maghribMillis)
        assertTrue("Spring DST Maghrib shift out of range: $springDelta min", springDelta in 55..68)

        // Autumn DST fallback (Europe/Paris: 25 October 2026, 03:00 -> 02:00 CET)
        val beforeFall = PrayerTimeCalculator.calculate(
            latitude = 48.8566, longitude = 2.3522, timeZoneId = parisTzId,
            method = PrayerMethod.MWL, dateCalendar = dayCal(2026, Calendar.OCTOBER, 24),
        )
        val onFall = PrayerTimeCalculator.calculate(
            latitude = 48.8566, longitude = 2.3522, timeZoneId = parisTzId,
            method = PrayerMethod.MWL, dateCalendar = dayCal(2026, Calendar.OCTOBER, 25),
        )
        val solarDeltaSec = abs((onFall.dhuhrMillis - beforeFall.dhuhrMillis) - 86_400_000L) / 1000L
        assertTrue("Autumn DST solar noon drifted too far: ${solarDeltaSec}s", solarDeltaSec < 120)
    }

    @Test
    fun backupRoundTripPreservesNewPreferencesRejectsTamperingAndExcludesSecrets() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(ctx, RafiqDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val prefs = UserPreferencesRepository(ctx)
            val manager = BackupManager(ctx, db, db.backupDao(), db.userDataDao(), db.libraryDao(), prefs)
            runBlocking {
                prefs.setThemePalette(ThemePalette.SOFT_BROWN)
                prefs.setMushafModeEnabled(true)
                prefs.setAsrJuristic("HANAFI")
                prefs.setNightComfort(true)

                val envelope = manager.buildBackupEnvelope(includeMediaRefs = false)
                assertTrue(envelope.fullJson.contains("\"containsApiKeys\":false"))
                assertFalse(envelope.fullJson.contains("sk-"))
                assertFalse(envelope.fullJson.contains("AIza"))
                assertTrue(envelope.fullJson.contains("soft_brown"))
                assertTrue(envelope.fullJson.contains("HANAFI"))

                // Mutate preferences, then restore and confirm round-trip
                prefs.setThemePalette(ThemePalette.SAGE_GREEN)
                prefs.setMushafModeEnabled(false)
                prefs.setAsrJuristic("STANDARD")

                val restored = manager.restoreFromJson(envelope.fullJson)
                assertTrue("Restore should succeed: ${restored.exceptionOrNull()}", restored.isSuccess)

                val after = prefs.settingsFlow.first()
                assertEquals(ThemePalette.SOFT_BROWN, after.themePalette)
                assertTrue(after.mushafModeEnabled)
                assertEquals("HANAFI", after.asrJuristic)
                assertTrue(after.nightComfortWarmth)

                // Tampered payload MUST fail SHA-256 verification
                val tampered = envelope.fullJson.replace("soft_brown", "soft_blue")
                assertTrue(manager.restoreFromJson(tampered).isFailure)
            }
        } finally {
            db.close()
        }
    }

    @Test
    fun bundledQuranCorporaMatchPinnedSha256AndLicenseRegistryIsHonest() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val pinned = mapOf(
            "quran_hafs.json.gz" to "f9f30ad7da8b74adccc99b5a28b942880749110faa3aaf3cb30ad6aec1da4132",
            "quran_warsh.json.gz" to "873b423e40c1a52b2ef258a27e1e5b563350b51904fb32aff97e518290fff095",
            "quran_fr_hamidullah.json.gz" to "eb4c9b356d98203ed2748dbf211a6498cfad7031579c676335b93e1f3f578e6e",
            "quran_en_sahih.json.gz" to "60ea398a4099d63975f2e85363ac622672e4a2c528f15b53b05cc9d5271047bc",
        )
        for ((assetName, expectedSha) in pinned) {
            val sourceFile = java.io.File("src/main/assets/$assetName")
            assertTrue("Source asset missing: ${sourceFile.path}", sourceFile.isFile)
            val rawBytes = sourceFile.readBytes()
            assertEquals("GZIP magic mismatch for $assetName", 0x1f.toByte(), rawBytes[0])
            assertEquals("GZIP magic mismatch for $assetName", 0x8b.toByte(), rawBytes[1])
            val digest = MessageDigest.getInstance("SHA-256").digest(rawBytes)
                .joinToString("") { "%02x".format(it) }
            assertEquals("SHA-256 mismatch for $assetName", expectedSha, digest)

            // Verify packaged asset is readable (AAPT2 strips .gz and decompresses transparently in APK/tests)
            val strippedName = assetName.removeSuffix(".gz")
            val packagedStream = runCatching { ctx.assets.open(strippedName) }
                .getOrElse { ctx.assets.open(assetName) }
            packagedStream.use { inp ->
                assertTrue("Packaged asset empty: $assetName", inp.readBytes().isNotEmpty())
            }
        }

        val warsh = SourceLicenseRegistry.providers.first { it.id == "fawazahmed0_quran" }
        assertTrue(warsh.technicalNotes.contains("93e6f64925ae76273520d636fcaaf061129f2316"))
        val fr = SourceLicenseRegistry.providers.first { it.id == "translation_fr_hamidullah" }
        assertFalse(fr.allowRedistribution)
        val en = SourceLicenseRegistry.providers.first { it.id == "translation_en_sahih" }
        assertFalse(en.allowRedistribution)
        val tanzil = SourceLicenseRegistry.providers.first { it.id == "tanzil" }
        assertTrue(tanzil.allowRedistribution)
        assertTrue(tanzil.license.contains("CC BY 3.0"))
    }
}
