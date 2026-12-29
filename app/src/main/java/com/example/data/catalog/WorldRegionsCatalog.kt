package com.example.data.catalog

import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class WorldCityPreset(
    val id: String,
    val nameAr: String,
    val nameLatin: String,
    val regionNameAr: String,
    val regionNameLatin: String,
    val lat: Double,
    val lng: Double,
    val timeZoneId: String,
) {
    fun name(lang: AppLanguage): String = if (lang == AppLanguage.AR) nameAr else nameLatin
    fun regionName(lang: AppLanguage): String = if (lang == AppLanguage.AR) regionNameAr else regionNameLatin
}

data class WorldCountryPreset(
    val isoCode: String,
    val nameAr: String,
    val nameFr: String,
    val nameEn: String,
    val nameEs: String,
    val continentKey: String,
    val defaultLat: Double,
    val defaultLng: Double,
    val timeZoneId: String,
    val defaultMethodId: String,
    val defaultAsrJuristic: String = "STANDARD",
    val defaultLangCode: String = "fr",
    val defaultUse24Hour: Boolean = true,
    val cities: List<WorldCityPreset> = emptyList(),
) {
    fun name(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> nameAr
        AppLanguage.FR -> nameFr
        AppLanguage.EN -> nameEn
        AppLanguage.ES -> nameEs
    }

    fun continentLabel(lang: AppLanguage): String = when (continentKey) {
        "africa" -> when (lang) {
            AppLanguage.AR -> "إفريقيا"
            AppLanguage.FR -> "Afrique"
            AppLanguage.EN -> "Africa"
            AppLanguage.ES -> "África"
        }
        "europe" -> when (lang) {
            AppLanguage.AR -> "أوروبا"
            AppLanguage.FR -> "Europe"
            AppLanguage.EN -> "Europe"
            AppLanguage.ES -> "Europa"
        }
        "asia" -> when (lang) {
            AppLanguage.AR -> "آسيا والشرق الأوسط"
            AppLanguage.FR -> "Asie & Moyen-Orient"
            AppLanguage.EN -> "Asia & Middle East"
            AppLanguage.ES -> "Asia y Oriente Medio"
        }
        "americas" -> when (lang) {
            AppLanguage.AR -> "الأمريكتان"
            AppLanguage.FR -> "Amériques"
            AppLanguage.EN -> "Americas"
            AppLanguage.ES -> "Américas"
        }
        "oceania" -> when (lang) {
            AppLanguage.AR -> "أوقيانوسيا"
            AppLanguage.FR -> "Océanie"
            AppLanguage.EN -> "Oceania"
            AppLanguage.ES -> "Oceanía"
        }
        else -> when (lang) {
            AppLanguage.AR -> "حول العالم"
            AppLanguage.FR -> "Monde"
            AppLanguage.EN -> "World"
            AppLanguage.ES -> "Mundo"
        }
    }

    fun distinctRegions(): List<Pair<String, String>> =
        cities.map { it.regionNameLatin to it.regionNameAr }.distinct()
}

data class ActiveLocation(
    val countryCode: String,
    val countryNameAr: String,
    val countryNameLatin: String,
    val regionName: String,
    val cityNameAr: String,
    val cityNameLatin: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val isNearestMosqueSynced: Boolean = false,
    val nearestMosqueName: String = "",
    val nearestMosqueNameAr: String = "",
    val nearestMosqueDistanceMeters: Int = -1,
    val nearestMosqueUpdatedAtMs: Long = 0L,
    val nearestMosqueAddress: String = "",
) {
    fun cityLabel(lang: AppLanguage): String = if (lang == AppLanguage.AR) cityNameAr else cityNameLatin
    fun countryLabel(lang: AppLanguage): String = if (lang == AppLanguage.AR) countryNameAr else countryNameLatin
    fun mosqueLabel(lang: AppLanguage): String {
        val candidate = when (lang) {
            AppLanguage.AR -> nearestMosqueNameAr.ifBlank { nearestMosqueName }
            else -> nearestMosqueName.ifBlank { nearestMosqueNameAr }
        }.trim()
        if (candidate.isNotBlank()) return candidate
        return when (lang) {
            AppLanguage.AR -> "مسجد قريب"
            AppLanguage.FR -> "Mosquée proche"
            AppLanguage.EN -> "Nearby mosque"
            AppLanguage.ES -> "Mezquita cercana"
        }
    }
    fun locationWithMosqueLabel(lang: AppLanguage, useArabicDigits: Boolean = false): String {
        if (!isNearestMosqueSynced) return cityLabel(lang)
        val dist = com.example.data.remote.NearestMosqueClient.formatDistance(
            nearestMosqueDistanceMeters,
            lang,
            useArabicDigits,
        )
        val mLabel = mosqueLabel(lang)
        return if (dist.isNotBlank()) "$mLabel · $dist" else mLabel
    }
    fun fullLabel(lang: AppLanguage): String {
        if (isNearestMosqueSynced) {
            val m = mosqueLabel(lang)
            val c = cityLabel(lang)
            return if (c.isNotBlank() && !m.contains(c, ignoreCase = true)) "$m · $c" else m
        }
        val city = cityLabel(lang).ifBlank { countryLabel(lang) }
        val country = countryLabel(lang)
        return if (city.equals(country, ignoreCase = true) || country.isBlank()) city else "$city · $country"
    }
}

data class RegionAutoConfig(
    val countryCode: String,
    val timeZoneId: String,
    val defaultMethodId: String,
    val defaultAsrJuristic: String,
    val defaultLangCode: String,
    val defaultUse24Hour: Boolean,
)

/**
 * Comprehensive world regions catalog covering ALL ISO-3166-1 countries/territories
 * via curated sovereign metadata merged with [Locale.getISOCountries].
 * Auto-adapts timezone (with DST), official prayer calculation method, Asr madhhab,
 * suggested language, and 12h/24h time format.
 */
object WorldRegionsCatalog {

