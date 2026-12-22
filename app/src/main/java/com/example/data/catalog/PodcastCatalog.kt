package com.example.data.catalog

data class PodcastCategoryDef(
    val id: String,
    val group: String, // "podcast", "stories_ar", "language"
    val labelAr: String,
    val labelFr: String,
    val labelEn: String,
)

data class ArchivePresetQuery(
    val id: String,
    val labelFr: String,
    val labelAr: String,
    val query: String,
    val category: String,
    val language: String,
    val contentKind: String,
    val isKidsSafe: Boolean = false,
)

/**
 * Taxonomy and honest public discovery presets for Podcasts & Islamic Stories.
 * Never lists fabricated episodes or unverified streaming URLs.
 */
object PodcastCatalog {
    val categories: List<PodcastCategoryDef> = listOf(
        // A. Podcasts islamiques
        PodcastCategoryDef("reminders", "podcast", "تذكيرات ومواعظ", "Rappels & enseignements", "Reminders & teachings"),
        PodcastCategoryDef("spirituality", "podcast", "إيمان وتزكية", "Foi & spiritualité", "Faith & spirituality"),
        PodcastCategoryDef("quran_reflection", "podcast", "القرآن والتدبر", "Coran & méditation", "Quran & reflection"),
        PodcastCategoryDef("hadith_exp", "podcast", "الحديث وشروحه", "Hadiths & explications", "Hadith & commentary"),
        PodcastCategoryDef("fiqh", "podcast", "الفقه وأصوله", "Fiqh & jurisprudence", "Fiqh & jurisprudence"),
        PodcastCategoryDef("education", "podcast", "التربية الإسلامية", "Éducation islamique", "Islamic education"),
        PodcastCategoryDef("daily_life", "podcast", "الحياة اليومية", "Vie quotidienne", "Daily Muslim life"),
        PodcastCategoryDef("family", "podcast", "الأسرة والأخلاق", "Famille & comportement", "Family & character"),
        PodcastCategoryDef("ramadan", "podcast", "رمضان والاستعداد", "Ramadan & spiritualité", "Ramadan preparation"),
        PodcastCategoryDef("lectures", "podcast", "محاضرات ودروس", "Conférences & cours", "Scholars & lectures"),
        // B. Histoires islamiques en arabe
        PodcastCategoryDef("stories_prophets", "stories_ar", "قصص الأنبياء", "Histoires des prophètes", "Stories of the Prophets"),
        PodcastCategoryDef("stories_sira", "stories_ar", "السيرة النبوية", "Vie du Prophète ﷺ", "Prophetic Seerah"),
        PodcastCategoryDef("stories_companions", "stories_ar", "قصص الصحابة", "Histoires des compagnons", "Companions stories"),
        PodcastCategoryDef("stories_history", "stories_ar", "أعلام التاريخ الإسلامي", "Grandes figures de l'histoire", "Islamic history figures"),
        PodcastCategoryDef("stories_quran", "stories_ar", "القصص القرآني", "Récits coraniques", "Quranic narratives"),
        PodcastCategoryDef("stories_kids", "stories_ar", "قصص الأطفال", "Histoires pour enfants", "Stories for kids"),
        PodcastCategoryDef("stories_moral", "stories_ar", "قصص وعبر", "Leçons morales & spirituelles", "Moral lessons"),
        // C. Apprentissage linguistique
        PodcastCategoryDef("lang_fusha", "language", "قصص بالفصحى", "Arabe classique (الفصحى)", "Classical Arabic (Fusha)"),
        PodcastCategoryDef("lang_vocab", "language", "مفردات مشروحة", "Vocabulaire expliqué", "Explained vocabulary"),
        PodcastCategoryDef("lang_fr", "language", "ترجمة فرنسية", "Traduction française", "French translation"),
        PodcastCategoryDef("lang_en", "language", "ترجمة إنجليزية", "Traduction anglaise", "English translation"),
        PodcastCategoryDef("lang_kids", "language", "مناسب للأطفال", "Adapté aux enfants", "Kid-friendly learning"),
        PodcastCategoryDef("lang_transcript", "language", "تفريغ نصي متاح", "Avec transcription", "With transcript"),
    )

    fun labelFor(id: String, lang: String): String {
        val c = categories.find { it.id == id } ?: return id
        return when (lang) {
            "ar" -> c.labelAr
            "en" -> c.labelEn
            else -> c.labelFr
        }
    }

    fun contentKindLabel(kind: String): String = when (kind) {
        "quranic" -> "Récit coranique"
        "documented" -> "Source historique"
        "educational" -> "Pédagogique"
        else -> "Podcast / cours"
    }

    val archivePresets: List<ArchivePresetQuery> = listOf(
        ArchivePresetQuery(
            id = "ia_qisas_ar",
            labelFr = "Qisas al-Anbiya (Arabe)",
            labelAr = "قصص الأنبياء بالعربية",
            query = "قصص الأنبياء",
            category = "stories_prophets",
            language = "ar",
            contentKind = "documented",
        ),
        ArchivePresetQuery(
            id = "ia_sira_ar",
            labelFr = "Sîra Nabawiyya (Arabe)",
            labelAr = "السيرة النبوية",
            query = "السيرة النبوية",
            category = "stories_sira",
            language = "ar",
            contentKind = "documented",
        ),
        ArchivePresetQuery(
            id = "ia_prophets_en",
            labelFr = "Stories of the Prophets (EN)",
            labelAr = "قصص الأنبياء بالإنجليزية",
            query = "Stories of the Prophets Mufti Menk",
            category = "stories_prophets",
            language = "en",
            contentKind = "documented",
        ),
        ArchivePresetQuery(
            id = "ia_sahaba_ar",
            labelFr = "Compagnons / Sahaba (Arabe)",
            labelAr = "قصص الصحابة",
            query = "قصص الصحابة",
            category = "stories_companions",
            language = "ar",
            contentKind = "documented",
        ),
        ArchivePresetQuery(
            id = "ia_kids_ar",
            labelFr = "Histoires enfants (Arabe)",
            labelAr = "قصص إسلامية للأطفال",
            query = "قصص للأطفال إسلامية",
            category = "stories_kids",
            language = "ar",
            contentKind = "educational",
            isKidsSafe = true,
        ),
        ArchivePresetQuery(
            id = "ia_rappels_fr",
            labelFr = "Rappels & Sîra (Français)",
            labelAr = "دروس وتذكيرات بالفرنسية",
            query = "islam rappel sira francais",
            category = "reminders",
            language = "fr",
            contentKind = "podcast",
        ),
    )

    val rssGuideSources: List<Pair<String, String>> = listOf(
        "Muslim Central" to "https://muslimcentral.com — chaque intervenant dispose d'un flux RSS officiel distinct.",
        "SeekersGuidance" to "https://seekersguidance.org/podcasts — flux officiels sur spiritualité, fiqh et Sunna.",
        "Yaqeen Institute" to "https://yaqeeninstitute.org/listen — podcasts de recherche et spiritualité.",
        "PodcastIndex.org" to "https://podcastindex.org — annuaire ouvert pour obtenir l'URL .xml exacte d'un podcast.",
    )
}
