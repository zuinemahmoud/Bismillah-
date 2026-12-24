package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.catalog.HadithCatalog
import com.example.data.catalog.IslamicCatalog
import com.example.data.local.HadithEntryEntity
import com.example.data.preferences.UserSettings
import com.example.ui.RafiqViewModel
import com.example.ui.components.ProvenancePill
import kotlinx.coroutines.launch

/**
 * Paginated SQL browser for FULL downloaded Hadith collections (4 GB RAM safe: 25 entries/page).
 * Clearly separates COMPLETE offline collections vs SAMPLE_ONLY collections.
 */
@Composable
fun HadithBrowserContent(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    onOpenDownloads: () -> Unit,
    onExplainWithAi: (label: String, excerpt: String, question: String) -> Unit = { _, _, _ -> },
) {
    val metaList by viewModel.hadithMeta.collectAsStateWithLifecycle()
    val metaById = remember(metaList) { metaList.associateBy { it.collectionId } }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedColId by remember { mutableStateOf("bukhari") }
    var displayLang by remember { mutableStateOf("ar") }
    var page by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var gradingFilter by remember { mutableStateOf("all") } // all, fav, sahih, hasan
    var entries by remember { mutableStateOf<List<HadithEntryEntity>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }

    val selectedCol = HadithCatalog.byId(selectedColId) ?: HadithCatalog.allCollections.first()
    val colMeta = metaById[selectedColId]
    val isDownloaded = colMeta?.isComplete == true

    LaunchedEffect(selectedColId, displayLang, page, isDownloaded, searchQuery) {
        if (!isDownloaded) {
            entries = emptyList()
            return@LaunchedEffect
        }
        val activeLang = when {
            colMeta.downloadedLanguages.contains(displayLang) -> displayLang
            else -> "ar"
        }
        entries = if (searchQuery.isBlank()) {
            isSearching = false
            viewModel.loadHadithPage(selectedColId, activeLang, page, pageSize = 25)
        } else {
            isSearching = true
            viewModel.searchHadithCollection(selectedColId, activeLang, searchQuery)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(HadithCatalog.allCollections, key = { it.id }) { col ->
                val done = metaById[col.id]?.isComplete == true
                FilterChip(
                    selected = selectedColId == col.id,
                    onClick = {
                        selectedColId = col.id
                        page = 0
                        searchQuery = ""
                    },
                    label = {
                        val badge = when {
                            done -> " ✓"
                            col.availability == "SAMPLE_ONLY" -> " (échant.)"
                            else -> ""
                        }
                        Text("${col.titleLatin}$badge")
                    }
                )
            }
        }

        // Collection honest provenance card
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${selectedCol.titleLatin} · ${selectedCol.titleAr}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(selectedCol.authorLatin, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    ProvenancePill(
                        text = when {
                            isDownloaded -> "Hors ligne (${colMeta.totalArabicCount})"
                            selectedCol.availability == "FULL_DOWNLOADABLE" -> "À télécharger"
                            else -> "Échantillon seul"
                        }
                    )
                }
                Text(selectedCol.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (!isDownloaded && selectedCol.availability == "FULL_DOWNLOADABLE") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.enqueueHadithCollectionDownload(selectedCol.id, settings.hadithIncludeTranslations) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Télécharger (${selectedCol.approxTotalHadiths})")
                        }
                        OutlinedButton(onClick = onOpenDownloads, shape = RoundedCornerShape(12.dp)) {
                            Text("Centre global")
                        }
                    }
                }
            }
        }

        if (isDownloaded) {
            val availLangs = colMeta.downloadedLanguages.split(',').filter { it.isNotBlank() }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                availLangs.forEach { l ->
                    FilterChip(
                        selected = displayLang == l,
                        onClick = { displayLang = l; page = 0 },
                        label = { Text(l.uppercase()) }
                    )
                }
            }
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it; page = 0 },
                label = { Text("Rechercher (mot, chapitre ou n°)") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val gOptions = listOf("all" to "Tous", "fav" to "Favoris (${settings.favoriteHadithIds.size})", "sahih" to "Sahih", "hasan" to "Hasan")
                items(gOptions) { (key, label) ->
                    FilterChip(
                        selected = gradingFilter == key,
                        onClick = { gradingFilter = key },
                        label = { Text(label) }
                    )
                }
            }

            val visibleEntries = entries.filter { h ->
                val favKey = "${selectedColId}_${h.hadithNumber}"
                when (gradingFilter) {
                    "fav" -> favKey in settings.favoriteHadithIds
                    "sahih" -> h.grading.contains("sahih", ignoreCase = true) || h.grading.contains("صحيح")
                    "hasan" -> h.grading.contains("hasan", ignoreCase = true) || h.grading.contains("حسن")
                    else -> true
                }
            }

            visibleEntries.forEach { h ->
                val isRtl = h.language == "ar"
                val favKey = "${selectedColId}_${h.hadithNumber}"
                val isFav = favKey in settings.favoriteHadithIds
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("#${h.hadithNumber}" + (if (h.bookName.isNotBlank()) " · ${h.bookName}" else ""), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            if (h.grading.isNotBlank()) ProvenancePill(text = h.grading)
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                            Text(
                                text = h.text,
                                fontFamily = if (isRtl) settings.arabicFont.toFontFamily() else null,
                                fontSize = if (isRtl) 20.sp else 15.sp,
                                lineHeight = if (isRtl) 34.sp else 22.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Text("${selectedCol.titleLatin} · ${h.source}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onExplainWithAi(
                                        "${selectedCol.titleLatin} #${h.hadithNumber}",
                                        h.text.take(650),
                                        "Explique les enseignements généraux de ce hadith selon les commentaires reconnus sans inventer de chaîne de transmission."
                                    )
                                },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Expliquer (IA)")
                            }
                            Row {
                                IconButton(onClick = { viewModel.toggleFavoriteHadith(favKey) }) {
                                    Icon(
                                        if (isFav) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                        contentDescription = "Favori",
                                        tint = if (isFav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = {
                                    val payload = "${h.text}\n— ${selectedCol.titleLatin} #${h.hadithNumber} (${h.grading.ifBlank { h.source }})"
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Hadith", payload))
                                    viewModel.showMessage("Hadith et référence copiés.")
                                }) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copier")
                                }
                                IconButton(onClick = {
                                    val payload = "${h.text}\n— ${selectedCol.titleLatin} #${h.hadithNumber} (${h.grading.ifBlank { h.source }})"
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, payload)
                                    }
                                    context.startActivity(Intent.createChooser(send, "Partager ce hadith"))
                                }) {
                                    Icon(Icons.Filled.Share, contentDescription = "Partager")
                                }
                            }
                        }
                    }
                }
            }

            if (!isSearching) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = { if (page > 0) page-- }, enabled = page > 0) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                        Text("Préc.")
                    }
                    Text("Page ${page + 1}", style = MaterialTheme.typography.labelLarge)
                    OutlinedButton(onClick = { page++ }, enabled = entries.size == 25) {
                        Text("Suiv.")
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    }
                }
            }
        } else {
            // Honest display of bundled illustrative samples for this collection (clearly labeled!)
            val samples = IslamicCatalog.hadiths.filter { it.collection.equals(selectedCol.titleLatin, ignoreCase = true) }
            if (samples.isNotEmpty()) {
                Text("Échantillon illustratif intégré (${samples.size} hadith(s) — non exhaustif)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                samples.forEach { h ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(h.reference, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                ProvenancePill(text = h.grading)
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(h.arabic, fontFamily = settings.arabicFont.toFontFamily(), fontSize = 20.sp, lineHeight = 32.sp, modifier = Modifier.fillMaxWidth())
                            }
                            Text(h.fr, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            // Keep unused scope referenced cleanly via quick refresh if needed
            scope.let { }
        }
    }
}
