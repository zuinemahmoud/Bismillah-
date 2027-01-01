package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.ui.graphics.Color
import com.example.data.catalog.HisnCategory
import com.example.data.catalog.HisnEnrichedEntry
import com.example.data.catalog.IstighfarAndHisnCatalog
import com.example.data.preferences.UserSettings
import com.example.domain.DailyPrayerTimes
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.service.ArabicSpeechManager
import com.example.ui.RafiqViewModel
import com.example.ui.components.AdhkarWindowCalculator
import com.example.ui.components.AdhkarWindowStatus
import com.example.ui.components.ArabicQuranText
import com.example.ui.components.MadinahMushafColors
import com.example.ui.components.ProvenancePill
import com.example.ui.components.formatLocalized
import com.example.ui.components.formatLocalizedDigits

/**
 * LOT 6 — Holder for Hisn al-Muslim runtime UI state inside `LibraryScreen`'s LazyColumn.
 */
@Composable
fun rememberHisnSpeechManager(lang: AppLanguage): ArabicSpeechManager {
    val context = LocalContext.current
    val speechManager = remember { ArabicSpeechManager(context) }
    DisposableEffect(Unit) {
        onDispose { speechManager.release() }
    }
    return speechManager
}

/**
 * LOT 6 — Enriched Hisn al-Muslim (`حصن المسلم`) LazyColumn content.
 *
 * - Normal mode: crisp Arabic text, optional transliteration switch (never replacing Arabic),
 *   tap-to-count repetition pill (`0/N → N/N`), favorites, copy/share, and optional
 *   assistive synthetic pronunciation (explicitly labeled NOT a recitation or Adhan).
 * - Student mode: adds translation, documented authenticity badge, source citation,
 *   contextual explanation, and key Arabic vocabulary hint.
 * - Categories pending verified corpus import (Meals, Home, Mosque, Travel) display an
 *   honest placeholder card instead of fabricated invocations.
 */
