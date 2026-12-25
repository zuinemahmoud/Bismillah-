package com.example.data.catalog

/**
 * Editorial authenticity badges required across موسوعة الإسلام (Encyclopédie de l'Islam).
 * Never presents traditional narratives or historical estimates as verified Quranic/Sahih facts.
 */
enum class EditorialTag(val labelAr: String, val labelFr: String, val labelEn: String) {
    CORAN("القرآن الكريم", "Coran", "Quran"),
    HADITH_AUTHENTIFIE("حديث صحيح", "Hadith authentifié", "Authenticated Hadith"),
    HADITH_DISCUTE("حديث مختلف في صحته", "Hadith discuté", "Disputed Hadith"),
    BIOGRAPHIE_HISTORIQUE("سيرة تاريخية", "Biographie historique", "Historical biography"),
    RECIT_TRADITIONNEL("رواية تراثية", "Récit traditionnel", "Traditional narrative"),
    ESTIMATION_HISTORIQUE("تقدير تاريخي", "Estimation historique", "Historical estimate"),
    NON_VERIFIE("غير محقق تاريخياً", "Non établi / inconnu", "Unverified / unknown");

    fun label(lang: String): String = when (lang) {
        "ar" -> labelAr
        "en" -> labelEn
        "es" -> when (this) {
            CORAN -> "Noble Corán"
            HADITH_AUTHENTIFIE -> "Hadiz autenticado"
            HADITH_DISCUTE -> "Hadiz debatido"
            BIOGRAPHIE_HISTORIQUE -> "Biografía histórica"
            RECIT_TRADITIONNEL -> "Relato tradicional"
            ESTIMATION_HISTORIQUE -> "Estimación histórica"
            NON_VERIFIE -> "No verificado"
        }
        else -> labelFr
    }
}

data class TrilingualText(
    val ar: String,
    val fr: String,
    val en: String,
) {
    fun get(lang: String): String = when (lang) {
        "ar" -> ar
        "en", "es" -> en
        else -> fr
    }
}

data class DetailSubSection(
    val title: TrilingualText,
    val body: TrilingualText,
    val tag: EditorialTag,
    val reference: String = "",
)

data class QuranRefLink(
    val surah: Int,
    val ayah: Int,
    val label: String,
)

data class ProphetProfile(
    val id: String,
    val orderNumber: Int,
    val nameAr: String,
    val transliteration: String,
    val nameFr: String,
    val nameEn: String,
    val mentionedCountNote: String,
    val peopleAndEra: TrilingualText,
    val mission: TrilingualText,
    val trials: TrilingualText,
    val miracles: TrilingualText,
    val invocations: TrilingualText,
    val lessons: TrilingualText,
    val isInQuran25: Boolean = true,
    val isKidsFriendly: Boolean = true,
    val quranRefs: List<QuranRefLink>,
    val sections: List<DetailSubSection>,
    val sources: String,
)

data class HadithReferenceEntry(
    val collection: String,
    val number: String,
    val grading: String,
    val arabicText: String,
    val translationFr: String,
    val translationEn: String,
    val tag: EditorialTag = EditorialTag.HADITH_AUTHENTIFIE,
)

data class CompanionProfile(
    val id: String,
    val nameAr: String,
    val transliteration: String,
    val nameFr: String,
    val nameEn: String,
    val isFemale: Boolean = false,
    val eraLabel: TrilingualText,
    val birthDeathNote: TrilingualText,
    val tribeAndOrigin: TrilingualText,
    val conversionSummary: TrilingualText,
    val relationToProphet: TrilingualText,
    val majorEvents: List<String>,
    val transmittedHadiths: List<HadithReferenceEntry>,
    val sections: List<DetailSubSection>,
    val sources: String,
    val isKidsFriendly: Boolean = true,
    val primaryTag: EditorialTag = EditorialTag.BIOGRAPHIE_HISTORIQUE,
)

data class HistoryTimelineEvent(
    val id: String,
    val periodId: String, // "pre_islam", "sira", "rashidun", "umayyad", "abbasid", "morocco_maghreb", "andalus", "sciences", "contemporary"
    val dateLabel: TrilingualText,
    val title: TrilingualText,
    val summary: TrilingualText,
    val keyFigures: String,
    val contextAndImpact: TrilingualText,
    val tag: EditorialTag,
    val sources: String,
    val isKidsFriendly: Boolean = true,
)

data class BattleStatisticRange(
    val label: TrilingualText,
    val sideAName: String,
    val sideAMin: Int?, // null = unknown / not reliably established
    val sideAMax: Int?,
    val sideADisplay: String,
    val sideBName: String,
    val sideBMin: Int?,
    val sideBMax: Int?,
    val sideBDisplay: String,
    val sourceNote: String,
)

data class HistoricalBattleEvent(
    val id: String,
    val periodGroup: String, // "pre_islam", "prophetic", "post_prophetic"
    val eventType: String, // "battle", "treaty", "expedition", "campaign"
    val name: TrilingualText,
    val dateLabel: TrilingualText,
    val location: TrilingualText,
    val coordinatesNote: String,
    val historicalContext: TrilingualText,
    val causesAndStakes: TrilingualText,
    val actors: TrilingualText,
    val overview: TrilingualText,
    val outcomeAndConsequences: TrilingualText,
    val casualtiesNote: TrilingualText,
    val durationNote: TrilingualText,
    val statistics: BattleStatisticRange? = null,
    val tag: EditorialTag,
    val sources: String,
)
