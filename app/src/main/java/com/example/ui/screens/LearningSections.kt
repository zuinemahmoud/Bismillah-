package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.LearningCardsAndQuizCatalog
import com.example.data.catalog.LearningDomainsCatalog
import com.example.data.catalog.LearningFlashcard
import com.example.data.catalog.LearningGuideStep
import com.example.data.catalog.LearningPracticeGuide
import com.example.data.catalog.LearningQuizQuestion
import com.example.data.catalog.UniversalLibrarySearch
import com.example.data.preferences.UserSettings
import com.example.domain.RamadanCalculator
import com.example.domain.RamadanMomentInfo
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.ui.components.ProvenancePill
import com.example.ui.components.formatLocalized
import com.example.ui.components.formatLocalizedDigits

fun computeLearningGlobalStats(
    completedSteps: Set<String>,
    practiceGuides: List<LearningPracticeGuide>,
    flashcards: List<LearningFlashcard>,
): Triple<Int, Int, Int> {
    val pathTotal = UniversalLibrarySearch.learningPaths.sumOf { it.stepsFor(AppLanguage.FR).size }
    val pathDone = UniversalLibrarySearch.learningPaths.sumOf { lp ->
        val pathSteps = lp.stepsFor(AppLanguage.FR)
        pathSteps.indices.count { i -> "${lp.id}_$i" in completedSteps }
    }
    val guideTotal = practiceGuides.sumOf { it.steps.size }
    val guideDone = practiceGuides.sumOf { g ->
        g.steps.count { s -> g.stepKey(s.id) in completedSteps }
    }
    val (domDone, domTotal) = LearningDomainsCatalog.overallProgress(completedSteps)
    val masteredCards = flashcards.count { it.masteryKey() in completedSteps }
    val totalUnits = pathTotal + guideTotal + domTotal + flashcards.size
    val doneUnits = pathDone + guideDone + domDone + masteredCards
    return Triple(doneUnits, totalUnits, masteredCards)
}

