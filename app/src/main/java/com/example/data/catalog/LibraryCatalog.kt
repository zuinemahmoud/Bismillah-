package com.example.data.catalog

import com.example.data.local.LibraryBookEntity
import com.example.data.local.LibraryChapterEntity
import com.example.i18n.AppLanguage

data class LibraryCategoryInfo(
    val id: String,
    val labelAr: String,
    val labelFr: String,
    val labelEn: String,
) {
    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> labelAr
        AppLanguage.FR -> labelFr
        AppLanguage.EN -> labelEn
        AppLanguage.ES -> when (id) {
            "quran_sciences" -> "Corán y ciencias"
            "tafsir" -> "Tafsir"
            "hadith" -> "Hadiz"
            "hadith_sciences" -> "Ciencias del hadiz"
            "fiqh" -> "Fiqh"
            "aqida" -> "Aqida"
            "sira_history" -> "Sira e historia"
            "biographies" -> "Biografías"
            "arabic_lang" -> "Lengua árabe"
            "grammar" -> "Gramática y morfología"
            "literature" -> "Literatura árabe"
            "spirituality" -> "Espiritualidad y ética"
            "dictionaries" -> "Diccionarios"
            else -> "Obras de referencia"
        }
    }
}

data class LibrarySourceInfo(
    val id: String,
    val name: String,
    val officialUrl: String,
    val contentType: String,
    val languages: String,
    val formats: String,
    val accessMethod: String,
    val license: String,
    val allowDownload: Boolean,
    val allowOffline: Boolean,
    val allowRedistribution: String,
    val technicalLimits: String,
    val integrationMethod: String,
) {
    fun localizedName(lang: AppLanguage): String = if (lang == AppLanguage.AR) {
        when (id) {
            "shamela" -> "المكتبة الشاملة"
            "openiti" -> "مبادرة النصوص الإسلامية المفتوحة"
            "archive" -> "أرشيف الإنترنت المفتوح"
            "wikisource" -> "ويكي مصدر العربي"
            "quranic_corpus" -> "المدونة الصرفية للقرآن الكريم"
            "rafiq_core" -> "بسم الله — الكتب المدمجة"
            else -> name
        }
    } else name

    fun localizedContentType(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> when (id) {
            "shamela" -> "أمهات كتب التفسير والحديث والفقه واللغة والتاريخ"
            "openiti" -> "مدونة رقمية للنصوص الإسلامية والعربية التراثية"
            "archive" -> "مصورات الكتب التراثية والمخطوطات والطبعات الحرة"
            "wikisource" -> "نصوص تراثية محققة ومفتوحة المصدر"
            "quranic_corpus" -> "الصرف والإعراب وشجرة الجمل ومعاني المفردات القرآنية"
            else -> "مقتطفات موثقة وملخصات تعليمية في الملك العام"
        }
        AppLanguage.ES -> when (id) {
            "shamela" -> "Obras clásicas islámicas, tafsir, hadiz, fiqh, lengua e historia"
            "openiti" -> "Corpus académico abierto de textos islámicos y árabes clásicos"
            "archive" -> "Obras digitalizadas, manuscritos y ediciones de acceso abierto"
            "wikisource" -> "Textos clásicos libres revisados de forma colaborativa"
            "quranic_corpus" -> "Morfología, lemas, sintaxis y ontología del Corán"
            else -> "Extractos verificados y síntesis educativas de dominio público"
        }
        else -> contentType
    }

    fun localizedLanguages(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> when (id) {
            "shamela" -> "العربية"
            "openiti" -> "العربية والفارسية"
            "quranic_corpus" -> "العربية والإنجليزية"
            else -> "العربية والفرنسية والإنجليزية"
        }
        AppLanguage.ES -> when (id) {
            "shamela" -> "Árabe"
            "openiti" -> "Árabe, Persa"
            "quranic_corpus" -> "Árabe, Inglés"
            else -> "Árabe, Francés, Inglés"
        }
        else -> languages
    }

    fun localizedFormats(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> when (id) {
            "shamela" -> "قواعد بيانات محلية وصيغ الشاملة"
            "openiti" -> "نصوص مرقّمة وبيانات وصفية"
            "archive" -> "مستندات مصوّرة وكتب إلكترونية ونصوص"
            "wikisource" -> "صفحات ويب ونصوص وكتب إلكترونية"
            "quranic_corpus" -> "بيانات صرفية مجدولة"
            else -> "قاعدة محلية مفهرسة دون اتصال"
        }
        else -> formats
    }

    fun localizedLicense(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> when (id) {
            "shamela" -> "نصوص التراث في الملك العام مع احترام حقوق التحقيق للطبعات الحديثة"
            "openiti" -> "وصول مفتوح وفق رخصة كل ملف"
            "archive" -> "تختلف الرخصة حسب كل كتاب ويجب التحقق منها"
            "wikisource" -> "رخصة مشاع إبداعي والملك العام"
            "quranic_corpus" -> "رخصة مفتوحة مع الإشارة إلى المصدر دون تعديل"
            else -> "ملك عام وتلخيص تعليمي موثّق"
        }
        AppLanguage.ES -> when (id) {
            "shamela" -> "Patrimonio clásico en dominio público; ediciones modernas sujetas a derechos"
            "openiti" -> "Acceso abierto / licencias Creative Commons por archivo"
            "archive" -> "Variable según cada documento (verificación obligatoria)"
            "wikisource" -> "CC BY-SA 4.0 / Dominio público"
            "quranic_corpus" -> "GNU GPL — atribución obligatoria y enlace"
            else -> "Dominio público / síntesis educativa verificada"
        }
        else -> license
    }
}

