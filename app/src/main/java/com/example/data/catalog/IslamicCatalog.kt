package com.example.data.catalog

import com.example.i18n.AppLanguage

data class ReciterInfo(
    val id: String,
    val nameArabic: String,
    val nameLatin: String,
    val style: String,
    val descriptionFr: String,
    val descriptionEn: String,
    val descriptionAr: String,
    val rightsNote: String,
) {
    fun surahUrl(surahNumber: Int): String =
        "https://cdn.islamic.network/quran/audio-surah/128/$id/$surahNumber.mp3"

    fun ayahUrl(globalAyahNumber: Int): String =
        "https://cdn.islamic.network/quran/audio/128/$id/$globalAyahNumber.mp3"

    fun name(lang: AppLanguage): String = if (lang == AppLanguage.AR) nameArabic else nameLatin

    fun styleLabel(lang: AppLanguage): String = if (lang == AppLanguage.AR) {
        when (style.lowercase()) {
            "murattal" -> "مرتّل"
            "mujawwad" -> "مجوّد"
            "murattal doux" -> "ترتيل هادئ"
            "murattal expressif" -> "ترتيل مؤثر"
            else -> "مرتّل"
        }
    } else style

    fun rightsNoteLabel(lang: AppLanguage): String = if (lang == AppLanguage.AR) {
        "بث صوتي عام موثّق لتلاوات القرآن الكريم"
    } else rightsNote

    fun description(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> descriptionAr
        AppLanguage.FR -> descriptionFr
        AppLanguage.EN -> descriptionEn
        AppLanguage.ES -> descriptionEn
    }
}

data class TafsirEditionInfo(
    val id: String,
    val titleAr: String,
    val titleFr: String,
    val titleEn: String,
    val authorAr: String,
    val authorLatin: String,
    val language: String,
    val edition: String,
    val source: String,
    val license: String,
    val verifiedAt: String = "2026-12",
) {
    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> titleAr
        AppLanguage.FR -> titleFr
        AppLanguage.EN, AppLanguage.ES -> titleEn
    }

    fun author(lang: AppLanguage): String = if (lang == AppLanguage.AR) authorAr else authorLatin
}

data class CityPreset(
    val id: String,
    val nameAr: String,
    val nameLatin: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val defaultMethodId: String,
) {
    fun name(lang: AppLanguage): String = if (lang == AppLanguage.AR) nameAr else nameLatin

    fun countryLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> when (country) {
            "Morocco" -> "المغرب"
            "Algeria" -> "الجزائر"
            "Tunisia" -> "تونس"
            "Mauritania" -> "موريتانيا"
            "Senegal" -> "السنغال"
            "Nigeria" -> "نيجيريا"
            "France" -> "فرنسا"
            "Belgium" -> "بلجيكا"
            "UK" -> "المملكة المتحدة"
            "Canada" -> "كندا"
            "USA" -> "الولايات المتحدة"
            "Spain" -> "إسبانيا"
            "Netherlands" -> "هولندا"
            "Germany" -> "ألمانيا"
            "Italy" -> "إيطاليا"
            "Switzerland" -> "سويسرا"
            "Jordan" -> "الأردن"
            "Palestine" -> "فلسطين"
            "Qatar" -> "قطر"
            "UAE" -> "الإمارات"
            "Kuwait" -> "الكويت"
            "Saudi Arabia" -> "المملكة العربية السعودية"
            "Egypt" -> "مصر"
            "Turkey" -> "تركيا"
            "Indonesia" -> "إندونيسيا"
            "Malaysia" -> "ماليزيا"
            "Pakistan" -> "باكستان"
            else -> country
        }
        AppLanguage.FR -> when (country) {
            "Morocco" -> "Maroc"
            "Algeria" -> "Algérie"
            "Tunisia" -> "Tunisie"
            "Mauritania" -> "Mauritanie"
            "Senegal" -> "Sénégal"
            "Belgium" -> "Belgique"
            "UK" -> "Royaume-Uni"
            "USA" -> "États-Unis"
            "Spain" -> "Espagne"
            "Netherlands" -> "Pays-Bas"
            "Germany" -> "Allemagne"
            "Italy" -> "Italie"
            "Switzerland" -> "Suisse"
            "Jordan" -> "Jordanie"
            "UAE" -> "Émirats arabes unis"
            "Kuwait" -> "Koweït"
            "Saudi Arabia" -> "Arabie saoudite"
            "Egypt" -> "Égypte"
            "Turkey" -> "Turquie"
            "Indonesia" -> "Indonésie"
            "Malaysia" -> "Malaisie"
            else -> country
        }
        AppLanguage.ES -> when (country) {
            "Morocco" -> "Marruecos"
            "Algeria" -> "Argelia"
            "Tunisia" -> "Túnez"
            "France" -> "Francia"
            "Belgium" -> "Bélgica"
            "UK" -> "Reino Unido"
            "USA" -> "Estados Unidos"
            "Spain" -> "España"
            "Netherlands" -> "Países Bajos"
            "Germany" -> "Alemania"
            "Italy" -> "Italia"
            "Switzerland" -> "Suiza"
            "Jordan" -> "Jordania"
            "Palestine" -> "Palestina"
            "Qatar" -> "Catar"
            "UAE" -> "Emiratos Árabes Unidos"
            "Saudi Arabia" -> "Arabia Saudita"
            "Egypt" -> "Egipto"
            "Turkey" -> "Turquía"
            "Malaysia" -> "Malasia"
            "Pakistan" -> "Pakistán"
            else -> country
        }
        AppLanguage.EN -> country
    }
}

