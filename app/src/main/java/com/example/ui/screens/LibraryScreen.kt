package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.IslamicCatalog
import com.example.data.catalog.LibraryCatalog
import com.example.data.local.LibraryBookEntity
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.ui.components.ArabicQuranText
import com.example.ui.components.ProvenancePill
import com.example.ui.components.formatBytes

@Composable
fun LibraryScreen(
    settings: UserSettings,
    books: List<LibraryBookEntity> = emptyList(),
    libraryBytesUsed: Long = 0L,
    onOpenBook: (String) -> Unit = {},
    onToggleBookFavorite: (String, Boolean) -> Unit = { _, _ -> },
    onImportLocalBook: (Uri) -> Unit = {},
) {
    val s = LocalStrings.current
    val context = LocalContext.current
    var tabIndex by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("all") }
    var selectedSource by remember { mutableStateOf("all") }

    // Zero-permission Android Storage Access Framework document picker (Google Play compliant)
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) onImportLocalBook(uri)
    }

    val tabs = listOf(
        when (settings.language) {
            AppLanguage.AR -> "المكتبة"
            AppLanguage.EN -> "Books"
            AppLanguage.FR -> "Livres"
        },
        when (settings.language) {
            AppLanguage.AR -> "المصادر والحقوق"
            AppLanguage.EN -> "Sources"
            AppLanguage.FR -> "Sources"
        },
        s.hadith,
        s.adhkar,
        s.tafsir,
        "Sciences"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(s.libraryTitle, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "${books.size} ouvrages · ${formatBytes(libraryBytesUsed)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = {
                        importLauncher.launch(
                            arrayOf(
                                "text/plain",
                                "text/html",
                                "application/json",
                                "application/xml",
                                "text/xml",
                                "application/epub+zip",
                                "application/pdf",
                                "*/*"
                            )
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("import_book_btn")
                ) {
                    Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        when (settings.language) {
                            AppLanguage.AR -> "استيراد"
                            AppLanguage.EN -> "Import"
                            AppLanguage.FR -> "Importer"
                        }
                    )
                }
            }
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

        ScrollableTabRow(selectedTabIndex = tabIndex, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = tabIndex == idx,
                    onClick = {
                        tabIndex = idx
                        selectedCategory = "all"
                    },
                    text = { Text(label, maxLines = 1) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (tabIndex) {
                // ===== TAB 0: Universal Islamic Library Books (Shamela, OpenITI, Archive, Wikisource, Local) =====
                0 -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        ) {
                            Text(
                                text = "Bibliothèque universelle : Al-Maktaba Al-Shamela (liens officiels & import légal), OpenITI (mARkdown), Internet Archive, Wikisource et import local (TXT, EPUB, PDF, HTML, JSON, XML). Les éditions modernes protégées ne sont jamais redistribuées sans droit.",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedCategory == "all",
                                    onClick = { selectedCategory = "all" },
                                    label = { Text("Toutes (${LibraryCatalog.categories.size})") }
                                )
                            }
                            items(LibraryCatalog.categories, key = { it.id }) { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat.id,
                                    onClick = { selectedCategory = cat.id },
                                    label = { Text(cat.label(settings.language)) }
                                )
                            }
                        }
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val srcFilters = listOf(
                                "all" to "Toutes sources",
                                "shamela" to "Al-Shamela",
                                "openiti" to "OpenITI",
                                "rafiq_core" to "Hors ligne",
                                "local" to "Importés",
                                "archive" to "Archive",
                                "wikisource" to "Wikisource",
                                "quranic_corpus" to "Quranic Corpus"
                            )
                            items(srcFilters) { (id, label) ->
                                FilterChip(
                                    selected = selectedSource == id,
                                    onClick = { selectedSource = id },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                    val q = search.trim().lowercase()
                    val filteredBooks = books.filter { b ->
                        val catOk = selectedCategory == "all" || b.category == selectedCategory
                        val srcOk = selectedSource == "all" || b.sourceId == selectedSource
                        val qOk = q.isBlank() ||
                            b.titleAr.contains(search.trim()) ||
                            b.titleLatin.lowercase().contains(q) ||
                            b.authorAr.contains(search.trim()) ||
                            b.authorLatin.lowercase().contains(q) ||
                            b.sourceName.lowercase().contains(q)
                        catOk && srcOk && qOk
                    }
                    if (filteredBooks.isEmpty()) {
                        item {
                            Text(
                                "Aucun ouvrage ne correspond à ce filtre. Essayez d'importer un livre local (TXT, EPUB, PDF, OpenITI, HTML, JSON, XML).",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        items(filteredBooks, key = { it.id }) { b ->
                            LibraryBookCard(
                                book = b,
                                onOpen = { onOpenBook(b.id) },
                                onToggleFavorite = { onToggleBookFavorite(b.id, !b.isFavorite) },
                                onOpenOfficialUrl = { url ->
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }
                                }
                            )
                        }
                    }
                }

                // ===== TAB 1: Sources & Licensing Audit Registry =====
                1 -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                        ) {
                            Text(
                                "Registre juridique et technique des bibliothèques étudiées. La gratuité en ligne ne signifie pas libre redistribution.",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    items(LibraryCatalog.sources, key = { it.id }) { src ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(src.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                                    IconButton(onClick = {
                                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(src.officialUrl))) }
                                    }) {
                                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Ouvrir le site officiel")
                                    }
                                }
                                Text("Contenu : ${src.contentType}", style = MaterialTheme.typography.bodySmall)
                                Text("Langues : ${src.languages} · Formats : ${src.formats}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Accès : ${src.accessMethod}", style = MaterialTheme.typography.labelSmall)
                                Text("Licence : ${src.license}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.secondary)
                                Text("Redistribution : ${src.allowRedistribution}", style = MaterialTheme.typography.labelSmall)
                                Text("Intégration Rafiq : ${src.integrationMethod}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                // ===== TAB 2: Hadith =====
                2 -> {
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

                // ===== TAB 3: Adhkar =====
                3 -> {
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

                // ===== TAB 4: Tafsir Editions =====
                4 -> {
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

                // ===== TAB 5: Sciences =====
                5 -> {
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

@Composable
private fun LibraryBookCard(
    book: LibraryBookEntity,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenOfficialUrl: (String) -> Unit,
) {
    val offlineReady = book.isDownloaded || book.accessType == "OFFLINE_BUNDLED" || book.accessType == "LOCAL_IMPORT"
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen() }
            .testTag("library_book_${book.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = if (offlineReady) Icons.Filled.CloudDone else Icons.Filled.Public,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (offlineReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = book.sourceName,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (offlineReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                ProvenancePill(text = book.format)
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        if (book.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Favori",
                        tint = if (book.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(book.titleAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(book.titleLatin, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            Text("${book.authorAr} · ${book.authorLatin}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (book.description.isNotBlank()) {
                Text(book.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Text("Licence : ${book.license}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onOpen, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                    Text(if (offlineReady) "Lire hors ligne" else "Fiche & droits", maxLines = 1)
                }
                if (book.officialUrl.isNotBlank()) {
                    OutlinedButton(onClick = { onOpenOfficialUrl(book.officialUrl) }, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Officiel")
                    }
                }
            }
        }
    }
}
