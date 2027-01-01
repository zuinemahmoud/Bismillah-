package com.example.ui.components

import com.example.data.catalog.HisnCategory
import com.example.domain.DailyPrayerTimes
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang

/**
 * Pure helper representing a thematic Tafsir band on a Mushaf page (screenshot 5).
 */
data class ThematicSegment(
    val colorIndex: Int,
    val startAyah: Int,
    val endAyah: Int,
    val titleAr: String,
    val titleFr: String,
    val titleEn: String,
    val titleEs: String,
) {
    fun title(lang: AppLanguage) = pickLang(lang, titleAr, titleFr, titleEn, titleEs)
    fun rangeLabel(arabicDigits: Boolean): String {
        val s = formatLocalizedDigits(startAyah.toString(), arabicDigits)
        val e = formatLocalizedDigits(endAyah.toString(), arabicDigits)
        return if (startAyah == endAyah) s else "$s–$e"
    }
}

object ThematicTafsirHelper {

    /**
     * Groups a list of consecutive ayahs within a surah into readable thematic blocks
     * (soft sage, lavender, blush peach, sky) inspired by thematic Madinah Mushaf editions.
     */
    fun segmentsForSurahAyahs(surahNumber: Int, ayahNumbers: List<Int>): List<ThematicSegment> {
        if (ayahNumbers.isEmpty()) return emptyList()
        val sorted = ayahNumbers.distinct().sorted()
        // Known verified structural divisions for popular surahs
        val curated: List<ThematicSegment>? = when (surahNumber) {
            1 -> listOf(
                ThematicSegment(0, 1, 4, "الثناء على الله وتمجيده", "Louange et souveraineté de Dieu", "Praise and Divine Sovereignty", "Alabanza y soberanía divina"),
                ThematicSegment(1, 5, 7, "إخلاص العبادة وطلب الهداية", "Adoration sincère et demande de guidée", "Sincere worship and guidance", "Adoración sincera y guía"),
            )
            100 -> listOf(
                ThematicSegment(0, 1, 5, "القسم بالعاديات على قدرة الله", "Serment par les coursiers rapides", "Oath by the charging steeds", "Juramento por los corceles"),
                ThematicSegment(2, 6, 8, "جحود الإنسان وحبه الشديد للمال", "Ingratitude humaine et amour des biens", "Human ingratitude and love of wealth", "Ingratitud y apego a la riqueza"),
                ThematicSegment(3, 9, 11, "البعث والجزاء وكشف السرائر", "Résurrection et dévoilement des cœurs", "Resurrection and unveiling of hearts", "Resurrección y revelación"),
            )
            101 -> listOf(
                ThematicSegment(0, 1, 5, "أهوال القارعة وتفاصيل يوم القيامة", "Bouleversements de la Fracassante", "Terrors of the Striking Calamity", "La Calamidad Estremecedora"),
                ThematicSegment(1, 6, 9, "ميزان الأعمال ومصير الخلق", "La balance des œuvres et la rétribution", "The scales of deeds and recompense", "La balanza de las obras"),
                ThematicSegment(2, 10, 11, "وصف النار لمن خفت موازينه", "La gravité du châtiment", "Warning of the blazing fire", "Advertencia del fuego ardiente"),
            )
            102 -> listOf(
                ThematicSegment(0, 1, 4, "التحذير من التكاثر والغفلة", "Mise en garde contre l'avidité", "Warning against rivalry and distraction", "Advertencia contra la distracción"),
                ThematicSegment(1, 5, 8, "يقين الحساب والسؤال عن النعيم", "Certitude du Jugement et des bienfaits", "Certainty of reckoning over blessings", "Certeza del juicio"),
            )
            else -> null
        }
        if (curated != null) {
            val minA = sorted.first()
            val maxA = sorted.last()
            return curated.filter { it.endAyah >= minA && it.startAyah <= maxA }
        }
        // Clean structural grouping by 3–5 verses for any other surah
        val chunkSize = when {
            sorted.size <= 4 -> sorted.size
            sorted.size <= 10 -> 3
            else -> 4
        }
        return sorted.chunked(chunkSize).mapIndexed { idx, chunk ->
            val palette = idx % 4
            val s = chunk.first()
            val e = chunk.last()
            ThematicSegment(
                colorIndex = palette,
                startAyah = s,
                endAyah = e,
                titleAr = "المقطع الموضوعي (${idx + 1})",
                titleFr = "Section thématique ${idx + 1}",
                titleEn = "Thematic section ${idx + 1}",
                titleEs = "Sección temática ${idx + 1}",
            )
        }
    }

    fun colorIndexForAyah(segments: List<ThematicSegment>, ayahNumber: Int): Int {
        return segments.firstOrNull { ayahNumber in it.startAyah..it.endAyah }?.colorIndex ?: 0
    }
}

/**
 * Live countdown status for Morning / Evening / Sleep Adhkar time-window cards (screenshot 2).
 */
