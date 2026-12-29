package com.example.data.catalog

import com.example.i18n.AppLanguage

data class FiqhSchoolProfile(
    val id: String,
    val name: QuadText,
    val eponymAndEra: QuadText,
    val usulMethodology: QuadText,
    val historicalSpread: QuadText,
    val primarySources: QuadText,
    val suggestedAsrJuristicId: String?, // Optional hint ("STANDARD" or "HANAFI") — never forced silently
)

data class SchoolPositionEntry(
    val schoolId: String,
    val summary: QuadText,
    val sourceRef: QuadText,
)

data class ComparativeFiqhTopic(
    val id: String,
    val title: QuadText,
    val sharedFoundation: QuadText,
    val positions: List<SchoolPositionEntry>,
    val scholarlyNote: QuadText,
)

/**
 * المذاهب الفقهية الأربعة لأهل السنة والجماعة — Catalog of the 4 principal Sunni legal schools:
 * Hanafi, Maliki, Shafi'i, and Hanbali.
 *
 * Strict neutrality among the 4 recognized Sunni schools:
 * - Default selection is [DEFAULT_MADHHAB_ID] ("unspecified") — no single school is imposed over the others.
 * - Every school is presented with its classical foundational works and legal methodology.
 * - Scholarly differences are presented with mutual respect, strictly for education (not fatwa issuance).
 */
object FiqhSchoolCatalog {

    const val DEFAULT_MADHHAB_ID = "unspecified"

    val unspecifiedLabel = QuadText(
        ar = "اختيار حر / غير محدد",
        fr = "Libre / Non défini",
        en = "Open / Unspecified",
        es = "Libre / No especificado"
    )

    val educationalDisclaimer = QuadText(
        ar = "عرض علمي مقارن للتعريف بالمذاهب الأربعة المعتمدة عند أهل السنة والجماعة ومصادرها الكلاسيكية باحترام كامل، ولا يغني عن سؤال أهل العلم المختصين في المسائل الفردية.",
        fr = "Présentation pédagogique des 4 écoles sunnites (Ahl us-Sunnah wal-Jama'ah) et de leurs sources classiques dans le respect mutuel. Elle ne remplace pas l'avis d'un savant qualifié.",
        en = "Educational overview of the 4 recognized Sunni legal schools (Ahl us-Sunnah wal-Jama'ah) and their primary works. Consult qualified scholars for personal rulings.",
        es = "Presentación educativa de las 4 escuelas suníes (Ahl us-Sunnah wal-Jama'ah) y sus fuentes clásicas. Consulte a eruditos cualificados para casos particulares."
    )

