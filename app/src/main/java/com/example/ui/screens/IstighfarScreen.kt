package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.IstighfarAndHisnCatalog
import com.example.data.catalog.IstighfarCategory
import com.example.data.catalog.IstighfarHistoryCodec
import com.example.data.catalog.PendingSourceReference
import com.example.data.catalog.QuranVerseRef
import com.example.data.local.AyahEntity
import com.example.data.preferences.UserSettings
import com.example.domain.AutomationScheduler
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.i18n.pickLang
import com.example.ui.RafiqViewModel
import com.example.ui.components.ArabicQuranText
import com.example.ui.components.ProvenancePill
import com.example.ui.components.formatLocalized
import com.example.ui.components.formatLocalizedDigits
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalReadingVisuals

/**
 * LOT 6 — Dedicated Istighfar & Tawbah screen (`الاستغفار والتوبة`).
 *
 * - Tab 0: Counter synced live with `IstighfarWidgetProvider`, personal goal presets
 *   (explicitly labeled as personal goals, never prophetic counts), optional transliteration
 *   toggle (Arabic always primary), daily reminder switch, and 90-day local history summary.
 * - Tab 1: Category-filtered verified formulas, live offline Room-loaded Quranic verses
 *   (zero verses written from memory), relevant verified adhkar, and honest pending-source
 *   cards for canonical texts awaiting primary corpus import (e.g., Sayyid al-Istighfar 6306).
 */