data class AdhkarWindowStatus(
    val category: HisnCategory,
    val titleAr: String,
    val titleFr: String,
    val titleEn: String,
    val titleEs: String,
    val descAr: String,
    val descFr: String,
    val descEn: String,
    val descEs: String,
    val badgeAr: String?,
    val badgeFr: String?,
    val badgeEn: String?,
    val badgeEs: String?,
    val isActive: Boolean,
) {
    fun title(lang: AppLanguage) = pickLang(lang, titleAr, titleFr, titleEn, titleEs)
    fun desc(lang: AppLanguage) = pickLang(lang, descAr, descFr, descEn, descEs)
    fun badge(lang: AppLanguage): String? = if (badgeAr == null) null else pickLang(lang, badgeAr, badgeFr ?: badgeAr, badgeEn ?: badgeAr, badgeEs ?: badgeAr)
}

object AdhkarWindowCalculator {

    private fun formatRemaining(remainingMillis: Long, lang: AppLanguage, arabicDigits: Boolean): String {
        val totalMin = (remainingMillis / 60_000L).coerceAtLeast(1L)
        val hours = totalMin / 60L
        val mins = totalMin % 60L
        val hStr = formatLocalizedDigits(hours.toString(), arabicDigits)
        val mStr = formatLocalizedDigits(mins.toString(), arabicDigits)
        return when {
            hours > 0 && mins > 0 -> pickLang(
                lang,
                "تنتهي بعد $hStr س و $mStr د",
                "Se termine dans ${hStr}h ${mStr}m",
                "Ends in ${hStr}h ${mStr}m",
                "Termina en ${hStr}h ${mStr}m",
            )
            hours > 0 -> pickLang(
                lang,
                "تنتهي بعد $hStr س",
                "Se termine dans ${hStr}h",
                "Ends in ${hStr}h",
                "Termina en ${hStr}h",
            )
            else -> pickLang(
                lang,
                "تنتهي بعد $mStr دقائق",
                "Se termine dans $mStr min",
                "Ends in $mStr min",
                "Termina en $mStr min",
            )
        }
    }

    fun buildWindows(
        nowMillis: Long,
        prayers: DailyPrayerTimes?,
        lang: AppLanguage,
        arabicDigits: Boolean,
    ): List<AdhkarWindowStatus> {
        val morningActive = prayers != null && nowMillis in prayers.fajrMillis..prayers.sunriseMillis
        val eveningActive = prayers != null && nowMillis in prayers.asrMillis..prayers.maghribMillis
        val sleepActive = prayers != null && nowMillis >= prayers.ishaMillis

        val morningRem = if (morningActive) formatRemaining(prayers.sunriseMillis - nowMillis, lang, arabicDigits) else null
        val eveningRem = if (eveningActive) formatRemaining(prayers.maghribMillis - nowMillis, lang, arabicDigits) else null

        val morningBadge = if (morningActive) morningRem else null
        val eveningBadge = if (eveningActive) eveningRem else null
        val sleepBadge = if (sleepActive) pickLang(lang, "حان وقتها", "Moment actif", "Active now", "Activo ahora") else null

        return listOf(
            AdhkarWindowStatus(
                category = HisnCategory.MORNING,
                titleAr = "أذكار الصباح",
                titleFr = "Adhkar du matin",
                titleEn = "Morning Adhkar",
                titleEs = "Adhkar de la mañana",
                descAr = "وقت القراءة للتحصين من بعد صلاة الفجر حتى الشروق",
                descFr = "Période recommandée : après le Fajr jusqu'au lever du soleil",
                descEn = "Recommended window: after Fajr until sunrise",
                descEs = "Horario recomendado: tras el Fajr hasta el amanecer",
                badgeAr = morningBadge?.let { if (lang == AppLanguage.AR) it else morningRem },
                badgeFr = morningBadge,
                badgeEn = morningBadge,
                badgeEs = morningBadge,
                isActive = morningActive,
            ),
            AdhkarWindowStatus(
                category = HisnCategory.EVENING,
                titleAr = "أذكار المساء",
                titleFr = "Adhkar du soir",
                titleEn = "Evening Adhkar",
                titleEs = "Adhkar de la tarde",
                descAr = "وقت القراءة للتحصين من بعد صلاة العصر حتى صلاة المغرب",
                descFr = "Période recommandée : après l'Asr jusqu'au Maghrib",
                descEn = "Recommended window: after Asr until Maghrib",
                descEs = "Horario recomendado: tras el Asr hasta el Maghrib",
                badgeAr = eveningBadge?.let { if (lang == AppLanguage.AR) it else eveningRem },
                badgeFr = eveningBadge,
                badgeEn = eveningBadge,
                badgeEs = eveningBadge,
                isActive = eveningActive,
            ),
            AdhkarWindowStatus(
                category = HisnCategory.SLEEP,
                titleAr = "أذكار النوم",
                titleFr = "Adhkar du sommeil",
                titleEn = "Sleep Adhkar",
                titleEs = "Adhkar para dormir",
                descAr = "وقت القراءة عند الاستعداد إلى النوم",
                descFr = "Période recommandée : avant de s'endormir",
                descEn = "Recommended window: before going to sleep",
                descEs = "Horario recomendado: al prepararse para dormir",
                badgeAr = sleepBadge,
                badgeFr = sleepBadge,
                badgeEn = sleepBadge,
                badgeEs = sleepBadge,
                isActive = sleepActive,
            ),
        )
    }
}
