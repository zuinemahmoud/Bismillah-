package com.example.data.catalog

/**
 * Classification explicite de la nature juridique et technique de chaque source
 * intégrée ou référencée dans Bismillah (المكتبة الإسلامية الشاملة).
 */
enum class AccessCategory(val labelFr: String, val labelAr: String) {
    API_GRATUITE("API gratuite", "واجهة برمجية مجانية"),
    CONSULTATION_EN_LIGNE("Consultation en ligne", "تصفح عبر الإنترنت"),
    TELECHARGEABLE_LIBRE("Téléchargeable libre", "قابل للتحميل الحر"),
    REDISTRIBUABLE("Redistribuable (sous conditions de licence)", "قابل لإعادة التوزيع"),
    CODE_OPEN_SOURCE("Code open source (référence)", "شيفرة مفتوحة المصدر"),
    DROITS_DISTINCTS("Droits distincts (vérifier par œuvre)", "حقوق مستقلة لكل عمل"),
}

enum class ProviderStatus(val labelFr: String, val labelAr: String) {
    VALIDE("VALIDÉ", "معتمد"),
    LIMITE("LIMITÉ", "محدود"),
    A_VERIFIER("À VÉRIFIER", "قيد التحقق"),
    INDISPONIBLE("INDISPONIBLE", "غير متاح"),
}

data class ProviderEntry(
    val id: String,
    val name: String,
    val officialUrl: String,
    val domain: String, // "quran", "hadith", "tafsir", "library", "audio", "podcast", "knowledge_graph", "prayer", "architecture"
    val languages: String,
    val accessCategory: AccessCategory,
    val status: ProviderStatus,
    val license: String,
    val allowOfflineCache: Boolean,
    val allowRedistribution: Boolean,
    val technicalNotes: String,
    val lastVerifiedDate: String = "2026-12-21",
)

/**
 * Registre centralisé des sources, API publiques et dépôts GitHub audités pour Bismillah.
 * Aucun dépôt ni contenu n'est redistribué en dehors des termes de sa licence.
 */
object SourceLicenseRegistry {

