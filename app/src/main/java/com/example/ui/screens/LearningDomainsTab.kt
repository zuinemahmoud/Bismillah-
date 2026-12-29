package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.LearningDomain
import com.example.data.catalog.LearningDomainsCatalog
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.ui.RafiqViewModel
import com.example.ui.components.ProvenancePill
import com.example.ui.components.formatLocalized
import com.example.ui.components.formatLocalizedDigits

fun LazyListScope.learningDomainsItems(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    quizTotalCount: Int,
    expandedDomainId: String?,
    onToggleExpand: (String) -> Unit,
    onSelectLearningTab: (Int) -> Unit,
    onOpenQuran: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenEncyclopedia: () -> Unit,
) {
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val (doneCount, totalCount) = LearningDomainsCatalog.overallProgress(settings.completedLearningSteps)
    val ratio = doneCount.toFloat() / totalCount.coerceAtLeast(1)

    item {
        Surface(
            modifier = Modifier.fillMaxWidth().testTag("learning_domains_summary"),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            pickLang(
                                lang,
                                "التقدم في المحاور الستة عشر",
                                "Progression des 16 axes",
                                "Progress across 16 domains",
                                "Progreso en los 16 ejes"
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    ProvenancePill(
                        text = "${doneCount.formatLocalized(arabicDigits)} / ${totalCount.formatLocalized(arabicDigits)}"
                    )
                }
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(6.dp))
                )
                val bestStr = "${settings.quizBestScore.formatLocalized(arabicDigits)}/${quizTotalCount.formatLocalized(arabicDigits)}"
                Text(
                    pickLang(
                        lang,
                        "أعلى نتيجة في الاختبار: $bestStr · محتوى تعليمي تدريجي لا يُعدّ فتوى شرعية.",
                        "Meilleur score quiz : $bestStr · Guide éducatif progressif (non fatwa).",
                        "Best quiz score: $bestStr · Progressive educational guide (not a fatwa).",
                        "Mejor puntuación quiz: $bestStr · Guía educativa (no fatwa)."
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    items(LearningDomainsCatalog.all16Domains, key = { it.id }) { domain ->
        LearningDomainCard(
            domain = domain,
            lang = lang,
            arabicDigits = arabicDigits,
            completedSteps = settings.completedLearningSteps,
            expanded = expandedDomainId == domain.id,
            onToggleExpand = { onToggleExpand(domain.id) },
            onToggleCheckpoint = { key -> viewModel.toggleLearningStepCompleted(key) },
            onOpenLinked = {
                when (domain.linkedAction) {
                    "quran" -> onOpenQuran()
                    "library" -> onOpenLibrary()
                    "encyclopedia" -> onOpenEncyclopedia()
                    "fiqh" -> onSelectLearningTab(5)
                    else -> onSelectLearningTab(0)
                }
            }
        )
    }
}

@Composable
private fun LearningDomainCard(
    domain: LearningDomain,
    lang: AppLanguage,
    arabicDigits: Boolean,
    completedSteps: Set<String>,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleCheckpoint: (String) -> Unit,
    onOpenLinked: () -> Unit,
) {
    val checkpoints = domain.checkpoints(lang)
    val done = checkpoints.indices.count { domain.checkpointKey(it) in completedSteps }
    val pct = done.toFloat() / checkpoints.size.coerceAtLeast(1)

    Surface(
        modifier = Modifier.fillMaxWidth().testTag("learning_domain_${domain.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onToggleExpand() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        domain.titleAr,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    if (lang != AppLanguage.AR) {
                        Text(domain.title(lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ProvenancePill(
                        text = "${done.formatLocalized(arabicDigits)}/${checkpoints.size.formatLocalized(arabicDigits)}"
                    )
                    Icon(
                        if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = pickLang(lang, "توسيع", "Déplier", "Expand", "Expandir"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            LinearProgressIndicator(
                progress = { pct },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp))
            )
            Text(
                formatLocalizedDigits(domain.summary(lang), arabicDigits),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val refs = formatLocalizedDigits(domain.classicalRefs(lang), arabicDigits)
                    Text(
                        pickLang(lang, "مراجع كلاسيكية: $refs", "Références classiques : $refs", "Classical references: $refs", "Referencias clásicas: $refs"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Headphones, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                        Text(
                            domain.audioGuidance(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    checkpoints.forEachIndexed { idx, label ->
                        val key = domain.checkpointKey(idx)
                        val isDone = key in completedSteps
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleCheckpoint(key) }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (isDone) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                formatLocalizedDigits(label, arabicDigits),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onOpenLinked,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            when (domain.linkedAction) {
                                "quran" -> pickLang(lang, "فتح القرآن الكريم", "Ouvrir le Coran", "Open Quran", "Abrir Corán")
                                "library" -> pickLang(lang, "فتح المكتبة والحديث", "Ouvrir Bibliothèque & Hadith", "Open Library & Hadith", "Abrir Biblioteca y Hadiz")
                                "encyclopedia" -> pickLang(lang, "فتح الموسوعة والتراث", "Ouvrir Encyclopédie & Patrimoine", "Open Encyclopedia & Heritage", "Abrir Enciclopedia")
                                "fiqh" -> pickLang(lang, "فتح تبويب المذاهب الأربعة", "Ouvrir Écoles de Fiqh", "Open Fiqh Schools tab", "Abrir Escuelas Fiqh")
                                else -> pickLang(lang, "فتح المسارات التعليمية", "Voir les Parcours", "View Learning Paths", "Ver Rutas")
                            }
                        )
                    }
                }
            }
        }
    }
}
