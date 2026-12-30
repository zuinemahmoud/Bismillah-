package com.example.domain

import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.TimeZone

enum class HajjForm(val id: String, val labelAr: String, val labelFr: String, val labelEn: String, val labelEs: String) {
    TAMATTU(
        "tamattu",
        "التمتع",
        "Tamattu' (recommandé)",
        "Tamattu' (recommended)",
        "Tamattu' (recomendado)",
    ),
    QIRAN(
        "qiran",
        "القران",
        "Qiran",
        "Qiran",
        "Qiran",
    ),
    IFRAD(
        "ifrad",
        "الإفراد",
        "Ifrad",
        "Ifrad",
        "Ifrad",
    ),
}

data class RitualStep(
    val id: String,
    val order: Int,
    val dayLabelAr: String,
    val dayLabelFr: String,
    val dayLabelEn: String,
    val dayLabelEs: String,
    val titleAr: String,
    val titleFr: String,
    val titleEn: String,
    val titleEs: String,
    val summaryFr: String,
    val summaryAr: String,
    val summaryEn: String,
    val summaryEs: String,
    val category: String, // "rukn" (pilier), "wajib" (obligatoire), "sunnah" (recommandé)
    val sourceLatin: String,
    val sourceAr: String,
)

data class MiqatInfo(
    val id: String,
    val nameAr: String,
    val nameLatin: String,
    val regionFr: String,
    val regionAr: String,
    val regionEn: String,
    val regionEs: String,
    val distanceKmApprox: Int,
)

data class HajjDuaItem(
    val id: String,
    val titleAr: String,
    val titleFr: String,
    val titleEn: String,
    val titleEs: String,
    val arabic: String,
    val transliteration: String,
    val fr: String,
    val en: String,
    val es: String,
    val sourceAr: String,
    val sourceLatin: String,
    val isQuranVerse: Boolean = false,
)

data class ChecklistEntry(
    val id: String,
    val labelAr: String,
    val labelFr: String,
    val labelEn: String,
    val labelEs: String,
)

data class HajjUmrahTrackerState(
    val selectedHajjForm: String = HajjForm.TAMATTU.id,
    val completedUmrahSteps: Set<String> = emptySet(),
    val completedHajjSteps: Set<String> = emptySet(),
    val tawafCount: Int = 0,
    val saiCount: Int = 0,
    val checkedPackItems: Set<String> = emptySet(),
) {
    val currentForm: HajjForm
        get() = HajjForm.entries.firstOrNull { it.id == selectedHajjForm } ?: HajjForm.TAMATTU
}

object HajjUmrahStateCodec {
    fun encode(state: HajjUmrahTrackerState): String {
        val root = JSONObject()
        root.put("selectedHajjForm", state.selectedHajjForm)
        root.put("completedUmrahSteps", JSONArray(state.completedUmrahSteps.sorted()))
        root.put("completedHajjSteps", JSONArray(state.completedHajjSteps.sorted()))
        root.put("tawafCount", state.tawafCount.coerceIn(0, 7))
        root.put("saiCount", state.saiCount.coerceIn(0, 7))
        root.put("checkedPackItems", JSONArray(state.checkedPackItems.sorted()))
        return root.toString()
    }

    fun decode(rawJson: String): HajjUmrahTrackerState {
        if (rawJson.isBlank()) return HajjUmrahTrackerState()
        return runCatching {
            val root = JSONObject(rawJson)
            val formRaw = root.optString("selectedHajjForm", HajjForm.TAMATTU.id)
            val safeForm = HajjForm.entries.firstOrNull { it.id == formRaw }?.id ?: HajjForm.TAMATTU.id
            HajjUmrahTrackerState(
                selectedHajjForm = safeForm,
                completedUmrahSteps = parseStringSet(root.optJSONArray("completedUmrahSteps")),
                completedHajjSteps = parseStringSet(root.optJSONArray("completedHajjSteps")),
                tawafCount = root.optInt("tawafCount", 0).coerceIn(0, 7),
                saiCount = root.optInt("saiCount", 0).coerceIn(0, 7),
                checkedPackItems = parseStringSet(root.optJSONArray("checkedPackItems")),
            )
        }.getOrDefault(HajjUmrahTrackerState())
    }

