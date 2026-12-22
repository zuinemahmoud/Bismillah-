package com.example.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.BookmarkRemove
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.ChapterHeader
import com.example.data.local.LibraryBookEntity
import com.example.data.local.LibraryChapterEntity
import com.example.data.preferences.UserSettings
import com.example.ui.RafiqViewModel
import com.example.ui.components.ProvenancePill
import com.example.ui.theme.LocalReadingVisuals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookReaderScreen(
    bookId: String,
    viewModel: RafiqViewModel,
    settings: UserSettings,
    onExplainChapterWithAi: (label: String, excerpt: String, question: String) -> Unit = { _, _, _ -> },
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val readingVisuals = LocalReadingVisuals.current

    var book by remember(bookId) { mutableStateOf<LibraryBookEntity?>(null) }
    var headers by remember(bookId) { mutableStateOf<List<ChapterHeader>>(emptyList()) }
    var currentChapterIndex by remember(bookId) { mutableIntStateOf(0) }
    var currentChapter by remember(bookId) { mutableStateOf<LibraryChapterEntity?>(null) }
    var isLoading by remember(bookId) { mutableStateOf(true) }

    var showToc by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var showInfo by remember { mutableStateOf(false) }
    var showBookmarks by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<LibraryChapterEntity>>(emptyList()) }
    var sessionStartMs by remember(bookId) { mutableStateOf(System.currentTimeMillis()) }

    val bookmarks by viewModel.observeLibraryBookmarks(bookId).collectAsStateWithLifecycle(emptyList())

    // Load book metadata + saved reading position + chapter headers (never loads full book into RAM)
    LaunchedEffect(bookId) {
        isLoading = true
        val loadedBook = viewModel.getLibraryBook(bookId)
        book = loadedBook
        val progress = viewModel.getLibraryProgress(bookId)
        if (loadedBook != null && loadedBook.format != "PDF") {
            val h = viewModel.getLibraryChapterHeaders(bookId)
            headers = h
            val startIdx = (progress?.lastChapterIndex ?: 0).coerceIn(0, (h.size - 1).coerceAtLeast(0))
            currentChapterIndex = startIdx
            currentChapter = if (h.isNotEmpty()) viewModel.getLibraryChapter(bookId, startIdx) else null
        } else if (loadedBook != null && loadedBook.format == "PDF") {
            currentChapterIndex = (progress?.lastPageIndex ?: 0).coerceIn(0, (loadedBook.totalChapters - 1).coerceAtLeast(0))
        }
        sessionStartMs = System.currentTimeMillis()
        isLoading = false
    }

    // Load chapter on demand when switching chapters
    LaunchedEffect(bookId, currentChapterIndex, headers.size) {
        val b = book ?: return@LaunchedEffect
        if (b.format != "PDF" && headers.isNotEmpty()) {
            currentChapter = viewModel.getLibraryChapter(bookId, currentChapterIndex)
            viewModel.saveLibraryProgress(bookId, currentChapterIndex, currentChapterIndex)
        } else if (b.format == "PDF") {
            viewModel.saveLibraryProgress(bookId, 0, currentChapterIndex)
        }
    }

    // Persist reading session duration cleanly when leaving reader
    DisposableEffect(bookId) {
        onDispose {
            val elapsedSec = ((System.currentTimeMillis() - sessionStartMs) / 1000L).coerceIn(0L, 7200L)
            if (elapsedSec >= 3L) {
                viewModel.saveLibraryProgress(bookId, currentChapterIndex, currentChapterIndex, elapsedSec)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (readingVisuals.nightComfortWarmth && readingVisuals.isDark) Color(0xFF1A1610)
                else MaterialTheme.colorScheme.background
            )
    ) {
        // Top reader bar
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("book_reader_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = book?.titleLatin ?: "Lecture",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    book?.let {
                        Text(
                            text = it.authorLatin,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                val b = book
                if (b != null) {
                    IconButton(onClick = {
                        val next = !b.isFavorite
                        book = b.copy(isFavorite = next)
                        viewModel.toggleLibraryFavorite(b.id, next)
                    }) {
                        Icon(
                            if (b.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Favori",
                            tint = if (b.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (b.format != "PDF" && headers.isNotEmpty()) {
                        IconButton(onClick = { showSearch = true }) {
                            Icon(Icons.Filled.Search, contentDescription = "Rechercher dans le livre")
                        }
                        IconButton(onClick = { showToc = true }) {
                            Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Chapitres")
                        }
                    }
                    IconButton(onClick = { showBookmarks = true }) {
                        Icon(Icons.Filled.BookmarkAdd, contentDescription = "Signets")
                    }
                    IconButton(onClick = { showInfo = true }) {
                        Icon(Icons.Filled.Info, contentDescription = "Source & licence")
                    }
                }
            }
        }

        val b = book
        when {
            isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            b == null -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text("Ouvrage introuvable dans la bibliothèque locale.")
            }
            b.accessType == "ONLINE_ONLY" && headers.isEmpty() && b.localPath == null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProvenancePill(text = b.sourceName)
                    Text(b.titleAr, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(b.titleLatin, style = MaterialTheme.typography.titleMedium)
                    Text("${b.authorAr} — ${b.authorLatin}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    Text(b.description, style = MaterialTheme.typography.bodyMedium)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Licence & droits", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text(b.license, style = MaterialTheme.typography.bodySmall)
                            Text(b.rightsNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (b.officialUrl.isNotBlank()) {
                        Button(
                            onClick = {
                                val parsed = Uri.parse(b.officialUrl)
                                if (parsed.scheme.equals("https", true) || parsed.scheme.equals("http", true)) {
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, parsed)) }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Ouvrir la source officielle (${b.sourceName})")
                        }
                    }
                    Text(
                        "Astuce : si vous disposez déjà d'une copie légale (TXT, OpenITI mARkdown, EPUB, PDF, HTML, JSON ou XML), importez-la depuis l'onglet Bibliothèque pour la lire hors ligne.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            b.format == "PDF" && b.localPath != null -> {
                PdfPageReader(
                    filePath = b.localPath,
                    pageIndex = currentChapterIndex,
                    totalPages = b.totalChapters,
                    onPageChange = { currentChapterIndex = it }
                )
            }
            else -> {
                val chapter = currentChapter
                val isArabicContent = remember(chapter?.content) {
                    chapter?.content?.take(300)?.any { it in '\u0600'..'\u06FF' } == true
                }
                Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    if (chapter != null) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProvenancePill(text = chapter.pageLabel.ifBlank { "Ch. ${chapter.chapterIndex + 1}" })
                                Text(
                                    "${currentChapterIndex + 1} / ${headers.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = chapter.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            OutlinedButton(
                                onClick = {
                                    onExplainChapterWithAi(
                                        "${b.titleLatin} · ${chapter.title}",
                                        chapter.content.take(900),
                                        "Résume et explique fidèlement les points essentiels de ce chapitre sans inventer de citation."
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("book_explain_ai_btn")
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Résumer avec l'IA")
                            }
                            CompositionLocalProvider(
                                LocalLayoutDirection provides if (isArabicContent) LayoutDirection.Rtl else LayoutDirection.Ltr
                            ) {
                                Text(
                                    text = chapter.content,
                                    fontFamily = if (isArabicContent) settings.arabicFont.toFontFamily() else null,
                                    fontSize = (settings.arabicFontSizeSp * 0.82f).coerceIn(16f, 34f).sp,
                                    lineHeight = ((settings.arabicFontSizeSp * 0.82f).coerceIn(16f, 34f) * settings.lineHeightMultiplier * 0.88f).sp,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Spacer(Modifier.height(24.dp))
                        }
                    } else {
                        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("Aucun chapitre disponible.")
                        }
                    }

                    // Bottom chapter navigation bar
                    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, tonalElevation = 3.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OutlinedButton(
                                onClick = { if (currentChapterIndex > 0) currentChapterIndex-- },
                                enabled = currentChapterIndex > 0,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                                Text("Précédent")
                            }
                            TextButton(onClick = {
                                val ch = currentChapter
                                viewModel.addLibraryBookmark(
                                    bookId = b.id,
                                    chapterIndex = currentChapterIndex,
                                    pageIndex = currentChapterIndex,
                                    label = ch?.title ?: "Chapitre ${currentChapterIndex + 1}",
                                    excerpt = ch?.content?.take(120).orEmpty()
                                )
                                viewModel.showMessage("Signet ajouté.")
                            }) {
                                Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Marquer")
                            }
                            Button(
                                onClick = { if (currentChapterIndex < headers.lastIndex) currentChapterIndex++ },
                                enabled = currentChapterIndex < headers.lastIndex,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Suivant")
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showToc) {
        ModalBottomSheet(onDismissRequest = { showToc = false }) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text("Chapitres (${headers.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier.height(360.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(headers, key = { it.chapterIndex }) { h ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    currentChapterIndex = h.chapterIndex
                                    showToc = false
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = if (h.chapterIndex == currentChapterIndex) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(h.title, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (h.pageLabel.isNotBlank()) {
                                    Text(h.pageLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showSearch) {
        ModalBottomSheet(onDismissRequest = { showSearch = false }) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Recherche dans l'ouvrage", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { q ->
                        searchQuery = q
                        scope.launch { searchResults = viewModel.searchInLibraryBook(bookId, q) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Mot ou expression (arabe, français...)") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true
                )
                LazyColumn(modifier = Modifier.height(280.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(searchResults, key = { it.chapterIndex }) { hit ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    currentChapterIndex = hit.chapterIndex
                                    showSearch = false
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(hit.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(hit.content.take(160), style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBookmarks) {
        ModalBottomSheet(onDismissRequest = { showBookmarks = false }) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Signets (${bookmarks.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (bookmarks.isEmpty()) {
                    Text("Aucun signet enregistré pour cet ouvrage.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    LazyColumn(modifier = Modifier.height(260.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(bookmarks, key = { it.id }) { bm ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        currentChapterIndex = bm.chapterIndex
                                        showBookmarks = false
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(bm.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        if (bm.excerpt.isNotBlank()) {
                                            Text(bm.excerpt, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    IconButton(onClick = { viewModel.deleteLibraryBookmark(bm.id) }) {
                                        Icon(Icons.Filled.BookmarkRemove, contentDescription = "Supprimer signet")
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showInfo && book != null) {
        val info = book!!
        AlertDialog(
            onDismissRequest = { showInfo = false },
            title = { Text(info.titleLatin) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Auteur : ${info.authorAr} (${info.authorLatin})", style = MaterialTheme.typography.bodySmall)
                    Text("Source : ${info.sourceName}", style = MaterialTheme.typography.bodySmall)
                    if (info.edition.isNotBlank()) Text("Édition : ${info.edition}", style = MaterialTheme.typography.bodySmall)
                    Text("Format : ${info.format} · Accès : ${info.accessType}", style = MaterialTheme.typography.bodySmall)
                    Text("Licence : ${info.license}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    if (info.rightsNote.isNotBlank()) Text(info.rightsNote, style = MaterialTheme.typography.bodySmall)
                    if (info.sha256 != null) Text("SHA-256 : ${info.sha256.take(18)}…", style = MaterialTheme.typography.labelSmall)
                    if (info.accessType == "LOCAL_IMPORT") {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                showInfo = false
                                showDeleteConfirm = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(6.dp))
                            Text("Supprimer ce fichier local", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showInfo = false }) { Text("Fermer") }
            }
        )
    }

    if (showDeleteConfirm && book != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Supprimer l'ouvrage ?") },
            text = { Text("Le fichier local et les signets associés à « ${book!!.titleLatin} » seront supprimés de cet appareil.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteLibraryBook(book!!)
                    showDeleteConfirm = false
                    onBack()
                }) { Text("Supprimer", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Annuler") }
            }
        )
    }
}

@Composable
private fun PdfPageReader(
    filePath: String,
    pageIndex: Int,
    totalPages: Int,
    onPageChange: (Int) -> Unit,
) {
    var bitmap by remember(filePath, pageIndex) { mutableStateOf<Bitmap?>(null) }
    var errorMsg by remember(filePath, pageIndex) { mutableStateOf<String?>(null) }

    LaunchedEffect(filePath, pageIndex) {
        errorMsg = null
        val rendered = withContext(Dispatchers.IO) {
            runCatching {
                val file = File(filePath)
                if (!file.exists()) error("Fichier PDF introuvable sur l'appareil.")
                ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                    PdfRenderer(pfd).use { renderer ->
                        val safeIdx = pageIndex.coerceIn(0, (renderer.pageCount - 1).coerceAtLeast(0))
                        renderer.openPage(safeIdx).use { page ->
                            // Scale width modestly to stay memory-safe on 4 GB RAM devices
                            val targetW = 1080
                            val targetH = ((page.height.toFloat() / page.width.coerceAtLeast(1)) * targetW).toInt().coerceIn(200, 2200)
                            val bmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
                            bmp.eraseColor(android.graphics.Color.WHITE)
                            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            bmp
                        }
                    }
                }
            }
        }
        rendered.onSuccess {
            bitmap?.recycle()
            bitmap = it
        }.onFailure {
            errorMsg = it.localizedMessage ?: "Erreur d'affichage PDF."
        }
    }

    DisposableEffect(filePath) {
        onDispose {
            bitmap?.recycle()
            bitmap = null
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFFEEEEEE)),
            contentAlignment = Alignment.Center
        ) {
            val bmp = bitmap
            when {
                errorMsg != null -> Text(errorMsg!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
                bmp == null -> CircularProgressIndicator()
                else -> Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "Page PDF ${pageIndex + 1}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().padding(8.dp)
                )
            }
        }
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, tonalElevation = 3.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = { if (pageIndex > 0) onPageChange(pageIndex - 1) },
                    enabled = pageIndex > 0,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                    Text("Page préc.")
                }
                Text("Page ${pageIndex + 1} / ${totalPages.coerceAtLeast(1)}", style = MaterialTheme.typography.labelLarge)
                Button(
                    onClick = { if (pageIndex < totalPages - 1) onPageChange(pageIndex + 1) },
                    enabled = pageIndex < totalPages - 1,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Suivante")
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                }
            }
        }
    }
}
