package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.SearchResultType
import com.example.data.catalog.UniversalLibrarySearch
import com.example.data.local.RecentSearchEntity
import com.example.data.preferences.UserSettings
import com.example.ui.components.ProvenancePill
import com.example.ui.theme.AmiriFontFamily

/**
 * Feuille modale de Recherche Universelle Intelligente (AR / FR / EN)
 * avec tolérance aux diacritiques arabes, filtres par catégorie,
 * et historique local persistant (séparé des Favoris).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeUniversalSearchSheet(
    langCode: String,
    recentSearches: List<RecentSearchEntity>,
    onRecordSearch: (query: String, resultCount: Int) -> Unit,
    onDeleteRecent: (normalized: String) -> Unit,
    onClearRecent: () -> Unit,
    onOpenQuranSurah: (surah: Int, ayah: Int) -> Unit,
    onNavigateRoute: (String) -> Unit,
    onAskAi: (String) -> Unit = {},
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf<SearchResultType?>(null) }
    val rawResults = remember(query) { UniversalLibrarySearch.search(query, limit = 50) }
    val filtered = remember(rawResults, activeFilter) {
        if (activeFilter == null) rawResults else rawResults.filter { it.type == activeFilter }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = if (langCode == "ar") "البحث الشامل" else "Recherche universelle",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Coran · Prophètes · Compagnons · Histoire · Livres · Hadiths · Adhkar · Radios · Podcasts · Parcours",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("ابحث بالعربية أو Français / English...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Effacer")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("home_universal_search_input")
                )
            }
            Spacer(Modifier.height(8.dp))
            if (rawResults.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    FilterChip(
                        selected = activeFilter == null,
                        onClick = { activeFilter = null },
                        label = { Text("Tout (${rawResults.size})") }
                    )
                    SearchResultType.entries.forEach { t ->
                        val count = rawResults.count { it.type == t }
                        if (count > 0) {
                            FilterChip(
                                selected = activeFilter == t,
                                onClick = { activeFilter = if (activeFilter == t) null else t },
                                label = { Text("${if (langCode == "ar") t.labelAr else t.labelFr} ($count)") }
                            )
                        }
                    }
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 200.dp, max = 420.dp)
            ) {
                if (query.trim().length < 2) {
                    if (recentSearches.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Recherches récentes", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                TextButton(onClick = onClearRecent, modifier = Modifier.testTag("clear_recent_searches_btn")) {
                                    Text("Tout effacer")
                                }
                            }
                        }
                        items(recentSearches, key = { it.normalizedQuery }) { item ->
                            Surface(
                                modifier = Modifier.fillMaxWidth().clickable { query = item.displayQuery },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                                    Column(modifier = Modifier.weight(1f).padding(horizontal = 10.dp)) {
                                        Text(item.displayQuery, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                        Text("${item.resultCount} résultat(s)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { onDeleteRecent(item.normalizedQuery) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Supprimer", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    } else {
                        item {
                            Text(
                                "Tapez au moins 2 caractères (ex : « الصبر », « ابراهيم », « Bilal », « Badr », « Qarawiyyin », « Al-Fatiha »). La recherche arabe ignore automatiquement les diacritiques (tashkeel).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    if (filtered.isEmpty()) {
                        item {
                            Text("Aucun résultat local pour « $query ».", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    item {
                        OutlinedButton(
                            onClick = {
                                val trimmed = query.trim()
                                onRecordSearch(trimmed, rawResults.size)
                                onDismiss()
                                onAskAi(trimmed)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("universal_search_ask_ai_btn")
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Interroger l'Assistant IA sur « ${query.trim()} »")
                        }
                    }
                    items(filtered, key = { it.id }) { res ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable {
                                onRecordSearch(query, rawResults.size)
                                onDismiss()
                                when {
                                    res.quranSurahRef != null -> onOpenQuranSurah(res.quranSurahRef, 1)
                                    res.type == SearchResultType.PROPHET ||
                                        res.type == SearchResultType.COMPANION ||
                                        res.type == SearchResultType.HISTORY ||
                                        res.type == SearchResultType.BATTLE_EVENT -> onNavigateRoute("encyclopedia")
                                    res.type == SearchResultType.LIBRARY_BOOK -> onNavigateRoute("library")
                                    res.type == SearchResultType.DIVINE_NAME -> onNavigateRoute("asma")
                                    res.type == SearchResultType.ADHKAR -> onNavigateRoute("adhkar")
                                    res.type == SearchResultType.HADITH -> onNavigateRoute("library")
                                    res.type == SearchResultType.RADIO -> onNavigateRoute("radio")
                                    res.type == SearchResultType.PODCAST -> onNavigateRoute("podcasts")
                                    res.type == SearchResultType.LEARNING_PATH -> onNavigateRoute("learning")
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                ProvenancePill(text = if (langCode == "ar") res.type.labelAr else res.type.labelFr)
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
        }
    }
}

/**
 * Feuille de personnalisation du tableau de bord « Ma journée ».
 * Permet de choisir une présentation (Minimaliste / Complète / Personnalisée),
 * d'afficher/masquer chaque carte, de les réorganiser (▲/▼) et de réinitialiser.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CustomizeHomeSheet(
    settings: UserSettings,
    onSelectPreset: (com.example.domain.HomeLayoutPreset) -> Unit = {},
    onMoveCard: (key: String, direction: Int) -> Unit = { _, _ -> },
    onToggleCard: (key: String, visible: Boolean) -> Unit,
    onResetDefaults: () -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = settings.language.code
    val order = remember(settings.homeCardOrderCsv) {
        com.example.domain.HomeDashboardModel.resolveOrder(settings.homeCardOrderCsv)
    }
    val visibleMap = mapOf(
        "prayers" to settings.homeShowPrayers,
        "continue" to settings.homeShowContinue,
        "hifz" to settings.homeShowHifz,
        "faqih" to settings.homeShowFaqih,
        "podcast" to settings.homeShowPodcast,
        "reciter" to settings.homeShowReciter,
        "tools" to settings.homeShowTools,
        "events" to settings.homeShowEvents,
        "discovery" to settings.homeShowDiscovery,
        "hadith" to settings.homeShowHadith,
        "dua" to settings.homeShowDua,
    )

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                if (lang == "ar") "تخصيص « يومي »" else "Personnaliser « Ma journée »",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                com.example.domain.HomeLayoutPreset.entries.forEach { preset ->
                    FilterChip(
                        selected = settings.homeLayoutPreset == preset.key,
                        onClick = { onSelectPreset(preset) },
                        label = {
                            Text(
                                when (lang) {
                                    "ar" -> preset.labelAr
                                    "en" -> preset.labelEn
                                    else -> preset.labelFr
                                }
                            )
                        },
                        modifier = Modifier.testTag("home_preset_${preset.key}")
                    )
                }
            }
            Text(
                "Affichez, masquez ou réorganisez les cartes (▲/▼). Préférences enregistrées localement.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(order.size, key = { order[it] }) { idx ->
                    val key = order[idx]
                    val label = com.example.domain.HomeDashboardModel.labelForCard(key, lang)
                    val checked = visibleMap[key] ?: true
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            IconButton(
                                onClick = { onMoveCard(key, -1) },
                                enabled = idx > 0
                            ) {
                                Icon(Icons.Filled.ArrowUpward, contentDescription = "Monter", modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = { onMoveCard(key, 1) },
                                enabled = idx < order.lastIndex
                            ) {
                                Icon(Icons.Filled.ArrowDownward, contentDescription = "Descendre", modifier = Modifier.size(18.dp))
                            }
                            Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        }
                        Switch(
                            checked = checked,
                            onCheckedChange = { onToggleCard(key, it) },
                            modifier = Modifier.testTag("customize_home_switch_$key")
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            OutlinedButton(
                onClick = onResetDefaults,
                modifier = Modifier.fillMaxWidth().testTag("customize_home_reset_btn"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Réinitialiser la présentation par défaut")
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