    private fun parseStringSet(arr: JSONArray?): Set<String> {
        if (arr == null) return emptySet()
        val out = mutableSetOf<String>()
        for (i in 0 until arr.length()) {
            val s = arr.optString(i).trim()
            if (s.isNotEmpty()) out.add(s)
        }
        return out
    }
}

object HajjUmrahCatalog {

    val UMRAH_STEPS: List<RitualStep> = listOf(
        RitualStep(
            id = "u_ihram",
            order = 1,
            dayLabelAr = "الميقات",
            dayLabelFr = "Au Miqat",
            dayLabelEn = "At Miqat",
            dayLabelEs = "En el Miqat",
            titleAr = "الإحرام والتلبية",
            titleFr = "Ihram & intention (Talbiyah)",
            titleEn = "Ihram & Talbiyah",
            titleEs = "Ihram y Talbiyah",
            summaryFr = "Se purifier (ghusl), revêtir l'Ihram avant ou au Miqat, formuler l'intention de l'Omra et réciter la Talbiyah jusqu'au début du Tawaf.",
            summaryAr = "الاغتسال، لبس الإحرام قبل الميقات أو عنده، النية للعمرة، والإكثار من التلبية حتى بدء الطواف.",
            summaryEn = "Perform ghusl, wear Ihram before or at the Miqat, intend Umrah, and recite the Talbiyah until Tawaf begins.",
            summaryEs = "Realizar el ghusl, vestir el Ihram en el Miqat, formular la intención de la Umrah y recitar la Talbiyah.",
            category = "rukn",
            sourceLatin = "Sahih al-Bukhari 1545 · Muslim 1184",
            sourceAr = "صحيح البخاري ١٥٤٥ · مسلم ١١٨٤",
        ),
        RitualStep(
            id = "u_tawaf",
            order = 2,
            dayLabelAr = "الحرم",
            dayLabelFr = "Kaaba",
            dayLabelEn = "Kaaba",
            dayLabelEs = "Kaaba",
            titleAr = "طواف العمرة (٧ أشواط)",
            titleFr = "Tawaf (7 tours autour de la Kaaba)",
            titleEn = "Tawaf (7 circuits around Kaaba)",
            titleEs = "Tawaf (7 vueltas a la Kaaba)",
            summaryFr = "En état d'ablutions, commencer et terminer chaque tour face à la Pierre Noire dans le sens anti-horaire. Entre le Coin Yéménite et la Pierre Noire : « Rabbana atina... ».",
            summaryAr = "على طهارة، البدء والانتهاء عند الحجر الأسود سبعة أشواط، والإكثار من الذكر والدعاء؛ وبين الركن اليماني والحجر الأسود: ربنا آتنا...",
            summaryEn = "With wudu, complete 7 counter-clockwise circuits starting and ending at the Black Stone, reciting dhikr and Qur'an 2:201 between the Yemeni Corner and Black Stone.",
            summaryEs = "Con ablución, realizar 7 vueltas en sentido antihorario desde la Piedra Negra recitando dhikr y Corán 2:201.",
            category = "rukn",
            sourceLatin = "Sahih Muslim 1218",
            sourceAr = "صحيح مسلم ١٢١٨",
        ),
        RitualStep(
            id = "u_maqam",
            order = 3,
            dayLabelAr = "مقام إبراهيم",
            dayLabelFr = "Maqam Ibrahim",
            dayLabelEn = "Maqam Ibrahim",
            dayLabelEs = "Maqam Ibrahim",
            titleAr = "ركعتا الطواف وماء زمزم",
            titleFr = "2 rak'at & eau de Zamzam",
            titleEn = "2 rak'at & Zamzam water",
            titleEs = "2 rak'at y agua de Zamzam",
            summaryFr = "Prier deux rak'at derrière Maqam Ibrahim (ou n'importe où dans la mosquée si la foule est dense), puis boire de l'eau de Zamzam en faisant des invocations.",
            summaryAr = "صلاة ركعتين خلف مقام إبراهيم أو في أي موضع بالمسجد عند الزحام، ثم الشرب من ماء زمزم مع الدعاء.",
            summaryEn = "Pray 2 rak'at behind Maqam Ibrahim (or anywhere in the mosque if crowded), then drink Zamzam water with du'a.",
            summaryEs = "Rezar 2 rak'at detrás de Maqam Ibrahim y beber agua de Zamzam haciendo súplicas.",
            category = "sunnah",
            sourceLatin = "Sahih Muslim 1218",
            sourceAr = "صحيح مسلم ١٢١٨",
        ),
        RitualStep(
            id = "u_sai",
            order = 4,
            dayLabelAr = "الصفا والمروة",
            dayLabelFr = "Safa & Marwa",
            dayLabelEn = "Safa & Marwa",
            dayLabelEs = "Safa y Marwa",
            titleAr = "السعي (٧ أشواط)",
            titleFr = "Sa'y (7 trajets Safa–Marwa)",
            titleEn = "Sa'y (7 laps Safa–Marwa)",
            titleEs = "Sa'y (7 recorridos Safa–Marwa)",
            summaryFr = "Partir de Safa vers Marwa (1), puis Marwa vers Safa (2), jusqu'au 7e trajet qui se termine à Marwa. Les hommes pressent légèrement le pas entre les repères verts.",
            summaryAr = "البدء بالصفا إلى المروة شوطٌ، والعودة شوطٌ آخر، حتى يُتمّ سبعة أشواط تنتهي بالمروة. يُسنّ الرمل للرجال بين العلمين الأخضرين.",
            summaryEn = "Start at Safa to Marwa (1) and return (2), finishing lap 7 at Marwa. Men jog lightly between the green markers.",
            summaryEs = "Iniciar en Safa hacia Marwa (1) y volver (2), terminando el 7.º recorrido en Marwa.",
            category = "rukn",
            sourceLatin = "Sahih Muslim 1218",
            sourceAr = "صحيح مسلم ١٢١٨",
        ),
        RitualStep(
            id = "u_halq",
            order = 5,
            dayLabelAr = "التحلل",
            dayLabelFr = "Désacralisation",
            dayLabelEn = "Completion",
            dayLabelEs = "Finalización",
            titleAr = "الحلق أو التقصير",
            titleFr = "Coupe des cheveux (Halq ou Taqsir)",
            titleEn = "Shaving or trimming hair",
            titleEs = "Afeitado o recorte del cabello",
            summaryFr = "Hommes : rasage complet (Halq, plus méritoire) ou raccourcissement uniforme. Femmes : couper environ l'équivalent d'une phalange à l'extrémité des cheveux. L'Omra est terminée.",
            summaryAr = "للرجال: الحلق (أفضل) أو التقصير الشامل. للنساء: قص قدر أنملة من أطراف الشعر. وبه تتم العمرة.",
            summaryEn = "Men shave (preferred) or trim hair evenly. Women trim about a fingertip's length from the ends. Umrah is complete.",
            summaryEs = "Hombres: rasurar o recortar de forma uniforme. Mujeres: recortar una yema de dedo de las puntas.",
            category = "wajib",
            sourceLatin = "Sahih al-Bukhari 1727",
            sourceAr = "صحيح البخاري ١٧٢٧",
        ),
    )