object LibraryCatalog {

    val categories: List<LibraryCategoryInfo> = listOf(
        LibraryCategoryInfo("quran_sciences", "القرآن وعلومه", "Coran et sciences", "Quran & Sciences"),
        LibraryCategoryInfo("tafsir", "التفسير", "Tafsir", "Tafsir"),
        LibraryCategoryInfo("hadith", "الحديث النبوي", "Hadith", "Hadith"),
        LibraryCategoryInfo("hadith_sciences", "علوم الحديث", "Sciences du hadith", "Hadith Sciences"),
        LibraryCategoryInfo("fiqh", "الفقه", "Fiqh", "Fiqh"),
        LibraryCategoryInfo("aqida", "العقيدة", "Aqida", "Aqida"),
        LibraryCategoryInfo("sira_history", "السيرة والتاريخ", "Sira et histoire", "Sira & History"),
        LibraryCategoryInfo("biographies", "التراجم والسير", "Biographies", "Biographies"),
        LibraryCategoryInfo("arabic_lang", "اللغة العربية", "Langue arabe", "Arabic Language"),
        LibraryCategoryInfo("grammar", "النحو والصرف", "Grammaire et morphologie", "Grammar & Morphology"),
        LibraryCategoryInfo("literature", "الأدب العربي", "Littérature arabe", "Arabic Literature"),
        LibraryCategoryInfo("spirituality", "الرقائق والأخلاق", "Spiritualité et éthique", "Spirituality & Ethics"),
        LibraryCategoryInfo("dictionaries", "المعاجم والموسوعات", "Dictionnaires", "Dictionaries"),
        LibraryCategoryInfo("reference", "المراجع العامة", "Ouvrages de référence", "Reference Works"),
    )

