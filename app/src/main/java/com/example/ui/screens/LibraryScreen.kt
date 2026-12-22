package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.IslamicCatalog
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.ui.components.ArabicQuranText
import com.example.ui.components.ProvenancePill

@Composable
fun LibraryScreen(settings: UserSettings) {
    val s = LocalStrings.current
    val context = LocalContext.current
    var tabIndex by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("all") }

    val tabs = listOf(s.hadith, s.adhkar, s.tafsir, "Sciences")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(s.libraryTitle, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(s.searchHint) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )
        }

        TabRow(selectedTabIndex = tabIndex) {
            tabs.forEachIndexed { idx, label ->
                Tab(selected = tabIndex == idx, onClick = { tabIndex = idx }, text = { Text(label, maxLines = 1) })
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (tabIndex) {
                0 -> {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedCategory == "all",
                                    onClick = { selectedCategory = "all" },
                                    label = { Text("Tous (${IslamicCatalog.hadithCollections.size})") }
                                )
                            }
                            items(IslamicCatalog.hadithCollections) { (col, _) ->
                                FilterChip(
                                    selected = selectedCategory == col,
                                    onClick = { selectedCategory = col },
                                    label = { Text(col) }
                                )
                            }
                        }
                    }
                    val list = IslamicCatalog.hadiths.filter { h ->
                        val catOk = selectedCategory == "all" || h.collection == selectedCategory
                        val q = search.trim().lowercase()
                        val qOk = q.isBlank() || h.arabic.contains(search.trim()) || h.fr.lowercase().contains(q) || h.en.lowercase().contains(q) || h.topic.lowercase().contains(q)
                        catOk && qOk
                    }
                    items(list, key = { it.id }) { h ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${h.collection} · ${h.collectionAr}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    ProvenancePill(text = h.grading)
                                }
                                ArabicQuranText(text = h.arabic, fontSizeOverrideSp = 22f)
                                Text(
                                    text = if (settings.language == AppLanguage.EN) h.en else h.fr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${h.reference} · ${h.topic}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                    IconButton(onClick = {
                                        val share = "${h.arabic}\n\n${h.fr}\n— ${h.collection} (${h.reference}, ${h.grading})"
                                        val i = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, share)
                                        }
                                        context.startActivity(Intent.createChooser(i, s.share))
                                    }) {
                                        Icon(Icons.Filled.Share, contentDescription = s.share)
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    val cats = listOf("all" to "Tous", "morning" to "Matin", "evening" to "Soir", "after_prayer" to "Après prière", "sleep" to "Sommeil", "dua" to "Douas", "ruqya" to "Ruqya")
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(cats) { (id, label) ->
                                FilterChip(selected = selectedCategory == id, onClick = { selectedCategory = id }, label = { Text(label) })
                            }
                        }
                    }
                    val list = IslamicCatalog.adhkar.filter {
                        val cOk = selectedCategory == "all" || it.category == selectedCategory
                        val q = search.trim().lowercase()
                        cOk && (q.isBlank() || it.arabic.contains(search.trim()) || it.fr.lowercase().contains(q) || it.en.lowercase().contains(q))
                    }
                    items(list, key = { it.id }) { d ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(d.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    ProvenancePill(text = "${d.repeatCount}×")
                                }
                                ArabicQuranText(text = d.arabic, fontSizeOverrideSp = 21f)
                                Text(d.transliteration, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                                Text(if (settings.language == AppLanguage.EN) d.en else d.fr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(d.source, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                        ) {
                            Text(s.tafsirDisclaimer, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(14.dp))
                        }
                    }
                    items(IslamicCatalog.tafsirEditions, key = { it.id }) { t ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${t.titleAr} · ${t.titleFr}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text("${t.authorAr} — ${t.authorLatin}", style = MaterialTheme.typography.bodyMedium)
                                Text("Source: ${t.source} · Édition: ${t.edition}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Licence: ${t.license} · Vérifié: ${t.verifiedAt}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }

                3 -> {
                    items(IslamicCatalog.libraryArticles, key = { it.id }) { art ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(art.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                Text(
                                    when (settings.language) {
                                        AppLanguage.AR -> art.titleAr
                                        AppLanguage.EN -> art.titleEn
                                        AppLanguage.FR -> art.titleFr
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                ArabicQuranText(text = art.bodyAr, fontSizeOverrideSp = 19f)
                                Text(
                                    if (settings.language == AppLanguage.EN) art.bodyEn else art.bodyFr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text("${art.reference} · ${art.author}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}