    val HAJJ_STEPS: List<RitualStep> = listOf(
        RitualStep(
            id = "h_tarwiyah",
            order = 1,
            dayLabelAr = "٨ ذو الحجة",
            dayLabelFr = "8 Dhul-Hijjah",
            dayLabelEn = "8 Dhul-Hijjah",
            dayLabelEs = "8 Dhul-Hijjah",
            titleAr = "الإحرام ويوم التروية بمنى",
            titleFr = "Ihram & jour de Tarwiyah (Mina)",
            titleEn = "Ihram & Day of Tarwiyah (Mina)",
            titleEs = "Ihram y día de Tarwiyah (Mina)",
            summaryFr = "Entrer en Ihram pour le Hajj (en Tamattu'), se rendre à Mina et y prier Dhuhr, Asr, Maghrib, Isha (raccourcies sans regroupement) puis y passer la nuit.",
            summaryAr = "الإحرام بالحج (للمتمتع)، التوجه إلى منى وصلاة الظهر والعصر والمغرب والعشاء قصراً في وقتها، والمبيت فيها.",
            summaryEn = "Enter Ihram for Hajj (if Tamattu'), go to Mina, pray Dhuhr/Asr/Maghrib/Isha shortened at their times, and stay overnight.",
            summaryEs = "Entrar en Ihram para el Hajj, ir a Mina, rezar las oraciones acortadas en su tiempo y pasar la noche allí.",
            category = "sunnah",
            sourceLatin = "Sahih Muslim 1218",
            sourceAr = "صحيح مسلم ١٢١٨",
        ),
        RitualStep(
            id = "h_arafat",
            order = 2,
            dayLabelAr = "٩ ذو الحجة",
            dayLabelFr = "9 Dhul-Hijjah",
            dayLabelEn = "9 Dhul-Hijjah",
            dayLabelEs = "9 Dhul-Hijjah",
            titleAr = "الوقوف بعرفة",
            titleFr = "Station à Arafat (pilier majeur)",
            titleEn = "Standing at Arafah (main pillar)",
            titleEs = "Estancia en Arafat (pilar mayor)",
            summaryFr = "Se rendre à Arafat, regrouper et raccourcir Dhuhr & Asr à l'heure de Dhuhr. Se consacrer pleinement aux invocations jusqu'au coucher du soleil.",
            summaryAr = "التوجه إلى عرفة، الجمع والقصر بين الظهر والعصر في وقت الظهر، والتفرغ للذكر والدعاء حتى غروب الشمس.",
            summaryEn = "Proceed to Arafah, combine & shorten Dhuhr and Asr at Dhuhr time, and devote the afternoon to dhikr and du'a until sunset.",
            summaryEs = "Ir a Arafat, unir y acortar Dhuhr y Asr, y dedicarse a la súplica hasta la puesta del sol.",
            category = "rukn",
            sourceLatin = "Sunan an-Nasa'i 3016 · Muslim 1218",
            sourceAr = "سنن النسائي ٣٠١٦ · مسلم ١٢١٨",
        ),
        RitualStep(
            id = "h_muzdalifah",
            order = 3,
            dayLabelAr = "ليلة ١٠ ذو الحجة",
            dayLabelFr = "Nuit du 10",
            dayLabelEn = "Night of 10th",
            dayLabelEs = "Noche del 10",
            titleAr = "المبيت بمزدلفة",
            titleFr = "Nuit à Muzdalifah",
            titleEn = "Overnight at Muzdalifah",
            titleEs = "Noche en Muzdalifah",
            summaryFr = "Après le coucher du soleil, partir calmement vers Muzdalifah, y regrouper Maghrib et Isha (Isha raccourcie), ramasser les cailloux et passer la nuit avant Fajr.",
            summaryAr = "بعد الغروب التوجه بسكينة إلى مزدلفة، جمع المغرب والعشاء (قصراً للعشاء)، المبيت فيها وصلاة الفجر مبكراً مع الدعاء عند المشعر الحرام.",
            summaryEn = "After sunset go calmly to Muzdalifah, combine Maghrib and shortened Isha, stay overnight, and pray Fajr early with du'a.",
            summaryEs = "Tras el ocaso ir a Muzdalifah, unir Magreb e Isha acortada, pasar la noche y rezar Fajr.",
            category = "wajib",
            sourceLatin = "Sahih Muslim 1218",
            sourceAr = "صحيح مسلم ١٢١٨",
        ),
        RitualStep(
            id = "h_aqabah",
            order = 4,
            dayLabelAr = "١٠ ذو الحجة",
            dayLabelFr = "10 Dhul-Hijjah",
            dayLabelEn = "10 Dhul-Hijjah",
            dayLabelEs = "10 Dhul-Hijjah",
            titleAr = "رمي جمرة العقبة",
            titleFr = "Lapidation de Jamarat al-Aqabah",
            titleEn = "Stoning Jamarat al-Aqabah",
            titleEs = "Lapidación de Jamarat al-Aqabah",
            summaryFr = "Lancer 7 cailloux sur la grande stèle (al-Aqabah) en disant « Allahu Akbar » à chaque jet. Arrêter la Talbiyah au premier lancer.",
            summaryAr = "رمي جمرة العقبة الكبرى بسبع حصيات مع التكبير عند كل حصاة، وقطع التلبية عند أول حصاة.",
            summaryEn = "Throw 7 pebbles at Jamarat al-Aqabah saying 'Allahu Akbar' with each throw. Stop reciting Talbiyah on the first pebble.",
            summaryEs = "Lanzar 7 piedras a la gran estela diciendo 'Allahu Akbar' en cada tiro.",
            category = "wajib",
            sourceLatin = "Sahih al-Bukhari 1685",
            sourceAr = "صحيح البخاري ١٦٨٥",
        ),
        RitualStep(
            id = "h_hady_halq",
            order = 5,
            dayLabelAr = "١٠ ذو الحجة",
            dayLabelFr = "10 Dhul-Hijjah",
            dayLabelEn = "10 Dhul-Hijjah",
            dayLabelEs = "10 Dhul-Hijjah",
            titleAr = "الهدي والحلق أو التقصير",
            titleFr = "Sacrifice (Hady) & coupe des cheveux",
            titleEn = "Sacrifice (Hady) & hair trim/shave",
            titleEs = "Sacrificio (Hady) y corte de cabello",
            summaryFr = "Pour Tamattu' et Qiran : offrir le Hady, puis raser ou couper les cheveux (première désacralisation).",
            summaryAr = "للمتمتع والقارن: ذبح الهدي، ثم الحلق أو التقصير (وبذلك يحصل التحلل الأول).",
            summaryEn = "For Tamattu' and Qiran, offer the Hady sacrifice, then shave or trim hair (first release from Ihram).",
            summaryEs = "Para Tamattu' y Qiran: realizar el sacrificio Hady y luego rasurar o recortar el cabello.",
            category = "wajib",
            sourceLatin = "Sahih Muslim 1218",
            sourceAr = "صحيح مسلم ١٢١٨",
        ),
        RitualStep(
            id = "h_ifadah",
            order = 6,
            dayLabelAr = "١٠ ذو الحجة",
            dayLabelFr = "10 Dhul-Hijjah",
            dayLabelEn = "10 Dhul-Hijjah",
            dayLabelEs = "10 Dhul-Hijjah",
            titleAr = "طواف الإفاضة والسعي",
            titleFr = "Tawaf al-Ifadah & Sa'y",
            titleEn = "Tawaf al-Ifadah & Sa'y",
            titleEs = "Tawaf al-Ifadah y Sa'y",
            summaryFr = "Accomplir le Tawaf al-Ifadah (7 tours, pilier du Hajj) puis le Sa'y entre Safa et Marwa (obligatoire pour Tamattu', et pour Qiran/Ifrad s'ils ne l'ont pas déjà fait après Tawaf al-Qudum).",
            summaryAr = "أداء طواف الإفاضة (ركن)، ثم السعي بين الصفا والمروة (للمتمتع، وللقارن والمفرد إن لم يسعيا بعد طواف القدوم).",
            summaryEn = "Perform Tawaf al-Ifadah (7 circuits, pillar) and Sa'y between Safa and Marwa (required for Tamattu', and Qiran/Ifrad if not done earlier).",
            summaryEs = "Realizar Tawaf al-Ifadah (pilar) y el Sa'y entre Safa y Marwa.",
            category = "rukn",
            sourceLatin = "Sahih al-Bukhari 1733 · Muslim 1218",
            sourceAr = "صحيح البخاري ١٧٣٣ · مسلم ١٢١٨",
        ),
        RitualStep(
            id = "h_tashriq",
            order = 7,
            dayLabelAr = "١١–١٣ ذو الحجة",
            dayLabelFr = "11–13 Dhul-Hijjah",
            dayLabelEn = "11–13 Dhul-Hijjah",
            dayLabelEs = "11–13 Dhul-Hijjah",
            titleAr = "المبيت بمنى ورمي الجمرات الثلاث",
            titleFr = "Jours de Tachriq (Mina & 3 stèles)",
            titleEn = "Days of Tashriq (Mina & 3 Jamarat)",
            titleEs = "Días de Tashriq (Mina y 3 estelas)",
            summaryFr = "Passer les nuits à Mina et lapider les 3 stèles après le zénith (Sughra, Wusta, Aqabah — 7 cailloux chacune). Départ anticipé permis le 12 avant le coucher du soleil.",
            summaryAr = "المبيت بمنى ورمي الجمرات الثلاث بعد الزوال (الصغرى والوسطى والكبرى بسبع حصيات لكل منها). ويجوز التعجل في اليوم الثاني عشر قبل الغروب.",
            summaryEn = "Stay overnight in Mina and stone the 3 Jamarat after zenith (7 pebbles each). Leaving early on the 12th before sunset is permitted.",
            summaryEs = "Pasar la noche en Mina y lapidar las 3 estelas tras el cenit.",
            category = "wajib",
            sourceLatin = "Coran 2:203 · Bukhari 1751",
            sourceAr = "القرآن ٢:٢٠٣ · البخاري ١٧٥١",
        ),
        RitualStep(
            id = "h_wada",
            order = 8,
            dayLabelAr = "قبل السفر",
            dayLabelFr = "Départ",
            dayLabelEn = "Departure",
            dayLabelEs = "Salida",
            titleAr = "طواف الوداع",
            titleFr = "Tawaf d'adieu (al-Wada')",
            titleEn = "Farewell Tawaf (al-Wada')",
            titleEs = "Tawaf de despedida (al-Wada')",
            summaryFr = "Dernier acte avant de quitter La Mecque : 7 tours autour de la Kaaba (exempté pour les femmes en période de menstrues ou lochies).",
            summaryAr = "آخر عهد الحاج بالبيت قبل السفر: طواف سبعة أشواط (يُسقط عن الحائض والنفساء).",
            summaryEn = "Final ritual before leaving Makkah: 7 circuits around the Kaaba (waived for women in menstruation or postnatal bleeding).",
            summaryEs = "Último rito antes de partir de La Meca: 7 vueltas a la Kaaba.",
            category = "wajib",
            sourceLatin = "Sahih al-Bukhari 1755",
            sourceAr = "صحيح البخاري ١٧٥٥",
        ),
    )