    private val moroccoCities: List<WorldCityPreset> = listOf(
        WorldCityPreset("ma_rabat", "الرباط", "Rabat", "الرباط سلا القنيطرة", "Rabat-Salé-Kénitra", 34.0209, -6.8416, "Africa/Casablanca"),
        WorldCityPreset("ma_sale", "سلا", "Salé", "الرباط سلا القنيطرة", "Rabat-Salé-Kénitra", 34.0531, -6.7985, "Africa/Casablanca"),
        WorldCityPreset("ma_kenitra", "القنيطرة", "Kénitra", "الرباط سلا القنيطرة", "Rabat-Salé-Kénitra", 34.2610, -6.5802, "Africa/Casablanca"),
        WorldCityPreset("ma_casablanca", "الدار البيضاء", "Casablanca", "الدار البيضاء سطات", "Casablanca-Settat", 33.5731, -7.5898, "Africa/Casablanca"),
        WorldCityPreset("ma_el_jadida", "الجديدة", "El Jadida", "الدار البيضاء سطات", "Casablanca-Settat", 33.2316, -8.5007, "Africa/Casablanca"),
        WorldCityPreset("ma_settat", "سطات", "Settat", "الدار البيضاء سطات", "Casablanca-Settat", 33.0010, -7.6166, "Africa/Casablanca"),
        WorldCityPreset("ma_mohammedia", "المحمدية", "Mohammédia", "الدار البيضاء سطات", "Casablanca-Settat", 33.6861, -7.3829, "Africa/Casablanca"),
        WorldCityPreset("ma_tanger", "طنجة", "Tanger", "طنجة تطوان الحسيمة", "Tanger-Tétouan-Al Hoceïma", 35.7595, -5.8340, "Africa/Casablanca"),
        WorldCityPreset("ma_tetouan", "تطوان", "Tétouan", "طنجة تطوان الحسيمة", "Tanger-Tétouan-Al Hoceïma", 35.5889, -5.3626, "Africa/Casablanca"),
        WorldCityPreset("ma_al_hoceima", "الحسيمة", "Al Hoceïma", "طنجة تطوان الحسيمة", "Tanger-Tétouan-Al Hoceïma", 35.2517, -3.9372, "Africa/Casablanca"),
        WorldCityPreset("ma_larache", "العرائش", "Larache", "طنجة تطوان الحسيمة", "Tanger-Tétouan-Al Hoceïma", 35.1932, -6.1557, "Africa/Casablanca"),
        WorldCityPreset("ma_fes", "فاس", "Fès", "فاس مكناس", "Fès-Meknès", 34.0181, -5.0078, "Africa/Casablanca"),
        WorldCityPreset("ma_meknes", "مكناس", "Meknès", "فاس مكناس", "Fès-Meknès", 33.8935, -5.5473, "Africa/Casablanca"),
        WorldCityPreset("ma_taza", "تازة", "Taza", "فاس مكناس", "Fès-Meknès", 34.2133, -4.0103, "Africa/Casablanca"),
        WorldCityPreset("ma_oujda", "وجدة", "Oujda", "الشرق", "Oriental", 34.6814, -1.9086, "Africa/Casablanca"),
        WorldCityPreset("ma_nador", "الناظور", "Nador", "الشرق", "Oriental", 35.1681, -2.9335, "Africa/Casablanca"),
        WorldCityPreset("ma_berkane", "بركان", "Berkane", "الشرق", "Oriental", 34.9200, -2.3200, "Africa/Casablanca"),
        WorldCityPreset("ma_marrakech", "مراكش", "Marrakech", "مراكش آسفي", "Marrakech-Safi", 31.6295, -7.9811, "Africa/Casablanca"),
        WorldCityPreset("ma_safi", "آسفي", "Safi", "مراكش آسفي", "Marrakech-Safi", 32.2994, -9.2372, "Africa/Casablanca"),
        WorldCityPreset("ma_essaouira", "الصويرة", "Essaouira", "مراكش آسفي", "Marrakech-Safi", 31.5085, -9.7595, "Africa/Casablanca"),
        WorldCityPreset("ma_beni_mellal", "بني ملال", "Béni Mellal", "بني ملال خنيفرة", "Béni Mellal-Khénifra", 32.3373, -6.3498, "Africa/Casablanca"),
        WorldCityPreset("ma_khouribga", "خريبكة", "Khouribga", "بني ملال خنيفرة", "Béni Mellal-Khénifra", 32.8811, -6.9063, "Africa/Casablanca"),
        WorldCityPreset("ma_agadir", "أكادير", "Agadir", "سوس ماسة", "Souss-Massa", 30.4278, -9.5981, "Africa/Casablanca"),
        WorldCityPreset("ma_taroudant", "تارودانت", "Taroudant", "سوس ماسة", "Souss-Massa", 30.4703, -8.8770, "Africa/Casablanca"),
        WorldCityPreset("ma_errachidia", "الرشيدية", "Errachidia", "درعة تافيلالت", "Drâa-Tafilalet", 31.9314, -4.4244, "Africa/Casablanca"),
        WorldCityPreset("ma_ouarzazate", "ورزازات", "Ouarzazate", "درعة تافيلالت", "Drâa-Tafilalet", 30.9335, -6.9370, "Africa/Casablanca"),
        WorldCityPreset("ma_guelmim", "كلميم", "Guelmim", "كلميم واد نون", "Guelmim-Oued Noun", 28.9870, -10.0574, "Africa/Casablanca"),
        WorldCityPreset("ma_laayoune", "العيون", "Laâyoune", "العيون الساقية الحمراء", "Laâyoune-Sakia El Hamra", 27.1536, -13.2033, "Africa/Casablanca"),
        WorldCityPreset("ma_dakhla", "الداخلة", "Dakhla", "الداخلة وادي الذهب", "Dakhla-Oued Ed-Dahab", 23.6848, -15.9570, "Africa/Casablanca"),
    )

