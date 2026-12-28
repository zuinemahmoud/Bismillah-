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
    DROITS_DISTINCTS("Droits distincts (vérifier par œuvre)", "حقوق مستقلة لكل عمل");

    fun label(langCode: String): String = when (langCode) {
        "ar" -> labelAr
        "en" -> when (this) {
            API_GRATUITE -> "Free API"
            CONSULTATION_EN_LIGNE -> "Online browsing"
            TELECHARGEABLE_LIBRE -> "Free download"
            REDISTRIBUABLE -> "Redistributable (under license)"
            CODE_OPEN_SOURCE -> "Open source code (reference)"
            DROITS_DISTINCTS -> "Distinct rights (check per work)"
        }
        "es" -> when (this) {
            API_GRATUITE -> "API gratuita"
            CONSULTATION_EN_LIGNE -> "Consulta en línea"
            TELECHARGEABLE_LIBRE -> "Descarga libre"
            REDISTRIBUABLE -> "Redistribuible (según licencia)"
            CODE_OPEN_SOURCE -> "Código abierto (referencia)"
            DROITS_DISTINCTS -> "Derechos propios (verificar por obra)"
        }
        else -> labelFr
    }
}

enum class ProviderStatus(val labelFr: String, val labelAr: String) {
    VALIDE("VALIDÉ", "معتمد"),
    LIMITE("LIMITÉ", "محدود"),
    A_VERIFIER("À VÉRIFIER", "قيد التحقق"),
    INDISPONIBLE("INDISPONIBLE", "غير متاح");

