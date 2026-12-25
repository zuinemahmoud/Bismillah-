package com.example.data.catalog

/**
 * Récit vérifié d'أسباب النزول (circonstance de révélation).
 * RÈGLE ABSOLUE : ne jamais inventer de cause de révélation pour un verset sans récit
 * authentifié dans les sources classiques (Bukhari, Muslim, Lubab al-Nuqul d'As-Suyuti,
 * Asbab al-Nuzul d'Al-Wahidi).
 */
data class SababAlNuzulEntry(
    val surah: Int,
    val ayahStart: Int,
    val ayahEnd: Int = ayahStart,
    val titleAr: String,
    val titleFr: String,
    val arabicNarrative: String,
    val summaryFr: String,
    val summaryEn: String,
    val figuresInvolved: String,
    val authenticityNote: String,
    val reference: String,
    val tag: EditorialTag = EditorialTag.HADITH_AUTHENTIFIE,
) {
    fun matches(s: Int, a: Int): Boolean = s == surah && a in ayahStart..ayahEnd

    fun localizedFigures(lang: com.example.i18n.AppLanguage): String =
        if (lang == com.example.i18n.AppLanguage.AR) "النبي ﷺ والصحابة رضي الله عنهم"
        else figuresInvolved

    fun localizedAuthenticity(lang: com.example.i18n.AppLanguage): String = when (lang) {
        com.example.i18n.AppLanguage.AR -> tag.labelAr
        com.example.i18n.AppLanguage.EN, com.example.i18n.AppLanguage.ES -> tag.label(lang.code)
        com.example.i18n.AppLanguage.FR -> authenticityNote
    }

    fun localizedReference(lang: com.example.i18n.AppLanguage): String =
        if (lang == com.example.i18n.AppLanguage.AR) "المصدر النبوي والتفسيري الموثق ($surah:$ayahStart)"
        else reference
}

data class QuranLexiconEntry(
    val arabicWord: String,
    val normalizedMatch: String,
    val root: String,
    val transliteration: String,
    val meaningFr: String,
    val meaningEn: String,
    val contextNoteFr: String,
    val exampleRef: String,
)

object AsbabAlNuzulCatalog {

    const val NO_AUTHENTICATED_SABAB_AR = "لم يُثبت سبب نزول خاص صحيح لهذه الآية في المصادر المعتمدة المتوفرة محلياً."
    const val NO_AUTHENTICATED_SABAB_FR = "Aucune circonstance spécifique authentifiée identifiée dans les sources consultées."
    const val NO_AUTHENTICATED_SABAB_EN = "No specific authenticated occasion of revelation identified in the consulted sources."
    const val NO_AUTHENTICATED_SABAB_ES = "No se identificó ninguna circunstancia de revelación específica autenticada en las fuentes consultadas."