    val MIQATS: List<MiqatInfo> = listOf(
        MiqatInfo(
            "dhul_hulayfah", "ذو الحليفة (أبيار علي)", "Dhul-Hulayfah (Abyar Ali)",
            "Pour les pèlerins venant de Médine", "لأهل المدينة ومن مرّ بها", "For pilgrims coming from Madinah", "Para quienes llegan desde Medina", 420
        ),
        MiqatInfo(
            "juhfah", "الجحفة (رابغ)", "Al-Juhfah (Rabigh)",
            "Afrique du Nord, Europe, Levant, Égypte", "لأهل الشام ومصر والمغرب العربي وأوروبا", "North Africa, Europe, Levant, Egypt", "Norte de África, Europa, Egipto", 183
        ),
        MiqatInfo(
            "qarn", "قرن المنازل (السيل الكبير)", "Qarn al-Manazil (As-Sayl)",
            "Najd, Riyad, pays du Golfe", "لأهل نجد والخليج", "Najd, Riyadh, Gulf region", "Najd y región del Golfo", 78
        ),
        MiqatInfo(
            "yalamlam", "يلملم (السعدية)", "Yalamlam (As-Sa'diyyah)",
            "Yémen, Inde, Pakistan, Asie du Sud", "لأهل اليمن وجنوب آسيا", "Yemen & South Asia", "Yemen y sur de Asia", 92
        ),
        MiqatInfo(
            "dhat_irq", "ذات عرق", "Dhat 'Irq",
            "Irak, Iran, Asie de l'Est", "لأهل العراق والمشرق", "Iraq & East Asia", "Irak y este de Asia", 94
        ),
    )

