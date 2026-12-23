package com.example.data.catalog

import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

enum class RadioCategory {
    ALL,
    FAVORITES,
    HARAMAIN,
    KNOWLEDGE,
    TRANSLATIONS,
    RECITERS;

    fun label(lang: AppLanguage): String = when (this) {
        ALL -> pickLang(lang, "الكل", "Toutes", "All")
        FAVORITES -> pickLang(lang, "المفضلة", "Favoris", "Favorites")
        HARAMAIN -> pickLang(lang, "الحرمين والعالم", "La Mecque & Monde", "Haramain & World")
        KNOWLEDGE -> pickLang(lang, "تفسير وحديث وسيرة", "Tafsir, Hadith & Sîra", "Tafsir, Hadith & Sira")
        TRANSLATIONS -> pickLang(lang, "ترجمات معاني القرآن", "Traductions", "Translations")
        RECITERS -> pickLang(lang, "قراء العالم", "Récitateurs", "Reciters")
    }
}

data class WorldRadioStation(
    val id: String,
    val nameAr: String,
    val nameFr: String,
    val nameEn: String,
    val descAr: String,
    val descFr: String,
    val descEn: String,
    val streamUrl: String,
    val category: RadioCategory,
    val source: String = "MP3Quran"
) {
    fun name(lang: AppLanguage): String = pickLang(lang, nameAr, nameFr, nameEn)
    fun desc(lang: AppLanguage): String = pickLang(lang, descAr, descFr, descEn)
}

/**
 * Verified catalog of free HTTPS Islamic radio streams from MP3Quran API v3
 * and official public broadcast endpoints. Supports live refresh from
 * https://mp3quran.net/api/v3/radios?language={ar|fr|eng}.
 */
