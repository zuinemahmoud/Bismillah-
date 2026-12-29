package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.items as lazyItems
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.data.catalog.FiqhSchoolCatalog
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.UniversalLibrarySearch
import com.example.data.local.MemorizationProgressEntity
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.ui.RafiqViewModel
import com.example.ui.components.ProvenancePill
import com.example.ui.components.formatLocalized
import com.example.ui.components.formatLocalizedDigits

private data class LearningStep(
    val number: Int,
    val titleAr: String,
    val titleFr: String,
    val titleEn: String,
    val titleEs: String,
    val detailAr: String,
    val detailFr: String,
    val detailEn: String,
    val detailEs: String,
    val refAr: String,
    val refLatin: String,
) {
    fun title(lang: AppLanguage) = pickLang(lang, titleAr, titleFr, titleEn, titleEs)
    fun detail(lang: AppLanguage) = pickLang(lang, detailAr, detailFr, detailEn, detailEs)
    fun reference(lang: AppLanguage) = if (lang == AppLanguage.AR) refAr else refLatin
}

private data class FlashCardEntry(
    val frontAr: String,
    val frontFr: String,
    val frontEn: String,
    val frontEs: String,
    val backAr: String,
    val backFr: String,
    val backEn: String,
    val backEs: String,
    val refAr: String,
    val refLatin: String,
) {
    fun front(lang: AppLanguage) = pickLang(lang, frontAr, frontFr, frontEn, frontEs)
    fun back(lang: AppLanguage) = pickLang(lang, backAr, backFr, backEn, backEs)
    fun reference(lang: AppLanguage) = if (lang == AppLanguage.AR) refAr else refLatin
}

private data class QuizQuestion(
    val questionAr: String,
    val questionFr: String,
    val questionEn: String,
    val questionEs: String,
    val optionsAr: List<String>,
    val optionsFr: List<String>,
    val optionsEn: List<String>,
    val optionsEs: List<String>,
    val correctIndex: Int,
    val refAr: String,
    val refLatin: String,
) {
    fun question(lang: AppLanguage) = pickLang(lang, questionAr, questionFr, questionEn, questionEs)
    fun options(lang: AppLanguage) = when (lang) {
        AppLanguage.AR -> optionsAr
        AppLanguage.FR -> optionsFr
        AppLanguage.EN -> optionsEn
        AppLanguage.ES -> optionsEs
    }
    fun reference(lang: AppLanguage) = if (lang == AppLanguage.AR) refAr else refLatin
}

private val wuduSteps = listOf(
    LearningStep(
        1,
        "النية والتسمية", "Intention & Bismillah", "Intention & Bismillah", "Intención y Bismillah",
        "استحضار النية في القلب للوضوء وقول بسم الله.",
        "Formuler l'intention dans le cœur et prononcer Bismillah.",
        "Make the intention in the heart and say Bismillah.",
        "Formular la intención en el corazón y decir Bismillah.",
        "صحيح البخاري ١ · سورة المائدة ٦", "Sahih Al-Bukhari 1 · Quran 5:6"
    ),
    LearningStep(
        2,
        "غسل الكفين ثلاثاً", "Lavage des mains (3×)", "Wash both hands (3×)", "Lavar las manos (3×)",
        "غسل اليدين إلى الرسغين مع تخليل ما بين الأصابع.",
        "Laver les deux mains jusqu'aux poignets en passant entre les doigts.",
        "Wash both hands up to the wrists, interlacing the fingers.",
        "Lavar ambas manos hasta las muñecas entrelazando los dedos.",
        "صحيح البخاري ١٥٩", "Sahih Al-Bukhari 159"
    ),
    LearningStep(
        3,
        "المضمضة والاستنشاق ثلاثاً", "Rinçage bouche & nez (3×)", "Rinse mouth & nose (3×)", "Enjuagar boca y nariz (3×)",
        "إدارة الماء في الفم ثم الاستنشاق والاستنثار باليسرى.",
        "Se rincer la bouche puis inspirer et expirer l'eau par le nez.",
        "Rinse the mouth, then sniff water gently and blow it out.",
        "Enjuagar la boca e inhalar suavemente agua por la nariz y expulsarla.",
        "صحيح البخاري ١٥٩", "Sahih Al-Bukhari 159"
    ),
    LearningStep(
        4,
        "غسل الوجه ثلاثاً", "Lavage du visage (3×)", "Wash the face (3×)", "Lavar el rostro (3×)",
        "من منابت شعر الرأس إلى الذقن طولاً ومن الأذن إلى الأذن عرضاً.",
        "Des racines des cheveux au menton, d'une oreille à l'autre.",
        "From hairline to chin, and from one ear to the other.",
        "Desde la línea del cabello hasta la barbilla y de oreja a oreja.",
        "سورة المائدة ٦", "Quran 5:6"
    ),
    LearningStep(
        5,
        "غسل اليدين إلى المرفقين ثلاثاً", "Avant-bras jusqu'aux coudes (3×)", "Forearms to elbows (3×)", "Antebrazos hasta los codos (3×)",
        "البدء بالذراع اليمنى ثم اليسرى مع إدخال المرفقين في الغسل.",
        "Commencer par le bras droit puis le gauche, coudes inclus.",
        "Start with the right arm then the left, including the elbows.",
        "Comenzar por el brazo derecho y luego el izquierdo, incluyendo los codos.",
        "سورة المائدة ٦", "Quran 5:6"
    ),
    LearningStep(
        6,
        "مسح الرأس والأذنين", "Essuyage de la tête & oreilles", "Wipe head & ears", "Pasar la mano por cabeza y orejas",
        "إمرار اليدين المبلولتين على الرأس مرة واحدة ثم مسح الأذنين.",
        "Passer les mains humides sur la tête puis essuyer les oreilles.",
        "Pass wet hands over the head once, then wipe the ears.",
        "Pasar las manos húmedas por la cabeza y limpiar las orejas.",
        "سورة المائدة ٦ · صحيح البخاري ١٨٥", "Quran 5:6 · Sahih Al-Bukhari 185"
    ),
    LearningStep(
        7,
        "غسل الرجلين إلى الكعبين ثلاثاً", "Lavage des pieds jusqu'aux chevilles (3×)", "Wash feet to ankles (3×)", "Lavar los pies hasta los tobillos (3×)",
        "غسل الرجل اليمنى ثم اليسرى مع العقبين وتخليل الأصابع.",
        "Pied droit puis gauche en vérifiant les talons et entre les orteils.",
        "Wash the right foot then the left, including heels and between toes.",
        "Lavar el pie derecho y luego el izquierdo, talones y entre los dedos.",
        "سورة المائدة ٦ · صحيح البخاري ١٦٣", "Quran 5:6 · Sahih Al-Bukhari 163"
    ),
)

