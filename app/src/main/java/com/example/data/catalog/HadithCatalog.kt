package com.example.data.catalog

/**
 * Verified Hadith collections catalog.
 * STRICT HONESTY RULE:
 *  - Collections marked "FULL_DOWNLOADABLE" point to real, live-verified JSON editions on fawazahmed0/hadith-api.
 *  - Language availability reflects the EXACT editions hosted by the CDN (e.g., Tirmidhi has AR + EN, no FR).
 *  - Collections NOT hosted by the open API (Riyad as-Salihin, Bulugh al-Maram, Al-Adab Al-Mufrad)
 *    are explicitly marked "SAMPLE_ONLY" so the user is never misled into believing a sample is complete.
 */
data class HadithCollectionInfo(
    val id: String,
    val titleAr: String,
    val titleLatin: String,
    val authorAr: String,
    val authorLatin: String,
    val apiSlug: String?,              // null if not hosted on fawazahmed0/hadith-api
    val availableLanguages: List<String>, // exact languages verified on CDN
    val approxTotalHadiths: Int,
    val estimatedArBytes: Long,
    val estimatedWithTranslationsBytes: Long,
    val availability: String,          // "FULL_DOWNLOADABLE", "SAMPLE_ONLY", or "REFERENCE_ONLY"
    val source: String,
    val license: String,
    val notes: String,
    val traditionTag: String = "canonical_six", // "canonical_six", "classical_sunni", "forty_and_adab", "jafari", "ibadi", "zaydi"
) {
    fun editionUrl(lang: String): String? {
        val slug = apiSlug ?: return null
        val prefix = when (lang) {
            "ar" -> "ara"
            "fr" -> "fra"
            "en" -> "eng"
            else -> return null
        }
        if (lang !in availableLanguages) return null
        return "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/$prefix-$slug.min.json"
    }
}

