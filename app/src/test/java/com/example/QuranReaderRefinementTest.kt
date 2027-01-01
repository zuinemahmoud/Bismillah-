package com.example

import com.example.data.preferences.UserSettings
import com.example.ui.components.UTHMANI_BASMALA
import com.example.ui.components.cleanQuranDisplayText
import com.example.ui.components.formatArabicWithTajwid
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranReaderRefinementTest {

    @Test
    fun hasOpenedQuranOnce_defaultsToFalse() {
        assertFalse(UserSettings().hasOpenedQuranOnce)
    }

    @Test
    fun cleanQuranDisplayText_stripsBomFromFatihahWithoutRemovingBasmala() {
        val raw = "\uFEFF$UTHMANI_BASMALA"
        val cleaned = cleanQuranDisplayText(
            raw = raw,
            surahNumber = 1,
            ayahNumber = 1,
            stripLeadingBasmala = true,
        )
        assertEquals(UTHMANI_BASMALA, cleaned)
        assertFalse(cleaned.contains('\uFEFF'))
    }

    @Test
    fun cleanQuranDisplayText_stripsLeadingBasmalaOnSurah2And95And97() {
        val surah2 = cleanQuranDisplayText(
            raw = "$UTHMANI_BASMALA الٓمٓ",
            surahNumber = 2,
            ayahNumber = 1,
            stripLeadingBasmala = true,
        )
        assertEquals("الٓمٓ", surah2)

        val surah95 = cleanQuranDisplayText(
            raw = "بِّسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ وَٱلتِّينِ وَٱلزَّيْتُونِ",
            surahNumber = 95,
            ayahNumber = 1,
            stripLeadingBasmala = true,
        )
        assertEquals("وَٱلتِّينِ وَٱلزَّيْتُونِ", surah95)

        val surah97 = cleanQuranDisplayText(
            raw = "بِّسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ إِنَّآ أَنزَلْنَٰهُ فِى لَيْلَةِ ٱلْقَدْرِ",
            surahNumber = 97,
            ayahNumber = 1,
            stripLeadingBasmala = true,
        )
        assertEquals("إِنَّآ أَنزَلْنَٰهُ فِى لَيْلَةِ ٱلْقَدْرِ", surah97)
    }

    @Test
    fun cleanQuranDisplayText_preservesTawbahAndOtherAyahs() {
        val tawbah = "بَرَآءَةٌ مِّنَ ٱللَّهِ وَرَسُولِهِ"
        assertEquals(
            tawbah,
            cleanQuranDisplayText(tawbah, surahNumber = 9, ayahNumber = 1, stripLeadingBasmala = true)
        )
        val ayah2 = "$UTHMANI_BASMALA الْحَمْدُ"
        assertEquals(
            ayah2,
            cleanQuranDisplayText(ayah2, surahNumber = 2, ayahNumber = 2, stripLeadingBasmala = true)
        )
    }

    @Test
    fun formatArabicWithTajwid_neverSplitsCombiningMarksFromBaseLetter() {
        val sample = "ٱلرَّحْمَٰنِ"
        val annotated = formatArabicWithTajwid(sample, enabled = true, darkInkTealStyle = false)
        assertTrue(annotated.spanStyles.isNotEmpty())
        annotated.spanStyles.forEach { span ->
            val startChar = sample[span.start]
            val code = startChar.code
            val isCombining = code in 0x064B..0x065F || code == 0x0670 || code in 0x06D6..0x06ED
            assertFalse("Span start ${span.start} must not be a combining mark", isCombining)
        }
    }
}
