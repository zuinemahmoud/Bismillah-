package com.example

import com.example.data.catalog.LibraryCatalog
import com.example.data.catalog.PodcastCatalog
import com.example.data.preferences.UserSettings
import com.example.data.remote.TafsirStudyClient
import com.example.domain.HomeDashboardModel
import com.example.domain.PrayerName
import com.example.i18n.AppLanguage
import com.example.service.PersistentPrayerNotificationManager
import com.example.service.PrayerAlarmScheduler
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class PureArabicAndTranslationsTest {

    private val latinRegex = Regex("[A-Za-z]")
    private val arabicRegex = Regex("[\u0600-\u06FF]")

    @Test
    fun arabic_prayerLocalizedNames_containZeroLatin() {
        PrayerName.entries.forEach { prayer ->
            val ar = PersistentPrayerNotificationManager.prayerLocalizedName(prayer, AppLanguage.AR)
            assertFalse("Latin found in AR prayer name for $prayer: $ar", latinRegex.containsMatchIn(ar))
            assertTrue("Missing Arabic script in AR prayer name for $prayer: $ar", arabicRegex.containsMatchIn(ar))

            listOf(AppLanguage.FR, AppLanguage.EN, AppLanguage.ES).forEach { lang ->
                val loc = PersistentPrayerNotificationManager.prayerLocalizedName(prayer, lang)
                assertTrue("Empty localized prayer name for $prayer / $lang", loc.isNotBlank())
                assertFalse("Arabic leaked into $lang prayer name for $prayer: $loc", arabicRegex.containsMatchIn(loc))
            }
        }
    }

    @Test
    fun arabic_eventReminders_containZeroLatin() {
        val settingsAr = UserSettings(
            language = AppLanguage.AR,
            eventRemindRamadan = true,
            eventRemindEid = true,
            eventRemindArafatAshura = true,
            eventRemindFastingDays = true,
        )
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2026, Calendar.JANUARY, 1, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        // Scan a full lunar year (355 days) so Ramadan, Eid, Arafat, Ashura, White Days, and Mon/Thu are all asserted
        var seenCount = 0
        for (day in 0..355) {
            val nowMs = cal.timeInMillis + day * 86_400_000L
            val events = PrayerAlarmScheduler.computeEventReminders(settingsAr, nowMs, "UTC")
            events.forEach { ev ->
                seenCount++
                assertFalse("Latin found in AR event title: ${ev.title}", latinRegex.containsMatchIn(ev.title))
                assertFalse("Latin found in AR event body: ${ev.body}", latinRegex.containsMatchIn(ev.body))
            }
        }
        assertTrue("Expected multiple Islamic events across a full year", seenCount >= 10)
    }

    @Test
    fun tafsirEditions_arabicPure_andNonArabicClean() {
        TafsirStudyClient.editions.forEach { ed ->
            assertFalse("Latin found in tafsir nameAr (${ed.id}): ${ed.nameAr}", latinRegex.containsMatchIn(ed.nameAr))
            val arAuthor = ed.localizedAuthor(AppLanguage.AR)
            assertFalse("Latin found in tafsir AR author (${ed.id}): $arAuthor", latinRegex.containsMatchIn(arAuthor))
            val arLic = ed.localizedLicense(AppLanguage.AR)
            assertFalse("Latin found in tafsir AR license (${ed.id}): $arLic", latinRegex.containsMatchIn(arLic))

            val frAuthor = ed.localizedAuthor(AppLanguage.FR)
            assertFalse("Arabic leaked into tafsir FR author (${ed.id}): $frAuthor", arabicRegex.containsMatchIn(frAuthor))
        }
    }

    @Test
    fun homeDashboardModel_arabicPure_andFrEnEsClean() {
        HomeDashboardModel.defaultCardOrder.forEach { key ->
            val ar = HomeDashboardModel.labelForCard(key, "ar")
            assertFalse("Latin found in AR card label ($key): $ar", latinRegex.containsMatchIn(ar))
            listOf("fr", "en", "es").forEach { code ->
                val txt = HomeDashboardModel.labelForCard(key, code)
                assertTrue("Empty card label for $key/$code", txt.isNotBlank())
                assertFalse("Arabic leaked into $code card label ($key): $txt", arabicRegex.containsMatchIn(txt))
            }
        }
    }

    @Test
    fun podcastCategories_arabicPure_andFrEnEsClean() {
        PodcastCatalog.categories.forEach { cat ->
            assertFalse("Latin found in AR podcast category (${cat.id}): ${cat.labelAr}", latinRegex.containsMatchIn(cat.labelAr))
            assertFalse("Arabic leaked into FR podcast category (${cat.id}): ${cat.labelFr}", arabicRegex.containsMatchIn(cat.labelFr))
            assertFalse("Arabic leaked into EN podcast category (${cat.id}): ${cat.labelEn}", arabicRegex.containsMatchIn(cat.labelEn))
            assertFalse("Arabic leaked into ES podcast category (${cat.id}): ${cat.labelEs}", arabicRegex.containsMatchIn(cat.labelEs))
        }
    }

    @Test
    fun librarySources_arabicMetadataPure() {
        LibraryCatalog.sources.forEach { src ->
            assertFalse("Latin in AR source name (${src.id}): ${src.localizedName(AppLanguage.AR)}", latinRegex.containsMatchIn(src.localizedName(AppLanguage.AR)))
            assertFalse("Latin in AR source contentType (${src.id}): ${src.localizedContentType(AppLanguage.AR)}", latinRegex.containsMatchIn(src.localizedContentType(AppLanguage.AR)))
            assertFalse("Latin in AR source languages (${src.id}): ${src.localizedLanguages(AppLanguage.AR)}", latinRegex.containsMatchIn(src.localizedLanguages(AppLanguage.AR)))
            assertFalse("Latin in AR source formats (${src.id}): ${src.localizedFormats(AppLanguage.AR)}", latinRegex.containsMatchIn(src.localizedFormats(AppLanguage.AR)))
            assertFalse("Latin in AR source license (${src.id}): ${src.localizedLicense(AppLanguage.AR)}", latinRegex.containsMatchIn(src.localizedLicense(AppLanguage.AR)))
        }
    }
}