    val sources: List<LibrarySourceInfo> = listOf(
        LibrarySourceInfo(
            id = "shamela",
            name = "Al-Maktaba Al-Shamela (المكتبة الشاملة)",
            officialUrl = "https://shamela.ws/",
            contentType = "Ouvrages classiques islamiques, tafsir, hadith, fiqh, langue et histoire",
            languages = "Arabe",
            formats = "SQLite (.db/.sqlite), formats internes Shamela v4",
            accessMethod = "Pas d'API REST publique ouverte ; point MCP officiel en lecture seule (https://mcp.shamela.ws) ; logiciel officiel",
            license = "Patrimoine classique (domaine public) mais éditions critiques modernes (Tahqiq) protégées par leurs éditeurs",
            allowDownload = false,
            allowOffline = true,
            allowRedistribution = "Conditionnelle — non redistribuable en bloc sans accord éditeur",
            technicalLimits = "Pas de REST public ; droits distincts entre texte ancien et édition moderne annotée",
            integrationMethod = "Catalogue + liens officiels shamela.ws + import local par l'utilisateur de fichiers légalement obtenus"
        ),
        LibrarySourceInfo(
            id = "openiti",
            name = "OpenITI (Open Islamicate Texts Initiative)",
            officialUrl = "https://openiti.org/",
            contentType = "Corpus académique ouvert de textes islamiques et arabes prémodernes",
            languages = "Arabe, Persan",
            formats = "OpenITI mARkdown (.mARkdown / .txt), métadonnées YAML/TSV",
            accessMethod = "Dépôts GitHub OpenITI/RELEASE et Zenodo",
            license = "Accès ouvert / licences Creative Commons selon les fichiers (ex. CC BY-NC-SA)",
            allowDownload = true,
            allowOffline = true,
            allowRedistribution = "Oui avec attribution URI CTS et respect de la licence de chaque fichier",
            technicalLimits = "Fichiers volumineux si téléchargés en bloc ; parseur mARkdown nécessaire",
            integrationMethod = "Parseur natif OpenITI mARkdown intégré + import local / téléchargement ciblé"
        ),
        LibrarySourceInfo(
            id = "archive",
            name = "Internet Archive",
            officialUrl = "https://archive.org/",
            contentType = "Numérisations d'ouvrages anciens, manuscrits et éditions libres",
            languages = "Arabe, Français, Anglais",
            formats = "PDF, EPUB, TXT, HTML, JSON (métadonnées)",
            accessMethod = "API publique métadonnées & téléchargement par élément vérifié",
            license = "Variable selon chaque document (vérification individuelle obligatoire)",
            allowDownload = true,
            allowOffline = true,
            allowRedistribution = "Uniquement pour les éléments explicitement Domaine Public / CC",
            technicalLimits = "PDF numérisés parfois lourds pour 4 Go RAM ; OCR variable",
            integrationMethod = "Catalogue de références vérifiées + lecture PDF paginée / import local sécurisé"
        ),
        LibrarySourceInfo(
            id = "wikisource",
            name = "Wikisource (ويكي مصدر)",
            officialUrl = "https://ar.wikisource.org/",
            contentType = "Textes classiques libres et relus collaborativement",
            languages = "Arabe, Français, Anglais",
            formats = "HTML, TXT, EPUB, API MediaWiki JSON",
            accessMethod = "API MediaWiki / liens officiels",
            license = "CC BY-SA 4.0 / Domaine public",
            allowDownload = true,
            allowOffline = true,
            allowRedistribution = "Oui sous CC BY-SA 4.0 avec attribution",
            technicalLimits = "Couverture partielle des grands traités",
            integrationMethod = "Liens officiels + support natif EPUB/HTML/TXT importé"
        ),
        LibrarySourceInfo(
            id = "quranic_corpus",
            name = "Quranic Arabic Corpus",
            officialUrl = "https://corpus.quran.com/",
            contentType = "Morphologie, lemmes, syntaxe (treebank) et ontologie du Coran",
            languages = "Arabe, Anglais",
            formats = "Données tabulaires / XML dérivés, API Java héritée",
            accessMethod = "Téléchargement officiel sur corpus.quran.com (pas d'API REST officielle)",
            license = "GNU GPL — attribution et lien obligatoire, pas de modification du corpus source",
            allowDownload = false,
            allowOffline = true,
            allowRedistribution = "Verbatim uniquement sous GNU GPL avec attribution explicite",
            technicalLimits = "Téléchargement officiel conditionné à une vérification par email",
            integrationMethod = "Fiche de référence officielle + lien vers corpus.quran.com"
        ),
        LibrarySourceInfo(
            id = "rafiq_core",
            name = "Bismillah — Synthèses & Classiques Libres",
            officialUrl = "https://tanzil.net/",
            contentType = "Extraits vérifiés et synthèses éducatives du domaine public",
            languages = "Arabe, Français, Anglais",
            formats = "Base locale Room indexée",
            accessMethod = "Inclus hors ligne dans l'application",
            license = "Domaine public classique / synthèse éducative vérifiée",
            allowDownload = true,
            allowOffline = true,
            allowRedistribution = "Oui avec mention de source",
            technicalLimits = "Format synthétique léger adapté aux appareils 4 Go RAM",
            integrationMethod = "Préchargé hors ligne et indexé dans la recherche"
        ),
    )

