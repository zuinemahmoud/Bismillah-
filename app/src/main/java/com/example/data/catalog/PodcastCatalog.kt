package com.example.data.catalog

import com.example.i18n.AppLanguage

data class PodcastCategoryDef(
    val id: String,
    val group: String, // "podcast", "stories_ar", "language"
    val labelAr: String,
    val labelFr: String,
    val labelEn: String,
    val labelEs: String = labelEn,
) {
    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> labelAr
        AppLanguage.FR -> labelFr
        AppLanguage.EN -> labelEn
        AppLanguage.ES -> labelEs
    }
}

data class ArchivePresetQuery(
    val id: String,
    val labelFr: String,
    val labelAr: String,
    val labelEn: String = labelFr,
    val labelEs: String = labelEn,
    val query: String,
    val category: String,
    val language: String,
    val contentKind: String,
    val isKidsSafe: Boolean = false,
) {
    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> labelAr
        AppLanguage.FR -> labelFr
        AppLanguage.EN -> labelEn
        AppLanguage.ES -> labelEs
    }
}

data class RssGuideSource(
    val titleAr: String,
    val titleLatin: String,
    val descAr: String,
    val descFr: String,
    val descEn: String,
    val descEs: String,
)

/**
 * Taxonomy and honest public discovery presets for Podcasts & Islamic Stories.
 * Never lists fabricated episodes or unverified streaming URLs.
 */
object PodcastCatalog {
    val categories: List<PodcastCategoryDef> = listOf(
        // A. Podcasts islamiques
        PodcastCategoryDef("reminders", "podcast", "تذكيرات ومواعظ", "Rappels & enseignements", "Reminders & teachings", "Recordatorios y enseñanzas"),
        PodcastCategoryDef("spirituality", "podcast", "إيمان وتزكية", "Foi & spiritualité", "Faith & spirituality", "Fe y espiritualidad"),
        PodcastCategoryDef("quran_reflection", "podcast", "القرآن والتدبر", "Coran & méditation", "Quran & reflection", "Corán y reflexión"),
        PodcastCategoryDef("hadith_exp", "podcast", "الحديث وشروحه", "Hadiths & explications", "Hadith & commentary", "Hadices y explicación"),
        PodcastCategoryDef("fiqh", "podcast", "الفقه وأصوله", "Fiqh & jurisprudence", "Fiqh & jurisprudence", "Fiqh y jurisprudencia"),
        PodcastCategoryDef("education", "podcast", "التربية الإسلامية", "Éducation islamique", "Islamic education", "Educación islámica"),
        PodcastCategoryDef("daily_life", "podcast", "الحياة اليومية", "Vie quotidienne", "Daily Muslim life", "Vida diaria"),
        PodcastCategoryDef("family", "podcast", "الأسرة والأخلاق", "Famille & comportement", "Family & character", "Familia y ética"),
        PodcastCategoryDef("ramadan", "podcast", "رمضان والاستعداد", "Ramadan & spiritualité", "Ramadan preparation", "Ramadán y espiritualidad"),
        PodcastCategoryDef("lectures", "podcast", "محاضرات ودروس", "Conférences & cours", "Scholars & lectures", "Conferencias y clases"),
        // B. Histoires islamiques en arabe
        PodcastCategoryDef("stories_prophets", "stories_ar", "قصص الأنبياء", "Histoires des prophètes", "Stories of the Prophets", "Historias de los profetas"),
        PodcastCategoryDef("stories_sira", "stories_ar", "السيرة النبوية", "Vie du Prophète ﷺ", "Prophetic Seerah", "Sira del Profeta ﷺ"),
        PodcastCategoryDef("stories_companions", "stories_ar", "قصص الصحابة", "Histoires des compagnons", "Companions stories", "Historias de los compañeros"),
        PodcastCategoryDef("stories_history", "stories_ar", "أعلام التاريخ الإسلامي", "Grandes figures de l'histoire", "Islamic history figures", "Figuras de la historia islámica"),
        PodcastCategoryDef("stories_quran", "stories_ar", "القصص القرآني", "Récits coraniques", "Quranic narratives", "Relatos coránicos"),
        PodcastCategoryDef("stories_kids", "stories_ar", "قصص الأطفال", "Histoires pour enfants", "Stories for kids", "Historias infantiles"),
        PodcastCategoryDef("stories_moral", "stories_ar", "قصص وعبر", "Leçons morales & spirituelles", "Moral lessons", "Lecciones morales"),
        // C. Apprentissage linguistique
        PodcastCategoryDef("lang_fusha", "language", "قصص بالفصحى", "Arabe classique (الفصحى)", "Classical Arabic (Fusha)", "Árabe clásico (Fusha)"),
        PodcastCategoryDef("lang_vocab", "language", "مفردات مشروحة", "Vocabulaire expliqué", "Explained vocabulary", "Vocabulario explicado"),
        PodcastCategoryDef("lang_fr", "language", "ترجمة فرنسية", "Traduction française", "French translation", "Traducción al francés"),
        PodcastCategoryDef("lang_en", "language", "ترجمة إنجليزية", "Traduction anglaise", "English translation", "Traducción al inglés"),
        PodcastCategoryDef("lang_kids", "language", "مناسب للأطفال", "Adapté aux enfants", "Kid-friendly learning", "Apto para niños"),
        PodcastCategoryDef("lang_transcript", "language", "تفريغ نصي متاح", "Avec transcription", "With transcript", "Con transcripción"),
    )

    fun labelFor(id: String, lang: String): String {
        val c = categories.find { it.id == id } ?: return id
        return when (lang) {
            "ar" -> c.labelAr
            "en" -> c.labelEn
            "es" -> c.labelEs
            else -> c.labelFr
        }
    }

