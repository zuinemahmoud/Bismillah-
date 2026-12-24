package com.example.data.catalog

/**
 * Enriched regional world cities (Morocco regions, Maghreb, Africa, Europe, Middle East, Americas, Asia)
 * and additional authentic Prophetic Adhkar/Duas with verifiable canonical sources.
 */
object IslamicCatalogExtras {

    val extraWorldCities: List<CityPreset> = listOf(
        // Additional Morocco regions
        CityPreset("laayoune", "العيون", "Laayoune", "Morocco", 27.1536, -13.2033, "Africa/Casablanca", "HABOUS_MOROCCO"),
        CityPreset("dakhla", "الداخلة", "Dakhla", "Morocco", 23.6848, -15.9570, "Africa/Casablanca", "HABOUS_MOROCCO"),
        CityPreset("nador", "الناظور", "Nador", "Morocco", 35.1681, -2.9335, "Africa/Casablanca", "HABOUS_MOROCCO"),
        CityPreset("al_hoceima", "الحسيمة", "Al Hoceima", "Morocco", 35.2517, -3.9372, "Africa/Casablanca", "HABOUS_MOROCCO"),
        CityPreset("kenitra", "القنيطرة", "Kenitra", "Morocco", 34.2610, -6.5802, "Africa/Casablanca", "HABOUS_MOROCCO"),
        CityPreset("safi", "آسفي", "Safi", "Morocco", 32.2994, -9.2372, "Africa/Casablanca", "HABOUS_MOROCCO"),
        CityPreset("el_jadida", "الجديدة", "El Jadida", "Morocco", 33.2316, -8.5007, "Africa/Casablanca", "HABOUS_MOROCCO"),
        CityPreset("beni_mellal", "بني ملال", "Beni Mellal", "Morocco", 32.3373, -6.3498, "Africa/Casablanca", "HABOUS_MOROCCO"),
        CityPreset("errachidia", "الرشيدية", "Errachidia", "Morocco", 31.9314, -4.4244, "Africa/Casablanca", "HABOUS_MOROCCO"),
        CityPreset("ouarzazate", "ورزازات", "Ouarzazate", "Morocco", 30.9335, -6.9370, "Africa/Casablanca", "HABOUS_MOROCCO"),
        CityPreset("taza", "تازة", "Taza", "Morocco", 34.2133, -4.0103, "Africa/Casablanca", "HABOUS_MOROCCO"),
        CityPreset("essaouira", "الصويرة", "Essaouira", "Morocco", 31.5085, -9.7595, "Africa/Casablanca", "HABOUS_MOROCCO"),
        // Maghreb & Africa
        CityPreset("algiers", "الجزائر", "Algiers", "Algeria", 36.7538, 3.0588, "Africa/Algiers", "MWL"),
        CityPreset("oran", "وهران", "Oran", "Algeria", 35.6977, -0.6308, "Africa/Algiers", "MWL"),
        CityPreset("tunis", "تونس", "Tunis", "Tunisia", 36.8065, 10.1815, "Africa/Tunis", "MWL"),
        CityPreset("nouakchott", "نواكشوط", "Nouakchott", "Mauritania", 18.0735, -15.9582, "Africa/Nouakchott", "MWL"),
        CityPreset("dakar", "داكار", "Dakar", "Senegal", 14.7167, -17.4677, "Africa/Dakar", "MWL"),
        CityPreset("lagos", "لاغوس", "Lagos", "Nigeria", 6.5244, 3.3792, "Africa/Lagos", "MWL"),
        // Europe
        CityPreset("marseille", "مارسيليا", "Marseille", "France", 43.2965, 5.3698, "Europe/Paris", "MWL"),
        CityPreset("lyon", "ليون", "Lyon", "France", 45.7640, 4.8357, "Europe/Paris", "MWL"),
        CityPreset("madrid", "مدريد", "Madrid", "Spain", 40.4168, -3.7038, "Europe/Madrid", "MWL"),
        CityPreset("barcelona", "برشلونة", "Barcelona", "Spain", 41.3874, 2.1686, "Europe/Madrid", "MWL"),
        CityPreset("amsterdam", "أمستردام", "Amsterdam", "Netherlands", 52.3676, 4.9041, "Europe/Amsterdam", "MWL"),
        CityPreset("berlin", "برلين", "Berlin", "Germany", 52.5200, 13.4050, "Europe/Berlin", "MWL"),
        CityPreset("rome", "روما", "Rome", "Italy", 41.9028, 12.4964, "Europe/Rome", "MWL"),
        CityPreset("geneva", "جنيف", "Geneva", "Switzerland", 46.2044, 6.1432, "Europe/Zurich", "MWL"),
        // Middle East & Asia
        CityPreset("amman", "عمّان", "Amman", "Jordan", 31.9454, 35.9284, "Asia/Amman", "MWL"),
        CityPreset("jerusalem", "القدس الشريف", "Al-Quds (Jerusalem)", "Palestine", 31.7683, 35.2137, "Asia/Jerusalem", "MWL"),
        CityPreset("doha", "الدوحة", "Doha", "Qatar", 25.2854, 51.5310, "Asia/Qatar", "UMM_AL_QURA"),
        CityPreset("dubai", "دبي", "Dubai", "UAE", 25.2048, 55.2708, "Asia/Dubai", "UMM_AL_QURA"),
        CityPreset("kuwait", "الكويت", "Kuwait City", "Kuwait", 29.3759, 47.9774, "Asia/Kuwait", "UMM_AL_QURA"),
        CityPreset("jakarta", "جاكرتا", "Jakarta", "Indonesia", -6.2088, 106.8456, "Asia/Jakarta", "MWL"),
        CityPreset("kuala_lumpur", "كوالالمبور", "Kuala Lumpur", "Malaysia", 3.1390, 101.6869, "Asia/Kuala_Lumpur", "MWL"),
        CityPreset("karachi", "كراتشي", "Karachi", "Pakistan", 24.8607, 67.0011, "Asia/Karachi", "KARACHI"),
        // Americas
        CityPreset("new_york", "نيويورك", "New York", "USA", 40.7128, -74.0060, "America/New_York", "ISNA"),
        CityPreset("chicago", "شيكاغو", "Chicago", "USA", 41.8781, -87.6298, "America/Chicago", "ISNA"),
        CityPreset("toronto", "تورونتو", "Toronto", "Canada", 43.6532, -79.3832, "America/Toronto", "ISNA"),
    )