    val schools: List<FiqhSchoolProfile> = listOf(
        FiqhSchoolProfile(
            id = "hanafi",
            name = QuadText("المذهب الحنفي", "École Hanafite", "Hanafi School", "Escuela Hanafí"),
            eponymAndEra = QuadText(
                ar = "الإمام أبو حنيفة النعمان بن ثابت الكوفي (٨٠-١٥٠ هـ / ٦٩٩-٧٦٧ م)، وتلميذاه أبو يوسف ومحمد بن الحسن الشيباني.",
                fr = "Imam Abu Hanifa al-Nu'man (80–150 H / 699–767), transmis par Abu Yusuf et Muhammad al-Shaybani.",
                en = "Imam Abu Hanifa al-Nu'man (80–150 H / 699–767 CE), codified by Abu Yusuf and Muhammad al-Shaybani.",
                es = "Imam Abu Hanifa al-Nu'man (80–150 H / 699–767 d. C.), transmitido por Abu Yusuf y al-Shaybani."
            ),
            usulMethodology = QuadText(
                ar = "الكتاب والسنة ثم آثار الصحابة والقياس الدقيق والاستحسان والعرف، مع التوسع في التحليل الفقهي والافتراض التقديري.",
                fr = "Coran, Sunna, avis des Compagnons, Qiyas (analogie), Istihsan (préférence juridique) et 'Urf (coutume légitime).",
                en = "Quran, Sunnah, Companions' rulings, systematic Qiyas (analogy), Istihsan (juristic preference), and 'Urf (custom).",
                es = "Corán, Sunna, dictámenes de los Compañeros, Qiyas, Istihsan y 'Urf."
            ),
            historicalSpread = QuadText(
                ar = "العراق، بلاد الشام، مصر، تركيا، البلقان، القوقاز، آسيا الوسطى، جنوب آسيا، الصين، وجاليات العالم.",
                fr = "Irak, Levant, Égypte, Turquie, Balkans, Caucase, Asie centrale, Asie du Sud, Chine et diaspora.",
                en = "Iraq, Levant, Egypt, Turkey, Balkans, Caucasus, Central Asia, South Asia, China, and global diaspora.",
                es = "Irak, Levante, Egipto, Turquía, Balcanes, Cáucaso, Asia Central, Asia del Sur y China."
            ),
            primarySources = QuadText(
                ar = "كتب ظاهر الرواية لمحمد بن الحسن الشيباني · المبسوط للسرخسي · بدائع الصنائع للكاساني · الهداية للمرغيناني · حاشية ابن عابدين",
                fr = "Zahir al-Riwayah (al-Shaybani) · Al-Mabsut (al-Sarakhsi) · Bada'i' al-Sana'i' (al-Kasani) · Al-Hidayah (al-Marghinani) · Radd al-Muhtar",
                en = "Zahir al-Riwayah (al-Shaybani) · Al-Mabsut (al-Sarakhsi) · Bada'i' al-Sana'i' · Al-Hidayah (al-Marghinani) · Radd al-Muhtar",
                es = "Zahir al-Riwayah (al-Shaybani) · Al-Mabsut (al-Sarakhsi) · Bada'i' al-Sana'i' · Al-Hidayah (al-Marghinani)"
            ),
            suggestedAsrJuristicId = "HANAFI",
        ),
        FiqhSchoolProfile(
            id = "maliki",
            name = QuadText("المذهب المالكي", "École Malikite", "Maliki School", "Escuela Malikí"),
            eponymAndEra = QuadText(
                ar = "الإمام مالك بن أنس الأصبحي المدني (٩٣-١٧٩ هـ / ٧١١-٧٩٥ م)، إمام دار الهجرة.",
                fr = "Imam Malik ibn Anas (93–179 H / 711–795), savant de Médine, auteur d'Al-Muwatta.",
                en = "Imam Malik ibn Anas (93–179 H / 711–795 CE), Imam of Madinah and author of Al-Muwatta.",
                es = "Imam Malik ibn Anas (93–179 H / 711–795 d. C.), sabio de Medina y autor de Al-Muwatta."
            ),
            usulMethodology = QuadText(
                ar = "القرآن والسنة المتصلة وعمل أهل المدينة بوصفه تقليداً عملياً متوارثاً، والمصالح المرسلة وسد الذرائع والاستحسان والعرف.",
                fr = "Coran, Sunna, 'Amal Ahl al-Madinah (pratique des habitants de Médine), Masalih Mursalah (intérêt général) et Sadd al-Dhara'i'.",
                en = "Quran, Sunnah, 'Amal Ahl al-Madinah (practice of Madinah), Masalih Mursalah (public interest), and Sadd al-Dhara'i'.",
                es = "Corán, Sunna, 'Amal Ahl al-Madinah (práctica de Medina), Masalih Mursalah y Sadd al-Dhara'i'."
            ),
            historicalSpread = QuadText(
                ar = "المدينة المنورة ومصر والمغرب الكبير والأندلس وغرب إفريقيا والسودان والخليج العربي.",
                fr = "Médine, Haute-Égypte, Maghreb, Al-Andalus, Afrique de l'Ouest, Soudan et littoral du Golfe.",
                en = "Madinah, Upper Egypt, Maghreb, Al-Andalus, West Africa, Sudan, and Gulf coasts.",
                es = "Medina, Alto Egipto, Magreb, Al-Ándalus, África Occidental, Sudán y costas del Golfo."
            ),
            primarySources = QuadText(
                ar = "الموطأ للإمام مالك · المدونة الكبرى لسحنون · الرسالة لابن أبي زيد القيرواني · مختصر خليل · الشرح الكبير للدردير · بداية المجتهد لابن رشد",
                fr = "Al-Muwatta (Malik) · Al-Mudawwanah (Sahnun) · Al-Risalah (al-Qayrawani) · Mukhtasar Khalil · Al-Sharh al-Kabir (al-Dardir)",
                en = "Al-Muwatta (Malik) · Al-Mudawwanah (Sahnun) · Al-Risalah (al-Qayrawani) · Mukhtasar Khalil · Bidayat al-Mujtahid",
                es = "Al-Muwatta (Malik) · Al-Mudawwanah (Sahnun) · Al-Risalah (al-Qayrawani) · Mukhtasar Khalil · Bidayat al-Mujtahid"
            ),
            suggestedAsrJuristicId = "STANDARD",
        ),
        FiqhSchoolProfile(
            id = "shafii",
            name = QuadText("المذهب الشافعي", "École Chafiite", "Shafi'i School", "Escuela Shafi'í"),
            eponymAndEra = QuadText(
                ar = "الإمام محمد بن إدريس الشافعي (١٥٠-٢٠٤ هـ / ٧٦٧-٨٢٠ م)، واضع علم أصول الفقه المدوّن.",
                fr = "Imam Muhammad ibn Idris al-Shafi'i (150–204 H / 767–820), fondateur de la science codifiée d'Usul al-Fiqh.",
                en = "Imam Muhammad ibn Idris al-Shafi'i (150–204 H / 767–820 CE), systematizer of Usul al-Fiqh.",
                es = "Imam Muhammad ibn Idris al-Shafi'i (150–204 H / 767–820 d. C.), sistematizador de Usul al-Fiqh."
            ),
            usulMethodology = QuadText(
                ar = "الاعتماد المباشر على القرآن الكريم والسنة الصحيحة المتصلة، ثم الإجماع فالقياس المنضبط والاستصحاب دون الأخذ بالاستحسان الذاتي.",
                fr = "Coran, Sunna authentifiée à chaîne continue, Ijma' (consensus), Qiyas rigoureux et Istishab (continuité).",
                en = "Quran, authenticated connected Sunnah, Ijma' (consensus), disciplined Qiyas, and Istishab.",
                es = "Corán, Sunna autenticada con cadena continua, Ijma', Qiyas riguroso e Istishab."
            ),
            historicalSpread = QuadText(
                ar = "مصر، بلاد الشام، الحجاز، اليمن، جنوب شرق آسيا، شرق إفريقيا، جنوب الهند (كيرالا)، وجزء من القوقاز وكردستان.",
                fr = "Égypte, Levant, Hedjaz, Yémen, Asie du Sud-Est, Afrique de l'Est, Kerala (Inde) et Kurdistan.",
                en = "Egypt, Levant, Hijaz, Yemen, Southeast Asia, East Africa, Kerala (South India), and Kurdistan.",
                es = "Egipto, Levante, Hiyaz, Yemen, Sudeste Asiático, África Oriental, Kerala y Kurdistán."
            ),
            primarySources = QuadText(
                ar = "الرسالة والأم للإمام الشافعي · المجموع شرح المهذب للنووي · روضة الطالبين ومنهاج الطالبين للنووي · نهاية المحتاج للرملي · تحفة المحتاج لابن حجر الهيتمي",
                fr = "Al-Risalah & Al-Umm (al-Shafi'i) · Al-Majmu' & Minhaj al-Talibin (al-Nawawi) · Tuhfat al-Muhtaj (Ibn Hajar al-Haytami)",
                en = "Al-Risalah & Al-Umm (al-Shafi'i) · Al-Majmu' & Minhaj al-Talibin (al-Nawawi) · Tuhfat al-Muhtaj",
                es = "Al-Risalah y Al-Umm (al-Shafi'i) · Al-Majmu' y Minhaj al-Talibin (al-Nawawi) · Tuhfat al-Muhtaj"
            ),
            suggestedAsrJuristicId = "STANDARD",
        ),
        FiqhSchoolProfile(
            id = "hanbali",
            name = QuadText("المذهب الحنبلي", "École Hanbalite", "Hanbali School", "Escuela Hanbalí"),
            eponymAndEra = QuadText(
                ar = "الإمام أحمد بن محمد بن حنبل الشيباني البغدادي (١٦٤-٢٤١ هـ / ٧٨٠-٨٥٥ م)، محدث وفقيه.",
                fr = "Imam Ahmad ibn Hanbal (164–241 H / 780–855), grand traditionniste et juriste de Bagdad.",
                en = "Imam Ahmad ibn Hanbal (164–241 H / 780–855 CE), eminent traditionist and jurist of Baghdad.",
                es = "Imam Ahmad ibn Hanbal (164–241 H / 780–855 d. C.), gran tradicionista y jurista de Bagdad."
            ),
            usulMethodology = QuadText(
                ar = "النصوص من الكتاب والسنة، ثم فتاوى الصحابة التي لا يُعلم لها مخالف، فالأحاديث المرسلة عند عدم وجود معارض، فالقياس عند الضرورة.",
                fr = "Textes du Coran et du Hadith en priorité, avis des Compagnons sans désaccord connu, puis Qiyas en dernier recours.",
                en = "Primacy of Quranic and Hadith texts, unopposed verdicts of the Companions, then Qiyas when textual evidence is silent.",
                es = "Primacía de Corán y Hadiz, dictámenes unánimes de los Compañeros y Qiyas como recurso secundario."
            ),
            historicalSpread = QuadText(
                ar = "بغداد، دمشق والقدس، نجد والخليج العربي، وحلقات علمية حول العالم.",
                fr = "Irak, Levant (Damas, Jérusalem), péninsule Arabique et réseaux académiques internationaux.",
                en = "Iraq, Levant (Damascus, Jerusalem), Arabian Peninsula, and international scholarly networks.",
                es = "Irak, Levante (Damasco, Jerusalén), Península Arábiga y centros académicos internacionales."
            ),
            primarySources = QuadText(
                ar = "المسند للإمام أحمد · مسائل الإمام أحمد · المغني لابن قدامة المقدسي · الإنصاف للمرداوي · كشاف القناع للبهوتي · زاد المستقنع",
                fr = "Musnad Ahmad · Al-Mughni (Ibn Qudamah) · Al-Insaf (al-Mardawi) · Kashshaf al-Qina' (al-Buhuti) · Zad al-Mustaqni'",
                en = "Musnad Ahmad · Al-Mughni (Ibn Qudamah) · Al-Insaf (al-Mardawi) · Kashshaf al-Qina' · Zad al-Mustaqni'",
                es = "Musnad Ahmad · Al-Mughni (Ibn Qudamah) · Al-Insaf (al-Mardawi) · Kashshaf al-Qina' · Zad al-Mustaqni'"
            ),
            suggestedAsrJuristicId = "STANDARD",
        ),
    )