data class HadithEntry(
    val id: String,
    val collection: String,
    val collectionAr: String,
    val reference: String,
    val grading: String,
    val arabic: String,
    val fr: String,
    val en: String,
    val topic: String,
) {
    fun collectionLabel(lang: AppLanguage): String = if (lang == AppLanguage.AR) collectionAr else collection

    fun gradingLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> when {
            grading.contains("Hasan Sahih", ignoreCase = true) -> "حسن صحيح"
            grading.contains("Sahih", ignoreCase = true) -> "صحيح"
            grading.contains("Hasan", ignoreCase = true) -> "حسن"
            else -> "محدّث"
        }
        AppLanguage.FR -> grading
        AppLanguage.EN -> when {
            grading.contains("Hasan Sahih", ignoreCase = true) -> "Hasan Sahih"
            grading.contains("Sahih", ignoreCase = true) -> "Sahih (Authentic)"
            else -> grading
        }
        AppLanguage.ES -> when {
            grading.contains("Hasan Sahih", ignoreCase = true) -> "Hasan Sahih"
            grading.contains("Sahih", ignoreCase = true) -> "Sahih (Auténtico)"
            else -> grading
        }
    }

    fun referenceLabel(lang: AppLanguage, useArabicIndic: Boolean): String {
        val localized = if (lang == AppLanguage.AR) {
            reference
                .replace("Bukhari", "البخاري")
                .replace("Muslim", "مسلم")
                .replace("Abu Dawud", "أبو داود")
                .replace("Tirmidhi", "الترمذي")
                .replace("An-Nasa'i", "النسائي")
                .replace("Ibn Majah", "ابن ماجه")
                .replace("Muwatta Malik · Livre du bon caractère", "موطأ مالك · كتاب حسن الخلق")
                .replace("Al-Adab Al-Mufrad", "الأدب المفرد")
        } else {
            reference
        }
        return com.example.i18n.convertDigits(localized, useArabicIndic)
    }
}

data class DhikrEntry(
    val id: String,
    val category: String, // "morning", "evening", "after_prayer", "sleep", "dua", "ruqya"
    val arabic: String,
    val transliteration: String,
    val fr: String,
    val en: String,
    val source: String,
    val repeatCount: Int = 1,
) {
    fun sourceLabel(lang: AppLanguage, useArabicIndic: Boolean): String {
        val localized = if (lang == AppLanguage.AR) {
            source
                .replace("Sahih Al-Bukhari", "صحيح البخاري")
                .replace("Sahih Muslim", "صحيح مسلم")
                .replace("Abu Dawud", "سنن أبي داود")
                .replace("At-Tirmidhi", "سنن الترمذي")
                .replace("Ibn Majah", "سنن ابن ماجه")
                .replace("Coran", "القرآن الكريم")
                .replace("(Sahih)", "(صحيح)")
                .replace("(Hasan)", "(حسن)")
                .replace("fois matin/soir", "مرات صباحًا ومساءً")
        } else {
            source
        }
        return com.example.i18n.convertDigits(localized, useArabicIndic)
    }
}

data class TajwidRule(
    val id: String,
    val nameAr: String,
    val nameFr: String,
    val nameEn: String,
    val colorHex: Long,
    val descAr: String,
    val descFr: String,
    val descEn: String,
    val exampleAr: String,
)

data class LibraryArticle(
    val id: String,
    val category: String, // "aqida", "fiqh", "sira", "moutoun", "biographies", "hadith_sciences", "fatwas", "ramadan", "hajj"
    val titleAr: String,
    val titleFr: String,
    val titleEn: String,
    val bodyAr: String,
    val bodyFr: String,
    val bodyEn: String,
    val reference: String,
    val author: String,
    val license: String = "Verified educational summary",
)

data class RadioStation(
    val id: String,
    val nameAr: String,
    val nameLatin: String,
    val descFr: String,
    val descEn: String,
    val streamUrl: String,
    val source: String,
)

object IslamicCatalog {

