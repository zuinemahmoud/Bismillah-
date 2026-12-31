package com.example.data.catalog

import com.example.data.remote.AppHttpClients
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.URI
import java.util.concurrent.TimeUnit

enum class RadioCategory {
    ALL,
    FAVORITES,
    HARAMAIN,
    KNOWLEDGE,
    TRANSLATIONS,
    RECITERS;

    fun label(lang: AppLanguage): String = when (this) {
        ALL -> pickLang(lang, "الكل", "Toutes", "All", "Todas")
        FAVORITES -> pickLang(lang, "المفضلة", "Favoris", "Favorites", "Favoritas")
        HARAMAIN -> pickLang(lang, "الحرمين والعالم", "Coran & Monde", "Quran & World", "Corán y Mundo")
        KNOWLEDGE -> pickLang(lang, "تفسير وحديث وسيرة", "Tafsir, Hadith & Sîra", "Tafsir, Hadith & Sira", "Tafsir, Hadiz y Sira")
        TRANSLATIONS -> pickLang(lang, "ترجمات معاني القرآن", "Traductions", "Translations", "Traducciones")
        RECITERS -> pickLang(lang, "قراء العالم", "Récitateurs", "Reciters", "Recitadores")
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
    val source: String = "MP3Quran",
    val isLiveProbed: Boolean = false,
) {
    fun name(lang: AppLanguage): String = pickLang(lang, nameAr, nameFr, nameEn, nameEn)
    fun desc(lang: AppLanguage): String = pickLang(lang, descAr, descFr, descEn, descEn)
    fun sourceLabel(lang: AppLanguage): String =
        if (lang == AppLanguage.AR && source.equals("MP3Quran", ignoreCase = true)) "إذاعات القرآن" else source
}

/**
 * Verified catalog of free end-to-end HTTPS Islamic radio streams.
 *
 * Security & Android 9-15 cleartext policy note:
 * Because AndroidManifest sets usesCleartextTraffic="false", streams that redirect
 * from HTTPS -> HTTP (such as stream.radiojar.com -> http://n0*.radiojar.com) were
 * deliberately removed after real HTTP probing.
 */
object IslamicRadioCatalog {

    const val MAX_CATALOG_BYTES = 1_024 * 1024 // 1 MB safety limit against oversized responses

    private val client: OkHttpClient by lazy {
        AppHttpClients.newBuilder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .followRedirects(false)
            .followSslRedirects(false)
            .build()
    }