    val DUAS: List<HajjDuaItem> = listOf(
        HajjDuaItem(
            id = "talbiyah",
            titleAr = "التلبية",
            titleFr = "La Talbiyah",
            titleEn = "The Talbiyah",
            titleEs = "La Talbiyah",
            arabic = "لَبَّيْكَ اللَّهُمَّ لَبَّيْكَ، لَبَّيْكَ لاَ شَرِيكَ لَكَ لَبَّيْكَ، إِنَّ الْحَمْدَ وَالنِّعْمَةَ لَكَ وَالْمُلْكَ، لاَ شَرِيكَ لَكَ",
            transliteration = "Labbayka Allahumma labbayk, labbayka la sharika laka labbayk, innal-hamda wan-ni'mata laka wal-mulk, la sharika lak",
            fr = "Me voici à Ton service, ô Allah, me voici. Me voici, Tu n'as aucun associé, me voici. Certes, la louange, la grâce et la royauté T'appartiennent, Tu n'as aucun associé.",
            en = "Here I am, O Allah, here I am. Here I am, You have no partner, here I am. Verily all praise, grace, and sovereignty belong to You; You have no partner.",
            es = "Aquí estoy, oh Dios, aquí estoy. No tienes asociado. Toda alabanza, gracia y soberanía Te pertenecen.",
            sourceAr = "صحيح مسلم ١١٨٤",
            sourceLatin = "Sahih Muslim 1184",
        ),
        HajjDuaItem(
            id = "rabbana_atina",
            titleAr = "بين الركن اليماني والحجر الأسود",
            titleFr = "Entre le Coin Yéménite et la Pierre Noire",
            titleEn = "Between Yemeni Corner & Black Stone",
            titleEs = "Entre la Esquina Yemení y la Piedra Negra",
            arabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            transliteration = "Rabbana atina fid-dunya hasanatan wa fil-akhirati hasanatan wa qina 'adhaban-nar",
            fr = "Seigneur, accorde-nous belle part ici-bas et belle part dans l'au-delà, et préserve-nous du châtiment du Feu.",
            en = "Our Lord, grant us good in this world and good in the Hereafter, and protect us from the punishment of the Fire.",
            es = "Señor nuestro, concédenos el bien en esta vida y en la otra, y protégenos del castigo del Fuego.",
            sourceAr = "سورة البقرة ٢٠٢/٢٠١ · أبو داود ١٨٩٢",
            sourceLatin = "Coran 2:201 · Abu Dawud 1892",
            isQuranVerse = true,
        ),
        HajjDuaItem(
            id = "arafah_dhikr",
            titleAr = "خير الدعاء يوم عرفة",
            titleFr = "Meilleure invocation du jour d'Arafat",
            titleEn = "Best dhikr of the Day of Arafah",
            titleEs = "Mejor dhikr del día de Arafat",
            arabic = "لاَ إِلَهَ إِلاَّ اللَّهُ وَحْدَهُ لاَ شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            transliteration = "La ilaha illallahu wahdahu la sharika lah, lahul-mulku wa lahul-hamd, wa huwa 'ala kulli shay'in qadir",
            fr = "Il n'y a de divinité digne d'adoration qu'Allah, Seul, sans associé. À Lui la royauté, à Lui la louange, et Il est Omnipotent.",
            en = "None has the right to be worshipped but Allah alone, without partner; to Him belongs all sovereignty and praise, and He is over all things capable.",
            es = "No hay más divinidad que Dios, Único, sin asociados; Suyo es el dominio y la alabanza, y Él es Todopoderoso.",
            sourceAr = "سنن الترمذي ٣٥٨٥",
            sourceLatin = "Jami' at-Tirmidhi 3585",
        ),
    )

