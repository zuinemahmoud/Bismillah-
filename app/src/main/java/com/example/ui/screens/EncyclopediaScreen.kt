package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.catalog.BattleStatisticRange
import com.example.data.catalog.CompanionProfile
import com.example.data.catalog.EditorialTag
import com.example.data.catalog.EncyclopediaCompanionsData
import com.example.data.catalog.EncyclopediaHistoryData
import com.example.data.catalog.EncyclopediaProphetsData
import com.example.data.catalog.HistoricalBattleEvent
import com.example.data.catalog.HistoryTimelineEvent
import com.example.data.catalog.ProphetProfile
import com.example.data.catalog.ProviderStatus
import com.example.data.catalog.SourceLicenseRegistry
import com.example.data.catalog.UniversalLibrarySearch
import com.example.data.preferences.UserSettings
import com.example.ui.RafiqViewModel
import com.example.ui.components.ProvenancePill
import com.example.ui.theme.AmiriFontFamily
import java.util.Calendar

private sealed interface SelectedEncyclopediaItem {
    data class Prophet(val p: ProphetProfile) : SelectedEncyclopediaItem
    data class Companion(val c: CompanionProfile) : SelectedEncyclopediaItem
    data class History(val h: HistoryTimelineEvent) : SelectedEncyclopediaItem
    data class Battle(val b: HistoricalBattleEvent) : SelectedEncyclopediaItem
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EncyclopediaScreen(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    onOpenQuranRef: (surah: Int, ayah: Int) -> Unit,
    onExplainWithAi: (label: String, excerpt: String, question: String) -> Unit = { _, _, _ -> },
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val favorites by viewModel.encyclopediaFavorites.collectAsStateWithLifecycle()
    val favIds = remember(favorites) { favorites.map { it.itemId }.toSet() }

    var selectedTab by remember { mutableIntStateOf(0) } // 0=Compagnons, 1=Prophètes(25), 2=Histoire, 3=Batailles
    var search by remember { mutableStateOf("") }
    var parallelTrilingual by remember { mutableStateOf(false) }
    var kidsMode by remember { mutableStateOf(false) }
    var selectedPeriod by remember { mutableStateOf("all") }
    var selectedItem by remember { mutableStateOf<SelectedEncyclopediaItem?>(null) }
    var showUniversalSheet by remember { mutableStateOf(false) }

    val lang = settings.language.code
    val tabs = listOf(
        if (lang == "ar") "الصحابة والصحابيات" else "Compagnons",
        if (lang == "ar") "الأنبياء (25)" else "Prophètes (25)",
        if (lang == "ar") "تاريخ الإسلام" else "Histoire",
        if (lang == "ar") "المعارك والأحداث" else "Batailles & Événements",
    )

    // Deterministic Story of the Day rotating over all 25 Quranic prophets
    val dayOfYear = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val storyOfTheDay = remember(dayOfYear) {
        EncyclopediaProphetsData.all25QuranicProphets[dayOfYear % EncyclopediaProphetsData.all25QuranicProphets.size]
    }

    val filteredCompanions = remember(search, kidsMode) {
        EncyclopediaCompanionsData.profiles.filter { c ->
            (!kidsMode || c.isKidsFriendly) && (
                search.isBlank() ||
                    c.nameAr.contains(search) ||
                    c.nameFr.contains(search, true) ||
                    c.nameEn.contains(search, true) ||
                    c.transliteration.contains(search, true) ||
                    c.majorEvents.any { it.contains(search, true) }
                )
        }
    }
    val filteredProphets = remember(search, kidsMode) {
        EncyclopediaProphetsData.all25QuranicProphets.filter { p ->
            (!kidsMode || p.isKidsFriendly) && (
                search.isBlank() ||
                    p.nameAr.contains(search) ||
                    p.nameFr.contains(search, true) ||
                    p.nameEn.contains(search, true) ||
                    p.transliteration.contains(search, true)
                )
        }
    }
    val filteredHistory = remember(search, selectedPeriod) {
        EncyclopediaHistoryData.timelineEvents.filter { ev ->
            (selectedPeriod == "all" || ev.periodId == selectedPeriod) && (
                search.isBlank() ||
                    ev.title.ar.contains(search) || ev.title.fr.contains(search, true) || ev.title.en.contains(search, true) ||
                    ev.keyFigures.contains(search, true)
                )
        }
    }
    val filteredBattles = remember(search) {
        EncyclopediaHistoryData.battlesAndEvents.filter { b ->
            search.isBlank() ||
                b.name.ar.contains(search) || b.name.fr.contains(search, true) || b.name.en.contains(search, true) ||
                b.location.fr.contains(search, true)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("encyclopedia_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("موسوعة الإسلام", fontFamily = AmiriFontFamily, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Encyclopédie de l'Islam · Arabe en priorité", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = { parallelTrilingual = !parallelTrilingual }, modifier = Modifier.testTag("encyclopedia_trilingual_toggle")) {
                Icon(
                    Icons.Filled.Translate,
                    contentDescription = "Affichage parallèle AR/FR/EN",
                    tint = if (parallelTrilingual) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { kidsMode = !kidsMode }, modifier = Modifier.testTag("encyclopedia_kids_toggle")) {
                Icon(
                    Icons.Filled.ChildCare,
                    contentDescription = "Parcours enfants & débutants",
                    tint = if (kidsMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { showUniversalSheet = true }, modifier = Modifier.testTag("encyclopedia_universal_library_btn")) {
                Icon(
                    Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = "Grande Bibliothèque : Recherche, Parcours & Licences",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("ابحث بالعربية أو Français / English...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).testTag("encyclopedia_search_input")
        )

        PrimaryScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, lbl ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(lbl, maxLines = 1) },
                    modifier = Modifier.testTag("encyclopedia_tab_$idx")
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 100.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Story of the day card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable {
                        selectedItem = SelectedEncyclopediaItem.Prophet(storyOfTheDay)
                    },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.AutoStories, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                            Text("قصة اليوم · Histoire du jour", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary)
                        }
                        Text("${storyOfTheDay.nameAr} — ${storyOfTheDay.nameFr}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                        Text(storyOfTheDay.lessons.get(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f))
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    item {
                        Text(EncyclopediaCompanionsData.extensibleNote.get(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    items(filteredCompanions, key = { it.id }) { comp ->
                        val isFav = favIds.contains("companion_${comp.id}")
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable {
                                selectedItem = SelectedEncyclopediaItem.Companion(comp)
                                viewModel.recordEncyclopediaProgress("companion_${comp.id}", "companion", 0)
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(comp.nameAr, fontFamily = AmiriFontFamily, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Text(if (parallelTrilingual) "${comp.nameFr} · ${comp.nameEn}" else comp.nameFr, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text(comp.eraLabel.get(lang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { viewModel.toggleEncyclopediaFavorite("companion_${comp.id}", "companion", comp.nameFr) }) {
                                        Icon(if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, contentDescription = "Favori")
                                    }
                                }
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ProvenancePill(text = comp.primaryTag.label(lang))
                                    if (comp.isFemale) ProvenancePill(text = "الصحابيات / Compagne")
                                    if (comp.transmittedHadiths.isNotEmpty()) ProvenancePill(text = "${comp.transmittedHadiths.size} hadith(s)")
                                }
                            }
                        }
                    }
                }
                1 -> {
                    item {
                        Text(EncyclopediaProphetsData.traditionalNotInQuran25Note.get(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    items(filteredProphets, key = { it.id }) { prophet ->
                        val isFav = favIds.contains("prophet_${prophet.id}")
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable {
                                selectedItem = SelectedEncyclopediaItem.Prophet(prophet)
                                viewModel.recordEncyclopediaProgress("prophet_${prophet.id}", "prophet", 0)
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("${prophet.orderNumber}.", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.width(30.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(prophet.nameAr, fontFamily = AmiriFontFamily, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Text(if (parallelTrilingual) "${prophet.nameFr} · ${prophet.nameEn}" else prophet.nameFr, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text("${prophet.mentionedCountNote} · ${EditorialTag.CORAN.label(lang)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { viewModel.toggleEncyclopediaFavorite("prophet_${prophet.id}", "prophet", prophet.nameFr) }) {
                                    Icon(if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, contentDescription = "Favori")
                                }
                            }
                        }
                    }
                }
                2 -> {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(EncyclopediaHistoryData.periodLabels, key = { it.first }) { (pid, title) ->
                                FilterChip(selected = selectedPeriod == pid, onClick = { selectedPeriod = pid }, label = { Text(title.get(lang)) })
                            }
                        }
                    }
                    items(filteredHistory, key = { it.id }) { ev ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { selectedItem = SelectedEncyclopediaItem.History(ev) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                ProvenancePill(text = ev.dateLabel.get(lang))
                                Text(ev.title.ar, fontFamily = AmiriFontFamily, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                Text(if (parallelTrilingual) "${ev.title.fr} · ${ev.title.en}" else ev.title.get(lang), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text(ev.summary.get(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${ev.tag.label(lang)} · ${ev.sources}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
                3 -> {
                    item {
                        Text(
                            "Approche historique et pédagogique : les chiffres incertains sont indiqués sous forme de fourchettes estimées ou « inconnu / non établi ».",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(filteredBattles, key = { it.id }) { b ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { selectedItem = SelectedEncyclopediaItem.Battle(b) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(b.name.ar, fontFamily = AmiriFontFamily, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                        Text(if (parallelTrilingual) "${b.name.fr} · ${b.name.en}" else b.name.get(lang), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    }
                                    ProvenancePill(text = if (b.eventType == "treaty") "Traité de paix" else b.dateLabel.get(lang))
                                }
                                Text("${b.location.get(lang)} (${b.coordinatesNote})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                Text(b.overview.get(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                b.statistics?.let { stats -> BattleForcesChart(stats = stats, lang = lang) }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedItem?.let { item ->
        ModalBottomSheet(onDismissRequest = { selectedItem = null }) {
            EncyclopediaDetailSheet(
                item = item,
                lang = lang,
                parallelTrilingual = parallelTrilingual,
                onOpenQuranRef = { s, a ->
                    selectedItem = null
                    onOpenQuranRef(s, a)
                },
                onExplainWithAi = { label, excerpt, q ->
                    selectedItem = null
                    onExplainWithAi(label, excerpt, q)
                }
            )
        }
    }

    if (showUniversalSheet) {
        UniversalLibrarySheet(
            lang = lang,
            onOpenQuranRef = onOpenQuranRef,
            onDismiss = { showUniversalSheet = false }
        )
    }
}

@Composable
private fun BattleForcesChart(stats: BattleStatisticRange, lang: String) {
    val maxVal = listOfNotNull(stats.sideAMax, stats.sideBMax).maxOrNull()?.coerceAtLeast(1) ?: 1
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.outlineVariant

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stats.label.get(lang), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${stats.sideAName} : ${stats.sideADisplay}", style = MaterialTheme.typography.labelSmall)
            Text("${stats.sideBName} : ${stats.sideBDisplay}", style = MaterialTheme.typography.labelSmall)
        }
        Canvas(modifier = Modifier.fillMaxWidth().height(20.dp)) {
            val h = size.height / 2f - 2.dp.toPx()
            val wA = ((stats.sideAMax ?: 0).toFloat() / maxVal) * size.width
            val wB = ((stats.sideBMax ?: 0).toFloat() / maxVal) * size.width
            drawRect(color = trackColor, size = Size(size.width, h))
            drawRect(color = primaryColor, size = Size(wA, h))
            drawRect(color = trackColor, topLeft = Offset(0f, h + 4.dp.toPx()), size = Size(size.width, h))
            drawRect(color = secondaryColor, topLeft = Offset(0f, h + 4.dp.toPx()), size = Size(wB, h))
        }
        Text(stats.sourceNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EncyclopediaDetailSheet(
    item: SelectedEncyclopediaItem,
    lang: String,
    parallelTrilingual: Boolean,
    onOpenQuranRef: (Int, Int) -> Unit,
    onExplainWithAi: (String, String, String) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(20.dp, 8.dp, 20.dp, 32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when (item) {
            is SelectedEncyclopediaItem.Prophet -> {
                val p = item.p
                item {
                    Text(p.nameAr, fontFamily = AmiriFontFamily, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("${p.nameFr} · ${p.nameEn} (${p.mentionedCountNote})", style = MaterialTheme.typography.titleSmall)
                }
                items(p.sections) { sec ->
                    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(sec.title.get(lang), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                ProvenancePill(text = sec.tag.label(lang))
                            }
                            Text(sec.body.ar, fontFamily = AmiriFontFamily, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                            if (parallelTrilingual || lang != "ar") {
                                Text(sec.body.fr, style = MaterialTheme.typography.bodySmall)
                            }
                            if (parallelTrilingual || lang == "en") {
                                Text(sec.body.en, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                item {
                    Text("Références coraniques :", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        p.quranRefs.forEach { r ->
                            OutlinedButton(onClick = { onOpenQuranRef(r.surah, r.ayah) }) {
                                Text("Coran ${r.label}")
                            }
                        }
                    }
                    Text("Sources : ${p.sources}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    OutlinedButton(
                        onClick = {
                            onExplainWithAi(
                                "Prophète ${p.nameFr} (${p.nameAr})",
                                "${p.mission.fr} | ${p.lessons.fr} | Sources : ${p.sources}",
                                "Présente les enseignements principaux et les références coraniques concernant ${p.nameFr} en distinguant les textes des commentaires."
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Approfondir avec l'IA")
                    }
                }
            }
            is SelectedEncyclopediaItem.Companion -> {
                val c = item.c
                item {
                    Text(c.nameAr, fontFamily = AmiriFontFamily, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("${c.nameFr} · ${c.nameEn}", style = MaterialTheme.typography.titleSmall)
                    Text(c.birthDeathNote.get(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(c.tribeAndOrigin.get(lang), style = MaterialTheme.typography.bodySmall)
                    Text("Conversion : ${c.conversionSummary.get(lang)}", style = MaterialTheme.typography.bodySmall)
                    Text("Lien avec le Prophète ﷺ : ${c.relationToProphet.get(lang)}", style = MaterialTheme.typography.bodySmall)
                }
                items(c.sections) { sec ->
                    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(sec.title.get(lang), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text(sec.body.ar, fontFamily = AmiriFontFamily, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                            Text(sec.body.fr, style = MaterialTheme.typography.bodySmall)
                            if (parallelTrilingual) Text(sec.body.en, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (c.transmittedHadiths.isNotEmpty()) {
                    item { Text("Hadiths rapportés (références vérifiées) :", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold) }
                    items(c.transmittedHadiths) { h ->
                        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(h.arabicText, fontFamily = AmiriFontFamily, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                                Text(h.translationFr, style = MaterialTheme.typography.bodySmall)
                                Text(h.translationEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${h.collection} n°${h.number} · ${h.grading}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
                item {
                    Text("Sources : ${c.sources}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = {
                            onExplainWithAi(
                                "Compagnon ${c.nameFr} (${c.nameAr})",
                                "${c.conversionSummary.fr} | ${c.relationToProphet.fr} | Sources : ${c.sources}",
                                "Explique le rôle et les repères historiques vérifiés de ${c.nameFr}."
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Approfondir avec l'IA")
                    }
                }
            }
            is SelectedEncyclopediaItem.History -> {
                val h = item.h
                item {
                    ProvenancePill(text = h.dateLabel.get(lang))
                    Text(h.title.ar, fontFamily = AmiriFontFamily, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                    Text("${h.title.fr} · ${h.title.en}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(h.summary.ar, fontFamily = AmiriFontFamily, style = MaterialTheme.typography.bodyMedium)
                    Text(h.summary.fr, style = MaterialTheme.typography.bodyMedium)
                    Text("Acteurs : ${h.keyFigures}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text(h.contextAndImpact.get(lang), style = MaterialTheme.typography.bodySmall)
                    Text("Sources : ${h.sources}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    OutlinedButton(
                        onClick = {
                            onExplainWithAi(
                                "Histoire : ${h.title.fr}",
                                "${h.summary.fr} | ${h.contextAndImpact.fr} | Sources : ${h.sources}",
                                "Explique le contexte historique et l'héritage de cet événement."
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Approfondir avec l'IA")
                    }
                }
            }
            is SelectedEncyclopediaItem.Battle -> {
                val b = item.b
                item {
                    ProvenancePill(text = "${b.dateLabel.get(lang)} · ${b.tag.label(lang)}")
                    Text(b.name.ar, fontFamily = AmiriFontFamily, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                    Text("${b.name.fr} · ${b.name.en}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("Lieu : ${b.location.get(lang)} (${b.coordinatesNote})", style = MaterialTheme.typography.bodySmall)
                    Text("Contexte : ${b.historicalContext.get(lang)}", style = MaterialTheme.typography.bodySmall)
                    Text("Causes & enjeux : ${b.causesAndStakes.get(lang)}", style = MaterialTheme.typography.bodySmall)
                    Text("Acteurs : ${b.actors.get(lang)}", style = MaterialTheme.typography.bodySmall)
                    Text("Déroulement : ${b.overview.get(lang)}", style = MaterialTheme.typography.bodySmall)
                    Text("Conséquences : ${b.outcomeAndConsequences.get(lang)}", style = MaterialTheme.typography.bodySmall)
                    Text("Durée : ${b.durationNote.get(lang)}", style = MaterialTheme.typography.bodySmall)
                    Text("Pertes (selon sources) : ${b.casualtiesNote.get(lang)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    b.statistics?.let { BattleForcesChart(it, lang) }
                    Text("Sources : ${b.sources}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    OutlinedButton(
                        onClick = {
                            onExplainWithAi(
                                "Événement : ${b.name.fr}",
                                "${b.historicalContext.fr} | ${b.outcomeAndConsequences.fr} | Sources : ${b.sources}",
                                "Synthétise le contexte et les conséquences documentées sans ajouter de chiffres non sourcés."
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Approfondir avec l'IA")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UniversalLibrarySheet(
    lang: String,
    onOpenQuranRef: (surah: Int, ayah: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var sheetTab by remember { mutableIntStateOf(0) } // 0=Recherche, 1=Parcours (9), 2=Sources & Licences
    var query by remember { mutableStateOf("") }
    val results = remember(query) { UniversalLibrarySearch.search(query, limit = 30) }
    val audit = remember { UniversalLibrarySearch.runIntegrityAudit() }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    "المكتبة الإسلامية الشاملة",
                    fontFamily = AmiriFontFamily,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Recherche universelle · ${UniversalLibrarySearch.learningPaths.size} parcours · ${audit.totalProviders} sources auditées",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            PrimaryScrollableTabRow(selectedTabIndex = sheetTab, edgePadding = 16.dp) {
                Tab(selected = sheetTab == 0, onClick = { sheetTab = 0 }, text = { Text("Recherche") }, modifier = Modifier.testTag("universal_tab_search"))
                Tab(selected = sheetTab == 1, onClick = { sheetTab = 1 }, text = { Text("Parcours (9)") }, modifier = Modifier.testTag("universal_tab_paths"))
                Tab(selected = sheetTab == 2, onClick = { sheetTab = 2 }, text = { Text("Sources & Licences") }, modifier = Modifier.testTag("universal_tab_sources"))
            }
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().height(420.dp)
            ) {
                when (sheetTab) {
                    0 -> {
                        item {
                            OutlinedTextField(
                                value = query,
                                onValueChange = { query = it },
                                placeholder = { Text("Ex: ابراهيم, Badr, Al-Fatiha, Bukhari, Qamar...") },
                                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("universal_search_input")
                            )
                        }
                        if (query.trim().length < 2) {
                            item {
                                Text(
                                    "Saisissez au moins 2 caractères. La recherche arabe ignore les diacritiques (tashkeel) et normalise أ/إ/آ/ة/ى.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else if (results.isEmpty()) {
                            item {
                                Text("Aucun résultat local pour « $query ».", style = MaterialTheme.typography.bodySmall)
                            }
                        } else {
                            items(results, key = { it.id }) { res ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth().clickable(enabled = res.quranSurahRef != null) {
                                        res.quranSurahRef?.let {
                                            onDismiss()
                                            onOpenQuranRef(it, 1)
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        ProvenancePill(text = if (lang == "ar") res.type.labelAr else res.type.labelFr)
                                        Text(res.titleAr, fontFamily = AmiriFontFamily, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                        Text(res.titleFr, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text(res.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (res.reference.isNotBlank()) {
                                            Text(res.reference, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        items(UniversalLibrarySearch.learningPaths, key = { it.id }) { path ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        ProvenancePill(text = path.level)
                                        Text(path.titleAr, fontFamily = AmiriFontFamily, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Text(path.titleFr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    path.steps.forEachIndexed { idx, step ->
                                        Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                    2 -> {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        "Audit intégrité : ${audit.validatedCount} validées · ${audit.needsVerificationCount} à vérifier · ${audit.prophetsCount} prophètes · ${audit.libraryBooksCount} livres",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "Aucun contenu protégé n'est redistribué ni extrait par scraping non autorisé.",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                        items(SourceLicenseRegistry.providers, key = { it.id }) { p ->
                            val statusColor = when (p.status) {
                                ProviderStatus.VALIDE -> MaterialTheme.colorScheme.primary
                                ProviderStatus.LIMITE -> MaterialTheme.colorScheme.tertiary
                                ProviderStatus.A_VERIFIER -> MaterialTheme.colorScheme.secondary
                                ProviderStatus.INDISPONIBLE -> MaterialTheme.colorScheme.error
                            }
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text(p.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        Text(p.status.labelFr, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = statusColor)
                                    }
                                    Text("${p.accessCategory.labelFr} · ${p.languages}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Text("Licence : ${p.license}", style = MaterialTheme.typography.bodySmall)
                                    Text(p.technicalNotes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(p.officialUrl, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