    fun label(langCode: String): String = when (langCode) {
        "ar" -> labelAr
        "en" -> when (this) {
            VALIDE -> "VALIDATED"
            LIMITE -> "LIMITED"
            A_VERIFIER -> "TO VERIFY"
            INDISPONIBLE -> "UNAVAILABLE"
        }
        "es" -> when (this) {
            VALIDE -> "VALIDADO"
            LIMITE -> "LIMITADO"
            A_VERIFIER -> "POR VERIFICAR"
            INDISPONIBLE -> "NO DISPONIBLE"
        }
        else -> labelFr
    }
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
) {
    fun localizedName(langCode: String): String = if (langCode == "ar") {
        when (id) {
            "tanzil" -> "نص تنزيل للقرآن الكريم (حفص بالرسم العثماني)"
            "fawazahmed0_quran" -> "مدونة القراءات والروايات (ورش وقالون وغيرها)"
            "translation_fr_hamidullah" -> "الترجمة الفرنسية — د. محمد حميد الله"
            "translation_en_sahih" -> "الترجمة الإنجليزية — صحيح إنترناشيونال"
            "quran_com" -> "واجهة موقع القرآن الكريم (الإصدار الرابع)"
            "quranenc" -> "موسوعة ترجمات القرآن"
            "alquran_cloud" -> "سحابة القرآن ومواقيت الأذان"
            "mp3quran" -> "إذاعات وتلاوات القرآن الصوتية"
            "sunnah_com" -> "موسوعة السنة النبوية"
            "fawazahmed0_hadith" -> "واجهات بيانات الحديث النبوي"
            "ahmedbaset_hadith_json" -> "مدونة كتب الحديث التسعة والسبعة عشر"
            "mhashim6_open_hadith" -> "بيانات الحديث المفتوحة بالتشكيل ودونه"
            "sehalhussain_hadith_dua" -> "موسوعة الحديث والأدعية المأثورة"
            "openiti" -> "مدونة النصوص الإسلامية المفتوحة"
            "shamela_mcp" -> "المكتبة الشاملة (الواجهة الرسمية)"
            "quran_nlp" -> "مرجع معالجة اللغة القرآنية"
            "semantic_hadith_kg" -> "البيانات الدلالية للحديث النبوي"
            "islamic_library_data" -> "بيانات المكتبة الإسلامية المفتوحة"
            "internet_archive_audio" -> "الأرشيف المفتوح للصوتيات والكتب"
            "rss_podcasts_official" -> "التغذيات الصوتية الإسلامية الرسمية"
            "quran_android" -> "مرجع هندسي لمشروع مصحف مفتوح"
            "adhan_android" -> "مرجع الحساب الفلكي لمواقيت الصلاة"
            "yasser_ishamela" -> "مرجع واجهة قراءة المكتبة الإسلامية"
            "warattil" -> "مرجع مبسط لقراءة القرآن الكريم"
            "mihrab_hq" -> "مرجع معماري (للاطلاع المفهومي فقط)"
            "quranhub_android" -> "مرجع مفاهيمي لتنظيم المصحف (دون نسخ شيفرة)"
            "audio_quran_com" -> "خادم التلاوات الرسمي لموقع القرآن الكريم"
            "muslimcentral_com" -> "منصة المحاضرات والدروس الصوتية (مسلم سنترال)"
            "haramain_com" -> "أرشيف تسجيلات الحرمين الشريفين"
            "muwatta_audio" -> "دروس وتسجيلات صوتية لموقع الموطأ"
            else -> "مصدر إسلامي موثق"
        }
    } else {
        name
    }

    fun localizedDomain(langCode: String): String = when (langCode) {
        "ar" -> when (domain) {
            "quran" -> "القرآن الكريم"
            "hadith" -> "الحديث الشريف"
            "tafsir" -> "التفسير"
            "library" -> "المكتبة التراثية"
            "audio" -> "الصوتيات والتلاوات"
            "podcast" -> "الدروس والصوتيات"
            "knowledge_graph" -> "الروابط المعرفية"
            "prayer" -> "مواقيت الصلاة"
            else -> "مرجع معماري"
        }
        "en" -> when (domain) {
            "quran" -> "Quran"
            "hadith" -> "Hadith"
            "tafsir" -> "Tafsir"
            "library" -> "Classical Library"
            "audio" -> "Audio"
            "podcast" -> "Podcasts"
            "knowledge_graph" -> "Knowledge Graph"
            "prayer" -> "Prayer"
            else -> "Architecture"
        }
        "es" -> when (domain) {
            "quran" -> "Corán"
            "hadith" -> "Hadiz"
            "tafsir" -> "Tafsir"
            "library" -> "Biblioteca clásica"
            "audio" -> "Audio"
            "podcast" -> "Podcasts"
            "knowledge_graph" -> "Grafo de conocimiento"
            "prayer" -> "Oración"
            else -> "Arquitectura"
        }
        else -> when (domain) {
            "quran" -> "Coran"
            "hadith" -> "Hadith"
            "tafsir" -> "Tafsir"
            "library" -> "Bibliothèque"
            "audio" -> "Audio"
            "podcast" -> "Podcasts"
            "knowledge_graph" -> "Graphe de savoir"
            "prayer" -> "Prière"
            else -> "Architecture"
        }
    }

    fun localizedLicense(langCode: String): String = if (langCode == "ar") {
        when (accessCategory) {
            AccessCategory.REDISTRIBUABLE -> "رخصة مفتوحة مع حفظ النص الأصلي وذكر المصدر"
            AccessCategory.TELECHARGEABLE_LIBRE -> "مصدر حر للتحميل والاستعمال غير التجاري وفق شروط المصدر"
            AccessCategory.API_GRATUITE -> "واجهة برمجية مجانية للاستعمال الشخصي والتعليمي مع حفظ النسبة"
            AccessCategory.CONSULTATION_EN_LIGNE -> "متاح للمطالعة والاستماع العام عبر الإنترنت دون إعادة نشر"
            AccessCategory.CODE_OPEN_SOURCE -> "مرجع مفتوح المصدر للاسترشاد دون تضمين شيفرات مقيدة"
            AccessCategory.DROITS_DISTINCTS -> "حقوق النشر مستقلة لكل مصنف وتُراعى شروط الناشر"
        }
    } else {
        license
    }

    fun localizedNotes(langCode: String): String = if (langCode == "ar") {
        buildString {
            append(localizedDomain(langCode))
            append(" · ")
            append(if (allowOfflineCache) "يدعم الحفظ المحلي دون اتصال" else "تصفح مباشر عند الاتصال")
        }
    } else {
        technicalNotes
    }
}

