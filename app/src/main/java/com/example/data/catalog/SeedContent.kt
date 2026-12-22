package com.example.data.catalog

import com.example.data.local.AyahEntity

/**
 * Verified offline-bundled Quranic Surahs (Uthmani Arabic + Hamidullah FR + Saheeh EN + Classical Tafsirs)
 * so the reader is immediately rich and accurate before fetching any additional Surah via Al-Quran Cloud API.
 */
object SeedContent {

    val seededSurahNumbers: Set<Int> = setOf(
        1, 103, 105, 106, 107, 108, 109, 110, 111, 112, 113, 114
    )

    val seedAyahs: List<AyahEntity> by lazy {
        buildList {
            // 1. Al-Fatihah (1:1-7, global 1-7)
            add(AyahEntity(
                1, 1, 1,
                "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                "Au nom d'Allah, le Tout Miséricordieux, le Très Miséricordieux.",
                "In the name of Allah, the Entirely Merciful, the Especially Merciful.",
                1, 1, 1,
                tafsirMuyassar = "أبتدئ قراءتي مستعينًا باسم الله؛ الله: المعبود بحق، الرحمن: ذو الرحمة العامة، الرحيم: ذو الرحمة الخاصة بالمؤمنين.",
                tafsirIbnKathir = "افتتح الصحابة بها كتاب الله، وهي تشتمل على التبرك والاستعانة بأسماء الله الحسنى.",
                tafsirSadi = "أي أبتدئ بكل اسم لله تعالى؛ لأن لفظ (اسم) مفرد مضاف فيعم جميع الأسماء الحسنى.",
                tafsirJalalayn = "الرحمن الرحيم: صفتان مأخوذتان من الرحمة للمبالغة.",
                keywords = "بسم الله الرحمن الرحيم mercy misericorde opening fatiha"
            ))
            add(AyahEntity(
                1, 2, 2,
                "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
                "Louange à Allah, Seigneur de l'univers.",
                "All praise is due to Allah, Lord of the worlds.",
                1, 1, 1,
                tafsirMuyassar = "الثناء الكامل لله بصفاته التي كلها أوصاف كمال، وبنعمه الظاهرة والباطنة، مالك الخلق ومدبّرهم.",
                tafsirIbnKathir = "الشكر والثناء بالجميل لله وحده، ورب العالمين: المالك المتصرف في سائر الخلق.",
                tafsirSadi = "الحمد لله هو الثناء على الله بصفات الكمال وبأفعاله الدائرة بين الفضل والعدل.",
                tafsirJalalayn = "الحمد لله: جملة خبرية قصد بها الثناء على الله بمضمونها.",
                keywords = "الحمد لله رب العالمين praise louange lord"
            ))
            add(AyahEntity(
                1, 3, 3,
                "الرَّحْمَٰنِ الرَّحِيمِ",
                "Le Tout Miséricordieux, le Très Miséricordieux.",
                "The Entirely Merciful, the Especially Merciful.",
                1, 1, 1,
                tafsirMuyassar = "الرحمن الذي وسعت رحمته جميع الخلق، الرحيم بالمؤمنين.",
                tafsirIbnKathir = "بعد الترهيب في وصف الربوبية جاء الترغيب بالرحمة.",
                tafsirSadi = "اسمان دالان على أنه تعالى ذو الرحمة الواسعة العظيمة التي وسعت كل شيء.",
                tafsirJalalayn = "ذي الرحمة وهي إرادة الخير لأهله.",
                keywords = "رحمة mercy misericorde"
            ))
            add(AyahEntity(
                1, 4, 4,
                "مَالِكِ يَوْمِ الدِّينِ",
                "Maître du Jour de la rétribution.",
                "Sovereign of the Day of Recompense.",
                1, 1, 1,
                tafsirMuyassar = "وحده المتفرد بالملك يوم الجزاء والحساب، وهو يوم القيامة.",
                tafsirIbnKathir = "خصص الملك بيوم الدين لأنه لا يدّعي فيه أحد شيئًا، والملك كله لله وحده.",
                tafsirSadi = "المالك هو من اتصف بصفة الملك التي من آثارها أنه يأمر وينهى ويثيب ويعاقب.",
                tafsirJalalayn = "يوم الدين: يوم الجزاء وهو يوم القيامة.",
                keywords = "يوم الدين judgment rétribution"
            ))
            add(AyahEntity(
                1, 5, 5,
                "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
                "C'est Toi seul que nous adorons, et c'est Toi seul dont nous implorons secours.",
                "It is You we worship and You we ask for help.",
                1, 1, 1,
                tafsirMuyassar = "إنا نخصك وحدك بالعبادة، ونستعين بك وحدك في جميع أمورنا.",
                tafsirIbnKathir = "تقديم المفعول (إياك) يفيد الحصر، فلا نعبد إلا أنت ولا نتوكل إلا عليك.",
                tafsirSadi = "العبادة اسم جامع لكل ما يحبه الله ويرضاه، والاستعانة هي الاعتماد على الله في جلب المنافع ودفع المضار.",
                tafsirJalalayn = "نخصك بالعبادة ونطلب منك العون على العبادة وغيرها.",
                keywords = "عبادة استعانة worship adoration help secours"
            ))
            add(AyahEntity(
                1, 6, 6,
                "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
                "Guide-nous dans le droit chemin.",
                "Guide us to the straight path.",
                1, 1, 1,
                tafsirMuyassar = "دلّنا وأرشدنا وثبّتنا على الطريق الواضح الموصل إلى الله وجنته.",
                tafsirIbnKathir = "الهداية هنا تشمل طلب التوفيق والثبات والزيادة في معرفة الحق والعمل به.",
                tafsirSadi = "أي دلنا وأرشدنا ووفقنا للصراط المستقيم وهو الطريق الواضح الموصل إلى الله.",
                tafsirJalalayn = "أرشدنا إلى الطريق المستقيم وهو دين الإسلام.",
                keywords = "هداية صراط مستقيم guidance chemin straight path"
            ))
            add(AyahEntity(
                1, 7, 7,
                "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ",
                "Le chemin de ceux que Tu as comblés de faveurs, non pas de ceux qui ont encouru Ta colère, ni des égarés.",
                "The path of those upon whom You have bestowed favor, not of those who have evoked Your anger or of those who are astray.",
                1, 1, 1,
                tafsirMuyassar = "طريق الذين أنعمت عليهم من النبيين والصديقين والشهداء والصالحين، غير طريق المغضوب عليهم الذين عرفوا الحق وتركوه، ولا الضالين الذين عبدوا الله بغير علم.",
                tafsirIbnKathir = "طريقة المؤمنين المشتملة على العلم النافع والعمل الصالح.",
                tafsirSadi = "بيّن أن الصراط المستقيم هو طريق المنعم عليهم لا طريق من فسد عمله أو علمه.",
                tafsirJalalayn = "أبدل من الصراط بيانًا له.",
                keywords = "الأنعام الهداية favor faveurs path"
            ))

            // 103. Al-'Asr (global 6177-6179)
            add(AyahEntity(103, 1, 6177, "وَالْعَصْرِ", "Par le Temps!", "By time,", 30, 60, 601,
                tafsirMuyassar = "أقسم الله تعالى بالدهر والزمان، ولله أن يقسم بما شاء من خلقه.",
                tafsirIbnKathir = "العصر: الزمان الذي يقع فيه حركات بني آدم من خير وشر.",
                keywords = "العصر time temps"))
            add(AyahEntity(103, 2, 6178, "إِنَّ الْإِنسَانَ لَفِي خُسْرٍ", "L'homme est certes, en perdition,", "Indeed, mankind is in loss,", 30, 60, 601,
                tafsirMuyassar = "إن بني آدم لفي هلاك ونقصان إلا من استثناهم الله.",
                tafsirSadi = "الخسار مراتب متعددة متفاوتة، فأعظمه الخسار المطلق.",
                keywords = "خسر loss perdition"))
            add(AyahEntity(103, 3, 6179, "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ",
                "sauf ceux qui croient et accomplissent les bonnes œuvres, s'enjoignent mutuellement la vérité et s'enjoignent mutuellement l'endurance.",
                "Except for those who have believed and done righteous deeds and advised each other to truth and advised each other to patience.",
                30, 60, 601,
                tafsirMuyassar = "إلا أهل الإيمان والعمل الصالح، الذين يوصي بعضهم بعضًا بالحق وبالصبر على الطاعة وعن المعصية وعلى الأقدار.",
                tafsirIbnKathir = "قال الشافعي: لو ما أنزل الله حجة على خلقه إلا هذه السورة لكفتهم.",
                tafsirSadi = "ففي الأولى والثانية تكمل النفس، وفي الثالثة والرابعة يكمل غيره، فحصل النجاح التام.",
                keywords = "إيمان صبر حق patience vérité faith foi"))

            // 105. Al-Fil (global 6189-6193)
            add(AyahEntity(105, 1, 6189, "أَلَمْ تَرَ كَيْفَ فَعَلَ رَبُّكَ بِأَصْحَابِ الْفِيلِ", "N'as-tu pas vu comment ton Seigneur a agi envers les gens de l'Éléphant?", "Have you not considered, O Muhammad, how your Lord dealt with the companions of the elephant?", 30, 60, 601, tafsirMuyassar = "ألم تعلم كيف فعل ربك بأصحاب الفيل الذين قصدوا هدم الكعبة؟", keywords = "فيل elephant"))
            add(AyahEntity(105, 2, 6190, "أَلَمْ يَجْعَلْ كَيْدَهُمْ فِي تَضْلِيلٍ", "N'a-t-Il pas rendu leur ruse complètement vaine?", "Did He not make their plan into misguidance?", 30, 60, 601, tafsirMuyassar = "ألم يجعل ما دبروه من شر في ضياع وبطلان؟", keywords = "كيد plan ruse"))
            add(AyahEntity(105, 3, 6191, "وَأَرْسَلَ عَلَيْهِمْ طَيْرًا أَبَابِيلَ", "Et envoyé sur eux des oiseaux par volées,", "And He sent against them birds in flocks,", 30, 60, 601, tafsirMuyassar = "وبعث عليهم طيرًا جماعات متتابعة.", keywords = "طير birds oiseaux"))
            add(AyahEntity(105, 4, 6192, "تَرْمِيهِم بِحِجَارَةٍ مِّن سِجِّيلٍ", "qui leur lançaient des pierres d'argile?", "Striking them with stones of hard clay,", 30, 60, 601, tafsirMuyassar = "ترميهم بحجارة من طين متحجر.", keywords = "حجارة stones pierres"))
            add(AyahEntity(105, 5, 6193, "فَجَعَلَهُمْ كَعَصْفٍ مَّأْكُولٍ", "Et Il les a rendus semblables à une paille mâchée.", "And He made them like eaten straw.", 30, 60, 601, tafsirMuyassar = "فصيّرهم الله كورق زرع يابس أكلته الدواب.", keywords = "عصف straw paille"))

            // 106. Quraysh (global 6194-6197)
            add(AyahEntity(106, 1, 6194, "لِإِيلَافِ قُرَيْشٍ", "À cause du pacte des Coraïch,", "For the accustomed security of the Quraysh -", 30, 60, 602, tafsirMuyassar = "اعجبوا لإيلاف قريش وأمنهم في رحلتيهم.", keywords = "قريش quraysh"))
            add(AyahEntity(106, 2, 6195, "إِيلَافِهِمْ رِحْلَةَ الشِّتَاءِ وَالصَّيْفِ", "de leur pacte concernant les voyages d'hiver et d'été.", "Their accustomed security in the caravan of winter and summer -", 30, 60, 602, tafsirMuyassar = "رحلة الشتاء إلى اليمن ورحلة الصيف إلى الشام.", keywords = "شتاء صيف winter summer"))
            add(AyahEntity(106, 3, 6196, "فَلْيَعْبُدُوا رَبَّ هَٰذَا الْبَيْتِ", "Qu'ils adorent donc le Seigneur de cette Maison (la Kaaba),", "Let them worship the Lord of this House,", 30, 60, 602, tafsirMuyassar = "فليشكروا الله وليعبدوا رب الكعبة وحده.", keywords = "البيت kaaba house"))
            add(AyahEntity(106, 4, 6197, "الَّذِي أَطْعَمَهُم مِّن جُوعٍ وَآمَنَهُم مِّنْ خَوْفٍ", "qui les a nourris contre la faim et rassurés de la crainte!", "Who has fed them, saving them from hunger and made them safe, saving them from fear.", 30, 60, 602, tafsirMuyassar = "الذي رزقهم الأمن والغذاء، فوجب عليهم توحيده.", keywords = "جوع خوف hunger fear faim crainte"))

            // 107. Al-Ma'un (global 6198-6204)
            add(AyahEntity(107, 1, 6198, "أَرَأَيْتَ الَّذِي يُكَذِّبُ بِالدِّينِ", "Vois-tu celui qui traite de mensonge la Rétribution?", "Have you seen the one who denies the Recompense?", 30, 60, 602, tafsirMuyassar = "أرأيت حال من يكذب بالبعث والجزاء؟", keywords = "الدين recompense"))
            add(AyahEntity(107, 2, 6199, "فَذَٰلِكَ الَّذِي يَدُعُّ الْيَتِيمَ", "C'est bien lui qui repousse l'orphelin,", "For that is the one who drives away the orphan", 30, 60, 602, tafsirMuyassar = "فهو الذي يدفع اليتيم بشدة وعنف عن حقه.", keywords = "اليتيم orphan orphelin"))
            add(AyahEntity(107, 3, 6200, "وَلَا يَحُضُّ عَلَىٰ طَعَامِ الْمِسْكِينِ", "et qui n'encourage point à nourrir le pauvre.", "And does not encourage the feeding of the poor.", 30, 60, 602, tafsirMuyassar = "ولا يحث غيره على إطعام الفقير المحتاج.", keywords = "مسكين poor pauvre"))
            add(AyahEntity(107, 4, 6201, "فَوَيْلٌ لِّلْمُصَلِّينَ", "Malheur donc, à ceux qui prient", "So woe to those who pray", 30, 60, 602, tafsirMuyassar = "فعذاب شديد للمصلين المتصفين بالسهو والرياء.", keywords = "مصلين pray prier"))
            add(AyahEntity(107, 5, 6202, "الَّذِينَ هُمْ عَن صَلَاتِهِمْ سَاهُونَ", "tout en négligeant leur Salat,", "Who are heedless of their prayer -", 30, 60, 602, tafsirMuyassar = "الذين يؤخرونها عن وقتها ولا يؤدونها بخشوع.", keywords = "صلاة ساهون prayer prière"))
            add(AyahEntity(107, 6, 6203, "الَّذِينَ هُمْ يُرَاءُونَ", "qui sont pleins d'ostentation,", "Those who make show of their deeds", 30, 60, 602, tafsirMuyassar = "الذين يعملون العمل ليراهم الناس لا إخلاصًا لله.", keywords = "يراءون ostentation"))
            add(AyahEntity(107, 7, 6204, "وَيَمْنَعُونَ الْمَاعُونَ", "et refusent l'ustensile (l'aide).", "And withhold simple assistance.", 30, 60, 602, tafsirMuyassar = "ويمنعون إعارة ما يُنتفع به من أدوات ونحوها.", keywords = "ماعون kindness ustensile"))

            // 108. Al-Kawthar (global 6205-6207)
            add(AyahEntity(108, 1, 6205, "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "Nous t'avons certes accordé l'Abondance.", "Indeed, We have granted you, O Muhammad, al-Kawthar.", 30, 60, 602,
                tafsirMuyassar = "إنا أعطيناك -أيها النبي- الخير الكثير في الدنيا والآخرة، ومنه نهر الكوثر في الجنة.",
                tafsirIbnKathir = "الكوثر نهر في الجنة حافتاه من ذهب ومجراه على الدر والياقوت.",
                keywords = "الكوثر abundance abondance"))
            add(AyahEntity(108, 2, 6206, "فَصَلِّ لِرَبِّكَ وَانْحَرْ", "Accomplis la Salat pour ton Seigneur et sacrifie.", "So pray to your Lord and sacrifice to Him alone.", 30, 60, 602,
                tafsirMuyassar = "فأخلص لربك صلاتك كلها واذبح ذبيحتك له وحده.",
                tafsirSadi = "خص هاتين العبادتين لأنهما من أفضل العبادات وأجلّ القربات.",
                keywords = "صل انحر pray sacrifice"))
            add(AyahEntity(108, 3, 6207, "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ", "Celui qui te hait sera certes sans postérité.", "Indeed, your enemy is the one cut off.", 30, 60, 602,
                tafsirMuyassar = "إن مبغضك ومنتقصك هو المنقطع أثره من كل خير.",
                keywords = "شانئك أبتر enemy"))

            // 109. Al-Kafirun (global 6208-6213)
            add(AyahEntity(109, 1, 6208, "قُلْ يَا أَيُّهَا الْكَافِرُونَ", "Dis : «Ô vous les infidèles!", "Say, O disbelievers,", 30, 60, 603, tafsirMuyassar = "خطاب براءة صريح من الشرك وأهله.", keywords = "كافرون disbelievers"))
            add(AyahEntity(109, 2, 6209, "لَا أَعْبُدُ مَا تَعْبُدُونَ", "Je n'adore pas ce que vous adorez.", "I do not worship what you worship.", 30, 60, 603, tafsirMuyassar = "لا أعبد ما تعبدون من الأصنام والشركاء.", keywords = "أعبد worship"))
            add(AyahEntity(109, 3, 6210, "وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ", "Et vous n'êtes pas adorateurs de ce que j'adore.", "Nor are you worshippers of what I worship.", 30, 60, 603, tafsirMuyassar = "ما دمتم على شرككم.", keywords = "عابدون worship"))
            add(AyahEntity(109, 4, 6211, "وَلَا أَنَا عَابِدٌ مَّا عَبَدتُّمْ", "Je ne suis pas adorateur de ce que vous adorez.", "Nor will I be a worshipper of what you worship.", 30, 60, 603, tafsirMuyassar = "تأكيد على البراءة التامة من عبادة غير الله.", keywords = "براءة"))
            add(AyahEntity(109, 5, 6212, "وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ", "Et vous n'êtes pas adorateurs de ce que j'adore.", "Nor will you be worshippers of what I worship.", 30, 60, 603, tafsirMuyassar = "إثبات اختلاف المنهجين.", keywords = "توحيد"))
            add(AyahEntity(109, 6, 6213, "لَكُمْ دِينُكُمْ وَلِيَ دِينِ", "À vous votre religion, et à moi ma religion.»", "For you is your religion, and for me is my religion.", 30, 60, 603, tafsirMuyassar = "لكم دينكم الذي رضيتموه لأنفسكم ولي ديني الحق الذي لا أختار غيره.", keywords = "دينكم دين religion"))

            // 110. An-Nasr (global 6214-6216)
            add(AyahEntity(110, 1, 6214, "إِذَا جَاءَ نَصْرُ اللَّهِ وَالْفَتْحُ", "Lorsque vient le secours d'Allah ainsi que la victoire,", "When the victory of Allah has come and the conquest,", 30, 60, 603, tafsirMuyassar = "إذا تمّ لك -أيها النبي- النصر وفتح مكة.", keywords = "نصر فتح victory victoire"))
            add(AyahEntity(110, 2, 6215, "وَرَأَيْتَ النَّاسَ يَدْخُلُونَ فِي دِينِ اللَّهِ أَفْوَاجًا", "et que tu vois les gens entrer en foule dans la religion d'Allah,", "And you see the people entering into the religion of Allah in multitudes,", 30, 60, 603, tafsirMuyassar = "دخلت قبائل العرب في الإسلام جماعات متتابعة.", keywords = "أفواج multitudes"))
            add(AyahEntity(110, 3, 6216, "فَسَبِّحْ بِحَمْدِ رَبِّكَ وَاسْتَغْفِرْهُ ۚ إِنَّهُ كَانَ تَوَّابًا", "alors, par la louange, célèbre la gloire de ton Seigneur et implore Son pardon. Car c'est Lui le grand Accueillant au repentir.", "Then exalt Him with praise of your Lord and ask forgiveness of Him. Indeed, He is ever Accepting of repentance.", 30, 60, 603, tafsirMuyassar = "اشكر الله بالتسبيح والحمد واستغفره؛ إنه كثير التوبة على عباده.", keywords = "تسبيح استغفار repentance pardon"))

            // 111. Al-Masad (global 6217-6221)
            add(AyahEntity(111, 1, 6217, "تَبَّتْ يَدَا أَبِي لَهَبٍ وَتَبَّ", "Que périssent les deux mains d'Abou-Lahab et que lui-même périsse!", "May the hands of Abu Lahab be ruined, and ruined is he.", 30, 60, 603, tafsirMuyassar = "خسرت وهلكت يدا أبي لهب لإيذائه النبي صلى الله عليه وسلم.", keywords = "أبي لهب"))
            add(AyahEntity(111, 2, 6218, "مَا أَغْنَىٰ عَنْهُ مَالُهُ وَمَا كَسَبَ", "Sa fortune ne lui sert à rien, ni ce qu'il a acquis.", "His wealth will not avail him or that which he gained.", 30, 60, 603, tafsirMuyassar = "لم يدفع عنه ماله ولا ولده عذاب الله.", keywords = "مال wealth"))
            add(AyahEntity(111, 3, 6219, "سَيَصْلَىٰ نَارًا ذَاتَ لَهَبٍ", "Il sera brûlé dans un Feu plein de flammes,", "He will enter to burn in a Fire of blazing flame", 30, 60, 603, tafsirMuyassar = "سيدخل نارًا عظيمة الاشتعال.", keywords = "نار fire"))
            add(AyahEntity(111, 4, 6220, "وَامْرَأَتُهُ حَمَّالَةَ الْحَطَبِ", "de même sa femme, la porteuse de bois,", "And his wife as well - the carrier of firewood.", 30, 60, 603, tafsirMuyassar = "وكذلك زوجته التي كانت تسعى بالأذى والنميمة.", keywords = "حطب firewood"))
            add(AyahEntity(111, 5, 6221, "فِي جِيدِهَا حَبْلٌ مِّن مَّسَدٍ", "à son cou, une corde de fibres.", "Around her neck is a rope of twisted fiber.", 30, 60, 603, tafsirMuyassar = "في عنقها حبل محكم الفتل من ليف.", keywords = "مسد rope corde"))

            // 112. Al-Ikhlas (global 6222-6225)
            add(AyahEntity(112, 1, 6222, "قُلْ هُوَ اللَّهُ أَحَدٌ", "Dis : «Il est Allah, Unique.", "Say, He is Allah, who is One,", 30, 60, 604,
                tafsirMuyassar = "قل -أيها الرسول-: هو الله المتفرد بالألوهية والربوبية والأسماء والصفات.",
                tafsirIbnKathir = "روى البخاري أنها تعدل ثلث القرآن لما فيها من صفة الرحمن.",
                tafsirSadi = "الأحد الذي انحصرت فيه الأحدية فهو المنفرد بالكمال.",
                tafsirJalalayn = "أحد: خبر ثان أو بدل من الله.",
                keywords = "أحد توحيد one unique tawhid ikhlas"))
            add(AyahEntity(112, 2, 6223, "اللَّهُ الصَّمَدُ", "Allah, Le Seul à être imploré pour ce que nous désirons.", "Allah, the Eternal Refuge.", 30, 60, 604,
                tafsirMuyassar = "السيد الذي يُقصد وحده في قضاء الحوائج.",
                tafsirIbnKathir = "الصمد: الذي تصمد إليه الخلائق في حوائجها ومسائلها.",
                keywords = "الصمد eternal refuge"))
            add(AyahEntity(112, 3, 6224, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "Il n'a jamais engendré, n'a pas été engendré non plus.", "He neither begets nor is born,", 30, 60, 604,
                tafsirMuyassar = "ليس له ولد ولا والد ولا صاحبة.",
                keywords = "يلد يولد"))
            add(AyahEntity(112, 4, 6225, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "Et nul n'est égal à Lui.»", "Nor is there to Him any equivalent.", 30, 60, 604,
                tafsirMuyassar = "وليس له مثيل ولا نظير ولا شبيه في ذاته أو أسمائه أو صفاته.",
                keywords = "كفوا equivalent égal"))

            // 113. Al-Falaq (global 6226-6230)
            add(AyahEntity(113, 1, 6226, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "Dis : «Je cherche protection auprès du Seigneur de l'aube naissante,", "Say, I seek refuge in the Lord of daybreak", 30, 60, 604, tafsirMuyassar = "أعتصم برب الصبح الذي يفلق ظلمة الليل.", keywords = "فلق daybreak aube refuge"))
            add(AyahEntity(113, 2, 6227, "مِن شَرِّ مَا خَلَقَ", "contre le mal des êtres qu'Il a créés,", "From the evil of that which He created", 30, 60, 604, tafsirMuyassar = "من شر جميع المخلوقات المؤذية.", keywords = "شر evil mal"))
            add(AyahEntity(113, 3, 6228, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "contre le mal de l'obscurité quand elle s'approfondit,", "And from the evil of darkness when it settles", 30, 60, 604, tafsirMuyassar = "ومن شر ليل شديد الظلمة إذا دخل.", keywords = "غاسق darkness obscurité"))
            add(AyahEntity(113, 4, 6229, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "contre le mal de celles qui soufflent sur les nœuds,", "And from the evil of the blowers in knots", 30, 60, 604, tafsirMuyassar = "ومن شر الساحرات اللاتي ينفثن في العقد.", keywords = "نفاثات"))
            add(AyahEntity(113, 5, 6230, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "et contre le mal de l'envieux quand il envie.»", "And from the evil of an envier when he envies.", 30, 60, 604, tafsirMuyassar = "ومن شر الحاسد الذي يتمنى زوال النعمة.", keywords = "حاسد envier envieux"))

            // 114. An-Nas (global 6231-6236)
            add(AyahEntity(114, 1, 6231, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "Dis : «Je cherche protection auprès du Seigneur des hommes,", "Say, I seek refuge in the Lord of mankind,", 30, 60, 604, tafsirMuyassar = "أستعيذ برب الناس ومصلح شؤونهم.", keywords = "الناس mankind hommes refuge"))
            add(AyahEntity(114, 2, 6232, "مَلِكِ النَّاسِ", "Le Souverain des hommes,", "The Sovereign of mankind,", 30, 60, 604, tafsirMuyassar = "المالك المتصرف في كل أمورهم.", keywords = "ملك sovereign souverain"))
            add(AyahEntity(114, 3, 6233, "إِلَٰهِ النَّاسِ", "Dieu des hommes,", "The God of mankind,", 30, 60, 604, tafsirMuyassar = "المعبود بحق وحده دون سواه.", keywords = "إله god dieu"))
            add(AyahEntity(114, 4, 6234, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "contre le mal du mauvais conseiller, furtif,", "From the evil of the retreating whisperer -", 30, 60, 604, tafsirMuyassar = "من شر الشيطان الذي يوسوس ثم يختفي عند ذكر الله.", keywords = "وسواس خناس whisperer"))
            add(AyahEntity(114, 5, 6235, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "qui souffle le mal dans les poitrines des hommes,", "Who whispers evil into the breasts of mankind -", 30, 60, 604, tafsirMuyassar = "يلقي الشكوك والخواطر السيئة في القلوب.", keywords = "صدور breasts poitrines"))
            add(AyahEntity(114, 6, 6236, "مِنَ الْجِنَّةِ وَالنَّاسِ", "qu'il (le conseiller) soit un djinn, ou un être humain.»", "From among the jinn and mankind.", 30, 60, 604, tafsirMuyassar = "سواء كان من شياطين الجن أو شياطين الإنس.", keywords = "جنة ناس jinn djinn"))

            // Ayat al-Kursi (2:255) standalone verified reference for quick access & search
            add(AyahEntity(
                2, 255, 262,
                "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
                "Allah! Point de divinité à part Lui, le Vivant, Celui qui subsiste par lui-même. Ni somnolence ni sommeil ne Le saisissent. À Lui appartient tout ce qui est dans les cieux et sur la terre. Qui peut intercéder auprès de Lui sans Sa permission? Il connaît leur passé et leur futur. Et, de Sa science, ils n'embrassent que ce qu'Il veut. Son Trône (Kursiy) déborde les cieux et la terre dont la garde ne Lui coûte aucune peine. Et Il est le Très Haut, le Très Grand.",
                "Allah - there is no deity except Him, the Ever-Living, the Sustainer of all existence. Neither drowsiness overtakes Him nor sleep. To Him belongs whatever is in the heavens and whatever is on the earth. Who is it that can intercede with Him except by His permission? He knows what is presently before them and what will be after them, and they encompass not a thing of His knowledge except for what He wills. His Kursi extends over the heavens and the earth, and their preservation tires Him not. And He is the Most High, the Most Great.",
                3, 5, 42,
                tafsirMuyassar = "أعظم آية في كتاب الله، جامعة لأصول التوحيد والصفات الإلهية الكاملة من الحياة والقيومية والعلم والملك والقدرة.",
                tafsirIbnKathir = "هذه آية الكرسي ولها شأن عظيم، فقد صح في الحديث أنها أعظم آية في كتاب الله (صحيح مسلم).",
                tafsirSadi = "اشتملت على التوحيد والصفات العظيمة: الحياة الكاملة، والقيومية التامة، وكمال العلم والسلطان.",
                tafsirJalalayn = "الحي: الدائم البقاء. القيوم: المبالغ في القيام بتدبير خلقه.",
                keywords = "آية الكرسي الحي القيوم kursi throne trône protection"
            ))
        }
    }
}
