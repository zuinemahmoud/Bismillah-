package com.example.domain

import com.example.i18n.AppLanguage
import com.example.i18n.pickLang

data class RamadanGuideTopic(
    val id: String,
    val categoryId: String, // "virtues", "rulings", "nullifiers", "sunan", "last_ten", "history", "prep"
    val titleAr: String,
    val titleFr: String,
    val titleEn: String,
    val titleEs: String,
    val summaryAr: String,
    val summaryFr: String,
    val summaryEn: String,
    val summaryEs: String,
    val bulletPointsAr: List<String>,
    val bulletPointsFr: List<String>,
    val bulletPointsEn: List<String>,
    val bulletPointsEs: List<String>,
    val sourceAr: String,
    val sourceLatin: String,
) {
    fun title(lang: AppLanguage): String = pickLang(lang, titleAr, titleFr, titleEn, titleEs)
    fun summary(lang: AppLanguage): String = pickLang(lang, summaryAr, summaryFr, summaryEn, summaryEs)
    fun points(lang: AppLanguage): List<String> = when (lang) {
        AppLanguage.AR -> bulletPointsAr
        AppLanguage.FR -> bulletPointsFr
        AppLanguage.EN -> bulletPointsEn
        AppLanguage.ES -> bulletPointsEs
    }

    fun source(lang: AppLanguage): String = if (lang == AppLanguage.AR) sourceAr else sourceLatin
}

data class PreRamadanPrepItem(
    val id: String,
    val titleAr: String,
    val titleFr: String,
    val titleEn: String,
    val titleEs: String,
    val detailAr: String,
    val detailFr: String,
    val detailEn: String,
    val detailEs: String,
) {
    fun title(lang: AppLanguage): String = pickLang(lang, titleAr, titleFr, titleEn, titleEs)
    fun detail(lang: AppLanguage): String = pickLang(lang, detailAr, detailFr, detailEn, detailEs)
}

/**
 * Complete Sunni reference guide covering everything essential about Ramadan:
 * virtues, pillars, what breaks / does not break the fast, Prophetic Sunan,
 * Last Ten Nights & Laylat al-Qadr, Zakat al-Fitr & Qada', historical milestones,
 * and a 3-to-4-month pre-Ramadan preparation plan.
 */
object RamadanGuideCatalog {

    val categories: List<Pair<String, (AppLanguage) -> String>> = listOf(
        "all" to { l -> pickLang(l, "الكل", "Tout", "All", "Todo") },
        "virtues" to { l -> pickLang(l, "الفضائل والأركان", "Vertus & Piliers", "Virtues & Pillars", "Virtudes y Pilares") },
        "nullifiers" to { l -> pickLang(l, "المفطرات والمباحات", "Rompt / Ne rompt pas", "Breaks / Allowed", "Rompe / No rompe") },
        "sunan" to { l -> pickLang(l, "سنن وآداب الصيام", "Sunnas & Adab", "Sunnahs & Adab", "Sunnas y Adab") },
        "last_ten" to { l -> pickLang(l, "القيام والعشر الأواخر", "Tarawih & 10 Nuits", "Tarawih & Qadr", "Tarawih y Qadr") },
        "history" to { l -> pickLang(l, "التاريخ والمغازي", "Histoire en Ramadan", "Ramadan History", "Historia en Ramadán") },
        "prep" to { l -> pickLang(l, "الاستعداد القبلي", "Préparation (3-4 mois)", "Pre-Ramadan Plan", "Preparación") },
    )

