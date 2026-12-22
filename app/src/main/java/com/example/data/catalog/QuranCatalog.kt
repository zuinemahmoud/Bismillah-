package com.example.data.catalog

import com.example.data.local.SurahEntity

/**
 * Verified canonical catalog of all 114 Surahs of the Noble Quran (Hafs 'an 'Asim / Madani Mushaf).
 * Total ayah count across all 114 Surahs MUST equal 6,236.
 */
object QuranCatalog {

    private data class RawSurah(
        val n: Int,
        val ar: String,
        val lat: String,
        val fr: String,
        val en: String,
        val rev: String,
        val ayahs: Int,
        val page: Int,
        val juz: Int,
        val hizb: Int
    )

    private val raw = listOf(
        RawSurah(1, "الفاتحة", "Al-Fatihah", "L'Ouverture", "The Opening", "meccan", 7, 1, 1, 1),
        RawSurah(2, "البقرة", "Al-Baqarah", "La Vache", "The Cow", "medinan", 286, 2, 1, 1),
        RawSurah(3, "آل عمران", "Ali 'Imran", "La Famille d'Imran", "Family of Imran", "medinan", 200, 50, 3, 5),
        RawSurah(4, "النساء", "An-Nisa", "Les Femmes", "The Women", "medinan", 176, 77, 4, 8),
        RawSurah(5, "المائدة", "Al-Ma'idah", "La Table servie", "The Table Spread", "medinan", 120, 106, 6, 11),
        RawSurah(6, "الأنعام", "Al-An'am", "Les Bestiaux", "The Cattle", "meccan", 165, 128, 7, 13),
        RawSurah(7, "الأعراف", "Al-A'raf", "Les Murailles", "The Heights", "meccan", 206, 151, 8, 16),
        RawSurah(8, "الأنفال", "Al-Anfal", "Le Butin", "The Spoils of War", "medinan", 75, 177, 9, 18),
        RawSurah(9, "التوبة", "At-Tawbah", "Le Repentir", "The Repentance", "medinan", 129, 187, 10, 19),
        RawSurah(10, "يونس", "Yunus", "Jonas", "Jonah", "meccan", 109, 208, 11, 21),
        RawSurah(11, "هود", "Hud", "Houd", "Hud", "meccan", 123, 221, 11, 22),
        RawSurah(12, "يوسف", "Yusuf", "Joseph", "Joseph", "meccan", 111, 235, 12, 24),
        RawSurah(13, "الرعد", "Ar-Ra'd", "Le Tonnerre", "The Thunder", "medinan", 43, 249, 13, 25),
        RawSurah(14, "إبراهيم", "Ibrahim", "Abraham", "Abraham", "meccan", 52, 255, 13, 26),
        RawSurah(15, "الحجر", "Al-Hijr", "Al-Hijr", "The Rocky Tract", "meccan", 99, 262, 14, 27),
        RawSurah(16, "النحل", "An-Nahl", "Les Abeilles", "The Bee", "meccan", 128, 267, 14, 27),
        RawSurah(17, "الإسراء", "Al-Isra", "Le Voyage nocturne", "The Night Journey", "meccan", 111, 282, 15, 29),
        RawSurah(18, "الكهف", "Al-Kahf", "La Caverne", "The Cave", "meccan", 110, 293, 15, 30),
        RawSurah(19, "مريم", "Maryam", "Marie", "Mary", "meccan", 98, 305, 16, 31),
        RawSurah(20, "طه", "Taha", "Ta-Ha", "Ta-Ha", "meccan", 135, 312, 16, 32),
        RawSurah(21, "الأنبياء", "Al-Anbiya", "Les Prophètes", "The Prophets", "meccan", 112, 322, 17, 33),
        RawSurah(22, "الحج", "Al-Hajj", "Le Pèlerinage", "The Pilgrimage", "medinan", 78, 332, 17, 34),
        RawSurah(23, "المؤمنون", "Al-Mu'minun", "Les Croyants", "The Believers", "meccan", 118, 342, 18, 35),
        RawSurah(24, "النور", "An-Nur", "La Lumière", "The Light", "medinan", 64, 350, 18, 35),
        RawSurah(25, "الفرقان", "Al-Furqan", "Le Discernement", "The Criterion", "meccan", 77, 359, 18, 36),
        RawSurah(26, "الشعراء", "Ash-Shu'ara", "Les Poètes", "The Poets", "meccan", 227, 367, 19, 37),
        RawSurah(27, "النمل", "An-Naml", "Les Fourmis", "The Ant", "meccan", 93, 377, 19, 38),
        RawSurah(28, "القصص", "Al-Qasas", "Le Récit", "The Stories", "meccan", 88, 385, 20, 39),
        RawSurah(29, "العنكبوت", "Al-'Ankabut", "L'Araignée", "The Spider", "meccan", 69, 396, 20, 40),
        RawSurah(30, "الروم", "Ar-Rum", "Les Romains", "The Romans", "meccan", 60, 404, 21, 41),
        RawSurah(31, "لقمان", "Luqman", "Louqman", "Luqman", "meccan", 34, 411, 21, 41),
        RawSurah(32, "السجدة", "As-Sajdah", "La Prosternation", "The Prostration", "meccan", 30, 415, 21, 42),
        RawSurah(33, "الأحزاب", "Al-Ahzab", "Les Coalisés", "The Combined Forces", "medinan", 73, 418, 21, 42),
        RawSurah(34, "سبأ", "Saba", "Saba", "Sheba", "meccan", 54, 428, 22, 43),
        RawSurah(35, "فاطر", "Fatir", "Le Créateur", "Originator", "meccan", 45, 434, 22, 44),
        RawSurah(36, "يس", "Ya-Sin", "Ya-Sin", "Ya-Sin", "meccan", 83, 440, 22, 44),
        RawSurah(37, "الصافات", "As-Saffat", "Les Rangés", "Those Ranged in Ranks", "meccan", 182, 446, 23, 45),
        RawSurah(38, "ص", "Sad", "Sad", "Sad", "meccan", 88, 453, 23, 46),
        RawSurah(39, "الزمر", "Az-Zumar", "Les Groupes", "The Troops", "meccan", 75, 458, 23, 46),
        RawSurah(40, "غافر", "Ghafir", "Le Pardonneur", "The Forgiver", "meccan", 85, 467, 24, 47),
        RawSurah(41, "فصلت", "Fussilat", "Les Versets détaillés", "Explained in Detail", "meccan", 54, 477, 24, 48),
        RawSurah(42, "الشورى", "Ash-Shura", "La Consultation", "The Consultation", "meccan", 53, 483, 25, 49),
        RawSurah(43, "الزخرف", "Az-Zukhruf", "L'Ornement", "The Ornaments of Gold", "meccan", 89, 489, 25, 49),
        RawSurah(44, "الدخان", "Ad-Dukhan", "La Fumée", "The Smoke", "meccan", 59, 496, 25, 50),
        RawSurah(45, "الجاثية", "Al-Jathiyah", "L'Agenouillée", "The Crouching", "meccan", 37, 499, 25, 50),
        RawSurah(46, "الأحقاف", "Al-Ahqaf", "Al-Ahqaf", "The Wind-Curved Sandhills", "meccan", 35, 502, 26, 51),
        RawSurah(47, "محمد", "Muhammad", "Mouhammad", "Muhammad", "medinan", 38, 507, 26, 51),
        RawSurah(48, "الفتح", "Al-Fath", "La Victoire éclatante", "The Victory", "medinan", 29, 511, 26, 52),
        RawSurah(49, "الحجرات", "Al-Hujurat", "Les Appartements", "The Rooms", "medinan", 18, 515, 26, 52),
        RawSurah(50, "ق", "Qaf", "Qaf", "Qaf", "meccan", 45, 518, 26, 52),
        RawSurah(51, "الذاريات", "Adh-Dhariyat", "Qui éparpillent", "The Winnowing Winds", "meccan", 60, 520, 26, 52),
        RawSurah(52, "الطور", "At-Tur", "Le Mont", "The Mount", "meccan", 49, 523, 27, 53),
        RawSurah(53, "النجم", "An-Najm", "L'Étoile", "The Star", "meccan", 62, 526, 27, 53),
        RawSurah(54, "القمر", "Al-Qamar", "La Lune", "The Moon", "meccan", 55, 528, 27, 53),
        RawSurah(55, "الرحمن", "Ar-Rahman", "Le Tout Miséricordieux", "The Most Merciful", "medinan", 78, 531, 27, 54),
        RawSurah(56, "الواقعة", "Al-Waqi'ah", "L'Événement", "The Inevitable", "meccan", 96, 534, 27, 54),
        RawSurah(57, "الحديد", "Al-Hadid", "Le Fer", "The Iron", "medinan", 29, 537, 27, 54),
        RawSurah(58, "المجادلة", "Al-Mujadila", "La Discussion", "The Pleading Woman", "medinan", 22, 542, 28, 55),
        RawSurah(59, "الحشر", "Al-Hashr", "L'Exode", "The Exile", "medinan", 24, 545, 28, 55),
        RawSurah(60, "الممتحنة", "Al-Mumtahanah", "L'Éprouvée", "She That Is to Be Examined", "medinan", 13, 549, 28, 55),
        RawSurah(61, "الصف", "As-Saf", "Le Rang", "The Ranks", "medinan", 14, 551, 28, 55),
        RawSurah(62, "الجمعة", "Al-Jumu'ah", "Le Vendredi", "The Congregation", "medinan", 11, 553, 28, 56),
        RawSurah(63, "المنافقون", "Al-Munafiqun", "Les Hypocrites", "The Hypocrites", "medinan", 11, 554, 28, 56),
        RawSurah(64, "التغابن", "At-Taghabun", "La Grande Perte", "The Mutual Disillusion", "medinan", 18, 556, 28, 56),
        RawSurah(65, "الطلاق", "At-Talaq", "Le Divorce", "The Divorce", "medinan", 12, 558, 28, 56),
        RawSurah(66, "التحريم", "At-Tahrim", "L'Interdiction", "The Prohibition", "medinan", 12, 560, 28, 56),
        RawSurah(67, "الملك", "Al-Mulk", "La Royauté", "The Sovereignty", "meccan", 30, 562, 29, 57),
        RawSurah(68, "القلم", "Al-Qalam", "La Plume", "The Pen", "meccan", 52, 564, 29, 57),
        RawSurah(69, "الحاقة", "Al-Haqqah", "Celle qui montre la vérité", "The Reality", "meccan", 52, 566, 29, 57),
        RawSurah(70, "المعارج", "Al-Ma'arij", "Les Voies d'ascension", "The Ascending Stairways", "meccan", 44, 568, 29, 57),
        RawSurah(71, "نوح", "Nuh", "Noé", "Noah", "meccan", 28, 570, 29, 57),
        RawSurah(72, "الجن", "Al-Jinn", "Les Djinns", "The Jinn", "meccan", 28, 572, 29, 58),
        RawSurah(73, "المزمل", "Al-Muzzammil", "L'Enveloppé", "The Enshrouded One", "meccan", 20, 574, 29, 58),
        RawSurah(74, "المدثر", "Al-Muddaththir", "Le Revêtu d'un manteau", "The Cloaked One", "meccan", 56, 575, 29, 58),
        RawSurah(75, "القيامة", "Al-Qiyamah", "La Résurrection", "The Resurrection", "meccan", 40, 577, 29, 58),
        RawSurah(76, "الإنسان", "Al-Insan", "L'Homme", "The Man", "medinan", 31, 578, 29, 58),
        RawSurah(77, "المرسلات", "Al-Mursalat", "Les Envoyés", "The Emissaries", "meccan", 50, 580, 29, 58),
        RawSurah(78, "النبأ", "An-Naba", "La Nouvelle", "The Tidings", "meccan", 40, 582, 30, 59),
        RawSurah(79, "النازعات", "An-Nazi'at", "Les Anges qui arrachent", "Those Who Drag Forth", "meccan", 46, 583, 30, 59),
        RawSurah(80, "عبس", "'Abasa", "Il s'est renfrogné", "He Frowned", "meccan", 42, 585, 30, 59),
        RawSurah(81, "التكوير", "At-Takwir", "L'Obscurcissement", "The Overthrowing", "meccan", 29, 586, 30, 59),
        RawSurah(82, "الانفطار", "Al-Infitar", "La Rupture", "The Cleaving", "meccan", 19, 587, 30, 59),
        RawSurah(83, "المطففين", "Al-Mutaffifin", "Les Fraudeurs", "The Defrauding", "meccan", 36, 587, 30, 59),
        RawSurah(84, "الانشقاق", "Al-Inshiqaq", "La Déchirure", "The Sundering", "meccan", 25, 589, 30, 59),
        RawSurah(85, "البروج", "Al-Buruj", "Les Constellations", "The Mansions of the Stars", "meccan", 22, 590, 30, 59),
        RawSurah(86, "الطارق", "At-Tariq", "L'Astre nocturne", "The Nightcommer", "meccan", 17, 591, 30, 59),
        RawSurah(87, "الأعلى", "Al-A'la", "Le Très-Haut", "The Most High", "meccan", 19, 591, 30, 60),
        RawSurah(88, "الغاشية", "Al-Ghashiyah", "L'Enveloppante", "The Overwhelming", "meccan", 26, 592, 30, 60),
        RawSurah(89, "الفجر", "Al-Fajr", "L'Aube", "The Dawn", "meccan", 30, 593, 30, 60),
        RawSurah(90, "البلد", "Al-Balad", "La Cité", "The City", "meccan", 20, 594, 30, 60),
        RawSurah(91, "الشمس", "Ash-Shams", "Le Soleil", "The Sun", "meccan", 15, 595, 30, 60),
        RawSurah(92, "الليل", "Al-Layl", "La Nuit", "The Night", "meccan", 21, 595, 30, 60),
        RawSurah(93, "الضحى", "Ad-Duhaa", "Le Jour montant", "The Morning Hours", "meccan", 11, 596, 30, 60),
        RawSurah(94, "الشرح", "Ash-Sharh", "L'Ouverture", "The Relief", "meccan", 8, 596, 30, 60),
        RawSurah(95, "التين", "At-Tin", "Le Figuier", "The Fig", "meccan", 8, 597, 30, 60),
        RawSurah(96, "العلق", "Al-'Alaq", "L'Adhérence", "The Clot", "meccan", 19, 597, 30, 60),
        RawSurah(97, "القدر", "Al-Qadr", "La Destinée", "The Power", "meccan", 5, 598, 30, 60),
        RawSurah(98, "البينة", "Al-Bayyinah", "La Preuve", "The Clear Proof", "medinan", 8, 598, 30, 60),
        RawSurah(99, "الزلزلة", "Az-Zalzalah", "La Secousse", "The Earthquake", "medinan", 8, 599, 30, 60),
        RawSurah(100, "العاديات", "Al-'Adiyat", "Les Coursiers", "The Courser", "meccan", 11, 599, 30, 60),
        RawSurah(101, "القارعة", "Al-Qari'ah", "Le Fracas", "The Calamity", "meccan", 11, 600, 30, 60),
        RawSurah(102, "التكاثر", "At-Takathur", "La Course aux richesses", "The Rivalry in World Increase", "meccan", 8, 600, 30, 60),
        RawSurah(103, "العصر", "Al-'Asr", "Le Temps", "The Declining Day", "meccan", 3, 601, 30, 60),
        RawSurah(104, "الهمزة", "Al-Humazah", "Les Calomniateurs", "The Traducer", "meccan", 9, 601, 30, 60),
        RawSurah(105, "الفيل", "Al-Fil", "L'Éléphant", "The Elephant", "meccan", 5, 601, 30, 60),
        RawSurah(106, "قريش", "Quraysh", "Coraïch", "Quraysh", "meccan", 4, 602, 30, 60),
        RawSurah(107, "الماعون", "Al-Ma'un", "L'Ustensile", "The Small Kindnesses", "meccan", 7, 602, 30, 60),
        RawSurah(108, "الكوثر", "Al-Kawthar", "L'Abondance", "The Abundance", "meccan", 3, 602, 30, 60),
        RawSurah(109, "الكافرون", "Al-Kafirun", "Les Infidèles", "The Disbelievers", "meccan", 6, 603, 30, 60),
        RawSurah(110, "النصر", "An-Nasr", "Les Secours", "The Divine Support", "medinan", 3, 603, 30, 60),
        RawSurah(111, "المسد", "Al-Masad", "Les Fibres", "The Palm Fiber", "meccan", 5, 603, 30, 60),
        RawSurah(112, "الإخلاص", "Al-Ikhlas", "Le Monothéisme pur", "The Sincerity", "meccan", 4, 604, 30, 60),
        RawSurah(113, "الفلق", "Al-Falaq", "L'Aube naissante", "The Daybreak", "meccan", 5, 604, 30, 60),
        RawSurah(114, "الناس", "An-Nas", "Les Hommes", "Mankind", "meccan", 6, 604, 30, 60),
    )

    val allSurahs: List<SurahEntity> by lazy {
        var globalCursor = 1
        raw.map { s ->
            val entity = SurahEntity(
                number = s.n,
                nameArabic = s.ar,
                nameLatin = s.lat,
                meaningFr = s.fr,
                meaningEn = s.en,
                revelationType = s.rev,
                ayahCount = s.ayahs,
                startPage = s.page,
                startJuz = s.juz,
                startHizb = s.hizb,
                startGlobalAyah = globalCursor,
                isOfflineCached = SeedContent.seededSurahNumbers.contains(s.n)
            )
            globalCursor += s.ayahs
            entity
        }
    }

    const val TOTAL_SURAHS = 114
    const val TOTAL_AYAHS = 6236
    const val TOTAL_PAGES = 604
    const val TOTAL_JUZ = 30
    const val TOTAL_HIZB = 60

    fun surahByNumber(number: Int): SurahEntity? = allSurahs.getOrNull(number - 1)
}