fun LazyListScope.hisnAlMuslimItems(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    searchQuery: String,
    selectedCategory: HisnCategory,
    studentMode: Boolean,
    onSelectCategory: (HisnCategory) -> Unit,
    onToggleStudentMode: () -> Unit,
    speechManager: ArabicSpeechManager,
    repeatCounts: MutableMap<String, Int>,
    activeSpeakingId: String?,
    onActiveSpeakingChange: (String?) -> Unit,
    prayerTimes: DailyPrayerTimes? = null,
) {
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals

    // Live Morning / Evening / Sleep time-window countdown cards (Screenshot 2)
    item(key = "hisn_time_windows") {
        val windows = AdhkarWindowCalculator.buildWindows(
            nowMillis = System.currentTimeMillis(),
            prayers = prayerTimes,
            lang = lang,
            arabicDigits = arabicDigits,
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            windows.forEach { win ->
                AdhkarTimeWindowCard(
                    status = win,
                    lang = lang,
                    isSelected = selectedCategory == win.category,
                    onClick = { onSelectCategory(win.category) },
                )
            }
        }
    }

    item(key = "hisn_categories") {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(HisnCategory.entries, key = { it.id }) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { onSelectCategory(cat) },
                    label = { Text(cat.label(lang)) },
                    modifier = Modifier.testTag("hisn_cat_${cat.id}")
                )
            }
        }
    }

    item(key = "hisn_mode_bar") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = studentMode,
                onClick = onToggleStudentMode,
                leadingIcon = { Icon(Icons.Filled.School, contentDescription = null) },
                label = {
                    Text(
                        if (studentMode) pickLang(lang, "وضع الطالب", "Mode Étudiant", "Student mode", "Modo Estudiante")
                        else pickLang(lang, "الوضع العادي", "Mode Normal", "Normal mode", "Modo Normal")
                    )
                },
                modifier = Modifier.testTag("hisn_student_toggle")
            )
            if (lang != AppLanguage.AR) {
                FilterChip(
                    selected = settings.showTransliterationInDhikr,
                    onClick = { viewModel.setShowTransliterationInDhikr(!settings.showTransliterationInDhikr) },
                    leadingIcon = { Icon(Icons.Filled.Translate, contentDescription = null) },
                    label = { Text(pickLang(lang, "النطق", "Translitt.", "Translit.", "Translit.")) },
                    modifier = Modifier.testTag("hisn_translit_toggle")
                )
            }
        }
    }

    item(key = "hisn_tts_disclaimer") {
        Text(
            text = pickLang(
                lang,
                "زر الصوت يستخدم النطق الآلي للمساعدة على القراءة فقط، وليس تلاوةً ولا أذانًا.",
                "Le bouton audio utilise une voix synthétique d'assistance (ce n'est ni une récitation ni un Adhan).",
                "The audio button uses synthetic assistive speech only (not a recitation or Adhan).",
                "El botón de audio usa voz sintética de asistencia (no es recitación ni Adhan)."
            ),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (selectedCategory in IstighfarAndHisnCatalog.pendingHisnCategories) {
        item(key = "hisn_pending_cat") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = selectedCategory.label(lang),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = pickLang(
                                lang,
                                "هذا الباب قيد الاستيراد من مصدر موثّق ومراجع؛ لا تُكتب الأذكار من الذاكرة التزامًا بالأمانة العلمية.",
                                "Cette catégorie est en attente d'import depuis une source primaire vérifiée. Aucune invocation n'est écrite de mémoire.",
                                "This category awaits import from a verified primary corpus. No invocations are written from memory.",
                                "Esta categoría espera importación desde una fuente primaria verificada. No se escriben súplicas de memoria."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        return
    }

    val q = searchQuery.trim().lowercase()
    val filtered = IstighfarAndHisnCatalog.hisnEntries.filter { entry ->
        val catOk = when (selectedCategory) {
            HisnCategory.ALL -> true
            HisnCategory.FAVORITES -> entry.id in settings.favoriteDhikrIds
            else -> selectedCategory in entry.categories
        }
        val qOk = q.isBlank() ||
            entry.raw.arabic.contains(searchQuery.trim()) ||
            entry.raw.transliteration.lowercase().contains(q) ||
            entry.raw.fr.lowercase().contains(q) ||
            entry.raw.en.lowercase().contains(q) ||
            entry.raw.source.lowercase().contains(q)
        catOk && qOk
    }

    if (filtered.isEmpty()) {
        item(key = "hisn_empty") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Text(
                    text = if (selectedCategory == HisnCategory.FAVORITES) {
                        pickLang(
                            lang,
                            "لا توجد أذكار في المفضلة بعد.",
                            "Aucun dhikr en favoris pour le moment.",
                            "No favorite adhkar yet.",
                            "Aún no hay adhkar favoritos."
                        )
                    } else {
                        pickLang(
                            lang,
                            "لا توجد نتائج مطابقة للبحث.",
                            "Aucun résultat correspondant à la recherche.",
                            "No matching adhkar found.",
                            "No se encontraron resultados."
                        )
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
        return
    }

    items(filtered, key = { it.id }) { entry ->
        HisnEntryCard(
            entry = entry,
            settings = settings,
            lang = lang,
            arabicDigits = arabicDigits,
            studentMode = studentMode,
            isFavorite = entry.id in settings.favoriteDhikrIds,
            onToggleFavorite = { viewModel.toggleFavoriteDhikr(entry.id) },
            speechManager = speechManager,
            doneCount = repeatCounts[entry.id] ?: 0,
            onDoneCountChange = { next -> repeatCounts[entry.id] = next },
            activeSpeakingId = activeSpeakingId,
            onActiveSpeakingChange = onActiveSpeakingChange,
        )
    }
}

@Composable
private fun HisnEntryCard(
    entry: HisnEnrichedEntry,
    settings: UserSettings,
    lang: AppLanguage,
    arabicDigits: Boolean,
    studentMode: Boolean,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    speechManager: ArabicSpeechManager,
    doneCount: Int,
    onDoneCountChange: (Int) -> Unit,
    activeSpeakingId: String?,
    onActiveSpeakingChange: (String?) -> Unit,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val isSpeaking by speechManager.isSpeaking.collectAsState()
    val targetCount = entry.raw.repeatCount.coerceAtLeast(1)
    val completed = doneCount >= targetCount

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (completed) 1.2.dp else 0.6.dp,
            color = if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = entry.categories.firstOrNull()?.label(lang) ?: HisnCategory.DUA.label(lang),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (completed) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable {
                                val next = if (doneCount < targetCount) doneCount + 1 else 0
                                onDoneCountChange(next)
                                if (settings.tasbihVibrate) {
                                    haptic.performHapticFeedback(
                                        if (next == targetCount) HapticFeedbackType.LongPress
                                        else HapticFeedbackType.TextHandleMove
                                    )
                                }
                            }
                            .testTag("hisn_repeat_${entry.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${doneCount.formatLocalized(arabicDigits)} / ${targetCount.formatLocalized(arabicDigits)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (completed) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                            if (completed) {
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.Filled.Refresh, contentDescription = null)
                            }
                        }
                    }
                }
            }

            ArabicQuranText(text = entry.raw.arabic, fontSizeOverrideSp = 21f)

            if (lang != AppLanguage.AR && settings.showTransliterationInDhikr) {
                Text(
                    text = entry.raw.transliteration,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            if (lang != AppLanguage.AR && (studentMode || !settings.showTransliterationInDhikr)) {
                Text(
                    text = if (lang == AppLanguage.EN || lang == AppLanguage.ES) entry.raw.en else entry.raw.fr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (studentMode) {
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProvenancePill(text = entry.authenticity(lang))
                    Text(
                        text = entry.raw.sourceLabel(lang, arabicDigits),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = formatLocalizedDigits(entry.context(lang), arabicDigits),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = entry.vocabulary(lang),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            } else {
                Text(
                    text = entry.raw.sourceLabel(lang, arabicDigits),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val thisSpeaking = isSpeaking && activeSpeakingId == entry.id
                IconButton(
                    onClick = {
                        if (thisSpeaking) {
                            speechManager.stopSpeaking()
                            onActiveSpeakingChange(null)
                        } else {
                            speechManager.initTts(settings.ttsArabicVoiceName, lang)
                            speechManager.speakArabic(entry.raw.arabic)
                            onActiveSpeakingChange(entry.id)
                        }
                    },
                    modifier = Modifier.testTag("hisn_tts_${entry.id}")
                ) {
                    Icon(
                        imageVector = if (thisSpeaking) Icons.Filled.Stop else Icons.Filled.GraphicEq,
                        contentDescription = pickLang(
                            lang,
                            "نطق آلي مساعد",
                            "Prononciation synthétique d'assistance",
                            "Assistive synthetic pronunciation",
                            "Pronunciación sintética de asistencia"
                        )
                    )
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("hisn_fav_${entry.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        contentDescription = pickLang(lang, "مفضلة", "Favori", "Favorite", "Favorito")
                    )
                }
                val shareTxt = buildString {
                    append(entry.raw.arabic)
                    if (lang != AppLanguage.AR) {
                        append("\n\n")
                        append(if (lang == AppLanguage.EN || lang == AppLanguage.ES) entry.raw.en else entry.raw.fr)
                    }
                    append("\n(${entry.raw.sourceLabel(lang, arabicDigits)})")
                }
                IconButton(onClick = {
                    context.getSystemService(android.content.ClipboardManager::class.java)
                        ?.setPrimaryClip(android.content.ClipData.newPlainText("adhkar", shareTxt))
                }) {
                    Icon(
                        Icons.Filled.ContentCopy,
                        contentDescription = pickLang(lang, "نسخ", "Copier", "Copy", "Copiar")
                    )
                }
                IconButton(
                    onClick = {
                        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareTxt)
                        }, pickLang(lang, "مشاركة", "Partager", "Share", "Compartir")))
                    }
                ) {
                    Icon(
                        Icons.Filled.Share,
                        contentDescription = pickLang(lang, "مشاركة", "Partager", "Share", "Compartir")
                    )
                }
            }
        }
    }
}

@Composable
private fun AdhkarTimeWindowCard(
    status: AdhkarWindowStatus,
    lang: AppLanguage,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val accent = when {
        status.isActive -> MadinahMushafColors.TooltipBlue
        isSelected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val icon = when (status.category) {
        HisnCategory.MORNING -> Icons.Filled.WbSunny
        HisnCategory.EVENING -> Icons.Filled.NightsStay
        else -> Icons.Filled.Bedtime
    }
    val badgeText = status.badge(lang)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("adhkar_window_${status.category.id}"),
        shape = RoundedCornerShape(16.dp),
        color = if (status.isActive) accent.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(if (status.isActive || isSelected) 1.4.dp else 0.8.dp, accent),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = if (status.isActive) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.size(44.dp),
            ) {
                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = status.title(lang),
                        tint = if (status.isActive) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = status.title(lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (badgeText != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = accent.copy(alpha = 0.16f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Schedule,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = badgeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = accent,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
                Text(
                    text = status.desc(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