internal fun LazyListScope.learningGlobalHeaderItem(
    lang: AppLanguage,
    arabicDigits: Boolean,
    settings: UserSettings,
    doneUnits: Int,
    totalUnits: Int,
    masteredCards: Int,
    totalCards: Int,
    totalQuizCount: Int,
    ramadanMoment: RamadanMomentInfo,
    onJumpToRamadanQuiz: () -> Unit,
    onJumpToFastingGuide: () -> Unit,
    onOpenRamadanHub: () -> Unit,
) {
    item(key = "learning_global_mastery_header") {
        val goldAccent = Color(0xFFD4AF37)
        val pct = if (totalUnits > 0) (doneUnits.toFloat() / totalUnits).coerceIn(0f, 1f) else 0f
        val pctLabel = "${(pct * 100).toInt().formatLocalized(arabicDigits)}%"
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("learning_mastery_card"),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF101318),
            border = BorderStroke(0.9.dp, goldAccent.copy(alpha = 0.48f)),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pickLang(
                                lang,
                                "لوحة إتقان طالب العلم",
                                "Progression globale du savoir",
                                "Overall Knowledge Mastery",
                                "Progreso global del saber"
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Text(
                            text = pickLang(
                                lang,
                                "${doneUnits.formatLocalized(arabicDigits)} / ${totalUnits.formatLocalized(arabicDigits)} محطة · بطاقات متقنة ${masteredCards.formatLocalized(arabicDigits)}/${totalCards.formatLocalized(arabicDigits)} · أعلى اختبار ${settings.quizBestScore.formatLocalized(arabicDigits)}/${totalQuizCount.formatLocalized(arabicDigits)}",
                                "${doneUnits.formatLocalized(arabicDigits)} / ${totalUnits.formatLocalized(arabicDigits)} étapes · Fiches ${masteredCards.formatLocalized(arabicDigits)}/${totalCards.formatLocalized(arabicDigits)} · Record quiz ${settings.quizBestScore.formatLocalized(arabicDigits)}/${totalQuizCount.formatLocalized(arabicDigits)}",
                                "${doneUnits.formatLocalized(arabicDigits)} / ${totalUnits.formatLocalized(arabicDigits)} items · Cards ${masteredCards.formatLocalized(arabicDigits)}/${totalCards.formatLocalized(arabicDigits)} · Best quiz ${settings.quizBestScore.formatLocalized(arabicDigits)}/${totalQuizCount.formatLocalized(arabicDigits)}",
                                "${doneUnits.formatLocalized(arabicDigits)} / ${totalUnits.formatLocalized(arabicDigits)} hitos · Tarjetas ${masteredCards.formatLocalized(arabicDigits)}/${totalCards.formatLocalized(arabicDigits)} · Récord ${settings.quizBestScore.formatLocalized(arabicDigits)}/${totalQuizCount.formatLocalized(arabicDigits)}"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = goldAccent.copy(alpha = 0.16f),
                        border = BorderStroke(0.7.dp, goldAccent.copy(alpha = 0.55f)),
                    ) {
                        Text(
                            text = pctLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = goldAccent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { pct },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = goldAccent,
                    trackColor = Color.White.copy(alpha = 0.18f),
                )
            }
        }
    }

    if (RamadanCalculator.isRamadanSpecialSeason(ramadanMoment)) {
        item(key = "learning_special_ramadan_banner") {
            val goldAccent = Color(0xFFD4AF37)
            val countdownLabel = RamadanCalculator.formatRemainingUntilRamadan(ramadanMoment, lang, arabicDigits)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("learning_special_ramadan_banner"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.55f)),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                Icons.Filled.NightsStay,
                                contentDescription = null,
                                tint = goldAccent,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = pickLang(
                                    lang,
                                    "برنامج خاص برمضان · $countdownLabel",
                                    "Spécial Ramadan · $countdownLabel",
                                    "Ramadan Special · $countdownLabel",
                                    "Especial Ramadán · $countdownLabel"
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = onJumpToFastingGuide,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("learning_ramadan_fasting_btn"),
                        ) {
                            Text(
                                pickLang(lang, "أحكام الصيام", "Guide Jeûne", "Fasting Guide", "Guía Ayuno"),
                                maxLines = 1,
                            )
                        }
                        OutlinedButton(
                            onClick = onJumpToRamadanQuiz,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("learning_ramadan_quiz_btn"),
                        ) {
                            Text(
                                pickLang(lang, "اختبار رمضان", "Quiz Ramadan", "Ramadan Quiz", "Quiz Ramadán"),
                                maxLines = 1,
                            )
                        }
                        Button(
                            onClick = onOpenRamadanHub,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = goldAccent, contentColor = Color.Black),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("learning_open_ramadan_btn"),
                        ) {
                            Text(
                                pickLang(lang, "وحدة رمضان", "Module", "Ramadan Hub", "Módulo"),
                                maxLines = 1,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

internal fun LazyListScope.learningPracticeGuidesTabItems(
    lang: AppLanguage,
    arabicDigits: Boolean,
    guides: List<LearningPracticeGuide>,
    selectedGuideId: String,
    onSelectGuide: (String) -> Unit,
    completedSteps: Set<String>,
    onToggleStep: (String) -> Unit,
    onAskFaqih: (String) -> Unit,
    extraFooterAction: (() -> Unit)? = null,
    extraFooterLabel: String? = null,
) {
    val activeGuide = guides.firstOrNull { it.id == selectedGuideId } ?: guides.first()

    item(key = "practice_guide_selector") {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(guides, key = { it.id }) { guide ->
                val doneCount = guide.steps.count { activeStep ->
                    guide.stepKey(activeStep.id) in completedSteps
                }
                FilterChip(
                    selected = guide.id == activeGuide.id,
                    onClick = { onSelectGuide(guide.id) },
                    label = {
                        Text(
                            "${guide.title(lang)} (${doneCount.formatLocalized(arabicDigits)}/${guide.steps.size.formatLocalized(arabicDigits)})"
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("learning_guide_chip_${guide.id}"),
                )
            }
        }
    }

    item(key = "practice_guide_summary_${activeGuide.id}") {
        val doneCount = activeGuide.steps.count { activeGuide.stepKey(it.id) in completedSteps }
        val pct = doneCount.toFloat() / activeGuide.steps.size.coerceAtLeast(1)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = activeGuide.title(lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    ProvenancePill(
                        text = "${doneCount.formatLocalized(arabicDigits)} / ${activeGuide.steps.size.formatLocalized(arabicDigits)}"
                    )
                }
                Text(
                    text = formatLocalizedDigits(activeGuide.summary(lang), arabicDigits),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LinearProgressIndicator(
                    progress = { pct },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(5.dp)),
                )
            }
        }
    }

    items(activeGuide.steps, key = { "${activeGuide.id}_${it.id}" }) { step: LearningGuideStep ->
        val stepKey = activeGuide.stepKey(step.id)
        val isDone = stepKey in completedSteps
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggleStep(stepKey) }
                .testTag("learning_step_${activeGuide.id}_${step.id}"),
            shape = RoundedCornerShape(16.dp),
            color = if (isDone) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(
                if (isDone) 1.dp else 0.6.dp,
                if (isDone) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant,
            ),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            if (isDone) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            "${step.number.formatLocalized(arabicDigits)}. ${step.title(lang)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    if (lang != AppLanguage.AR) {
                        ProvenancePill(text = step.titleAr)
                    }
                }
                Text(
                    formatLocalizedDigits(step.detail(lang), arabicDigits),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val refText = formatLocalizedDigits(step.reference(lang), arabicDigits)
                Text(
                    pickLang(lang, "المصدر: $refText", "Source : $refText", "Source: $refText", "Fuente: $refText"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    }

    item(key = "practice_guide_actions_${activeGuide.id}") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    val prompt = pickLang(
                        lang,
                        "اشرح لي أحكام ${activeGuide.titleAr} بتفصيل ميسر مع ذكر المسائل التي تختلف فيها المذاهب الأربعة بأدب وأدلتها الموثقة.",
                        "Explique-moi en détail les règles de « ${activeGuide.titleFr} » avec les preuves du Coran et de la Sunna et un aperçu respectueux des écoles de Fiqh.",
                        "Explain '${activeGuide.titleEn}' in clear detail with Quran/Sunnah evidence and a respectful overview of Sunni Fiqh schools.",
                        "Explícame en detalle las normas de «${activeGuide.titleEs}» con evidencias del Corán y la Sunna y las escuelas suníes."
                    )
                    onAskFaqih(prompt)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("learning_guide_ask_faqih_${activeGuide.id}"),
                shape = RoundedCornerShape(12.dp),
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    pickLang(
                        lang,
                        "تعمّق مع الفقيه حول ${activeGuide.titleAr}",
                        "Approfondir « ${activeGuide.titleFr} » avec Al-Faqih",
                        "Explore '${activeGuide.titleEn}' with Al-Faqih",
                        "Profundizar con Al-Faqih"
                    )
                )
            }
            if (extraFooterAction != null && extraFooterLabel != null) {
                OutlinedButton(
                    onClick = extraFooterAction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(extraFooterLabel)
                }
            }
        }
    }
}

