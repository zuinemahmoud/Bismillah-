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
    val availability: String,          // "FULL_DOWNLOADABLE" or "SAMPLE_ONLY"
    val source: String,
    val license: String,
    val notes: String,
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
            notes = "Corpus complet téléchargeable hors ligne (AR, FR, EN)."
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
            notes = "Corpus complet téléchargeable hors ligne (AR, FR, EN)."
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
            notes = "Référence majeure de l'école malikite. Complet (AR, FR, EN)."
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
            notes = "Corpus complet téléchargeable hors ligne (AR, FR, EN)."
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
            notes = "Complet en Arabe et Anglais. Traduction française non fournie par la source."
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
            notes = "Corpus complet téléchargeable hors ligne (AR, FR, EN)."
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
            notes = "Corpus complet téléchargeable hors ligne (AR, FR, EN)."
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
            notes = "Les 42 hadiths complets (AR, FR, EN)."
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
            notes = "40 hadiths Qudsi complets (AR, FR, EN)."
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
            notes = "40 hadiths complets (AR, FR, EN)."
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
            notes = "Indisponible en téléchargement intégral depuis la source ouverte. Consultable via Al-Maktaba Al-Shamela MCP ou import local légal."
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
            notes = "Indisponible en téléchargement intégral depuis la source ouverte. Consultable via Shamela MCP ou import local légal."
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
            notes = "Indisponible en téléchargement intégral depuis la source ouverte. Consultable via Shamela MCP ou import local légal."
        ),
    )

    val downloadableCollections: List<HadithCollectionInfo> =
        allCollections.filter { it.availability == "FULL_DOWNLOADABLE" }

    fun byId(id: String): HadithCollectionInfo? = allCollections.find { it.id == id }
}