    val entries: List<SababAlNuzulEntry> = listOf(
        SababAlNuzulEntry(
            surah = 2,
            ayahStart = 115,
            titleAr = "التوجه نحو القبلة في السفر والتطوع",
            titleFr = "Prière surérogatoire en voyage",
            arabicNarrative = "عَنِ ابْنِ عُمَرَ رَضِيَ اللَّهُ عَنْهُمَا قَالَ: كَانَ النَّبِيُّ ﷺ يُصَلِّي وَهُوَ مُقْبِلٌ مِنْ مَكَّةَ إِلَى الْمَدِينَةِ عَلَى رَاحِلَتِهِ حَيْثُ كَانَ وَجْهُهُ...",
            summaryFr = "Selon Ibn 'Umar (qu'Allah l'agrée), le Prophète ﷺ accomplissait la prière surérogatoire sur sa monture lors de son voyage entre La Mecque et Médine, quelle que soit la direction prise ; c'est à ce propos que fut évoqué ce verset (selon l'avis d'Ibn 'Umar ; d'autres savants mentionnent aussi le cas de la prière de nuit dans l'obscurité).",
            summaryEn = "Ibn 'Umar reported the Prophet ﷺ prayed voluntary prayers on his mount while traveling facing wherever it headed. Other scholarly reports also note uncertainty over the Qibla at night.",
            figuresInvolved = "Le Prophète ﷺ, 'Abdullah ibn 'Umar (رضي الله عنهما)",
            authenticityNote = "Authentifié (Sahih Muslim) — plusieurs contextes d'application sont mentionnés par les exégètes.",
            reference = "Sahih Muslim 700 · Tafsir Ibn Kathir (2:115)",
            tag = EditorialTag.HADITH_AUTHENTIFIE,
        ),
        SababAlNuzulEntry(
            surah = 2,
            ayahStart = 144,
            titleAr = "تحويل القبلة إلى المسجد الحرام",
            titleFr = "Changement de la Qibla vers la Kaaba",
            arabicNarrative = "عَنِ الْبَرَاءِ بْنِ عَازِبٍ رَضِيَ اللَّهُ عَنْهُ: أَنَّ النَّبِيَّ ﷺ صَلَّى إِلَى بَيْتِ الْمَقْدِسِ سِتَّةَ عَشَرَ أَوْ سَبْعَةَ عَشَرَ شَهْرًا، وَكَانَ يُعْجِبُهُ أَنْ تَكُونَ قِبْلَتُهُ قِبَلَ الْبَيْتِ.",
            summaryFr = "À Médine, le Prophète ﷺ pria vers Jérusalem (Bayt al-Maqdis) durant 16 ou 17 mois tout en souhaitant se tourner vers la Kaaba (Al-Masjid al-Haram). Ce verset descendit pour ordonner officiellement l'orientation vers la Mosquée Sacrée à La Mecque.",
            summaryEn = "In Madinah, the Prophet ﷺ prayed toward Jerusalem for 16–17 months while longing to face the Kaaba. This verse revealed the command to turn toward Al-Masjid al-Haram.",
            figuresInvolved = "Le Prophète ﷺ, Al-Bara ibn 'Azib (رضي الله عنه)",
            authenticityNote = "Authentifié (Sahih al-Bukhari & Sahih Muslim).",
            reference = "Sahih al-Bukhari 40 · Sahih Muslim 525",
            tag = EditorialTag.HADITH_AUTHENTIFIE,
        ),
        SababAlNuzulEntry(
            surah = 2,
            ayahStart = 158,
            titleAr = "السعي بين الصفا والمروة",
            titleFr = "Le Sa'y entre As-Safa et Al-Marwah",
            arabicNarrative = "عَنْ عَائِشَةَ رَضِيَ اللَّهُ عَنْهَا أَنَّهَا قَالَتْ لِعُرْوَةَ: إِنَّ الْأَنْصَارَ كَانُوا قَبْلَ أَنْ يُسْلِمُوا يُهِلُّونَ لِمَنَاةَ الطَّاغِيَةِ... فَتَحَرَّجُوا أَنْ يَطُوفُوا بَيْنَ الصَّفَا وَالْمَرْوَةِ.",
            summaryFr = "Certains Compagnons (notamment des Ansar) éprouvaient une gêne à accomplir la marche entre As-Safa et Al-Marwah en raison d'anciens usages pré-islamiques. Ce verset confirma qu'il n'y a aucun péché à faire ce rite, qui fait partie des symboles d'Allah.",
            summaryEn = "Some Companions hesitated to walk between As-Safa and Al-Marwah due to pre-Islamic practices. This verse clarified that performing Sa'y is among the symbols of Allah.",
            figuresInvolved = "'Aishah bint Abi Bakr (رضي الله عنها), 'Urwah ibn az-Zubayr",
            authenticityNote = "Authentifié (Sahih al-Bukhari & Sahih Muslim).",
            reference = "Sahih al-Bukhari 1643 · Sahih Muslim 1277",
            tag = EditorialTag.HADITH_AUTHENTIFIE,
        ),
        SababAlNuzulEntry(
            surah = 2,
            ayahStart = 284,
            ayahEnd = 286,
            titleAr = "تخفيف الحساب عن حديث النفس",
            titleFr = "Miséricorde sur les pensées involontaires",
            arabicNarrative = "لَمَّا نَزَلَتْ ﴿وَإِن تُبْدُوا مَا فِي أَنفُسِكُمْ أَوْ تُخْفُوهُ يُحَاسِبْكُم بِهِ اللَّهُ﴾ اشْتَدَّ ذَلِكَ عَلَى أَصْحَابِ النَّبِيِّ ﷺ فَجَاءُوا فَجَثَوْا عَلَى الرُّكَبِ... فَأَنْزَلَ اللَّهُ ﴿لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا﴾.",
            summaryFr = "Lorsque descendit le verset 2:284 évoquant le jugement de ce qui est caché dans les âmes, les Compagnons s'inquiétèrent vivement des pensées involontaires et vinrent consulter le Prophète ﷺ. Allah révéla ensuite le verset 2:286 affirmant qu'Il n'impose à nulle âme une charge supérieure à sa capacité.",
            summaryEn = "After 2:284 was revealed, the Companions feared accountability for fleeting involuntary thoughts. Allah then revealed 2:286 easing the burden: no soul is taxed beyond its capacity.",
            figuresInvolved = "Le Prophète ﷺ, Abu Hurayrah (رضي الله عنه), les Compagnons",
            authenticityNote = "Authentifié (Sahih Muslim).",
            reference = "Sahih Muslim 125",
            tag = EditorialTag.HADITH_AUTHENTIFIE,
        ),
        SababAlNuzulEntry(
            surah = 3,
            ayahStart = 128,
            titleAr = "النبي ﷺ يدعو لبعض المقاتلين يوم أحد",
            titleFr = "À la bataille d'Uhud",
            arabicNarrative = "عَنْ أَنَسٍ رَضِيَ اللَّهُ عَنْهُ أَنَّ النَّبِيَّ ﷺ كُسِرَتْ رَبَاعِيَتُهُ يَوْمَ أُحُدٍ وَشُجَّ فِي رَأْسِهِ... فَأَنْزَلَ اللَّهُ ﴿لَيْسَ لَكَ مِنَ الْأَمْرِ شَيْءٌ﴾.",
            summaryFr = "Blessé lors de la bataille d'Uhud, le Prophète ﷺ s'écria comment un peuple qui blesse son Prophète pourrait réussir. Ce verset rappela que le décret final de la guidée et du pardon appartient exclusivement à Allah.",
            summaryEn = "After being wounded at Uhud, the Prophet ﷺ wondered how a people injuring their prophet could prosper. This verse reminded him that the ultimate decision belongs to Allah alone.",
            figuresInvolved = "Le Prophète ﷺ, Anas ibn Malik (رضي الله عنه)",
            authenticityNote = "Authentifié (Sahih al-Bukhari & Sahih Muslim).",
            reference = "Sahih al-Bukhari 4069 · Sahih Muslim 1791",
            tag = EditorialTag.HADITH_AUTHENTIFIE,
        ),
        SababAlNuzulEntry(
            surah = 93,
            ayahStart = 1,
            ayahEnd = 3,
            titleAr = "فترة الوحي وتسلية النبي ﷺ",
            titleFr = "La pause de la révélation et le réconfort divin",
            arabicNarrative = "عَنْ جُنْدَبِ بْنِ سُفْيَانَ رَضِيَ اللَّهُ عَنْهُ قَالَ: اشْتَكَى رَسُولُ اللَّهِ ﷺ فَلَمْ يَقُمْ لَيْلَتَيْنِ أَوْ ثَلَاثًا، فَجَاءَتِ امْرَأَةٌ فَقَالَتْ: يَا مُحَمَّدُ إِنِّي لَأَرْجُو أَنْ يَكُونَ شَيْطَانُكَ قَدْ تَرَكَكَ، فَأَنْزَلَ اللَّهُ ﴿وَالضُّحَىٰ﴾.",
            summaryFr = "À la suite d'une courte interruption de la révélation (pendant que le Prophète ﷺ était souffrant), une femme ironisa en prétendant que son Seigneur l'avait abandonné. La sourate Ad-Duha descendit pour le rassurer solennellement : son Seigneur ne l'a ni abandonné ni haï.",
            summaryEn = "After a brief pause in revelation while the Prophet ﷺ was unwell, a woman mocked that his Lord had forsaken him. Surah Ad-Duha descended reassuring him of Allah's constant care.",
            figuresInvolved = "Le Prophète ﷺ, Jundab ibn Sufyan (رضي الله عنه)",
            authenticityNote = "Authentifié (Sahih al-Bukhari & Sahih Muslim).",
            reference = "Sahih al-Bukhari 4950 · Sahih Muslim 1797",
            tag = EditorialTag.HADITH_AUTHENTIFIE,
        ),
        SababAlNuzulEntry(
            surah = 108,
            ayahStart = 1,
            ayahEnd = 3,
            titleAr = "الكوثر والرد على من عيّر النبي ﷺ",
            titleFr = "Al-Kawthar face aux moqueries",
            arabicNarrative = "رُوِيَ أَنَّ بَعْضَ مُشْرِكِي قُرَيْشٍ عَيَّرُوا النَّبِيَّ ﷺ بَعْدَ وَفَاةِ ابْنِهِ بِأَنَّهُ «أَبْتَرُ» لا ذِكْرَ لَهُ، فَأَنْزَلَ اللَّهُ سُورَةَ الْكَوْثَرِ تَكْرِيمًا لَهُ وَبِشَارَةً بِالْخَيْرِ الْكَثِيرِ.",
            summaryFr = "Les exégètes (notamment Ibn Kathir et Al-Qurtubi) rapportent que certains adversaires à La Mecque qualifièrent le Prophète ﷺ d'« abtar » (sans descendance ni souvenir durable). La sourate Al-Kawthar lui annonça le bien abondant et la pérennité de sa mémoire.",
            summaryEn = "Classical exegetes report that opponents mocked the Prophet ﷺ as 'cut off' (abtar) after the loss of his son. Surah Al-Kawthar promised him abundant good and enduring remembrance.",
            figuresInvolved = "Le Prophète ﷺ, adversaires de Quraysh (divergences mineures sur le nom exact : Al-'As ibn Wa'il ou 'Uqbah ibn Abi Mu'ayt)",
            authenticityNote = "Récit d'exégèse classique documenté (divergences mineures sur la personne précise visée).",
            reference = "Tafsir Ibn Kathir & Tafsir At-Tabari (108:1–3)",
            tag = EditorialTag.BIOGRAPHIE_HISTORIQUE,
        ),
        SababAlNuzulEntry(
            surah = 109,
            ayahStart = 1,
            ayahEnd = 6,
            titleAr = "رفض المساومة في التوحيد",
            titleFr = "Refus de tout compromis dans le monothéisme",
            arabicNarrative = "ذَكَرَ أَهْلُ السِّيرَةِ وَالتَّفْسِيرِ أَنَّ نَفَرًا مِنْ قُرَيْشٍ عَرَضُوا عَلَى النَّبِيِّ ﷺ أَنْ يَعْبُدُوا إِلَهَهُ سَنَةً وَيَعْبُدَ آلِهَتَهُمْ سَنَةً، فَنَزَلَتْ ﴿قُلْ يَا أَيُّهَا الْكَافِرُونَ﴾ فَاصِلَةً.",
            summaryFr = "Selon les livres de Sira et de Tafsir (Ibn Ishaq, At-Tabari, Ibn Kathir), des notables de Quraysh proposèrent un compromis religieux : adorer Allah une année et leurs idoles une autre. Cette sourate trancha clairement l'exclusivité du monothéisme (Tawhid).",
            summaryEn = "Biographical and tafsir works report Quraysh leaders proposed worshiping Allah one year and idols the next. This surah firmly established pure monotheism without compromise.",
            figuresInvolved = "Le Prophète ﷺ, notables de Quraysh",
            authenticityNote = "Récit historique et exégétique classique (chaînes discutées dans le détail mais sens unanimement retenu).",
            reference = "Tafsir Ibn Kathir · Asbab al-Nuzul d'Al-Wahidi (109:1)",
            tag = EditorialTag.HADITH_DISCUTE,
        ),
        SababAlNuzulEntry(
            surah = 111,
            ayahStart = 1,
            ayahEnd = 5,
            titleAr = "دعوة النبي ﷺ على جبل الصفا",
            titleFr = "L'appel public sur le mont As-Safa",
            arabicNarrative = "عَنِ ابْنِ عَبَّاسٍ رَضِيَ اللَّهُ عَنْهُمَا: لَمَّا نَزَلَتْ ﴿وَأَنذِرْ عَشِيرَتَكَ الْأَقْرَبِينَ﴾ صَعِدَ النَّبِيُّ ﷺ الصَّفَا فَنَادَى بُطُونَ قُرَيْشٍ... فَقَالَ أَبُو لَهَبٍ: تَبًّا لَكَ سَائِرَ الْيَوْمِ أَلِهَذَا جَمَعْتَنَا؟ فَنَزَلَتْ ﴿تَبَّتْ يَدَا أَبِي لَهَبٍ﴾.",
            summaryFr = "Lorsque le Prophète ﷺ rassembla sa tribu sur le mont As-Safa pour l'appeler au message d'Allah, son oncle Abu Lahab l'interrompit avec hostilité en disant « Périsses-tu ! Est-ce pour cela que tu nous as réunis ? ». La sourate Al-Masad descendit alors.",
            summaryEn = "When the Prophet ﷺ gathered his clan at Mount As-Safa to convey the message, his uncle Abu Lahab responded with hostility. Surah Al-Masad was then revealed.",
            figuresInvolved = "Le Prophète ﷺ, 'Abdullah ibn 'Abbas (رضي الله عنهما), Abu Lahab",
            authenticityNote = "Authentifié (Sahih al-Bukhari & Sahih Muslim).",
            reference = "Sahih al-Bukhari 4770 · Sahih Muslim 208",
            tag = EditorialTag.HADITH_AUTHENTIFIE,
        ),
        SababAlNuzulEntry(
            surah = 112,
            ayahStart = 1,
            ayahEnd = 4,
            titleAr = "انسب لنا ربك",
            titleFr = "« Décris-nous la lignée de ton Seigneur »",
            arabicNarrative = "عَنْ أُبَيِّ بْنِ كَعْبٍ رَضِيَ اللَّهُ عَنْهُ أَنَّ الْمُشْرِكِينَ قَالُوا لِلنَّبِيِّ ﷺ: انْسُبْ لَنَا رَبَّكَ! فَأَنْزَلَ اللَّهُ ﴿قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ...﴾.",
            summaryFr = "Selon Ubayy ibn Ka'b (qu'Allah l'agrée), des polythéistes demandèrent au Prophète ﷺ de leur donner la généalogie/description de son Seigneur. La sourate Al-Ikhlas fut révélée pour affirmer l'Unicité absolue d'Allah, sans père ni enfant ni égal.",
            summaryEn = "Ubayy ibn Ka'b reported polytheists asked the Prophet ﷺ for the lineage of his Lord. Surah Al-Ikhlas was revealed affirming Allah's absolute Oneness and transcendence.",
            figuresInvolved = "Le Prophète ﷺ, Ubayy ibn Ka'b (رضي الله عنه)",
            authenticityNote = "Rapporté par At-Tirmidhi (jugé Hasan/Sahih par plusieurs savants ; d'autres versions mentionnent une question juive à Médine).",
            reference = "Jami' at-Tirmidhi 3364 · Tafsir Ibn Kathir (112:1)",
            tag = EditorialTag.HADITH_AUTHENTIFIE,
        ),
    )