object IslamicRadioCatalog {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    val bundledStations: List<WorldRadioStation> = listOf(
        // Haramain & Official World Quran Radios
        WorldRadioStation(
            id = "saudi_quran",
            nameAr = "إذاعة القرآن الكريم — السعودية",
            nameFr = "Radio du Saint Coran — Arabie saoudite",
            nameEn = "Holy Quran Radio — Saudi Arabia",
            descAr = "بث مباشر على مدار الساعة",
            descFr = "Diffusion en direct 24h/24",
            descEn = "24/7 live broadcast",
            streamUrl = "https://stream.radiojar.com/0tpy1h0kxtzuv",
            category = RadioCategory.HARAMAIN,
            source = "Radiojar"
        ),
        WorldRadioStation(
            id = "cairo_quran",
            nameAr = "إذاعة القرآن الكريم — القاهرة",
            nameFr = "Radio du Saint Coran — Le Caire",
            nameEn = "Holy Quran Radio — Cairo",
            descAr = "الإذاعة المصرية التاريخية للقرآن الكريم",
            descFr = "La radio historique du Coran du Caire",
            descEn = "Historic Cairo Quran broadcast",
            streamUrl = "https://stream.radiojar.com/8s5u5tpdtwzuv",
            category = RadioCategory.HARAMAIN,
            source = "Radiojar"
        ),
        WorldRadioStation(
            id = "mp3q_108",
            nameAr = "الإذاعة العامة — قراء متعددون",
            nameFr = "Radio principale — Récitateurs variés",
            nameEn = "Main Radio — Diverse Reciters",
            descAr = "مختارات متواصلة لكبار القراء",
            descFr = "Sélections continues de grands récitateurs",
            descEn = "Continuous selection of renowned reciters",
            streamUrl = "https://backup.qurango.net/radio/mix",
            category = RadioCategory.HARAMAIN
        ),
        WorldRadioStation(
            id = "mp3q_109",
            nameAr = "تلاوات خاشعة",
            nameFr = "Récitations apaisantes",
            nameEn = "Humble & Soothing Recitations",
            descAr = "مقاطع مؤثرة ومهدئة للقلب",
            descFr = "Passages émouvants pour le recueillement",
            descEn = "Calm, heartfelt Quran recitations",
            streamUrl = "https://backup.qurango.net/radio/salma",
            category = RadioCategory.HARAMAIN
        ),
        WorldRadioStation(
            id = "mp3q_123",
            nameAr = "تراتيل قصيرة متميزة",
            nameFr = "Courtes récitations choisies",
            nameEn = "Selected Short Recitations",
            descAr = "تلاوات قصيرة مختارة بعناية",
            descFr = "Extraits courts soigneusement choisis",
            descEn = "Carefully curated short verses",
            streamUrl = "https://backup.qurango.net/radio/tarateel",
            category = RadioCategory.HARAMAIN
        ),
        WorldRadioStation(
            id = "mp3q_115",
            nameAr = "سورة البقرة — لعدد من القراء",
            nameFr = "Sourate Al-Baqarah en continu",
            nameEn = "Surah Al-Baqarah — Continuous",
            descAr = "بث متواصل لسورة البقرة",
            descFr = "Récitation continue de la sourate Al-Baqarah",
            descEn = "Continuous recitation of Surah Al-Baqarah",
            streamUrl = "https://backup.qurango.net/radio/albaqarah",
            category = RadioCategory.HARAMAIN
        ),
        WorldRadioStation(
            id = "mp3q_109060",
            nameAr = "سورة الملك",
            nameFr = "Sourate Al-Mulk",
            nameEn = "Surah Al-Mulk",
            descAr = "تلاوات متنوعة لسورة الملك",
            descFr = "Récitations variées de la sourate Al-Mulk",
            descEn = "Varied recitations of Surah Al-Mulk",
            streamUrl = "https://backup.qurango.net/radio/Surah_Al-Mulk",
            category = RadioCategory.HARAMAIN
        ),
        WorldRadioStation(
            id = "mp3q_110",
            nameAr = "تكبيرات العيد",
            nameFr = "Takbîrs de l'Aïd",
            nameEn = "Eid Takbeer",
            descAr = "تكبيرات العيد على مدار اليوم",
            descFr = "Takbîrs des fêtes de l'Aïd",
            descEn = "Continuous Eid takbeers",
            streamUrl = "https://backup.qurango.net/radio/eid",
            category = RadioCategory.HARAMAIN
        ),
        WorldRadioStation(
            id = "mp3q_109061",
            nameAr = "فضل شهر رمضان",
            nameFr = "Mérites du mois de Ramadan",
            nameEn = "Virtues of Ramadan",
            descAr = "توجيهات وفوائد حول شهر رمضان",
            descFr = "Rappels et enseignements sur le Ramadan",
            descEn = "Reminders and benefits about Ramadan",
            streamUrl = "https://backup.qurango.net/radio/ramadan",
            category = RadioCategory.HARAMAIN
        ),

        // Knowledge: Tafsir, Hadith, Sira, Stories, Ruqyah, Fatwa
        WorldRadioStation(
            id = "mp3q_116",
            nameAr = "تفسير القرآن الكريم",
            nameFr = "Exégèse du Saint Coran",
            nameEn = "Quran Tafsir",
            descAr = "شرح مبسط لمعاني الآيات",
            descFr = "Explication accessible des versets",
            descEn = "Clear explanation of Quranic verses",
            streamUrl = "https://backup.qurango.net/radio/tafseer",
            category = RadioCategory.KNOWLEDGE
        ),
        WorldRadioStation(
            id = "mp3q_21117",
            nameAr = "الخلاصة من تفسير الطبري",
            nameFr = "L'essentiel du Tafsir d'Al-Tabari",
            nameEn = "Summary of Tafsir Al-Tabari",
            descAr = "مقتطفات من جامع البيان للطبري",
            descFr = "Extraits choisis de l'imam Al-Tabari",
            descEn = "Selected excerpts from Imam Al-Tabari",
            streamUrl = "https://backup.qurango.net/radio/tabri",
            category = RadioCategory.KNOWLEDGE
        ),
        WorldRadioStation(
            id = "mp3q_21115",
            nameAr = "المختصر في السيرة النبوية",
            nameFr = "Abrégé de la biographie du Prophète",
            nameEn = "Abridged Biography of the Prophet",
            descAr = "دروس في السيرة النبوية الشريفة",
            descFr = "Épisodes sur la vie du Prophète",
            descEn = "Episodes on the Prophetic Seerah",
            streamUrl = "https://backup.qurango.net/radio/almukhtasar_fi_alsiyra",
            category = RadioCategory.KNOWLEDGE
        ),
        WorldRadioStation(
            id = "mp3q_109067",
            nameAr = "صحيح البخاري",
            nameFr = "Sahih al-Bukhari",
            nameEn = "Sahih al-Bukhari",
            descAr = "قراءة متواصلة من صحيح البخاري",
            descFr = "Lecture continue du recueil Sahih al-Bukhari",
            descEn = "Continuous reading of Sahih al-Bukhari",
            streamUrl = "https://backup.qurango.net/radio/saheh-bokharee",
            category = RadioCategory.KNOWLEDGE
        ),
        WorldRadioStation(
            id = "mp3q_109066",
            nameAr = "صحيح مسلم",
            nameFr = "Sahih Muslim",
            nameEn = "Sahih Muslim",
            descAr = "قراءة متواصلة من صحيح مسلم",
            descFr = "Lecture continue du recueil Sahih Muslim",
            descEn = "Continuous reading of Sahih Muslim",
            streamUrl = "https://backup.qurango.net/radio/saheh-muslim",
            category = RadioCategory.KNOWLEDGE
        ),
        WorldRadioStation(
            id = "mp3q_109073",
            nameAr = "رياض الصالحين",
            nameFr = "Riyad as-Salihin",
            nameEn = "Riyad as-Salihin",
            descAr = "أحاديث الإمام النووي في الآداب والرقائق",
            descFr = "Hadiths de l'imam An-Nawawi",
            descEn = "Imam An-Nawawi's garden of the righteous",
            streamUrl = "https://backup.qurango.net/radio/riyad",
            category = RadioCategory.KNOWLEDGE
        ),
        WorldRadioStation(
            id = "mp3q_109069",
            nameAr = "قصص الأنبياء",
            nameFr = "Histoires des Prophètes",
            nameEn = "Stories of the Prophets",
            descAr = "قصص الأنبياء عليهم السلام",
            descFr = "Récits des Prophètes (paix sur eux)",
            descEn = "Lives and lessons of the Prophets",
            streamUrl = "https://backup.qurango.net/radio/alanbiya",
            category = RadioCategory.KNOWLEDGE
        ),
        WorldRadioStation(
            id = "mp3q_114",
            nameAr = "الرقية الشرعية",
            nameFr = "Rouqiya légitime",
            nameEn = "Sharia Ruqyah",
            descAr = "آيات وأدعية الرقية الشرعية",
            descFr = "Versets et invocations de protection",
            descEn = "Quranic verses and protective supplications",
            streamUrl = "https://backup.qurango.net/radio/roqiah",
            category = RadioCategory.KNOWLEDGE
        ),
        WorldRadioStation(
            id = "mp3q_113",
            nameAr = "الفتاوى العامة",
            nameFr = "Avis juridiques généraux",
            nameEn = "General Fatwa Radio",
            descAr = "أسئلة وأجوبة فقهية ميسّرة",
            descFr = "Questions-réponses de jurisprudence islamique",
            descEn = "Accessible Islamic jurisprudence Q&A",
            streamUrl = "https://backup.qurango.net/radio/fatwa",
            category = RadioCategory.KNOWLEDGE
        ),

        // World Quran Translation Radios
        WorldRadioStation(
            id = "mp3q_109055",
            nameAr = "ترجمة معاني القرآن — الفرنسية",
            nameFr = "Traduction du Coran en français",
            nameEn = "Quran Translation — French",
            descAr = "تلاوة مع ترجمة المعاني إلى الفرنسية",
            descFr = "Récitation accompagnée de la traduction française",
            descEn = "Recitation with French meaning translation",
            streamUrl = "https://backup.qurango.net/radio/translation_quran_french",
            category = RadioCategory.TRANSLATIONS
        ),
        WorldRadioStation(
            id = "mp3q_109046",
            nameAr = "ترجمة معاني القرآن — الإنجليزية",
            nameFr = "Traduction du Coran en anglais",
            nameEn = "Quran Translation — English",
            descAr = "تلاوة مع ترجمة المعاني إلى الإنجليزية",
            descFr = "Récitation accompagnée de la traduction anglaise",
            descEn = "Recitation with English meaning translation",
            streamUrl = "https://backup.qurango.net/radio/translation_quran_english_basit",
            category = RadioCategory.TRANSLATIONS
        ),
        WorldRadioStation(
            id = "mp3q_109043",
            nameAr = "ترجمة معاني القرآن — الأمازيغية",
            nameFr = "Traduction du Coran en amazighe",
            nameEn = "Quran Translation — Amazigh",
            descAr = "بث ترجمة المعاني باللغة الأمازيغية",
            descFr = "Traduction des sens en tamazight",
            descEn = "Meaning translation in Tamazight",
            streamUrl = "https://backup.qurango.net/radio/translation_quran_tamazight",
            category = RadioCategory.TRANSLATIONS
        ),
        WorldRadioStation(
            id = "mp3q_109040",
            nameAr = "ترجمة معاني القرآن — الإسبانية",
            nameFr = "Traduction du Coran en espagnol",
            nameEn = "Quran Translation — Spanish",
            descAr = "بث ترجمة المعاني بالإسبانية",
            descFr = "Traduction des sens en espagnol",
            descEn = "Meaning translation in Spanish",
            streamUrl = "https://backup.qurango.net/radio/translation_quran_spanish_afs",
            category = RadioCategory.TRANSLATIONS
        ),
        WorldRadioStation(
            id = "mp3q_109042",
            nameAr = "ترجمة معاني القرآن — الألمانية",
            nameFr = "Traduction du Coran en allemand",
            nameEn = "Quran Translation — German",
            descAr = "بث ترجمة المعاني بالألمانية",
            descFr = "Traduction des sens en allemand",
            descEn = "Meaning translation in German",
            streamUrl = "https://backup.qurango.net/radio/translation_quran_german",
            category = RadioCategory.TRANSLATIONS
        ),
        WorldRadioStation(
            id = "mp3q_109051",
            nameAr = "ترجمة معاني القرآن — التركية",
            nameFr = "Traduction du Coran en turc",
            nameEn = "Quran Translation — Turkish",
            descAr = "بث ترجمة المعاني بالتركية",
            descFr = "Traduction des sens en turc",
            descEn = "Meaning translation in Turkish",
            streamUrl = "https://backup.qurango.net/radio/translation_quran_turkish",
            category = RadioCategory.TRANSLATIONS
        ),
        WorldRadioStation(
            id = "mp3q_109052",
            nameAr = "ترجمة معاني القرآن — الروسية",
            nameFr = "Traduction du Coran en russe",
            nameEn = "Quran Translation — Russian",
            descAr = "بث ترجمة المعاني بالروسية",
            descFr = "Traduction des sens en russe",
            descEn = "Meaning translation in Russian",
            streamUrl = "https://backup.qurango.net/radio/translation_quran_Russia",
            category = RadioCategory.TRANSLATIONS
        ),

        // Renowned World Reciters
        WorldRadioStation(
            id = "reciter_alafasy",
            nameAr = "مشاري راشد العفاسي",
            nameFr = "Mishary Rashid Alafasy",
            nameEn = "Mishary Rashid Alafasy",
            descAr = "إذاعة القارئ — الكويت",
            descFr = "Radio du récitateur — Koweït",
            descEn = "Reciter radio — Kuwait",
            streamUrl = "https://qurango.net/radio/mishary_alafasi",
            category = RadioCategory.RECITERS
        ),
        WorldRadioStation(
            id = "mp3q_1",
            nameAr = "إبراهيم الأخضر",
            nameFr = "Ibrahim Al-Akhdar",
            nameEn = "Ibrahim Al-Akhdar",
            descAr = "إذاعة القارئ — المدينة المنورة",
            descFr = "Radio du récitateur — Médine",
            descEn = "Reciter radio — Madinah",
            streamUrl = "https://backup.qurango.net/radio/ibrahim_alakdar",
            category = RadioCategory.RECITERS
        ),
        WorldRadioStation(
            id = "mp3q_2",
            nameAr = "أبو بكر الشاطري",
            nameFr = "Abu Bakr Al-Shatri",
            nameEn = "Abu Bakr Al-Shatri",
            descAr = "تلاوة متواصلة برواية حفص",
            descFr = "Récitation continue — Hafs",
            descEn = "Continuous recitation — Hafs",
            streamUrl = "https://backup.qurango.net/radio/shaik_abu_bakr_al_shatri",
            category = RadioCategory.RECITERS
        ),
        WorldRadioStation(
            id = "mp3q_3",
            nameAr = "أحمد بن علي العجمي",
            nameFr = "Ahmad Al-Ajmy",
            nameEn = "Ahmad Al-Ajmy",
            descAr = "تلاوة متواصلة برواية حفص",
            descFr = "Récitation continue — Hafs",
            descEn = "Continuous recitation — Hafs",
            streamUrl = "https://backup.qurango.net/radio/ahmad_alajmy",
            category = RadioCategory.RECITERS
        ),
        WorldRadioStation(
            id = "mp3q_9",
            nameAr = "الزين محمد أحمد",
            nameFr = "Alzain Mohammad Ahmad",
            nameEn = "Alzain Mohammad Ahmad",
            descAr = "إذاعة القارئ — السودان",
            descFr = "Radio du récitateur — Soudan",
            descEn = "Reciter radio — Sudan",
            streamUrl = "https://backup.qurango.net/radio/alzain_mohammad_ahmad",
            category = RadioCategory.RECITERS
        ),
        WorldRadioStation(
            id = "mp3q_12",
            nameAr = "توفيق الصايغ",
            nameFr = "Tawfeeq As-Sayegh",
            nameEn = "Tawfeeq As-Sayegh",
            descAr = "تلاوة متواصلة برواية حفص",
            descFr = "Récitation continue — Hafs",
            descEn = "Continuous recitation — Hafs",
            streamUrl = "https://backup.qurango.net/radio/tawfeeq_assayegh",
            category = RadioCategory.RECITERS
        ),
        WorldRadioStation(
            id = "mp3q_53",
            nameAr = "ناصر القطامي",
            nameFr = "Nasser Al-Qatami",
            nameEn = "Nasser Al-Qatami",
            descAr = "تلاوة متواصلة برواية حفص",
            descFr = "Récitation continue — Hafs",
            descEn = "Continuous recitation — Hafs",
            streamUrl = "https://backup.qurango.net/radio/nasser_alqatami",
            category = RadioCategory.RECITERS
        ),
        WorldRadioStation(
            id = "mp3q_109077",
            nameAr = "بدر التركي",
            nameFr = "Badr Al-Turki",
            nameEn = "Badr Al-Turki",
            descAr = "تلاوة متواصلة برواية حفص",
            descFr = "Récitation continue — Hafs",
            descEn = "Continuous recitation — Hafs",
            streamUrl = "https://backup.qurango.net/radio/bader_alturki",
            category = RadioCategory.RECITERS
        ),
        WorldRadioStation(
            id = "mp3q_109078",
            nameAr = "هزاع البلوشي",
            nameFr = "Hazza Al-Balushi",
            nameEn = "Hazza Al-Balushi",
            descAr = "إذاعة القارئ — عُمان",
            descFr = "Radio du récitateur — Oman",
            descEn = "Reciter radio — Oman",
            streamUrl = "https://backup.qurango.net/radio/hazza_albalushi",
            category = RadioCategory.RECITERS
        ),
        WorldRadioStation(
            id = "mp3q_109084",
            nameAr = "نورين محمد صديق",
            nameFr = "Noreen Mohammed Siddiq",
            nameEn = "Noreen Mohammed Siddiq",
            descAr = "إذاعة القارئ — السودان",
            descFr = "Radio du récitateur — Soudan",
            descEn = "Reciter radio — Sudan",
            streamUrl = "https://backup.qurango.net/radio/noreen_siddiq",
            category = RadioCategory.RECITERS
        ),
        WorldRadioStation(
            id = "mp3q_117",
            nameAr = "خالد الجليل",
            nameFr = "Khalid Al-Jileel",
            nameEn = "Khalid Al-Jileel",
            descAr = "تلاوة متواصلة برواية حفص",
            descFr = "Récitation continue — Hafs",
            descEn = "Continuous recitation — Hafs",
            streamUrl = "https://backup.qurango.net/radio/khalid_aljileel",
            category = RadioCategory.RECITERS
        )
    )