private val salahSteps = listOf(
    LearningStep(
        1,
        "استقبال القبلة والنية", "Orientation vers la Qibla & Intention", "Face the Qiblah & Intention", "Orientarse hacia la Qibla e Intención",
        "التوجه نحو الكعبة المشرفة واستحضار نية الصلاة المفروضة أو النافلة.",
        "Se tourner vers la Kaaba et formuler l'intention de la prière concernée.",
        "Face the Kaaba and make the intention for the specific prayer.",
        "Orientarse hacia la Kaaba y formular la intención de la oración.",
        "سورة البقرة ١٤٤ · صحيح البخاري ١", "Quran 2:144 · Sahih Al-Bukhari 1"
    ),
    LearningStep(
        2,
        "تكبيرة الإحرام", "Takbirat al-Ihram", "Opening Takbir", "Takbir de apertura",
        "رفع اليدين وقول «الله أكبر» للدخول في الصلاة بخشوع.",
        "Lever les mains et prononcer « Allahu Akbar » pour entrer en prière.",
        "Raise the hands and say 'Allahu Akbar' to enter prayer.",
        "Levantar las manos y decir «Allahu Akbar» para iniciar la oración.",
        "صحيح البخاري ٧٥٧", "Sahih Al-Bukhari 757"
    ),
    LearningStep(
        3,
        "قراءة سورة الفاتحة", "Lecture de Sourate Al-Fatiha", "Recite Surah Al-Fatiha", "Recitar la Sura Al-Fatiha",
        "ركن واجب في كل ركعة، وتتلوها سورة أو آيات في الركعتين الأوليين.",
        "Pilier de chaque rak'a (suivie d'une sourate dans les 2 premières).",
        "Obligatory pillar of every rak'ah, followed by verses in the first two.",
        "Pilar de cada rak'ah, seguida de otra sura en las dos primeras.",
        "صحيح البخاري ٧٥٦", "Sahih Al-Bukhari 756"
    ),
    LearningStep(
        4,
        "الركوع والطمأنينة", "Inclinaison (Ruku')", "Bowing (Ruku')", "Inclinación (Ruku')",
        "الركوع باطمئنان وقول «سبحان ربي العظيم».",
        "S'incliner avec sérénité en prononçant « Subhana Rabbiyal 'Adhim ».",
        "Bow calmly and say 'Subhana Rabbiyal 'Adhim'.",
        "Inclinarse con serenidad diciendo «Subhana Rabbiyal 'Adhim».",
        "صحيح البخاري ٧٥٧ · صحيح مسلم ٧٧٢", "Sahih Al-Bukhari 757 · Muslim 772"
    ),
    LearningStep(
        5,
        "الاعتدال من الركوع", "Redressement (I'tidal)", "Standing up (I'tidal)", "Incorporación (I'tidal)",
        "القيام مستوياً وقول «سمع الله لمن حمده، ربنا ولك الحمد».",
        "Se relever droit : « Sami'Allahu liman hamidah, Rabbana wa lakal hamd ».",
        "Stand upright saying 'Sami'Allahu liman hamidah, Rabbana wa lakal hamd'.",
        "Erguirse recto diciendo «Sami'Allahu liman hamidah, Rabbana wa lakal hamd».",
        "صحيح البخاري ٧٨٩", "Sahih Al-Bukhari 789"
    ),
    LearningStep(
        6,
        "السجدتان", "Deux prosternations (Sujud)", "Two prostrations (Sujud)", "Dos postraciones (Sujud)",
        "السجود على الأعضاء السبعة وقول «سبحان ربي الأعلى» مع الجلوس بينهما.",
        "Se prosterner sur les 7 membres en prononçant « Subhana Rabbiyal A'la ».",
        "Prostrate on the seven limbs saying 'Subhana Rabbiyal A'la'.",
        "Postrarse sobre los siete puntos diciendo «Subhana Rabbiyal A'la».",
        "صحيح البخاري ٨١٢", "Sahih Al-Bukhari 812"
    ),
    LearningStep(
        7,
        "التشهد والتسليم", "Tachahhud final & Taslim", "Final Tashahhud & Taslim", "Tashahhud final y Taslim",
        "قراءة التشهد والصلاة الإبراهيمية ثم التسليم يميناً وشمالاً.",
        "S'asseoir pour le Tachahhud et la prière ibrahimique, puis saluer à droite et à gauche.",
        "Recite the Tashahhud and Abrahamic blessing, then conclude with Salam.",
        "Recitar el Tashahhud y la bendición abrahámica, y concluir con el Salam.",
        "صحيح البخاري ٨٣١ · صحيح مسلم ٤٠٢", "Sahih Al-Bukhari 831 · Muslim 402"
    ),
)