@Composable
fun IstighfarScreen(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    onOpenQuranRef: (surah: Int, ayah: Int) -> Unit = { _, _ -> },
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val lang = settings.language
    val arabicIndic = settings.useArabicIndicNumerals
    val s = LocalStrings.current
    var tabIndex by remember { mutableIntStateOf(0) }

    val loadedVerses = remember { mutableStateOf<Map<String, AyahEntity>>(emptyMap()) }
    LaunchedEffect(Unit) {
        val refs = IstighfarAndHisnCatalog.quranVerseRefs.map { it.surah to it.ayah }
        loadedVerses.value = viewModel.loadAyahsByRefs(refs)
    }

    com.example.ui.components.SoberScreenBackdrop(
        darkImageRes = com.example.R.drawable.img_card_sira_lantern,
        darkAlpha = 0.24f,
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("istighfar_back_btn")
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = pickLang(lang, "رجوع", "Retour", "Back", "Atrás")
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = pickLang(lang, "الاستغفار والتوبة", "Istighfar & Repentir", "Istighfar & Repentance", "Istighfar y Arrepentimiento"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = pickLang(
                        lang,
                        "متزامن مع الأداة على الشاشة الرئيسية",
                        "Synchronisé avec le widget",
                        "Synced with home widget",
                        "Sincronizado con el widget"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.size(48.dp))
        }

        PrimaryTabRow(selectedTabIndex = tabIndex) {
            Tab(
                selected = tabIndex == 0,
                onClick = { tabIndex = 0 },
                text = { Text(pickLang(lang, "العداد والسجل", "Compteur & Suivi", "Counter & History", "Contador e historial")) },
                modifier = Modifier.testTag("istighfar_tab_counter")
            )
            Tab(
                selected = tabIndex == 1,
                onClick = { tabIndex = 1 },
                text = { Text(pickLang(lang, "الصيغ والمصادر", "Formules & Sources", "Formulas & Sources", "Fórmulas y fuentes")) },
                modifier = Modifier.testTag("istighfar_tab_sources")
            )
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Box(modifier = Modifier.fillMaxSize().widthIn(max = 680.dp)) {
                if (tabIndex == 0) {
                    IstighfarCounterTab(viewModel, settings, arabicIndic, s.share, s.reset)
                } else {
                    IstighfarSourcesTab(
                        viewModel = viewModel,
                        settings = settings,
                        loadedVerses = loadedVerses.value,
                        onOpenQuranRef = onOpenQuranRef
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun IstighfarCounterTab(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    arabicIndic: Boolean,
    shareLabel: String,
    resetLabel: String,
) {
    val lang = settings.language
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val formulas = IstighfarAndHisnCatalog.coreFormulas
    var count by remember(settings.istighfarCount) { mutableIntStateOf(settings.istighfarCount) }
    var target by remember(settings.istighfarTarget) { mutableIntStateOf(settings.istighfarTarget.coerceAtLeast(1)) }
    var phraseIdx by remember(settings.istighfarPhraseIndex) {
        mutableIntStateOf(((settings.istighfarPhraseIndex % formulas.size) + formulas.size) % formulas.size)
    }
    val formula = formulas[phraseIdx]
    val progress = (count.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f)
    val history = remember(settings.istighfarHistoryJson) {
        IstighfarHistoryCodec.decode(settings.istighfarHistoryJson)
    }
    val totalHistory = remember(history) { IstighfarHistoryCodec.totalCount(history) }
    val completedDays = remember(history) { IstighfarHistoryCodec.completedDays(history) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.92f),
                border = BorderStroke(0.9.dp, androidx.compose.ui.graphics.Color(0xFFD4AF37).copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = formula.arabic,
                        fontFamily = LocalReadingVisuals.current.arabicFontChoice.toFontFamily(),
                        fontSize = 30.sp,
                        lineHeight = 46.sp,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    if (lang != AppLanguage.AR && settings.showTransliterationInDhikr) {
                        val translit = when (formula.id) {
                            "astaghfirullah" -> "Astaghfirullah"
                            "astaghfirullah_wa_atubu" -> "Astaghfirullah wa atubu ilayh"
                            else -> "Astaghfirullah al-'Azim wa atubu ilayh"
                        }
                        Text(
                            text = translit,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            textAlign = TextAlign.Center
                        )
                    }
                    ProvenancePill(
                        text = formatLocalizedDigits(
                            if (lang == AppLanguage.AR) "${formula.sourceAr} · ${formula.noteAr}"
                            else "${formula.sourceLatin} · ${pickLang(lang, formula.noteAr, formula.noteFr, formula.noteEn, formula.noteEs)}",
                            arabicIndic
                        )
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(formulas.size) { idx ->
                            val f = formulas[idx]
                            FilterChip(
                                selected = idx == phraseIdx,
                                onClick = {
                                    phraseIdx = idx
                                    viewModel.saveIstighfar(count, target, idx)
                                },
                                label = {
                                    val labelNum = (idx + 1).formatLocalized(arabicIndic)
                                    Text(
                                        if (lang == AppLanguage.AR) "صيغة $labelNum"
                                        else pickLang(lang, "صيغة $labelNum", "Formule $labelNum", "Formula $labelNum", "Fórmula $labelNum")
                                    )
                                },
                                modifier = Modifier.testTag("istighfar_formula_${f.id}")
                            )
                        }
                    }
                }
            }
        }

        item {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .height(8.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                modifier = Modifier
                    .size(204.dp)
                    .clip(CircleShape)
                    .clickable {
                        count++
                        if (settings.tasbihVibrate) {
                            haptic.performHapticFeedback(
                                if (count % target == 0) HapticFeedbackType.LongPress
                                else HapticFeedbackType.TextHandleMove
                            )
                        }
                        viewModel.saveIstighfar(count, target, phraseIdx)
                    }
                    .testTag("istighfar_tap_circle"),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 8.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = count.formatLocalized(arabicIndic),
                            style = MaterialTheme.typography.displayLarge,
                            fontSize = 54.sp,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "/ ${target.formatLocalized(arabicIndic)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = LocalReadingVisuals.current.mushafBorder
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TextButton(
                    onClick = {
                        count = 0
                        viewModel.saveIstighfar(0, target, phraseIdx)
                    },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("istighfar_reset_btn")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(resetLabel)
                }
                TextButton(
                    onClick = {
                        val cStr = count.formatLocalized(arabicIndic)
                        val tStr = target.formatLocalized(arabicIndic)
                        val text = pickLang(
                            lang,
                            "${formula.arabic}\n$cStr / $tStr (هدف شخصي) — تطبيق بسم الله",
                            "${formula.arabic}\n$cStr / $tStr (objectif personnel) — BISMILLAH",
                            "${formula.arabic}\n$cStr / $tStr (personal goal) — BISMILLAH",
                            "${formula.arabic}\n$cStr / $tStr (meta personal) — BISMILLAH"
                        )
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, text)
                        }
                        context.startActivity(Intent.createChooser(share, shareLabel))
                    },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("istighfar_share_btn")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(shareLabel)
                }
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = pickLang(
                        lang,
                        "أهداف شخصية (ليست عددًا مفروضًا)",
                        "Objectifs personnels (non présentés comme prophétiques)",
                        "Personal daily goals (not presented as prescribed)",
                        "Metas personales (no presentadas como prescritas)"
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(IstighfarAndHisnCatalog.PERSONAL_GOAL_PRESETS) { preset ->
                        FilterChip(
                            selected = target == preset,
                            onClick = {
                                target = preset
                                viewModel.saveIstighfar(count, preset, phraseIdx)
                            },
                            label = { Text(preset.formatLocalized(arabicIndic)) },
                            modifier = Modifier.testTag("istighfar_goal_$preset")
                        )
                    }
                    item {
                        FilterChip(
                            selected = settings.tasbihVibrate,
                            onClick = { viewModel.setTasbihVibrate(!settings.tasbihVibrate) },
                            label = {
                                Text(
                                    if (settings.tasbihVibrate) pickLang(lang, "اهتزاز", "Vib.", "Vib.", "Vib.")
                                    else pickLang(lang, "صامت", "Sil.", "Mute", "Sil.")
                                )
                            }
                        )
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (lang != AppLanguage.AR) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = pickLang(
                                    lang,
                                    "إظهار النطق اللاتيني",
                                    "Afficher la translittération (avec l'arabe)",
                                    "Show transliteration (with Arabic)",
                                    "Mostrar transliteración (con árabe)"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = settings.showTransliterationInDhikr,
                                onCheckedChange = { viewModel.setShowTransliterationInDhikr(it) },
                                modifier = Modifier.testTag("istighfar_translit_switch")
                            )
                        }
                        HorizontalDivider()
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text(
                                    text = pickLang(lang, "تذكير يومي بالاستغفار", "Rappel quotidien d'Istighfar", "Daily Istighfar reminder", "Recordatorio diario de Istighfar"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = formatLocalizedDigits(
                                        pickLang(lang, "يومياً الساعة 21:00 (تقريبي)", "Chaque jour à 21:00 (inexact)", "Daily around 21:00", "Cada día a las 21:00"),
                                        arabicIndic
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = settings.autoIstighfarReminder,
                            onCheckedChange = { viewModel.setAutomationEnabled(AutomationScheduler.TYPE_ISTIGHFAR_DAILY, it) },
                            modifier = Modifier.testTag("istighfar_reminder_switch")
                        )
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = pickLang(lang, "السجل (آخر ٧ أيام)", "Historique (7 derniers jours)", "History (last 7 days)", "Historial (últimos 7 días)"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (history.isNotEmpty()) {
                            IconButton(
                                onClick = { viewModel.clearIstighfarHistory() },
                                modifier = Modifier.testTag("istighfar_clear_history_btn")
                            ) {
                                Icon(
                                    Icons.Filled.DeleteOutline,
                                    contentDescription = pickLang(lang, "مسح السجل", "Effacer l'historique", "Clear history", "Borrar historial")
                                )
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = totalHistory.formatLocalized(arabicIndic),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = pickLang(lang, "المجموع المسجل", "Total enregistré", "Total logged", "Total registrado"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = completedDays.formatLocalized(arabicIndic),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = pickLang(lang, "أيام مكتملة", "Objectifs atteints", "Goals reached", "Metas logradas"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (history.isEmpty()) {
                        Text(
                            text = pickLang(
                                lang,
                                "لا يوجد سجل بعد — ابدأ بالعد وسُيحفظ يوميًا هنا.",
                                "Aucun historique pour le moment — commencez à compter pour suivre vos jours.",
                                "No history yet — start counting to track your daily log.",
                                "Aún no hay historial — empieza a contar para registrar tus días."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        history.take(7).forEach { entry ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formatLocalizedDigits(entry.isoDate, arabicIndic),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatLocalizedDigits("${entry.count} / ${entry.target}", arabicIndic),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (entry.count >= entry.target) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IstighfarSourcesTab(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    loadedVerses: Map<String, AyahEntity>,
    onOpenQuranRef: (Int, Int) -> Unit,
) {
    val lang = settings.language
    val arabicIndic = settings.useArabicIndicNumerals
    val context = LocalContext.current
    var selectedCat by remember { mutableStateOf(IstighfarCategory.ALL) }
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()

    val verses = IstighfarAndHisnCatalog.quranVerseRefs.filter { ref ->
        val catOk = selectedCat == IstighfarCategory.ALL || selectedCat in ref.categories
        val ayah = loadedVerses[ref.key]
        val qOk = q.isBlank() || ref.note(lang).lowercase().contains(q) ||
            "${ref.surah}:${ref.ayah}".contains(q) ||
            (ayah?.textUthmani?.contains(query.trim()) == true) ||
            (ayah?.translationFr?.lowercase()?.contains(q) == true) ||
            (ayah?.translationEn?.lowercase()?.contains(q) == true)
        catOk && qOk
    }

    val pending = IstighfarAndHisnCatalog.pendingReferences.filter { p ->
        val catOk = selectedCat == IstighfarCategory.ALL || selectedCat in p.categories
        val qOk = q.isBlank() || p.title(lang).lowercase().contains(q) || p.reference(lang).lowercase().contains(q)
        catOk && qOk
    }

    val relatedAdhkar = IstighfarAndHisnCatalog.hisnEntries.filter { entry ->
        val mapped = when (selectedCat) {
            IstighfarCategory.ALL -> true
            IstighfarCategory.MORNING -> entry.raw.category == "morning"
            IstighfarCategory.EVENING -> entry.raw.category == "evening"
            IstighfarCategory.AFTER_PRAYER -> entry.raw.category == "after_prayer"
            IstighfarCategory.SLEEP -> entry.raw.category == "sleep"
            IstighfarCategory.DISTRESS -> entry.raw.id == "d4"
            IstighfarCategory.REPENTANCE -> entry.raw.id in setOf("ap1", "m5", "e5")
            else -> false
        }
        val qOk = q.isBlank() || entry.raw.arabic.contains(query.trim()) ||
            entry.raw.fr.lowercase().contains(q) || entry.raw.en.lowercase().contains(q)
        mapped && qOk
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                placeholder = { Text(pickLang(lang, "ابحث في الآيات والصيغ…", "Rechercher versets ou formules…", "Search verses or formulas…", "Buscar versículos o fórmulas…")) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("istighfar_search_input")
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(IstighfarCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCat == cat,
                        onClick = { selectedCat = cat },
                        label = { Text(cat.label(lang)) },
                        modifier = Modifier.testTag("istighfar_cat_${cat.id}")
                    )
                }
            }
        }

        if (pending.isNotEmpty()) {
            items(pending, key = { it.id }) { ref ->
                PendingReferenceCard(ref = ref, lang = lang, arabicIndic = arabicIndic)
            }
        }

        if (verses.isNotEmpty()) {
            item {
                Text(
                    text = pickLang(lang, "آيات قرآنية (محمّلة من المصحف المحلي)", "Versets coraniques (Coran hors ligne)", "Quran verses (offline Mushaf)", "Versículos coránicos (Corán local)"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(verses, key = { it.key }) { ref ->
                QuranRefCard(
                    ref = ref,
                    ayah = loadedVerses[ref.key],
                    lang = lang,
                    arabicIndic = arabicIndic,
                    isFav = ref.key in settings.favoriteDhikrIds,
                    onToggleFav = { viewModel.toggleFavoriteDhikr(ref.key) },
                    onOpenQuran = { onOpenQuranRef(ref.surah, ref.ayah) },
                    onCopy = { txt ->
                        context.getSystemService(android.content.ClipboardManager::class.java)
                            ?.setPrimaryClip(android.content.ClipData.newPlainText("istighfar", txt))
                    },
                    onShare = { txt ->
                        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, txt)
                        }, ref.note(lang)))
                    }
                )
            }
        }

        if (relatedAdhkar.isNotEmpty()) {
            item {
                Text(
                    text = pickLang(lang, "أذكار مأثورة موثّقة", "Rappels vérifiés du recueil", "Verified remembrances", "Recuerdos verificados"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(relatedAdhkar, key = { it.id }) { item ->
                val isFav = item.id in settings.favoriteDhikrIds
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProvenancePill(text = item.authenticity(lang))
                            IconButton(onClick = { viewModel.toggleFavoriteDhikr(item.id) }) {
                                Icon(
                                    imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    tint = if (isFav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    contentDescription = pickLang(lang, "مفضلة", "Favori", "Favorite", "Favorito")
                                )
                            }
                        }
                        ArabicQuranText(text = item.raw.arabic, fontSizeOverrideSp = 20f)
                        if (lang != AppLanguage.AR) {
                            if (settings.showTransliterationInDhikr) {
                                Text(item.raw.transliteration, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                            }
                            Text(
                                if (lang == AppLanguage.EN || lang == AppLanguage.ES) item.raw.en else item.raw.fr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(item.raw.sourceLabel(lang, arabicIndic), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuranRefCard(
    ref: QuranVerseRef,
    ayah: AyahEntity?,
    lang: AppLanguage,
    arabicIndic: Boolean,
    isFav: Boolean,
    onToggleFav: () -> Unit,
    onOpenQuran: () -> Unit,
    onCopy: (String) -> Unit,
    onShare: (String) -> Unit,
) {
    val coordLabel = formatLocalizedDigits("${ref.surah}:${ref.ayah}", arabicIndic)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProvenancePill(text = pickLang(lang, "سورة $coordLabel", "Coran $coordLabel", "Quran $coordLabel", "Corán $coordLabel"))
                Row {
                    IconButton(onClick = onOpenQuran) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = pickLang(lang, "فتح في المصحف", "Ouvrir dans le Coran", "Open in Quran", "Abrir en el Corán"))
                    }
                    IconButton(onClick = onToggleFav) {
                        Icon(
                            imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            tint = if (isFav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            contentDescription = pickLang(lang, "مفضلة", "Favori", "Favorite", "Favorito")
                        )
                    }
                }
            }
            if (ayah != null) {
                ArabicQuranText(text = ayah.textUthmani, fontSizeOverrideSp = 22f)
                if (lang != AppLanguage.AR) {
                    val tr = if (lang == AppLanguage.FR) ayah.translationFr else ayah.translationEn
                    if (tr.isNotBlank()) {
                        Text(tr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                val shareTxt = buildString {
                    append(ayah.textUthmani)
                    if (lang != AppLanguage.AR) {
                        val tr = if (lang == AppLanguage.FR) ayah.translationFr else ayah.translationEn
                        if (tr.isNotBlank()) append("\n\n$tr")
                    }
                    append("\n($coordLabel)")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(ref.note(lang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                    Row {
                        IconButton(onClick = { onCopy(shareTxt) }) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = pickLang(lang, "نسخ", "Copier", "Copy", "Copiar"))
                        }
                        IconButton(onClick = { onShare(shareTxt) }) {
                            Icon(Icons.Filled.Share, contentDescription = pickLang(lang, "مشاركة", "Partager", "Share", "Compartir"))
                        }
                    }
                }
            } else {
                Text(
                    text = pickLang(
                        lang,
                        "يتم تحميل الآية من قاعدة المصحف المحلية…",
                        "Chargement du verset depuis le Coran hors ligne…",
                        "Loading verse from offline Quran database…",
                        "Cargando versículo desde el Corán local…"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PendingReferenceCard(
    ref: PendingSourceReference,
    lang: AppLanguage,
    arabicIndic: Boolean,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(ref.title(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    formatLocalizedDigits(ref.reference(lang), arabicIndic),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    formatLocalizedDigits(ref.status(lang), arabicIndic),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
