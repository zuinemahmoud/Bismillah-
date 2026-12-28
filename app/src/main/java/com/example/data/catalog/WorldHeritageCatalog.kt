package com.example.data.catalog

import com.example.i18n.AppLanguage

/**
 * Quad-lingual localized text (AR / FR / EN / ES).
 * Used for international modules so Arabic stays 100% free of Latin characters
 * while FR, EN, and ES provide full idiomatic localization.
 */
data class QuadText(
    val ar: String,
    val fr: String,
    val en: String,
    val es: String,
) {
    fun get(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> ar
        AppLanguage.FR -> fr
        AppLanguage.EN -> en
        AppLanguage.ES -> es
    }

    fun get(langCode: String): String = when (langCode) {
        "ar" -> ar
        "en" -> en
        "es" -> es
        else -> fr
    }
}

enum class SourceCoverageStatus {
    DOCUMENTED,
    PARTIAL_SOURCES,
    ;

    fun label(lang: AppLanguage): String = when (this) {
        DOCUMENTED -> when (lang) {
            AppLanguage.AR -> "مصادر تاريخية موثقة"
            AppLanguage.FR -> "Sources historiques documentées"
            AppLanguage.EN -> "Documented historical sources"
            AppLanguage.ES -> "Fuentes históricas documentadas"
        }
        PARTIAL_SOURCES -> when (lang) {
            AppLanguage.AR -> "توثيق جزئي — يتطلب مراجع محلية إضافية"
            AppLanguage.FR -> "Sources partielles — références locales à compléter"
            AppLanguage.EN -> "Partial sources — additional local archives needed"
            AppLanguage.ES -> "Fuentes parciales — archivos locales por completar"
        }
    }
}

data class WorldHeritageRegion(
    val id: String,
    val continentGroup: String, // "mena", "africa", "eurasia", "asia", "diaspora"
    val name: QuadText,
    val historicalAnchor: QuadText,
    val scholarlyCenters: QuadText,
    val notableScholarsAndWorks: QuadText,
    val manuscriptAndArchitecture: QuadText,
    val sources: QuadText,
    val sourceCoverageStatus: SourceCoverageStatus,
    val sourceGapNote: QuadText,
)

/**
 * التراث الإسلامي العالمي — Global Islamic Heritage across 20 world regions with strict parity.
 * Every region uses the identical structured schema; none is favored as a universal norm.
 * Where local primary historiography is sparse or requires archival verification,
 * [sourceCoverageStatus] and [sourceGapNote] state it transparently.
 */
object WorldHeritageCatalog {

    val continentFilters: List<Pair<String, QuadText>> = listOf(
        "all" to QuadText("الكل (٢٠)", "Toutes (20)", "All (20)", "Todas (20)"),
        "mena" to QuadText("الجزيرة والشام ومصر", "Arabie, Levant & Nil", "Arabia, Levant & Nile", "Arabia, Levante y Nilo"),
        "africa" to QuadText("إفريقيا", "Afrique", "Africa", "África"),
        "eurasia" to QuadText("الأناضول وأوروبا والقوقاز", "Turquie, Balkans & Caucase", "Turkey, Balkans & Caucasus", "Turquía, Balcanes y Cáucaso"),
        "asia" to QuadText("إيران وآسيا والصين", "Iran & Asie", "Iran & Asia", "Irán y Asia"),
        "diaspora" to QuadText("أوروبا والأمريكتان وأوقيانوسيا", "Europe, Amériques & Océanie", "Europe, Americas & Oceania", "Europa, Américas y Oceanía"),
    )

