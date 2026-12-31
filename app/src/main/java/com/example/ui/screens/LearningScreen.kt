package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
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
import com.example.R
import com.example.data.catalog.FiqhSchoolCatalog
import com.example.data.catalog.LearningCardsAndQuizCatalog
import com.example.data.catalog.LearningDomainsCatalog
import com.example.data.catalog.LearningPracticeGuidesCatalog
import com.example.data.catalog.UniversalLibrarySearch
import com.example.data.catalog.WorldRegionsCatalog
import com.example.data.local.MemorizationProgressEntity
import com.example.data.preferences.UserSettings
import com.example.domain.DailyPrayerTimes
import com.example.domain.RamadanCalculator
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.ui.RafiqViewModel
import com.example.ui.components.ProvenancePill
import com.example.ui.components.SoberScreenBackdrop
import com.example.ui.components.formatLocalized
import com.example.ui.components.formatLocalizedDigits
import com.example.ui.components.rememberLifecycleTimeMillis

@Composable
fun LearningScreen(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    memorization: List<MemorizationProgressEntity>,
    prayerTimes: DailyPrayerTimes? = null,
    onOpenMemorization: () -> Unit,
    onOpenQuran: () -> Unit = {},
    onOpenLibrary: () -> Unit = {},
    onOpenEncyclopedia: () -> Unit = {},
    onOpenRamadan: () -> Unit = {},
    onAskAi: (String) -> Unit = {},
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val nowMs = rememberLifecycleTimeMillis(60_000L)
    val activeLoc = remember(settings.selectedCityId, settings.useCustomLocation, settings.customTimeZoneId) {
        WorldRegionsCatalog.resolveActiveLocation(settings)
    }
    val ramadanMoment = remember(prayerTimes, nowMs / 60_000L, activeLoc.timeZoneId, settings.hijriOffsetDays) {
        if (prayerTimes != null) {
            RamadanCalculator.computeMoment(prayerTimes, nowMs, activeLoc.timeZoneId, settings.hijriOffsetDays)
        } else {
            val calFallback = java.util.Calendar.getInstance()
            val fakeTimes = DailyPrayerTimes(
                imsakMillis = nowMs,
                fajrMillis = nowMs,
                sunriseMillis = nowMs,
                dhuhrMillis = nowMs,
                asrMillis = nowMs,
                maghribMillis = nowMs,
                ishaMillis = nowMs,
                iftarMillis = nowMs,
                timeZoneId = activeLoc.timeZoneId,
                method = com.example.domain.PrayerMethod.MWL,
            )
            RamadanCalculator.computeMoment(fakeTimes, calFallback.timeInMillis, activeLoc.timeZoneId, settings.hijriOffsetDays)
        }
    }

    var tabIndex by remember { mutableIntStateOf(6) } // Default to the 16 Domains overview in LOT 9
    var expandedDomainId by remember { mutableStateOf<String?>("quran") }
    var levelFilter by remember { mutableStateOf("Tous") }

    // Guides selectors for Tab 1 (Pureté) and Tab 2 (Adoration)
    var purityGuideId by remember { mutableStateOf("wudu") }
    var worshipGuideId by remember {
        mutableStateOf(if (RamadanCalculator.isRamadanSpecialSeason(ramadanMoment)) "fasting" else "salah")
    }

    // Flashcards state (Tab 3)
    var flashcardCat by remember { mutableStateOf("all") }
    var flashcardOrderSeed by remember { mutableIntStateOf(0) }
    var flashcardIdx by remember { mutableIntStateOf(0) }
    var flashcardFlipped by remember { mutableStateOf(false) }

    // Quiz state (Tab 4)
    var quizCat by remember { mutableStateOf("all") }
    var quizIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    val purityGuides = remember {
        LearningPracticeGuidesCatalog.allGuides.filter { it.id in setOf("wudu", "ghusl", "tayammum") }
    }
    val worshipGuides = remember {
        LearningPracticeGuidesCatalog.allGuides.filter { it.id in setOf("salah", "fasting", "zakat") }
    }

    val filteredCards = remember(flashcardCat, flashcardOrderSeed) {
        val base = if (flashcardCat == "all") LearningCardsAndQuizCatalog.flashcards
        else LearningCardsAndQuizCatalog.flashcards.filter { it.categoryId == flashcardCat }
        if (flashcardOrderSeed == 0) base else base.shuffled(java.util.Random(flashcardOrderSeed.toLong()))
    }
    val filteredQuiz = remember(quizCat) {
        if (quizCat == "all") LearningCardsAndQuizCatalog.quizQuestions
        else LearningCardsAndQuizCatalog.quizQuestions.filter { it.categoryId == quizCat }
    }

    val (doneUnits, totalUnits, masteredCardsCount) = remember(settings.completedLearningSteps) {
        computeLearningGlobalStats(
            completedSteps = settings.completedLearningSteps,
            practiceGuides = LearningPracticeGuidesCatalog.allGuides,
            flashcards = LearningCardsAndQuizCatalog.flashcards,
        )
    }

    SoberScreenBackdrop(
        darkImageRes = R.drawable.img_bg_arch_courtyard,
        darkAlpha = 0.22f,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(4.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("learning_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = pickLang(lang, "رجوع", "Retour", "Back", "Volver"))
                }
                Text(
                    pickLang(lang, "التعلّم الإسلامي", "Apprentissage islamique", "Islamic Learning", "Aprendizaje islámico"),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
            }

            val pathsCount = UniversalLibrarySearch.learningPaths.size.formatLocalized(arabicDigits)
            val cardsCount = LearningCardsAndQuizCatalog.flashcards.size.formatLocalized(arabicDigits)
            val quizCount = LearningCardsAndQuizCatalog.quizQuestions.size.formatLocalized(arabicDigits)
            val madhhabCount = FiqhSchoolCatalog.schools.size.formatLocalized(arabicDigits)
            val domainsCount = LearningDomainsCatalog.all16Domains.size.formatLocalized(arabicDigits)

            PrimaryScrollableTabRow(selectedTabIndex = tabIndex, edgePadding = 16.dp) {
                Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text(pickLang(lang, "المسارات ($pathsCount)", "Parcours ($pathsCount)", "Paths ($pathsCount)", "Rutas ($pathsCount)")) }, modifier = Modifier.testTag("learning_tab_0"))
                Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text(pickLang(lang, "الطهارة (٣)", "Pureté (3)", "Purity (3)", "Pureza (3)")) }, modifier = Modifier.testTag("learning_tab_1"))
                Tab(selected = tabIndex == 2, onClick = { tabIndex = 2 }, text = { Text(pickLang(lang, "الصلاة والصوم والزكاة", "Prière · Jeûne · Zakat", "Prayer · Fast · Zakat", "Oración · Ayuno · Zakat")) }, modifier = Modifier.testTag("learning_tab_2"))
                Tab(selected = tabIndex == 3, onClick = { tabIndex = 3 }, text = { Text(pickLang(lang, "البطاقات ($cardsCount)", "Fiches ($cardsCount)", "Cards ($cardsCount)", "Tarjetas ($cardsCount)")) }, modifier = Modifier.testTag("learning_tab_3"))
                Tab(selected = tabIndex == 4, onClick = { tabIndex = 4 }, text = { Text(pickLang(lang, "الاختبار ($quizCount)", "Quiz ($quizCount)", "Quiz ($quizCount)", "Cuestionario ($quizCount)")) }, modifier = Modifier.testTag("learning_tab_4"))
                Tab(selected = tabIndex == 5, onClick = { tabIndex = 5 }, text = { Text(pickLang(lang, "المذاهب ($madhhabCount)", "Écoles de Fiqh ($madhhabCount)", "Fiqh Schools ($madhhabCount)", "Escuelas Fiqh ($madhhabCount)")) }, modifier = Modifier.testTag("learning_tab_5"))
                Tab(selected = tabIndex == 6, onClick = { tabIndex = 6 }, text = { Text(pickLang(lang, "المحاور ($domainsCount)", "Domaines ($domainsCount)", "Domains ($domainsCount)", "Dominios ($domainsCount)")) }, modifier = Modifier.testTag("learning_tab_6"))
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                learningGlobalHeaderItem(
                    lang = lang,
                    arabicDigits = arabicDigits,
                    settings = settings,
                    doneUnits = doneUnits,
                    totalUnits = totalUnits,
                    masteredCards = masteredCardsCount,
                    totalCards = LearningCardsAndQuizCatalog.flashcards.size,
                    totalQuizCount = LearningCardsAndQuizCatalog.quizQuestions.size,
                    ramadanMoment = ramadanMoment,
                    onJumpToRamadanQuiz = {
                        quizCat = "ramadan"
                        quizIndex = 0
                        score = 0
                        streak = 0
                        selectedOption = null
                        finished = false
                        tabIndex = 4
                    },
                    onJumpToFastingGuide = {
                        worshipGuideId = "fasting"
                        tabIndex = 2
                    },
                    onOpenRamadanHub = onOpenRamadan,
                )

                when (tabIndex) {
                    0 -> {
                        item(key = "paths_level_filters") {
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
                                        label = { Text(label) },
                                        modifier = Modifier.heightIn(min = 48.dp),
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
                                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant),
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
                                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(5.dp)),
                                    )
                                    steps.forEachIndexed { i, stepLabel ->
                                        val key = "${lp.id}_$i"
                                        val isDone = key in settings.completedLearningSteps
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .clickable { viewModel.toggleLearningStepCompleted(key) }
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                if (isDone) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                                contentDescription = null,
                                                tint = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                formatLocalizedDigits(stepLabel, arabicDigits),
                                                style = MaterialTheme.typography.bodySmall,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        item(key = "paths_disclaimer") {
                            Text(
                                pickLang(
                                    lang,
                                    "محتوى تعليمي تدريجي — لا يُعدّ فتوى شرعية رسمية.",
                                    "Support éducatif progressif — ne constitue pas une fatwa officielle.",
                                    "Progressive educational guide — not an official fatwa.",
                                    "Guía educativa progresiva — no constituye una fatwa oficial."
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    1 -> {
                        learningPracticeGuidesTabItems(
                            lang = lang,
                            arabicDigits = arabicDigits,
                            guides = purityGuides,
                            selectedGuideId = purityGuideId,
                            onSelectGuide = { purityGuideId = it },
                            completedSteps = settings.completedLearningSteps,
                            onToggleStep = { key -> viewModel.toggleLearningStepCompleted(key) },
                            onAskFaqih = onAskAi,
                        )
                    }

                    2 -> {
                        val memCount = memorization.size.formatLocalized(arabicDigits)
                        val footerAction = if (worshipGuideId == "fasting") onOpenRamadan else onOpenMemorization
                        val footerLabel = if (worshipGuideId == "fasting") {
                            pickLang(lang, "فتح وحدة رمضان الشاملة", "Ouvrir le module Ramadan complet", "Open complete Ramadan hub", "Abrir módulo completo de Ramadán")
                        } else {
                            pickLang(lang, "فتح متابعة الحفظ ($memCount سور)", "Ouvrir la mémorisation ($memCount sourates suivies)", "Open memorization ($memCount surahs tracked)", "Abrir memorización ($memCount suras seguidas)")
                        }
                        learningPracticeGuidesTabItems(
                            lang = lang,
                            arabicDigits = arabicDigits,
                            guides = worshipGuides,
                            selectedGuideId = worshipGuideId,
                            onSelectGuide = { worshipGuideId = it },
                            completedSteps = settings.completedLearningSteps,
                            onToggleStep = { key -> viewModel.toggleLearningStepCompleted(key) },
                            onAskFaqih = onAskAi,
                            extraFooterAction = footerAction,
                            extraFooterLabel = footerLabel,
                        )
                    }

                    3 -> {
                        learningFlashcardsTabItems(
                            lang = lang,
                            arabicDigits = arabicDigits,
                            cards = filteredCards,
                            selectedCategory = flashcardCat,
                            onSelectCategory = { cat ->
                                flashcardCat = cat
                                flashcardIdx = 0
                                flashcardFlipped = false
                            },
                            currentIdx = flashcardIdx,
                            flipped = flashcardFlipped,
                            completedSteps = settings.completedLearningSteps,
                            onFlip = { flashcardFlipped = !flashcardFlipped },
                            onPrev = {
                                if (filteredCards.isNotEmpty()) {
                                    flashcardIdx = (flashcardIdx - 1 + filteredCards.size) % filteredCards.size
                                    flashcardFlipped = false
                                }
                            },
                            onNext = {
                                if (filteredCards.isNotEmpty()) {
                                    flashcardIdx = (flashcardIdx + 1) % filteredCards.size
                                    flashcardFlipped = false
                                }
                            },
                            onShuffle = {
                                flashcardOrderSeed++
                                flashcardIdx = 0
                                flashcardFlipped = false
                            },
                            onToggleMastered = { key -> viewModel.toggleLearningStepCompleted(key) },
                            onAskFaqih = onAskAi,
                        )
                    }

                    4 -> {
                        learningQuizTabItems(
                            lang = lang,
                            arabicDigits = arabicDigits,
                            settings = settings,
                            questions = filteredQuiz,
                            selectedCategory = quizCat,
                            onSelectCategory = { cat ->
                                quizCat = cat
                                quizIndex = 0
                                selectedOption = null
                                score = 0
                                streak = 0
                                finished = false
                            },
                            quizIndex = quizIndex,
                            selectedOption = selectedOption,
                            score = score,
                            streak = streak,
                            finished = finished,
                            onPickOption = { optIdx, isCorrect ->
                                selectedOption = optIdx
                                if (isCorrect) {
                                    score++
                                    streak++
                                } else {
                                    streak = 0
                                }
                            },
                            onNextOrFinish = {
                                if (quizIndex + 1 < filteredQuiz.size) {
                                    quizIndex++
                                    selectedOption = null
                                } else {
                                    viewModel.updateQuizBestScore(score)
                                    finished = true
                                }
                            },
                            onRestart = {
                                quizIndex = 0
                                selectedOption = null
                                score = 0
                                streak = 0
                                finished = false
                            },
                            onAskFaqih = onAskAi,
                        )
                    }

                    5 -> {
                        learningMadhahibTabItems(
                            viewModel = viewModel,
                            settings = settings,
                            lang = lang,
                            arabicDigits = arabicDigits,
                        )
                    }

                    6 -> {
                        learningDomainsItems(
                            viewModel = viewModel,
                            settings = settings,
                            quizTotalCount = LearningCardsAndQuizCatalog.quizQuestions.size,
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

private fun androidx.compose.foundation.lazy.LazyListScope.learningMadhahibTabItems(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    lang: AppLanguage,
    arabicDigits: Boolean,
) {
    item(key = "madhhab_intro") {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant),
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
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    FiqhSchoolCatalog.educationalDisclaimer.get(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FilterChip(
                    selected = settings.selectedMadhhabId == FiqhSchoolCatalog.DEFAULT_MADHHAB_ID,
                    onClick = { viewModel.setSelectedMadhhab(FiqhSchoolCatalog.DEFAULT_MADHHAB_ID) },
                    label = { Text(FiqhSchoolCatalog.unspecifiedLabel.get(lang)) },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("learning_madhhab_unspecified"),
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
                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
            ),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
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
                        modifier = Modifier.heightIn(min = 48.dp).testTag("learning_select_madhhab_${school.id}"),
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
                    fontWeight = FontWeight.SemiBold,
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                    color = MaterialTheme.colorScheme.secondary,
                )
                school.suggestedAsrJuristicId?.let { asrId ->
                    if (!settings.asrJuristic.equals(asrId, ignoreCase = true)) {
                        OutlinedButton(
                            onClick = { viewModel.setAsrJuristic(asrId) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 48.dp),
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

    item(key = "comparative_fiqh_heading") {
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
            color = MaterialTheme.colorScheme.primary,
        )
    }

    items(FiqhSchoolCatalog.comparativeTopics, key = { it.id }) { topic ->
        Surface(
            modifier = Modifier.fillMaxWidth().testTag("comparative_topic_${topic.id}"),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant),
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
                        modifier = Modifier.fillMaxWidth(),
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