/**
 * Registre centralisé des sources, API publiques et dépôts GitHub audités pour Bismillah.
 * Aucun dépôt ni contenu n'est redistribué en dehors des termes de sa licence.
 */
object SourceLicenseRegistry {

    val providers: List<ProviderEntry> = listOf(
        // === CORAN & TAFSIR ===
        ProviderEntry(
            id = "tanzil",
            name = "Tanzil Quran Text (Hafs Uthmani)",
            officialUrl = "https://tanzil.net/",
            domain = "quran",
            languages = "Arabe (Hafs Uthmani, 604 pages Médine)",
            accessCategory = AccessCategory.REDISTRIBUABLE,
            status = ProviderStatus.VALIDE,
            license = "CC BY 3.0 — copie strictement verbatim sans altération, attribution Tanzil Project + lien https://tanzil.net",
            allowOfflineCache = true,
            allowRedistribution = true,
            technicalNotes = "Corpus Hafs embarqué dans quran_hafs.json.gz avec métadonnées de pages 1..604, juz, hizb et sajda vérifiées.",
            lastVerifiedDate = "2026-12-22",
        ),
        ProviderEntry(
            id = "fawazahmed0_quran",
            name = "fawazahmed0/quran-api (Warsh & Qira'at)",
            officialUrl = "https://github.com/fawazahmed0/quran-api",
            domain = "quran",
            languages = "Arabe (Warsh, Qaloon, Shu'ba, Doori, Soosi, Bazzi, Qumbul)",
            accessCategory = AccessCategory.TELECHARGEABLE_LIBRE,
            status = ProviderStatus.VALIDE,
            license = "Dépôt Unlicense ; texte amont attribué au Complexe du Roi Fahd (qurancomplex.gov.sa)",
            allowOfflineCache = true,
            allowRedistribution = true,
            technicalNotes = "Commit figé 93e6f64925ae76273520d636fcaaf061129f2316. Corpus Warsh séparé (quran_warsh.json.gz) sans numéros de pages officiels Warsh ; la pagination Hafs n'y est jamais appliquée.",
            lastVerifiedDate = "2026-12-22",
        ),
        ProviderEntry(
            id = "translation_fr_hamidullah",
            name = "Traduction française — Dr. Muhammad Hamidullah",
            officialUrl = "https://alquran.cloud/",
            domain = "quran",
            languages = "Français (6 236 versets alignés sur numérotation Hafs)",
            accessCategory = AccessCategory.DROITS_DISTINCTS,
            status = ProviderStatus.LIMITE,
            license = "Droits éditoriaux réservés selon révisions (1959 Léturmy / éditions révisées Complexe Roi Fahd). Usage personnel et éducatif avec attribution uniquement — redistribution commerciale non autorisée.",
            allowOfflineCache = true,
            allowRedistribution = false,
            technicalNotes = "Embarquée à titre d'aide à la compréhension via Al-Quran Cloud (fr.hamidullah) ; droits de republication commerciale à confirmer auprès des ayants droit.",
            lastVerifiedDate = "2026-12-22",
        ),
        ProviderEntry(
            id = "translation_en_sahih",
            name = "Traduction anglaise — Saheeh International",
            officialUrl = "https://alquran.cloud/",
            domain = "quran",
            languages = "Anglais (6 236 versets alignés sur numérotation Hafs)",
            accessCategory = AccessCategory.DROITS_DISTINCTS,
            status = ProviderStatus.LIMITE,
            license = "Dar Abul-Qasim (1997) : copie verbatim sans modification, attribution requise et notification à l'éditeur selon éditions imprimées. Redistribution libre non revendiquée.",
            allowOfflineCache = true,
            allowRedistribution = false,
            technicalNotes = "Embarquée via Al-Quran Cloud (en.sahih) avec conservation intégrale et référence explicite à Saheeh International.",
            lastVerifiedDate = "2026-12-22",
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
        ProviderEntry(
            id = "audio_quran_com",
            name = "Audio.Quran.com (Quran Foundation CDN)",
            officialUrl = "https://audio.quran.com/",
            domain = "audio",
            languages = "Arabe (récitateurs & riwayat officiels)",
            accessCategory = AccessCategory.API_GRATUITE,
            status = ProviderStatus.VALIDE,
            license = "Droits distincts par récitateur/éditeur — écoute personnelle uniquement ; gratuit ≠ redistribuable.",
            allowOfflineCache = true,
            allowRedistribution = false,
            technicalNotes = "Catalogue audio officiel associé à quran.com ; mise en cache locale privée sur demande explicite.",
            lastVerifiedDate = "2026-12-27",
        ),
        ProviderEntry(
            id = "muslimcentral_com",
            name = "Muslim Central (Lectures & Khutbas)",
            officialUrl = "https://muslimcentral.com/",
            domain = "podcast",
            languages = "EN / AR (intervenants internationaux)",
            accessCategory = AccessCategory.CONSULTATION_EN_LIGNE,
            status = ProviderStatus.VALIDE,
            license = "Écoute personnelle via flux RSS officiels ; droits appartenant à chaque intervenant — pas de redistribution.",
            allowOfflineCache = true,
            allowRedistribution = false,
            technicalNotes = "Flux RSS officiels distincts par conférencier ; aucun hébergement tiers.",
            lastVerifiedDate = "2026-12-27",
        ),
        ProviderEntry(
            id = "haramain_com",
            name = "Haramain Recordings (haramain.com)",
            officialUrl = "https://haramain.com/",
            domain = "audio",
            languages = "Arabe (Masjid al-Haram & Masjid an-Nabawi)",
            accessCategory = AccessCategory.CONSULTATION_EN_LIGNE,
            status = ProviderStatus.LIMITE,
            license = "Droits d'enregistrement à vérifier par khutba/récitation ; gratuit ≠ redistribuable.",
            allowOfflineCache = false,
            allowRedistribution = false,
            technicalNotes = "Référence pour les prières et khutbas des deux Saintes Mosquées ; aucun audio non licencié embarqué.",
            lastVerifiedDate = "2026-12-27",
        ),
        ProviderEntry(
            id = "muwatta_audio",
            name = "Muwatta Audio (muwatta.com/audio)",
            officialUrl = "https://muwatta.com/audio",
            domain = "podcast",
            languages = "AR / EN (cours & études classiques)",
            accessCategory = AccessCategory.DROITS_DISTINCTS,
            status = ProviderStatus.A_VERIFIER,
            license = "Droits distincts par cours et conférencier — vérifier l'autorisation avant téléchargement hors ligne.",
            allowOfflineCache = false,
            allowRedistribution = false,
            technicalNotes = "Référence d'enseignements classiques référencée pour consultation externe jusqu'à confirmation de licence.",
            lastVerifiedDate = "2026-12-27",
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

    val lot7AuthorizedIds: Set<String> = setOf(
        "quran_com", "audio_quran_com", "sunnah_com", "muslimcentral_com",
        "haramain_com", "muwatta_audio", "internet_archive_audio"
    )

    fun lot7AuthorizedSources(): List<ProviderEntry> = providers.filter { it.id in lot7AuthorizedIds }

    fun redistributionPrinciple(langCode: String): String = when (langCode) {
        "ar" -> "المجاني لا يعني قابلية إعادة التوزيع: كل مادة صوتية أو نصية تخضع لترخيص ناشرها، وبصمة التحقق المحلية تثبت سلامة الملف على الجهاز فقط لا مصدره القانوني."
        "en" -> "Free does not mean redistributable: every recording, book, tafsir or hadith follows its publisher's license. Local SHA-256 hashes verify file integrity on disk, not redistribution rights."
        "es" -> "Gratis no significa redistribuible: cada grabación, libro o tafsir sigue la licencia de su editor. El hash SHA-256 local solo verifica la integridad del archivo en el dispositivo."
        else -> "Gratuit ne veut pas dire redistribuable : chaque récitation, cours, livre, tafsir ou hadith dépend de la licence de son éditeur. L'empreinte SHA-256 locale prouve l'intégrité du fichier sur l'appareil, pas les droits de redistribution."
    }
}