    suspend fun fetchLiveRadios(language: AppLanguage): Result<List<WorldRadioStation>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val langCode = when (language) {
                    AppLanguage.AR -> "ar"
                    AppLanguage.FR -> "fr"
                    AppLanguage.EN -> "eng"
                }
                val request = Request.Builder()
                    .url("https://mp3quran.net/api/v3/radios?language=$langCode")
                    .header("User-Agent", "BismillahApp/1.0 (Android)")
                    .build()
                client.newCall(request).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        throw IllegalStateException("HTTP ${resp.code}")
                    }
                    val body = resp.body?.string().orEmpty()
                    val remote = parseMp3QuranRadiosJson(body, language)
                    if (remote.isEmpty()) {
                        throw IllegalStateException("Empty radio catalog response")
                    }
                    mergeWithBundled(remote)
                }
            }
        }

    fun parseMp3QuranRadiosJson(rawJson: String, language: AppLanguage): List<WorldRadioStation> {
        val root = JSONObject(rawJson)
        val arr = root.optJSONArray("radios") ?: return emptyList()
        val result = ArrayList<WorldRadioStation>(arr.length())
        val seenUrls = HashSet<String>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val rawUrl = obj.optString("url", "").trim()
            if (!rawUrl.startsWith("https://")) continue
            if (!seenUrls.add(rawUrl.lowercase())) continue
            val id = obj.optInt("id", i).toString()
            val cleanName = obj.optString("name", "")
                .trim()
                .removePrefix("-")
                .removeSuffix("-")
                .trim()
            if (cleanName.isBlank()) continue
            val category = classifyRadio(cleanName, rawUrl)
            val desc = when (category) {
                RadioCategory.TRANSLATIONS -> pickLang(language, "بث ترجمة معاني القرآن", "Traduction des sens en direct", "Live Quran translation stream")
                RadioCategory.KNOWLEDGE -> pickLang(language, "بث علمي مباشر", "Diffusion de savoir en direct", "Live Islamic knowledge stream")
                RadioCategory.HARAMAIN -> pickLang(language, "بث مباشر على مدار الساعة", "Diffusion continue en direct", "24/7 live broadcast")
                else -> pickLang(language, "إذاعة قرآنية مباشرة", "Radio coranique en direct", "Live Quran reciter radio")
            }
            result += WorldRadioStation(
                id = "mp3q_$id",
                nameAr = cleanName,
                nameFr = cleanName,
                nameEn = cleanName,
                descAr = desc,
                descFr = desc,
                descEn = desc,
                streamUrl = rawUrl,
                category = category,
                source = "MP3Quran"
            )
        }
        return result
    }

    private fun mergeWithBundled(remote: List<WorldRadioStation>): List<WorldRadioStation> {
        val bundledByUrl = bundledStations.associateBy { it.streamUrl.lowercase() }
        val merged = LinkedHashMap<String, WorldRadioStation>()
        // Keep curated high-priority stations first with clean trilingual titles
        bundledStations.forEach { merged[it.streamUrl.lowercase()] = it }
        remote.forEach { item ->
            val key = item.streamUrl.lowercase()
            if (!merged.containsKey(key)) {
                merged[key] = item
            } else if (bundledByUrl[key] == null) {
                merged[key] = item
            }
        }
        return merged.values.toList()
    }

    private fun classifyRadio(name: String, url: String): RadioCategory {
        val hay = "${name.lowercase()} ${url.lowercase()}"
        return when {
            hay.contains("translation") || hay.contains("ترجمة") || hay.contains("traduction") -> RadioCategory.TRANSLATIONS
            hay.contains("saudi") || hay.contains("سعود") || hay.contains("cairo") || hay.contains("قاهرة") ||
                hay.contains("mix") || hay.contains("tarateel") || hay.contains("تراتيل") ||
                hay.contains("خاشعة") || hay.contains("apaisant") || hay.contains("ramadan") ||
                hay.contains("eid") || hay.contains("تكبيرات") || hay.contains("albaqarah") ||
                hay.contains("al-mulk") || hay.contains("البقرة") || hay.contains("الملك") -> RadioCategory.HARAMAIN
            hay.contains("tafseer") || hay.contains("tafsir") || hay.contains("تفسير") || hay.contains("interprétation") ||
                hay.contains("tabri") || hay.contains("bokharee") || hay.contains("bukhari") || hay.contains("بخاري") ||
                hay.contains("muslim") || hay.contains("مسلم") || hay.contains("riyad") || hay.contains("رياض") ||
                hay.contains("siyra") || hay.contains("سيرة") || hay.contains("biographie") ||
                hay.contains("alanbiya") || hay.contains("أنبياء") || hay.contains("fatwa") || hay.contains("فتاو") ||
                hay.contains("roqiah") || hay.contains("رقية") || hay.contains("rouqiya") ||
                hay.contains("adhkar") || hay.contains("أذكار") || hay.contains("حصن") -> RadioCategory.KNOWLEDGE
            else -> RadioCategory.RECITERS
        }
    }
}