object HadithCatalog {
    val allCollections: List<HadithCollectionInfo> = listOf(
        HadithCollectionInfo(
            id = "bukhari",
            titleAr = "صحيح البخاري",
            titleLatin = "Sahih Al-Bukhari",
            authorAr = "الإمام محمد بن إسماعيل البخاري",
            authorLatin = "Imam Al-Bukhari (d. 256 H)",
            apiSlug = "bukhari",
            availableLanguages = listOf("ar", "fr", "en"),
            approxTotalHadiths = 7563,
            estimatedArBytes = 4_800_000L,
            estimatedWithTranslationsBytes = 12_500_000L,
            availability = "FULL_DOWNLOADABLE",
            source = "fawazahmed0/hadith-api (jsDelivr CDN)",
            license = "Texte classique domaine public / Open Hadith API",
            notes = "Corpus complet téléchargeable hors ligne (AR, FR, EN).",
            traditionTag = "canonical_six"
        ),
        HadithCollectionInfo(
            id = "muslim",
            titleAr = "صحيح مسلم",
            titleLatin = "Sahih Muslim",
            authorAr = "الإمام مسلم بن الحجاج القشيري",
            authorLatin = "Imam Muslim (d. 261 H)",
            apiSlug = "muslim",
            availableLanguages = listOf("ar", "fr", "en"),
            approxTotalHadiths = 7453,
            estimatedArBytes = 4_500_000L,
            estimatedWithTranslationsBytes = 11_800_000L,
            availability = "FULL_DOWNLOADABLE",
            source = "fawazahmed0/hadith-api (jsDelivr CDN)",
            license = "Texte classique domaine public / Open Hadith API",
            notes = "Corpus complet téléchargeable hors ligne (AR, FR, EN).",
            traditionTag = "canonical_six"
        ),
        HadithCollectionInfo(
            id = "malik",
            titleAr = "موطأ مالك",
            titleLatin = "Muwatta Malik",
            authorAr = "الإمام مالك بن أنس",
            authorLatin = "Imam Malik (d. 179 H)",
            apiSlug = "malik",
            availableLanguages = listOf("ar", "fr", "en"),
            approxTotalHadiths = 1858,
            estimatedArBytes = 1_400_000L,
            estimatedWithTranslationsBytes = 3_900_000L,
            availability = "FULL_DOWNLOADABLE",
            source = "fawazahmed0/hadith-api (jsDelivr CDN)",
            license = "Texte classique domaine public / Open Hadith API",
            notes = "Référence majeure de l'école malikite. Complet (AR, FR, EN).",
            traditionTag = "classical_sunni"
        ),
        HadithCollectionInfo(
            id = "abudawud",
            titleAr = "سنن أبي داود",
            titleLatin = "Sunan Abu Dawud",
            authorAr = "الإمام أبو داود السجستاني",
            authorLatin = "Imam Abu Dawud (d. 275 H)",
            apiSlug = "abudawud",
            availableLanguages = listOf("ar", "fr", "en"),
            approxTotalHadiths = 5274,
            estimatedArBytes = 3_200_000L,
            estimatedWithTranslationsBytes = 8_600_000L,
            availability = "FULL_DOWNLOADABLE",
            source = "fawazahmed0/hadith-api (jsDelivr CDN)",
            license = "Texte classique domaine public / Open Hadith API",
            notes = "Corpus complet téléchargeable hors ligne (AR, FR, EN).",
            traditionTag = "canonical_six"
        ),
        HadithCollectionInfo(
            id = "tirmidhi",
            titleAr = "جامع الترمذي",
            titleLatin = "Jami' At-Tirmidhi",
            authorAr = "الإمام محمد بن عيسى الترمذي",
            authorLatin = "Imam At-Tirmidhi (d. 279 H)",
            apiSlug = "tirmidhi",
            availableLanguages = listOf("ar", "en"), // FR absent from CDN
            approxTotalHadiths = 3956,
            estimatedArBytes = 3_100_000L,
            estimatedWithTranslationsBytes = 6_400_000L,
            availability = "FULL_DOWNLOADABLE",
            source = "fawazahmed0/hadith-api (jsDelivr CDN)",
            license = "Texte classique domaine public / Open Hadith API",
            notes = "Complet en Arabe et Anglais. Traduction française non fournie par la source.",
            traditionTag = "canonical_six"
        ),
        HadithCollectionInfo(
            id = "nasai",
            titleAr = "سنن النسائي",
            titleLatin = "Sunan An-Nasa'i",
            authorAr = "الإمام أحمد بن شعيب النسائي",
            authorLatin = "Imam An-Nasa'i (d. 303 H)",
            apiSlug = "nasai",
            availableLanguages = listOf("ar", "fr", "en"),
            approxTotalHadiths = 5758,
            estimatedArBytes = 3_400_000L,
            estimatedWithTranslationsBytes = 9_100_000L,
            availability = "FULL_DOWNLOADABLE",
            source = "fawazahmed0/hadith-api (jsDelivr CDN)",
            license = "Texte classique domaine public / Open Hadith API",
            notes = "Corpus complet téléchargeable hors ligne (AR, FR, EN).",
            traditionTag = "canonical_six"
        ),
        HadithCollectionInfo(
            id = "ibnmajah",
            titleAr = "سنن ابن ماجه",
            titleLatin = "Sunan Ibn Majah",
            authorAr = "الإمام محمد بن يزيد ابن ماجه",
            authorLatin = "Imam Ibn Majah (d. 273 H)",
            apiSlug = "ibnmajah",
            availableLanguages = listOf("ar", "fr", "en"),
            approxTotalHadiths = 4341,
            estimatedArBytes = 2_400_000L,
            estimatedWithTranslationsBytes = 6_600_000L,
            availability = "FULL_DOWNLOADABLE",
            source = "fawazahmed0/hadith-api (jsDelivr CDN)",
            license = "Texte classique domaine public / Open Hadith API",
            notes = "Corpus complet téléchargeable hors ligne (AR, FR, EN).",
            traditionTag = "canonical_six"
        ),
        HadithCollectionInfo(
            id = "nawawi",
            titleAr = "الأربعون النووية",
            titleLatin = "Al-Arba'in An-Nawawiyyah",
            authorAr = "الإمام يحيى بن شرف النووي",
            authorLatin = "Imam An-Nawawi (d. 676 H)",
            apiSlug = "nawawi",
            availableLanguages = listOf("ar", "fr", "en"),
            approxTotalHadiths = 42,
            estimatedArBytes = 45_000L,
            estimatedWithTranslationsBytes = 120_000L,
            availability = "FULL_DOWNLOADABLE",
            source = "fawazahmed0/hadith-api (jsDelivr CDN)",
            license = "Texte classique domaine public / Open Hadith API",
            notes = "Les 42 hadiths complets (AR, FR, EN).",
            traditionTag = "forty_and_adab"
        ),
        HadithCollectionInfo(
            id = "qudsi",
            titleAr = "الأحاديث القدسية",
            titleLatin = "40 Hadiths Qudsi",
            authorAr = "منتخبات من الصحيحين والسنن",
            authorLatin = "Sélection classique",
            apiSlug = "qudsi",
            availableLanguages = listOf("ar", "fr", "en"),
            approxTotalHadiths = 40,
            estimatedArBytes = 42_000L,
            estimatedWithTranslationsBytes = 115_000L,
            availability = "FULL_DOWNLOADABLE",
            source = "fawazahmed0/hadith-api (jsDelivr CDN)",
            license = "Texte classique domaine public / Open Hadith API",
            notes = "40 hadiths Qudsi complets (AR, FR, EN).",
            traditionTag = "forty_and_adab"
        ),
        HadithCollectionInfo(
            id = "dehlawi",
            titleAr = "الأربعون للشاه ولي الله الدهلوي",
            titleLatin = "40 Hadiths Shah Waliullah",
            authorAr = "الشاه ولي الله الدهلوي",
            authorLatin = "Shah Waliullah Dehlawi",
            apiSlug = "dehlawi",
            availableLanguages = listOf("ar", "fr", "en"),
            approxTotalHadiths = 40,
            estimatedArBytes = 35_000L,
            estimatedWithTranslationsBytes = 90_000L,
            availability = "FULL_DOWNLOADABLE",
            source = "fawazahmed0/hadith-api (jsDelivr CDN)",
            license = "Texte classique domaine public / Open Hadith API",
            notes = "40 hadiths complets (AR, FR, EN).",
            traditionTag = "forty_and_adab"
        ),
        HadithCollectionInfo(
            id = "riyad",
            titleAr = "رياض الصالحين",
            titleLatin = "Riyad as-Salihin",
            authorAr = "الإمام يحيى بن شرف النووي",
            authorLatin = "Imam An-Nawawi (d. 676 H)",
            apiSlug = null,
            availableLanguages = listOf("ar", "fr", "en"),
            approxTotalHadiths = 1896,
            estimatedArBytes = 0L,
            estimatedWithTranslationsBytes = 0L,
            availability = "SAMPLE_ONLY",
            source = "Échantillon intégré uniquement",
            license = "Non hébergé sur l'API ouverte vérifiée",
            notes = "Indisponible en téléchargement intégral depuis la source ouverte. Consultable via sunnah.com ou import local légal.",
            traditionTag = "forty_and_adab"
        ),
        HadithCollectionInfo(
            id = "bulugh",
            titleAr = "بلوغ المرام",
            titleLatin = "Bulugh al-Maram",
            authorAr = "الحافظ ابن حجر العسقلاني",
            authorLatin = "Ibn Hajar Al-'Asqalani (d. 852 H)",
            apiSlug = null,
            availableLanguages = listOf("ar", "fr", "en"),
            approxTotalHadiths = 1568,
            estimatedArBytes = 0L,
            estimatedWithTranslationsBytes = 0L,
            availability = "SAMPLE_ONLY",
            source = "Échantillon intégré uniquement",
            license = "Non hébergé sur l'API ouverte vérifiée",
            notes = "Indisponible en téléchargement intégral depuis la source ouverte. Consultable via sunnah.com ou import local légal.",
            traditionTag = "classical_sunni"
        ),
        HadithCollectionInfo(
            id = "adab",
            titleAr = "الأدب المفرد",
            titleLatin = "Al-Adab Al-Mufrad",
            authorAr = "الإمام محمد بن إسماعيل البخاري",
            authorLatin = "Imam Al-Bukhari (d. 256 H)",
            apiSlug = null,
            availableLanguages = listOf("ar", "fr", "en"),
            approxTotalHadiths = 1322,
            estimatedArBytes = 0L,
            estimatedWithTranslationsBytes = 0L,
            availability = "SAMPLE_ONLY",
            source = "Échantillon intégré uniquement",
            license = "Non hébergé sur l'API ouverte vérifiée",
            notes = "Indisponible en téléchargement intégral depuis la source ouverte. Consultable via sunnah.com ou import local légal.",
            traditionTag = "forty_and_adab"
        ),
        HadithCollectionInfo(
            id = "ahmad",
            titleAr = "مسند الإمام أحمد بن حنبل",
            titleLatin = "Musnad Ahmad",
            authorAr = "الإمام أحمد بن محمد بن حنبل",
            authorLatin = "Imam Ahmad ibn Hanbal (d. 241 H)",
            apiSlug = null,
            availableLanguages = listOf("ar"),
            approxTotalHadiths = 27647,
            estimatedArBytes = 0L,
            estimatedWithTranslationsBytes = 0L,
            availability = "REFERENCE_ONLY",
            source = "Consultation externe (sunnah.com) / import local légal",
            license = "Corpus intégral non hébergé sur l'API ouverte vérifiée",
            notes = "Référence majeure classée par Compagnon (Musnad). Consultation externe autorisée ou import personnel légal.",
            traditionTag = "classical_sunni"
        ),
        HadithCollectionInfo(
            id = "al_adhkar",
            titleAr = "الأذكار للنووي",
            titleLatin = "Al-Adhkar (An-Nawawi)",
            authorAr = "الإمام يحيى بن شرف النووي",
            authorLatin = "Imam An-Nawawi (d. 676 H)",
            apiSlug = null,
            availableLanguages = listOf("ar"),
            approxTotalHadiths = 1230,
            estimatedArBytes = 0L,
            estimatedWithTranslationsBytes = 0L,
            availability = "REFERENCE_ONLY",
            source = "Consultation externe / import local légal",
            license = "Corpus intégral non hébergé sur l'API ouverte vérifiée",
            notes = "Recueil classique d'invocations prophétiques authentifiées. Voir aussi l'onglet Adhkar / Hisn al-Muslim.",
            traditionTag = "forty_and_adab"
        ),
        HadithCollectionInfo(
            id = "kafi",
            titleAr = "الكافي للكليني",
            titleLatin = "Al-Kafi (Al-Kulayni)",
            authorAr = "محمد بن يعقوب الكليني",
            authorLatin = "Muhammad ibn Ya'qub al-Kulayni (d. 329 H)",
            apiSlug = null,
            availableLanguages = listOf("ar"),
            approxTotalHadiths = 16000,
            estimatedArBytes = 0L,
            estimatedWithTranslationsBytes = 0L,
            availability = "REFERENCE_ONLY",
            source = "Référence documentaire (aucun corpus non vérifié embarqué)",
            license = "Tradition jaafarite — import local légal ou source autorisée",
            notes = "L'un des quatre grands recueils de la tradition jaafarite (Usul, Furu', Rawdah). Aucune narration inventée ni URL non vérifiée.",
            traditionTag = "jafari"
        ),
        HadithCollectionInfo(
            id = "rabi",
            titleAr = "الجامع الصحيح — مسند الربيع بن حبيب",
            titleLatin = "Musnad al-Rabi' ibn Habib",
            authorAr = "الإمام الربيع بن حبيب الفراهيدي",
            authorLatin = "Imam al-Rabi' ibn Habib (d. 170 H)",
            apiSlug = null,
            availableLanguages = listOf("ar"),
            approxTotalHadiths = 1005,
            estimatedArBytes = 0L,
            estimatedWithTranslationsBytes = 0L,
            availability = "REFERENCE_ONLY",
            source = "Référence documentaire (aucun corpus non vérifié embarqué)",
            license = "Tradition ibadite — import local légal ou source autorisée",
            notes = "Recueil de référence de la tradition ibadite, transmis notamment via Jabir ibn Zayd. Import local légal requis pour lecture complète.",
            traditionTag = "ibadi"
        ),
        HadithCollectionInfo(
            id = "musnad_zayd",
            titleAr = "مسند الإمام زيد / مجموع الفقه",
            titleLatin = "Musnad Zayd / Majmu' al-Fiqh",
            authorAr = "الإمام زيد بن علي بن الحسين",
            authorLatin = "Imam Zayd ibn 'Ali (d. 122 H)",
            apiSlug = null,
            availableLanguages = listOf("ar"),
            approxTotalHadiths = 750,
            estimatedArBytes = 0L,
            estimatedWithTranslationsBytes = 0L,
            availability = "REFERENCE_ONLY",
            source = "Référence documentaire (aucun corpus non vérifié embarqué)",
            license = "Tradition zaydite — import local légal ou source autorisée",
            notes = "Compilation classique rattachée à l'Imam Zayd ibn 'Ali (tradition zaydite). Import local légal requis pour consultation intégrale.",
            traditionTag = "zaydi"
        ),
    )