private val flashcardsData = listOf(
    FlashCardEntry(
        "ما هو الركن الأعظم في كل ركعة؟",
        "Quel est le pilier dans chaque rak'a ?",
        "What is the obligatory pillar in every rak'ah?",
        "¿Cuál es el pilar obligatorio en cada rak'ah?",
        "قراءة سورة الفاتحة في كل ركعة (ركن واجب).",
        "Lire Sourate Al-Fatiha dans chaque rak'a (pilier obligatoire).",
        "Reciting Surah Al-Fatiha in every rak'ah.",
        "Recitar la Sura Al-Fatiha en cada rak'ah.",
        "صحيح البخاري ٧٥٦", "Sahih Al-Bukhari 756"
    ),
    FlashCardEntry(
        "ما هي الأيام البيض؟",
        "Que sont les « Jours Blancs » ?",
        "What are the White Days?",
        "¿Qué son los Días Blancos?",
        "الأيام 13 و14 و15 من كل شهر قمري — صيام مستحب.",
        "Les 13e, 14e et 15e jours de chaque mois lunaire — jeûne recommandé.",
        "The 13th, 14th, and 15th days of each lunar month — recommended fast.",
        "Los días 13, 14 y 15 de cada mes lunar — ayuno recomendado.",
        "صحيح البخاري ١٩٨١", "Sahih Al-Bukhari 1981"
    ),
    FlashCardEntry(
        "ما أول ما نزل من القرآن الكريم؟",
        "Quels sont les premiers versets révélés ?",
        "What were the first verses revealed?",
        "¿Cuáles fueron las primeras aleyas reveladas?",
        "أول 5 آيات من سورة العلق (96: 1-5).",
        "Les 5 premiers versets de Sourate Al-'Alaq (96:1-5).",
        "The first 5 verses of Surah Al-'Alaq (96:1-5).",
        "Las primeras 5 aleyas de la Sura Al-'Alaq (96:1-5).",
        "صحيح البخاري ٣", "Sahih Al-Bukhari 3"
    ),
    FlashCardEntry(
        "ما الفرق بين روايتي حفص وورش؟",
        "Différence entre Hafs et Warsh ?",
        "Difference between Hafs and Warsh?",
        "¿Diferencia entre Hafs y Warsh?",
        "روايتان متواترتان صحيحتان لقراءة القرآن الكريم ولكل منهما أحكامها المستقلة.",
        "Deux riwayat authentiques et distinctes de lecture du Coran — jamais mélangées.",
        "Two authentic, distinct Quranic transmissions never mixed.",
        "Dos transmisiones coránicas auténticas y distintas.",
        "علم القراءات المتواترة", "Qira'at Sciences"
    ),
    FlashCardEntry(
        "من مؤلف كتاب «الموطأ»؟",
        "Qui a composé « Al-Muwatta » ?",
        "Who compiled 'Al-Muwatta'?",
        "¿Quién compiló «Al-Muwatta»?",
        "الإمام مالك بن أنس رحمه الله — وهو أصل المذهب المالكي.",
        "L'Imam Malik ibn Anas, référence majeure de l'école malikite.",
        "Imam Malik ibn Anas, foundational work of the Maliki school.",
        "El Imam Malik ibn Anas, obra fundacional de la escuela malikí.",
        "التراث الإسلامي الكلاسيكي", "Maliki Classical Heritage"
    ),
    FlashCardEntry(
        "ما الفرق بين السند والمتن في علم الحديث؟",
        "Quelle différence entre Sanad et Matn en sciences du hadith ?",
        "What is the difference between Sanad and Matn?",
        "¿Qué diferencia hay entre Sanad y Matn?",
        "السند هو سلسلة الرواة الذين نقلوا الحديث، والمتن هو نص الكلام المروي.",
        "Le Sanad est la chaîne des transmetteurs ; le Matn est le texte rapporté.",
        "Sanad is the chain of narrators; Matn is the reported text.",
        "El Sanad es la cadena de transmisores; el Matn es el texto transmitido.",
        "مصطلح الحديث الكلاسيكي", "Classical Hadith Sciences"
    ),
    FlashCardEntry(
        "كم مذهباً فقهياً سنياً يعرضها التطبيق بالتوازن ودون فرض؟",
        "Combien d'écoles juridiques sunnites l'application présente-t-elle ?",
        "How many Sunni jurisprudence schools are presented in the app?",
        "¿Cuántas escuelas jurídicas suníes presenta la aplicación?",
        "أربعة مذاهب رئيسية: الحنفية والمالكية والشافعية والحنبلية.",
        "Quatre écoles principales : Hanafite, Malikite, Chafiite et Hanbalite.",
        "Four principal Sunni schools: Hanafi, Maliki, Shafi'i, and Hanbali.",
        "Cuatro escuelas principales: Hanafí, Malikí, Shafi'í y Hanbalí.",
        "دليل المذاهب الأربعة في التطبيق", "4 Sunni Madhahib Catalog"
    ),
    FlashCardEntry(
        "ما المدينة التي تأسس فيها جامع القرويين عام ٨٥٩ م؟",
        "Dans quelle ville fut fondée Al-Qarawiyyin en 859 ?",
        "In which city was Al-Qarawiyyin founded in 859 CE?",
        "¿En qué ciudad se fundó Al-Qarawiyyin en 859 d. C.?",
        "مدينة فاس في المغرب الكبير، ويُعد من أقدم مراكز العلم التاريخية.",
        "Fès (Maghreb), l'un des plus anciens centres historiques du savoir.",
        "Fes (Maghreb), one of the oldest historic centers of learning.",
        "Fez (Magreb), uno de los centros históricos del saber más antiguos.",
        "التاريخ الإسلامي الموثّق (٨٥٩ م)", "Documented History (859 CE)"
    ),
)