    fun contentKindLabel(kind: String, lang: String = "fr"): String = when (lang) {
        "ar" -> when (kind) {
            "quranic" -> "قصص قرآني"
            "documented" -> "مصدر تاريخي"
            "educational" -> "تربوي وتعليمي"
            else -> "بودكاست ودروس"
        }
        "en" -> when (kind) {
            "quranic" -> "Quranic narrative"
            "documented" -> "Historical source"
            "educational" -> "Educational"
            else -> "Podcast / lecture"
        }
        "es" -> when (kind) {
            "quranic" -> "Relato coránico"
            "documented" -> "Fuente histórica"
            "educational" -> "Educativo"
            else -> "Podcast / lección"
        }
        else -> when (kind) {
            "quranic" -> "Récit coranique"
            "documented" -> "Source historique"
            "educational" -> "Pédagogique"
            else -> "Podcast / cours"
        }
    }

    val archivePresets: List<ArchivePresetQuery> = listOf(
        ArchivePresetQuery(
            id = "ia_qisas_ar",
            labelFr = "Qisas al-Anbiya (Arabe)",
            labelAr = "قصص الأنبياء بالعربية",
            labelEn = "Stories of the Prophets (AR)",
            labelEs = "Historias de los Profetas (AR)",
            query = "قصص الأنبياء",
            category = "stories_prophets",
            language = "ar",
            contentKind = "documented",
        ),
        ArchivePresetQuery(
            id = "ia_sira_ar",
            labelFr = "Sîra Nabawiyya (Arabe)",
            labelAr = "السيرة النبوية",
            labelEn = "Prophetic Seerah (AR)",
            labelEs = "Sira Profética (AR)",
            query = "السيرة النبوية",
            category = "stories_sira",
            language = "ar",
            contentKind = "documented",
        ),
        ArchivePresetQuery(
            id = "ia_prophets_en",
            labelFr = "Stories of the Prophets (EN)",
            labelAr = "قصص الأنبياء بالإنجليزية",
            labelEn = "Stories of the Prophets (EN)",
            labelEs = "Historias de los Profetas (EN)",
            query = "Stories of the Prophets Mufti Menk",
            category = "stories_prophets",
            language = "en",
            contentKind = "documented",
        ),
        ArchivePresetQuery(
            id = "ia_sahaba_ar",
            labelFr = "Compagnons / Sahaba (Arabe)",
            labelAr = "قصص الصحابة",
            labelEn = "Companions / Sahaba (AR)",
            labelEs = "Compañeros / Sahaba (AR)",
            query = "قصص الصحابة",
            category = "stories_companions",
            language = "ar",
            contentKind = "documented",
        ),
        ArchivePresetQuery(
            id = "ia_kids_ar",
            labelFr = "Histoires enfants (Arabe)",
            labelAr = "قصص إسلامية للأطفال",
            labelEn = "Kids Stories (AR)",
            labelEs = "Cuentos infantiles (AR)",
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
            labelEn = "Reminders & Seerah (FR)",
            labelEs = "Recordatorios y Sira (FR)",
            query = "islam rappel sira francais",
            category = "reminders",
            language = "fr",
            contentKind = "podcast",
        ),
    )

    val rssGuideItems: List<RssGuideSource> = listOf(
        RssGuideSource(
            titleAr = "المكتبة الصوتية للمحاضرات الإسلامية",
            titleLatin = "Muslim Central",
            descAr = "يوفّر رابط بث صوتي مباشر لكل محاضر وقارئ بصورة رسمية وموثّقة.",
            descFr = "https://muslimcentral.com — chaque intervenant dispose d'un flux RSS officiel distinct.",
            descEn = "https://muslimcentral.com — each speaker provides a dedicated official RSS audio feed.",
            descEs = "https://muslimcentral.com — cada orador dispone de un canal de audio oficial.",
        ),
        RssGuideSource(
            titleAr = "أكاديمية الباحثين للدروس الشرعية",
            titleLatin = "SeekersGuidance",
            descAr = "مصادر صوتية موثّقة في التزكية والفقه والسيرة النبوية.",
            descFr = "https://seekersguidance.org/podcasts — flux officiels sur spiritualité, fiqh et Sunna.",
            descEn = "https://seekersguidance.org/podcasts — official feeds on spirituality, fiqh and Sunnah.",
            descEs = "https://seekersguidance.org/podcasts — canales oficiales de espiritualidad, fiqh y Sunnah.",
        ),
        RssGuideSource(
            titleAr = "معهد اليقين للدراسات الصوتية",
            titleLatin = "Yaqeen Institute",
            descAr = "سلاسل صوتية وبحثية متاحة للاستماع والتنزيل المنظّم.",
            descFr = "https://yaqeeninstitute.org/listen — podcasts de recherche et spiritualité.",
            descEn = "https://yaqeeninstitute.org/listen — research and spirituality podcasts.",
            descEs = "https://yaqeeninstitute.org/listen — pódcasts de investigación y espiritualidad.",
        ),
        RssGuideSource(
            titleAr = "فهرس المصادر الصوتية المفتوح",
            titleLatin = "PodcastIndex",
            descAr = "دليل مفتوح للعثور على روابط التلقيم الصوتي المعتمدة للبرامج.",
            descFr = "https://podcastindex.org — annuaire ouvert pour obtenir l'URL .xml exacte d'un podcast.",
            descEn = "https://podcastindex.org — open directory to locate exact podcast .xml feed URLs.",
            descEs = "https://podcastindex.org — directorio abierto para localizar enlaces de pódcast.",
        ),
    )

    val rssGuideSources: List<Pair<String, String>> = rssGuideItems.map { it.titleLatin to it.descFr }
}
