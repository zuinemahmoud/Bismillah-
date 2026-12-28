package com.example.data.catalog

import com.example.i18n.AppLanguage

enum class AdhanAudioLicenseStatus {
    /** Built-in Android system notification/alarm tone (always available offline). */
    SYSTEM_TONE,

    /** Regional muezzin tradition listed for reference; licensed offline recording not bundled in APK. */
    LICENSE_PENDING_IMPORT,

    /** User-imported local audio file stored inside app-private filesDir via SAF. */
    USER_IMPORTED,
}

data class MuezzinEntry(
    val id: String,
    val regionId: String,
    val regionAr: String,
    val regionFr: String,
    val regionEn: String,
    val regionEs: String,
    val titleAr: String,
    val titleFr: String,
    val titleEn: String,
    val titleEs: String,
    val styleAr: String,
    val styleFr: String,
    val styleEn: String,
    val styleEs: String,
    val licenseStatus: AdhanAudioLicenseStatus,
) {
    fun regionLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> regionAr
        AppLanguage.FR -> regionFr
        AppLanguage.EN -> regionEn
        AppLanguage.ES -> regionEs
    }

    fun titleLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> titleAr
        AppLanguage.FR -> titleFr
        AppLanguage.EN -> titleEn
        AppLanguage.ES -> titleEs
    }

    fun styleLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> styleAr
        AppLanguage.FR -> styleFr
        AppLanguage.EN -> styleEn
        AppLanguage.ES -> styleEs
    }
}

/**
 * International catalog of Adhan & muezzin traditions across diverse Muslim regions.
 *
 * Honesty & Licensing Rule:
 * - No single country, city, or muezzin is imposed as universal default.
 * - Because this APK does NOT bundle copyrighted/unverified MP3 recordings (`res/raw/` is empty),
 *   every regional tradition clearly reports [AdhanAudioLicenseStatus.LICENSE_PENDING_IMPORT].
 * - Users can import their own licensed local audio file via Android SAF (`OpenDocument`),
 *   or rely cleanly on the device system tone ([SYSTEM_TONE_ID]).
 * - Synthetic TTS is NEVER used as an Adhan replacement.
 */
object MuezzinCatalog {
    const val SYSTEM_TONE_ID = "system_tone"
    const val USER_IMPORTED_ID = "user_imported"
    const val DEFAULT_MUEZZIN_ID = SYSTEM_TONE_ID