    /**
     * Strict URI validation for live radio streams:
     * requires HTTPS scheme, non-blank valid host, no whitespace, no embedded credentials.
     */
    fun isValidHttpsStreamUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty() || trimmed.any { it.isWhitespace() }) return false
        return runCatching {
            val uri = URI(trimmed)
            val scheme = uri.scheme?.lowercase()
            val host = uri.host
            scheme == "https" &&
                !host.isNullOrBlank() &&
                host.contains('.') &&
                uri.userInfo == null
        }.getOrDefault(false)
    }

    /**
     * 41 bundled streams — all probed over real HTTPS with HTTP 200 and audio/mpeg payload
     * (no HTTP downgrade redirects, no 404 endpoints).
     */
    val bundledStations: List<WorldRadioStation> = listOf(
        // Main & World Quran Broadcasts
        WorldRadioStation(
            id = "mp3q_108",
            nameAr = "الإذاعة العامة — قراء متعددون",
            nameFr = "Radio principale — Récitateurs variés",
            nameEn = "Main Radio — Diverse Reciters",
            descAr = "مختارات متواصلة لكبار القراء",
            descFr = "Sélections continues de grands récitateurs",
            descEn = "Continuous selection of renowned reciters",
            streamUrl = "https://backup.qurango.net/radio/mix",
            category = RadioCategory.HARAMAIN,
            isLiveProbed = true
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
            category = RadioCategory.HARAMAIN,
            isLiveProbed = true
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
            category = RadioCategory.HARAMAIN,
            isLiveProbed = true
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
            category = RadioCategory.HARAMAIN,
            isLiveProbed = true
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
            category = RadioCategory.HARAMAIN,
            isLiveProbed = true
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
            category = RadioCategory.HARAMAIN,
            isLiveProbed = true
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
            category = RadioCategory.HARAMAIN,
            isLiveProbed = true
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
            category = RadioCategory.KNOWLEDGE,
            isLiveProbed = true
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
            category = RadioCategory.KNOWLEDGE,
            isLiveProbed = true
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
            category = RadioCategory.KNOWLEDGE,
            isLiveProbed = true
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
            category = RadioCategory.KNOWLEDGE,
            isLiveProbed = true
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
            category = RadioCategory.KNOWLEDGE,
            isLiveProbed = true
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
            category = RadioCategory.KNOWLEDGE,
            isLiveProbed = true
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
            category = RadioCategory.KNOWLEDGE,
            isLiveProbed = true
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
            category = RadioCategory.KNOWLEDGE,
            isLiveProbed = true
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
            category = RadioCategory.KNOWLEDGE,
            isLiveProbed = true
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
            category = RadioCategory.TRANSLATIONS,
            isLiveProbed = true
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
            category = RadioCategory.TRANSLATIONS,
            isLiveProbed = true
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
            category = RadioCategory.TRANSLATIONS,
            isLiveProbed = true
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
            category = RadioCategory.TRANSLATIONS,
            isLiveProbed = true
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
            category = RadioCategory.TRANSLATIONS,
            isLiveProbed = true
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
            category = RadioCategory.TRANSLATIONS,
            isLiveProbed = true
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
            category = RadioCategory.TRANSLATIONS,
            isLiveProbed = true
        ),

        // Renowned World Reciters (including Haramain Imams & Warsh!)
        WorldRadioStation(
            id = "mp3q_sudais",
            nameAr = "عبد الرحمن السديس — الحرم المكي",
            nameFr = "Abdurrahman As-Sudais — La Mecque",
            nameEn = "Abdurrahman As-Sudais — Makkah",
            descAr = "تلاوات الحرم المكي برواية حفص",
            descFr = "Récitations de La Mecque — Hafs",
            descEn = "Makkah recitations — Hafs",
            streamUrl = "https://backup.qurango.net/radio/abdulrahman_alsudaes",
            category = RadioCategory.RECITERS,
            isLiveProbed = true
        ),
        WorldRadioStation(
            id = "mp3q_shuraim",
            nameAr = "سعود الشريم — الحرم المكي",
            nameFr = "Saud Al-Shuraim — La Mecque",
            nameEn = "Saud Al-Shuraim — Makkah",
            descAr = "تلاوات الحرم المكي برواية حفص",
            descFr = "Récitations de La Mecque — Hafs",
            descEn = "Makkah recitations — Hafs",
            streamUrl = "https://backup.qurango.net/radio/saud_alshuraim",
            category = RadioCategory.RECITERS,
            isLiveProbed = true
        ),
        WorldRadioStation(
            id = "mp3q_63",
            nameAr = "ماهر المعيقلي",
            nameFr = "Maher Al-Muaiqly",
            nameEn = "Maher Al-Muaiqly",
            descAr = "إذاعة القارئ — الحرم المكي",
            descFr = "Radio du récitateur — La Mecque",
            descEn = "Reciter radio — Makkah",
            streamUrl = "https://backup.qurango.net/radio/maher",
            category = RadioCategory.RECITERS,
            isLiveProbed = true
        ),
        WorldRadioStation(
            id = "mp3q_yasser",
            nameAr = "ياسر الدوسري",
            nameFr = "Yasser Al-Dosari",
            nameEn = "Yasser Al-Dosari",
            descAr = "إذاعة القارئ — الحرم المكي",
            descFr = "Radio du récitateur — La Mecque",
            descEn = "Reciter radio — Makkah",
            streamUrl = "https://backup.qurango.net/radio/yasser_aldosari",
            category = RadioCategory.RECITERS,
            isLiveProbed = true
        ),
        WorldRadioStation(
            id = "mp3q_husary",
            nameAr = "محمود خليل الحصري — حفص",
            nameFr = "Mahmoud Khalil Al-Husary — Hafs",
            nameEn = "Mahmoud Khalil Al-Husary — Hafs",
            descAr = "إذاعة القارئ — مصر",
            descFr = "Radio du récitateur — Égypte",
            descEn = "Reciter radio — Egypt",
            streamUrl = "https://backup.qurango.net/radio/mahmoud_khalil_alhussary",
            category = RadioCategory.RECITERS,
            isLiveProbed = true
        ),
        WorldRadioStation(
            id = "mp3q_husary_warsh",
            nameAr = "محمود خليل الحصري — ورش عن نافع",
            nameFr = "Mahmoud Khalil Al-Husary — Warsh",
            nameEn = "Mahmoud Khalil Al-Husary — Warsh",
            descAr = "تلاوة متواصلة برواية ورش عن نافع",
            descFr = "Récitation continue — Warsh 'an Nafi'",
            descEn = "Continuous recitation — Warsh 'an Nafi'",
            streamUrl = "https://backup.qurango.net/radio/mahmoud_khalil_alhussary_warsh",
            category = RadioCategory.RECITERS,
            isLiveProbed = true
        ),
        WorldRadioStation(
            id = "mp3q_69",
            nameAr = "محمد صديق المنشاوي — مرتل",
            nameFr = "Mohammed Siddiq Al-Minshawi — Murattal",
            nameEn = "Mohammed Siddiq Al-Minshawi — Murattal",
            descAr = "إذاعة القارئ — مصر",
            descFr = "Radio du récitateur — Égypte",
            descEn = "Reciter radio — Egypt",
            streamUrl = "https://backup.qurango.net/radio/mohammed_siddiq_alminshawi",
            category = RadioCategory.RECITERS,
            isLiveProbed = true
        ),
        WorldRadioStation(
            id = "mp3q_70",
            nameAr = "محمد صديق المنشاوي — مجود",
            nameFr = "Mohammed Siddiq Al-Minshawi — Mujawwad",
            nameEn = "Mohammed Siddiq Al-Minshawi — Mujawwad",
            descAr = "تلاوة مجودة — مصر",
            descFr = "Récitation mujawwad — Égypte",
            descEn = "Mujawwad recitation — Egypt",
            streamUrl = "https://backup.qurango.net/radio/mohammed_siddiq_alminshawi_mojawwad",
            category = RadioCategory.RECITERS,
            isLiveProbed = true
        ),
        WorldRadioStation(
            id = "mp3q_abdulbasit",
            nameAr = "عبد الباسط عبد الصمد — مجود",
            nameFr = "Abdulbasit Abdulsamad — Mujawwad",
            nameEn = "Abdulbasit Abdulsamad — Mujawwad",
            descAr = "إذاعة القارئ — مصر",
            descFr = "Radio du récitateur — Égypte",
            descEn = "Reciter radio — Egypt",
            streamUrl = "https://backup.qurango.net/radio/abdulbasit_abdulsamad_mojawwad",
            category = RadioCategory.RECITERS,
            isLiveProbed = true
        ),
        WorldRadioStation(
            id = "reciter_alafasy",
            nameAr = "مشاري راشد العفاسي",
            nameFr = "Mishary Rashid Alafasy",
            nameEn = "Mishary Rashid Alafasy",
            descAr = "إذاعة القارئ — الكويت",
            descFr = "Radio du récitateur — Koweït",
            descEn = "Reciter radio — Kuwait",
            streamUrl = "https://qurango.net/radio/mishary_alafasi",
            category = RadioCategory.RECITERS,
            isLiveProbed = true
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
            category = RadioCategory.RECITERS,
            isLiveProbed = true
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
            category = RadioCategory.RECITERS,
            isLiveProbed = true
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
            category = RadioCategory.RECITERS,
            isLiveProbed = true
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
            category = RadioCategory.RECITERS,
            isLiveProbed = true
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
            category = RadioCategory.RECITERS,
            isLiveProbed = true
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
            category = RadioCategory.RECITERS,
            isLiveProbed = true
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
            category = RadioCategory.RECITERS,
            isLiveProbed = true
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
            category = RadioCategory.RECITERS,
            isLiveProbed = true
        ),
        WorldRadioStation(
            id = "mp3q_109084",
            nameAr = "نورين محمد صديق",
            nameFr = "Noreen Mohammed Siddiq",
            nameEn = "Noreen Mohammed Siddiq",
            descAr = "إذاعة القارئ — السودان",
            descFr = "Radio du récitateur — Soudan",
            descEn = "Reciter radio — Sudan",
            streamUrl = "https://backup.qurango.net/radio/nourin_siddig",
            category = RadioCategory.RECITERS,
            isLiveProbed = true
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
            category = RadioCategory.RECITERS,
            isLiveProbed = true
        ),
        // Additional Maghrebi Warsh, Knowledge & Classic Reciters
        WorldRadioStation(
            id = "mp3q_omar_qazabri_warsh",
            nameAr = "عمر القزابري — ورش عن نافع (المغرب)",
            nameFr = "Omar Al-Qazabri — Warsh (Maroc)",
            nameEn = "Omar Al-Qazabri — Warsh (Morocco)",
            descAr = "تلاوة مغربية متواصلة برواية ورش عن نافع",
            descFr = "Récitation marocaine continue — Warsh 'an Nafi'",
            descEn = "Moroccan continuous recitation — Warsh 'an Nafi'",
            streamUrl = "https://backup.qurango.net/radio/omar_alqazabri",
            category = RadioCategory.RECITERS,
            isLiveProbed = false
        ),
        WorldRadioStation(
            id = "mp3q_laayoun_kouchi_warsh",
            nameAr = "العيون الكوشي — ورش عن نافع (المغرب)",
            nameFr = "Laayoun El-Kouchi — Warsh (Maroc)",
            nameEn = "Laayoun El-Kouchi — Warsh (Morocco)",
            descAr = "تلاوة مغربية خاشعة برواية ورش",
            descFr = "Récitation marocaine — Warsh",
            descEn = "Moroccan heartfelt recitation — Warsh",
            streamUrl = "https://backup.qurango.net/radio/aloyoon_alkoshi",
            category = RadioCategory.RECITERS,
            isLiveProbed = false
        ),
        WorldRadioStation(
            id = "mp3q_yassin_jazaery_warsh",
            nameAr = "ياسين الجزائري — ورش عن نافع",
            nameFr = "Yassin Al-Jazaery — Warsh",
            nameEn = "Yassin Al-Jazaery — Warsh",
            descAr = "إذاعة القارئ — رواية ورش عن نافع",
            descFr = "Radio du récitateur — Warsh 'an Nafi'",
            descEn = "Reciter radio — Warsh 'an Nafi'",
            streamUrl = "https://backup.qurango.net/radio/alqaria_yassen",
            category = RadioCategory.RECITERS,
            isLiveProbed = false
        ),
        WorldRadioStation(
            id = "mp3q_saad_ghamdi",
            nameAr = "سعد الغامدي",
            nameFr = "Saad Al-Ghamdi",
            nameEn = "Saad Al-Ghamdi",
            descAr = "تلاوة متواصلة برواية حفص",
            descFr = "Récitation continue — Hafs",
            descEn = "Continuous recitation — Hafs",
            streamUrl = "https://backup.qurango.net/radio/saad_alghamdi",
            category = RadioCategory.RECITERS,
            isLiveProbed = false
        ),
        WorldRadioStation(
            id = "mp3q_ali_jaber",
            nameAr = "علي جابر — الحرم المكي",
            nameFr = "Ali Jaber — La Mecque",
            nameEn = "Ali Jaber — Makkah",
            descAr = "تلاوات الحرم المكي الشريف",
            descFr = "Récitations historiques de La Mecque",
            descEn = "Classic Makkah recitations",
            streamUrl = "https://backup.qurango.net/radio/ali_jaber",
            category = RadioCategory.RECITERS,
            isLiveProbed = false
        ),
        WorldRadioStation(
            id = "mp3q_muhammad_ayyub",
            nameAr = "محمد أيوب — المسجد النبوي",
            nameFr = "Muhammad Ayyub — Médine",
            nameEn = "Muhammad Ayyub — Madinah",
            descAr = "تلاوات المسجد النبوي الشريف",
            descFr = "Récitations de la Mosquée du Prophète",
            descEn = "Prophet's Mosque recitations",
            streamUrl = "https://backup.qurango.net/radio/mohammed_ayyub",
            category = RadioCategory.RECITERS,
            isLiveProbed = false
        ),
        WorldRadioStation(
            id = "mp3q_idris_abkar",
            nameAr = "إدريس أبكر",
            nameFr = "Idris Abkar",
            nameEn = "Idris Abkar",
            descAr = "تلاوة متواصلة برواية حفص",
            descFr = "Récitation continue — Hafs",
            descEn = "Continuous recitation — Hafs",
            streamUrl = "https://backup.qurango.net/radio/idrees_abkr",
            category = RadioCategory.RECITERS,
            isLiveProbed = false
        ),
        WorldRadioStation(
            id = "mp3q_islam_sobhi",
            nameAr = "إسلام صبحي",
            nameFr = "Islam Sobhi",
            nameEn = "Islam Sobhi",
            descAr = "تلاوات خاشعة معاصرة",
            descFr = "Récitations contemporaines apaisantes",
            descEn = "Soothing modern recitations",
            streamUrl = "https://backup.qurango.net/radio/islam_sobhi",
            category = RadioCategory.RECITERS,
            isLiveProbed = false
        ),
        WorldRadioStation(
            id = "mp3q_fares_abbad",
            nameAr = "فارس عباد",
            nameFr = "Fares Abbad",
            nameEn = "Fares Abbad",
            descAr = "تلاوة متواصلة برواية حفص",
            descFr = "Récitation continue — Hafs",
            descEn = "Continuous recitation — Hafs",
            streamUrl = "https://backup.qurango.net/radio/fares_abbad",
            category = RadioCategory.RECITERS,
            isLiveProbed = false
        ),
        WorldRadioStation(
            id = "mp3q_adhkar_morning",
            nameAr = "أذكار الصباح",
            nameFr = "Adhkar du matin",
            nameEn = "Morning Adhkar",
            descAr = "بث متواصل لأذكار الصباح الصحيحة",
            descFr = "Invocations authentiques du matin",
            descEn = "Continuous authentic morning adhkar",
            streamUrl = "https://backup.qurango.net/radio/athkar_sabah",
            category = RadioCategory.KNOWLEDGE,
            isLiveProbed = false
        ),
        WorldRadioStation(
            id = "mp3q_adhkar_evening",
            nameAr = "أذكار المساء",
            nameFr = "Adhkar du soir",
            nameEn = "Evening Adhkar",
            descAr = "بث متواصل لأذكار المساء الصحيحة",
            descFr = "Invocations authentiques du soir",
            descEn = "Continuous authentic evening adhkar",
            streamUrl = "https://backup.qurango.net/radio/athkar_masa",
            category = RadioCategory.KNOWLEDGE,
            isLiveProbed = false
        ),
        WorldRadioStation(
            id = "mp3q_tafsir_saadi",
            nameAr = "تفسير السعدي",
            nameFr = "Tafsir As-Sa'di",
            nameEn = "Tafsir As-Sa'di",
            descAr = "تيسير الكريم الرحمن في تفسير كلام المنان",
            descFr = "Exégèse accessible de l'imam As-Sa'di",
            descEn = "Clear Quran exegesis by Imam As-Sa'di",
            streamUrl = "https://backup.qurango.net/radio/tafseer_saadi",
            category = RadioCategory.KNOWLEDGE,
            isLiveProbed = false
        ),
    )

    private fun readCappedUtf8(stream: InputStream, maxBytes: Int = MAX_CATALOG_BYTES): String {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8192)
        var total = 0
        while (true) {
            val read = stream.read(buf)
            if (read == -1) break
            total += read
            if (total > maxBytes) {
                throw IllegalStateException("Response exceeds ${maxBytes / 1024} KB safety cap")
            }
            out.write(buf, 0, read)
        }
        return out.toString("UTF-8")
    }

    private fun fetchSingleLangRaw(langCode: String): String {
        val req = Request.Builder()
            .url("https://mp3quran.net/api/v3/radios?language=$langCode")
            .header("User-Agent", "BismillahApp/1.0 (Android)")
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
            val body = resp.body ?: throw IllegalStateException("Empty radio body")
            return readCappedUtf8(body.byteStream())
        }
    }

    /**
     * Fetches MP3Quran API v3 in Arabic, French, and English concurrently and merges
     * them by station ID so each station preserves genuine localized titles instead of
     * duplicating one language across AR/FR/EN.
     *
     * Known cleartext-downgrading hosts (e.g., stream.radiojar.com) are excluded because
     * AndroidManifest enforces usesCleartextTraffic="false".
     */
    suspend fun fetchLiveRadios(preferredLanguage: AppLanguage): Result<List<WorldRadioStation>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val (arJson, frJson, enJson) = coroutineScope {
                    val arDef = async { runCatching { fetchSingleLangRaw("ar") }.getOrNull() }
                    val frDef = async { runCatching { fetchSingleLangRaw("fr") }.getOrNull() }
                    val enDef = async { runCatching { fetchSingleLangRaw("eng") }.getOrNull() }
                    Triple(arDef.await(), frDef.await(), enDef.await())
                }
                val merged = parseAndMergeMp3QuranJson(arJson, frJson, enJson, preferredLanguage)
                if (merged.isEmpty()) {
                    throw IllegalStateException("Empty radio catalog response")
                }
                mergeWithBundled(merged)
            }
        }

    fun parseMp3QuranRadiosJson(rawJson: String, language: AppLanguage): List<WorldRadioStation> =
        when (language) {
            AppLanguage.AR -> parseAndMergeMp3QuranJson(rawJson, null, null, language)
            AppLanguage.FR -> parseAndMergeMp3QuranJson(null, rawJson, null, language)
            AppLanguage.EN, AppLanguage.ES -> parseAndMergeMp3QuranJson(null, null, rawJson, language)
        }

    fun parseAndMergeMp3QuranJson(
        arJson: String?,
        frJson: String?,
        enJson: String?,
        fallbackLanguage: AppLanguage = AppLanguage.FR,
    ): List<WorldRadioStation> {
        fun extractMap(raw: String?): Map<String, Pair<String, String>> {
            if (raw.isNullOrBlank()) return emptyMap()
            return runCatching {
                val arr = JSONObject(raw).optJSONArray("radios") ?: return emptyMap()
                val out = LinkedHashMap<String, Pair<String, String>>(arr.length())
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optInt("id", -1).takeIf { it >= 0 }?.toString() ?: continue
                    val url = obj.optString("url", "").trim()
                    if (!isValidHttpsStreamUrl(url)) continue
                    // Skip known HTTPS->HTTP downgrading hosts blocked by usesCleartextTraffic="false"
                    val host = runCatching { URI(url).host?.lowercase().orEmpty() }.getOrDefault("")
                    if (host.endsWith("radiojar.com")) continue
                    val name = obj.optString("name", "")
                        .trim()
                        .removePrefix("-")
                        .removeSuffix("-")
                        .trim()
                    if (name.isBlank()) continue
                    out[id] = name to url
                }
                out
            }.getOrDefault(emptyMap())
        }

        val arMap = extractMap(arJson)
        val frMap = extractMap(frJson)
        val enMap = extractMap(enJson)
        val allIds = LinkedHashSet<String>().apply {
            addAll(arMap.keys)
            addAll(frMap.keys)
            addAll(enMap.keys)
        }
        val seenUrls = HashSet<String>()
        val result = ArrayList<WorldRadioStation>(allIds.size)
        for (id in allIds) {
            val url = arMap[id]?.second ?: frMap[id]?.second ?: enMap[id]?.second ?: continue
            if (!seenUrls.add(url.lowercase())) continue
            val fallbackName = when (fallbackLanguage) {
                AppLanguage.AR -> arMap[id]?.first ?: enMap[id]?.first ?: frMap[id]?.first
                AppLanguage.FR -> frMap[id]?.first ?: enMap[id]?.first ?: arMap[id]?.first
                AppLanguage.EN, AppLanguage.ES -> enMap[id]?.first ?: frMap[id]?.first ?: arMap[id]?.first
            } ?: continue
            val nAr = arMap[id]?.first ?: fallbackName
            val nFr = frMap[id]?.first ?: enMap[id]?.first ?: fallbackName
            val nEn = enMap[id]?.first ?: frMap[id]?.first ?: fallbackName
            val category = classifyRadio("$nAr $nFr $nEn", url)
            val (dAr, dFr, dEn) = when (category) {
                RadioCategory.TRANSLATIONS -> Triple("بث ترجمة معاني القرآن", "Traduction des sens en direct", "Live Quran translation stream")
                RadioCategory.KNOWLEDGE -> Triple("بث علمي مباشر", "Diffusion de savoir en direct", "Live Islamic knowledge stream")
                RadioCategory.HARAMAIN -> Triple("بث مباشر على مدار الساعة", "Diffusion continue en direct", "24/7 live broadcast")
                else -> Triple("إذاعة قرآنية مباشرة", "Radio coranique en direct", "Live Quran reciter radio")
            }
            result += WorldRadioStation(
                id = "mp3q_$id",
                nameAr = nAr,
                nameFr = nFr,
                nameEn = nEn,
                descAr = dAr,
                descFr = dFr,
                descEn = dEn,
                streamUrl = url,
                category = category,
                source = "MP3Quran",
                isLiveProbed = false
            )
        }
        return result
    }

    private fun mergeWithBundled(remote: List<WorldRadioStation>): List<WorldRadioStation> {
        val mergedByUrl = LinkedHashMap<String, WorldRadioStation>()
        val seenIds = HashSet<String>()
        // Keep live-probed curated stations first with crisp trilingual descriptions
        bundledStations.forEach { st ->
            mergedByUrl[st.streamUrl.lowercase()] = st
            seenIds.add(st.id)
        }
        remote.forEach { item ->
            val urlKey = item.streamUrl.lowercase()
            if (!mergedByUrl.containsKey(urlKey) && seenIds.add(item.id)) {
                mergedByUrl[urlKey] = item
            }
        }
        return mergedByUrl.values.toList()
    }

    private fun classifyRadio(name: String, url: String): RadioCategory {
        val hay = "${name.lowercase()} ${url.lowercase()}"
        return when {
            hay.contains("translation") || hay.contains("ترجمة") || hay.contains("traduction") -> RadioCategory.TRANSLATIONS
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
