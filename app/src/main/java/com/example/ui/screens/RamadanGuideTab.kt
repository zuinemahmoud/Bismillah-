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
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.RamadanGuideCatalog
import com.example.domain.RamadanTrackerState
import com.example.i18n.AppLanguage
import com.example.i18n.convertDigits
import com.example.i18n.pickLang

/**
 * Tab 4 of RamadanScreen: General Ramadan Guide & Pre-Ramadan Preparation Checklist.
 * Covers virtues, pillars, what breaks / does not break the fast, Prophetic Sunan,
 * Last 10 Nights & Laylat al-Qadr, historic milestones, and pre-Ramadan readiness.
 */
fun LazyListScope.ramadanGuideTabItems(
    lang: AppLanguage,
    arabicDigits: Boolean,
    trackerState: RamadanTrackerState,
    selectedCategory: String,
    goldAccent: Color,
    emeraldAccent: Color,
    onSelectCategory: (String) -> Unit,
    onSaveState: (RamadanTrackerState) -> Unit,
    onOpenFaqihTopic: (String) -> Unit,
) {
    val fmt: (String) -> String = { raw -> convertDigits(raw, arabicDigits) }

    // Pre-Ramadan Readiness Checklist (persistent inside RamadanTrackerState.prepChecklist)
    item(key = "ramadan_prep_checklist_card") {
        val doneCount = RamadanGuideCatalog.preRamadanChecklist.count { it.id in trackerState.prepChecklist }
        val totalPrep = RamadanGuideCatalog.preRamadanChecklist.size
        val prepPct = doneCount.toFloat() / totalPrep.coerceAtLeast(1)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(0.9.dp, emeraldAccent.copy(alpha = 0.42f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ramadan_prep_checklist_card"),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = pickLang(
                            lang,
                            "قائمة الاستعداد لرمضان",
                            "Checklist préparation Ramadan",
                            "Pre-Ramadan Readiness",
                            "Lista de preparación Ramadán",
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = emeraldAccent,
                    )
                    Text(
                        text = fmt("$doneCount/$totalPrep"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = emeraldAccent,
                    )
                }
                LinearProgressIndicator(
                    progress = { prepPct },
                    color = emeraldAccent,
                    trackColor = emeraldAccent.copy(alpha = 0.16f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp)),
                )
                RamadanGuideCatalog.preRamadanChecklist.forEach { prepItem ->
                    val checked = prepItem.id in trackerState.prepChecklist
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                val next = if (checked) trackerState.prepChecklist - prepItem.id else trackerState.prepChecklist + prepItem.id
                                onSaveState(trackerState.copy(prepChecklist = next))
                            }
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                            .testTag("ramadan_prep_${prepItem.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (checked) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (checked) emeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = fmt(prepItem.title(lang)),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Medium,
                            )
                            Text(
                                text = fmt(prepItem.detail(lang)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }

    // Topic Filter Chips
    item(key = "ramadan_guide_filters") {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(RamadanGuideCatalog.categories) { (catId, labelFn) ->
                FilterChip(
                    selected = selectedCategory == catId,
                    onClick = { onSelectCategory(catId) },
                    label = { Text(labelFn(lang), maxLines = 1) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("ramadan_guide_cat_$catId"),
                )
            }
        }
    }

    val filteredTopics = if (selectedCategory == "all") {
        RamadanGuideCatalog.topics
    } else {
        RamadanGuideCatalog.topics.filter { it.categoryId == selectedCategory }
    }

    items(filteredTopics, key = { it.id }) { topic ->
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(0.7.dp, goldAccent.copy(alpha = 0.28f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ramadan_guide_topic_${topic.id}"),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = fmt(topic.title(lang)),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = goldAccent,
                )
                Text(
                    text = fmt(topic.summary(lang)),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                )
                topic.points(lang).forEach { pt ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text("•", color = goldAccent, fontWeight = FontWeight.Bold)
                        Text(
                            text = fmt(pt),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text(
                    text = fmt(
                        pickLang(
                            lang,
                            "المرجع: ${topic.source(lang)}",
                            "Référence : ${topic.source(lang)}",
                            "Reference: ${topic.source(lang)}",
                            "Referencia: ${topic.source(lang)}",
                        )
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = emeraldAccent,
                    fontWeight = FontWeight.SemiBold,
                )
                OutlinedButton(
                    onClick = { onOpenFaqihTopic(topic.title(lang)) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("ramadan_guide_ask_${topic.id}"),
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp), tint = goldAccent)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        pickLang(
                            lang,
                            "استفسار وتعمق مع الفقيه",
                            "Approfondir avec Al-Faqih",
                            "Explore deeper with Al-Faqih",
                            "Profundizar con Al-Faqih",
                        )
                    )
                }
            }
        }
    }
}