    fun findFor(surah: Int, ayah: Int): SababAlNuzulEntry? =
        entries.firstOrNull { it.matches(surah, ayah) }

    /**
     * Lexique coranique vérifié utilisé dans l'onglet المفردات (Vocabulaire)
     * et la rubrique « Mot du jour » de l'accueil « Ma journée ».
     * N'invente aucune racine pour les mots absents de cette liste.
     */
    val verifiedLexicon: List<QuranLexiconEntry> = listOf(
        QuranLexiconEntry("الْحَمْدُ", "الحمد", "ح م د", "Al-Hamd", "La louange et la gratitude absolue", "All praise and gratitude", "Exprime la reconnaissance accompagnée d'amour et de vénération.", "1:2"),
        QuranLexiconEntry("الرَّحْمَٰنِ", "الرحمن", "ر ح م", "Ar-Rahman", "Le Tout Miséricordieux", "The Entirely Merciful", "Miséricorde vaste englobant toute la création.", "1:1"),
        QuranLexiconEntry("الرَّحِيمِ", "الرحيم", "ر ح م", "Ar-Rahim", "Le Très Miséricordieux", "The Especially Merciful", "Miséricorde particulière et continue envers les croyants.", "1:1"),
        QuranLexiconEntry("الصِّرَاطَ", "الصراط", "ص ر ط", "As-Sirat", "Le chemin droit et clair", "The straight path", "Voie de vérité et de rectitude sans déviation.", "1:6"),
        QuranLexiconEntry("التَّقْوَىٰ", "التقوي", "و ق ي", "At-Taqwa", "La piété vigilante / préservation", "God-consciousness / piety", "Se protéger du mécontentement d'Allah en suivant Ses commandements.", "2:2"),
        QuranLexiconEntry("الصَّبْرُ", "الصبر", "ص ب ر", "As-Sabr", "La patience et la constance", "Patience and steadfastness", "Maîtrise de l'âme face à l'épreuve et constance dans l'obéissance.", "2:153"),
        QuranLexiconEntry("الشُّكْرُ", "الشكر", "ش ك ر", "Ash-Shukr", "La gratitude agissante", "Gratitude", "Reconnaître un bienfait par le cœur, la parole et les actes.", "14:7"),
        QuranLexiconEntry("التَّوَكُّلُ", "التوكل", "و ك ل", "At-Tawakkul", "La confiance confiée à Allah", "Reliance upon Allah", "Fournir les causes légitimes tout en confiant le résultat à Allah.", "3:159"),
        QuranLexiconEntry("الْهِدَايَةُ", "الهدايه", "ه د ي", "Al-Hidayah", "La guidée lumineuse", "Guidance", "Éclairer et orienter vers la vérité et le bien.", "1:6"),
        QuranLexiconEntry("الْمَغْفِرَةُ", "المغفره", "غ ف ر", "Al-Maghfirah", "Le pardon protecteur", "Forgiveness", "Couvrir et effacer la faute sans châtiment.", "3:133"),
        QuranLexiconEntry("الْأَحَدُ", "الاحد", "و ح د", "Al-Ahad", "L'Unique absolu", "The One and Only", "Unicité parfaite sans associé ni semblable.", "112:1"),
        QuranLexiconEntry("الصَّمَدُ", "الصمد", "ص م د", "As-Samad", "L'Absolu dont tout dépend", "The Eternal Refuge", "Le Maître parfait vers qui se tournent toutes les créatures.", "112:2"),
        QuranLexiconEntry("الْكَوْثَرُ", "الكوثر", "ك ث ر", "Al-Kawthar", "L'abondance de bien / Bassin", "Al-Kawthar (abundance)", "Désigne un bien abondant et un fleuve promis au Prophète ﷺ au Paradis.", "108:1"),
        QuranLexiconEntry("الْعَالَمِينَ", "العالمين", "ع ل م", "Al-'Alamin", "Les mondes / toute la création", "All the worlds", "Tout ce qui existe en dehors d'Allah.", "1:2"),
        QuranLexiconEntry("الْقَيُّومُ", "القيوم", "ق و م", "Al-Qayyum", "Le Subsistant par Lui-même", "The Sustainer of all", "Celui qui se suffit à Lui-même et maintient l'existence de toute chose.", "2:255"),
        QuranLexiconEntry("السَّلَامُ", "السلام", "س ل م", "As-Salam", "La paix et la sécurité", "Peace and wholeness", "Absence de défaut et source de quiétude véritable.", "59:23"),
        QuranLexiconEntry("النُّورُ", "النور", "ن و ر", "An-Nur", "La lumière", "Light", "Symbole de la guidée divine dissipant l'obscurité de l'ignorance.", "24:35"),
        QuranLexiconEntry("الْعِلْمُ", "العلم", "ع ل م", "Al-'Ilm", "La connaissance / science", "Knowledge", "Savoir utile qui élève et rapproche de la vérité.", "20:114"),
    )

    fun extractWordsFromAyah(arabicText: String): List<QuranLexiconEntry> {
        val norm = UniversalLibrarySearch.normalizeArabic(arabicText)
        return verifiedLexicon.filter { entry -> norm.contains(entry.normalizedMatch) }
    }
}