    val topics: List<RamadanGuideTopic> = listOf(
        RamadanGuideTopic(
            id = "ram_virtues_obligation",
            categoryId = "virtues",
            titleAr = "مكانة رمضان وحكمة الصيام",
            titleFr = "Statut, vertus et sagesse du Ramadan",
            titleEn = "Virtues, Obligation & Wisdom of Ramadan",
            titleEs = "Virtudes, obligación y sabiduría de Ramadán",
            summaryAr = "شهر أنزل فيه القرآن، وصيامه أحد أركان الإسلام الخمسة لتحقيق التقوى وتزكية النفس.",
            summaryFr = "Le mois où le Coran fut descendu et le 4e pilier de l'Islam, institué pour cultiver la piété (Taqwa).",
            summaryEn = "The month in which the Quran was revealed, one of the five pillars of Islam to attain Taqwa.",
            summaryEs = "El mes en que se reveló el Corán y cuarto pilar del Islam, instituido para alcanzar la piedad.",
            bulletPointsAr = listOf(
                "قوله تعالى: ﴿كُتِبَ عَلَيْكُمُ الصِّيَامُ... لَعَلَّكُمْ تَتَّقُونَ﴾ (البقرة: ١٨٣).",
                "تُفتح فيه أبواب الجنة وتُغلق أبواب النار وتُصفَّد الشياطين (صحيح البخاري ١٨٩٩).",
                "من صام رمضان إيمانًا واحتسابًا غُفر له ما تقدم من ذنبه (صحيح البخاري ١٩٠١).",
                "القرآن وشهر رمضان متلازمان: ﴿شَهْرُ رَمَضَانَ الَّذِي أُنزِلَ فِيهِ الْقُرْآنُ﴾ (البقرة: ١٨٥)."
            ),
            bulletPointsFr = listOf(
                "Coran 2:183 : « Le jeûne vous a été prescrit… afin que vous atteigniez la piété (Taqwa) ».",
                "Les portes du Paradis s'ouvrent, celles de l'Enfer se ferment (Sahih al-Bukhari 1899).",
                "Quiconque jeûne Ramadan avec foi et espérance de la récompense voit ses péchés passés pardonnés (Bukhari 1901).",
                "Mois du Coran par excellence : « C'est le mois de Ramadan au cours duquel le Coran a été descendu » (Coran 2:185)."
            ),
            bulletPointsEn = listOf(
                "Quran 2:183: 'Fasting is prescribed for you... so that you may become mindful of Allah (Taqwa)'.",
                "The gates of Paradise are opened and the gates of Hellfire are closed (Sahih al-Bukhari 1899).",
                "Whoever fasts Ramadan out of sincere faith and seeking reward has past sins forgiven (Bukhari 1901).",
                "Month of the Quran: 'Ramadan is the month in which the Quran was revealed' (Quran 2:185)."
            ),
            bulletPointsEs = listOf(
                "Corán 2:183: «Se os ha prescrito el ayuno... para que alcancéis la piedad».",
                "Se abren las puertas del Paraíso y se cierran las del Infierno (Sahih al-Bujari 1899).",
                "Quien ayuna Ramadán con fe y buscando recompensa obtiene el perdón de sus faltas pasadas (Bujari 1901).",
                "Mes del Corán: «En el mes de Ramadán fue descendido el Corán» (Corán 2:185)."
            ),
            sourceAr = "سورة البقرة ١٨٣-١٨٥ · صحيح البخاري ١٨٩٩-١٩٠١",
            sourceLatin = "Quran 2:183-185 · Sahih al-Bukhari 1899-1901",
        ),
        RamadanGuideTopic(
            id = "ram_pillars_conditions",
            categoryId = "virtues",
            titleAr = "أركان الصيام وشروطه وأعذاره",
            titleFr = "Piliers, conditions et dispenses légitimes",
            titleEn = "Pillars, Conditions & Valid Exemptions",
            titleEs = "Pilares, condiciones y exenciones válidas",
            summaryAr = "يقوم الصيام على النية والإمساك من الفجر إلى غروب الشمس، مع يسر الشريعة عند السفر والمرض.",
            summaryFr = "Le jeûne repose sur l'intention (Niyyah) et l'abstention de Fajr au Maghrib, avec dispense pour le malade ou le voyageur.",
            summaryEn = "Fasting consists of intention (Niyyah) and abstaining from Fajr to Maghrib, with concessions for travel and illness.",
            summaryEs = "El ayuno se basa en la intención (Niyyah) y abstenerse de Fajr a Magrib, con facilidades por viaje o enfermedad.",
            bulletPointsAr = listOf(
                "الإمساك عن المفطرات من طلوع الفجر الصادق إلى غروب الشمس (البقرة: ١٨٧).",
                "تبييت النية: يشترطها الجمهور كل ليلة من الليل، ويكتفي المالكية بنية واحدة لأول الشهر، ويجيز الحنفية نية الضحى.",
                "المريض والمسافر يفطران ويقضيان أيامًا أخر (البقرة: ١٨٥).",
                "العاجز عجزًا دائمًا لمرض لا يُرجى برؤه أو كبر سن يطعم عن كل يوم مسكينًا (فدية)."
            ),
            bulletPointsFr = listOf(
                "Abstention complète de l'aube vraie (Fajr) jusqu'au coucher du soleil (Maghrib) — Coran 2:187.",
                "Intention (Niyyah) : formulée la nuit selon Chafiites/Hanbalites ; une intention globale pour le mois suffit chez les Malikites ; tolérée jusqu'avant le Dhuhr chez les Hanafites.",
                "Dispense pour le voyageur et le malade temporaire, avec rattrapage (Qada') plus tard — Coran 2:185.",
                "Personne âgée ou maladie chronique incurable : versement d'une Fidya (nourrir un pauvre par jour)."
            ),
            bulletPointsEn = listOf(
                "Complete abstention from true dawn (Fajr) until sunset (Maghrib) — Quran 2:187.",
                "Intention (Niyyah): renewed nightly in Shafi'i/Hanbali fiqh; one covering intention in Maliki fiqh; before midday in Hanafi fiqh.",
                "Travelers and the temporarily ill break the fast and make up missed days (Qada') later — Quran 2:185.",
                "Permanent incapacity due to old age or chronic illness: Fidya (feeding one needy person per missed day)."
            ),
            bulletPointsEs = listOf(
                "Abstinencia completa desde el alba verdadera (Fajr) hasta la puesta del sol (Magrib) — Corán 2:187.",
                "Intención (Niyyah): renovada cada noche en Shafi'i/Hanbalí; basta una para el mes en Malikí; admitida antes del mediodía en Hanafí.",
                "El viajero y el enfermo temporal pueden romper el ayuno y recuperarlo después (Qada') — Corán 2:185.",
                "Incapacidad permanente por vejez o enfermedad crónica: Fidya (alimentar a un necesitado por día)."
            ),
            sourceAr = "سورة البقرة ١٨٤-١٨٧ · كتب الفقه في المذاهب الأربعة",
            sourceLatin = "Quran 2:184-187 · 4 Sunni Fiqh Manuals",
        ),
        RamadanGuideTopic(
            id = "ram_what_breaks",
            categoryId = "nullifiers",
            titleAr = "ما يُفطر الصائم في النهار",
            titleFr = "Ce qui rompt le jeûne (Mufattirat)",
            titleEn = "What Invalidates the Fast",
            titleEs = "Lo que anula el ayuno",
            summaryAr = "معرفة المفطرات المجمع عليها يحفظ عبادتك ويمنع الوسوسة.",
            summaryFr = "Connaître clairement ce qui annule réellement le jeûne évite toute confusion.",
            summaryEn = "Knowing clearly what invalidates the fast protects worship and avoids needless doubt.",
            summaryEs = "Conocer con claridad lo que anula el ayuno protege la adoración y evita dudas.",
            bulletPointsAr = listOf(
                "الأكل أو الشرب عمدًا في نهار رمضان.",
                "استدعاء القيء عمدًا (بخلاف من ذرعه القيء فلا قضاء عليه — الترمذي ٧٢٠).",
                "الجماع في نهار رمضان (يُفسد الصوم ويوجب القضاء والكفارة المغلظة).",
                "نزول دم الحيض أو النفاس ولو قبل الغروب بلحظات (يُفطر وتقضي لاحقًا)."
            ),
            bulletPointsFr = listOf(
                "Manger ou boire volontairement durant la journée (entre Fajr et Maghrib).",
                "Se faire vomir délibérément (celui qui vomit involontairement conserve son jeûne — Tirmidhi 720).",
                "Rapports conjugaux en journée (annulent le jeûne et impliquent rattrapage + grande expiation Kaffara).",
                "Menstrues (Hayd) ou lochies (Nifas), même quelques instants avant Maghrib (rattrapage ultérieur uniquement)."
            ),
            bulletPointsEn = listOf(
                "Eating or drinking intentionally between Fajr and Maghrib.",
                "Deliberately inducing vomiting (unintentional vomiting does not break the fast — Tirmidhi 720).",
                "Intimate marital relations during daylight (invalidates the fast with Qada' and major expiation Kaffara).",
                "Onset of menstruation or post-natal bleeding, even moments before sunset (make up days later)."
            ),
            bulletPointsEs = listOf(
                "Comer o beber intencionalmente entre Fajr y Magrib.",
                "Provocarse el vómito deliberadamente (el vómito involuntario no invalida el ayuno — Tirmidhi 720).",
                "Relaciones íntimas durante el día (invalidan el ayuno y requieren Qada' y expiación Kaffara).",
                "Inicio de menstruación o sangrado posparto, aunque sea instantes antes del ocaso (se recupera después)."
            ),
            sourceAr = "صحيح البخاري ١٩٣٦ · سنن الترمذي ٧٢٠ · الإجماع الفقهي",
            sourceLatin = "Bukhari 1936 · Tirmidhi 720 · Juristic Consensus",
        ),
        RamadanGuideTopic(
            id = "ram_what_does_not_break",
            categoryId = "nullifiers",
            titleAr = "أمور لا تُفسد الصيام",
            titleFr = "Ce qui NE rompt PAS le jeûne",
            titleEn = "What Does NOT Break the Fast",
            titleEs = "Lo que NO rompe el ayuno",
            summaryAr = "تيسيرات ثابتة بالنصوص النبوية تزيل الحرج والوسواس.",
            summaryFr = "Des facilités établies par la Sunna pour vivre le jeûne sereinement sans scrupules excessifs.",
            summaryEn = "Sunnah-established concessions that keep fasting serene and free of needless anxiety.",
            summaryEs = "Facilidades establecidas por la Sunna para vivir el ayuno con serenidad.",
            bulletPointsAr = listOf(
                "الأكل أو الشرب ناسيًا: يتم صومه فإنما أطعمه الله وسقاه (صحيح البخاري ١٩٣٣).",
                "استعمال السواك أو فرشاة الأسنان مع تجنب ابتلاع المعجون أو الماء.",
                "الاستحمام والاغتسال للتبرد أو رفع الجنابة بعد الفجر (صحيح البخاري ١٩٢٥).",
                "تذوق الطعام بطرف اللسان للحاجة ثم مجه دون بلع، والحقن غير المغذية."
            ),
            bulletPointsFr = listOf(
                "Manger ou boire par oubli pur : continuez votre jeûne, Allah vous a nourri (Sahih al-Bukhari 1933).",
                "Utiliser le Siwak ou une brosse à dents sans avaler ni eau ni dentifrice.",
                "Prendre une douche pour se rafraîchir ou se purifier (Ghusl) après l'aube (Bukhari 1925).",
                "Goûter un plat du bout de la langue en cuisinant sans rien avaler, ainsi que les injections non nutritives."
            ),
            bulletPointsEn = listOf(
                "Eating or drinking purely by forgetfulness: continue fasting, Allah fed you (Sahih al-Bukhari 1933).",
                "Using the Siwak or toothbrush while avoiding swallowing water or toothpaste.",
                "Showering to cool down or performing Ghusl after Fajr (Bukhari 1925).",
                "Tasting food on the tip of the tongue without swallowing, and non-nutritive medical injections."
            ),
            bulletPointsEs = listOf(
                "Comer o beber por puro olvido: continúa tu ayuno, pues Allah te ha alimentado (Bujari 1933).",
                "Usar el Siwak o cepillo de dientes cuidando no tragar pasta ni agua.",
                "Ducharse para refrescarse o hacer el Ghusl después del alba (Bujari 1925).",
                "Probar comida con la punta de la lengua sin tragar nada e inyecciones no nutritivas."
            ),
            sourceAr = "صحيح البخاري ١٩٢٥، ١٩٣٣ · صحيح مسلم ١١٠٩",
            sourceLatin = "Sahih al-Bukhari 1925, 1933 · Sahih Muslim 1109",
        ),
        RamadanGuideTopic(
            id = "ram_daily_sunan",
            categoryId = "sunan",
            titleAr = "سنن الصيام اليومية وأخلاق الصائم",
            titleFr = "Sunnas quotidiennes & Éthique du jeûneur",
            titleEn = "Daily Prophetic Sunnahs & Character",
            titleEs = "Sunnas diarias y ética del ayunante",
            summaryAr = "الصيام تربية شاملة للجوارح واللسان والإنفاق، وليس مجرد امتناع عن الطعام.",
            summaryFr = "Le jeûne éduque le cœur, la langue et la générosité autant que le corps.",
            summaryEn = "Fasting refines the tongue, heart, and generosity—not merely abstaining from food.",
            summaryEs = "El ayuno educa la lengua, el corazón y la generosidad más allá de abstenerse de comer.",
            bulletPointsAr = listOf(
                "السحور وتأخيره: «تسحروا فإن في السحور بركة» (صحيح البخاري ١٩٢٣).",
                "تعجيل الفطر فور تحقق الغروب على رطبات أو تمرات أو ماء (البخاري ١٩٥٧ · أبو داود ٢٣٥٦).",
                "حفظ اللسان عن اللغو والغضب: «فإن سابّه أحد فليقل إني امرؤ صائم» (البخاري ١٩٠٤).",
                "مضاعفة الجود والصدقة ومدارسة القرآن في ليالي رمضان (صحيح البخاري ٦)."
            ),
            bulletPointsFr = listOf(
                "Prendre le Suhur et le retarder peu avant l'aube : « Prenez le Suhur, il recèle une bénédiction » (Bukhari 1923).",
                "Hâter l'Iftar dès le coucher du soleil, idéalement avec des dattes fraîches/sèches ou de l'eau (Bukhari 1957).",
                "Maîtriser sa colère et sa langue : « Si quelqu'un vous insulte, dites : Je jeûne » (Bukhari 1904).",
                "Multiplier la générosité et la révision du Coran comme le Prophète ﷺ avec Jibril (Bukhari 6)."
            ),
            bulletPointsEn = listOf(
                "Eat Suhur and delay it near Fajr: 'Have Suhur, for in Suhur there is blessing' (Bukhari 1923).",
                "Hasten to break the fast at sunset with fresh/dry dates or water (Bukhari 1957; Abu Dawud 2356).",
                "Guard speech and anger: 'If someone insults you, say: Indeed, I am fasting' (Bukhari 1904).",
                "Increase charity and Quran study daily, following the Prophet ﷺ with Jibril (Bukhari 6)."
            ),
            bulletPointsEs = listOf(
                "Tomar el Suhur y retrasarlo cerca del alba: «Tomad el Suhur, pues en él hay bendición» (Bujari 1923).",
                "Apresurar el Iftar al ocultarse el sol con dátiles o agua (Bujari 1957).",
                "Cuidar la lengua y la ira: «Si alguien te insulta, di: Estoy ayunando» (Bujari 1904).",
                "Multiplicar la caridad y la lectura del Corán como el Profeta ﷺ con Yibril (Bujari 6)."
            ),
            sourceAr = "صحيح البخاري ٦، ١٩٠٤، ١٩٢٣، ١٩٥٧",
            sourceLatin = "Sahih al-Bukhari 6, 1904, 1923, 1957",
        ),
        RamadanGuideTopic(
            id = "ram_night_qadr",
            categoryId = "last_ten",
            titleAr = "التراويح والاعتكاف وليلة القدر",
            titleFr = "Tarawih, I'tikaf & Laylat al-Qadr",
            titleEn = "Tarawih, I'tikaf & Laylat al-Qadr",
            titleEs = "Tarawih, I'tikaf y Laylat al-Qadr",
            summaryAr = "العشر الأواخر ختام الشهر الكريم، وفيها ليلة خير من ألف شهر.",
            summaryFr = "Les dix dernières nuits couronnent le mois et abritent une nuit meilleure que mille mois.",
            summaryEn = "The final ten nights crown Ramadan, containing a night better than a thousand months.",
            summaryEs = "Las últimas diez noches coronan Ramadán, con una noche mejor que mil meses.",
            bulletPointsAr = listOf(
                "صلاة التراويح وقيام الليل إيمانًا واحتسابًا سبب لمغفرة ما تقدم من الذنب (البخاري ٢٠٠٩).",
                "كان النبي ﷺ إذا دخل العشر شدّ مئزره وأحيا ليله وأيقظ أهله (صحيح البخاري ٢٠٢٤).",
                "الاعتكاف في المسجد في العشر الأواخر اقتداءً بسنته ﷺ (صحيح البخاري ٢٠٢٦).",
                "تحري ليلة القدر في الأوتار (٢١، ٢٣، ٢٥، ٢٧، ٢٩) وتكرار: «اللهم إنك عفو تحب العفو فاعفُ عني»."
            ),
            bulletPointsFr = listOf(
                "Tarawih / Qiyam avec foi et sincérité efface les fautes antérieures (Bukhari 2009).",
                "Dans les 10 dernières nuits, le Prophète ﷺ redoublait d'efforts, veillait la nuit et réveillait sa famille (Bukhari 2024).",
                "La retraite spirituelle (I'tikaf) à la mosquée durant ces dix nuits est une Sunna confirmée (Bukhari 2026).",
                "Rechercher Laylat al-Qadr (Sourate 97) dans les nuits impaires avec le du'a enseigné à Aïcha (Tirmidhi 3513)."
            ),
            bulletPointsEn = listOf(
                "Praying Tarawih/Qiyam in Ramadan with faith brings forgiveness of past sins (Bukhari 2009).",
                "In the final ten nights, the Prophet ﷺ tightened his belt, stayed awake at night, and woke his family (Bukhari 2024).",
                "Spiritual retreat (I'tikaf) in the mosque during the last ten days is a confirmed Sunnah (Bukhari 2026).",
                "Seek Laylat al-Qadr (Surah 97) especially on odd nights (21, 23, 25, 27, 29) with the du'a of Tirmidhi 3513."
            ),
            bulletPointsEs = listOf(
                "Orar Tarawih / Qiyam con fe trae el perdón de faltas anteriores (Bujari 2009).",
                "En las diez últimas noches, el Profeta ﷺ redoblaba su adoración y despertaba a su familia (Bujari 2024).",
                "El retiro espiritual (I'tikaf) en la mezquita los últimos diez días es Sunna confirmada (Bujari 2026).",
                "Buscar Laylat al-Qadr (Sura 97) en las noches impares repitiendo la súplica de Tirmidhi 3513."
            ),
            sourceAr = "سورة القدر · صحيح البخاري ٢٠٠٩، ٢٠٢٤، ٢٠٢٦ · الترمذي ٣٥١٣",
            sourceLatin = "Surah 97 · Bukhari 2009, 2024, 2026 · Tirmidhi 3513",
        ),
        RamadanGuideTopic(
            id = "ram_history_milestones",
            categoryId = "history",
            titleAr = "محطات تاريخية كبرى في رمضان",
            titleFr = "Grands événements historiques de Ramadan",
            titleEn = "Historic Milestones in Ramadan",
            titleEs = "Grandes hitos históricos en Ramadán",
            summaryAr = "شهر انتصار الحق والفتح والوحي عبر تاريخ الإسلام.",
            summaryFr = "Ramadan n'est pas un mois d'inactivité : il a marqué les plus grands tournants de la Sira.",
            summaryEn = "Ramadan has historically been a month of pivotal spiritual and historical milestones.",
            summaryEs = "Ramadán ha marcado los acontecimientos más decisivos de la historia islámica.",
            bulletPointsAr = listOf(
                "نزول القرآن الكريم في ليلة القدر بمكة المكرمة (ليلة ٢١/أواخر رمضان قبل الهجرة بـ ١٣ عامًا).",
                "غزوة بدر الكبرى: ١٧ رمضان سنة ٢ هـ — يوم الفرقان.",
                "فتح مكة المكرمة: ٢٠ رمضان سنة ٨ هـ — دخول مكة سلمًا وتطهير الكعبة من الأصنام.",
                "غزوة تبوك في بعض أحداثها وتجهيزها وفتح الأندلس ومعركة عين جالوت (٢٥ رمضان ٦٥٨ هـ)."
            ),
            bulletPointsFr = listOf(
                "Début de la Révélation du Saint Coran durant Laylat al-Qadr à la grotte de Hira.",
                "Bataille de Badr (17 Ramadan 2 H) : le Jour du Discernement (Yawm al-Furqan).",
                "Libération de La Mecque (20 Ramadan 8 H) : entrée pacifique et pardon général mémorable.",
                "Tout au long de l'histoire : un mois d'endurance, de solidarité et de transmission du savoir."
            ),
            bulletPointsEn = listOf(
                "Beginning of the Holy Quran's revelation on Laylat al-Qadr at Mount Hira.",
                "Battle of Badr (17 Ramadan 2 AH): Yawm al-Furqan (Day of Criterion).",
                "Conquest of Makkah (20 Ramadan 8 AH): peaceful entry and universal pardon.",
                "Across history: a blessed month of resilience, mercy, and preservation of sacred knowledge."
            ),
            bulletPointsEs = listOf(
                "Inicio de la revelación del Sagrado Corán en Laylat al-Qadr en Hira.",
                "Batalla de Badr (17 Ramadán 2 H): Día del Discernimiento (Yawm al-Furqan).",
                "Apertura de La Meca (20 Ramadán 8 H): entrada pacífica y perdón general.",
                "A lo largo de la historia: mes de constancia, solidaridad y transmisión del saber."
            ),
            sourceAr = "سيرة ابن هشام · صحيح البخاري (كتاب المغازي)",
            sourceLatin = "Sirat Ibn Hisham · Sahih al-Bukhari (Book of Expeditions)",
        ),
        RamadanGuideTopic(
            id = "ram_pre_prep_guide",
            categoryId = "prep",
            titleAr = "خطة الاستعداد قبل رمضان بـ ٣ إلى ٤ أشهر",
            titleFr = "Plan de préparation (3 à 4 mois avant Ramadan)",
            titleEn = "3–4 Month Pre-Ramadan Preparation Plan",
            titleEs = "Plan de preparación (3-4 meses antes de Ramadán)",
            summaryAr = "السلف كانوا يدعون الله ستة أشهر أن يبلغهم رمضان — البداية المبكرة تصنع الفارق.",
            summaryFr = "Commencer à préparer son corps, son Coran et ses rattrapages 3–4 mois avant permet d'accueillir Ramadan prêt.",
            summaryEn = "Preparing Qada' fasts, Quran habits, and heart readiness 3–4 months early transforms Ramadan.",
            summaryEs = "Preparar los días pendientes (Qada'), la lectura del Corán y el corazón 3-4 meses antes marca la diferencia.",
            bulletPointsAr = listOf(
                "إحصاء وإتمام أيام القضاء المتبقية من رمضان الماضي قبل دخول شهر رمضان الجديد.",
                "ترويض النفس بصيام التطوع (الإثنين والخميس والأيام البيض وصيام شعبان — البخاري ١٩٦٩).",
                "تحديد ورد يومي ثابت للقرآن الكريم (من نصف جزء إلى جزء) للتهيئة للختمة.",
                "تنقية القلب من الشحناء وتجهيز ميزانية الصدقات وزكاة المال والفطر مبكرًا."
            ),
            bulletPointsFr = listOf(
                "Vérifier et rattraper tous les jours manqués (Qada') de l'année passée avant le nouveau Ramadan.",
                "S'habituer progressivement par le jeûne volontaire (lundis/jeudis, Jours Blancs et mois de Cha'ban — Bukhari 1969).",
                "Fixer dès maintenant un wird quotidien de Coran (ex. 4 à 10 pages/jour) et utiliser le plan Khatm de l'app.",
                "Apaiser ses relations familiales, planifier son sommeil/Suhur et prévoir un budget d'aumône."
            ),
            bulletPointsEn = listOf(
                "Count and complete any remaining Qada' fasts from last year before the new Ramadan begins.",
                "Build stamina with voluntary fasts (Mon/Thu, White Days, and Sha'ban — Sahih al-Bukhari 1969).",
                "Establish a consistent daily Quran reading habit now to ease smoothly into a Ramadan Khatm.",
                "Mend family ties, set sleep/Suhur rhythms, and budget Zakat/Sadaqah ahead of the month."
            ),
            bulletPointsEs = listOf(
                "Contar y completar los días de ayuno pendientes (Qada') del año anterior antes del nuevo Ramadán.",
                "Acostumbrar el cuerpo con ayunos voluntarios (lunes/jueves, días blancos y Sha'ban — Bujari 1969).",
                "Fijar una lectura diaria constante del Corán para lograr el Khatm con serenidad.",
                "Reconciliar lazos familiares, organizar el descanso y planificar el presupuesto de caridad."
            ),
            sourceAr = "صحيح البخاري ١٩٦٩ (صيام شعبان) · الآثار المروية عن السلف في الاستعداد",
            sourceLatin = "Sahih al-Bukhari 1969 (Sha'ban fasting) · Classical Spirituality",
        ),
    )