    val PACKING_CHECKLIST: List<ChecklistEntry> = listOf(
        ChecklistEntry("p_ihram", "إحرامان (للمعتمر والحاج)", "2 tenues d'Ihram (hommes)", "2 Ihram garments (men)", "2 prendas de Ihram (hombres)"),
        ChecklistEntry("p_sandals", "نعل مريح ومكشوف", "Sandales confortables", "Comfortable open sandals", "Sandalias cómodas"),
        ChecklistEntry("p_belt", "حزام / حقيبة صغيرة", "Ceinture / pochette sécurisée", "Secure belt pouch", "Riñonera segura"),
        ChecklistEntry("p_water", "قارورة ماء / بخاخ", "Gourde & brumisateur", "Water bottle & mist spray", "Botella y pulverizador"),
        ChecklistEntry("p_meds", "أدوية ولوازم شخصية", "Trousse santé & pansements", "First aid & prescriptions", "Botiquín y medicación"),
        ChecklistEntry("p_docs", "جواز السفر والتأشيرة", "Passeport, visa & billets", "Passport, visa & bookings", "Pasaporte, visado y reservas"),
        ChecklistEntry("p_unscented", "مستحضرات بدون عطر", "Savon & crème sans parfum", "Unscented soap & balm", "Jabón y crema sin perfume"),
    )