    fun seedBooks(): List<LibraryBookEntity> = listOf(
        // Bundled offline public-domain starter works (lightweight & immediately readable)
        LibraryBookEntity(
            id = "book_nawawi_40",
            titleAr = "الأربعون النووية",
            titleLatin = "Les 40 Hadiths d'An-Nawawi",
            authorAr = "الإمام يحيى بن شرف النووي (ت 676 هـ)",
            authorLatin = "Imam An-Nawawi (d. 676 H)",
            category = "hadith",
            language = "ar/fr",
            sourceId = "rafiq_core",
            sourceName = "Patrimoine classique libre (Bismillah)",
            edition = "Sélection fondamentale hors ligne",
            officialUrl = "https://shamela.ws/",
            license = "Domaine public (texte classique)",
            rightsNote = "Œuvre classique du XIIIe siècle. Synthèse bilingue incluse hors ligne.",
            accessType = "OFFLINE_BUNDLED",
            format = "JSON",
            description = "Recueil incontournable des hadiths fondateurs de l'Islam (intention, piliers, foi, éthique et comportement).",
            totalChapters = 4,
            isDownloaded = true,
            isFavorite = true
        ),
        LibraryBookEntity(
            id = "book_ajurrumiyyah",
            titleAr = "متن الآجرومية في النحو",
            titleLatin = "Al-Ajurrumiyyah (Grammaire arabe)",
            authorAr = "ابن آجروم الصنهاجي الفاسي (ت 723 هـ)",
            authorLatin = "Ibn Ajurrum al-Fasi (d. 723 H)",
            category = "grammar",
            language = "ar/fr",
            sourceId = "rafiq_core",
            sourceName = "Patrimoine marocain & classique libre",
            edition = "Introduction et chapitres clés",
            officialUrl = "https://ar.wikisource.org/",
            license = "Domaine public (texte classique)",
            rightsNote = "Célèbre abrégé de grammaire composé à Fès (Maroc).",
            accessType = "OFFLINE_BUNDLED",
            format = "JSON",
            description = "Traité classique de grammaire arabe (Nahw) étudié dans les mosquées et universités du Maroc (Al-Qarawiyyin).",
            totalChapters = 3,
            isDownloaded = true
        ),
        LibraryBookEntity(
            id = "book_aqida_usul",
            titleAr = "مبادئ العقيدة والأخلاق الإسلامية",
            titleLatin = "Fondements de la Aqida et de l'Éthique",
            authorAr = "نصوص مختارة من القرآن والسنة الصحيحة",
            authorLatin = "Synthèse documentaire vérifiée",
            category = "aqida",
            language = "ar/fr",
            sourceId = "rafiq_core",
            sourceName = "Bismillah — Patrimoine classique",
            edition = "Édition éducative hors ligne",
            officialUrl = "https://tanzil.net/",
            license = "Domaine public / éducatif",
            rightsNote = "Basé uniquement sur des versets et hadiths authentifiés cités.",
            accessType = "OFFLINE_BUNDLED",
            format = "JSON",
            description = "Repères structurés sur les six piliers de la foi, la sincérité (Ikhlas) et le bon comportement.",
            totalChapters = 2,
            isDownloaded = true
        ),
        // Shamela & partner catalog entries (official links + local import — no unauthorized redistribution)
        LibraryBookEntity(
            id = "shamela_ibn_kathir",
            titleAr = "تفسير القرآن العظيم (ابن كثير)",
            titleLatin = "Tafsir al-Qur'an al-'Azim (Ibn Kathir)",
            authorAr = "الحافظ إسماعيل بن كثير (ت 774 هـ)",
            authorLatin = "Ibn Kathir (d. 774 H)",
            category = "tafsir",
            language = "ar",
            sourceId = "shamela",
            sourceName = "Al-Maktaba Al-Shamela",
            edition = "Référence catalogue (import local possible)",
            officialUrl = "https://shamela.ws/",
            license = "Texte classique public / édition critique soumise aux droits éditeur",
            rightsNote = "Consultable sur shamela.ws ou via import local d'un fichier légalement obtenu (EPUB/PDF/TXT/OpenITI).",
            accessType = "ONLINE_ONLY",
            format = "REFERENCE",
            description = "L'un des commentaires coraniques les plus cités, basé sur le Coran, la Sunna et les paroles des Compagnons."
        ),
        LibraryBookEntity(
            id = "shamela_tabari",
            titleAr = "جامع البيان عن تأويل آي القرآن",
            titleLatin = "Jami' al-Bayan (At-Tabari)",
            authorAr = "محمد بن جرير الطبري (ت 310 هـ)",
            authorLatin = "Imam At-Tabari (d. 310 H)",
            category = "tafsir",
            language = "ar",
            sourceId = "shamela",
            sourceName = "Al-Maktaba Al-Shamela",
            edition = "Référence catalogue",
            officialUrl = "https://shamela.ws/",
            license = "Texte classique public / droits éditeur sur la vérification",
            rightsNote = "Ouvrir via le site officiel shamela.ws ou importer votre copie locale autorisée.",
            accessType = "ONLINE_ONLY",
            format = "REFERENCE",
            description = "Monument encyclopédique du tafsir par narration (bi-l-ma'thur)."
        ),
        LibraryBookEntity(
            id = "shamela_qurtubi",
            titleAr = "الجامع لأحكام القرآن (القرطبي)",
            titleLatin = "Al-Jami' li-Ahkam al-Qur'an (Al-Qurtubi)",
            authorAr = "محمد بن أحمد القرطبي (ت 671 هـ)",
            authorLatin = "Al-Qurtubi (d. 671 H)",
            category = "fiqh",
            language = "ar",
            sourceId = "shamela",
            sourceName = "Al-Maktaba Al-Shamela",
            edition = "Référence catalogue",
            officialUrl = "https://shamela.ws/",
            license = "Texte classique public / droits éditeur sur la vérification",
            rightsNote = "Consultable officiellement sur shamela.ws ou importable localement.",
            accessType = "ONLINE_ONLY",
            format = "REFERENCE",
            description = "Référence majeure en exégèse juridique malikite et comparée."
        ),
        LibraryBookEntity(
            id = "shamela_muwatta",
            titleAr = "موطأ الإمام مالك",
            titleLatin = "Al-Muwatta (Imam Malik)",
            authorAr = "الإمام مالك بن أنس (ت 179 هـ)",
            authorLatin = "Imam Malik ibn Anas (d. 179 H)",
            category = "hadith",
            language = "ar",
            sourceId = "shamela",
            sourceName = "Al-Maktaba Al-Shamela",
            edition = "Référence catalogue (tradition malikite)",
            officialUrl = "https://shamela.ws/",
            license = "Texte classique public / vérifier l'édition importée",
            rightsNote = "Pilier de l'école malikite au Maroc. Accès officiel shamela.ws ou import local.",
            accessType = "ONLINE_ONLY",
            format = "REFERENCE",
            description = "Premier grand recueil de hadiths et de pratique juridique de Médine."
        ),
        LibraryBookEntity(
            id = "shamela_nukhbat",
            titleAr = "نخبة الفكر في مصطلح أهل الأثر",
            titleLatin = "Nukhbat al-Fikar (Sciences du Hadith)",
            authorAr = "الحافظ ابن حجر العسقلاني (ت 852 هـ)",
            authorLatin = "Ibn Hajar al-'Asqalani (d. 852 H)",
            category = "hadith_sciences",
            language = "ar",
            sourceId = "shamela",
            sourceName = "Al-Maktaba Al-Shamela",
            edition = "Référence catalogue",
            officialUrl = "https://shamela.ws/",
            license = "Texte classique public / vérifier l'édition",
            rightsNote = "Consultable sur shamela.ws ou import local autorisé.",
            accessType = "ONLINE_ONLY",
            format = "REFERENCE",
            description = "Précis fondamental de terminologie et classification des hadiths."
        ),
        LibraryBookEntity(
            id = "openiti_sira_ibn_hisham",
            titleAr = "السيرة النبوية لابن هشام",
            titleLatin = "As-Sirah an-Nabawiyyah (Ibn Hisham)",
            authorAr = "عبد الملك بن هشام (ت 218 هـ)",
            authorLatin = "Ibn Hisham (d. 218 H)",
            category = "sira_history",
            language = "ar",
            sourceId = "openiti",
            sourceName = "OpenITI Corpus",
            edition = "Format OpenITI mARkdown (URI CTS)",
            officialUrl = "https://openiti.org/",
            license = "Open Access (voir licence du fichier OpenITI)",
            rightsNote = "Supporte l'import direct des fichiers .mARkdown ou .txt OpenITI dans Bismillah.",
            accessType = "ONLINE_ONLY",
            format = "OPENITI_MD",
            description = "Source historique classique de la vie du Prophète ﷺ, disponible dans le corpus académique OpenITI."
        ),
        LibraryBookEntity(
            id = "openiti_siyar",
            titleAr = "سير أعلام النبلاء",
            titleLatin = "Siyar A'lam an-Nubala (Adh-Dhahabi)",
            authorAr = "شمس الدين الذهبي (ت 748 هـ)",
            authorLatin = "Adh-Dhahabi (d. 748 H)",
            category = "biographies",
            language = "ar",
            sourceId = "openiti",
            sourceName = "OpenITI Corpus",
            edition = "Index OpenITI / Shamela",
            officialUrl = "https://openiti.org/",
            license = "Open Access académique",
            rightsNote = "Très volumineux : privilégier la lecture chapitre par chapitre ou import local partiel.",
            accessType = "ONLINE_ONLY",
            format = "OPENITI_MD",
            description = "Grande encyclopédie biographique des savants et figures majeures de l'histoire islamique."
        ),
        LibraryBookEntity(
            id = "archive_riyad",
            titleAr = "رياض الصالحين",
            titleLatin = "Riyad as-Salihin",
            authorAr = "الإمام النووي (ت 676 هـ)",
            authorLatin = "Imam An-Nawawi (d. 676 H)",
            category = "spirituality",
            language = "ar/fr",
            sourceId = "archive",
            sourceName = "Internet Archive (vérifier la licence)",
            edition = "Référence catalogue",
            officialUrl = "https://archive.org/",
            license = "Variable par édition — importer uniquement une version libre/autorisée",
            rightsNote = "Bismillah ne redistribue aucune édition moderne protégée.",
            accessType = "ONLINE_ONLY",
            format = "PDF",
            description = "Anthologie de versets et hadiths sur la spiritualité, l'éthique et la réforme du cœur."
        ),
        LibraryBookEntity(
            id = "wikisource_lisan",
            titleAr = "لسان العرب (مرجع معجمي)",
            titleLatin = "Lisan al-'Arab (Dictionnaire arabe)",
            authorAr = "ابن منظور (ت 711 هـ)",
            authorLatin = "Ibn Manzur (d. 711 H)",
            category = "dictionaries",
            language = "ar",
            sourceId = "wikisource",
            sourceName = "Wikisource Arabe",
            edition = "Référence CC BY-SA / Domaine public",
            officialUrl = "https://ar.wikisource.org/",
            license = "CC BY-SA 4.0 / Domaine public",
            rightsNote = "Dictionnaire classique de référence pour les racines arabes.",
            accessType = "ONLINE_ONLY",
            format = "HTML",
            description = "Monument lexicographique de la langue arabe classique."
        ),
        LibraryBookEntity(
            id = "corpus_quran_morph",
            titleAr = "المدونة الصرفية للقرآن الكريم",
            titleLatin = "Quranic Arabic Corpus (Morphologie)",
            authorAr = "مشروع جامعة ليدز",
            authorLatin = "Quranic Arabic Corpus Project",
            category = "quran_sciences",
            language = "ar/en",
            sourceId = "quranic_corpus",
            sourceName = "Quranic Arabic Corpus",
            edition = "v0.4 (Référence officielle)",
            officialUrl = "https://corpus.quran.com/",
            license = "GNU GPL (attribution obligatoire, sans modification)",
            rightsNote = "Lien direct officiel — téléchargement non redistribué automatiquement.",
            accessType = "ONLINE_ONLY",
            format = "XML",
            description = "Analyse morphologique, grammaticale (treebank) et ontologie linguistique du Coran."
        ),
        LibraryBookEntity(
            id = "wikisource_maqamat",
            titleAr = "الأدب العربي الكلاسيكي (مراجع)",
            titleLatin = "Anthologie de littérature arabe classique",
            authorAr = "مؤلفون كلاسيكيون",
            authorLatin = "Classical Arabic Authors",
            category = "literature",
            language = "ar",
            sourceId = "wikisource",
            sourceName = "Wikisource Arabe",
            edition = "Catalogue libre",
            officialUrl = "https://ar.wikisource.org/",
            license = "CC BY-SA 4.0 / Domaine public",
            rightsNote = "Compatible avec l'import local EPUB, TXT ou HTML.",
            accessType = "ONLINE_ONLY",
            format = "EPUB",
            description = "Œuvres littéraires arabes libres de droits (prose classique, rhétorique et éthique)."
        ),
        LibraryBookEntity(
            id = "shamela_arabic_ref",
            titleAr = "مراجع اللغة العربية والبلاغة",
            titleLatin = "Références de langue et rhétorique arabe",
            authorAr = "علماء العربية",
            authorLatin = "Classical Arabic Scholars",
            category = "arabic_lang",
            language = "ar",
            sourceId = "shamela",
            sourceName = "Al-Maktaba Al-Shamela",
            edition = "Catalogue thématique",
            officialUrl = "https://shamela.ws/",
            license = "Patrimoine classique / droits éditeur selon édition",
            rightsNote = "Importez légalement vos fichiers TXT, EPUB, PDF ou OpenITI mARkdown.",
            accessType = "ONLINE_ONLY",
            format = "REFERENCE",
            description = "Portail vers les traités de philologie, éloquence (Balagha) et stylistique coranique."
        ),
        LibraryBookEntity(
            id = "ref_methodology",
            titleAr = "دليل المصادر والحقوق والتثبت",
            titleLatin = "Guide des sources, licences et vérification",
            authorAr = "فريق بسم الله",
            authorLatin = "Bismillah",
            category = "reference",
            language = "ar/fr/en",
            sourceId = "rafiq_core",
            sourceName = "Bismillah",
            edition = "v1.0",
            officialUrl = "https://shamela.ws/",
            license = "Documentation projet Bismillah",
            rightsNote = "Explique comment distinguer domaine public, éditions protégées et imports personnels.",
            accessType = "OFFLINE_BUNDLED",
            format = "JSON",
            description = "Méthodologie juridique et technique pour Shamela, OpenITI, Internet Archive, Wikisource et Quranic Arabic Corpus.",
            totalChapters = 2,
            isDownloaded = true
        ),
    )