    val entries: List<MuezzinEntry> = listOf(
        MuezzinEntry(
            id = SYSTEM_TONE_ID,
            regionId = "global",
            regionAr = "عالمي (النظام)",
            regionFr = "Universel (Système)",
            regionEn = "Global (System)",
            regionEs = "Global (Sistema)",
            titleAr = "نغمة التنبيه الافتراضية للجهاز",
            titleFr = "Sonnerie système de l'appareil",
            titleEn = "Device system alert tone",
            titleEs = "Tono del sistema del dispositivo",
            styleAr = "متاح دائمًا دون إنترنت — يمكن استيراد تسجيل أذان مرخص محليًا",
            styleFr = "Toujours disponible hors ligne — import audio local sous licence possible",
            styleEn = "Always available offline — licensed local Adhan import supported",
            styleEs = "Siempre disponible sin conexión — admite audio local con licencia",
            licenseStatus = AdhanAudioLicenseStatus.SYSTEM_TONE,
        ),
        MuezzinEntry(
            id = USER_IMPORTED_ID,
            regionId = "custom",
            regionAr = "ملف محلي مرخّص",
            regionFr = "Audio local importé",
            regionEn = "Imported local audio",
            regionEs = "Audio local importado",
            titleAr = "تسجيل أذان مستورد من الجهاز",
            titleFr = "Enregistrement d'Adhan importé",
            titleEn = "Imported Adhan recording",
            titleEs = "Grabación de Adhan importada",
            styleAr = "تتحكم في المصدر والترخيص بالكامل عبر منتقي الملفات الآمن",
            styleFr = "Source et licence gérées par l'utilisateur via le sélecteur Android",
            styleEn = "Source and license managed by you via Android document picker",
            styleEs = "Fuente y licencia gestionadas mediante el selector de Android",
            licenseStatus = AdhanAudioLicenseStatus.USER_IMPORTED,
        ),
        MuezzinEntry(
            id = "hijaz_tradition",
            regionId = "arabian_peninsula",
            regionAr = "الجزيرة العربية والحجاز",
            regionFr = "Péninsule Arabique & Hedjaz",
            regionEn = "Arabian Peninsula & Hijaz",
            regionEs = "Península Arábiga y Hiyaz",
            titleAr = "الطابع الحجازي (مكة والمدينة)",
            titleFr = "Tradition du Hedjaz (Makkah / Médine)",
            titleEn = "Hijazi Tradition (Makkah / Madinah)",
            titleEs = "Tradición del Hiyaz (La Meca / Medina)",
            styleAr = "مقام حجاز / رصد — التسجيل الصوتي غير مرفق بعد بانتظار ترخيص موثق",
            styleFr = "Maqam Hijaz / Rast — audio non inclus en attente de source sous licence",
            styleEn = "Maqam Hijaz / Rast — recording pending verified licensed bundle",
            styleEs = "Maqam Hijaz / Rast — audio pendiente de licencia verificada",
            licenseStatus = AdhanAudioLicenseStatus.LICENSE_PENDING_IMPORT,
        ),
        MuezzinEntry(
            id = "levant_tradition",
            regionId = "levant",
            regionAr = "بلاد الشام",
            regionFr = "Levant (Bilad al-Cham)",
            regionEn = "Levant (Bilad al-Sham)",
            regionEs = "Levante (Bilad al-Sham)",
            titleAr = "الطابع الشامي (القدس ودمشق)",
            titleFr = "Tradition levantine (Jérusalem / Damas)",
            titleEn = "Levantine Tradition (Jerusalem / Damascus)",
            titleEs = "Tradición levantina (Jerusalén / Damasco)",
            styleAr = "مقام بياتي وصبا — التسجيل غير مرفق بعد بانتظار ترخيص موثق",
            styleFr = "Maqam Bayati / Saba — audio non inclus en attente de source sous licence",
            styleEn = "Maqam Bayati / Saba — recording pending verified licensed bundle",
            styleEs = "Maqam Bayati / Saba — audio pendiente de licencia verificada",
            licenseStatus = AdhanAudioLicenseStatus.LICENSE_PENDING_IMPORT,
        ),
        MuezzinEntry(
            id = "egypt_tradition",
            regionId = "egypt",
            regionAr = "مصر ووادي النيل",
            regionFr = "Égypte & Vallée du Nil",
            regionEn = "Egypt & Nile Valley",
            regionEs = "Egipto y Valle del Nilo",
            titleAr = "الطابع المصري الكلاسيكي",
            titleFr = "Tradition égyptienne classique",
            titleEn = "Classical Egyptian Tradition",
            titleEs = "Tradición egipcia clásica",
            styleAr = "نهاوند وراست وبياتي — التسجيل غير مرفق بعد بانتظار ترخيص موثق",
            styleFr = "Nahawand / Rast / Bayati — audio non inclus en attente de licence",
            styleEn = "Nahawand / Rast / Bayati — recording pending verified licensed bundle",
            styleEs = "Nahawand / Rast / Bayati — audio pendiente de licencia verificada",
            licenseStatus = AdhanAudioLicenseStatus.LICENSE_PENDING_IMPORT,
        ),
        MuezzinEntry(
            id = "maghreb_tradition",
            regionId = "maghreb",
            regionAr = "المغرب الكبير",
            regionFr = "Maghreb",
            regionEn = "Maghreb",
            regionEs = "Magreb",
            titleAr = "الطابع المغاربي والأندلسي",
            titleFr = "Tradition maghrébine & andalouse",
            titleEn = "Maghrebi & Andalusi Tradition",
            titleEs = "Tradición magrebí y andalusí",
            styleAr = "أداء هادئ رصين — التسجيل غير مرفق بعد بانتظار ترخيص موثق",
            styleFr = "Récitation posée — audio non inclus en attente de source sous licence",
            styleEn = "Measured recitation — recording pending verified licensed bundle",
            styleEs = "Recitación pausada — audio pendiente de licencia verificada",
            licenseStatus = AdhanAudioLicenseStatus.LICENSE_PENDING_IMPORT,
        ),
        MuezzinEntry(
            id = "turkey_tradition",
            regionId = "turkey",
            regionAr = "تركيا والأناضول",
            regionFr = "Turquie & Anatolie",
            regionEn = "Turkey & Anatolia",
            regionEs = "Turquía y Anatolia",
            titleAr = "الأداء التركي (المقامات الخمسة)",
            titleFr = "Tradition turque (5 maqams selon la prière)",
            titleEn = "Turkish Tradition (5 maqams by prayer)",
            titleEs = "Tradición turca (5 maqams según la oración)",
            styleAr = "صبا، عشاق، راست، سيكاه، حجاز — التسجيل غير مرفق بعد بانتظار ترخيص",
            styleFr = "Saba, Ussak, Rast, Segah, Hicaz — audio en attente de source sous licence",
            styleEn = "Saba, Ussak, Rast, Segah, Hicaz — pending verified licensed bundle",
            styleEs = "Saba, Ussak, Rast, Segah, Hicaz — pendiente de licencia verificada",
            licenseStatus = AdhanAudioLicenseStatus.LICENSE_PENDING_IMPORT,
        ),
        MuezzinEntry(
            id = "south_asia_tradition",
            regionId = "south_asia",
            regionAr = "جنوب آسيا",
            regionFr = "Asie du Sud",
            regionEn = "South Asia",
            regionEs = "Asia del Sur",
            titleAr = "طابع جنوب آسيا التقليدي",
            titleFr = "Tradition sud-asiatique",
            titleEn = "South Asian Tradition",
            titleEs = "Tradición del sur de Asia",
            styleAr = "مدّ متزن وهادئ — التسجيل غير مرفق بعد بانتظار ترخيص موثق",
            styleFr = "Cadence ample et sobre — audio en attente de source sous licence",
            styleEn = "Calm measured cadence — pending verified licensed bundle",
            styleEs = "Cadencia serena — audio pendiente de licencia verificada",
            licenseStatus = AdhanAudioLicenseStatus.LICENSE_PENDING_IMPORT,
        ),
        MuezzinEntry(
            id = "southeast_asia_tradition",
            regionId = "southeast_asia",
            regionAr = "جنوب شرق آسيا",
            regionFr = "Asie du Sud-Est",
            regionEn = "Southeast Asia",
            regionEs = "Sudeste Asiático",
            titleAr = "طابع الأرخبيل الإندونيسي والملايوي",
            titleFr = "Tradition malaiso-indonésienne",
            titleEn = "Malay-Indonesian Tradition",
            titleEs = "Tradición malayo-indonesia",
            styleAr = "مقام رصد ونهاوند خفيف — التسجيل غير مرفق بعد بانتظار ترخيص موثق",
            styleFr = "Style mélodique doux — audio en attente de source sous licence",
            styleEn = "Gentle melodic style — pending verified licensed bundle",
            styleEs = "Estilo melódico suave — audio pendiente de licencia verificada",
            licenseStatus = AdhanAudioLicenseStatus.LICENSE_PENDING_IMPORT,
        ),
        MuezzinEntry(
            id = "west_africa_tradition",
            regionId = "west_africa",
            regionAr = "غرب أفريقيا",
            regionFr = "Afrique de l'Ouest",
            regionEn = "West Africa",
            regionEs = "África Occidental",
            titleAr = "طابع غرب أفريقيا والساحل",
            titleFr = "Tradition ouest-africaine & sahélienne",
            titleEn = "West African & Sahelian Tradition",
            titleEs = "Tradición de África Occidental y el Sahel",
            styleAr = "أداء واضح وقوي — التسجيل غير مرفق بعد بانتظار ترخيص موثق",
            styleFr = "Portée claire et directe — audio en attente de source sous licence",
            styleEn = "Clear resonant style — pending verified licensed bundle",
            styleEs = "Estilo claro y resonante — audio pendiente de licencia verificada",
            licenseStatus = AdhanAudioLicenseStatus.LICENSE_PENDING_IMPORT,
        ),
        MuezzinEntry(
            id = "europe_diaspora_tradition",
            regionId = "europe",
            regionAr = "أوروبا والأمريكيتان",
            regionFr = "Europe & Amériques",
            regionEn = "Europe & Americas",
            regionEs = "Europa y Américas",
            titleAr = "أداء هادئ للمناطق الحضرية",
            titleFr = "Récitation sobre urbaine",
            titleEn = "Quiet Urban Tradition",
            titleEs = "Recitación urbana sobria",
            styleAr = "نبرة قصيرة ومعتدلة — التسجيل غير مرفق بعد بانتظار ترخيص موثق",
            styleFr = "Cadence courte et sobre — audio en attente de source sous licence",
            styleEn = "Short sober cadence — pending verified licensed bundle",
            styleEs = "Cadencia breve y sobria — audio pendiente de licencia verificada",
            licenseStatus = AdhanAudioLicenseStatus.LICENSE_PENDING_IMPORT,
        ),
    )

    fun byId(id: String): MuezzinEntry =
        entries.find { it.id == id } ?: entries.first()

    fun licenseBadge(status: AdhanAudioLicenseStatus, lang: AppLanguage): String = when (status) {
        AdhanAudioLicenseStatus.SYSTEM_TONE -> when (lang) {
            AppLanguage.AR -> "جاهز محليًا"
            AppLanguage.FR -> "Prêt hors ligne"
            AppLanguage.EN -> "Offline ready"
            AppLanguage.ES -> "Listo sin conexión"
        }
        AdhanAudioLicenseStatus.USER_IMPORTED -> when (lang) {
            AppLanguage.AR -> "ملفك المحلي"
            AppLanguage.FR -> "Votre fichier local"
            AppLanguage.EN -> "Your local file"
            AppLanguage.ES -> "Tu archivo local"
        }
        AdhanAudioLicenseStatus.LICENSE_PENDING_IMPORT -> when (lang) {
            AppLanguage.AR -> "بانتظار تسجيل مرخّص"
            AppLanguage.FR -> "Audio sous licence requis"
            AppLanguage.EN -> "Licensed audio pending"
            AppLanguage.ES -> "Audio con licencia pendiente"
        }
    }
}