    fun daysUntilHajj(timeZoneId: String, hijriOffsetDays: Int, nowMs: Long = System.currentTimeMillis()): Int {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val todayCal = Calendar.getInstance(tz).apply {
            timeInMillis = nowMs
            add(Calendar.DAY_OF_MONTH, hijriOffsetDays)
        }
        val todayH = PrayerTimeCalculator.gregorianToHijri(todayCal)
        if (todayH.month == 12 && todayH.day in 8..13) return 0
        val probe = Calendar.getInstance(tz).apply { timeInMillis = nowMs }
        for (d in 1..370) {
            probe.add(Calendar.DAY_OF_MONTH, 1)
            val shifted = Calendar.getInstance(tz).apply {
                timeInMillis = probe.timeInMillis
                add(Calendar.DAY_OF_MONTH, hijriOffsetDays)
            }
            val h = PrayerTimeCalculator.gregorianToHijri(shifted)
            if (h.month == 12 && h.day == 8) return d
        }
        return 0
    }

    fun saiDirectionLabel(completedLaps: Int, lang: String): String {
        val nextLap = (completedLaps + 1).coerceIn(1, 7)
        val isSafaToMarwa = nextLap % 2 == 1
        return when (lang) {
            "ar" -> if (isSafaToMarwa) "الشوط $nextLap: من الصفا إلى المروة" else "الشوط $nextLap: من المروة إلى الصفا"
            "en" -> if (isSafaToMarwa) "Lap $nextLap: Safa → Marwa" else "Lap $nextLap: Marwa → Safa"
            "es" -> if (isSafaToMarwa) "Tramo $nextLap: Safa → Marwa" else "Tramo $nextLap: Marwa → Safa"
            else -> if (isSafaToMarwa) "Trajet $nextLap : Safa → Marwa" else "Trajet $nextLap : Marwa → Safa"
        }
    }
}