    val downloadableCollections: List<HadithCollectionInfo> =
        allCollections.filter { it.availability == "FULL_DOWNLOADABLE" }

    val otherSchoolsCollections: List<HadithCollectionInfo> =
        allCollections.filter { it.traditionTag in setOf("jafari", "ibadi", "zaydi") }

    fun traditionLabel(tag: String, lang: com.example.i18n.AppLanguage): String = when (tag) {
        "canonical_six" -> com.example.i18n.pickLang(lang, "الكتب الستة", "Les 6 canoniques", "Canonical Six", "Los 6 canónicos")
        "classical_sunni" -> com.example.i18n.pickLang(lang, "مصادر كلاسيكية", "Classiques", "Classical", "Clásicos")
        "forty_and_adab" -> com.example.i18n.pickLang(lang, "الأربعون والأدب والأذكار", "40 / Adab / Adhkar", "40 / Adab / Adhkar", "40 / Adab / Adhkar")
        "jafari" -> com.example.i18n.pickLang(lang, "التقليد الجعفري", "Tradition jaafarite", "Ja'fari tradition", "Tradición ya'farí")
        "ibadi" -> com.example.i18n.pickLang(lang, "التقليد الإباضي", "Tradition ibadite", "Ibadi tradition", "Tradición ibadí")
        "zaydi" -> com.example.i18n.pickLang(lang, "التقليد الزيدي", "Tradition zaydite", "Zaydi tradition", "Tradición zaidí")
        else -> tag
    }

    fun byId(id: String): HadithCollectionInfo? = allCollections.find { it.id == id }
}