private val verifiedQuiz = listOf(
    QuizQuestion(
        "كم عدد سور القرآن الكريم؟",
        "Combien de sourates compte le Saint Coran ?",
        "How many surahs are in the Holy Quran?",
        "¿Cuántas suras tiene el Sagrado Corán?",
        listOf("110", "112", "114", "120"),
        listOf("110", "112", "114", "120"),
        listOf("110", "112", "114", "120"),
        listOf("110", "112", "114", "120"),
        2,
        "إجماع المصحف الشريف (١١٤ سورة)", "Consensus of the Mushaf (114 surahs)"
    ),
    QuizQuestion(
        "ما السورة التي لا تبدأ بالبسملة؟",
        "Quelle sourate ne commence pas par la Basmala ?",
        "Which surah does not start with the Basmala?",
        "¿Qué sura no comienza con la Basmala?",
        listOf("الفاتحة (1)", "التوبة (9)", "الكهف (18)", "الناس (114)"),
        listOf("Al-Fatiha (1)", "At-Tawbah (9)", "Al-Kahf (18)", "An-Nas (114)"),
        listOf("Al-Fatiha (1)", "At-Tawbah (9)", "Al-Kahf (18)", "An-Nas (114)"),
        listOf("Al-Fatiha (1)", "At-Tawbah (9)", "Al-Kahf (18)", "An-Nas (114)"),
        1,
        "المصحف العثماني — سورة التوبة", "Uthmani Mushaf — Surah 9"
    ),
    QuizQuestion(
        "ما أول ما نزل من القرآن في بدء الوحي؟",
        "Quelle est la première révélation reçue ?",
        "What was the very first Quranic revelation?",
        "¿Cuál fue la primera revelación coránica?",
        listOf("سورة الفاتحة", "أول سورة العلق (96: 1-5)", "سورة المزمل", "سورة الإخلاص"),
        listOf("Al-Fatiha", "Al-'Alaq (96:1-5)", "Al-Muzzammil", "Al-Ikhlas"),
        listOf("Al-Fatiha", "Al-'Alaq (96:1-5)", "Al-Muzzammil", "Al-Ikhlas"),
        listOf("Al-Fatiha", "Al-'Alaq (96:1-5)", "Al-Muzzammil", "Al-Ikhlas"),
        1,
        "صحيح البخاري ٣", "Sahih Al-Bukhari 3"
    ),
    QuizQuestion(
        "كم عدد آيات سورة الفاتحة؟",
        "Combien de versets contient Sourate Al-Fatiha ?",
        "How many verses are in Surah Al-Fatiha?",
        "¿Cuántas aleyas contiene la Sura Al-Fatiha?",
        listOf("5", "6", "7", "8"),
        listOf("5", "6", "7", "8"),
        listOf("5", "6", "7", "8"),
        listOf("5", "6", "7", "8"),
        2,
        "سورة الحجر ٨٧ (السبع المثاني)", "Quran 15:87 (As-Sab' al-Mathani)"
    ),
    QuizQuestion(
        "ما السورة التي تُعدّ ركناً في كل ركعة من الصلاة؟",
        "Quel est le pilier obligatoire dans chaque rak'a ?",
        "Which surah is an obligatory pillar in every rak'ah?",
        "¿Qué sura es un pilar obligatorio en cada rak'ah?",
        listOf("سورة الإخلاص", "سورة الفاتحة", "سورة الملك", "آية الكرسي"),
        listOf("Sourate Al-Ikhlas", "Sourate Al-Fatiha", "Sourate Al-Mulk", "Ayat al-Kursi"),
        listOf("Surah Al-Ikhlas", "Surah Al-Fatiha", "Surah Al-Mulk", "Ayat al-Kursi"),
        listOf("Sura Al-Ikhlas", "Sura Al-Fatiha", "Sura Al-Mulk", "Ayat al-Kursi"),
        1,
        "صحيح البخاري ٧٥٦", "Sahih Al-Bukhari 756"
    ),
    QuizQuestion(
        "في أي شهر قمري بدأ نزول القرآن الكريم؟",
        "Dans quel mois lunaire le Coran a-t-il été révélé ?",
        "In which lunar month did the Quran's revelation begin?",
        "¿En qué mes lunar comenzó la revelación del Corán?",
        listOf("محرم", "رجب", "رمضان", "ذو الحجة"),
        listOf("Mouharram", "Rajab", "Ramadan", "Dhou al-Hijja"),
        listOf("Muharram", "Rajab", "Ramadan", "Dhul-Hijjah"),
        listOf("Muharram", "Rajab", "Ramadán", "Dhul-Hiyyah"),
        2,
        "سورة البقرة ١٨٥", "Quran 2:185"
    ),
    QuizQuestion(
        "من هو مؤلف كتاب «الموطأ»؟",
        "Quel est l'auteur du célèbre recueil « Al-Muwatta » ?",
        "Who authored the famous collection 'Al-Muwatta'?",
        "¿Quién es el autor de la colección «Al-Muwatta»?",
        listOf("الإمام البخاري", "الإمام مالك", "الإمام مسلم", "الإمام النووي"),
        listOf("Imam Al-Bukhari", "Imam Malik", "Imam Muslim", "Imam An-Nawawi"),
        listOf("Imam Al-Bukhari", "Imam Malik", "Imam Muslim", "Imam An-Nawawi"),
        listOf("Imam Al-Bukhari", "Imam Malik", "Imam Muslim", "Imam An-Nawawi"),
        1,
        "التراث الإسلامي — المذهب المالكي", "Classical Heritage — Maliki School"
    ),
    QuizQuestion(
        "متى يُنهى عن الصيام وفق السنة النبوية؟",
        "Quel jour le jeûne est-il interdit selon la Sunna ?",
        "On which days is fasting prohibited according to the Sunnah?",
        "¿Qué días está prohibido ayunar según la Sunna?",
        listOf("يوم عرفة", "عاشوراء", "أيام العيدين", "يوم الخميس"),
        listOf("Le jour d'Arafat", "Le 10 Mouharram", "Les jours d'Aïd", "Le jeudi"),
        listOf("Day of Arafah", "10th Muharram", "Eid days", "Thursdays"),
        listOf("Día de Arafah", "10 de Muharram", "Días de Eid", "Jueves"),
        2,
        "صحيح البخاري ١٩٩١", "Sahih Al-Bukhari 1991"
    ),
    QuizQuestion(
        "ما المقصود بـ «المتن» في علم مصطلح الحديث؟",
        "Que désigne le « Matn » en sciences du hadith ?",
        "What does 'Matn' mean in Hadith sciences?",
        "¿Qué significa «Matn» en las ciencias del hadiz?",
        listOf("اسم الراوي فقط", "سلسلة الرواة", "نص الحديث المروي", "رقم الكتاب"),
        listOf("Le nom du rapporteur", "La chaîne de transmission", "Le texte du hadith rapporté", "Le numéro du livre"),
        listOf("The narrator's name", "The chain of narrators", "The text of the hadith", "The book number"),
        listOf("El nombre del narrador", "La cadena de transmisores", "El texto del hadiz", "El número del libro"),
        2,
        "مصطلح الحديث الكلاسيكي", "Classical Hadith Sciences"
    ),
    QuizQuestion(
        "كم منطقة من التراث الإسلامي العالمي يوثقها التطبيق بهيكل موحد؟",
        "Combien de régions du patrimoine islamique mondial sont couvertes dans l'application ?",
        "How many global Islamic heritage regions are documented in the app?",
        "¿Cuántas regiones del patrimonio islámico mundial cubre la app?",
        listOf("٥ مناطق", "١٠ مناطق", "١٥ منطقة", "٢٠ منطقة"),
        listOf("5 régions", "10 régions", "15 régions", "20 régions"),
        listOf("5 regions", "10 regions", "15 regions", "20 regions"),
        listOf("5 regiones", "10 regiones", "15 regiones", "20 regiones"),
        3,
        "موسوعة التراث الإسلامي العالمي في التطبيق", "World Heritage Catalog (20 regions)"
    ),
)