    val comparativeTopics: List<ComparativeFiqhTopic> = listOf(
        ComparativeFiqhTopic(
            id = "asr_time",
            title = QuadText(
                ar = "دخول وقت صلاة العصر",
                fr = "Entrée de l'heure d'Al-Asr",
                en = "Start time of Asr prayer",
                es = "Inicio del tiempo de la oración de Asr"
            ),
            sharedFoundation = QuadText(
                ar = "تُصلّى العصر بين انتهاء الظهر وغروب الشمس باتفاق جميع المذاهب.",
                fr = "Toutes les écoles s'accordent sur la fenêtre entre Dhuhr et Maghrib, divergeant sur l'ombre de référence.",
                en = "All schools agree Asr lies between Dhuhr and sunset, differing only on the shadow-length multiple.",
                es = "Todas las escuelas coinciden en la franja entre Dhuhr y el ocaso, variando en la longitud de la sombra."
            ),
            positions = listOf(
                SchoolPositionEntry(
                    "hanafi",
                    QuadText(
                        ar = "يبدأ إذا صار ظل كل شيء مثليه بعد فيء الزوال (رواية أبي حنيفة المشهورة؛ ويفتي الصاحبان بالمثل أيضاً).",
                        fr = "Lorsque l'ombre d'un objet vaut deux fois sa hauteur après le zénith (avis d'Abu Hanifa ; Abu Yusuf et al-Shaybani admettent 1×).",
                        en = "When an object's shadow equals twice its height after zenith (Abu Hanifa; Abu Yusuf & al-Shaybani allow 1×).",
                        es = "Cuando la sombra mide el doble de la altura (opinión de Abu Hanifa; sus dos discípulos admiten 1×)."
                    ),
                    QuadText("المبسوط للسرخسي · الهداية للمرغيناني", "Al-Mabsut · Al-Hidayah", "Al-Mabsut · Al-Hidayah", "Al-Mabsut · Al-Hidayah")
                ),
                SchoolPositionEntry(
                    "maliki",
                    QuadText(
                        ar = "يبدأ إذا صار ظل كل شيء مثله بعد فيء الزوال.",
                        fr = "Lorsque l'ombre égale une fois la hauteur de l'objet plus l'ombre du zénith.",
                        en = "When an object's shadow equals once its height plus the noon shadow.",
                        es = "Cuando la sombra iguala una vez la altura del objeto más la sombra del mediodía."
                    ),
                    QuadText("الموطأ · المدونة الكبرى", "Al-Muwatta · Al-Mudawwanah", "Al-Muwatta · Al-Mudawwanah", "Al-Muwatta · Al-Mudawwanah")
                ),
                SchoolPositionEntry(
                    "shafii",
                    QuadText(
                        ar = "يبدأ بمصير ظل كل شيء مثله بعد فيء الزوال.",
                        fr = "Au ratio d'ombre 1× après l'ombre méridienne.",
                        en = "At 1× object height beyond the meridian shadow.",
                        es = "Con proporción de sombra 1× tras la sombra del mediodía."
                    ),
                    QuadText("الأم للشافعي · المجموع للنووي", "Al-Umm · Al-Majmu'", "Al-Umm · Al-Majmu'", "Al-Umm · Al-Majmu'")
                ),
                SchoolPositionEntry(
                    "hanbali",
                    QuadText(
                        ar = "يبدأ عند مصير ظل الشيء مثله بعد ظل الزوال.",
                        fr = "Au ratio d'ombre 1× après l'ombre du zénith.",
                        en = "At 1× shadow ratio past the zenith shadow.",
                        es = "En la proporción 1× después de la sombra del cenit."
                    ),
                    QuadText("المغني لابن قدامة", "Al-Mughni (Ibn Qudamah)", "Al-Mughni (Ibn Qudamah)", "Al-Mughni (Ibn Qudamah)")
                ),
            ),
            scholarlyNote = QuadText(
                ar = "تتيح إعدادات مواقيت الصلاة في التطبيق التبديل الصريح بين حساب المثل والمثلين وفق اختيارك.",
                fr = "Les réglages de prière vous permettent de basculer explicitement entre le ratio standard (1×) et hanafite (2×).",
                en = "App prayer settings let you explicitly choose between standard (1×) and Hanafi (2×) shadow calculation.",
                es = "Los ajustes de oración permiten elegir explícitamente entre el cálculo estándar (1×) y hanafí (2×)."
            )
        ),

        ComparativeFiqhTopic(
            id = "prayer_hand_posture",
            title = QuadText(
                ar = "هيئة اليدين في القيام للصلاة (القبض والإرسال)",
                fr = "Posture des mains durant la station debout (Qabd / Sadl)",
                en = "Hand posture while standing in Salah (Qabd / Sadl)",
                es = "Postura de las manos de pie en el Salah (Qabd / Sadl)"
            ),
            sharedFoundation = QuadText(
                ar = "الركن المجمع عليه هو القيام مع الخشوع وتلاوة القرآن، وأما موضع اليدين فمن السنن والهيئات المعتبرة في كل مذهب.",
                fr = "La station debout (Qiyam) est un pilier unanime ; le placement des mains relève des modalités prophétiques transmises.",
                en = "Standing (Qiyam) is an agreed pillar; hand placement pertains to transmitted Sunnah postures across schools.",
                es = "Estar de pie (Qiyam) es un pilar unánime; la posición de las manos pertenece a las posturas transmitidas."
            ),
            positions = listOf(
                SchoolPositionEntry(
                    "hanafi",
                    QuadText(ar = "القبض: وضع اليمنى على اليسرى تحت السرة للرجل، وعلى الصدر للمرأة.", fr = "Qabd sous le nombril pour l'homme, sur la poitrine pour la femme.", en = "Qabd: right hand over left below the navel (men), on chest (women).", es = "Qabd bajo el ombligo para hombres, sobre el pecho para mujeres."),
                    QuadText("بدائع الصنائع · الهداية", "Bada'i' al-Sana'i' · Al-Hidayah", "Bada'i' al-Sana'i' · Al-Hidayah", "Bada'i' al-Sana'i' · Al-Hidayah")
                ),
                SchoolPositionEntry(
                    "maliki",
                    QuadText(ar = "المشهور في الفرض السدل (إرسال اليدين إلى الجنب)، مع مشروعية القبض فوق السرة في النفل وعند فريق من المالكية.", fr = "Sadl (bras le long du corps) dans le rite obligatoire selon l'avis majoritaire ; Qabd admis notamment dans le surérogatoire.", en = "Sadl (arms at sides) in the dominant obligatory view; Qabd recognized especially in voluntary prayers.", es = "Sadl (brazos a los lados) como opinión dominante; Qabd admitido especialmente en oraciones voluntarias."),
                    QuadText("المدونة الكبرى · الشرح الكبير للدردير", "Al-Mudawwanah · Al-Sharh al-Kabir", "Al-Mudawwanah · Al-Sharh al-Kabir", "Al-Mudawwanah · Al-Sharh al-Kabir")
                ),
                SchoolPositionEntry(
                    "shafii",
                    QuadText(ar = "القبض: وضع اليمنى على كوع اليسرى تحت الصدر وفوق السرة.", fr = "Qabd sous la poitrine et au-dessus du nombril.", en = "Qabd: right hand over left below the chest and above the navel.", es = "Qabd bajo el pecho y encima del ombligo."),
                    QuadText("المجموع للنووي · الأم", "Al-Majmu' · Al-Umm", "Al-Majmu' · Al-Umm", "Al-Majmu' · Al-Umm")
                ),
                SchoolPositionEntry(
                    "hanbali",
                    QuadText(ar = "القبض تحت السرة في المشهور أو فوقها على الصدر.", fr = "Qabd sous le nombril selon l'avis répandu, ou sur la poitrine.", en = "Qabd below the navel in the standard view, or on the chest.", es = "Qabd bajo el ombligo según la opinión estándar, o sobre el pecho."),
                    QuadText("المغني · كشاف القناع", "Al-Mughni · Kashshaf al-Qina'", "Al-Mughni · Kashshaf al-Qina'", "Al-Mughni · Kashshaf al-Qina'")
                ),
            ),
            scholarlyNote = QuadText(
                ar = "تنوع هذه الهيئات يعكس اختلاف الروايات والاجتهادات المعتبرة دون قدح في صحة صلاة أي مسلم.",
                fr = "Cette diversité reflète des chaînes de transmission et méthodologies anciennes respectées ; toutes les prières demeurent pleinement honorées.",
                en = "This diversity reflects respected classical transmissions; none invalidates the prayer of a believer following a recognized tradition.",
                es = "Esta diversidad refleja transmisiones clásicas respetadas; ninguna invalida la oración de quienes siguen una tradición reconocida."
            )
        ),

        ComparativeFiqhTopic(
            id = "fatiha_basmalah",
            title = QuadText(
                ar = "البسملة في قراءة الفاتحة في الصلاة",
                fr = "La Basmala dans Al-Fatiha durant la prière",
                en = "The Basmalah in Al-Fatiha during prayer",
                es = "La Basmala en Al-Fatiha durante la oración"
            ),
            sharedFoundation = QuadText(
                ar = "تُثبت «بسم الله الرحمن الرحيم» في المصحف الشريف بين السور كلها عدا التوبة، وتختلف المذاهب في حكم قراءتها أو الجهر بها داخل الصلاة.",
                fr = "Toutes les écoles lisent Al-Fatiha et respectent la Basmala ; le débat porte sur son statut de verset de la sourate et sa lecture à voix haute ou basse.",
                en = "All schools honor Al-Fatiha and the Basmalah; scholarly discussion concerns whether it is counted as a verse of Al-Fatiha and recited aloud or softly.",
                es = "Todas las escuelas honran Al-Fatiha y la Basmala; difieren sobre si es aleya de la sura y sobre su recitación en voz alta o baja."
            ),
            positions = listOf(
                SchoolPositionEntry(
                    "hanafi",
                    QuadText(ar = "ليست آية من الفاتحة، وتُقرأ سرّاً بين التعوذ والفاتحة تبركاً.", fr = "Lue silencieusement avant Al-Fatiha (non comptée comme verset propre de la sourate).", en = "Recited silently before Al-Fatiha (not counted as a numbered verse of Al-Fatiha).", es = "Recitada en silencio antes de Al-Fatiha."),
                    QuadText("الهداية · بدائع الصنائع", "Al-Hidayah · Bada'i' al-Sana'i'", "Al-Hidayah · Bada'i' al-Sana'i'", "Al-Hidayah · Bada'i' al-Sana'i'")
                ),
                SchoolPositionEntry(
                    "maliki",
                    QuadText(ar = "في المشهور لا تُقرأ في الفريضة لا سرّاً ولا جهراً خروجاً من الخلاف، ويجوز قراءتها سرّاً عند آخرين.", fr = "Omise dans l'obligatoire selon l'avis mashhur (ou lue à voix basse selon d'autres autorités malikites).", en = "Omitted in obligatory prayer per the dominant view, though silent recitation is permitted by some authorities.", es = "Omitida en la obligatoria según la opinión mayoritaria, aunque algunos eruditos la permiten en voz baja."),
                    QuadText("المدونة · الرسالة للقيرواني", "Al-Mudawwanah · Al-Risalah", "Al-Mudawwanah · Al-Risalah", "Al-Mudawwanah · Al-Risalah")
                ),
                SchoolPositionEntry(
                    "shafii",
                    QuadText(ar = "آية واجبة من الفاتحة وتُجهر في الصلوات الجهرية.", fr = "Comptée comme premier verset d'Al-Fatiha et récitée à voix haute dans les prières à haute voix.", en = "An obligatory verse of Al-Fatiha, recited aloud in audible prayers.", es = "Considerada aleya obligatoria de Al-Fatiha y recitada en voz alta en oraciones audibles."),
                    QuadText("الأم · المجموع للنووي", "Al-Umm · Al-Majmu'", "Al-Umm · Al-Majmu'", "Al-Umm · Al-Majmu'")
                ),
                SchoolPositionEntry(
                    "hanbali",
                    QuadText(ar = "آية من الفاتحة في المشهور وتُقرأ سرّاً في الجهرية والسرية.", fr = "Comptée comme verset et récitée à voix basse même dans les prières à haute voix.", en = "Counted as part of Al-Fatiha and recited silently.", es = "Contada como parte de Al-Fatiha y recitada en voz baja."),
                    QuadText("المغني · كشاف القناع", "Al-Mughni · Kashshaf al-Qina'", "Al-Mughni · Kashshaf al-Qina'", "Al-Mughni · Kashshaf al-Qina'")
                ),
            ),
            scholarlyNote = QuadText(
                ar = "اتفق القراء على حفظ القرآن الكريم كاملاً بين دفتي المصحف، وهذه الفروع تتبع الروايات القرائية والحديثية.",
                fr = "L'intégrité du texte coranique est unanime ; les nuances portent sur le statut liturgique de la Basmala en prière.",
                en = "All traditions preserve the exact same Quranic text; differences concern liturgical recitation rules during Salah.",
                es = "Todas las tradiciones preservan el mismo texto coránico; las diferencias conciernen a la recitación litúrgica."
            )
        ),

        ComparativeFiqhTopic(
            id = "wudu_head_and_feet",
            title = QuadText(
                ar = "مسح الرأس وحكم الرجلين في الوضوء",
                fr = "Essuyage de la tête et des pieds lors du Wudu",
                en = "Wiping the head & washing/wiping feet in Wudu",
                es = "Limpieza de la cabeza y pies en el Wudu"
            ),
            sharedFoundation = QuadText(
                ar = "مرجعه آية الوضوء في سورة المائدة (٥: ٦) وتطبيقها العملي المنقول عبر الروايات الصحيحة.",
                fr = "Fondé sur le verset du Wudu (Coran 5:6) et la lecture/transmission de la pratique prophétique.",
                en = "Grounded in Quran 5:6 and grammatical/textual interpretations alongside transmitted Sunnah.",
                es = "Basado en Corán 5:6 y en las interpretaciones textuales y transmisiones de la Sunna."
            ),
            positions = listOf(
                SchoolPositionEntry(
                    "hanafi",
                    QuadText(ar = "الفرض مسح ربع الرأس، وغسل الرجلين، مع جواز المسح على الخفين بشروطهما.", fr = "Essuyage obligatoire d'au moins 1/4 de la tête ; lavage des pieds ou essuyage des khuffayn.", en = "Wiping at least 1/4 of the head; washing feet (or wiping over khuffayn leather socks).", es = "Limpiar al menos 1/4 de la cabeza; lavar los pies o pasar la mano sobre los khuffayn."),
                    QuadText("الهداية · بدائع الصنائع", "Al-Hidayah · Bada'i' al-Sana'i'", "Al-Hidayah · Bada'i' al-Sana'i'", "Al-Hidayah · Bada'i' al-Sana'i'")
                ),
                SchoolPositionEntry(
                    "maliki",
                    QuadText(ar = "الفرض استيعاب جميع الرأس بالمسح، وغسل الرجلين مع إجازة المسح على الخفين بشروط.", fr = "Essuyage complet de la tête ; lavage des pieds (khuffayn autorisés sous conditions).", en = "Full wiping of the head; washing feet (khuffayn permitted under conditions).", es = "Limpieza completa de la cabeza; lavado de los pies."),
                    QuadText("الرسالة · مختصر خليل", "Al-Risalah · Mukhtasar Khalil", "Al-Risalah · Mukhtasar Khalil", "Al-Risalah · Mukhtasar Khalil")
                ),
                SchoolPositionEntry(
                    "shafii",
                    QuadText(ar = "يكفي مسح جزء من الرأس (والاستيعاب سنة)، ويجب غسل الرجلين مع جواز المسح على الخفين.", fr = "Essuyage d'une partie de la tête (intégralité recommandée) ; lavage des pieds (khuffayn permis).", en = "Wiping part of the head (full recommended); washing feet (khuffayn allowed).", es = "Limpiar parte de la cabeza; lavar los pies (khuffayn permitidos)."),
                    QuadText("الأم · منهاج الطالبين", "Al-Umm · Minhaj al-Talibin", "Al-Umm · Minhaj al-Talibin", "Al-Umm · Minhaj al-Talibin")
                ),
                SchoolPositionEntry(
                    "hanbali",
                    QuadText(ar = "استيعاب الرأس بالمسح في المشهور، وغسل الرجلين مع جواز المسح على الخفين والجوربين.", fr = "Essuyage complet de la tête dans l'avis répandu ; lavage des pieds ou khuffayn/chaussettes épaisses.", en = "Full head wipe in the dominant view; washing feet or wiping over thick socks/khuffayn.", es = "Limpieza completa de la cabeza; lavado de los pies o sobre calcetines gruesos."),
                    QuadText("المغني · زاد المستقنع", "Al-Mughni · Zad al-Mustaqni'", "Al-Mughni · Zad al-Mustaqni'", "Al-Mughni · Zad al-Mustaqni'")
                ),
            ),
            scholarlyNote = QuadText(
                ar = "يلاحظ تعدد القراءات الأصولية للنص القرآني والسنة العملية بين المذاهب الأربعة.",
                fr = "Ces positions reflètent des approches philologiques et traditionnelles documentées depuis les premiers siècles au sein d'Ahl us-Sunnah.",
                en = "These positions reflect documented linguistic and Hadith methodologies among the four Sunni schools.",
                es = "Estas posiciones reflejan metodologías lingüísticas y tradicionistas documentadas entre las cuatro escuelas suníes."
            )
        ),

        ComparativeFiqhTopic(
            id = "combining_prayers",
            title = QuadText(
                ar = "الجمع بين الصلاتين (الظهر والعصر / المغرب والعشاء)",
                fr = "Regroupement des prières (Jam')",
                en = "Combining prayers (Jam' between Dhuhr/Asr & Maghrib/Isha)",
                es = "Unión de oraciones (Yam' entre Dhuhr/Asr y Maghrib/Isha)"
            ),
            sharedFoundation = QuadText(
                ar = "الجمع في عرفة ومزدلفة محل إجماع، وتختلف تفاصيل الجمع في السفر والمطر والحضر.",
                fr = "Le regroupement à Arafat et Muzdalifah fait l'unanimité ; les conditions en voyage, pluie ou résidence diffèrent.",
                en = "Combining at Arafah and Muzdalifah is unanimous; rulings during travel, rain, or residence differ across traditions.",
                es = "La unión en Arafat y Muzdalifah es unánime; las condiciones en viaje, lluvia o residencia varían."
            ),
            positions = listOf(
                SchoolPositionEntry(
                    "hanafi",
                    QuadText(ar = "يُشرع الجمع الحقيقي في الحج (عرفة ومزدلفة)، وفي السفر يُعتمد الجمع الصوري (تأخير الأولى لآخر وقتها وتقديم الثانية لأول وقتها).", fr = "Jam' réel uniquement à Arafat et Muzdalifah ; ailleurs, « Jam' suri » (fin de fenêtre de la 1ère + début de la 2e).", en = "Actual combining only at Arafah/Muzdalifah; during travel, 'Jam' suri' (praying first at end of its window, second at start).", es = "Unión real solo en Arafat y Muzdalifah; en viaje se emplea Jam' suri."),
                    QuadText("الهداية · المبسوط", "Al-Hidayah · Al-Mabsut", "Al-Hidayah · Al-Mabsut", "Al-Hidayah · Al-Mabsut")
                ),
                SchoolPositionEntry(
                    "maliki",
                    QuadText(ar = "يجوز الجمع في السفر والمطر والمرض الشديد في الحالات المقررة بشروطها.", fr = "Autorisé en voyage, par forte pluie nocturne ou maladie avérée selon des conditions précises.", en = "Permitted for valid travel, heavy rain at night, or severe illness under defined conditions.", es = "Permitido en viaje, lluvia intensa o enfermedad bajo condiciones precisas."),
                    QuadText("الرسالة · مختصر خليل", "Al-Risalah · Mukhtasar Khalil", "Al-Risalah · Mukhtasar Khalil", "Al-Risalah · Mukhtasar Khalil")
                ),
                SchoolPositionEntry(
                    "shafii",
                    QuadText(ar = "يجوز جمع التقديم أو التأخير في السفر الطويل وفي المطر للجماعة بالمسجد.", fr = "Jam' de devancement ou de retard autorisé en voyage et par pluie à la mosquée.", en = "Advance or delayed combining permitted during qualifying travel and rain at the mosque.", es = "Permitido adelantar o retrasar en viaje largo y con lluvia en la mezquita."),
                    QuadText("المجموع للنووي · منهاج الطالبين", "Al-Majmu' · Minhaj al-Talibin", "Al-Majmu' · Minhaj al-Talibin", "Al-Majmu' · Minhaj al-Talibin")
                ),
                SchoolPositionEntry(
                    "hanbali",
                    QuadText(ar = "يجوز الجمع في السفر والمرض والمطر والمشقة والريح الشديدة الباردة بشروطها.", fr = "Permis en voyage, maladie, pluie, vent glacial ou contrainte majeure.", en = "Permitted for travel, illness, rain, severe cold wind, or genuine hardship.", es = "Permitido en viaje, enfermedad, lluvia, viento gélido o necesidad apremiante."),
                    QuadText("المغني · كشاف القناع", "Al-Mughni · Kashshaf al-Qina'", "Al-Mughni · Kashshaf al-Qina'", "Al-Mughni · Kashshaf al-Qina'")
                ),
            ),
            scholarlyNote = QuadText(
                ar = "تُبنى هذه الاجتهادات على قراءة أحاديث المواقيت والجمع الواردة في دواوين السنة المعتمدة.",
                fr = "Chaque école appuie sa règle sur son interprétation des hadiths du Prophète ﷺ concernant les fenêtres horaires.",
                en = "Each school grounds its position in transmitted Hadith reports regarding prayer windows and ease.",
                es = "Cada escuela fundamenta su norma en su interpretación de los hadices transmitidos sobre los horarios."
            )
        ),
    )

    fun byId(id: String): FiqhSchoolProfile? = schools.firstOrNull { it.id == id }

    fun displayName(madhhabId: String, lang: AppLanguage): String =
        byId(madhhabId)?.name?.get(lang) ?: unspecifiedLabel.get(lang)
}