    val providers: List<ProviderEntry> = listOf(
        // === CORAN & TAFSIR ===
        ProviderEntry(
            id = "tanzil",
            name = "Tanzil Quran Text",
            officialUrl = "https://tanzil.net/",
            domain = "quran",
            languages = "Arabe (Hafs, Warsh, Qalun selon fichiers)",
            accessCategory = AccessCategory.REDISTRIBUABLE,
            status = ProviderStatus.VALIDE,
            license = "CC BY 3.0 (attribution obligatoire, texte intact non altéré)",
            allowOfflineCache = true,
            allowRedistribution = true,
            technicalNotes = "Intégrité stricte du texte coranique (Hafs Uthmani embarqué) ; vérification checksum recommandée."
        ),
        ProviderEntry(
            id = "fawazahmed0_quran",
            name = "fawazahmed0/quran-api (Warsh & Qira'at)",
            officialUrl = "https://github.com/fawazahmed0/quran-api",
            domain = "quran",
            languages = "Arabe (Warsh, Qaloon, Shu'ba, Doori, Soosi, Bazzi, Qumbul)",
            accessCategory = AccessCategory.TELECHARGEABLE_LIBRE,
            status = ProviderStatus.VALIDE,
            license = "Unlicense / éditions publiques (attribution source Roi Fahd / Qira'at distincte)",
            allowOfflineCache = true,
            allowRedistribution = true,
            technicalNotes = "Corpus Warsh embarqué séparément dans quran_warsh.json.gz ; autres riwayat téléchargeables à la demande."
        ),
        ProviderEntry(
            id = "quran_com",
            name = "Quran.com / Quran Foundation API v4",
            officialUrl = "https://quran.com/",
            domain = "quran",
            languages = "AR / FR / EN / +40 langues",
            accessCategory = AccessCategory.API_GRATUITE,
            status = ProviderStatus.VALIDE,
            license = "API publique — droits distincts selon éditeurs de traductions/tafsirs",
            allowOfflineCache = true,
            allowRedistribution = false,
            technicalNotes = "Accès REST public aux sourates, versets, traductions et métadonnées."
        ),
        ProviderEntry(
            id = "quranenc",
            name = "QuranEnc",
            officialUrl = "https://quranenc.com/",
            domain = "tafsir",
            languages = "FR / EN / +40 traductions",
            accessCategory = AccessCategory.API_GRATUITE,
            status = ProviderStatus.VALIDE,
            license = "Licence ouverte avec attribution obligatoire, sans modification du sens",
            allowOfflineCache = true,
            allowRedistribution = false,
            technicalNotes = "Traductions vérifiées (ex. Muhammad Hamidullah / Rachid Maach selon disponibilité)."
        ),
        ProviderEntry(
            id = "alquran_cloud",
            name = "AlQuran Cloud & AlAdhan API",
            officialUrl = "https://alquran.cloud/",
            domain = "quran",
            languages = "AR / FR / EN",
            accessCategory = AccessCategory.API_GRATUITE,
            status = ProviderStatus.VALIDE,
            license = "API publique gratuite (AlQuran Cloud / AlAdhan)",
            allowOfflineCache = true,
            allowRedistribution = false,
            technicalNotes = "Calcul local autonome implémenté en priorité pour les prières (hors ligne)."
        ),
        ProviderEntry(
            id = "mp3quran",
            name = "MP3Quran.net",
            officialUrl = "https://mp3quran.net/",
            domain = "audio",
            languages = "Arabe (Hafs, Warsh, Qalun, etc.)",
            accessCategory = AccessCategory.API_GRATUITE,
            status = ProviderStatus.VALIDE,
            license = "Streaming / écoute libre — respecter l'attribution des récitateurs",
            allowOfflineCache = true,
            allowRedistribution = false,
            technicalNotes = "Streaming par sourate avec récitation hors ligne sur action explicite de l'utilisateur."
        ),

        // === HADITH & DONNÉES OUVERTES ===
        ProviderEntry(
            id = "sunnah_com",
            name = "Sunnah.com",
            officialUrl = "https://sunnah.com/",
            domain = "hadith",
            languages = "AR / EN (et quelques traductions)",
            accessCategory = AccessCategory.CONSULTATION_EN_LIGNE,
            status = ProviderStatus.LIMITE,
            license = "Clé API requise ; droits distincts selon traductions et éditeurs",
            allowOfflineCache = false,
            allowRedistribution = false,
            technicalNotes = "Référence de vérification des numérotations canoniques ; aucun scraping effectué."
        ),
        ProviderEntry(
            id = "fawazahmed0_hadith",
            name = "fawazahmed0/hadith-api",
            officialUrl = "https://github.com/fawazahmed0/hadith-api",
            domain = "hadith",
            languages = "AR / EN / FR (selon éditions)",
            accessCategory = AccessCategory.TELECHARGEABLE_LIBRE,
            status = ProviderStatus.VALIDE,
            license = "Unlicense / code ouvert (vérifier chaque traduction individuellement)",
            allowOfflineCache = true,
            allowRedistribution = false,
            technicalNotes = "Distribué via CDN statique (jsDelivr) ; pratique pour téléchargement JSON à la demande."
        ),
        ProviderEntry(
            id = "ahmedbaset_hadith_json",
            name = "AhmedBaset/hadith-json",
            officialUrl = "https://github.com/AhmedBaset/hadith-json",
            domain = "hadith",
            languages = "AR / EN (17 recueils, 50 000+ hadiths)",
            accessCategory = AccessCategory.DROITS_DISTINCTS,
            status = ProviderStatus.VALIDE,
            license = "Code/packaging ISC ; droits distincts sur les traductions anglaises",
            allowOfflineCache = true,
            allowRedistribution = false,
            technicalNotes = "Structure JSON normalisée par livre/chapitre ; utile pour import ou référence."
        ),
        ProviderEntry(
            id = "mhashim6_open_hadith",
            name = "mhashim6/Open-Hadith-Data",
            officialUrl = "https://github.com/mhashim6/Open-Hadith-Data",
            domain = "hadith",
            languages = "AR (avec et sans tashkeel, 9 recueils)",
            accessCategory = AccessCategory.DROITS_DISTINCTS,
            status = ProviderStatus.A_VERIFIER,
            license = "Licence à vérifier par fichier de recueil avant toute redistribution",
            allowOfflineCache = true,
            allowRedistribution = false,
            technicalNotes = "CSV avec/sans vocalisation, pertinent pour l'indexation de recherche arabe."
        ),
        ProviderEntry(
            id = "sehalhussain_hadith_dua",
            name = "sehalhussain/Hadith-Dua-assets",
            officialUrl = "https://github.com/sehalhussain/Hadith-Dua-assets",
            domain = "hadith",
            languages = "AR / EN (7 recueils + invocations)",
            accessCategory = AccessCategory.DROITS_DISTINCTS,
            status = ProviderStatus.A_VERIFIER,
            license = "Vérifier l'origine et la licence des traductions avant inclusion embarquée",
            allowOfflineCache = false,
            allowRedistribution = false,
            technicalNotes = "SQLite/JSON avec métadonnées de classement (grading)."
        ),

        // === BIBLIOTHÈQUES CLASSIQUES & NLP ===
        ProviderEntry(
            id = "openiti",
            name = "OpenITI Corpus",
            officialUrl = "https://openiti.org/",
            domain = "library",
            languages = "Arabe (et persan)",
            accessCategory = AccessCategory.TELECHARGEABLE_LIBRE,
            status = ProviderStatus.VALIDE,
            license = "CC BY-NC-SA 4.0 (usage non commercial avec attribution et partage identique)",
            allowOfflineCache = true,
            allowRedistribution = false,
            technicalNotes = "Textes Markdown mARkdown structurés ; à télécharger par œuvre uniquement."
        ),
        ProviderEntry(
            id = "shamela_mcp",
            name = "Al-Maktaba Al-Shamela (MCP officiel)",
            officialUrl = "https://shamela.ws/",
            domain = "library",
            languages = "Arabe",
            accessCategory = AccessCategory.CONSULTATION_EN_LIGNE,
            status = ProviderStatus.LIMITE,
            license = "Patrimoine classique libre, éditions critiques (tahqiq) soumises aux droits d'éditeurs",
            allowOfflineCache = false,
            allowRedistribution = false,
            technicalNotes = "Pas d'API REST publique ouverte ; point MCP officiel en lecture seule uniquement."
        ),
        ProviderEntry(
            id = "quran_nlp",
            name = "islamAndAi/QURAN-NLP",
            officialUrl = "https://github.com/islamAndAi/QURAN-NLP",
            domain = "knowledge_graph",
            languages = "AR / EN",
            accessCategory = AccessCategory.DROITS_DISTINCTS,
            status = ProviderStatus.A_VERIFIER,
            license = "Code Apache 2.0 ; données individuelles soumises à leurs sources (sources.md)",
            allowOfflineCache = false,
            allowRedistribution = false,
            technicalNotes = "Manifeste structuré utile comme référence NLP ; pas embarqué pour préserver la RAM."
        ),
        ProviderEntry(
            id = "semantic_hadith_kg",
            name = "A-Kamran/SemanticHadithKG",
            officialUrl = "https://github.com/A-Kamran/SemanticHadithKG",
            domain = "knowledge_graph",
            languages = "AR / EN (RDF / Ontologie)",
            accessCategory = AccessCategory.TELECHARGEABLE_LIBRE,
            status = ProviderStatus.VALIDE,
            license = "CC0 1.0 / CC BY 4.0 selon artefacts du dépôt",
            allowOfflineCache = false,
            allowRedistribution = true,
            technicalNotes = "Modèle sémantique RDF inspirant nos liens croisés Prophètes/Compagnons/Coran."
        ),
        ProviderEntry(
            id = "islamic_library_data",
            name = "mohammed-2-5/islamic-library-data",
            officialUrl = "https://github.com/mohammed-2-5/islamic-library-data",
            domain = "library",
            languages = "Arabe",
            accessCategory = AccessCategory.DROITS_DISTINCTS,
            status = ProviderStatus.A_VERIFIER,
            license = "Vérifier les droits de chaque ouvrage JSON avant redistribution",
            allowOfflineCache = true,
            allowRedistribution = false,
            technicalNotes = "Jeux JSON par CDN ; accès en ligne sur sélection utilisateur."
        ),

        // === AUDIO / PODCASTS ===
        ProviderEntry(
            id = "internet_archive_audio",
            name = "Internet Archive (Audio API publique)",
            officialUrl = "https://archive.org/",
            domain = "podcast",
            languages = "AR / FR / EN / multilingue",
            accessCategory = AccessCategory.API_GRATUITE,
            status = ProviderStatus.VALIDE,
            license = "Licence variable par item (Domaine public / CC / droits auteurs indiqués)",
            allowOfflineCache = true,
            allowRedistribution = false,
            technicalNotes = "Intégré via l'API JSON officielle (advancedsearch + metadata) avec lecture MP3 directe."
        ),
        ProviderEntry(
            id = "rss_podcasts_official",
            name = "Flux RSS officiels (Muslim Central, SeekersGuidance, Yaqeen)",
            officialUrl = "https://podcastindex.org/",
            domain = "podcast",
            languages = "AR / EN / FR",
            accessCategory = AccessCategory.CONSULTATION_EN_LIGNE,
            status = ProviderStatus.VALIDE,
            license = "Écoute personnelle conforme aux flux RSS publics ; pas de republication",
            allowOfflineCache = true,
            allowRedistribution = false,
            technicalNotes = "Parseur XML RSS 2.0 protégé XXE + HTTPS obligatoire + téléchargement WorkManager."
        ),

        // === RÉFÉRENCES ARCHITECTURALES OPEN SOURCE ===
        ProviderEntry(
            id = "quran_android",
            name = "quran/quran_android",
            officialUrl = "https://github.com/quran/quran_android",
            domain = "architecture",
            languages = "Multilingue",
            accessCategory = AccessCategory.CODE_OPEN_SOURCE,
            status = ProviderStatus.VALIDE,
            license = "Code open source (consulter LICENSE du dépôt)",
            allowOfflineCache = false,
            allowRedistribution = false,
            technicalNotes = "Référence architecturale Android pour Mushaf paginé et téléchargement audio."
        ),
        ProviderEntry(
            id = "adhan_android",
            name = "batoulapps/adhan-android",
            officialUrl = "https://github.com/batoulapps/adhan-android",
            domain = "prayer",
            languages = "N/A (bibliothèque Kotlin/Java)",
            accessCategory = AccessCategory.CODE_OPEN_SOURCE,
            status = ProviderStatus.VALIDE,
            license = "MIT",
            allowOfflineCache = true,
            allowRedistribution = true,
            technicalNotes = "Référence de calcul astronomique hors ligne des horaires de prière."
        ),
        ProviderEntry(
            id = "yasser_ishamela",
            name = "YasserCherfaoui/iShamela",
            officialUrl = "https://github.com/YasserCherfaoui/iShamela",
            domain = "architecture",
            languages = "Arabe (Flutter)",
            accessCategory = AccessCategory.CODE_OPEN_SOURCE,
            status = ProviderStatus.VALIDE,
            license = "MIT",
            allowOfflineCache = false,
            allowRedistribution = false,
            technicalNotes = "Référence UX pour lecture de bibliothèque islamique mobile."
        ),
        ProviderEntry(
            id = "warattil",
            name = "nresan/warattil",
            officialUrl = "https://github.com/nresan/warattil",
            domain = "architecture",
            languages = "Arabe",
            accessCategory = AccessCategory.CODE_OPEN_SOURCE,
            status = ProviderStatus.VALIDE,
            license = "MIT",
            allowOfflineCache = false,
            allowRedistribution = false,
            technicalNotes = "Référence minimaliste pour la lecture du Coran."
        ),
        ProviderEntry(
            id = "mihrab_hq",
            name = "MihrabHQ/Mihrab",
            officialUrl = "https://github.com/MihrabHQ/Mihrab",
            domain = "architecture",
            languages = "Multilingue",
            accessCategory = AccessCategory.CODE_OPEN_SOURCE,
            status = ProviderStatus.LIMITE,
            license = "AGPL-3.0 (copyleft fort — référence conceptuelle uniquement, aucun code copié)",
            allowOfflineCache = false,
            allowRedistribution = false,
            technicalNotes = "Aucun code AGPL intégré dans Bismillah."
        ),
        ProviderEntry(
            id = "quranhub_android",
            name = "QuranHub/quranhub-android",
            officialUrl = "https://github.com/QuranHub/quranhub-android",
            domain = "architecture",
            languages = "AR / EN",
            accessCategory = AccessCategory.CODE_OPEN_SOURCE,
            status = ProviderStatus.LIMITE,
            license = "GPL-3.0 (copyleft — référence conceptuelle uniquement, aucun code copié)",
            allowOfflineCache = false,
            allowRedistribution = false,
            technicalNotes = "Aucun code GPL intégré dans Bismillah."
        ),
    )

    fun validatedProviders(): List<ProviderEntry> = providers.filter { it.status == ProviderStatus.VALIDE }
    fun byDomain(domain: String): List<ProviderEntry> = providers.filter { it.domain == domain }
}