    private val curatedCountries: List<WorldCountryPreset> = listOf(
        // Maghreb & North Africa
        WorldCountryPreset("MA", "المغرب", "Maroc", "Morocco", "Marruecos", "africa", 34.0209, -6.8416, "Africa/Casablanca", "HABOUS_MOROCCO", "STANDARD", "fr", true, moroccoCities),
        WorldCountryPreset("DZ", "الجزائر", "Algérie", "Algeria", "Argelia", "africa", 36.7538, 3.0588, "Africa/Algiers", "ALGERIA", "STANDARD", "fr", true, listOf(
            WorldCityPreset("dz_algiers", "الجزائر", "Alger", "الوسط", "Centre", 36.7538, 3.0588, "Africa/Algiers"),
            WorldCityPreset("dz_oran", "وهران", "Oran", "الغرب", "Ouest", 35.6977, -0.6308, "Africa/Algiers"),
            WorldCityPreset("dz_constantine", "قسنطينة", "Constantine", "الشرق", "Est", 36.3650, 6.6147, "Africa/Algiers"),
            WorldCityPreset("dz_annaba", "عنابة", "Annaba", "الشرق", "Est", 36.9000, 7.7667, "Africa/Algiers"),
            WorldCityPreset("dz_tlemcen", "تلمسان", "Tlemcen", "الغرب", "Ouest", 34.8783, -1.3150, "Africa/Algiers"),
            WorldCityPreset("dz_tamanrasset", "تمنراست", "Tamanrasset", "الجنوب", "Sud", 22.7850, 5.5228, "Africa/Algiers"),
        )),
        WorldCountryPreset("TN", "تونس", "Tunisie", "Tunisia", "Túnez", "africa", 36.8065, 10.1815, "Africa/Tunis", "TUNISIA", "STANDARD", "fr", true, listOf(
            WorldCityPreset("tn_tunis", "تونس", "Tunis", "الشمال", "Nord", 36.8065, 10.1815, "Africa/Tunis"),
            WorldCityPreset("tn_sfax", "صفاقس", "Sfax", "الوسط", "Centre", 34.7406, 10.7603, "Africa/Tunis"),
            WorldCityPreset("tn_sousse", "سوسة", "Sousse", "الساحل", "Sahel", 35.8256, 10.6369, "Africa/Tunis"),
            WorldCityPreset("tn_kairouan", "القيروان", "Kairouan", "الوسط", "Centre", 35.6781, 10.0963, "Africa/Tunis"),
        )),
        WorldCountryPreset("LY", "ليبيا", "Libye", "Libya", "Libia", "africa", 32.8872, 13.1913, "Africa/Tripoli", "EGYPT", "STANDARD", "ar", true, listOf(
            WorldCityPreset("ly_tripoli", "طرابلس", "Tripoli", "طرابلس", "Tripolitaine", 32.8872, 13.1913, "Africa/Tripoli"),
            WorldCityPreset("ly_benghazi", "بنغازي", "Benghazi", "برقة", "Cyrénaïque", 32.1194, 20.0868, "Africa/Tripoli"),
        )),
        WorldCountryPreset("MR", "موريتانيا", "Mauritanie", "Mauritania", "Mauritania", "africa", 18.0735, -15.9582, "Africa/Nouakchott", "MWL", "STANDARD", "ar", true, listOf(
            WorldCityPreset("mr_nouakchott", "نواكشوط", "Nouakchott", "نواكشوط", "Nouakchott", 18.0735, -15.9582, "Africa/Nouakchott"),
            WorldCityPreset("mr_nouadhibou", "نواذيبو", "Nouadhibou", "داخلة نواذيبو", "Dakhlet Nouadhibou", 20.9310, -17.0347, "Africa/Nouakchott"),
        )),
        WorldCountryPreset("EG", "مصر", "Égypte", "Egypt", "Egipto", "africa", 30.0444, 31.2357, "Africa/Cairo", "EGYPT", "STANDARD", "ar", false, listOf(
            WorldCityPreset("eg_cairo", "القاهرة", "Cairo", "القاهرة", "Cairo", 30.0444, 31.2357, "Africa/Cairo"),
            WorldCityPreset("eg_alex", "الإسكندرية", "Alexandria", "الإسكندرية", "Alexandria", 31.2001, 29.9187, "Africa/Cairo"),
            WorldCityPreset("eg_giza", "الجيزة", "Giza", "الجيزة", "Giza", 30.0131, 31.2089, "Africa/Cairo"),
            WorldCityPreset("eg_luxor", "الأقصر", "Luxor", "الأقصر", "Luxor", 25.6872, 32.6396, "Africa/Cairo"),
        )),
        // West / East / Central / Southern Africa
        WorldCountryPreset("SN", "السنغال", "Sénégal", "Senegal", "Senegal", "africa", 14.7167, -17.4677, "Africa/Dakar", "MWL", "STANDARD", "fr", true, listOf(
            WorldCityPreset("sn_dakar", "داكار", "Dakar", "داكار", "Dakar", 14.7167, -17.4677, "Africa/Dakar"),
            WorldCityPreset("sn_touba", "طوبى", "Touba", "ديوربيل", "Diourbel", 14.8500, -15.8833, "Africa/Dakar"),
        )),
        WorldCountryPreset("CI", "ساحل العاج", "Côte d'Ivoire", "Ivory Coast", "Costa de Marfil", "africa", 5.3600, -4.0083, "Africa/Abidjan", "MWL", "STANDARD", "fr", true),
        WorldCountryPreset("ML", "مالي", "Mali", "Mali", "Malí", "africa", 12.6392, -8.0029, "Africa/Bamako", "MWL", "STANDARD", "fr", true),
        WorldCountryPreset("NG", "نيجيريا", "Nigéria", "Nigeria", "Nigeria", "africa", 9.0765, 7.3986, "Africa/Lagos", "MWL", "STANDARD", "en", false, listOf(
            WorldCityPreset("ng_abuja", "أبوجا", "Abuja", "أبوجا", "FCT", 9.0765, 7.3986, "Africa/Lagos"),
            WorldCityPreset("ng_lagos", "لاغوس", "Lagos", "لاغوس", "Lagos", 6.5244, 3.3792, "Africa/Lagos"),
            WorldCityPreset("ng_kano", "كانو", "Kano", "كانو", "Kano", 12.0022, 8.5920, "Africa/Lagos"),
        )),
        WorldCountryPreset("SD", "السودان", "Soudan", "Sudan", "Sudán", "africa", 15.5007, 32.5599, "Africa/Khartoum", "EGYPT", "STANDARD", "ar", false),
        WorldCountryPreset("SO", "الصومال", "Somalie", "Somalia", "Somalia", "africa", 2.0469, 45.3182, "Africa/Mogadishu", "MWL", "STANDARD", "ar", false),
        WorldCountryPreset("DJ", "جيبوتي", "Djibouti", "Djibouti", "Yibuti", "africa", 11.5721, 43.1456, "Africa/Djibouti", "MWL", "STANDARD", "fr", true),
        WorldCountryPreset("KM", "جزر القمر", "Comores", "Comoros", "Comoras", "africa", -11.7172, 43.2473, "Indian/Comoro", "MWL", "STANDARD", "fr", true),
        WorldCountryPreset("CM", "الكاميرون", "Cameroun", "Cameroon", "Camerún", "africa", 3.8480, 11.5021, "Africa/Douala", "MWL", "STANDARD", "fr", true),
        WorldCountryPreset("GN", "غينيا", "Guinée", "Guinea", "Guinea", "africa", 9.6412, -13.5784, "Africa/Conakry", "MWL", "STANDARD", "fr", true),
        WorldCountryPreset("NE", "النيجر", "Niger", "Niger", "Níger", "africa", 13.5116, 2.1254, "Africa/Niamey", "MWL", "STANDARD", "fr", true),
        WorldCountryPreset("BF", "بوركينا فاسو", "Burkina Faso", "Burkina Faso", "Burkina Faso", "africa", 12.3714, -1.5197, "Africa/Ouagadougou", "MWL", "STANDARD", "fr", true),
        WorldCountryPreset("TD", "تشاد", "Tchad", "Chad", "Chad", "africa", 12.1348, 15.0557, "Africa/Ndjamena", "MWL", "STANDARD", "fr", true),
        WorldCountryPreset("GA", "الغابون", "Gabon", "Gabon", "Gabón", "africa", 0.4162, 9.4673, "Africa/Libreville", "MWL", "STANDARD", "fr", true),
        WorldCountryPreset("CG", "الكونغو", "Congo", "Congo", "Congo", "africa", -4.2634, 15.2429, "Africa/Brazzaville", "MWL", "STANDARD", "fr", true),
        WorldCountryPreset("CD", "الكونغو الديمقراطية", "RD Congo", "DR Congo", "RD Congo", "africa", -4.4419, 15.2663, "Africa/Kinshasa", "MWL", "STANDARD", "fr", true),
        WorldCountryPreset("ZA", "جنوب إفريقيا", "Afrique du Sud", "South Africa", "Sudáfrica", "africa", -26.2041, 28.0473, "Africa/Johannesburg", "MWL", "HANAFI", "en", true, listOf(
            WorldCityPreset("za_joburg", "جوهانسبرغ", "Johannesburg", "خوتينغ", "Gauteng", -26.2041, 28.0473, "Africa/Johannesburg"),
            WorldCityPreset("za_capetown", "كيب تاون", "Cape Town", "كيب الغربية", "Western Cape", -33.9249, 18.4241, "Africa/Johannesburg"),
        )),
        WorldCountryPreset("KE", "كينيا", "Kenya", "Kenya", "Kenia", "africa", -1.2921, 36.8219, "Africa/Nairobi", "MWL", "STANDARD", "en", true),
        WorldCountryPreset("TZ", "تنزانيا", "Tanzanie", "Tanzania", "Tanzania", "africa", -6.7924, 39.2083, "Africa/Dar_es_Salaam", "MWL", "STANDARD", "en", true),
        WorldCountryPreset("ET", "إثيوبيا", "Éthiopie", "Ethiopia", "Etiopía", "africa", 8.9806, 38.7578, "Africa/Addis_Ababa", "MWL", "STANDARD", "en", true),
        WorldCountryPreset("GH", "غانا", "Ghana", "Ghana", "Ghana", "africa", 5.6037, -0.1870, "Africa/Accra", "MWL", "STANDARD", "en", true),
        WorldCountryPreset("GM", "غامبيا", "Gambie", "Gambia", "Gambia", "africa", 13.4549, -16.5790, "Africa/Banjul", "MWL", "STANDARD", "en", true),
        WorldCountryPreset("MU", "موريشيوس", "Maurice", "Mauritius", "Mauricio", "africa", -20.1609, 57.5012, "Indian/Mauritius", "MWL", "HANAFI", "fr", true),
        WorldCountryPreset("RE", "لا ريونيون", "La Réunion", "Réunion", "Reunión", "africa", -20.8789, 55.4481, "Indian/Reunion", "MWL", "HANAFI", "fr", true),
        WorldCountryPreset("YT", "مايوت", "Mayotte", "Mayotte", "Mayotte", "africa", -12.8275, 45.1662, "Indian/Mayotte", "MWL", "STANDARD", "fr", true),

        // Middle East & Asia
        WorldCountryPreset("SA", "المملكة العربية السعودية", "Arabie saoudite", "Saudi Arabia", "Arabia Saudita", "asia", 24.7136, 46.6753, "Asia/Riyadh", "UMM_AL_QURA", "STANDARD", "ar", false, listOf(
            WorldCityPreset("sa_makkah", "مكة المكرمة", "Makkah", "مكة المكرمة", "Makkah", 21.4225, 39.8262, "Asia/Riyadh"),
            WorldCityPreset("sa_madinah", "المدينة المنورة", "Madinah", "المدينة المنورة", "Madinah", 24.4672, 39.6111, "Asia/Riyadh"),
            WorldCityPreset("sa_riyadh", "الرياض", "Riyadh", "الرياض", "Riyadh", 24.7136, 46.6753, "Asia/Riyadh"),
            WorldCityPreset("sa_jeddah", "جدة", "Jeddah", "مكة المكرمة", "Makkah", 21.4858, 39.1925, "Asia/Riyadh"),
            WorldCityPreset("sa_dammam", "الدمام", "Dammam", "الشرقية", "Eastern", 26.4207, 50.0888, "Asia/Riyadh"),
        )),
        WorldCountryPreset("AE", "الإمارات العربية المتحدة", "Émirats arabes unis", "United Arab Emirates", "Emiratos Árabes Unidos", "asia", 25.2048, 55.2708, "Asia/Dubai", "GULF_UAE", "STANDARD", "ar", false, listOf(
            WorldCityPreset("ae_dubai", "دبي", "Dubai", "دبي", "Dubai", 25.2048, 55.2708, "Asia/Dubai"),
            WorldCityPreset("ae_abudhabi", "أبو ظبي", "Abu Dhabi", "أبو ظبي", "Abu Dhabi", 24.4539, 54.3773, "Asia/Dubai"),
            WorldCityPreset("ae_sharjah", "الشارقة", "Sharjah", "الشارقة", "Sharjah", 25.3463, 55.4209, "Asia/Dubai"),
        )),
        WorldCountryPreset("QA", "قطر", "Qatar", "Qatar", "Catar", "asia", 25.2854, 51.5310, "Asia/Qatar", "QATAR", "STANDARD", "ar", false),
        WorldCountryPreset("KW", "الكويت", "Koweït", "Kuwait", "Kuwait", "asia", 29.3759, 47.9774, "Asia/Kuwait", "KUWAIT", "STANDARD", "ar", false),
        WorldCountryPreset("BH", "البحرين", "Bahreïn", "Bahrain", "Baréin", "asia", 26.2285, 50.5860, "Asia/Bahrain", "GULF_UAE", "STANDARD", "ar", false),
        WorldCountryPreset("OM", "سلطنة عُمان", "Oman", "Oman", "Omán", "asia", 23.5880, 58.3829, "Asia/Muscat", "UMM_AL_QURA", "STANDARD", "ar", false),
        WorldCountryPreset("YE", "اليمن", "Yémen", "Yemen", "Yemen", "asia", 15.3694, 44.1910, "Asia/Aden", "UMM_AL_QURA", "STANDARD", "ar", false),
        WorldCountryPreset("JO", "الأردن", "Jordanie", "Jordan", "Jordania", "asia", 31.9454, 35.9284, "Asia/Amman", "MWL", "STANDARD", "ar", false),
        WorldCountryPreset("PS", "فلسطين", "Palestine", "Palestine", "Palestina", "asia", 31.7683, 35.2137, "Asia/Jerusalem", "MWL", "STANDARD", "ar", true, listOf(
            WorldCityPreset("ps_quds", "القدس الشريف", "Al-Quds", "القدس", "Jerusalem", 31.7683, 35.2137, "Asia/Jerusalem"),
            WorldCityPreset("ps_gaza", "غزة", "Gaza", "غزة", "Gaza", 31.5017, 34.4668, "Asia/Gaza"),
            WorldCityPreset("ps_ramallah", "رام الله", "Ramallah", "رام الله", "Ramallah", 31.9038, 35.2034, "Asia/Hebron"),
        )),
        WorldCountryPreset("LB", "لبنان", "Liban", "Lebanon", "Líbano", "asia", 33.8938, 35.5018, "Asia/Beirut", "EGYPT", "STANDARD", "ar", true),
        WorldCountryPreset("SY", "سوريا", "Syrie", "Syria", "Siria", "asia", 33.5138, 36.2765, "Asia/Damascus", "EGYPT", "HANAFI", "ar", true),
        WorldCountryPreset("IQ", "العراق", "Irak", "Iraq", "Irak", "asia", 33.3152, 44.3661, "Asia/Baghdad", "EGYPT", "HANAFI", "ar", false),
        WorldCountryPreset("TR", "تركيا", "Turquie", "Turkey", "Turquía", "asia", 41.0082, 28.9784, "Europe/Istanbul", "DIYANET_TURKEY", "HANAFI", "en", true, listOf(
            WorldCityPreset("tr_istanbul", "إسطنبول", "Istanbul", "مرمرة", "Marmara", 41.0082, 28.9784, "Europe/Istanbul"),
            WorldCityPreset("tr_ankara", "أنقرة", "Ankara", "الأناضول الوسطى", "Central Anatolia", 39.9334, 32.8597, "Europe/Istanbul"),
            WorldCityPreset("tr_konya", "قونية", "Konya", "الأناضول الوسطى", "Central Anatolia", 37.8746, 32.4932, "Europe/Istanbul"),
            WorldCityPreset("tr_izmir", "إزمير", "Izmir", "إيجة", "Aegean", 38.4237, 27.1428, "Europe/Istanbul"),
        )),
        WorldCountryPreset("IR", "إيران", "Iran", "Iran", "Irán", "asia", 35.6892, 51.3890, "Asia/Tehran", "TEHRAN", "STANDARD", "en", true),
        WorldCountryPreset("PK", "باكستان", "Pakistan", "Pakistan", "Pakistán", "asia", 24.8607, 67.0011, "Asia/Karachi", "KARACHI", "HANAFI", "en", false, listOf(
            WorldCityPreset("pk_karachi", "كراتشي", "Karachi", "السند", "Sindh", 24.8607, 67.0011, "Asia/Karachi"),
            WorldCityPreset("pk_lahore", "لاهور", "Lahore", "البنجاب", "Punjab", 31.5204, 74.3587, "Asia/Karachi"),
            WorldCityPreset("pk_islamabad", "إسلام آباد", "Islamabad", "العاصمة", "Capital", 33.6844, 73.0479, "Asia/Karachi"),
        )),
        WorldCountryPreset("IN", "الهند", "Inde", "India", "India", "asia", 28.6139, 77.2090, "Asia/Kolkata", "KARACHI", "HANAFI", "en", false, listOf(
            WorldCityPreset("in_delhi", "نيودلهي", "New Delhi", "دلهي", "Delhi", 28.6139, 77.2090, "Asia/Kolkata"),
            WorldCityPreset("in_mumbai", "مومباي", "Mumbai", "ماهاراشترا", "Maharashtra", 19.0760, 72.8777, "Asia/Kolkata"),
            WorldCityPreset("in_hyderabad", "حيدر آباد", "Hyderabad", "تيلانغانا", "Telangana", 17.3850, 78.4867, "Asia/Kolkata"),
        )),
        WorldCountryPreset("BD", "بنغلاديش", "Bangladesh", "Bangladesh", "Bangladés", "asia", 23.8103, 90.4125, "Asia/Dhaka", "KARACHI", "HANAFI", "en", false),
        WorldCountryPreset("AF", "أفغانستان", "Afghanistan", "Afghanistan", "Afganistán", "asia", 34.5553, 69.2075, "Asia/Kabul", "KARACHI", "HANAFI", "en", true),
        WorldCountryPreset("MY", "ماليزيا", "Malaisie", "Malaysia", "Malasia", "asia", 3.1390, 101.6869, "Asia/Kuala_Lumpur", "JAKIM_MALAYSIA", "STANDARD", "en", false, listOf(
            WorldCityPreset("my_kl", "كوالالمبور", "Kuala Lumpur", "كوالالمبور", "Kuala Lumpur", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
            WorldCityPreset("my_penang", "بينانغ", "Penang", "بينانغ", "Penang", 5.4141, 100.3288, "Asia/Kuala_Lumpur"),
        )),
        WorldCountryPreset("ID", "إندونيسيا", "Indonésie", "Indonesia", "Indonesia", "asia", -6.2088, 106.8456, "Asia/Jakarta", "KEMENAG_INDONESIA", "STANDARD", "en", true, listOf(
            WorldCityPreset("id_jakarta", "جاكرتا", "Jakarta", "جاوة الغربية", "Java", -6.2088, 106.8456, "Asia/Jakarta"),
            WorldCityPreset("id_surabaya", "سورابايا", "Surabaya", "جاوة الشرقية", "East Java", -7.2575, 112.7521, "Asia/Jakarta"),
            WorldCityPreset("id_banda_aceh", "باندا آتشيه", "Banda Aceh", "آتشيه", "Aceh", 5.5483, 95.3238, "Asia/Jakarta"),
        )),
        WorldCountryPreset("SG", "سنغافورة", "Singapour", "Singapore", "Singapur", "asia", 1.3521, 103.8198, "Asia/Singapore", "MUIS_SINGAPORE", "STANDARD", "en", true),
        WorldCountryPreset("BN", "بروناي", "Brunei", "Brunei", "Brunéi", "asia", 4.9031, 114.9398, "Asia/Brunei", "JAKIM_MALAYSIA", "STANDARD", "en", true),
        WorldCountryPreset("UZ", "أوزبكستان", "Ouzbékistan", "Uzbekistan", "Uzbekistán", "asia", 41.2995, 69.2401, "Asia/Tashkent", "MWL", "HANAFI", "en", true),
        WorldCountryPreset("KZ", "كازاخستان", "Kazakhstan", "Kazakhstan", "Kazajistán", "asia", 43.2220, 76.8512, "Asia/Almaty", "MWL", "HANAFI", "en", true),
        WorldCountryPreset("AZ", "أذربيجان", "Azerbaïdjan", "Azerbaijan", "Azerbaiyán", "asia", 40.4093, 49.8671, "Asia/Baku", "MWL", "HANAFI", "en", true),
        WorldCountryPreset("JP", "اليابان", "Japon", "Japan", "Japón", "asia", 35.6762, 139.6503, "Asia/Tokyo", "MWL", "STANDARD", "en", true),
        WorldCountryPreset("CN", "الصين", "Chine", "China", "China", "asia", 39.9042, 116.4074, "Asia/Shanghai", "MWL", "HANAFI", "en", true),
        WorldCountryPreset("KR", "كوريا الجنوبية", "Corée du Sud", "South Korea", "Corea del Sur", "asia", 37.5665, 126.9780, "Asia/Seoul", "MWL", "STANDARD", "en", true),
        WorldCountryPreset("TH", "تايلاند", "Thaïlande", "Thailand", "Tailandia", "asia", 13.7563, 100.5018, "Asia/Bangkok", "MWL", "STANDARD", "en", true),
        WorldCountryPreset("PH", "الفلبين", "Philippines", "Philippines", "Filipinas", "asia", 14.5995, 120.9842, "Asia/Manila", "MWL", "STANDARD", "en", false),

        // Europe
        WorldCountryPreset("FR", "فرنسا", "France", "France", "Francia", "europe", 48.8566, 2.3522, "Europe/Paris", "UOIF_FRANCE", "STANDARD", "fr", true, listOf(
            WorldCityPreset("fr_paris", "باريس", "Paris", "إيل دو فرانس", "Île-de-France", 48.8566, 2.3522, "Europe/Paris"),
            WorldCityPreset("fr_marseille", "مارسيليا", "Marseille", "بروفانس", "PACA", 43.2965, 5.3698, "Europe/Paris"),
            WorldCityPreset("fr_lyon", "ليون", "Lyon", "أوفيرن رون ألب", "Auvergne-Rhône-Alpes", 45.7640, 4.8357, "Europe/Paris"),
            WorldCityPreset("fr_toulouse", "تولوز", "Toulouse", "أوكسيتانيا", "Occitanie", 43.6047, 1.4442, "Europe/Paris"),
            WorldCityPreset("fr_lille", "ليل", "Lille", "أو دو فرانس", "Hauts-de-France", 50.6292, 3.0573, "Europe/Paris"),
            WorldCityPreset("fr_strasbourg", "ستراسبورغ", "Strasbourg", "غراند إيست", "Grand Est", 48.5734, 7.7521, "Europe/Paris"),
            WorldCityPreset("fr_bordeaux", "بوردو", "Bordeaux", "نوفيل أكيتين", "Nouvelle-Aquitaine", 44.8378, -0.5792, "Europe/Paris"),
            WorldCityPreset("fr_nantes", "نانت", "Nantes", "بايي دو لا لوار", "Pays de la Loire", 47.2184, -1.5536, "Europe/Paris"),
        )),
        WorldCountryPreset("BE", "بلجيكا", "Belgique", "Belgium", "Bélgica", "europe", 50.8503, 4.3517, "Europe/Brussels", "MWL", "STANDARD", "fr", true, listOf(
            WorldCityPreset("be_brussels", "بروكسل", "Bruxelles", "بروكسل", "Bruxelles", 50.8503, 4.3517, "Europe/Brussels"),
            WorldCityPreset("be_antwerp", "أنتويرب", "Anvers", "فلاندرز", "Flandre", 51.2194, 4.4025, "Europe/Brussels"),
            WorldCityPreset("be_liege", "لييج", "Liège", "والونيا", "Wallonie", 50.6326, 5.5797, "Europe/Brussels"),
        )),
        WorldCountryPreset("CH", "سويسرا", "Suisse", "Switzerland", "Suiza", "europe", 46.2044, 6.1432, "Europe/Zurich", "MWL", "STANDARD", "fr", true, listOf(
            WorldCityPreset("ch_geneva", "جنيف", "Genève", "جنيف", "Genève", 46.2044, 6.1432, "Europe/Zurich"),
            WorldCityPreset("ch_zurich", "زيورخ", "Zurich", "زيورخ", "Zürich", 47.3769, 8.5417, "Europe/Zurich"),
            WorldCityPreset("ch_lausanne", "لوزان", "Lausanne", "فو", "Vaud", 46.5197, 6.6323, "Europe/Zurich"),
        )),
        WorldCountryPreset("ES", "إسبانيا", "Espagne", "Spain", "España", "europe", 40.4168, -3.7038, "Europe/Madrid", "MWL", "STANDARD", "es", true, listOf(
            WorldCityPreset("es_madrid", "مدريد", "Madrid", "مدريد", "Madrid", 40.4168, -3.7038, "Europe/Madrid"),
            WorldCityPreset("es_barcelona", "برشلونة", "Barcelona", "كتالونيا", "Cataluña", 41.3874, 2.1686, "Europe/Madrid"),
            WorldCityPreset("es_granada", "غرناطة", "Granada", "الأندلس", "Andalucía", 37.1773, -3.5986, "Europe/Madrid"),
            WorldCityPreset("es_cordoba", "قرطبة", "Córdoba", "الأندلس", "Andalucía", 37.8882, -4.7794, "Europe/Madrid"),
            WorldCityPreset("es_sevilla", "إشبيلية", "Sevilla", "الأندلس", "Andalucía", 37.3891, -5.9845, "Europe/Madrid"),
        )),
        WorldCountryPreset("GB", "المملكة المتحدة", "Royaume-Uni", "United Kingdom", "Reino Unido", "europe", 51.5072, -0.1276, "Europe/London", "MWL", "HANAFI", "en", true, listOf(
            WorldCityPreset("gb_london", "لندن", "London", "لندن الكبرى", "Greater London", 51.5072, -0.1276, "Europe/London"),
            WorldCityPreset("gb_birmingham", "برمنغهام", "Birmingham", "ميدلاندز", "West Midlands", 52.4862, -1.8904, "Europe/London"),
            WorldCityPreset("gb_manchester", "مانشستر", "Manchester", "الشمال الغربي", "North West", 53.4808, -2.2426, "Europe/London"),
        )),
        WorldCountryPreset("NL", "هولندا", "Pays-Bas", "Netherlands", "Países Bajos", "europe", 52.3676, 4.9041, "Europe/Amsterdam", "MWL", "STANDARD", "en", true, listOf(
            WorldCityPreset("nl_amsterdam", "أمستردام", "Amsterdam", "شمال هولندا", "North Holland", 52.3676, 4.9041, "Europe/Amsterdam"),
            WorldCityPreset("nl_rotterdam", "روتردام", "Rotterdam", "جنوب هولندا", "South Holland", 51.9244, 4.4777, "Europe/Amsterdam"),
        )),
        WorldCountryPreset("DE", "ألمانيا", "Allemagne", "Germany", "Alemania", "europe", 52.5200, 13.4050, "Europe/Berlin", "DIYANET_TURKEY", "HANAFI", "en", true, listOf(
            WorldCityPreset("de_berlin", "برلين", "Berlin", "برلين", "Berlin", 52.5200, 13.4050, "Europe/Berlin"),
            WorldCityPreset("de_frankfurt", "فرانكفورت", "Frankfurt", "هيسن", "Hesse", 50.1109, 8.6821, "Europe/Berlin"),
            WorldCityPreset("de_munich", "ميونخ", "Munich", "بافاريا", "Bavaria", 48.1351, 11.5820, "Europe/Berlin"),
        )),
        WorldCountryPreset("IT", "إيطاليا", "Italie", "Italy", "Italia", "europe", 41.9028, 12.4964, "Europe/Rome", "MWL", "STANDARD", "en", true, listOf(
            WorldCityPreset("it_rome", "روما", "Rome", "لاتسيو", "Lazio", 41.9028, 12.4964, "Europe/Rome"),
            WorldCityPreset("it_milan", "ميلانو", "Milan", "لومبارديا", "Lombardy", 45.4642, 9.1900, "Europe/Rome"),
        )),
        WorldCountryPreset("PT", "البرتغال", "Portugal", "Portugal", "Portugal", "europe", 38.7223, -9.1393, "Europe/Lisbon", "MWL", "STANDARD", "en", true),
        WorldCountryPreset("LU", "لوكسمبورغ", "Luxembourg", "Luxembourg", "Luxemburgo", "europe", 49.6116, 6.1319, "Europe/Luxembourg", "MWL", "STANDARD", "fr", true),
        WorldCountryPreset("SE", "السويد", "Suède", "Sweden", "Suecia", "europe", 59.3293, 18.0686, "Europe/Stockholm", "MWL", "STANDARD", "en", true),
        WorldCountryPreset("NO", "النرويج", "Norvège", "Norway", "Noruega", "europe", 59.9139, 10.7522, "Europe/Oslo", "MWL", "STANDARD", "en", true),
        WorldCountryPreset("DK", "الدنمارك", "Danemark", "Denmark", "Dinamarca", "europe", 55.6761, 12.5683, "Europe/Copenhagen", "MWL", "STANDARD", "en", true),
        WorldCountryPreset("AT", "النمسا", "Autriche", "Austria", "Austria", "europe", 48.2082, 16.3738, "Europe/Vienna", "DIYANET_TURKEY", "HANAFI", "en", true),
        WorldCountryPreset("BA", "البوسنة والهرسك", "Bosnie-Herzégovine", "Bosnia & Herzegovina", "Bosnia y Herzegovina", "europe", 43.8563, 18.4131, "Europe/Sarajevo", "DIYANET_TURKEY", "HANAFI", "en", true),
        WorldCountryPreset("AL", "ألبانيا", "Albanie", "Albania", "Albania", "europe", 41.3275, 19.8187, "Europe/Tirane", "DIYANET_TURKEY", "HANAFI", "en", true),
        WorldCountryPreset("RU", "روسيا", "Russie", "Russia", "Rusia", "europe", 55.7558, 37.6173, "Europe/Moscow", "MWL", "HANAFI", "en", true),

        // Americas
        WorldCountryPreset("US", "الولايات المتحدة", "États-Unis", "United States", "Estados Unidos", "americas", 40.7128, -74.0060, "America/New_York", "ISNA", "STANDARD", "en", false, listOf(
            WorldCityPreset("us_nyc", "نيويورك", "New York", "الشرق", "East Coast", 40.7128, -74.0060, "America/New_York"),
            WorldCityPreset("us_chicago", "شيكاغو", "Chicago", "الوسط", "Midwest", 41.8781, -87.6298, "America/Chicago"),
            WorldCityPreset("us_houston", "هيوستن", "Houston", "الجنوب", "South", 29.7604, -95.3698, "America/Chicago"),
            WorldCityPreset("us_la", "لوس أنجلوس", "Los Angeles", "الغرب", "West Coast", 34.0522, -118.2437, "America/Los_Angeles"),
            WorldCityPreset("us_detroit", "ديترويت", "Detroit", "الوسط", "Midwest", 42.3314, -83.0458, "America/Detroit"),
        )),
        WorldCountryPreset("CA", "كندا", "Canada", "Canada", "Canadá", "americas", 45.5017, -73.5673, "America/Toronto", "ISNA", "STANDARD", "fr", true, listOf(
            WorldCityPreset("ca_montreal", "مونتريال", "Montréal", "كيبيك", "Québec", 45.5017, -73.5673, "America/Toronto"),
            WorldCityPreset("ca_toronto", "تورونتو", "Toronto", "أونتاريو", "Ontario", 43.6532, -79.3832, "America/Toronto"),
            WorldCityPreset("ca_ottawa", "أوتاوا", "Ottawa", "أونتاريو", "Ontario", 45.4215, -75.6972, "America/Toronto"),
            WorldCityPreset("ca_calgary", "كالغاري", "Calgary", "ألبرتا", "Alberta", 51.0447, -114.0719, "America/Edmonton"),
            WorldCityPreset("ca_vancouver", "فانكوفر", "Vancouver", "كولومبيا البريطانية", "British Columbia", 49.2827, -123.1207, "America/Vancouver"),
        )),
        WorldCountryPreset("BR", "البرازيل", "Brésil", "Brazil", "Brasil", "americas", -23.5505, -46.6333, "America/Sao_Paulo", "MWL", "STANDARD", "en", true),
        WorldCountryPreset("AR", "الأرجنتين", "Argentine", "Argentina", "Argentina", "americas", -34.6037, -58.3816, "America/Argentina/Buenos_Aires", "MWL", "STANDARD", "es", true),
        WorldCountryPreset("MX", "المكسيك", "Mexique", "Mexico", "México", "americas", 19.4326, -99.1332, "America/Mexico_City", "ISNA", "STANDARD", "es", false),
        WorldCountryPreset("CO", "كولومبيا", "Colombie", "Colombia", "Colombia", "americas", 4.7110, -74.0721, "America/Bogota", "ISNA", "STANDARD", "es", false),
        WorldCountryPreset("CL", "تشيلي", "Chili", "Chile", "Chile", "americas", -33.4489, -70.6693, "America/Santiago", "MWL", "STANDARD", "es", true),

        // Oceania
        WorldCountryPreset("AU", "أستراليا", "Australie", "Australia", "Australia", "oceania", -33.8688, 151.2093, "Australia/Sydney", "MWL", "STANDARD", "en", false, listOf(
            WorldCityPreset("au_sydney", "سيدني", "Sydney", "نيو ساوث ويلز", "NSW", -33.8688, 151.2093, "Australia/Sydney"),
            WorldCityPreset("au_melbourne", "ملبورن", "Melbourne", "فيكتوريا", "Victoria", -37.8136, 144.9631, "Australia/Melbourne"),
        )),
        WorldCountryPreset("NZ", "نيوزيلندا", "Nouvelle-Zélande", "New Zealand", "Nueva Zelanda", "oceania", -36.8509, 174.7645, "Pacific/Auckland", "MWL", "STANDARD", "en", false),
    )

    private val curatedByIso: Map<String, WorldCountryPreset> by lazy {
        curatedCountries.associateBy { it.isoCode.uppercase(Locale.ROOT) }
    }

    /** Fallback timezones & approximate coordinates for additional ISO countries not listed above. */
    private fun defaultMetaForIso(iso: String): Triple<String, Pair<Double, Double>, String> {
        val code = iso.uppercase(Locale.ROOT)
        val regionTzMap = mapOf(
            "AD" to Triple("Europe/Andorra", 42.5063 to 1.5218, "europe"),
            "AO" to Triple("Africa/Luanda", -8.8390 to 13.2894, "africa"),
            "AM" to Triple("Asia/Yerevan", 40.1792 to 44.4991, "asia"),
            "BG" to Triple("Europe/Sofia", 42.6977 to 23.3219, "europe"),
            "BI" to Triple("Africa/Bujumbura", -3.3614 to 29.3599, "africa"),
            "BJ" to Triple("Africa/Porto-Novo", 6.4969 to 2.6289, "africa"),
            "BO" to Triple("America/La_Paz", -16.4897 to -68.1193, "americas"),
            "BW" to Triple("Africa/Gaborone", -24.6282 to 25.9231, "africa"),
            "BY" to Triple("Europe/Minsk", 53.9045 to 27.5615, "europe"),
            "CF" to Triple("Africa/Bangui", 4.3947 to 18.5582, "africa"),
            "CR" to Triple("America/Costa_Rica", 9.9281 to -84.0907, "americas"),
            "CU" to Triple("America/Havana", 23.1136 to -82.3666, "americas"),
            "CV" to Triple("Atlantic/Cape_Verde", 14.9330 to -23.5133, "africa"),
            "CY" to Triple("Asia/Nicosia", 35.1856 to 33.3823, "europe"),
            "CZ" to Triple("Europe/Prague", 50.0755 to 14.4378, "europe"),
            "DO" to Triple("America/Santo_Domingo", 18.4861 to -69.9312, "americas"),
            "EC" to Triple("America/Guayaquil", -0.1807 to -78.4678, "americas"),
            "EE" to Triple("Europe/Tallinn", 59.4370 to 24.7536, "europe"),
            "ER" to Triple("Africa/Asmara", 15.3229 to 38.9251, "africa"),
            "FI" to Triple("Europe/Helsinki", 60.1699 to 24.9384, "europe"),
            "GE" to Triple("Asia/Tbilisi", 41.7151 to 44.8271, "asia"),
            "GR" to Triple("Europe/Athens", 37.9838 to 23.7275, "europe"),
            "GT" to Triple("America/Guatemala", 14.6349 to -90.5069, "americas"),
            "GW" to Triple("Africa/Bissau", 11.8817 to -15.6178, "africa"),
            "HN" to Triple("America/Tegucigalpa", 14.0723 to -87.1921, "americas"),
            "HR" to Triple("Europe/Zagreb", 45.8150 to 15.9819, "europe"),
            "HT" to Triple("America/Port-au-Prince", 18.5944 to -72.3074, "americas"),
            "HU" to Triple("Europe/Budapest", 47.4979 to 19.0402, "europe"),
            "IE" to Triple("Europe/Dublin", 53.3498 to -6.2603, "europe"),
            "IS" to Triple("Atlantic/Reykjavik", 64.1466 to -21.9426, "europe"),
            "KG" to Triple("Asia/Bishkek", 42.8746 to 74.5698, "asia"),
            "KH" to Triple("Asia/Phnom_Penh", 11.5564 to 104.9282, "asia"),
            "LA" to Triple("Asia/Vientiane", 17.9757 to 102.6331, "asia"),
            "LK" to Triple("Asia/Colombo", 6.9271 to 79.8612, "asia"),
            "LR" to Triple("Africa/Monrovia", 6.3156 to -10.8074, "africa"),
            "LS" to Triple("Africa/Maseru", -29.3151 to 27.4869, "africa"),
            "LT" to Triple("Europe/Vilnius", 54.6872 to 25.2797, "europe"),
            "LV" to Triple("Europe/Riga", 56.9496 to 24.1052, "europe"),
            "MD" to Triple("Europe/Chisinau", 47.0105 to 28.8638, "europe"),
            "ME" to Triple("Europe/Podgorica", 42.4304 to 19.2594, "europe"),
            "MG" to Triple("Indian/Antananarivo", -18.8792 to 47.5079, "africa"),
            "MK" to Triple("Europe/Skopje", 41.9973 to 21.4280, "europe"),
            "MM" to Triple("Asia/Yangon", 16.8409 to 96.1735, "asia"),
            "MN" to Triple("Asia/Ulaanbaatar", 47.8864 to 106.9057, "asia"),
            "MV" to Triple("Indian/Maldives", 4.1755 to 73.5093, "asia"),
            "MW" to Triple("Africa/Blantyre", -13.9626 to 33.7741, "africa"),
            "MZ" to Triple("Africa/Maputo", -25.9692 to 32.5732, "africa"),
            "NA" to Triple("Africa/Windhoek", -22.5609 to 17.0658, "africa"),
            "NP" to Triple("Asia/Kathmandu", 27.7172 to 85.3240, "asia"),
            "PA" to Triple("America/Panama", 8.9824 to -79.5199, "americas"),
            "PE" to Triple("America/Lima", -12.0464 to -77.0428, "americas"),
            "PL" to Triple("Europe/Warsaw", 52.2297 to 21.0122, "europe"),
            "PY" to Triple("America/Asuncion", -25.2637 to -57.5759, "americas"),
            "RO" to Triple("Europe/Bucharest", 44.4268 to 26.1025, "europe"),
            "RS" to Triple("Europe/Belgrade", 44.7866 to 20.4489, "europe"),
            "RW" to Triple("Africa/Kigali", -1.9441 to 30.0619, "africa"),
            "SC" to Triple("Indian/Mahe", -4.6191 to 55.4513, "africa"),
            "SI" to Triple("Europe/Ljubljana", 46.0569 to 14.5058, "europe"),
            "SK" to Triple("Europe/Bratislava", 48.1486 to 17.1077, "europe"),
            "SL" to Triple("Africa/Freetown", 8.4657 to -13.2317, "africa"),
            "TG" to Triple("Africa/Lome", 6.1256 to 1.2254, "africa"),
            "TJ" to Triple("Asia/Dushanbe", 38.5598 to 68.7870, "asia"),
            "TM" to Triple("Asia/Ashgabat", 37.9601 to 58.3261, "asia"),
            "UG" to Triple("Africa/Kampala", 0.3476 to 32.5825, "africa"),
            "UA" to Triple("Europe/Kyiv", 50.4501 to 30.5234, "europe"),
            "UY" to Triple("America/Montevideo", -34.9011 to -56.1645, "americas"),
            "VE" to Triple("America/Caracas", 10.4806 to -66.9036, "americas"),
            "VN" to Triple("Asia/Ho_Chi_Minh", 10.8231 to 106.6297, "asia"),
            "XK" to Triple("Europe/Belgrade", 42.6629 to 21.1655, "europe"),
            "ZM" to Triple("Africa/Lusaka", -15.3875 to 28.3228, "africa"),
            "ZW" to Triple("Africa/Harare", -17.8252 to 31.0335, "africa"),
        )
        return regionTzMap[code] ?: Triple(java.util.TimeZone.getDefault().id, 0.0 to 0.0, "world")
    }

    private fun stripLatinForPureArabic(input: String): String {
        val cleaned = input.replace(Regex("[A-Za-z]"), "").trim()
        return if (cleaned.any { it in '\u0600'..'\u06FF' }) cleaned else "دولة أخرى"
    }

    /** Full list of ALL ISO-3166-1 countries/territories merged with curated regional data. */
    val allCountries: List<WorldCountryPreset> by lazy {
        val isoCodes = Locale.getISOCountries().map { it.uppercase(Locale.ROOT) }.toSet()
        val arLocale = Locale.Builder().setLanguage("ar").build()
        val frLocale = Locale.FRENCH
        val enLocale = Locale.ENGLISH
        val esLocale = Locale.Builder().setLanguage("es").build()

        val merged = isoCodes.map { iso ->
            curatedByIso[iso] ?: run {
                val (tz, coords, cont) = defaultMetaForIso(iso)
                val loc = Locale.Builder().setRegion(iso).build()
                val nameArRaw = loc.getDisplayCountry(arLocale).ifBlank { "دولة" }
                val nameAr = stripLatinForPureArabic(nameArRaw)
                val nameFr = loc.getDisplayCountry(frLocale).ifBlank { iso }
                val nameEn = loc.getDisplayCountry(enLocale).ifBlank { iso }
                val nameEs = loc.getDisplayCountry(esLocale).ifBlank { nameEn }
                val defaultMethod = when (cont) {
                    "americas" -> "ISNA"
                    "europe" -> "MWL"
                    else -> "MWL"
                }
                val defaultAsr = if (iso in setOf("TJ", "TM", "KG", "KZ", "UZ", "BG", "BA", "AL", "XK")) "HANAFI" else "STANDARD"
                val defaultLang = when (iso) {
                    "BJ", "BI", "CF", "HT", "LU", "MC", "MG", "TG" -> "fr"
                    "BO", "CR", "CU", "DO", "EC", "GQ", "GT", "HN", "NI", "PA", "PE", "PY", "SV", "UY", "VE" -> "es"
                    else -> "en"
                }
                WorldCountryPreset(
                    isoCode = iso,
                    nameAr = nameAr,
                    nameFr = nameFr,
                    nameEn = nameEn,
                    nameEs = nameEs,
                    continentKey = cont,
                    defaultLat = coords.first,
                    defaultLng = coords.second,
                    timeZoneId = tz,
                    defaultMethodId = defaultMethod,
                    defaultAsrJuristic = defaultAsr,
                    defaultLangCode = defaultLang,
                    defaultUse24Hour = iso !in setOf("US", "PH", "CO", "DO", "HN", "GT", "NI", "SV"),
                    cities = listOf(
                        WorldCityPreset(
                            id = "iso_${iso.lowercase(Locale.ROOT)}_main",
                            nameAr = nameAr,
                            nameLatin = nameFr,
                            regionNameAr = nameAr,
                            regionNameLatin = nameFr,
                            lat = coords.first,
                            lng = coords.second,
                            timeZoneId = tz,
                        )
                    ),
                )
            }
        }
        // Neutral international alphabetical sorting (no single country prioritized over others)
        merged.sortedBy { it.nameFr }
    }

    fun findCountry(isoCode: String): WorldCountryPreset? =
        allCountries.find { it.isoCode.equals(isoCode, ignoreCase = true) }

    fun autoConfigForCountry(isoCode: String): RegionAutoConfig {
        val c = findCountry(isoCode) ?: return RegionAutoConfig(
            countryCode = isoCode.trim().uppercase(Locale.ROOT).ifBlank { "SA" },
            timeZoneId = java.util.TimeZone.getDefault().id,
            defaultMethodId = "MWL",
            defaultAsrJuristic = "STANDARD",
            defaultLangCode = "en",
            defaultUse24Hour = true,
        )
        return RegionAutoConfig(
            countryCode = c.isoCode,
            timeZoneId = c.timeZoneId,
            defaultMethodId = c.defaultMethodId,
            defaultAsrJuristic = c.defaultAsrJuristic,
            defaultLangCode = c.defaultLangCode,
            defaultUse24Hour = c.defaultUse24Hour,
        )
    }

    fun searchCountries(query: String): List<WorldCountryPreset> {
        val q = query.trim().lowercase(Locale.ROOT)
        if (q.isBlank()) return allCountries
        return allCountries.filter {
            it.nameAr.lowercase(Locale.ROOT).contains(q) ||
                it.nameFr.lowercase(Locale.ROOT).contains(q) ||
                it.nameEn.lowercase(Locale.ROOT).contains(q) ||
                it.nameEs.lowercase(Locale.ROOT).contains(q) ||
                it.isoCode.lowercase(Locale.ROOT) == q ||
                it.cities.any { city ->
                    city.nameAr.lowercase(Locale.ROOT).contains(q) ||
                        city.nameLatin.lowercase(Locale.ROOT).contains(q) ||
                        city.regionNameLatin.lowercase(Locale.ROOT).contains(q)
                }
        }
    }

    /** Finds the nearest known city (or country capital) to given GPS / map coordinates. */
    fun nearestLocation(lat: Double, lng: Double): Pair<WorldCountryPreset, WorldCityPreset> {
        var bestCountry = allCountries.first()
        var bestCity = bestCountry.cities.firstOrNull() ?: WorldCityPreset(
            "fallback", bestCountry.nameAr, bestCountry.nameFr,
            bestCountry.nameAr, bestCountry.nameFr,
            bestCountry.defaultLat, bestCountry.defaultLng, bestCountry.timeZoneId,
        )
        var bestDist = Double.MAX_VALUE
        var bestIsCurated = false
        for (country in allCountries) {
            val isCurated = curatedByIso.containsKey(country.isoCode)
            val candidates = if (country.cities.isNotEmpty()) country.cities else listOf(
                WorldCityPreset(
                    "iso_${country.isoCode.lowercase(Locale.ROOT)}",
                    country.nameAr, country.nameFr, country.nameAr, country.nameFr,
                    country.defaultLat, country.defaultLng, country.timeZoneId,
                )
            )
            for (city in candidates) {
                val d = haversineKm(lat, lng, city.lat, city.lng)
                val isBetter = d < bestDist - 1e-6 || (kotlin.math.abs(d - bestDist) <= 1e-6 && isCurated && !bestIsCurated)
                if (isBetter) {
                    bestDist = d
                    bestCountry = country
                    bestCity = city
                    bestIsCurated = isCurated
                }
            }
        }
        return bestCountry to bestCity
    }

    /**
     * Single source of truth resolving the user's active coordinates, timezone, and display names.
     * Priority: synced nearest mosque (when auto-sync enabled) > custom world/map/GPS > legacy city preset.
     */
    fun resolveActiveLocation(settings: UserSettings): ActiveLocation {
        if (settings.isNearestMosqueSynced()) {
            val (country, nearestCity) = nearestLocation(settings.nearestMosqueLat, settings.nearestMosqueLng)
            val resolvedTz = nearestCity.timeZoneId.ifBlank { country.timeZoneId }
            return ActiveLocation(
                countryCode = country.isoCode,
                countryNameAr = country.nameAr,
                countryNameLatin = country.nameFr,
                regionName = nearestCity.regionNameLatin,
                cityNameAr = nearestCity.nameAr.ifBlank { country.nameAr },
                cityNameLatin = nearestCity.nameLatin.ifBlank { country.nameFr },
                latitude = settings.nearestMosqueLat,
                longitude = settings.nearestMosqueLng,
                timeZoneId = resolvedTz,
                isNearestMosqueSynced = true,
                nearestMosqueName = settings.nearestMosqueName,
                nearestMosqueNameAr = settings.nearestMosqueNameAr,
                nearestMosqueDistanceMeters = settings.nearestMosqueDistanceMeters,
                nearestMosqueUpdatedAtMs = settings.nearestMosqueUpdatedAtMs,
                nearestMosqueAddress = settings.nearestMosqueAddress,
            )
        }
        if (settings.useCustomLocation && settings.customTimeZoneId.isNotBlank()) {
            val country = findCountry(settings.customCountryCode)
            val cAr = country?.nameAr ?: "الموقع المختار"
            val cLat = country?.nameFr ?: settings.customCountryCode
            val cityAr = settings.customCityNameAr
                .takeIf { it.isNotBlank() && it.none { ch -> ch in 'A'..'Z' || ch in 'a'..'z' } }
                ?: settings.customCityName.takeIf { it.isNotBlank() && it.none { ch -> ch in 'A'..'Z' || ch in 'a'..'z' } }
                ?: country?.cities?.firstOrNull()?.nameAr
                ?: cAr
            val cityLatin = settings.customCityName.ifBlank { country?.cities?.firstOrNull()?.nameLatin ?: cLat }
            return ActiveLocation(
                countryCode = settings.customCountryCode.ifBlank { country?.isoCode ?: "" },
                countryNameAr = cAr,
                countryNameLatin = cLat,
                regionName = settings.customRegionName,
                cityNameAr = cityAr,
                cityNameLatin = cityLatin,
                latitude = settings.customLat,
                longitude = settings.customLng,
                timeZoneId = settings.customTimeZoneId,
            )
        }
        val legacyCity = IslamicCatalogExtras.allCities.find { it.id == settings.selectedCityId }
            ?: IslamicCatalogExtras.allCities.find { it.id == "makkah" }
            ?: IslamicCatalogExtras.allCities.first()
        val matchedCountry = allCountries.find {
            it.nameEn.equals(legacyCity.country, ignoreCase = true) ||
                it.nameFr.equals(legacyCity.country, ignoreCase = true)
        }
        return ActiveLocation(
            countryCode = matchedCountry?.isoCode ?: "",
            countryNameAr = matchedCountry?.nameAr ?: legacyCity.countryLabel(AppLanguage.AR),
            countryNameLatin = matchedCountry?.nameFr ?: legacyCity.countryLabel(AppLanguage.FR),
            regionName = "",
            cityNameAr = legacyCity.nameAr,
            cityNameLatin = legacyCity.nameLatin,
            latitude = legacyCity.latitude,
            longitude = legacyCity.longitude,
            timeZoneId = legacyCity.timeZoneId,
        )
    }

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        return 2 * r * atan2(sqrt(a), sqrt((1 - a).coerceAtLeast(0.0)))
    }
}