    val regions: List<WorldHeritageRegion> = listOf(
        // 1. Péninsule Arabique
        WorldHeritageRegion(
            id = "arabian_peninsula",
            continentGroup = "mena",
            name = QuadText(
                ar = "شبه الجزيرة العربية",
                fr = "Péninsule Arabique",
                en = "Arabian Peninsula",
                es = "Península Arábiga"
            ),
            historicalAnchor = QuadText(
                ar = "مهبط الوحي النبوي في مكة المكرمة والمدينة المنورة (القرن ١ هـ / ٧ م)، ومنطلق الدعوة والعلم إلى الحجاز واليمن وعُمان واليمامة.",
                fr = "Berceau de la Révélation à La Mecque et Médine (Ier s. H / VIIe s.), rayonnant vers le Yémen, Oman et le Najd.",
                en = "Cradle of Revelation in Makkah and Madinah (1st c. H / 7th c. CE), extending across Yemen, Oman, and Najd.",
                es = "Cuna de la Revelación en La Meca y Medina (s. I H / VII d. C.), irradiando hacia Yemen, Omán y Nayd."
            ),
            scholarlyCenters = QuadText(
                ar = "المسجد الحرام بمكة، المسجد النبوي بالمدينة، زبيد وصنعاء باليمن، نزوى وصحار بعُمان، الأحساء.",
                fr = "Masjid al-Haram (La Mecque), Masjid al-Nabawi (Médine), Zabid et Sanaa (Yémen), Nizwa et Sohar (Oman), Al-Ahsa.",
                en = "Masjid al-Haram (Makkah), Al-Masjid an-Nabawi (Madinah), Zabid & Sanaa (Yemen), Nizwa (Oman), Al-Ahsa.",
                es = "Masjid al-Haram (La Meca), Mezquita del Profeta (Medina), Zabid y Saná (Yemen), Nizwa (Omán), Al-Ahsa."
            ),
            notableScholarsAndWorks = QuadText(
                ar = "الإمام مالك بن أنس (الموطأ)، جابر بن زيد الأزدي، الشوكاني في اليمن (نيل الأوطار)، مكتبات المخطوطات في صنعاء وزبيد ونزوى.",
                fr = "Imam Malik ibn Anas (Al-Muwatta), Jabir ibn Zayd (Oman), Al-Shawkani au Yémen (Nayl al-Awtar), fonds manuscrits de Sanaa et Nizwa.",
                en = "Imam Malik ibn Anas (Al-Muwatta), Jabir ibn Zayd (Oman), Al-Shawkani (Nayl al-Awtar), manuscript libraries of Sanaa and Nizwa.",
                es = "Imam Malik ibn Anas (Al-Muwatta), Jabir ibn Zayd (Omán), Al-Shawkani en Yemen, colecciones manuscritas de Saná y Nizwa."
            ),
            manuscriptAndArchitecture = QuadText(
                ar = "مخطوطات صنعاء القرآنية المبكرة، العمارة الحجازية واليمنية، المساجد العُمانية التاريخية ونظام الأفلاج الوقفي.",
                fr = "Manuscrits coraniques anciens de Sanaa, architecture du Hedjaz et du Yémen, mosquées omanaises historiques et système hydraulique des aflaj.",
                en = "Early Quranic manuscripts of Sanaa, Hijazi and Yemeni architecture, historic Omani mosques and awqaf aflaj irrigation.",
                es = "Antiguos manuscritos coránicos de Saná, arquitectura hiyazí y yemení, mezquitas históricas omaníes y sistema de canales aflaj."
            ),
            sources = QuadText(
                ar = "سيرة ابن هشام · تاريخ الطبري · معجم البلدان لياقوت الحموي · فهارس دار المخطوطات بصنعاء",
                fr = "Sira d'Ibn Hisham · Tarikh at-Tabari · Mu'jam al-Buldan (Yaqut) · Catalogues de Sanaa",
                en = "Sirah of Ibn Hisham · Tarikh al-Tabari · Mu'jam al-Buldan (Yaqut) · Sanaa Manuscript Catalogues",
                es = "Sira de Ibn Hisham · Tarikh al-Tabari · Mu'jam al-Buldan (Yaqut) · Catálogos de Saná"
            ),
            sourceCoverageStatus = SourceCoverageStatus.DOCUMENTED,
            sourceGapNote = QuadText(
                ar = "المصادر الكلاسيكية غزيرة، مع استمرار فهرسة بعض المجموعات الخاصة في اليمن وعُمان ونجد.",
                fr = "Sources classiques très abondantes ; certains fonds privés au Yémen, à Oman et au Najd restent en cours de catalogage.",
                en = "Rich classical historiography; selected private collections in Yemen, Oman, and Najd remain under ongoing cataloguing.",
                es = "Fuentes clásicas abundantes; ciertos fondos privados en Yemen, Omán y Nayd siguen en proceso de catalogación."
            ),
        ),

        // 2. Levant / Sham
        WorldHeritageRegion(
            id = "levant",
            continentGroup = "mena",
            name = QuadText(
                ar = "بلاد الشام",
                fr = "Levant (Bilad al-Cham)",
                en = "Levant (Bilad al-Sham)",
                es = "Levante (Bilad al-Sham)"
            ),
            historicalAnchor = QuadText(
                ar = "دخلت بلاد الشام (سوريا وفلسطين والأردن ولبنان) الإسلام في عهد الخلافة الراشدة (١٣-١٧ هـ / ٦٣٤-٦٣٨ م)، وأصبحت مركزاً للثقافة والعمران والعلم.",
                fr = "Intégration au Ier s. H / VIIe s. sous les Califes bien guidés ; pôle majeur d'enseignement islamique et d'architecture.",
                en = "Entered Islamic history during the Rashidun era (13–17 H / 634–638 CE), becoming a major center of scholarship and urban heritage.",
                es = "Integración en el s. I H / VII d. C. bajo los Califas bien guiados; gran polo de erudición y arquitectura islámica."
            ),
            scholarlyCenters = QuadText(
                ar = "المسجد الأقصى وقبة الصخرة بالقدس، الجامع الأموي بدمشق، مدارس حلب وحمص وطرابلس ونابلس.",
                fr = "Al-Aqsa et le Dôme du Rocher (Jérusalem), Grande Mosquée des Omeyyades (Damas), médersas d'Alep, Tripoli et Naplouse.",
                en = "Al-Aqsa & Dome of the Rock (Jerusalem), Umayyad Mosque (Damascus), madrasas of Aleppo, Tripoli, and Nablus.",
                es = "Al-Aqsa y la Cúpula de la Roca (Jerusalén), Mezquita Omeya (Damasco), madrasas de Alepo, Trípoli y Nablús."
            ),
            notableScholarsAndWorks = QuadText(
                ar = "الإمام الأوزاعي، الإمام النووي (الأربعون النووية ورياض الصالحين)، ابن قدامة المقدسي (المغني)، ابن عساكر (تاريخ مدينة دمشق).",
                fr = "Imam al-Awza'i, Imam al-Nawawi (Les 40 Hadiths, Riyad al-Salihin), Ibn Qudamah (Al-Mughni), Ibn 'Asakir (Tarikh Madinat Dimashq).",
                en = "Imam al-Awza'i, Imam al-Nawawi (40 Hadith, Riyad al-Salihin), Ibn Qudamah (Al-Mughni), Ibn 'Asakir (History of Damascus).",
                es = "Imam al-Awza'i, Imam al-Nawawi (40 Hadices, Riyad al-Salihin), Ibn Qudamah (Al-Mughni), Ibn 'Asakir."
            ),
            manuscriptAndArchitecture = QuadText(
                ar = "قبة الصخرة والجامع الأموي بدمشق، المدارس الأيوبية والمملوكية، والمكتبة الظاهرية بدمشق ومكتبة المسجد الأقصى.",
                fr = "Dôme du Rocher, mosquée des Omeyyades, médersas ayyoubides et mameloukes, bibliothèque Zahiriyya et archives d'Al-Aqsa.",
                en = "Dome of the Rock, Umayyad Mosque, Ayyubid & Mamluk madrasas, Al-Zahiriyya Library, and Al-Aqsa archives.",
                es = "Cúpula de la Roca, Mezquita Omeya, madrasas ayubíes y mamelucas, Biblioteca Zahiriyya y archivos de Al-Aqsa."
            ),
            sources = QuadText(
                ar = "فتوح البلدان للبلاذري · تاريخ مدينة دمشق لابن عساكر · الأنس الجليل للعليمي",
                fr = "Futuh al-Buldan (al-Baladhuri) · Tarikh Dimashq (Ibn 'Asakir) · Al-Uns al-Jalil (al-'Ulaymi)",
                en = "Futuh al-Buldan (al-Baladhuri) · Tarikh Dimashq (Ibn 'Asakir) · Al-Uns al-Jalil",
                es = "Futuh al-Buldan (al-Baladhuri) · Tarikh Dimashq (Ibn 'Asakir) · Al-Uns al-Jalil"
            ),
            sourceCoverageStatus = SourceCoverageStatus.DOCUMENTED,
            sourceGapNote = QuadText(
                ar = "توثيق تاريخي واسع عبر التواريخ المحلية، مع تضرر بعض المخطوطات المعاصرة نتيجة الأزمات الإقليمية.",
                fr = "Documentation classique riche ; certains fonds manuscrits locaux ont souffert des conflits contemporains.",
                en = "Extensive classical historiography; certain local archives have been affected by modern regional conflicts.",
                es = "Amplia historiografía clásica; algunos archivos locales se han visto afectados por conflictos contemporáneos."
            ),
        ),

        // 3. Irak
        WorldHeritageRegion(
            id = "iraq",
            continentGroup = "mena",
            name = QuadText(
                ar = "العراق",
                fr = "Irak",
                en = "Iraq",
                es = "Irak"
            ),
            historicalAnchor = QuadText(
                ar = "تأسست الكوفة والبصرة في القرن الأول الهجري، ثم أصبحت بغداد حاضرة الخلافة العباسية وبيت الحكمة منذ سنة ١٤٥ هـ / ٧٦٢ م.",
                fr = "Fondation de Koufa et Bassora dès le Ier s. H, puis Bagdad capitale abbasside et Bayt al-Hikma (145 H / 762).",
                en = "Founding of Kufa and Basra in the 1st c. H, followed by Abbasid Baghdad and Bayt al-Hikma (145 H / 762 CE).",
                es = "Fundación de Kufa y Basora en el s. I H, seguida de la Bagdad abasí y Bayt al-Hikma (145 H / 762 d. C.)."
            ),
            scholarlyCenters = QuadText(
                ar = "المدرسة المستنصرية والنظامية ببغداد، مساجد الكوفة والبصرة، حوزات النجف وكربلاء، والموصل.",
                fr = "Mustansiriya et Nizamiya de Bagdad, écoles de Koufa et Bassora, centres de Najaf et Karbala, Mossoul.",
                en = "Mustansiriya & Nizamiya (Baghdad), schools of Kufa & Basra, scholarly centers of Najaf & Karbala, Mosul.",
                es = "Mustansiriya y Nizamiya (Bagdad), escuelas de Kufa y Basora, centros de Nayaf y Karbala, Mosul."
            ),
            notableScholarsAndWorks = QuadText(
                ar = "أبو حنيفة النعمان، الحسن البصري، أبو يوسف (الخراج)، محمد بن الحسن الشيباني، الطبري (التفسير والتاريخ)، الكندي والفارابي.",
                fr = "Abu Hanifa, Hasan al-Basri, Abu Yusuf, al-Shaybani, at-Tabari (Tafsir & Tarikh), al-Kindi, Ibn al-Muqaffa'.",
                en = "Abu Hanifa, Hasan al-Basri, Abu Yusuf, al-Shaybani, al-Tabari (Tafsir & Tarikh), al-Kindi.",
                es = "Abu Hanifa, Hasan al-Basri, Abu Yusuf, al-Shaybani, al-Tabari (Tafsir y Tarikh), al-Kindi."
            ),
            manuscriptAndArchitecture = QuadText(
                ar = "المدرسة المستنصرية، مئذنة سامراء الملوية، خطوط ابن مقلة وابن البواب وياقوت المستعصمي في فن الخط العربي.",
                fr = "Médersa Mustansiriya, minaret spiralé de Samarra, réforme calligraphique d'Ibn Muqla, Ibn al-Bawwab et Yaqut.",
                en = "Al-Mustansiriya Madrasa, spiral minaret of Samarra, Arabic calligraphic canons of Ibn Muqla and Yaqut.",
                es = "Madrasa Mustansiriya, minarete espiral de Samarra, cánones caligráficos de Ibn Muqla y Yaqut."
            ),
            sources = QuadText(
                ar = "تاريخ بغداد للخطيب البغدادي · الفهرست لابن النديم · تاريخ الرسل والملوك للطبري",
                fr = "Tarikh Baghdad (al-Khatib al-Baghdadi) · Al-Fihrist (Ibn al-Nadim) · Tarikh at-Tabari",
                en = "Tarikh Baghdad (al-Khatib al-Baghdadi) · Al-Fihrist (Ibn al-Nadim) · Tarikh al-Tabari",
                es = "Tarikh Baghdad (al-Khatib al-Baghdadi) · Al-Fihrist (Ibn al-Nadim) · Tarikh al-Tabari"
            ),
            sourceCoverageStatus = SourceCoverageStatus.DOCUMENTED,
            sourceGapNote = QuadText(
                ar = "مصادر عباسية غزيرة، مع فقدان أجزاء من تراث المكتبات خلال الأحداث التاريخية في القرن السابع الهجري والقرن المعاصر.",
                fr = "Très vaste corpus abbasside, malgré des pertes historiques de bibliothèques médiévales et contemporaines.",
                en = "Vast Abbasid textual heritage, though parts of medieval and modern library collections were lost over centuries.",
                es = "Vasto corpus abasí, aunque parte de las bibliotecas medievales y contemporáneas sufrieron pérdidas."
            ),
        ),

        // 4. Égypte
        WorldHeritageRegion(
            id = "egypt",
            continentGroup = "mena",
            name = QuadText(
                ar = "مصر",
                fr = "Égypte",
                en = "Egypt",
                es = "Egipto"
            ),
            historicalAnchor = QuadText(
                ar = "تأسست الفسطاط سنة ٢٠ هـ / ٦٤١ م وبُني جامع عمرو بن العاص، ثم الجامع الأزهر (٣٥٩ هـ / ٩٧٠ م) ليكون منارة علمية عالمية.",
                fr = "Fondation de Fustat (20 H / 641) et d'Al-Azhar (359 H / 970), devenu un carrefour mondial des sciences islamiques.",
                en = "Founding of Fustat (20 H / 641 CE) and Al-Azhar (359 H / 970 CE), a global landmark of Islamic learning.",
                es = "Fundación de Fustat (20 H / 641 d. C.) y Al-Azhar (359 H / 970 d. C.), faro mundial del saber islámico."
            ),
            scholarlyCenters = QuadText(
                ar = "الجامع الأزهر بالقاهرة، جامع عمرو بن العاص، جامع ابن طولون، الإسكندرية، طنطا، ودار الكتب المصرية.",
                fr = "Université et mosquée Al-Azhar, mosquée 'Amr ibn al-'As, Ibn Tulun, Alexandrie, Tanta, Dar al-Kutub.",
                en = "Al-Azhar Mosque & University, Mosque of 'Amr, Ibn Tulun, Alexandria, Tanta, Egyptian National Library.",
                es = "Mezquita y Universidad de Al-Azhar, Mezquita de Amr, Ibn Tulun, Alejandría, Tanta y Dar al-Kutub."
            ),
            notableScholarsAndWorks = QuadText(
                ar = "الإمام الشافعي في أواخر حياته (الأم)، الليث بن سعد، ابن حجر العسقلاني (فتح الباري)، جلال الدين السيوطي (الإتقان في علوم القرآن).",
                fr = "Imam al-Shafi'i (Al-Umm), al-Layth ibn Sa'd, Ibn Hajar al-'Asqalani (Fath al-Bari), al-Suyuti (Al-Itqan).",
                en = "Imam al-Shafi'i (Al-Umm), al-Layth ibn Sa'd, Ibn Hajar al-'Asqalani (Fath al-Bari), al-Suyuti (Al-Itqan).",
                es = "Imam al-Shafi'i (Al-Umm), al-Layth ibn Sa'd, Ibn Hajar al-'Asqalani (Fath al-Bari), al-Suyuti (Al-Itqan)."
            ),
            manuscriptAndArchitecture = QuadText(
                ar = "عمارة القاهرة الفاطمية والأيوبية والمملوكية، مدرسة السلطان حسن، ومدارس التلاوة القرآنية المصرية المعاصرة.",
                fr = "Architecture fatimide, ayyoubide et mamelouke du Caire, complexe du Sultan Hassan et grande tradition de psalmodie.",
                en = "Fatimid, Ayyubid & Mamluk Cairo monuments, Sultan Hassan complex, and the renowned Egyptian Quran recitation school.",
                es = "Arquitectura fatimí, ayubí y mameluca de El Cairo, complejo del Sultán Hassan y escuela egipcia de recitación."
            ),
            sources = QuadText(
                ar = "المواعظ والاعتبار للمقريزي · حسن المحاضرة للسيوطي · تاريخ الجبرتي",
                fr = "Al-Khitat (al-Maqrizi) · Husn al-Muhadara (al-Suyuti) · Chroniques d'al-Jabarti",
                en = "Al-Khitat (al-Maqrizi) · Husn al-Muhadara (al-Suyuti) · Chronicles of al-Jabarti",
                es = "Al-Khitat (al-Maqrizi) · Husn al-Muhadara (al-Suyuti) · Crónicas de al-Jabarti"
            ),
            sourceCoverageStatus = SourceCoverageStatus.DOCUMENTED,
            sourceGapNote = QuadText(
                ar = "المصادر المكتوبة والأوقاف موثقة بدرجة عالية عبر العصور المختلفة.",
                fr = "Patrimoine écrit et registres de waqf abondamment documentés à travers les époques.",
                en = "Written archives and endowment records are extensively documented across periods.",
                es = "Archivos escritos y registros de waqf ampliamente documentados a lo largo de los siglos."
            ),
        ),

        // 5. Soudan
        WorldHeritageRegion(
            id = "sudan",
            continentGroup = "africa",
            name = QuadText(
                ar = "السودان",
                fr = "Soudan",
                en = "Sudan",
                es = "Sudán"
            ),
            historicalAnchor = QuadText(
                ar = "انتشار الإسلام السلمي عبر التجار والعلماء منذ القرون الأولى، ثم ازدهار سلطنة سنار (١٥٠٤ م) وسلطنة دارفور وانتشار الخلاوي القرآنية.",
                fr = "Diffusion progressive dès le Moyen Âge, puis essor éducatif sous les sultanats de Sennar (1504) et du Darfour via les khalwas.",
                en = "Gradual spread via scholars and traders, flourishing under the Sennar (1504) and Darfur sultanates and khalwa Quranic schools.",
                es = "Difusión gradual desde la Edad Media y auge educativo bajo los sultanatos de Sennar (1504) y Darfur mediante las khalwas."
            ),
            scholarlyCenters = QuadText(
                ar = "خلاوي أم ضواً بان وأبو عشر، سنار، دنقلا العجوز، الفاشر، سواكن، والأبيض.",
                fr = "Khalwas d'Umm Dubban, Sennar, Vieille Dongola, El-Facher, Suakin et El-Obeid.",
                en = "Khalwas of Umm Dubban, Sennar, Old Dongola, El Fasher, Suakin, and El-Obeid.",
                es = "Khalwas de Umm Dubban, Sennar, Vieja Dongola, El Fasher, Suakin y El-Obeid."
            ),
            notableScholarsAndWorks = QuadText(
                ar = "محمد ود ضيف الله (كتاب الطبقات)، الشيخ فرح ود تكتوك، والشيخ الأزهري، مع حفظة القراءات والروايات كالدوري عن أبي عمرو وحفص.",
                fr = "Muhammad Wad Dayfallah (Kitab al-Tabaqat), traditions de mémorisation (hifz) et enseignement des riwayat al-Duri et Hafs.",
                en = "Muhammad Wad Dayfallah (Kitab al-Tabaqat) and strong memorization schools preserving al-Duri 'an Abi 'Amr and Hafs.",
                es = "Muhammad Wad Dayfallah (Kitab al-Tabaqat) y escuelas de memorización que preservan las transmisiones al-Duri y Hafs."
            ),
            manuscriptAndArchitecture = QuadText(
                ar = "ألواح التحفيظ الخشبية، المصاحف المخطوطة بالخط السوداني في دارفور وسنار، وأقدم المساجد في دنقلا العجوز وسواكن.",
                fr = "Tablettes coraniques (alwah), manuscrits de calligraphie soudanaise au Darfour et mosquées anciennes de Dongola et Suakin.",
                en = "Wooden Quranic tablets (alwah), Darfur calligraphic Qurans, and historic mosques of Old Dongola and Suakin.",
                es = "Tablillas coránicas (alwah), manuscritos de caligrafía sudanesa en Darfur y mezquitas históricas de Dongola y Suakin."
            ),
            sources = QuadText(
                ar = "كتاب الطبقات لود ضيف الله · تشحيذ الأذهان للتونسي · دراسات التراث السوداني",
                fr = "Kitab al-Tabaqat (Wad Dayfallah) · Tashhidh al-Adhhan (al-Tunisi) · Études sur le patrimoine soudanais",
                en = "Kitab al-Tabaqat (Wad Dayfallah) · Tashhidh al-Adhhan (al-Tunisi) · Sudanese Heritage Studies",
                es = "Kitab al-Tabaqat (Wad Dayfallah) · Tashhidh al-Adhhan (al-Tunisi) · Estudios del patrimonio sudanés"
            ),
            sourceCoverageStatus = SourceCoverageStatus.PARTIAL_SOURCES,
            sourceGapNote = QuadText(
                ar = "كتاب الطبقات يوثّق أوائل العلماء، بينما تحتاج العديد من المخطوطات العائلية في الخلاوي وأرشيف الخرطوم إلى مزيد من الحفظ والرقمنة.",
                fr = "Les Tabaqat documentent les premiers savants ; de nombreux manuscrits familiaux des khalwas restent non numérisés ou menacés.",
                en = "Early scholars are documented in Tabaqat, while many family khalwa manuscripts remain undigitized or vulnerable.",
                es = "Los primeros eruditos constan en Tabaqat, mientras muchos manuscritos familiares de khalwas siguen sin digitalizar."
            ),
        ),

        // 6. Maghreb
        WorldHeritageRegion(
            id = "maghreb",
            continentGroup = "africa",
            name = QuadText(
                ar = "المغرب الكبير",
                fr = "Maghreb",
                en = "Maghreb",
                es = "Magreb"
            ),
            historicalAnchor = QuadText(
                ar = "تأسيس القيروان سنة ٥٠ هـ / ٦٧٠ م كأول قاعدة علمية، وامتداد المراكز العلمية عبر تونس والجزائر والمغرب وموريتانيا وليبيا.",
                fr = "Fondation de Kairouan (50 H / 670), puis essor des centres savants en Tunisie, Algérie, Maroc, Mauritanie et Libye.",
                en = "Founding of Kairouan (50 H / 670 CE), followed by major scholarly centers across Tunisia, Algeria, Morocco, Mauritania, and Libya.",
                es = "Fundación de Kairuán (50 H / 670 d. C.) y auge de centros eruditos en Túnez, Argelia, Marruecos, Mauritania y Libia."
            ),
            scholarlyCenters = QuadText(
                ar = "جامع عقبة بالقيروان، جامع الزيتونة بتونس، جامع القرويين بفاس (٢٤٥ هـ / ٨٥٩ م)، تلمسان وبجاية، محاظر شنقيط، وغدامس.",
                fr = "Kairouan, Al-Zitouna (Tunis), Al-Qarawiyyin (Fès, 859), Tlemcen et Béjaïa, mahadras de Chinguetti, Ghadamès.",
                en = "Kairouan, Al-Zaytuna (Tunis), Al-Qarawiyyin (Fes, 859), Tlemcen & Bejaia, Chinguetti mahadras, Ghadames.",
                es = "Kairuán, Al-Zituna (Túnez), Al-Qarawiyyin (Fez, 859), Tremecén, Bujía, mahadras de Chingueti y Gadamés."
            ),
            notableScholarsAndWorks = QuadText(
                ar = "الإمام سحنون (المدونة)، ابن أبي زيد القيرواني، القاضي عياض (الشفا)، الشاطبي، ابن خلدون (المقدمة)، المختار بن بونا في شنقيط، وأحمد الونشريسي (المعيار المعرب).",
                fr = "Sahnun (Al-Mudawwana), Qadi 'Iyad, Ibn Khaldun (Al-Muqaddima), al-Wansharisi (Al-Mi'yar), savants des mahadras de Chinguetti.",
                en = "Sahnun (Al-Mudawwana), Qadi 'Iyad, Ibn Khaldun (Al-Muqaddima), al-Wansharisi, Chinguetti scholars.",
                es = "Sahnun (Al-Mudawwana), Qadi 'Iyad, Ibn Jaldún (Al-Muqaddima), al-Wansharisi y eruditos de Chingueti."
            ),
            manuscriptAndArchitecture = QuadText(
                ar = "الخط المغربي والمخطوطات الرقية، رواية ورش وقالون عن نافع، العمارة المرينية والزيانية والحفصية ومكتبات شنقيط الصحراوية.",
                fr = "Calligraphie maghribi sur parchemin, transmission des riwayat Warsh et Qalun, architecture mérinide, zianide et hafside.",
                en = "Maghribi calligraphy on parchment, preservation of Warsh & Qalun riwayat, Marinid, Ziyanid & Hafsid monuments.",
                es = "Caligrafía magrebí en pergamino, transmisión de las riwayat Warsh y Qalun, arquitectura meriní, zianí y hafsí."
            ),
            sources = QuadText(
                ar = "تاريخ ابن خلدون · البيان المغرب لابن عذاري · المعيار المعرب للونشريسي · فهارس القيروان والقرويين وشنقيط",
                fr = "Tarikh Ibn Khaldun · Al-Bayan al-Mughrib · Al-Mi'yar (al-Wansharisi) · Catalogues de Kairouan, Fès et Chinguetti",
                en = "Tarikh Ibn Khaldun · Al-Bayan al-Mughrib · Al-Mi'yar (al-Wansharisi) · Kairouan, Fes & Chinguetti Catalogues",
                es = "Tarikh Ibn Jaldún · Al-Bayan al-Mughrib · Al-Mi'yar (al-Wansharisi) · Catálogos de Kairuán, Fez y Chingueti"
            ),
            sourceCoverageStatus = SourceCoverageStatus.DOCUMENTED,
            sourceGapNote = QuadText(
                ar = "المصادر الأساسية غزيرة، مع بقاء بعض الخزائن الصحراوية الخاصة في جنوب المنطقة قيد الفهرسة.",
                fr = "Sources très documentées ; certaines bibliothèques sahariennes privées demeurent en cours d'inventaire.",
                en = "Well-documented historiography; several private desert libraries remain under ongoing inventory.",
                es = "Fuentes muy documentadas; varias bibliotecas saharianas privadas siguen en proceso de inventario."
            ),
        ),

        // 7. Afrique de l'Ouest
        WorldHeritageRegion(
            id = "west_africa",
            continentGroup = "africa",
            name = QuadText(
                ar = "غرب إفريقيا",
                fr = "Afrique de l'Ouest",
                en = "West Africa",
                es = "África Occidental"
            ),
            historicalAnchor = QuadText(
                ar = "اعتناق ملوك التكرور وكانم برنو ومالي وصونغاي للإسلام منذ القرن ٥ هـ / ١١ م، وبناء مدن علمية كبرى على حوض النيجر.",
                fr = "Essor à partir du XIe s. dans les empires du Takrour, Kanem-Bornou, Mali et Songhaï, avec de grands foyers universitaires.",
                en = "Flourished from the 11th c. CE across Takrur, Kanem-Bornu, Mali, and Songhai empires with major centers of scholarship.",
                es = "Auge desde el siglo XI en los imperios de Takrur, Kanem-Bornu, Malí y Songhai con grandes centros universitarios."
            ),
            scholarlyCenters = QuadText(
                ar = "تمبكتو (جامع سنكوري)، جيني، جاو، كانو، كاتسينا، سوكوتو، طوبى، بير تندو (فوتا جالون).",
                fr = "Tombouctou (Sankoré), Djenné, Gao, Kano, Katsina, Sokoto, Touba, centres du Fouta-Djalon et Fouta-Toro.",
                en = "Timbuktu (Sankore), Djenne, Gao, Kano, Katsina, Sokoto, Touba, Futa Jallon & Futa Toro.",
                es = "Tombuctú (Sankoré), Yenné, Gao, Kano, Katsina, Sokoto, Touba y centros del Futa Yalon."
            ),
            notableScholarsAndWorks = QuadText(
                ar = "أحمد بابا التمبكتي (نيل الابتهاج)، عبد الرحمن السعدي (تاريخ السودان)، محمود كعت (تاريخ الفتاش)، عثمان بن فودي وأسماء بنت فودي، والشيخ أحمدو بامبا.",
                fr = "Ahmad Baba de Tombouctou (Nayl al-Ibtihaj), al-Sa'di (Tarikh al-Sudan), Mahmud Kati, Usman dan Fodio, Nana Asma'u.",
                en = "Ahmad Baba of Timbuktu, al-Sa'di (Tarikh al-Sudan), Mahmud Kati (Tarikh al-Fattash), Usman dan Fodio, Nana Asma'u.",
                es = "Ahmad Baba de Tombuctú, al-Sa'di (Tarikh al-Sudan), Mahmud Kati, Usman dan Fodio y Nana Asma'u."
            ),
            manuscriptAndArchitecture = QuadText(
                ar = "مئات الآلاف من مخطوطات تمبكتو بالخط السوداني والعجمي، والعمارة الطينية في جامع جيني الكبير وسنكوري وأغاديز.",
                fr = "Centaines de milliers de manuscrits de Tombouctou (graphies sudani et ajami), architecture en banco de Djenné, Sankoré et Agadez.",
                en = "Hundreds of thousands of Timbuktu manuscripts (Sudani & Ajami scripts) and earthen mosque architecture of Djenne and Agadez.",
                es = "Cientos de miles de manuscritos de Tombuctú (escrituras sudani y ajami) y arquitectura de adobe de Yenné y Agadez."
            ),
            sources = QuadText(
                ar = "تاريخ السودان للسعدي · تاريخ الفتاش لابن المختار · معجم أحمد بابا التمبكتي · رحلة ابن بطوطة",
                fr = "Tarikh al-Sudan (al-Sa'di) · Tarikh al-Fattash · Œuvres d'Ahmad Baba · Rihla d'Ibn Battuta",
                en = "Tarikh al-Sudan (al-Sa'di) · Tarikh al-Fattash · Ahmad Baba · Rihla of Ibn Battuta",
                es = "Tarikh al-Sudan (al-Sa'di) · Tarikh al-Fattash · Ahmad Baba · Rihla de Ibn Battuta"
            ),
            sourceCoverageStatus = SourceCoverageStatus.PARTIAL_SOURCES,
            sourceGapNote = QuadText(
                ar = "تواريخ تمبكتو وسوكوتو موثقة، بينما تبقى عشرات الآلاف من المخطوطات العجمية والشفهية قيد الحفظ والترجمة.",
                fr = "Les chroniques de Tombouctou et Sokoto sont établies, mais des milliers de manuscrits ajami attendent encore édition et traduction.",
                en = "Timbuktu and Sokoto chronicles are well known, yet thousands of Ajami manuscripts still await conservation and translation.",
                es = "Las crónicas de Tombuctú y Sokoto están documentadas, pero miles de manuscritos ajami aún esperan edición y traducción."
            ),
        ),

        // 8. Afrique de l'Est
        WorldHeritageRegion(
            id = "east_africa",
            continentGroup = "africa",
            name = QuadText(
                ar = "شرق إفريقيا",
                fr = "Afrique de l'Est",
                en = "East Africa",
                es = "África Oriental"
            ),
            historicalAnchor = QuadText(
                ar = "من أقدم مناطق الاتصال الإسلامي عبر الهجرة إلى الحبشة (قبل الهجرة النبوية)، ثم حضارة الساحل السواحيلي وهَرَر منذ القرن ٢-٣ هـ.",
                fr = "Liaison historique dès l'émigration vers l'Abyssinie, puis essor des cités swahilies et de Harar dès le IXe–Xe s.",
                en = "Rooted in early ties from the Hijrah to Abyssinia, later flourishing across Swahili coastal city-states and Harar.",
                es = "Arraigada desde la emigración a Abisinia, y floreciente luego en las ciudades-estado suajilis y Harar."
            ),
            scholarlyCenters = QuadText(
                ar = "هرر جوغول بإثيوبيا، زيلع ومقديشو وبراوة، لامو ومومباسا، كيلوا كيسيواني، زنجبار، وجزر القمر.",
                fr = "Harar Jugol (Éthiopie), Zeila, Mogadiscio, Brava, Lamu, Mombasa, Kilwa Kisiwani, Zanzibar et Comores.",
                en = "Harar Jugol (Ethiopia), Zeila, Mogadishu, Brava, Lamu, Mombasa, Kilwa Kisiwani, Zanzibar, and Comoros.",
                es = "Harar Jugol (Etiopía), Zeila, Mogadiscio, Brava, Lamu, Mombasa, Kilwa Kisiwani, Zanzíbar y Comoras."
            ),
            notableScholarsAndWorks = QuadText(
                ar = "الشيخ أويس البراوي، عبد الله بن علوي الحداد في تقاليد الساحل، علماء هَرَر والشيخ الأمين المزروعي في مومباسا، والقصائد الدينية السواحيلية (الأوتينزي).",
                fr = "Shaykh Uways al-Barawi, Shaykh al-Amin al-Mazrui (Mombasa), savants de Harar et poésie classique swahilie (Utenzi).",
                en = "Shaykh Uways al-Barawi, Shaykh al-Amin al-Mazrui (Mombasa), scholars of Harar, and classical Swahili Utenzi literature.",
                es = "Shaykh Uways al-Barawi, Shaykh al-Amin al-Mazrui (Mombasa), eruditos de Harar y poesía clásica suajili Utenzi."
            ),
            manuscriptAndArchitecture = QuadText(
                ar = "مساجد المرجان في كيلوا ولامو وشانغا، ٨٢ مسجداً تاريخياً داخل أسوار هَرَر، والمخطوطات السواحيلية والأمهرية بحرف عربي.",
                fr = "Mosquées en corail de Kilwa et Lamu, 82 mosquées historiques à Harar, manuscrits swahilis et harari en écriture arabe.",
                en = "Coral-stone mosques of Kilwa and Lamu, 82 historic mosques in Harar, Arabic-script Swahili and Harari manuscripts.",
                es = "Mezquitas de piedra coralina en Kilwa y Lamu, 82 mezquitas históricas en Harar y manuscritos suajilis en grafía árabe."
            ),
            sources = QuadText(
                ar = "رحلة ابن بطوطة (كيلوا ومقديشو) · تحفة الزمان في فتح الحبشة · أرشيف لامو وزنجبار الوطني",
                fr = "Rihla d'Ibn Battuta (Kilwa, Mogadiscio) · Futuh al-Habasha · Archives nationales de Zanzibar et Lamu",
                en = "Rihla of Ibn Battuta (Kilwa, Mogadishu) · Futuh al-Habasha · Zanzibar & Lamu Archives",
                es = "Rihla de Ibn Battuta · Futuh al-Habasha · Archivos nacionales de Zanzíbar y Lamu"
            ),
            sourceCoverageStatus = SourceCoverageStatus.PARTIAL_SOURCES,
            sourceGapNote = QuadText(
                ar = "الأدبيات الساحلية وأرشيف زنجبار وهَرَر معروفة، لكن كثيراً من الحوليات الأثرية السواحيلية المبكرة فُقد أو لم يُحقَّق بالكامل.",
                fr = "Zanzibar, Lamu et Harar sont bien attestés, mais de nombreuses chroniques swahilies anciennes restent lacunaires.",
                en = "Zanzibar, Lamu, and Harar have rich records, though many early Swahili coastal chronicles survive only fragmentarily.",
                es = "Zanzíbar, Lamu y Harar están bien documentados, pero varias crónicas suajilis antiguas se conservan de forma fragmentaria."
            ),
        ),

        // 9. Afrique australe
        WorldHeritageRegion(
            id = "southern_africa",
            continentGroup = "africa",
            name = QuadText(
                ar = "جنوب إفريقيا",
                fr = "Afrique australe",
                en = "Southern Africa",
                es = "África Austral"
            ),
            historicalAnchor = QuadText(
                ar = "توطّد الوجود الإسلامي في القرن ١٧-١٨ م مع العلماء المنفيين من الأرخبيل الإندونيسي وشبه القارة الهندية إلى رأس الرجاء الصالح، إضافة إلى السواحل الموزمبيقية.",
                fr = "Implantation documentée aux XVIIe–XVIIIe s. avec les savants exilés d'Insulinde vers Le Cap, ainsi que le littoral mozambicain.",
                en = "Documented presence from the 17th–18th centuries via exiled scholars from Southeast Asia to Cape Town and coastal Mozambique.",
                es = "Presencia documentada desde los siglos XVII–XVIII con eruditos exiliados del sudeste asiático en Ciudad del Cabo y Mozambique."
            ),
            scholarlyCenters = QuadText(
                ar = "حي بوكاب ومسجد الأول في كيب تاون، جزيرة موزمبيق، ديربان، جوهانسبرغ، وبلانتاير بمالاوي.",
                fr = "Bo-Kaap et mosquée Auwal au Cap (1794), île de Mozambique, Durban, Johannesburg, Blantyre.",
                en = "Bo-Kaap & Auwal Mosque (Cape Town, 1794), Island of Mozambique, Durban, Johannesburg, Blantyre.",
                es = "Bo-Kaap y Mezquita Auwal (Ciudad del Cabo, 1794), Isla de Mozambique, Durban, Johannesburgo."
            ),
            notableScholarsAndWorks = QuadText(
                ar = "الشيخ يوسف المقاساري (القرن ١٧ م)، توان غورو (الإمام عبد الله قاضي عبد السلام) الذي كتب المصحف من الذاكرة وأسس أول مدرسة بالكيب، وأبو بكر أفندي.",
                fr = "Shaykh Yusuf de Makassar, Tuan Guru (auteur d'un Mushaf de mémoire et fondateur d'école au Cap), Abu Bakr Effendi (Bayan al-Din).",
                en = "Shaykh Yusuf of Makassar, Tuan Guru (who wrote the Quran from memory in Cape Town), and Abu Bakr Effendi (Bayan al-Din).",
                es = "Shaykh Yusuf de Makassar, Tuan Guru (copió el Corán de memoria en El Cabo) y Abu Bakr Effendi."
            ),
            manuscriptAndArchitecture = QuadText(
                ar = "مسجد الأول التاريخي بكيب تاون (١٧٩٤ م)، المخطوطات الماليزية والعربية-الأفريكانية بحرف جاوي/عربي، ومساجد الساحل الشمالي لموزمبيق.",
                fr = "Mosquée Auwal du Cap (1794), manuscrits arabo-afrikaans (script arabe), mosquées historiques du nord du Mozambique.",
                en = "Auwal Mosque (1794), Arabic-Afrikaans manuscripts (Ajami/Jawi script), and historic mosques of northern Mozambique.",
                es = "Mezquita Auwal (1794), manuscritos árabe-afrikáans en grafía árabe y mezquitas históricas del norte de Mozambique."
            ),
            sources = QuadText(
                ar = "أرشيف الكيب التاريخي · مخطوطات توان غورو (مجموعة مسجد الأول) · دراسات التراث الإسلامي بجنوب إفريقيا",
                fr = "Archives historiques du Cap · Manuscrits de Tuan Guru (Mosquée Auwal) · Études de Bo-Kaap",
                en = "Cape Town Historical Archives · Tuan Guru Manuscripts (Auwal Mosque) · South African Muslim Heritage Studies",
                es = "Archivos históricos de Ciudad del Cabo · Manuscritos de Tuan Guru · Estudios del patrimonio de Bo-Kaap"
            ),
            sourceCoverageStatus = SourceCoverageStatus.PARTIAL_SOURCES,
            sourceGapNote = QuadText(
                ar = "تراث كيب تاون وبوكاب موثق، بينما لا تزال العديد من سجلات الجماعات الساحلية في موزمبيق وزيمبابوي ومالاوي ناقصة الفهرسة.",
                fr = "Le Cap est bien documenté ; plusieurs archives communautaires du Mozambique, Malawi et Zimbabwe nécessitent des recherches primaires.",
                en = "Cape Town heritage is documented, whereas many community archives in Mozambique, Malawi, and Zimbabwe remain under-researched.",
                es = "El patrimonio de Ciudad del Cabo está documentado; muchos archivos de Mozambique y Malaui requieren mayor investigación."
            ),
        ),

        // 10. Turquie
        WorldHeritageRegion(
            id = "turkey",
            continentGroup = "eurasia",
            name = QuadText(
                ar = "تركيا والأناضول",
                fr = "Turquie (Anatolie & Thrace)",
                en = "Turkey (Anatolia & Thrace)",
                es = "Turquía (Anatolia y Tracia)"
            ),
            historicalAnchor = QuadText(
                ar = "ترسّخت الحضارة الإسلامية في الأناضول مع السلاجقة (قونية، سيواس، قيصري منذ القرن ٥ هـ / ١١ م) ثم إسطنبول وبورصة وأدرنة في العهد العثماني.",
                fr = "Rayonnement seldjoukide en Anatolie dès le XIe s. (Konya, Sivas), puis apogée ottoman à Bursa, Edirne et Istanbul.",
                en = "Seljuk foundation in 11th-century Anatolia (Konya, Sivas) followed by Ottoman centers in Bursa, Edirne, and Istanbul.",
                es = "Asentamiento selyúcida en Anatolia desde el s. XI (Konya, Sivas) seguido del esplendor otomano en Bursa, Edirne y Estambul."
            ),
            scholarlyCenters = QuadText(
                ar = "قونية، بورصة، أدرنة، كليات الفاتح والسليمانية بإسطنبول، ومكتبة السليمانية للمخطوطات.",
                fr = "Konya, Bursa, Edirne, complexes Fatih et Süleymaniye à Istanbul, et Bibliothèque Süleymaniye.",
                en = "Konya, Bursa, Edirne, Fatih & Suleymaniye complexes in Istanbul, and the Suleymaniye Manuscript Library.",
                es = "Konya, Bursa, Edirne, complejos Fatih y Süleymaniye en Estambul y Biblioteca de Manuscritos Süleymaniye."
            ),
            notableScholarsAndWorks = QuadText(
                ar = "صدر الدين القونوي، مولى خسرو، كمال باشا زاده، أبو السعود أفندي، طاشكبري زاده (مفتاح السعادة)، حاجي خليفة (كشف الظنون)، والمفسر حمدي يازر.",
                fr = "Sadr al-Din al-Qunawi, Abu al-Su'ud Effendi, Tashköprüzade, Katip Çelebi (Kashf al-Zunun), Hamdi Yazır.",
                en = "Sadr al-Din al-Qunawi, Ebussuud Effendi, Katip Celebi (Kashf al-Zunun), Elmalili Hamdi Yazir.",
                es = "Sadr al-Din al-Qunawi, Ebussuud Effendi, Katip Çelebi (Kashf al-Zunun) y Hamdi Yazır."
            ),
            manuscriptAndArchitecture = QuadText(
                ar = "عمارة المعمار سنان (السليمانية والسليمية بأدرنة)، الجوامع السلجوقية، والخطاطون حمد الله الأماسي والحافظ عثمان، وتخزين أكبر مجموعة مخطوطات إسلامية في مكتبة السليمانية.",
                fr = "Architecture de Mimar Sinan (Süleymaniye, Selimiye), portails seldjoukides, calligraphie de Şeyh Hamdullah et Hafız Osman.",
                en = "Mimar Sinan's mosques (Suleymaniye, Selimiye), Seljuk madrasas, calligraphic schools of Seyh Hamdullah & Hafiz Osman.",
                es = "Arquitectura de Mimar Sinan (Süleymaniye, Selimiye), madrasas selyúcidas y caligrafía de Şeyh Hamdullah y Hafız Osman."
            ),
            sources = QuadText(
                ar = "الشقائق النعمانية لطاشكبري زاده · كشف الظنون لحاجي خليفة · فهارس مكتبة السليمانية بإسطنبول",
                fr = "Al-Shaqa'iq al-Nu'maniyya · Kashf al-Zunun (Katip Çelebi) · Catalogues de la Süleymaniye",
                en = "Al-Shaqa'iq al-Nu'maniyya · Kashf al-Zunun (Katip Celebi) · Suleymaniye Library Catalogues",
                es = "Al-Shaqa'iq al-Nu'maniyya · Kashf al-Zunun (Katip Çelebi) · Catálogos de la Biblioteca Süleymaniye"
            ),
            sourceCoverageStatus = SourceCoverageStatus.DOCUMENTED,
            sourceGapNote = QuadText(
                ar = "السجلات الوقفية والفهارس العثمانية والسلجوقية محفوظة ومحققة إلى حد كبير في إسطنبول وأنقرة.",
                fr = "Archives de waqf et catalogues manuscrits largement conservés et recensés.",
                en = "Waqf registers and manuscript catalogues are extensively preserved and indexed.",
                es = "Los registros de waqf y catálogos de manuscritos están ampliamente conservados e inventariados."
            ),
        ),

        // 11. Balkans
        WorldHeritageRegion(
            id = "balkans",
            continentGroup = "eurasia",
            name = QuadText(
                ar = "البلقان",
                fr = "Balkans",
                en = "Balkans",
                es = "Balcanes"
            ),
            historicalAnchor = QuadText(
                ar = "حضور تاريخي منذ القرون الوسطى عبر اتصالات البحر الأسود ثم ترسّخ المؤسسات التعليمية والوقوفات في البوسنة وألبانيا وكوسوفو ومقدونيا منذ القرن ١٥ م.",
                fr = "Présence médiévale suivie d'un vaste réseau de waqf, mosquées et bibliothèques dès le XVe s. en Bosnie, Albanie, Kosovo et Macédoine.",
                en = "Medieval contacts followed by enduring waqf foundations, mosques, and libraries from the 15th c. across Bosnia, Albania, Kosovo, and North Macedonia.",
                es = "Presencia medieval seguida de una red duradera de waqf, mezquitas y bibliotecas desde el s. XV en Bosnia, Albania y Kosovo."
            ),
            scholarlyCenters = QuadText(
                ar = "مكتبة الغازي خسرو بك بسراييفو (١٥٣٧ م)، موستار، بريزرن، إسكوبية، بيتولا، وتيرانا.",
                fr = "Bibliothèque Gazi Husrev-beg à Sarajevo (1537), Mostar, Prizren, Skopje, Berat, Shkodra.",
                en = "Gazi Husrev-beg Library in Sarajevo (1537), Mostar, Prizren, Skopje, Berat, and Shkodra.",
                es = "Biblioteca Gazi Husrev-beg en Sarajevo (1537), Mostar, Prizren, Skopie, Berat y Shkodra."
            ),
            notableScholarsAndWorks = QuadText(
                ar = "حسن كافي الأقحصاري (أصول الحكم في نظام العالم)، إبراهيم بيغوفيتش، محمد خانجي البوسنوي، وترجمات القرآن الكريم المبكرة بالبوسنية والألبانية.",
                fr = "Hasan Kafi Prusčak (Al-Aqhisari), Mehmed Handžić, et traditions littéraires aljamiado en bosnien et albanais.",
                en = "Hasan Kafi Pruscak (al-Aqhisari), Mehmed Handzic, and Balkan Aljamiado literature in Bosnian and Albanian.",
                es = "Hasan Kafi Pruscak (al-Aqhisari), Mehmed Handžić y literatura aljamiada en bosnio y albanés."
            ),
            manuscriptAndArchitecture = QuadText(
                ar = "جامع الغازي خسرو بك بسراييفو، جامع علي باشا، المسجد الملون في تيتوفو، الجسور الوقفية في موستار وفيشغراد، ومخطوطات الغازي خسرو بك.",
                fr = "Mosquée Gazi Husrev-beg, Mosquée Peinte de Tetovo, ponts de Mostar et Višegrad, fonds manuscrits de Sarajevo.",
                en = "Gazi Husrev-beg Mosque, Painted Mosque of Tetovo, Mostar Bridge endowments, and Sarajevo manuscript collections.",
                es = "Mezquita Gazi Husrev-beg, Mezquita Pintada de Tetovo, puentes de Mostar y colección de manuscritos de Sarajevo."
            ),
            sources = QuadText(
                ar = "فهارس مكتبة الغازي خسرو بك بسراييفو · مؤلفات حسن كافي الأقحصاري · موسوعة التراث البلقاني",
                fr = "Catalogues de la Bibliothèque Gazi Husrev-beg (Sarajevo) · Œuvres de Hasan Kafi · Archives ottomanes des Balkans",
                en = "Gazi Husrev-beg Library Catalogues (Sarajevo) · Works of Hasan Kafi · Balkan Ottoman Archives",
                es = "Catálogos de la Biblioteca Gazi Husrev-beg (Sarajevo) · Obras de Hasan Kafi · Archivos de los Balcanes"
            ),
            sourceCoverageStatus = SourceCoverageStatus.PARTIAL_SOURCES,
            sourceGapNote = QuadText(
                ar = "مكتبة الغازي خسرو بك بسراييفو محفوظة ومفهرسة، بينما تضررت أو فُقدت عدة أرشيفات إقليمية خلال حروب التسعينيات.",
                fr = "Le fonds Gazi Husrev-beg est bien catalogué, mais plusieurs archives locales de Bosnie et du Kosovo ont subi des destructions.",
                en = "Sarajevo's Gazi Husrev-beg collection is catalogued, though several regional archives suffered destruction in late-20th-century wars.",
                es = "La colección de Sarajevo está catalogada, aunque varios archivos regionales sufrieron destrucciones a finales del siglo XX."
            ),
        ),

        // 12. Caucase
        WorldHeritageRegion(
            id = "caucasus",
            continentGroup = "eurasia",
            name = QuadText(
                ar = "القوقاز",
                fr = "Caucase",
                en = "Caucasus",
                es = "Cáucaso"
            ),
            historicalAnchor = QuadText(
                ar = "من أقدم المناطق الإسلامية خارج الجزيرة العربية بفتح باب الأبواب (دربند) سنة ٢٢ هـ / ٦٤٣ م، واستمراره مركزاً علمياً في داغستان والشيشان وأذربيجان.",
                fr = "Présence dès le Ier s. H avec l'ouverture de Derbent (22 H / 643), formant un pôle durable au Daghestan, en Tchétchénie et en Azerbaïdjan.",
                en = "Entered Islamic history in 22 H / 643 CE at Derbent (Bab al-Abwab), flourishing across Dagestan, Chechnya, and Azerbaijan.",
                es = "Presencia desde el s. I H en Derbent (22 H / 643 d. C.), consolidando centros de saber en Daguestán, Chechenia y Azerbaiyán."
            ),
            scholarlyCenters = QuadText(
                ar = "دربند (أقدم مسجد في روسيا والقوقاز)، غازي قمق، أخوشا، باكو، شماخى، وغروزني.",
                fr = "Derbent (mosquée Juma du VIIIe s.), Koumoukh, Akoucha, Bakou, Chamakhi et Grozny.",
                en = "Derbent (historic 8th-c. Juma Mosque), Kumukh, Akusha, Baku, Shamakhi, and Grozny.",
                es = "Derbent (mezquita Juma del siglo VIII), Kumukh, Akusha, Bakú, Shamaji y Grozni."
            ),
            notableScholarsAndWorks = QuadText(
                ar = "شعبان القوبودي، داود الأوسيشي، حسن الأفندي الألكداري (آثار داغستان)، محمد طاهر القراخي، وجمال الدين الغازي قمقي، وإنتاج علمي واسع بالعربية والأوارية والتركية.",
                fr = "Hasan al-Alqadari (Athar-i Dagestan), Muhammad Tahir al-Qarakhi, savants arabophones du Daghestan et poètes d'Azerbaïdjan.",
                en = "Hasan al-Alqadari (Athar-i Dagestan), Muhammad Tahir al-Qarakhi, Dagestani Arabic-language jurists, and Azerbaijani scholars.",
                es = "Hasan al-Alqadari (Athar-i Dagestan), Muhammad Tahir al-Qarakhi y eruditos del Daguestán y Azerbaiyán."
            ),
            manuscriptAndArchitecture = QuadText(
                ar = "الجامع الكبير بدربند، المدارس الجبلية في داغستان، مساجد باكو التاريخية وشماخى، وآلاف المخطوطات العربية المحفوظة في البيوت والمكتبات القوقازية.",
                fr = "Grande Mosquée de Derbent, madrasas montagnardes, patrimoine de Bakou et Shamakhi, et riches bibliothèques arabes familiales.",
                en = "Great Mosque of Derbent, mountain madrasas, monuments of Baku & Shamakhi, and family Arabic manuscript libraries.",
                es = "Gran Mezquita de Derbent, madrasas de montaña, monumentos de Bakú y Shamaji y bibliotecas árabes familiares."
            ),
            sources = QuadText(
                ar = "فتوح البلدان للبلاذري (ذكر دربند) · آثار داغستان لحسن الألكداري · دراسات مخطوطات داغستان",
                fr = "Futuh al-Buldan (Derbent) · Athar-i Dagestan (al-Alqadari) · Études sur les manuscrits du Daghestan",
                en = "Futuh al-Buldan (Derbent) · Athar-i Dagestan (al-Alqadari) · Dagestan Manuscript Studies",
                es = "Futuh al-Buldan (Derbent) · Athar-i Dagestan (al-Alqadari) · Estudios sobre manuscritos de Daguestán"
            ),
            sourceCoverageStatus = SourceCoverageStatus.PARTIAL_SOURCES,
            sourceGapNote = QuadText(
                ar = "تُعرف تاريخية دربند وداغستان، لكن كثيراً من المخطوطات القبلية والمحلية المخبأة خلال الحقبة السوفيتية لا تزال قيد التحقيق.",
                fr = "Nombreux manuscrits conservés en famille durant la période soviétique sont encore en cours d'inventaire et d'édition.",
                en = "Many Arabic manuscripts preserved privately through the Soviet era are still being catalogued and edited.",
                es = "Numerosos manuscritos conservados en familias durante la era soviética siguen en fase de catalogación."
            ),
        ),

        // 13. Iran
        WorldHeritageRegion(
            id = "iran",
            continentGroup = "asia",
            name = QuadText(
                ar = "إيران",
                fr = "Iran (Perse)",
                en = "Iran (Persia)",
                es = "Irán (Persia)"
            ),
            historicalAnchor = QuadText(
                ar = "دخلت الإسلام في عهد الخلافة الراشدة، وأنجبت حواضر كبرى في نيسابور والري وأصفهان وشيراز وقم وطوس أثرت في العلوم الإسلامية كلها.",
                fr = "Intégrée au Ier s. H, foyer majeur de sciences islamiques, philosophie, poésie et arts à Nishapur, Rayy, Ispahan, Chiraz et Qom.",
                en = "Entered Islamic history in the 1st c. H, producing major scholarly traditions in Nishapur, Rayy, Isfahan, Shiraz, Tus, and Qom.",
                es = "Integrada en el s. I H, gran foco de ciencias islámicas, filosofía, poesía y artes en Nishapur, Rayy, Isfahán, Shiraz y Qom."
            ),
            scholarlyCenters = QuadText(
                ar = "نيسابور، طوس، الري، أصفهان، شيراز، قم، مشهد، وتبريز.",
                fr = "Nishapur, Tus, Rayy, Ispahan, Chiraz, Qom, Mashhad et Tabriz.",
                en = "Nishapur, Tus, Rayy, Isfahan, Shiraz, Qom, Mashhad, and Tabriz.",
                es = "Nishapur, Tus, Rayy, Isfahán, Shiraz, Qom, Mashhad y Tabriz."
            ),
            notableScholarsAndWorks = QuadText(
                ar = "مسلم بن الحجاج النيسابوري، إمام الحرمين الجويني، أبو حامد الغزالي (إحياء علوم الدين)، الفخر الرازي (التفسير الكبير)، الشيخ الصدوق، العلامة الحلي، والشيرازي وسعدي وحافظ.",
                fr = "Imam Muslim, al-Juwayni, al-Ghazali (Ihya'), Fakhr al-Din al-Razi, al-Saduq, al-Hilli, Saadi et Hafez.",
                en = "Imam Muslim of Nishapur, al-Juwayni, al-Ghazali, Fakhr al-Din al-Razi, al-Saduq, al-Hilli, Saadi, and Hafez.",
                es = "Imam Muslim de Nishapur, al-Juwayni, al-Ghazali, Fakhr al-Din al-Razi, al-Saduq, Saadi y Hafez."
            ),
            manuscriptAndArchitecture = QuadText(
                ar = "مساجد أصفهان وشيراز، خط النستعليق وفنون التذهيب والزليج الفارسي، ومكتبات المخطوطات في طهران وقم ومشهد.",
                fr = "Mosquées d'Ispahan et Chiraz, calligraphie nasta'liq, enluminure, et vastes fonds manuscrits à Qom, Mashhad et Téhéran.",
                en = "Mosques of Isfahan and Shiraz, Nasta'liq calligraphy, illumination arts, and manuscript libraries of Qom and Mashhad.",
                es = "Mezquitas de Isfahán y Shiraz, caligrafía nasta'liq, iluminación y bibliotecas manuscritas de Qom y Mashhad."
            ),
            sources = QuadText(
                ar = "تاريخ نيسابور للحاكم · وفيات الأعيان لابن خلكان · سير أعلام النبلاء للذهبي · فهرس مكتبة آستان قدس رضوي",
                fr = "Tarikh Nishapur (al-Hakim) · Wafayat al-A'yan (Ibn Khallikan) · Siyar A'lam al-Nubala · Catalogues de Mashhad et Qom",
                en = "Tarikh Nishapur · Wafayat al-A'yan · Siyar A'lam al-Nubala · Mashhad & Qom Manuscript Catalogues",
                es = "Tarikh Nishapur · Wafayat al-A'yan · Siyar A'lam al-Nubala · Catálogos de Mashhad y Qom"
            ),
            sourceCoverageStatus = SourceCoverageStatus.DOCUMENTED,
            sourceGapNote = QuadText(
                ar = "المصادر الكلاسيكية والفهارس المكتبية موثقة بتوسع عبر المدارس الفكرية المتنوعة في الإقليم.",
                fr = "Sources classiques et catalogues de manuscrits abondants à travers les différentes écoles de la région.",
                en = "Abundant classical sources and manuscript catalogues across the region's diverse scholarly traditions.",
                es = "Abundantes fuentes clásicas y catálogos manuscritos en las diversas tradiciones de la región."
            ),
        ),

        // 14. Asie centrale
        WorldHeritageRegion(
            id = "central_asia",
            continentGroup = "asia",
            name = QuadText(
                ar = "آسيا الوسطى",
                fr = "Asie centrale (Mawarannahr)",
                en = "Central Asia (Transoxiana)",
                es = "Asia Central (Transoxiana)"
            ),
            historicalAnchor = QuadText(
                ar = "حواضر ما وراء النهر وخراسان الشرقية منذ القرن الأول الهجري، وأحد أعظم مراكز الحديث والفقه والفلك والطب في التاريخ الإسلامي.",
                fr = "Terres de Transoxiane dès le Ier s. H ; berceau majeur des sciences du hadith, du fiqh, des mathématiques et de l'astronomie.",
                en = "Transoxiana from the 1st c. H onward; one of Islamic civilization's foremost centers of hadith, fiqh, astronomy, and medicine.",
                es = "Transoxiana desde el s. I H; uno de los principales centros de hadiz, fiqh, astronomía y medicina de la historia islámica."
            ),
            scholarlyCenters = QuadText(
                ar = "بخارى، سمرقند، مرو، ترمذ، بلخ، خوارزم، طشقند، وأوش.",
                fr = "Boukhara, Samarcande, Merv, Termez, Khiva (Khwarezm), Tachkent et Och.",
                en = "Bukhara, Samarkand, Merv, Termez, Khiva (Khwarazm), Tashkent, and Osh.",
                es = "Bujará, Samarcanda, Merv, Termez, Jiva (Jorezm), Taskent y Osh."
            ),
            notableScholarsAndWorks = QuadText(
                ar = "الإمام البخاري (الجامع الصحيح)، الإمام الترمذي، أبو منصور الماتريدي، الخوارزمي (الجبر)، البيروني، ابن سينا (القانون في الطب)، والمرغيناني (الهداية).",
                fr = "Imam al-Bukhari, al-Tirmidhi, al-Maturidi, al-Khwarizmi, al-Biruni, Ibn Sina (Avicenne), al-Marghinani (Al-Hidaya).",
                en = "Imam al-Bukhari, al-Tirmidhi, al-Maturidi, al-Khwarizmi, al-Biruni, Ibn Sina, and al-Marghinani (Al-Hidayah).",
                es = "Imam al-Bujari, al-Tirmidhi, al-Maturidi, al-Juarismi, al-Biruni, Ibn Sina y al-Marghinani (Al-Hidaya)."
            ),
            manuscriptAndArchitecture = QuadText(
                ar = "ميدان ريغستان ومدارس سمرقند، منارة كاليان ببخارى، مرصد أولغ بك، ومصحف سمرقند العثماني المخطوط في طشقند.",
                fr = "Régistan de Samarcande, complexe Poi Kalon de Boukhara, observatoire d'Ulugh Beg et célèbre Mushaf ancien conservé à Tachkent.",
                en = "Registan of Samarkand, Po-i-Kalyan in Bukhara, Ulugh Beg Observatory, and historic Parchment Mushaf in Tashkent.",
                es = "Registán de Samarcanda, Po-i-Kalyan en Bujará, observatorio de Ulugh Beg y célebre Mushaf antiguo en Taskent."
            ),
            sources = QuadText(
                ar = "الأنساب للسمعاني · تاريخ بخارى للنرشخي · معجم البلدان لياقوت · آثار الباقية للبيروني",
                fr = "Al-Ansab (al-Sam'ani) · Histoire de Boukhara (al-Narshakhi) · Al-Athar al-Baqiya (al-Biruni)",
                en = "Al-Ansab (al-Sam'ani) · History of Bukhara (al-Narshakhi) · Chronology of Ancient Nations (al-Biruni)",
                es = "Al-Ansab (al-Sam'ani) · Historia de Bujará (al-Narshakhi) · Obras de al-Biruni"
            ),
            sourceCoverageStatus = SourceCoverageStatus.DOCUMENTED,
            sourceGapNote = QuadText(
                ar = "التراث المخطوط والعلمي موثق عالمياً، مع بقاء أجزاء من أرشيفات القرن العشرين والخانقاهات قيد الجرد المحلي.",
                fr = "Patrimoine classique reconnu mondialement ; certaines archives du XXe s. restent en cours d'inventaire local.",
                en = "Classical scholarly legacy is richly documented; selected 20th-century local archives are still under inventory.",
                es = "El legado clásico está ampliamente documentado; algunos archivos locales del siglo XX siguen en inventario."
            ),
        ),

        // 15. Asie du Sud
        WorldHeritageRegion(
            id = "south_asia",
            continentGroup = "asia",
            name = QuadText(
                ar = "جنوب آسيا",
                fr = "Asie du Sud",
                en = "South Asia",
                es = "Asia del Sur"
            ),
            historicalAnchor = QuadText(
                ar = "من سواحل كيرالا والسند (٩٢ هـ / ٧١١ م) إلى دلهي ولاهور ودكا، تشكّل أحد أكبر التجمعات العلمية والشعرية والثقافية في العالم الإسلامي.",
                fr = "Présence dès le VIIe–VIIIe s. au Kerala et au Sind (711), puis grands centres d'érudition à Delhi, Lahore, Deoband, Lucknow et Dacca.",
                en = "From 7th–8th century Kerala and Sindh (711 CE) to Delhi, Lahore, Deoband, Lucknow, and Dhaka—one of the world's largest Islamic scholarly regions.",
                es = "Desde el siglo VII–VIII en Kerala y Sind (711 d. C.) hasta Delhi, Lahore, Deoband, Lucknow y Daca."
            ),
            scholarlyCenters = QuadText(
                ar = "المنصورة بالسند، ملتان، لاهور، دلهي، ديوبند، لكنو (ندوة العلماء)، بريلي، حيدرآباد، دكا، ومالابار بكيرالا.",
                fr = "Lahore, Delhi, Deoband, Lucknow (Nadwatul Ulama), Bareilly, Hyderabad, Dacca, et côte du Malabar.",
                en = "Lahore, Delhi, Deoband, Lucknow (Nadwatul Ulama), Bareilly, Hyderabad, Dhaka, and Malabar Coast.",
                es = "Lahore, Delhi, Deoband, Lucknow, Bareilly, Hyderabad, Daca y la costa de Malabar."
            ),
            notableScholarsAndWorks = QuadText(
                ar = "شاه ولي الله الدهلوي (حجة الله البالغة)، الشيخ عبد الحق المحدث الدهلوي، شبلي النعماني، أبو الحسن الندوي، محمد إقبال، والسلطان أورنكزيب وعلماء الفتاوى الهندية.",
                fr = "Shah Waliullah Dehlawi (Hujjatullah al-Baligha), 'Abd al-Haqq Muhaddith Dehlawi, Shibli Nomani, Abul Hasan Nadwi, Allama Iqbal.",
                en = "Shah Waliullah Dehlawi (Hujjatullah al-Baligha), 'Abd al-Haqq Dehlawi, Shibli Nomani, Abul Hasan Nadwi, Muhammad Iqbal.",
                es = "Shah Waliullah Dehlawi, 'Abd al-Haqq Dehlawi, Shibli Nomani, Abul Hasan Nadwi y Muhammad Iqbal."
            ),
            manuscriptAndArchitecture = QuadText(
                ar = "المسجد الجامع بدلهي، مسجد بادشاهي بلاهور، مسجد شيرامان بكيرالا، الأدب الإسلامي بالأردية والبنغالية والفارسية والسندية، ومكتبة خدا بخش بباتنا.",
                fr = "Jama Masjid de Delhi, Badshahi Masjid de Lahore, Cheraman Masjid (Kerala), et littérature savante en ourdou, bengali et persan.",
                en = "Jama Masjid (Delhi), Badshahi Mosque (Lahore), Cheraman Mosque (Kerala), Khuda Bakhsh Library, Urdu & Bengali heritage.",
                es = "Jama Masjid de Delhi, Mezquita Badshahi de Lahore, Mezquita Cheraman (Kerala) y literatura en urdu y bengalí."
            ),
            sources = QuadText(
                ar = "فتوح البلدان (فتح السند) · نزهة الخواطر لعبد الحي الحسني · حجة الله البالغة · فهرس مكتبة خدا بخش",
                fr = "Futuh al-Buldan · Nuzhat al-Khawatir ('Abd al-Hayy al-Hasani) · Hujjatullah al-Baligha · Khuda Bakhsh Library",
                en = "Futuh al-Buldan · Nuzhat al-Khawatir · Hujjatullah al-Baligha · Khuda Bakhsh Oriental Library",
                es = "Futuh al-Buldan · Nuzhat al-Khawatir · Hujjatullah al-Baligha · Biblioteca Khuda Bakhsh"
            ),
            sourceCoverageStatus = SourceCoverageStatus.DOCUMENTED,
            sourceGapNote = QuadText(
                ar = "المصادر العربية والفارسية والأردية غزيرة، بينما تظل بعض الحوليات الإقليمية في البنغال وكيرالا بحاجة إلى ترجمة أوسع.",
                fr = "Très riche corpus arabe, persan et ourdou ; certaines chroniques locales du Bengale et du Kerala restent peu traduites.",
                en = "Vast Arabic, Persian, and Urdu corpus; selected regional chronicles from Bengal and Kerala remain under-translated.",
                es = "Vasto corpus árabe, persa y urdu; algunas crónicas regionales de Bengala y Kerala esperan mayor traducción."
            ),
        ),

        // 16. Asie du Sud-Est
        WorldHeritageRegion(
            id = "southeast_asia",
            continentGroup = "asia",
            name = QuadText(
                ar = "جنوب شرق آسيا",
                fr = "Asie du Sud-Est (Nusantara)",
                en = "Southeast Asia (Nusantara)",
                es = "Sudeste Asiático (Nusantara)"
            ),
            historicalAnchor = QuadText(
                ar = "انتشار الإسلام السلمي عبر الطرق البحرية والمجتمعات التجارية منذ القرن ٧ هـ / ١٣ م في سامودرا باساي وملقا وجاوة، مكوناً اليوم أكبر كتلة سكانية مسلمة.",
                fr = "Diffusion maritime et pacifique dès le XIIIe s. (Samudra Pasai, Malacca, Demak), formant aujourd'hui la région musulmane la plus peuplée.",
                en = "Peaceful maritime spread from the 13th c. (Samudra Pasai, Malacca, Java), today home to the world's largest Muslim population.",
                es = "Difusión marítima y pacífica desde el siglo XIII (Samudra Pasai, Malaca, Java), hoy la región musulmana más poblada."
            ),
            scholarlyCenters = QuadText(
                ar = "آتشيه (باساي)، ملقا، ديماك، كودوس وجاوة (البسانترين)، فطاني، بروناي، وجزر السولو ومينداناو.",
                fr = "Aceh (Pasai), Malacca, Java (pesantren), Patani, Brunei et archipel de Sulu/Mindanao.",
                en = "Aceh (Pasai), Malacca, Java (pesantren networks), Patani, Brunei, and Sulu/Mindanao.",
                es = "Aceh (Pasai), Malaca, Java (pesantren), Patani, Brunéi y Sulu/Mindanao."
            ),
            notableScholarsAndWorks = QuadText(
                ar = "نور الدين الرانيري (الصراط المستقيم)، عبد الرؤوف السنكيلي (ترجمان المستفيد - أول تفسير بالملايوية)، حمزة الفنصوري، داود الفطاني، والشيخ نووي البنتني.",
                fr = "Nuruddin al-Raniri, 'Abd al-Ra'uf al-Singkili (premier tafsir en malais), Hamzah Fansuri, Dawud al-Fatani, Nawawi al-Bantani.",
                en = "Nuruddin al-Raniri, 'Abd al-Ra'uf al-Singkili (first complete Malay tafsir), Hamzah Fansuri, Dawud al-Fatani, Nawawi al-Bantani.",
                es = "Nuruddin al-Raniri, 'Abd al-Ra'uf al-Singkili (primer tafsir en malayo), Hamzah Fansuri y Nawawi al-Bantani."
            ),
            manuscriptAndArchitecture = QuadText(
                ar = "خط الجاوي (الملايوية بالحرف العربي)، العمارة المسجدية متعددة الأسقف في ديماك وكودوس، ومسجد بيت الرحمن بآتشيه.",
                fr = "Écriture jawi (malais en caractères arabes), mosquées à toits superposés de Demak et Kudus, Grande Mosquée Baiturrahman d'Aceh.",
                en = "Jawi script (Arabic-script Malay), tiered-roof mosques of Demak & Kudus, and Baiturrahman Mosque of Aceh.",
                es = "Escritura jawi (malayo en caracteres árabes), mezquitas de techos escalonados de Demak y Kudus."
            ),
            sources = QuadText(
                ar = "حكاية ملوك باساي · التاريخ الملايوي · ترجمان المستفيد للسنكيلي · دراسات خط الجاوي",
                fr = "Hikayat Raja-raja Pasai · Sejarah Melayu · Tarjuman al-Mustafid (al-Singkili) · Archives Jawi",
                en = "Hikayat Raja-raja Pasai · Sejarah Melayu · Tarjuman al-Mustafid (al-Singkili) · Jawi Manuscript Studies",
                es = "Hikayat Raja-raja Pasai · Sejarah Melayu · Tarjuman al-Mustafid (al-Singkili)"
            ),
            sourceCoverageStatus = SourceCoverageStatus.DOCUMENTED,
            sourceGapNote = QuadText(
                ar = "نصوص الجاوي والأولياء موثقة، بينما تختلف الروايات حول القرون المبكرة قبل سلطان باساي.",
                fr = "La tradition jawi dès le XVIe s. est bien documentée ; les débuts exacts avant Samudra Pasai restent débattus.",
                en = "Jawi scholarship from the 16th c. is richly documented; earlier arrival routes prior to Pasai remain debated among historians.",
                es = "La erudición jawi desde el siglo XVI está bien documentada; las rutas anteriores a Pasai siguen debatiéndose."
            ),
        ),

        // 17. Chine
        WorldHeritageRegion(
            id = "china",
            continentGroup = "asia",
            name = QuadText(
                ar = "الصين",
                fr = "Chine",
                en = "China",
                es = "China"
            ),
            historicalAnchor = QuadText(
                ar = "وصول السفارات والتجار المسلمين منذ عهد أسرة تانغ (القرن ١ هـ / ٧ م) إلى كانتون وتشوانتشو وتشانغآن، وتطور تراث الهوي والأويغور.",
                fr = "Présence attestée dès la dynastie Tang (VIIe–VIIIe s.) à Canton, Quanzhou et Xi'an, enrichie par les traditions Hui et ouïghoure.",
                en = "Documented since the Tang dynasty (7th–8th c. CE) in Guangzhou, Quanzhou, and Xi'an, uniting Hui and Uyghur traditions.",
                es = "Presencia documentada desde la dinastía Tang (siglos VII–VIII) en Cantón, Quanzhou y Xi'an, junto a tradiciones hui y uigur."
            ),
            scholarlyCenters = QuadText(
                ar = "شيآن (تشانغآن)، قوانغتشو (مسجد هوايشينغ)، تشوانتشو (مسجد الأصحاب)، نيوجيه ببكين، وكاشغر بشينجيانغ.",
                fr = "Xi'an (Grande Mosquée), Canton (Huaisheng), Quanzhou (Ashab), Niujie à Pékin, et Kachgar.",
                en = "Xi'an (Great Mosque), Guangzhou (Huaisheng), Quanzhou (Ashab), Beijing (Niujie), and Kashgar.",
                es = "Xi'an (Gran Mezquita), Cantón (Huaisheng), Quanzhou (Ashab), Pekín (Niujie) y Kashgar."
            ),
            notableScholarsAndWorks = QuadText(
                ar = "أعلام مدرسة «هان كتاب» في القرنين ١٧-١٨ م: وانغ داي يو، ما تشو، وليو تشي (مؤلف سيرة النبي ﷺ ومبادئ الفقه بالصينية)، ومحمود الكاشغري (ديوان لغات الترك).",
                fr = "Penseurs du corpus Han Kitab (Wang Daiyu, Liu Zhi, Ma Zhu) traduisant la pensée islamique en chinois classique, et Mahmud al-Kashgari.",
                en = "Han Kitab scholars (Wang Daiyu, Ma Zhu, Liu Zhi) and Mahmud al-Kashgari (Diwan Lughat al-Turk).",
                es = "Eruditos del corpus Han Kitab (Wang Daiyu, Ma Zhu, Liu Zhi) y Mahmud al-Kashgari."
            ),
            manuscriptAndArchitecture = QuadText(
                ar = "الجامع الكبير في شيآن بطرازه الصيني-الإسلامي، أضرحة الزيتون بتشوانتشو، خط «السيني» العربي الصيني، وخط «شياوأرغين».",
                fr = "Grande Mosquée de Xi'an à architecture sino-islamique, stèles arabes de Quanzhou, calligraphie Sini et écriture Xiao'erjing.",
                en = "Great Mosque of Xi'an, Quanzhou Arabic steles, Sini Arabic-Chinese calligraphy, and Xiao'erjing script.",
                es = "Gran Mezquita de Xi'an, estelas árabes de Quanzhou, caligrafía sini y escritura xiao'erjing."
            ),
            sources = QuadText(
                ar = "أخبار الصين والهند للسيرافي · رحلة ابن بطوطة (الزيتون وخان باليغ) · النقوش الصينية العربية ونصوص هان كتاب",
                fr = "Akhbar al-Sin wa-l-Hind · Rihla d'Ibn Battuta (Quanzhou) · Stèles chinoises Tang/Song et corpus Han Kitab",
                en = "Akhbar al-Sin wa-l-Hind · Ibn Battuta (Quanzhou) · Tang/Song Steles & Han Kitab Corpus",
                es = "Akhbar al-Sin wa-l-Hind · Ibn Battuta · Estelas Tang/Song y corpus Han Kitab"
            ),
            sourceCoverageStatus = SourceCoverageStatus.PARTIAL_SOURCES,
            sourceGapNote = QuadText(
                ar = "النقوش الصينية ونصوص «هان كتاب» موثقة، بينما تبقى بدايات بعض مساجد أسرة تانغ بحاجة لتمييز تاريخي عن الترميمات اللاحقة.",
                fr = "Les stèles et textes Han Kitab sont attestés ; certaines traditions orales sur les mosquées Tang mêlent fondation ancienne et reconstructions Ming.",
                en = "Steles and Han Kitab texts are well attested; early Tang mosque founding dates require careful separation from Ming-era reconstructions.",
                es = "Las estelas y textos Han Kitab están documentados; algunas fechas fundacionales Tang requieren separación de reconstrucciones Ming."
            ),
        ),

        // 18. Europe
        WorldHeritageRegion(
            id = "europe",
            continentGroup = "diaspora",
            name = QuadText(
                ar = "أوروبا",
                fr = "Europe",
                en = "Europe",
                es = "Europa"
            ),
            historicalAnchor = QuadText(
                ar = "إسهام تاريخي عميق عبر الأندلس (٩٢-٨٩٧ هـ / ٧١١-١٤٩٢ م) وصقلية والتتار في ليتوانيا وبولندا منذ القرن ١٤ م، وصولاً إلى المؤسسات الأوروبية الحديثة.",
                fr = "Héritage séculaire via Al-Andalus (711–1492), la Sicile, les Tatars de Pologne-Lituanie (XIVe s.) et les communautés contemporaines.",
                en = "Centuries-long presence through Al-Andalus (711–1492), Sicily, Lipka Tatars of Poland-Lithuania (14th c.), and modern European communities.",
                es = "Presencia secular a través de Al-Ándalus (711–1492), Sicilia, tártaros de Polonia-Lituania (s. XIV) y comunidades europeas actuales."
            ),
            scholarlyCenters = QuadText(
                ar = "قرطبة وطليطلة وإشبيلية وغرناطة، باليرمو بصقلية، فيلنيوس وكروشينياني ببولندا، ومعاهد ومراكز الدراسات المعاصرة في باريس ولندن وبرلين.",
                fr = "Cordoue, Tolède, Grenade, Palerme, Kruszyniany (Pologne), ainsi que les grands pôles contemporains (Paris, Londres, Berlin).",
                en = "Cordoba, Toledo, Granada, Palermo, Kruszyniany (Poland), plus modern scholarly centers in Paris, London, and Berlin.",
                es = "Córdoba, Toledo, Granada, Palermo, Kruszyniany (Polonia), y centros contemporáneos en París, Londres y Berlín."
            ),
            notableScholarsAndWorks = QuadText(
                ar = "ابن حزم الأندلسي، ابن رشد (بداية المجتهد)، أبو إسحاق الشاطبي (الموافقات)، الإدريسي بصقلية (نزهة المشتاق)، ومصادر التتار البولنديين (الكتابات).",
                fr = "Ibn Hazm, Ibn Rushd (Bidayat al-Mujtahid), al-Shatibi (Al-Muwafaqat), al-Idrisi, et manuscrits « Kitaby » des Tatars baltes.",
                en = "Ibn Hazm, Ibn Rushd (Bidayat al-Mujtahid), al-Shatibi (Al-Muwafaqat), al-Idrisi, and Lipka Tatar 'Kitab' manuscripts.",
                es = "Ibn Hazm, Ibn Rushd, al-Shatibi (Al-Muwafaqat), al-Idrisi y manuscritos Kitab de los tártaros bálticos."
            ),
            manuscriptAndArchitecture = QuadText(
                ar = "قصر الحمراء بغرناطة، جامع قرطبة الكبير، مكتبة الإسكوريال للمخطوطات، المساجد الخشبية للتتار في بولندا، ومسجد باريس الكبير (١٩٢٦ م).",
                fr = "Grande Mosquée de Cordoue, Alhambra de Grenade, fonds de l'Escurial, mosquées en bois de Pologne, Grande Mosquée de Paris (1926).",
                en = "Great Mosque of Cordoba, Alhambra of Granada, Escorial manuscripts, wooden mosques of Poland, Grand Mosque of Paris (1926).",
                es = "Mezquita de Córdoba, Alhambra de Granada, manuscritos de El Escorial, mezquitas de madera en Polonia y Gran Mezquita de París."
            ),
            sources = QuadText(
                ar = "نفح الطيب للمقري · الإحاطة في أخبار غرناطة لابن الخطيب · أرشيفات التتار والمجامع الأوروبية",
                fr = "Nafh al-Tib (al-Maqqari) · Al-Ihata (Ibn al-Khatib) · Archives tatares baltes et européennes",
                en = "Nafh al-Tib (al-Maqqari) · Al-Ihata (Ibn al-Khatib) · Lipka Tatar & European Archives",
                es = "Nafh al-Tib (al-Maqqari) · Al-Ihata (Ibn al-Jatib) · Archivos europeos y tártaros"
            ),
            sourceCoverageStatus = SourceCoverageStatus.DOCUMENTED,
            sourceGapNote = QuadText(
                ar = "الأندلس وصقلية والوجود المعاصر موثقان جيداً، بينما تتطلب سجلات الهجرات المحلية الأوروبية في القرن التاسع عشر أرشيفات بلدية متفرقة.",
                fr = "Al-Andalus et la période contemporaine sont bien documentés ; l'histoire sociale du XIXe s. repose sur des archives municipales dispersées.",
                en = "Al-Andalus and modern periods are thoroughly documented; 19th-century migration records rely on scattered municipal archives.",
                es = "Al-Ándalus y la época contemporánea están bien documentados; los registros del siglo XIX dependen de archivos dispersos."
            ),
        ),

        // 19. Amériques
        WorldHeritageRegion(
            id = "americas",
            continentGroup = "diaspora",
            name = QuadText(
                ar = "الأمريكتان",
                fr = "Amériques",
                en = "Americas",
                es = "Américas"
            ),
            historicalAnchor = QuadText(
                ar = "سُجّل أوائل المسلمين في الأمريكتين بين المستعبدين الأفارقة المتعلمين في البرازيل والكاريبي وأمريكا الشمالية (القرون ١٦-١٩ م)، تلتهم موجات المشرق وجنوب آسيا وإحياء الجماعات المحلية في القرن العشرين.",
                fr = "Présence documentée dès le XVIe–XIXe s. via des érudits ouest-africains réduits en esclavage (Brésil, Caraïbes, États-Unis), puis essor des XXe–XXIe s.",
                en = "Documented from the 16th–19th centuries through literate enslaved West African Muslims (Brazil, Caribbean, US), followed by 20th-century communities.",
                es = "Documentada desde los siglos XVI–XIX a través de musulmanes africanos alfabetizados (Brasil, Caribe, EE. UU.) y comunidades del siglo XX."
            ),
            scholarlyCenters = QuadText(
                ar = "سلفادور دي باهيا بالبرازيل، سبدار روف بميشيغان (١٩٢١ م)، سيدار رابيدز (الأم المساجد ١٩٣٤ م)، شيكاغو، نيويورك، تورونتو، وبوينس آيرس.",
                fr = "Salvador de Bahia (Brésil), Highland Park/Détroit, Cedar Rapids (Mother Mosque, 1934), Chicago, Toronto, Buenos Aires.",
                en = "Salvador da Bahia (Brazil), Detroit, Cedar Rapids (Mother Mosque, 1934), Chicago, Toronto, and Buenos Aires.",
                es = "Salvador de Bahía (Brasil), Detroit, Cedar Rapids (1934), Chicago, Toronto y Buenos Aires."
            ),
            notableScholarsAndWorks = QuadText(
                ar = "سيرة عمر بن سعيد بالعربية (١٨٣١ م، محفوظة بمكتبة الكونغرس)، أيوب سليمان ديالو، سليم بلال، وعلماء الماليين في باهيا.",
                fr = "Autobiographie en arabe d'Omar ibn Said (1831, Bibliothèque du Congrès), Ayuba Suleiman Diallo, archives des Malês de Bahia.",
                en = "Arabic autobiography of Omar ibn Said (1831, Library of Congress), Ayuba Suleiman Diallo, and Bahia Malê Arabic writings.",
                es = "Autobiografía en árabe de Omar ibn Said (1831), Ayuba Suleiman Diallo y escritos en árabe de los malês de Bahía."
            ),
            manuscriptAndArchitecture = QuadText(
                ar = "مخطوطات عمر بن سعيد والمصاحف المكتوبة من الذاكرة في الأمريكتين، ومسجد الأم في سيدار رابيدز، ومراكز الدراسات والجامعات الحديثة.",
                fr = "Manuscrits arabes d'Omar ibn Said et feuillets des Malês, Mother Mosque (1934), et centres architecturaux contemporains.",
                en = "Omar ibn Said's Arabic manuscripts, Bahia Malê documents, Mother Mosque of America (1934), and modern cultural centers.",
                es = "Manuscritos árabes de Omar ibn Said, documentos malês de Bahía y mezquitas históricas del siglo XX."
            ),
            sources = QuadText(
                ar = "مخطوطة عمر بن سعيد (مكتبة الكونغرس) · أرشيف ثورة الماليين في باهيا · أرشيف المسجد الأم بأيوا",
                fr = "Manuscrit d'Omar ibn Said (Library of Congress) · Archives de Bahia (Malês) · Mother Mosque Records (Iowa)",
                en = "Omar ibn Said Manuscript (Library of Congress) · Bahia Malê Archives · Mother Mosque Historical Records",
                es = "Manuscrito de Omar ibn Said · Archivos Malês de Bahía · Registros de la Mother Mosque"
            ),
            sourceCoverageStatus = SourceCoverageStatus.PARTIAL_SOURCES,
            sourceGapNote = QuadText(
                ar = "توجد وثائق فردية موثوقة (عمر بن سعيد والماليون)، لكن السجلات الكاملة للقرون الاستعمارية وأمريكا اللاتينية ما زالت متفرقة وغير مكتملة.",
                fr = "Plusieurs témoignages primaires existent, mais l'histoire pré-XXe s. en Amérique latine et dans les Caraïbes reste fragmentaire.",
                en = "Primary witnesses exist (Omar ibn Said, Bahia), yet pre-20th-century records across Latin America and the Caribbean remain fragmented.",
                es = "Existen testimonios primarios, pero los registros anteriores al siglo XX en América Latina y el Caribe son fragmentarios."
            ),
        ),

        // 20. Océanie
        WorldHeritageRegion(
            id = "oceania",
            continentGroup = "diaspora",
            name = QuadText(
                ar = "أوقيانوسيا",
                fr = "Océanie",
                en = "Oceania",
                es = "Oceanía"
            ),
            historicalAnchor = QuadText(
                ar = "اتصالات مبكرة عبر بحاري ماكاسار مع شمال أستراليا منذ القرن ١٨ م، ثم وصول المزارعين والجمّالة المسلمين إلى أستراليا وفيجي ونيوزيلندا منذ النصف الثاني للقرن ١٩ م.",
                fr = "Contacts des marins de Makassar au nord de l'Australie (XVIIIe s.), puis bâtisseurs et chameliers en Australie, Fidji et Nouvelle-Zélande dès 1860.",
                en = "Early Makassan maritime contact with northern Australia (18th c.), followed by cameleers and settlers across Australia, Fiji, and New Zealand from the 1860s.",
                es = "Contactos marítimos de Makassar en el norte de Australia (s. XVIII) y comunidades pioneras en Australia, Fiyi y Nueva Zelanda desde 1860."
            ),
            scholarlyCenters = QuadText(
                ar = "مسجد أديلايد المركزي (١٨٨٨ م)، بروكن هيل، بيرث، ملبورن، سيدني، سوفا ولاوتوكا بفيجي، وأوكلاند بنيوزيلندا.",
                fr = "Mosquée centrale d'Adélaïde (1888), Broken Hill, Perth, Melbourne, Sydney, Suva (Fidji) et Auckland (Nouvelle-Zélande).",
                en = "Central Adelaide Mosque (1888), Broken Hill, Perth, Melbourne, Sydney, Suva (Fiji), and Auckland (New Zealand).",
                es = "Mezquita Central de Adelaida (1888), Broken Hill, Perth, Melbourne, Sídney, Suva (Fiyi) y Auckland."
            ),
            notableScholarsAndWorks = QuadText(
                ar = "روّاد الجيل الأول في مساجد أديلايد وبروكن هيل، والباحثون الأوائل في الروابط اللغوية بين لغة اليولنغو والملايوية-العربية، ومراكز التعليم المعاصرة.",
                fr = "Pionniers des premières mosquées d'Adélaïde et Broken Hill, études sur les échanges Makassan-Yolngu, et institutions de Fidji et d'Australie.",
                en = "Founding elders of Adelaide and Broken Hill mosques, documented Makassan–Yolngu linguistic heritage, and Fijian Islamic trusts.",
                es = "Pioneros de las primeras mezquitas de Adelaida y Broken Hill y estudios sobre contactos lingüísticos con el norte australiano."
            ),
            manuscriptAndArchitecture = QuadText(
                ar = "مسجد أديلايد التاريخي (أقدم مسجد دائم باقٍ في أستراليا، ١٨٨٨ م)، مسجد بروكن هيل الخشبي والمعدني، ومساجد سوفا في فيجي.",
                fr = "Mosquée d'Adélaïde (1888, plus ancienne mosquée en brique subsistante d'Australie), mosquée de Broken Hill, et patrimoine de Suva.",
                en = "Adelaide Mosque (1888, Australia's oldest surviving permanent mosque), Broken Hill Mosque, and Fijian community heritage.",
                es = "Mezquita de Adelaida (1888, la más antigua permanente que sobrevive en Australia), Broken Hill y patrimonio de Fiyi."
            ),
            sources = QuadText(
                ar = "أرشيف أستراليا الوطني (سجلات أديلايد وبروكن هيل) · دراسات ماكاسار وأرنهم لاند · سجلات مجتمع فيجي",
                fr = "Archives nationales d'Australie (Adélaïde, Broken Hill) · Études sur les Makassans · Archives de Fidji",
                en = "National Archives of Australia (Adelaide, Broken Hill) · Makassan Studies · Fiji Historical Records",
                es = "Archivos Nacionales de Australia · Estudios sobre Makassar · Archivos históricos de Fiyi"
            ),
            sourceCoverageStatus = SourceCoverageStatus.PARTIAL_SOURCES,
            sourceGapNote = QuadText(
                ar = "المساجد المبكرة في أستراليا وفيجي موثقة في الأرشيف المدني، بينما تبقى الوثائق الشخصية والدينية المكتوبة للرواد الأوائل نادرة ومحدودة.",
                fr = "Les fondations civiles (1888+) sont connues, mais les manuscrits religieux personnels des pionniers sont rares et dispersés.",
                en = "Civic mosque records (1888+) exist, yet personal religious manuscripts from early cameleers and pioneers are scarce.",
                es = "Existen registros cívicos desde 1888, pero los manuscritos religiosos personales de los pioneros son escasos."
            ),
        ),
    )

    fun byId(id: String): WorldHeritageRegion? = regions.firstOrNull { it.id == id }
}