    val preRamadanChecklist: List<PreRamadanPrepItem> = listOf(
        PreRamadanPrepItem(
            id = "prep_qada",
            titleAr = "إتمام قضاء الأيام الفائتة من رمضان السابق",
            titleFr = "Terminer mes rattrapages (Qada') de l'an dernier",
            titleEn = "Finish Qada' make-up fasts from last year",
            titleEs = "Completar los días pendientes (Qada') del año pasado",
            detailAr = "مراجعة ما تبقى من أيام القضاء وإتمامها قبل دخول رمضان.",
            detailFr = "À compléter idéalement avant la fin de Cha'ban.",
            detailEn = "Complete ideally before the end of Sha'ban.",
            detailEs = "Completar idealmente antes de finalizar Sha'ban.",
        ),
        PreRamadanPrepItem(
            id = "prep_sunnah_fast",
            titleAr = "التدرج بصيام الإثنين والخميس أو الأيام البيض",
            titleFr = "Reprendre le jeûne volontaire (Lun/Jeu ou Jours Blancs)",
            titleEn = "Warm up with Mon/Thu or White Day fasts",
            titleEs = "Practicar ayunos voluntarios (Lun/Jue o Días Blancos)",
            detailAr = "تهيئة الجسد والروح على الصيام قبل حلول الشهر.",
            detailFr = "Prépare le corps et le métabolisme sereinement.",
            detailEn = "Prepares body and spirit calmly for Ramadan.",
            detailEs = "Prepara el cuerpo y el espíritu con serenidad.",
        ),
        PreRamadanPrepItem(
            id = "prep_quran_wird",
            titleAr = "تحديد خطة الختمة اليومية في القرآن",
            titleFr = "Définir mon objectif Coran / Khatm quotidien",
            titleEn = "Set my daily Quran / Khatm reading goal",
            titleEs = "Definir mi meta diaria del Corán / Khatm",
            detailAr = "اختيار مقدار القراءة اليومية (حزب، جزء، أو صفحات ثابتة).",
            detailFr = "4 pages après chaque prière = 1 Juz par jour (1 Khatm en 30j).",
            detailEn = "4 pages after each prayer = 1 Juz/day (1 full Khatm).",
            detailEs = "4 páginas tras cada oración = 1 Juz al día (1 Khatm completo).",
        ),
        PreRamadanPrepItem(
            id = "prep_duas_list",
            titleAr = "تجهيز قائمة الأدعية الشخصية والأهل",
            titleFr = "Préparer ma liste personnelle de Du'as",
            titleEn = "Write my personal Ramadan Du'a list",
            titleEs = "Preparar mi lista personal de súplicas (Du'as)",
            detailAr = "جمع أهم ما تدعو به لنفسك ووالديك وأهلك والأمة قبل الإفطار والسحر.",
            detailFr = "Pour les moments exaucés avant Iftar et au dernier tiers de la nuit.",
            detailEn = "For answered moments before Iftar and in the last third of the night.",
            detailEs = "Para los momentos previos al Iftar y el último tercio de la noche.",
        ),
        PreRamadanPrepItem(
            id = "prep_zakat_budget",
            titleAr = "التخطيط للصدقات وزكاة المال وزكاة الفطر",
            titleFr = "Planifier mon budget Sadaqah & Zakat al-Fitr",
            titleEn = "Plan Sadaqah & Zakat al-Fitr budget",
            titleEs = "Planificar el presupuesto de Sadaqah y Zakat al-Fitr",
            detailAr = "مراجعة حول الزكاة وحساب زكاة الفطر لأفراد الأسرة.",
            detailFr = "Vérifier votre Zakat annuelle et anticiper les dons réguliers.",
            detailEn = "Review annual Zakat eligibility and regular charity.",
            detailEs = "Revisar el Zakat anual y la caridad regular.",
        ),
        PreRamadanPrepItem(
            id = "prep_knowledge",
            titleAr = "مراجعة أحكام الصيام وما يفطر وما لا يفطر",
            titleFr = "Réviser les règles du jeûne dans le Guide général",
            titleEn = "Review fasting rulings in the General Guide",
            titleEs = "Repasar las reglas del ayuno en la Guía general",
            detailAr = "تجنب الأخطاء الشائعة ومعرفة رخص السفر والمرض.",
            detailFr = "Maîtriser les piliers, dispenses et bonnes manières.",
            detailEn = "Know the pillars, concessions, and Prophetic etiquette.",
            detailEs = "Conocer pilares, excepciones y etiqueta profética.",
        ),
    )
}