    val reciters: List<ReciterInfo> = listOf(
        ReciterInfo(
            id = "ar.alafasy",
            nameArabic = "مشاري راشد العفاسي",
            nameLatin = "Mishary Rashid Alafasy",
            style = "Murattal · Hafs",
            descriptionFr = "Récitation claire et mesurée, idéale pour l'écoute quotidienne et l'apprentissage.",
            descriptionEn = "Clear, measured Murattal recitation ideal for daily listening and memorization.",
            descriptionAr = "تلاوة مرتلة واضحة ومتقنة مناسبة للاستماع اليومي والحفظ.",
            rightsNote = "Streaming via Islamic Network CDN (usage personnel / écoute)"
        ),
        ReciterInfo(
            id = "ar.husary",
            nameArabic = "محمود خليل الحصري",
            nameLatin = "Mahmoud Khalil Al-Husary",
            style = "Murattal · Tajwid",
            descriptionFr = "Référence classique du tajwid précis et de la prononciation articulée.",
            descriptionEn = "Classic benchmark for exact tajwid and articulated pronunciation.",
            descriptionAr = "مرجع كلاسيكي في ضبط مخارج الحروف وأحكام التجويد.",
            rightsNote = "Streaming via Islamic Network CDN (usage personnel / écoute)"
        ),
        ReciterInfo(
            id = "ar.minshawi",
            nameArabic = "محمد صديق المنشاوي",
            nameLatin = "Mohamed Siddiq Al-Minshawi",
            style = "Murattal · Hafs",
            descriptionFr = "Récitation empreinte de sérénité et de recueillement.",
            descriptionEn = "Deeply contemplative and serene Murattal recitation.",
            descriptionAr = "تلاوة خاشعة مفعمة بالسكينة والتدبر.",
            rightsNote = "Streaming via Islamic Network CDN (usage personnel / écoute)"
        ),
        ReciterInfo(
            id = "ar.abdulbasitmurattal",
            nameArabic = "عبد الباسط عبد الصمد",
            nameLatin = "Abdul Basit Abdus Samad",
            style = "Murattal · Hafs",
            descriptionFr = "Voix emblématique de la récitation coranique contemporaine.",
            descriptionEn = "Iconic voice of modern Quranic recitation.",
            descriptionAr = "صوت خالد من أعلام التلاوة القرآنية.",
            rightsNote = "Streaming via Islamic Network CDN (usage personnel / écoute)"
        ),
        ReciterInfo(
            id = "ar.abdurrahmaansudais",
            nameArabic = "عبد الرحمن السديس",
            nameLatin = "Abdurrahman As-Sudais",
            style = "Murattal · Hafs",
            descriptionFr = "Imam de la Mosquée Sacrée de La Mecque (Al-Masjid al-Haram).",
            descriptionEn = "Imam of the Grand Mosque in Makkah.",
            descriptionAr = "إمام وخطيب المسجد الحرام بمكة المكرمة.",
            rightsNote = "Streaming via Islamic Network CDN (usage personnel / écoute)"
        ),
        ReciterInfo(
            id = "ar.shaatree",
            nameArabic = "أبو بكر الشاطري",
            nameLatin = "Abu Bakr Al-Shatri",
            style = "Murattal · Hafs",
            descriptionFr = "Style fluide et apaisant apprécié pour la révision du Coran.",
            descriptionEn = "Smooth, calm recitation prized for revision.",
            descriptionAr = "أسلوب هادئ وسلس مناسب للمراجعة والختمة.",
            rightsNote = "Streaming via Islamic Network CDN (usage personnel / écoute)"
        ),
        ReciterInfo(
            id = "ar.yasseraldossari",
            nameArabic = "ياسر الدوسري",
            nameLatin = "Yasser Al-Dosari",
            style = "Murattal · Hafs",
            descriptionFr = "Imam du Haram, récitation expressive et émouvante.",
            descriptionEn = "Imam of Al-Masjid al-Haram with expressive delivery.",
            descriptionAr = "إمام المسجد الحرام بتلاوة مؤثرة.",
            rightsNote = "Streaming via Islamic Network CDN (usage personnel / écoute)"
        ),
    )

    val tafsirEditions: List<TafsirEditionInfo> = listOf(
        TafsirEditionInfo("ar.muyassar", "التفسير الميسر", "At-Tafsir al-Muyassar", "Al-Muyassar", "نخبة من العلماء", "King Fahd Complex Scholars", "ar", "ar.muyassar", "Al-Quran Cloud / KFGQPC", "Reference Educational Edition"),
        TafsirEditionInfo("ibnkathir", "تفسير ابن كثير", "Tafsir Ibn Kathir", "Tafsir Ibn Kathir", "الحافظ إسماعيل بن كثير", "Ibn Kathir (d. 774 AH)", "ar", "classical-excerpts", "Tafsir al-Qur'an al-'Azim", "Public Domain Classical Work"),
        TafsirEditionInfo("sadi", "تيسير الكريم الرحمن", "Tafsir As-Sa'di", "Tafsir As-Sa'di", "عبد الرحمن بن ناصر السعدي", "As-Sa'di (d. 1376 AH)", "ar", "classical-excerpts", "Taysir al-Karim ar-Rahman", "Documented Reference Edition"),
        TafsirEditionInfo("ar.jalalayn", "تفسير الجلالين", "Tafsir al-Jalalayn", "Tafsir al-Jalalayn", "المحلي والسيوطي", "Al-Mahalli & As-Suyuti", "ar", "ar.jalalayn", "Al-Quran Cloud", "Public Domain Classical Work"),
        TafsirEditionInfo("tabari", "جامع البيان (الطبري)", "Tafsir At-Tabari", "Tafsir At-Tabari", "ابن جرير الطبري", "Ibn Jarir At-Tabari (d. 310 AH)", "ar", "metadata-index", "Jami' al-Bayan", "Public Domain Classical Work"),
        TafsirEditionInfo("qurtubi", "الجامع لأحكام القرآن", "Tafsir Al-Qurtubi", "Tafsir Al-Qurtubi", "محمد بن أحمد القرطبي", "Al-Qurtubi (d. 671 AH)", "ar", "metadata-index", "Al-Jami' li-Ahkam al-Qur'an", "Public Domain Classical Work"),
        TafsirEditionInfo("baghawi", "معالم التنزيل (البغوي)", "Tafsir Al-Baghawi", "Tafsir Al-Baghawi", "الحسين بن مسعود البغوي", "Al-Baghawi (d. 516 AH)", "ar", "metadata-index", "Ma'alim at-Tanzil", "Public Domain Classical Work"),
    )