    fun seedChapters(): List<LibraryChapterEntity> = listOf(
        // Al-Arba'in An-Nawawiyyah (4 curated foundational chapters)
        LibraryChapterEntity(
            bookId = "book_nawawi_40",
            chapterIndex = 0,
            title = "الحديث ١ : إنما الأعمال بالنيات · L'intention",
            pageLabel = "Hadith 1",
            content = """
                عَنْ أَمِيرِ الْمُؤْمِنِينَ أَبِي حَفْصٍ عُمَرَ بْنِ الْخَطَّابِ رَضِيَ اللَّهُ عَنْهُ قَالَ: سَمِعْتُ رَسُولَ اللَّهِ ﷺ يَقُولُ:
                «إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى، فَمَنْ كَانَتْ هِجْرَتُهُ إِلَى اللَّهِ وَرَسُولِهِ فَهِجْرَتُهُ إِلَى اللَّهِ وَرَسُولِهِ، وَمَنْ كَانَتْ هِجْرَتُهُ لِدُنْيَا يُصِيبُهَا أَوِ امْرَأَةٍ يَنْكِحُهَا فَهِجْرَتُهُ إِلَى مَا هَاجَرَ إِلَيْهِ».
                [رواه البخاري (1) ومسلم (1907)]

                Traduction :
                Les actes ne valent que par leurs intentions, et chacun n'aura que ce qu'il a eu l'intention de faire.

                Source : Sahih Al-Bukhari 1 · Sahih Muslim 1907 (Sahih / Authentique).
            """.trimIndent()
        ),
        LibraryChapterEntity(
            bookId = "book_nawawi_40",
            chapterIndex = 1,
            title = "الحديث ٢ : الإسلام والإيمان والإحسان · Hadith de Jibril",
            pageLabel = "Hadith 2",
            content = """
                أركان الإسلام: شهادة أن لا إله إلا الله وأن محمدًا رسول الله، وإقام الصلاة، وإيتاء الزكاة، وصوم رمضان، وحج البيت لمن استطاع إليه سبيلًا.
                أركان الإيمان: أن تؤمن بالله، وملائكته، وكتبه، ورسله، واليوم الآخر، وتؤمن بالقدر خيره وشره.
                الإحسان: «أن تعبد الله كأنك تراه، فإن لم تكن تراه فإنه يراك».
                [رواه مسلم (8)]

                Traduction :
                Les piliers de l'Islam (5), de la foi (6) et la définition de l'excellence spirituelle (Al-Ihsan : adorer Allah comme si tu Le voyais).

                Source : Sahih Muslim 8 (Authentique).
            """.trimIndent()
        ),
        LibraryChapterEntity(
            bookId = "book_nawawi_40",
            chapterIndex = 2,
            title = "الحديث ١٣ : محبة الخير للأخ · La fraternité",
            pageLabel = "Hadith 13",
            content = """
                عَنْ أَبِي حَمْزَةَ أَنَسِ بْنِ مَالِكٍ رَضِيَ اللَّهُ عَنْهُ عَنِ النَّبِيِّ ﷺ قَالَ:
                «لَا يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ».
                [رواه البخاري (13) ومسلم (45)]

                Traduction :
                Aucun d'entre vous n'aura une foi complète tant qu'il n'aimera pas pour son frère ce qu'il aime pour lui-même.

                Source : Sahih Al-Bukhari 13 · Sahih Muslim 45 (Authentique).
            """.trimIndent()
        ),
        LibraryChapterEntity(
            bookId = "book_nawawi_40",
            chapterIndex = 3,
            title = "الحديث ١٨ : التقوى وحسن الخلق · La piété et le caractère",
            pageLabel = "Hadith 18",
            content = """
                «اتَّقِ اللَّهَ حَيْثُمَا كُنْتَ، وَأَتْبِعِ السَّيِّئَةَ الْحَسَنَةَ تَمْحُهَا، وَخَالِقِ النَّاسَ بِخُلُقٍ حَسَنٍ».
                [رواه الترمذي (1987) وقال: حديث حسن صحيح]

                Traduction :
                Crains Allah où que tu sois, fais suivre la mauvaise action par une bonne action qui l'effacera, et comporte-toi envers les gens avec un bon caractère.

                Source : Jami' At-Tirmidhi 1987 (Hasan Sahih).
            """.trimIndent()
        ),
        // Al-Ajurrumiyyah (3 introductory grammar chapters)
        LibraryChapterEntity(
            bookId = "book_ajurrumiyyah",
            chapterIndex = 0,
            title = "باب الكلام · Définition du discours",
            pageLabel = "Ch. 1",
            content = """
                الْكَلَامُ: هُوَ اللَّفْظُ الْمُرَكَّبُ الْمُفِيدُ بِالْوَضْعِ.
                وَأَقْسَامُهُ ثَلَاثَةٌ: اِسْمٌ، وَفِعْلٌ، وَحَرْفٌ جَاءَ لِمَعْنًى.

                Explication :
                Le discours (al-kalam) en grammaire arabe est une expression articulée, composée, porteuse d'un sens complet selon l'usage de la langue. Il se divise en trois parties : le nom (ism), le verbe (fi'l) et la particule (harf).

                Auteur : Ibn Ajurrum al-Fasi (Fès, Maroc, m. 723 H). Domaine public.
            """.trimIndent()
        ),
        LibraryChapterEntity(
            bookId = "book_ajurrumiyyah",
            chapterIndex = 1,
            title = "باب الإعراب · La déclinaison (I'rab)",
            pageLabel = "Ch. 2",
            content = """
                الْإِعْرَابُ هُوَ تَغْيِيرُ أَوَاخِرِ الْكَلِمِ لِاخْتِلَافِ الْعَوَامِلِ الدَّاخِلَةِ عَلَيْهَا لَفْظًا أَوْ تَقْدِيرًا.
                وَأَقْسَامُهُ أَرْبَعَةٌ: رَفْعٌ، وَنَصْبٌ، وَخَفْضٌ، وَجَزْمٌ.

                Explication :
                L'i'rab désigne la variation de la terminaison des mots selon les facteurs grammaticaux. Quatre cas : nominatif (raf'), accusatif (nasb), génitif (khafd/jarr) et jussif (jazm, réservé aux verbes).
            """.trimIndent()
        ),
        LibraryChapterEntity(
            bookId = "book_ajurrumiyyah",
            chapterIndex = 2,
            title = "باب علامات الاسم والفعل · Indices du nom et du verbe",
            pageLabel = "Ch. 3",
            content = """
                فَالِاسْمُ يُعْرَفُ بِالْخَفْضِ، وَالتَّنْوِينِ، وَدُخُولِ الْأَلِفِ وَاللَّامِ، وَحُرُوفِ الْخَفْضِ.
                وَالْفِعْلُ يُعْرَفُ بِقَدْ، وَالسِّينِ، وَسَوْفَ، وَتَاءِ التَّأْنِيثِ السَّاكِنَةِ.

                Explication :
                Le nom se reconnaît au génitif, au tanwin, à l'article défini (al-) et aux prépositions. Le verbe se reconnaît aux particules qad, sa-, sawfa et au ta' du féminin muet.
            """.trimIndent()
        ),
        // Aqida & Ethics
        LibraryChapterEntity(
            bookId = "book_aqida_usul",
            chapterIndex = 0,
            title = "أركان الإيمان الستة · Les six piliers de la foi",
            pageLabel = "Part. 1",
            content = """
                1. الإيمان بالله (Croire en Allah, Son unicité, Ses Noms et Attributs).
                2. الإيمان بملائكته (Croire en Ses Anges).
                3. الإيمان بكتبه (Croire en Ses Livres révélés).
                4. الإيمان برسله (Croire en Ses Messagers).
                5. الإيمان باليوم الآخر (Croire au Jour Dernier).
                6. الإيمان بالقدر خيره وشره (Croire au Destin, favorable ou éprouvant).

                Référence : Sahih Muslim 8 · Coran 2:285.
            """.trimIndent()
        ),
        LibraryChapterEntity(
            bookId = "book_aqida_usul",
            chapterIndex = 1,
            title = "منهجية التثبت وتعدد المذاهب · Divergence et rigueur",
            pageLabel = "Part. 2",
            content = """
                في المسائل الفقهية الفرعية التي تتعدد فيها أقوال العلماء (المالكي، الحنفي، الشافعي، الحنبلي)، يحترم تطبيق بسم الله التنوع العلمي ويعرض الأقوال منسوبة إلى مصادرها دون خلط أو ترجيح آلي.
                التطبيق مرجع تعليمي ووثائقي لا يحل محل العلماء والمفتين المؤهلين.
            """.trimIndent()
        ),
        // Reference methodology
        LibraryChapterEntity(
            bookId = "ref_methodology",
            chapterIndex = 0,
            title = "حول المكتبة الشاملة · Statut légal et technique d'Al-Shamela",
            pageLabel = "Sec. 1",
            content = """
                Al-Maktaba Al-Shamela (https://shamela.ws/) rassemble des milliers d'ouvrages classiques islamiques et arabes.
                - Points importants :
                  1. Il n'existe pas d'API REST publique ouverte pour redistribuer tout le corpus dans une application tierce.
                  2. Un point MCP officiel en lecture seule existe (https://mcp.shamela.ws) pour la recherche documentaire.
                  3. Les textes anciens sont généralement du domaine public, mais les éditions modernes annotées (Tahqiq) restent protégées par les droits d'éditeur.
                - Approche retenue dans Bismillah :
                  Recherche en direct lecture seule via le serveur MCP officiel (https://mcp.shamela.ws) + catalogue documenté + import local sécurisé par l'utilisateur (TXT, OpenITI mARkdown, EPUB, PDF, HTML, JSON, XML).
            """.trimIndent()
        ),
        LibraryChapterEntity(
            bookId = "ref_methodology",
            chapterIndex = 1,
            title = "المصادر المفتوحة الأخرى · OpenITI, Archive, Wikisource, Corpus",
            pageLabel = "Sec. 2",
            content = """
                - OpenITI (https://openiti.org/) : corpus académique en format mARkdown RTL avec identifiants CTS.
                - Internet Archive (https://archive.org/) : licence variable à vérifier document par document avant tout téléchargement.
                - Wikisource (https://ar.wikisource.org/) : textes libres sous CC BY-SA 4.0 / Domaine public.
                - Quranic Arabic Corpus (https://corpus.quran.com/) : licence GNU GPL (attribution et lien obligatoire, pas de modification des données sources).
            """.trimIndent()
        ),
    )
}