@Composable
fun LearningScreen(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    memorization: List<MemorizationProgressEntity>,
    onOpenMemorization: () -> Unit,
    onOpenQuran: () -> Unit = {},
    onOpenLibrary: () -> Unit = {},
    onOpenEncyclopedia: () -> Unit = {},
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    var tabIndex by remember { mutableIntStateOf(6) } // Default to the 16 Domains overview in LOT 9
    var expandedDomainId by remember { mutableStateOf<String?>("quran") }
    var levelFilter by remember { mutableStateOf("Tous") }
    var flashcardIdx by remember { mutableIntStateOf(0) }
    var flashcardFlipped by remember { mutableStateOf(false) }
    var quizIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    com.example.ui.components.SoberScreenBackdrop(
        darkImageRes = com.example.R.drawable.img_bg_arch_courtyard,
        darkAlpha = 0.22f,
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(4.dp)) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("learning_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = pickLang(lang, "رجوع", "Retour", "Back", "Volver"))
            }
            Text(
                pickLang(lang, "التعلّم الإسلامي", "Apprentissage islamique", "Islamic Learning", "Aprendizaje islámico"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        val pathsCount = UniversalLibrarySearch.learningPaths.size.formatLocalized(arabicDigits)
        val madhhabCount = FiqhSchoolCatalog.schools.size.formatLocalized(arabicDigits)
        val domainsCount = com.example.data.catalog.LearningDomainsCatalog.all16Domains.size.formatLocalized(arabicDigits)
        PrimaryScrollableTabRow(selectedTabIndex = tabIndex, edgePadding = 16.dp) {
            Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text(pickLang(lang, "المسارات ($pathsCount)", "Parcours ($pathsCount)", "Paths ($pathsCount)", "Rutas ($pathsCount)")) }, modifier = Modifier.testTag("learning_tab_0"))
            Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text(pickLang(lang, "الوضوء", "Ablutions", "Wudu", "Abluciones")) }, modifier = Modifier.testTag("learning_tab_1"))
            Tab(selected = tabIndex == 2, onClick = { tabIndex = 2 }, text = { Text(pickLang(lang, "الصلاة", "Prière", "Prayer", "Oración")) }, modifier = Modifier.testTag("learning_tab_2"))
            Tab(selected = tabIndex == 3, onClick = { tabIndex = 3 }, text = { Text(pickLang(lang, "البطاقات", "Fiches", "Cards", "Tarjetas")) }, modifier = Modifier.testTag("learning_tab_3"))
            Tab(selected = tabIndex == 4, onClick = { tabIndex = 4 }, text = { Text(pickLang(lang, "اختبار", "Quiz", "Quiz", "Cuestionario")) }, modifier = Modifier.testTag("learning_tab_4"))
            Tab(selected = tabIndex == 5, onClick = { tabIndex = 5 }, text = { Text(pickLang(lang, "المذاهب ($madhhabCount)", "Écoles de Fiqh ($madhhabCount)", "Fiqh Schools ($madhhabCount)", "Escuelas Fiqh ($madhhabCount)")) }, modifier = Modifier.testTag("learning_tab_5"))
            Tab(selected = tabIndex == 6, onClick = { tabIndex = 6 }, text = { Text(pickLang(lang, "المحاور ($domainsCount)", "Domaines ($domainsCount)", "Domains ($domainsCount)", "Dominios ($domainsCount)")) }, modifier = Modifier.testTag("learning_tab_6"))
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (tabIndex) {
                0 -> {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val levels = listOf(
                                "Tous" to pickLang(lang, "الكل", "Tous", "All", "Todos"),
                                "Débutant" to pickLang(lang, "مبتدئ", "Débutant", "Beginner", "Principiante"),
                                "Intermédiaire" to pickLang(lang, "متوسط", "Intermédiaire", "Intermediate", "Intermedio"),
                                "Avancé" to pickLang(lang, "متقدم", "Avancé", "Advanced", "Avanzado"),
                                "Enfants" to pickLang(lang, "للأطفال", "Enfants", "Kids", "Niños"),
                            )
                            lazyItems(levels) { (key, label) ->
                                FilterChip(
                                    selected = levelFilter == key,
                                    onClick = { levelFilter = key },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                    val filteredPaths = UniversalLibrarySearch.learningPaths.filter {
                        levelFilter == "Tous" || it.level.equals(levelFilter, ignoreCase = true)
                    }
                    items(filteredPaths, key = { it.id }) { lp ->
                        val steps = lp.stepsFor(lang)
                        val completedCount = steps.indices.count { i -> "${lp.id}_$i" in settings.completedLearningSteps }
                        val pct = completedCount.toFloat() / steps.size.coerceAtLeast(1)
                        val levelLabel = lp.levelLabel(lang)
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(lp.titleAr, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                        if (lang != AppLanguage.AR) {
                                            Text(lp.title(lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    ProvenancePill(
                                        text = "$levelLabel · ${completedCount.formatLocalized(arabicDigits)}/${steps.size.formatLocalized(arabicDigits)}"
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { pct },
                                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(5.dp))
                                )
                                steps.forEachIndexed { i, stepLabel ->
                                    val key = "${lp.id}_$i"
                                    val isDone = key in settings.completedLearningSteps
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.toggleLearningStepCompleted(key) }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            if (isDone) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            formatLocalizedDigits(stepLabel, arabicDigits),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Text(
                            pickLang(
                                lang,
                                "محتوى تعليمي تدريجي — لا يُعدّ فتوى شرعية رسمية.",
                                "Support éducatif progressif — ne constitue pas une fatwa officielle.",
                                "Progressive educational guide — not an official fatwa.",
                                "Guía educativa progresiva — no constituye una fatwa oficial."
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                1 -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        ) {
                            Text(
                                pickLang(
                                    lang,
                                    "الخطوات الأساسية للوضوء وفق القرآن والسنة. للتفاصيل الفقهية بين المذاهب راجع كتب الفقه أو العلماء الموثوقين.",
                                    "Étapes essentielles des ablutions (Wudu) fondées sur le Coran et la Sunna. Pour les divergences détaillées d'école, consultez un ouvrage de Fiqh ou un savant qualifié.",
                                    "Essential steps of ablution (Wudu) based on Quran and Sunnah. Consult qualified scholars for school-specific details.",
                                    "Pasos esenciales de la ablución (Wudu) basados en el Corán y la Sunna. Consulta a eruditos cualificados para detalles de cada escuela."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    items(wuduSteps, key = { it.number }) { step -> StepCard(step, lang, arabicDigits) }
                }

                2 -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        ) {
                            Text(
                                pickLang(
                                    lang,
                                    "معالم أساسية لأداء الصلاة اليومية. لأي مسألة خاصة راجع أهل العلم الموثوقين.",
                                    "Repères fondamentaux de la prière quotidienne (Salah). En cas de question particulière, référez-vous aux savants reconnus.",
                                    "Core guide to daily prayer (Salah). Consult recognized scholars for specific rulings.",
                                    "Guía fundamental de la oración diaria (Salah). Consulta a eruditos reconocidos para casos particulares."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    items(salahSteps, key = { it.number }) { step -> StepCard(step, lang, arabicDigits) }
                    item {
                        Spacer(Modifier.height(4.dp))
                        val memCount = memorization.size.formatLocalized(arabicDigits)
                        OutlinedButton(onClick = onOpenMemorization, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(8.dp))
                            Text(
                                pickLang(
                                    lang,
                                    "فتح متابعة الحفظ ($memCount سور)",
                                    "Ouvrir la mémorisation ($memCount sourates suivies)",
                                    "Open memorization ($memCount surahs tracked)",
                                    "Abrir memorización ($memCount suras seguidas)"
                                )
                            )
                        }
                    }
                }

                3 -> {
                    val safeIdx = flashcardIdx.coerceIn(0, flashcardsData.lastIndex)
                    val card = flashcardsData[safeIdx]
                    val cardPos = "${(safeIdx + 1).formatLocalized(arabicDigits)} / ${flashcardsData.size.formatLocalized(arabicDigits)}"
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { flashcardFlipped = !flashcardFlipped }
                                .testTag("learning_flashcard"),
                            shape = RoundedCornerShape(22.dp),
                            color = if (flashcardFlipped) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ProvenancePill(
                                    text = "$cardPos · ${
                                        if (flashcardFlipped) pickLang(lang, "الإجابة", "Réponse", "Answer", "Respuesta")
                                        else pickLang(lang, "السؤال", "Question", "Question", "Pregunta")
                                    }"
                                )
                                Text(
                                    text = formatLocalizedDigits(
                                        if (flashcardFlipped) card.back(lang) else card.front(lang),
                                        arabicDigits
                                    ),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                if (flashcardFlipped) {
                                    val refText = formatLocalizedDigits(card.reference(lang), arabicDigits)
                                    Text(
                                        pickLang(lang, "المرجع: $refText", "Référence : $refText", "Reference: $refText", "Referencia: $refText"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    Text(
                                        pickLang(lang, "المس لإظهار الإجابة", "Touchez pour révéler la réponse", "Tap to reveal answer", "Toca para ver la respuesta"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedButton(
                                onClick = { flashcardIdx = (safeIdx - 1 + flashcardsData.size) % flashcardsData.size; flashcardFlipped = false },
                                shape = RoundedCornerShape(12.dp)
                            ) { Text(pickLang(lang, "السابقة", "Précédente", "Previous", "Anterior")) }
                            Button(
                                onClick = { flashcardIdx = (safeIdx + 1) % flashcardsData.size; flashcardFlipped = false },
                                shape = RoundedCornerShape(12.dp)
                            ) { Text(pickLang(lang, "التالية", "Suivante", "Next", "Siguiente")) }
                        }
                    }
                }

                4 -> {
                    item {
                        val bestStr = "${settings.quizBestScore.formatLocalized(arabicDigits)}/${verifiedQuiz.size.formatLocalized(arabicDigits)}"
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.Quiz, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    pickLang(lang, "اختبار موثّق بالمراجع", "Quiz vérifié avec références", "Verified Quiz with References", "Cuestionario verificado"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            ProvenancePill(
                                text = pickLang(
                                    lang,
                                    "الأعلى: $bestStr",
                                    "Record : $bestStr",
                                    "Best: $bestStr",
                                    "Récord: $bestStr"
                                )
                            )
                        }
                    }
                    if (finished) {
                        item {
                            val scoreStr = "${score.formatLocalized(arabicDigits)} / ${verifiedQuiz.size.formatLocalized(arabicDigits)}"
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.School, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
                                    Text(
                                        pickLang(lang, "النتيجة: $scoreStr", "Score : $scoreStr", "Score: $scoreStr", "Puntuación: $scoreStr"),
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        pickLang(
                                            lang,
                                            "كل إجابة مدعومة بمرجعها الموثّق.",
                                            "Chaque réponse était appuyée par sa référence exacte.",
                                            "Every answer was backed by its verified reference.",
                                            "Cada respuesta está respaldada por su referencia exacta."
                                        ),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Button(onClick = {
                                        quizIndex = 0
                                        score = 0
                                        selectedOption = null
                                        finished = false
                                    }, shape = RoundedCornerShape(12.dp)) {
                                        Text(pickLang(lang, "إعادة المحاولة", "Recommencer", "Restart", "Reiniciar"))
                                    }
                                }
                            }
                        }
                    } else {
                        val q = verifiedQuiz[quizIndex]
                        val qProgress = "${(quizIndex + 1).formatLocalized(arabicDigits)} / ${verifiedQuiz.size.formatLocalized(arabicDigits)}"
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        pickLang(lang, "سؤال $qProgress", "Question $qProgress", "Question $qProgress", "Pregunta $qProgress"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Text(formatLocalizedDigits(q.question(lang), arabicDigits), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    q.options(lang).forEachIndexed { idx, opt ->
                                        val isPicked = selectedOption == idx
                                        val isRight = idx == q.correctIndex
                                        val bg = when {
                                            selectedOption == null -> MaterialTheme.colorScheme.surface
                                            isRight -> MaterialTheme.colorScheme.primaryContainer
                                            isPicked -> MaterialTheme.colorScheme.errorContainer
                                            else -> MaterialTheme.colorScheme.surface
                                        }
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(enabled = selectedOption == null) {
                                                    selectedOption = idx
                                                    if (idx == q.correctIndex) score++
                                                },
                                            shape = RoundedCornerShape(12.dp),
                                            color = bg,
                                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(formatLocalizedDigits(opt, arabicDigits), style = MaterialTheme.typography.bodyMedium)
                                                if (selectedOption != null && isRight) {
                                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    }
                                    if (selectedOption != null) {
                                        val refText = formatLocalizedDigits(q.reference(lang), arabicDigits)
                                        Text(
                                            pickLang(lang, "المرجع: $refText", "Référence : $refText", "Reference: $refText", "Referencia: $refText"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Button(
                                            onClick = {
                                                if (quizIndex + 1 < verifiedQuiz.size) {
                                                    quizIndex++
                                                    selectedOption = null
                                                } else {
                                                    viewModel.updateQuizBestScore(score)
                                                    finished = true
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text(
                                                if (quizIndex + 1 < verifiedQuiz.size) pickLang(lang, "السؤال التالي", "Question suivante", "Next question", "Siguiente pregunta")
                                                else pickLang(lang, "عرض النتيجة", "Voir le résultat", "See result", "Ver resultado")
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                5 -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    pickLang(
                                        lang,
                                        "الاختيار الحالي: ${FiqhSchoolCatalog.displayName(settings.selectedMadhhabId, lang)}",
                                        "Choix actuel : ${FiqhSchoolCatalog.displayName(settings.selectedMadhhabId, lang)}",
                                        "Current choice: ${FiqhSchoolCatalog.displayName(settings.selectedMadhhabId, lang)}",
                                        "Selección actual: ${FiqhSchoolCatalog.displayName(settings.selectedMadhhabId, lang)}"
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    FiqhSchoolCatalog.educationalDisclaimer.get(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FilterChip(
                                    selected = settings.selectedMadhhabId == FiqhSchoolCatalog.DEFAULT_MADHHAB_ID,
                                    onClick = { viewModel.setSelectedMadhhab(FiqhSchoolCatalog.DEFAULT_MADHHAB_ID) },
                                    label = { Text(FiqhSchoolCatalog.unspecifiedLabel.get(lang)) },
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("learning_madhhab_unspecified")
                                )
                            }
                        }
                    }

                    items(FiqhSchoolCatalog.schools, key = { it.id }) { school ->
                        val isSelected = settings.selectedMadhhabId == school.id
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("learning_madhhab_${school.id}"),
                            shape = RoundedCornerShape(18.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                if (isSelected) 1.3.dp else 0.6.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(school.name.ar, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        if (lang != AppLanguage.AR) {
                                            Text(school.name.get(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { viewModel.setSelectedMadhhab(school.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.heightIn(min = 48.dp).testTag("learning_select_madhhab_${school.id}")
                                    ) {
                                        Text(
                                            if (isSelected) pickLang(lang, "مختار", "Sélectionnée", "Selected", "Seleccionada")
                                            else pickLang(lang, "اختيار", "Choisir", "Select", "Elegir")
                                        )
                                    }
                                }
                                Text(
                                    formatLocalizedDigits(school.eponymAndEra.get(lang), arabicDigits),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    pickLang(
                                        lang,
                                        "الأصول والمنهج: ${school.usulMethodology.ar}",
                                        "Méthodologie (Usul) : ${school.usulMethodology.fr}",
                                        "Methodology (Usul): ${school.usulMethodology.en}",
                                        "Metodología (Usul): ${school.usulMethodology.es}"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    pickLang(
                                        lang,
                                        "الانتشار التاريخي: ${school.historicalSpread.ar}",
                                        "Présence historique : ${school.historicalSpread.fr}",
                                        "Historical spread: ${school.historicalSpread.en}",
                                        "Presencia histórica: ${school.historicalSpread.es}"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    pickLang(
                                        lang,
                                        "المصادر الكلاسيكية: ${school.primarySources.ar}",
                                        "Sources classiques : ${school.primarySources.fr}",
                                        "Classical works: ${school.primarySources.en}",
                                        "Obras clásicas: ${school.primarySources.es}"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                school.suggestedAsrJuristicId?.let { asrId ->
                                    if (!settings.asrJuristic.equals(asrId, ignoreCase = true)) {
                                        OutlinedButton(
                                            onClick = { viewModel.setAsrJuristic(asrId) },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text(
                                                pickLang(
                                                    lang,
                                                    "تطبيق حساب العصر الموافق اختيارياً",
                                                    "Appliquer le calcul d'Asr correspondant (optionnel)",
                                                    "Apply matching Asr calculation (optional)",
                                                    "Aplicar cálculo de Asr correspondiente (opcional)"
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            pickLang(
                                lang,
                                "مسائل فقهية مقارنة باحترام",
                                "Jurisprudence comparée avec respect",
                                "Respectful Comparative Fiqh",
                                "Jurisprudencia comparada con respeto"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    items(FiqhSchoolCatalog.comparativeTopics, key = { it.id }) { topic ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().testTag("comparative_topic_${topic.id}"),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(topic.title.get(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(formatLocalizedDigits(topic.sharedFoundation.get(lang), arabicDigits), style = MaterialTheme.typography.bodySmall)
                                topic.positions.forEach { pos ->
                                    val schoolName = FiqhSchoolCatalog.byId(pos.schoolId)?.name?.get(lang) ?: pos.schoolId
                                    val isUserSchool = settings.selectedMadhhabId == pos.schoolId
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isUserSchool) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                        else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(schoolName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            Text(formatLocalizedDigits(pos.summary.get(lang), arabicDigits), style = MaterialTheme.typography.bodySmall)
                                            Text(pos.sourceRef.get(lang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                        }
                                    }
                                }
                                Text(
                                    formatLocalizedDigits(topic.scholarlyNote.get(lang), arabicDigits),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                6 -> {
                    learningDomainsItems(
                        viewModel = viewModel,
                        settings = settings,
                        quizTotalCount = verifiedQuiz.size,
                        expandedDomainId = expandedDomainId,
                        onToggleExpand = { id -> expandedDomainId = if (expandedDomainId == id) null else id },
                        onSelectLearningTab = { idx -> tabIndex = idx },
                        onOpenQuran = onOpenQuran,
                        onOpenLibrary = onOpenLibrary,
                        onOpenEncyclopedia = onOpenEncyclopedia,
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun StepCard(step: LearningStep, lang: AppLanguage, arabicDigits: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${step.number.formatLocalized(arabicDigits)}. ${step.title(lang)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (lang != AppLanguage.AR) {
                    ProvenancePill(text = step.titleAr)
                }
            }
            Text(
                formatLocalizedDigits(step.detail(lang), arabicDigits),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val refText = formatLocalizedDigits(step.reference(lang), arabicDigits)
            Text(
                pickLang(lang, "المصدر: $refText", "Source : $refText", "Source: $refText", "Fuente: $refText"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}