    val extraAdhkar: List<DhikrEntry> = listOf(
        DhikrEntry(
            "m4", "morning",
            "اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ النُّشُورُ.",
            "Allahumma bika asbahna, wa bika amsayna, wa bika nahya, wa bika namutu, wa ilaykan-nushur",
            "Ô Allah, c'est par Toi que nous sommes au matin et au soir, par Toi que nous vivons et mourons, et vers Toi est la résurrection.",
            "O Allah, by You we enter the morning and evening, by You we live and die, and to You is the resurrection.",
            "At-Tirmidhi 3391 (Sahih)", 1
        ),
        DhikrEntry(
            "e3", "evening",
            "اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ الْمَصِيرُ.",
            "Allahumma bika amsayna, wa bika asbahna, wa bika nahya, wa bika namutu, wa ilaykal-masir",
            "Ô Allah, c'est par Toi que nous sommes au soir et au matin, par Toi que nous vivons et mourons, et vers Toi est le retour.",
            "O Allah, by You we enter the evening and morning, by You we live and die, and to You is the return.",
            "At-Tirmidhi 3391 (Sahih)", 1
        ),
        DhikrEntry(
            "m5", "morning",
            "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ.",
            "HasbiyaAllahu la ilaha illa Huwa, 'alayhi tawakkaltu wa Huwa Rabbul-'Arshil-'Azim",
            "Allah me suffit, nul n'est en droit d'être adoré sauf Lui. En Lui je place ma confiance et Il est le Seigneur du Trône immense.",
            "Allah is sufficient for me; there is no deity except Him. On Him I rely, and He is the Lord of the Great Throne.",
            "Abu Dawud 5081 (7 fois matin/soir)", 7
        ),
        DhikrEntry(
            "d4", "dua",
            "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَالْعَجْزِ وَالْكَسَلِ، وَالْجُبْنِ وَالْبُخْلِ، وَضَلَعِ الدَّيْنِ وَغَلَبَةِ الرِّجَالِ.",
            "Allahumma inni a'udhu bika minal-hammi wal-hazan, wal-'ajzi wal-kasal...",
            "Ô Allah, je cherche refuge auprès de Toi contre le souci et la tristesse, l'incapacité et la paresse, la lâcheté et l'avarice, le fardeau des dettes et l'oppression.",
            "O Allah, I seek refuge in You from worry and grief, incapacity and laziness, cowardice and miserliness, debt and oppression.",
            "Sahih Al-Bukhari 6369", 1
        ),
        DhikrEntry(
            "d5", "dua",
            "رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي وَاحْلُلْ عُقْدَةً مِّن لِّسَانِي يَفْقَهُوا قَوْلِي.",
            "Rabbish-rah li sadri wa yassir li amri wahlul 'uqdatan min lisani yafqahu qawli",
            "Seigneur, ouvre-moi ma poitrine, facilite ma tâche et dénoue un nœud en ma langue afin qu'ils comprennent mes paroles.",
            "My Lord, expand for me my breast, ease for me my task, and untie the knot from my tongue that they may understand my speech.",
            "Coran 20:25-28", 1
        ),
        DhikrEntry(
            "d6", "dua",
            "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ.",
            "Allahumma a'inni 'ala dhikrika wa shukrika wa husni 'ibadatik",
            "Ô Allah, aide-moi à T'évoquer, à Te remercier et à T'adorer de la meilleure manière.",
            "O Allah, help me to remember You, to thank You, and to worship You in the best manner.",
            "Abu Dawud 1522 (Sahih)", 1
        ),
        DhikrEntry(
            "sl2", "sleep",
            "اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ.",
            "Allahumma qini 'adhabaka yawma tab'athu 'ibadak",
            "Ô Allah, préserve-moi de Ton châtiment le Jour où Tu ressusciteras Tes serviteurs.",
            "O Allah, protect me from Your punishment on the Day You resurrect Your servants.",
            "Abu Dawud 5045 (Sahih)", 3
        ),
        DhikrEntry(
            "ap3", "after_prayer",
            "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            "La ilaha illaAllahu wahdahu la sharika lah, lahul-mulku wa lahul-hamdu wa Huwa 'ala kulli shay'in qadir",
            "Nul n'est en droit d'être adoré sauf Allah, Seul sans associé. À Lui la royauté et la louange, et Il est Omnipotent.",
            "None has the right to be worshipped except Allah alone, with no partner. To Him belongs all sovereignty and praise, and He is over all things omnipotent.",
            "Sahih Muslim 593", 1
        ),
    )

    val allCities: List<CityPreset> by lazy {
        (IslamicCatalog.cities + extraWorldCities).distinctBy { it.id }
    }

    val allAdhkar: List<DhikrEntry> by lazy {
        (IslamicCatalog.adhkar + extraAdhkar).distinctBy { it.id }
    }
}