    val cities: List<CityPreset> = listOf(
        CityPreset("rabat", "الرباط", "Rabat", "Morocco", 34.0209, -6.8416, "Africa/Casablanca", "HABOUS_MOROCCO"),
        CityPreset("casablanca", "الدار البيضاء", "Casablanca", "Morocco", 33.5731, -7.5898, "Africa/Casablanca", "HABOUS_MOROCCO"),
        CityPreset("fes", "فاس", "Fes", "Morocco", 34.0181, -5.0078, "Africa/Casablanca", "HABOUS_MOROCCO"),
        CityPreset("marrakech", "مراكش", "Marrakech", "Morocco", 31.6295, -7.9811, "Africa/Casablanca", "HABOUS_MOROCCO"),
        CityPreset("tangier", "طنجة", "Tangier", "Morocco", 35.7595, -5.8340, "Africa/Casablanca", "HABOUS_MOROCCO"),
        CityPreset("agadir", "أكادير", "Agadir", "Morocco", 30.4278, -9.5981, "Africa/Casablanca", "HABOUS_MOROCCO"),
        CityPreset("oujda", "وجدة", "Oujda", "Morocco", 34.6814, -1.9086, "Africa/Casablanca", "HABOUS_MOROCCO"),
        CityPreset("meknes", "مكناس", "Meknes", "Morocco", 33.8935, -5.5473, "Africa/Casablanca", "HABOUS_MOROCCO"),
        CityPreset("tetouan", "تطوان", "Tetouan", "Morocco", 35.5889, -5.3626, "Africa/Casablanca", "HABOUS_MOROCCO"),
        CityPreset("paris", "باريس", "Paris", "France", 48.8566, 2.3522, "Europe/Paris", "MWL"),
        CityPreset("brussels", "بروكسل", "Brussels", "Belgium", 50.8503, 4.3517, "Europe/Brussels", "MWL"),
        CityPreset("london", "لندن", "London", "UK", 51.5072, -0.1276, "Europe/London", "MWL"),
        CityPreset("montreal", "مونتريال", "Montreal", "Canada", 45.5017, -73.5673, "America/Toronto", "ISNA"),
        CityPreset("makkah", "مكة المكرمة", "Makkah", "Saudi Arabia", 21.4225, 39.8262, "Asia/Riyadh", "UMM_AL_QURA"),
        CityPreset("madinah", "المدينة المنورة", "Madinah", "Saudi Arabia", 24.4672, 39.6112, "Asia/Riyadh", "UMM_AL_QURA"),
        CityPreset("cairo", "القاهرة", "Cairo", "Egypt", 30.0444, 31.2357, "Africa/Cairo", "EGYPT"),
        CityPreset("istanbul", "إسطنبول", "Istanbul", "Turkey", 41.0082, 28.9784, "Europe/Istanbul", "MWL"),
    )

    val hadithCollections = listOf(
        "Sahih Al-Bukhari" to "صحيح البخاري",
        "Sahih Muslim" to "صحيح مسلم",
        "Sunan Abu Dawud" to "سنن أبي داود",
        "Jami' At-Tirmidhi" to "جامع الترمذي",
        "Sunan An-Nasa'i" to "سنن النسائي",
        "Sunan Ibn Majah" to "سنن ابن ماجه",
        "Muwatta Malik" to "موطأ مالك",
        "Musnad Ahmad" to "مسند أحمد",
        "Riyad as-Salihin" to "رياض الصالحين",
        "Al-Adab Al-Mufrad" to "الأدب المفرد",
        "Bulugh al-Maram" to "بلوغ المرام",
    )

