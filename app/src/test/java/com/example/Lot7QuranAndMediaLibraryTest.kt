package com.example

import com.example.data.catalog.AudioPlaylistCodec
import com.example.data.catalog.SourceLicenseRegistry
import com.example.data.preferences.UserSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Lot7QuranAndMediaLibraryTest {

    private val latinRegex = Regex("[A-Za-z]")

    @Test
    fun audioPlaylistCodec_crudNormalizeCapAndCorruptSafe() {
        var json = ""
        json = AudioPlaylistCodec.createPlaylist(json, "Vendredi", listOf(18, 18, 999, 0, 1), idOverride = "pl_1")
        var list = AudioPlaylistCodec.decode(json)
        assertEquals(1, list.size)
        assertEquals(listOf(18, 1), list.first().surahs)

        // Toggle removes existing surah and adds new surah
        json = AudioPlaylistCodec.toggleSurah(json, "pl_1", 1)
        json = AudioPlaylistCodec.toggleSurah(json, "pl_1", 67)
        list = AudioPlaylistCodec.decode(json)
        assertEquals(listOf(18, 67), list.first().surahs)

        // Delete removes playlist cleanly
        json = AudioPlaylistCodec.deletePlaylist(json, "pl_1")
        assertTrue(AudioPlaylistCodec.decode(json).isEmpty())

        // Blank name ignored
        assertEquals("", AudioPlaylistCodec.createPlaylist("", "   "))

        // Capped at MAX_PLAYLISTS
        var many = ""
        for (i in 1..40) {
            many = AudioPlaylistCodec.createPlaylist(many, "Liste $i", listOf(1), idOverride = "p_$i")
        }
        assertEquals(AudioPlaylistCodec.MAX_PLAYLISTS, AudioPlaylistCodec.decode(many).size)

        // Corrupt JSON never crashes
        assertTrue(AudioPlaylistCodec.decode("corrupt{").isEmpty())
        assertTrue(AudioPlaylistCodec.decode("").isEmpty())
    }

    @Test
    fun audioPlaylistPresetsAndPositionFormatting() {
        assertTrue(AudioPlaylistCodec.presets.size >= 4)
        AudioPlaylistCodec.presets.forEach { preset ->
            assertTrue(preset.surahs.isNotEmpty())
            assertTrue(preset.surahs.all { it in 1..114 })
            assertFalse("Latin in AR preset title: ${preset.titleAr}", latinRegex.containsMatchIn(preset.titleAr))
        }
        assertEquals("00:00", AudioPlaylistCodec.formatPosition(-500L))
        assertEquals("02:05", AudioPlaylistCodec.formatPosition(125_000L))
        assertEquals("1:01:01", AudioPlaylistCodec.formatPosition(3_661_000L))
    }

    @Test
    fun authorizedSources_coverAllLot7DomainsAndEnforceLicenseHonesty() {
        val sources = SourceLicenseRegistry.lot7AuthorizedSources()
        assertEquals(7, sources.size)
        val urls = sources.map { it.officialUrl }
        listOf(
            "https://quran.com/",
            "https://audio.quran.com/",
            "https://sunnah.com/",
            "https://muslimcentral.com/",
            "https://haramain.com/",
            "https://muwatta.com/audio",
            "https://archive.org/",
        ).forEach { expected ->
            assertTrue("Missing authorized source: $expected", expected in urls)
        }
        sources.forEach { src ->
            assertTrue("Must use HTTPS: ${src.officialUrl}", src.officialUrl.startsWith("https://"))
            assertFalse("Free != redistributable for ${src.id}", src.allowRedistribution)
            assertFalse("Latin in AR provider name: ${src.localizedName("ar")}", latinRegex.containsMatchIn(src.localizedName("ar")))
            assertFalse("Latin in AR provider license: ${src.localizedLicense("ar")}", latinRegex.containsMatchIn(src.localizedLicense("ar")))
        }
        val arPrinciple = SourceLicenseRegistry.redistributionPrinciple("ar")
        assertTrue(arPrinciple.isNotBlank())
        assertFalse("Latin in AR redistribution principle: $arPrinciple", latinRegex.containsMatchIn(arPrinciple))
        listOf("fr", "en", "es").forEach { code ->
            assertTrue(SourceLicenseRegistry.redistributionPrinciple(code).isNotBlank())
        }
    }

    @Test
    fun userSettings_lot7DefaultsAreClean() {
        val s = UserSettings()
        assertTrue(s.audioPlaylistsJson.isBlank())
        assertEquals(0, s.lastAudioSurah)
        assertTrue(s.lastAudioReciterId.isBlank())
        assertEquals(0L, s.lastAudioPositionMs)
    }
}