internal fun LazyListScope.learningFlashcardsTabItems(
    lang: AppLanguage,
    arabicDigits: Boolean,
    cards: List<LearningFlashcard>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    currentIdx: Int,
    flipped: Boolean,
    completedSteps: Set<String>,
    onFlip: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onShuffle: () -> Unit,
    onToggleMastered: (String) -> Unit,
    onAskFaqih: (String) -> Unit,
) {
    item(key = "flashcards_category_chips") {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(LearningCardsAndQuizCatalog.categories, key = { it.first }) { (catId, labelFn) ->
                val count = if (catId == "all") LearningCardsAndQuizCatalog.flashcards.size
                else LearningCardsAndQuizCatalog.flashcards.count { it.categoryId == catId }
                FilterChip(
                    selected = selectedCategory == catId,
                    onClick = { onSelectCategory(catId) },
                    label = { Text("${labelFn(lang)} (${count.formatLocalized(arabicDigits)})") },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("flashcard_cat_$catId"),
                )
            }
        }
    }

    if (cards.isEmpty()) return

    val safeIdx = currentIdx.coerceIn(0, cards.lastIndex)
    val card = cards[safeIdx]
    val masteryKey = card.masteryKey()
    val isMastered = masteryKey in completedSteps
    val masteredInFilter = cards.count { it.masteryKey() in completedSteps }
    val cardPos = "${(safeIdx + 1).formatLocalized(arabicDigits)} / ${cards.size.formatLocalized(arabicDigits)}"

    item(key = "flashcard_stats_row") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProvenancePill(
                text = pickLang(
                    lang,
                    "متقنة: ${masteredInFilter.formatLocalized(arabicDigits)}/${cards.size.formatLocalized(arabicDigits)}",
                    "Maîtrisées : ${masteredInFilter.formatLocalized(arabicDigits)}/${cards.size.formatLocalized(arabicDigits)}",
                    "Mastered: ${masteredInFilter.formatLocalized(arabicDigits)}/${cards.size.formatLocalized(arabicDigits)}",
                    "Dominadas: ${masteredInFilter.formatLocalized(arabicDigits)}/${cards.size.formatLocalized(arabicDigits)}"
                )
            )
            OutlinedButton(
                onClick = onShuffle,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("flashcard_shuffle_btn"),
            ) {
                Icon(Icons.Filled.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(pickLang(lang, "عشوائي", "Mélanger", "Shuffle", "Mezclar"))
            }
        }
    }

    item(key = "flashcard_main_surface") {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onFlip)
                .testTag("learning_flashcard"),
            shape = RoundedCornerShape(22.dp),
            color = if (flipped) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
            border = BorderStroke(
                1.dp,
                if (isMastered) Color(0xFFD4AF37) else MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
            ),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ProvenancePill(
                        text = "$cardPos · ${
                            if (flipped) pickLang(lang, "الإجابة", "Réponse", "Answer", "Respuesta")
                            else pickLang(lang, "السؤال", "Question", "Question", "Pregunta")
                        }"
                    )
                    if (isMastered) {
                        ProvenancePill(text = pickLang(lang, "متقنة ✓", "Maîtrisée ✓", "Mastered ✓", "Dominada ✓"))
                    }
                }
                Text(
                    text = formatLocalizedDigits(
                        if (flipped) card.back(lang) else card.front(lang),
                        arabicDigits,
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                if (flipped) {
                    val refText = formatLocalizedDigits(card.reference(lang), arabicDigits)
                    Text(
                        pickLang(lang, "المرجع: $refText", "Référence : $refText", "Reference: $refText", "Referencia: $refText"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                } else {
                    Text(
                        pickLang(lang, "المس لإظهار الإجابة", "Touchez pour révéler la réponse", "Tap to reveal answer", "Toca para ver la respuesta"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    item(key = "flashcard_controls") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onPrev,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("flashcard_prev_btn"),
                ) { Text(pickLang(lang, "السابقة", "Précédente", "Previous", "Anterior")) }
                OutlinedButton(
                    onClick = { onToggleMastered(masteryKey) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .heightIn(min = 48.dp)
                        .testTag("flashcard_master_btn"),
                ) {
                    Icon(
                        if (isMastered) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        if (isMastered) pickLang(lang, "متقنة", "Maîtrisée", "Mastered", "Dominada")
                        else pickLang(lang, "أُتقنت", "Acquise", "Mark done", "Marcar"),
                        maxLines = 1,
                    )
                }
                Button(
                    onClick = onNext,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("flashcard_next_btn"),
                ) { Text(pickLang(lang, "التالية", "Suivante", "Next", "Siguiente")) }
            }
            OutlinedButton(
                onClick = {
                    val prompt = pickLang(
                        lang,
                        "اشرح هذه البطاقة بالتفصيل مع مرجعها (${card.refAr}): ${card.frontAr} — ${card.backAr}",
                        "Explique-moi cette notion avec ses preuves (${card.refLatin}) : « ${card.frontFr} » — Réponse : « ${card.backFr} ».",
                        "Explain this flashcard in detail (${card.refLatin}): '${card.frontEn}' — Answer: '${card.backEn}'.",
                        "Explica esta tarjeta en detalle (${card.refLatin}): «${card.frontEs}» — Respuesta: «${card.backEs}»."
                    )
                    onAskFaqih(prompt)
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(pickLang(lang, "شرح مع الفقيه", "Approfondir avec Al-Faqih", "Ask Al-Faqih", "Profundizar con Al-Faqih"))
            }
        }
    }
}

internal fun LazyListScope.learningQuizTabItems(
    lang: AppLanguage,
    arabicDigits: Boolean,
    settings: UserSettings,
    questions: List<LearningQuizQuestion>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    quizIndex: Int,
    selectedOption: Int?,
    score: Int,
    streak: Int,
    finished: Boolean,
    onPickOption: (Int, Boolean) -> Unit,
    onNextOrFinish: () -> Unit,
    onRestart: () -> Unit,
    onAskFaqih: (String) -> Unit,
) {
    item(key = "quiz_category_chips") {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(LearningCardsAndQuizCatalog.categories, key = { it.first }) { (catId, labelFn) ->
                val count = if (catId == "all") LearningCardsAndQuizCatalog.quizQuestions.size
                else LearningCardsAndQuizCatalog.quizQuestions.count { it.categoryId == catId }
                FilterChip(
                    selected = selectedCategory == catId,
                    onClick = { onSelectCategory(catId) },
                    label = { Text("${labelFn(lang)} (${count.formatLocalized(arabicDigits)})") },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("quiz_cat_$catId"),
                )
            }
        }
    }

    item(key = "quiz_header_bar") {
        val totalBank = LearningCardsAndQuizCatalog.quizQuestions.size
        val bestStr = "${settings.quizBestScore.formatLocalized(arabicDigits)}/${totalBank.formatLocalized(arabicDigits)}"
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.Quiz, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    pickLang(lang, "اختبار موثّق بالمراجع", "Quiz vérifié avec références", "Verified Quiz with References", "Cuestionario verificado"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (streak > 0) {
                    ProvenancePill(
                        text = pickLang(
                            lang,
                            "سلسلة: ${streak.formatLocalized(arabicDigits)}",
                            "Série : ${streak.formatLocalized(arabicDigits)}",
                            "Streak: ${streak.formatLocalized(arabicDigits)}",
                            "Racha: ${streak.formatLocalized(arabicDigits)}"
                        )
                    )
                }
                ProvenancePill(
                    text = pickLang(lang, "الأعلى: $bestStr", "Record : $bestStr", "Best: $bestStr", "Récord: $bestStr")
                )
            }
        }
    }

    if (questions.isEmpty()) return

    if (finished) {
        item(key = "quiz_result_card") {
            val scoreStr = "${score.formatLocalized(arabicDigits)} / ${questions.size.formatLocalized(arabicDigits)}"
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quiz_result_card"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Filled.School, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(
                        pickLang(lang, "النتيجة: $scoreStr", "Score : $scoreStr", "Score: $scoreStr", "Puntuación: $scoreStr"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        pickLang(
                            lang,
                            "كل إجابة مدعومة بمرجعها وشرحها التعليمي.",
                            "Chaque réponse est appuyée par sa référence et son explication.",
                            "Every answer is backed by its verified reference and explanation.",
                            "Cada respuesta incluye su referencia y explicación verificada."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Button(
                        onClick = onRestart,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("quiz_restart_btn"),
                    ) {
                        Text(pickLang(lang, "إعادة المحاولة", "Recommencer", "Restart", "Reiniciar"))
                    }
                }
            }
        }
    } else {
        val safeIdx = quizIndex.coerceIn(0, questions.lastIndex)
        val q = questions[safeIdx]
        val qProgress = "${(safeIdx + 1).formatLocalized(arabicDigits)} / ${questions.size.formatLocalized(arabicDigits)}"
        item(key = "quiz_question_${q.id}") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            pickLang(lang, "سؤال $qProgress", "Question $qProgress", "Question $qProgress", "Pregunta $qProgress"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        Text(
                            pickLang(
                                lang,
                                "النقاط: ${score.formatLocalized(arabicDigits)}",
                                "Score : ${score.formatLocalized(arabicDigits)}",
                                "Score: ${score.formatLocalized(arabicDigits)}",
                                "Puntos: ${score.formatLocalized(arabicDigits)}"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Text(
                        formatLocalizedDigits(q.question(lang), arabicDigits),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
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
                                .heightIn(min = 48.dp)
                                .clickable(enabled = selectedOption == null) {
                                    onPickOption(idx, idx == q.correctIndex)
                                }
                                .testTag("quiz_option_$idx"),
                            shape = RoundedCornerShape(12.dp),
                            color = bg,
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    formatLocalizedDigits(opt, arabicDigits),
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                if (selectedOption != null && isRight) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                    if (selectedOption != null) {
                        val refText = formatLocalizedDigits(q.reference(lang), arabicDigits)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = formatLocalizedDigits(q.explanation(lang), arabicDigits),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Text(
                                    pickLang(lang, "المرجع: $refText", "Référence : $refText", "Reference: $refText", "Referencia: $refText"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val prompt = pickLang(
                                        lang,
                                        "وضّح لي سؤال الاختبار التالي بالتفصيل: «${q.questionAr}» — المرجع: ${q.refAr}.",
                                        "Explique-moi en détail cette question du quiz : « ${q.questionFr} » (${q.refLatin}).",
                                        "Explain this quiz question in detail: '${q.questionEn}' (${q.refLatin}).",
                                        "Explica en detalle esta pregunta: «${q.questionEs}» (${q.refLatin})."
                                    )
                                    onAskFaqih(prompt)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            ) {
                                Text(pickLang(lang, "اسأل الفقيه", "Al-Faqih", "Al-Faqih", "Al-Faqih"), maxLines = 1)
                            }
                            Button(
                                onClick = onNextOrFinish,
                                modifier = Modifier.weight(1.4f).heightIn(min = 48.dp).testTag("quiz_next_btn"),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text(
                                    if (safeIdx + 1 < questions.size) pickLang(lang, "السؤال التالي", "Question suivante", "Next question", "Siguiente")
                                    else pickLang(lang, "عرض النتيجة", "Voir le résultat", "See result", "Ver resultado"),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