    val hadiths: List<HadithEntry> = listOf(
        HadithEntry(
            "bukhari_1", "Sahih Al-Bukhari", "صحيح البخاري", "Bukhari 1 · Muslim 1907", "Sahih (Authentique)",
            "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى.",
            "Les actes ne valent que par leurs intentions, et chacun n'aura que ce qu'il a eu l'intention de faire.",
            "Actions are judged by intentions, and every person will get what they intended.",
            "Sincérité / Niyyah"
        ),
        HadithEntry(
            "bukhari_5027", "Sahih Al-Bukhari", "صحيح البخاري", "Bukhari 5027", "Sahih (Authentique)",
            "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ.",
            "Le meilleur d'entre vous est celui qui apprend le Coran et l'enseigne.",
            "The best among you are those who learn the Quran and teach it.",
            "Coran"
        ),
        HadithEntry(
            "muslim_2699", "Sahih Muslim", "صحيح مسلم", "Muslim 2699", "Sahih (Authentique)",
            "مَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا، سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ.",
            "Quiconque emprunte un chemin à la recherche de la science, Allah lui facilite par cela un chemin vers le Paradis.",
            "Whoever travels a path in search of knowledge, Allah will make easy for him a path to Paradise.",
            "Science"
        ),
        HadithEntry(
            "bukhari_6412", "Sahih Al-Bukhari", "صحيح البخاري", "Bukhari 6412", "Sahih (Authentique)",
            "نِعْمَتَانِ مَغْبُونٌ فِيهِمَا كَثِيرٌ مِنَ النَّاسِ: الصِّحَّةُ وَالْفَرَاغُ.",
            "Il y a deux bienfaits que beaucoup de gens gaspillent : la santé et le temps libre.",
            "There are two blessings which many people lose: health and free time.",
            "Temps"
        ),
        HadithEntry(
            "riyad_65", "Riyad as-Salihin", "رياض الصالحين", "Muslim 2588", "Sahih (Authentique)",
            "مَا نَقَصَتْ صَدَقَةٌ مِنْ مَالٍ، وَمَا زَادَ اللَّهُ عَبْدًا بِعَفْوٍ إِلَّا عِزًّا.",
            "Une aumône ne diminue jamais un bien, et Allah n'ajoute au serviteur qui pardonne que de la dignité.",
            "Charity does not decrease wealth, and Allah only increases a servant who forgives in honor.",
            "Aumône / Pardon"
        ),
        HadithEntry(
            "tirmidhi_1987", "Jami' At-Tirmidhi", "جامع الترمذي", "Tirmidhi 1987", "Hasan Sahih",
            "اتَّقِ اللَّهَ حَيْثُمَا كُنْتَ، وَأَتْبِعِ السَّيِّئَةَ الْحَسَنَةَ تَمْحُهَا، وَخَالِقِ النَّاسَ بِخُلُقٍ حَسَنٍ.",
            "Crains Allah où que tu sois, fais suivre la mauvaise action par une bonne action qui l'effacera, et comporte-toi avec les gens avec un bon caractère.",
            "Fear Allah wherever you are, follow a bad deed with a good deed to erase it, and treat people with good character.",
            "Comportement"
        ),
        HadithEntry(
            "abudawud_4941", "Sunan Abu Dawud", "سنن أبي داود", "Abu Dawud 4941 · Tirmidhi 1924", "Sahih",
            "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَنُ، ارْحَمُوا مَنْ فِي الأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ.",
            "Ceux qui font preuve de miséricorde, le Tout Miséricordieux leur fera miséricorde. Soyez miséricordieux envers ceux qui sont sur terre, Celui qui est au-dessus des cieux vous fera miséricorde.",
            "The merciful will be shown mercy by the Most Merciful. Be merciful to those on earth, and the One above the heavens will have mercy upon you.",
            "Miséricorde"
        ),
        HadithEntry(
            "malik_muwatta", "Muwatta Malik", "موطأ مالك", "Muwatta Malik · Livre du bon caractère", "Sahih",
            "إِنَّمَا بُعِثْتُ لِأُتَمِّمَ حُسْنَ الْأَخْلَاقِ.",
            "Je n'ai été envoyé que pour parfaire les nobles caractères.",
            "I have only been sent to perfect noble character.",
            "Éthique"
        ),
        HadithEntry(
            "adab_mufrad", "Al-Adab Al-Mufrad", "الأدب المفرد", "Al-Adab Al-Mufrad 273", "Sahih",
            "لَيْسَ الْمُؤْمِنُ الَّذِي يَشْبَعُ وَجَارُهُ جَائِعٌ.",
            "N'est pas véritablement croyant celui qui se rassasie alors que son voisin a faim.",
            "He is not a true believer who eats his fill while his neighbor goes hungry.",
            "Voisinage"
        ),
        HadithEntry(
            "ibn_majah_4164", "Sunan Ibn Majah", "سنن ابن ماجه", "Ibn Majah 4164 · Tirmidhi 2344", "Sahih",
            "لَوْ أَنَّكُمْ تَتَوَكَّلُونَ عَلَى اللَّهِ حَقَّ تَوَكُّلِهِ لَرَزَقَكُمْ كَمَا يَرْزُقُ الطَّيْرَ.",
            "Si vous placiez votre confiance en Allah comme il se doit, Il vous accorderait votre subsistance comme Il l'accorde aux oiseaux.",
            "If you relied upon Allah with true reliance, He would provide for you just as He provides for the birds.",
            "Tawakkul"
        ),
        HadithEntry(
            "nasai_1305", "Sunan An-Nasa'i", "سنن النسائي", "An-Nasa'i 1305", "Sahih",
            "أَفْضَلُ الصَّلَوَاتِ بَعْدَ الْمَكْتُوبَةِ الصَّلَاةُ فِي جَوْفِ اللَّيْلِ.",
            "La meilleure prière après les prières obligatoires est la prière au cœur de la nuit.",
            "The best prayer after the obligatory prayers is the prayer in the depth of the night.",
            "Prière"
        ),
        HadithEntry(
            "bulugh_1", "Bulugh al-Maram", "بلوغ المرام", "Muslim 223", "Sahih",
            "الطُّهُورُ شَطْرُ الْإِيمَانِ.",
            "La purification représente la moitié de la foi.",
            "Purification is half of faith.",
            "Purification"
        ),
    )

    val adhkar: List<DhikrEntry> = listOf(
        DhikrEntry("m1", "morning", "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ.", "Asbahna wa asbahal-mulku lillah, wal-hamdu lillah...", "Nous voici au matin et la royauté appartient à Allah. Louange à Allah, nul n'est en droit d'être adoré sauf Lui.", "We have reached the morning and at this very time all sovereignty belongs to Allah...", "Sahih Muslim 2723", 1),
        DhikrEntry("m2", "morning", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", "SubhanAllahi wa bihamdihi", "Gloire et louange à Allah.", "Glory be to Allah and praise Him.", "Sahih Muslim 2692", 100),
        DhikrEntry("m3", "morning", "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا.", "Raditu billahi rabban, wa bil-Islami dinan, wa bi Muhammadin nabiyyan", "Je suis satisfait d'Allah comme Seigneur, de l'Islam comme religion et de Muhammad comme Prophète.", "I am pleased with Allah as Lord, Islam as religion, and Muhammad as Prophet.", "Abu Dawud 5072 (Hasan)", 3),
        DhikrEntry("e1", "evening", "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ.", "Amsayna wa amsal-mulku lillah...", "Nous voici au soir et la royauté appartient à Allah. Louange à Allah...", "We have reached the evening and at this very time all sovereignty belongs to Allah...", "Sahih Muslim 2723", 1),
        DhikrEntry("e2", "evening", "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ.", "A'udhu bi kalimatillahit-tammati min sharri ma khalaq", "Je cherche refuge auprès des paroles parfaites d'Allah contre le mal de ce qu'Il a créé.", "I seek refuge in the perfect words of Allah from the evil of what He has created.", "Sahih Muslim 2709", 3),
        DhikrEntry("ap1", "after_prayer", "أَسْتَغْفِرُ اللَّهَ (ثَلَاثًا)، اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ.", "Astaghfirullah (3x), Allahumma antas-salam...", "Je demande pardon à Allah (3x). Ô Allah, Tu es la Paix et de Toi vient la paix.", "I seek forgiveness of Allah (3x). O Allah, You are Peace and from You comes peace.", "Sahih Muslim 591", 1),
        DhikrEntry("ap2", "after_prayer", "سُبْحَانَ اللَّهِ (٣٣) · الْحَمْدُ لِلَّهِ (٣٣) · اللَّهُ أَكْبَرُ (٣٣)", "SubhanAllah (33), Alhamdulillah (33), Allahu Akbar (33)", "Gloire à Allah (33), Louange à Allah (33), Allah est le Plus Grand (33).", "Glory be to Allah (33), Praise be to Allah (33), Allah is Greatest (33).", "Sahih Muslim 597", 33),
        DhikrEntry("sl1", "sleep", "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا.", "Bismika Allahumma amutu wa ahya", "En Ton nom, ô Allah, je meurs et je vis.", "In Your name, O Allah, I die and I live.", "Sahih Al-Bukhari 6324", 1),
        DhikrEntry("d1", "dua", "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ.", "Rabbana atina fid-dunya hasanatan wa fil-akhirati hasanatan wa qina 'adhaban-nar", "Seigneur ! Accorde-nous belle part ici-bas, belle part dans l'au-delà et protège-nous du châtiment du Feu.", "Our Lord, give us in this world that which is good and in the Hereafter that which is good and protect us from the punishment of the Fire.", "Coran 2:201", 1),
        DhikrEntry("d2", "dua", "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا.", "Allahumma inni as'aluka 'ilman nafi'an, wa rizqan tayyiban, wa 'amalan mutaqabbalan", "Ô Allah, je Te demande une science utile, une subsistance licite et une œuvre agréée.", "O Allah, I ask You for beneficial knowledge, goodly provision, and accepted deeds.", "Ibn Majah 925 (Sahih)", 1),
        DhikrEntry("d3", "dua", "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ.", "Ya muqallibal-qulubi thabbit qalbi 'ala dinik", "Ô Toi qui retournes les cœurs, affermis mon cœur sur Ta religion.", "O Turner of hearts, keep my heart firm upon Your religion.", "At-Tirmidhi 2140 (Sahih)", 1),
        DhikrEntry("rq1", "ruqya", "بِسْمِ اللَّهِ أَرْقِيكَ، مِنْ كُلِّ شَيْءٍ يُؤْذِيكَ، مِنْ شَرِّ كُلِّ نَفْسٍ أَوْ عَيْنِ حَاسِدٍ، اللَّهُ يَشْفِيكَ.", "Bismillahi arqika min kulli shay'in yu'dhika...", "Au nom d'Allah je t'exorcise de tout ce qui te nuit, de tout mal et œil envieux ; qu'Allah te guérisse.", "In the name of Allah I perform ruqya for you from all that harms you; may Allah heal you.", "Sahih Muslim 2186", 3),
        DhikrEntry("rq2", "ruqya", "أَذْهِبِ الْبَاسَ رَبَّ النَّاسِ، اشْفِ وَأَنْتَ الشَّافِي، لَا شِفَاءَ إِلَّا شِفَاؤُكَ.", "Adhhibil-basa rabban-nas, ishfi wa antash-shafi...", "Ô Seigneur des hommes, éloigne le mal et guéris ; Tu es le Guérisseur.", "Remove the harm, Lord of mankind, and heal; You are the Healer.", "Sahih Al-Bukhari 5743", 3),
    )

    val tajwidRules: List<TajwidRule> = listOf(
        TajwidRule("ghunna", "الغنة", "Ghunna (Nasalis.)", "Ghunna (Nasalization)", 0xFF1E8449, "صوت يخرج من الخيشوم بمقدار حركتين عند النون والميم المشددتين.", "Son nasal prolongé de deux temps sur le Nun et le Mim doublés (chadda).", "Nasal sound held for two counts on doubled Nun or Mim (shaddah).", "إِنَّا · ثُمَّ · عَمَّ"),
        TajwidRule("ikhfa", "الإخفاء", "Ikhfa (Dissimulation)", "Ikhfa (Concealment)", 0xFF2874A6, "النطق بالنون الساكنة أو التنوين بين الإظهار والإدغام مع بقاء الغنة.", "Prononciation intermédiaire du Nun sakin / Tanwin avec nasalisation.", "Soft concealment of Nun sakinah / Tanwin before 15 letters with ghunna.", "مِن شَرِّ · أَنتُمْ"),
        TajwidRule("idgham", "الإدغام", "Idgham (Fusion)", "Idgham (Merging)", 0xFF7D3C98, "دمج النون الساكنة أو التنوين في حروف (يرملون).", "Fusion du Nun sakin / Tanwin dans l'une des lettres de (يرملون).", "Merging Nun sakinah / Tanwin into letters of ي ر م ل و ن.", "مِن رَّبِّهِمْ · مَن يَعْمَلْ"),
        TajwidRule("qalqala", "القلقلة", "Qalqala (Rebond)", "Qalqala (Echo)", 0xFFC0392B, "اضطراب الحرف الساكن عند النطق به في حروف (قطب جد).", "Légère vibration/rebond sur les lettres (ق ط ب ج د) lorsqu'elles portent un sukoun.", "Echoing bounce on quiescent letters of ق ط ب ج د.", "أَحَدٌ · الْفَلَقِ · لَمْ يَلِدْ"),
        TajwidRule("madd", "المد", "Madd (Allongement)", "Madd (Elongation)", 0xFFD48806, "إطالة الصوت بحروف المد الثلاثة (ا و ي) من حركتين إلى ست حركات.", "Allongement vocalique de 2 à 6 temps selon la règle.", "Vowel elongation ranging from 2 to 6 counts.", "الضَّالِّينَ · جَاءَ"),
        TajwidRule("iqlab", "الإقلاب", "Iqlab (Conversion)", "Iqlab (Conversion)", 0xFF117A65, "قلب النون الساكنة أو التنوين ميمًا مخفاة قبل حرف الباء مع الغنة.", "Transformation du Nun sakin / Tanwin en Mim dissimulé devant la lettre Ba.", "Converting Nun sakinah / Tanwin into a hidden Mim before Ba.", "مِن بَعْدِ"),
    )

    val libraryArticles: List<LibraryArticle> = listOf(
        LibraryArticle("aq1", "aqida", "أركان الإيمان الستة", "Les six piliers de la foi", "The Six Pillars of Faith",
            "أن تؤمن بالله وملائكته وكتبه ورسله واليوم الآخر وتؤمن بالقدر خيره وشره.",
            "Croire en Allah, Ses Anges, Ses Livres, Ses Messagers, au Jour Dernier et au Destin, favorable ou défavorable.",
            "To believe in Allah, His angels, His books, His messengers, the Last Day, and divine decree (good and bad).",
            "Sahih Muslim 8 (Hadith de Jibril)", "Imam Muslim"),
        LibraryArticle("fq1", "fiqh", "أركان الإسلام الخمسة", "Les cinq piliers de l'Islam", "The Five Pillars of Islam",
            "شهادة أن لا إله إلا الله وأن محمدًا رسول الله، وإقام الصلاة، وإيتاء الزكاة، وصوم رمضان، وحج البيت من استطاع إليه سبيلاً.",
            "L'attestation de foi (Chahada), l'accomplissement de la prière, l'acquittement de la Zakat, le jeûne de Ramadan et le pèlerinage à La Mecque pour qui en a les moyens.",
            "The testimony of faith, establishing prayer, giving Zakat, fasting Ramadan, and performing Hajj for those able.",
            "Sahih Al-Bukhari 8 · Muslim 16", "Bukhari & Muslim"),
        LibraryArticle("sr1", "sira", "محطات من السيرة النبوية", "Repères de la Sira du Prophète ﷺ", "Key Milestones of the Prophetic Seerah",
            "ولادته عام الفيل (571م)، البعثة في غار حراء، الهجرة إلى المدينة المنورة وبناء المسجد النبوي، فتح مكة سنة 8 هـ، وحجة الوداع.",
            "Naissance en l'année de l'Éléphant, première révélation à Hira, Hégire vers Médine, établissement de la fraternité, conquête de La Mecque (8 H), et pèlerinage d'adieu.",
            "Birth in the Year of the Elephant, first revelation at Hira, Hijrah to Madinah, building of the Prophet's Mosque, Conquest of Makkah (8 AH), and Farewell Pilgrimage.",
            "Ar-Rahiq Al-Makhtum / Ibn Hisham", "Documentation historique"),
        LibraryArticle("mt1", "moutoun", "الأربعون النووية (مقدمة)", "Les 40 Hadiths d'An-Nawawi", "Al-Arba'in An-Nawawiyyah",
            "متن جامع يضم اثنين وأربعين حديثًا في أصول الدين والأحكام والآداب، يُنصح بحفظه لطلبة العلم.",
            "Recueil classique fondamental regroupant 42 hadiths majeurs sur les fondements de la religion, la jurisprudence et l'éthique.",
            "Classical primer gathering 42 foundational hadiths covering creed, practice, and Islamic character.",
            "Imam Yahya ibn Sharaf An-Nawawi (d. 676 H)", "Imam An-Nawawi"),
        LibraryArticle("hs1", "hadith_sciences", "تصنيف الأحاديث: الصحيح والحسن والضعيف", "Classification des hadiths", "Hadith Grading Basics",
            "الصحيح: ما اتصل سنده بنقل العدل الضابط عن مثله إلى منتهاه من غير شذوذ ولا علة. الحسن: ما خفّ ضبط راويه.",
            "Un hadith est jugé Sahih lorsque sa chaîne de transmission est continue, composée de rapporteurs intègres et précis, sans anomalie ni défaut caché.",
            "A hadith is Sahih when it has an unbroken chain of upright, precise narrators, free of anomaly or hidden defect.",
            "Nukhbat al-Fikar · Ibn Hajar", "Sciences du Hadith"),
        LibraryArticle("rm1", "ramadan", "فقه الصيام وآداب رمضان", "Guide pratique du Ramadan", "Ramadan Fasting Guide",
            "النية قبل الفجر، السحور، تعجيل الفطر، قيام الليل (التراويح)، تلاوة القرآن، وتحرّي ليلة القدر في العشر الأواخر.",
            "Intention avant l'aube, repas du Suhoor, rupture rapide du jeûne, prières de Tarawih, lecture du Coran et recherche de Laylat al-Qadr durant les dix dernières nuits.",
            "Intention before Fajr, Suhoor meal, hastening Iftar, Tarawih prayers, Quran completion, and seeking Laylat al-Qadr in the last ten nights.",
            "Sahih Al-Bukhari · Kitab as-Sawm", "Fiqh de l'adoration"),
        LibraryArticle("hj1", "hajj", "مناسك الحج والعمرة باختصار", "Étapes du Hajj et de la Umra", "Steps of Hajj & Umra",
            "العمرة: الإحرام، الطواف سبعة أشواط، السعي بين الصفا والمروة، الحلق أو التقصير. ويُزاد في الحج الوقوف بعرفة ومزدلفة ومنى ورمي الجمرات.",
            "Umra : Ihram, 7 tours de Tawaf autour de la Kaaba, Sa'y entre Safa et Marwa, coupe des cheveux. Hajj : ajout du jour d'Arafat, Muzdalifah, Mina et lapidation des stèles.",
            "Umra: Ihram, Tawaf (7 circuits), Sa'y (Safa & Marwa), trimming hair. Hajj adds Arafat, Muzdalifah, Mina, and stoning the Jamarat.",
            "Sahih Muslim 1218 (Hajj de Jabir)", "Guides rituels"),
        LibraryArticle("fw1", "fatwas", "منهجية التثبت من الفتاوى", "Méthodologie des avis juridiques", "Verifying Legal Rulings (Fatwas)",
            "تُرجع المسائل الفقهية إلى العلماء المعتبرين والمجامع الفقهية الموثوقة. التطبيق لا يصدر فتاوى آلية ولا يستبدل المفتي.",
            "Les questions juridiques relèvent exclusivement des savants reconnus et des conseils juridiques compétents selon l'école et le pays de chacun. Bismillah ne fabrique aucune fatwa par IA.",
            "Legal rulings belong strictly to qualified scholars and recognized scholarly councils across all Muslim traditions. Bismillah never fabricates AI fatwas.",
            "Déontologie documentaire Bismillah", "Conseil scientifique"),
        LibraryArticle("bi1", "biographies", "الإمام مالك بن أنس (93-179 هـ)", "Imam Malik ibn Anas", "Imam Malik ibn Anas",
            "إمام دار الهجرة ومؤلف الموطأ، مؤسس المذهب المالكي المعتمد في المغرب العربي وغرب إفريقيا ومناطق واسعة من العالم الإسلامي.",
            "Imam de Médine, auteur du Muwatta et fondateur de l'école malikite, suivie notamment en Afrique du Nord, en Afrique de l'Ouest et dans le monde musulman.",
            "Imam of Madinah, compiler of Al-Muwatta, and founder of the Maliki school.",
            "Siyar A'lam an-Nubala", "Adh-Dhahabi"),
    )

    val radioStations: List<RadioStation> = listOf(
        RadioStation("quran_main", "الإذاعة العامة للقرآن الكريم", "Holy Quran Radio · Direct", "Flux continu de récitations coraniques autorisées.", "Continuous authorized Quran recitation stream.", "https://backup.qurango.net/radio/mix", "MP3Quran / Qurango"),
        RadioStation("tarateel", "تلاوات مختارة على مدار الساعة", "MP3Quran Live Recitations", "Sélection continue de récitateurs célèbres.", "Continuous selection of renowned reciters.", "https://qurango.net/radio/tarateel", "MP3Quran.net Public Radio"),
        RadioStation("alafasy_radio", "إذاعة مشاري العفاسي", "Alafasy Quran Radio", "Flux continu de la récitation de Cheikh Alafasy.", "24/7 stream of Sheikh Mishary Alafasy.", "https://qurango.net/radio/mishary_alafasi", "MP3Quran.net Public Radio"),
    )
}
