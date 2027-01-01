package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.core.graphics.createBitmap
import androidx.core.net.toUri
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.runtime.mutableLongStateOf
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
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.ui.RafiqViewModel
import com.example.ui.components.ProvenancePill
import com.example.ui.components.formatLocalizedDigits
import com.example.ui.theme.LocalReadingVisuals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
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
    var sessionStartMs by remember(bookId) { mutableLongStateOf(System.currentTimeMillis()) }

    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val bookmarks by viewModel.observeLibraryBookmarks(bookId).collectAsStateWithLifecycle(emptyList())

    // Debounced async chapter search
    LaunchedEffect(bookId, searchQuery, showSearch) {
        if (!showSearch) return@LaunchedEffect
        delay(180L)
        searchResults = if (searchQuery.isBlank()) emptyList() else viewModel.searchInLibraryBook(bookId, searchQuery)
    }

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
            .background(MaterialTheme.colorScheme.background)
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
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = pickLang(lang, "رجوع", "Retour", "Back", "Atrás"))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = run {
                            val currentBook = book
                            when {
                                currentBook == null -> pickLang(lang, "قراءة", "Lecture", "Reading", "Lectura")
                                lang == AppLanguage.AR -> formatLocalizedDigits(currentBook.titleAr.ifBlank { currentBook.titleLatin }, arabicDigits)
                                else -> formatLocalizedDigits(currentBook.titleLatin.ifBlank { currentBook.titleAr }, arabicDigits)
                            }
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    book?.let {
                        Text(
                            text = formatLocalizedDigits(
                                if (lang == AppLanguage.AR) it.authorAr.ifBlank { it.authorLatin } else it.authorLatin.ifBlank { it.authorAr },
                                arabicDigits
                            ),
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
                            contentDescription = pickLang(lang, "مفضلة", "Favori", "Favorite", "Favorito"),
                            tint = if (b.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (b.format != "PDF" && headers.isNotEmpty()) {
                        IconButton(onClick = { showSearch = true }) {
                            Icon(Icons.Filled.Search, contentDescription = pickLang(lang, "بحث في الكتاب", "Rechercher dans le livre", "Search in book", "Buscar en el libro"))
                        }
                        IconButton(onClick = { showToc = true }) {
                            Icon(Icons.AutoMirrored.Filled.List, contentDescription = pickLang(lang, "الفصول", "Chapitres", "Chapters", "Capítulos"))
                        }
                    }
                    IconButton(onClick = { showBookmarks = true }) {
                        Icon(Icons.Filled.BookmarkAdd, contentDescription = pickLang(lang, "العلامات المرجعية", "Signets", "Bookmarks", "Marcadores"))
                    }
                    IconButton(onClick = { showInfo = true }) {
                        Icon(Icons.Filled.Info, contentDescription = pickLang(lang, "المصدر والترخيص", "Source & licence", "Source & license", "Fuente y licencia"))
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
                Text(
                    pickLang(
                        lang,
                        "لم يُعثر على هذا الكتاب في المكتبة المحلية.",
                        "Ouvrage introuvable dans la bibliothèque locale.",
                        "Book not found in the local library.",
                        "Libro no encontrado en la biblioteca local."
                    )
                )
            }
            b.accessType == "ONLINE_ONLY" && headers.isEmpty() && b.localPath == null -> {
                val srcDisp = if (lang == AppLanguage.AR) {
                    when (b.sourceId) {
                        "shamela" -> "المكتبة الشاملة"
                        "openiti" -> "مدونة التراث الرقمي"
                        "archive" -> "أرشيف الإنترنت"
                        "wikisource" -> "ويكي مصدر"
                        "quranic_corpus" -> "المدونة الصرفية للقرآن"
                        else -> "مصدر موثّق"
                    }
                } else b.sourceName
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProvenancePill(text = srcDisp)
                    Text(formatLocalizedDigits(b.titleAr.ifBlank { b.titleLatin }, arabicDigits), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    if (lang != AppLanguage.AR && b.titleLatin.isNotBlank()) {
                        Text(b.titleLatin, style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        formatLocalizedDigits(
                            if (lang == AppLanguage.AR) b.authorAr.ifBlank { b.authorLatin } else "${b.authorAr} — ${b.authorLatin}",
                            arabicDigits
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (lang != AppLanguage.AR && b.description.isNotBlank()) {
                        Text(b.description, style = MaterialTheme.typography.bodyMedium)
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                pickLang(lang, "الحقوق والترخيص", "Licence & droits", "License & rights", "Licencia y derechos"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                pickLang(
                                    lang,
                                    "نص تراثي في الملك العام، مع مراعاة حقوق التحقيق للطبعات الحديثة.",
                                    b.license,
                                    b.license,
                                    b.license
                                ),
                                style = MaterialTheme.typography.bodySmall
                            )
                            if (lang != AppLanguage.AR && b.rightsNote.isNotBlank()) {
                                Text(b.rightsNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    if (b.officialUrl.isNotBlank()) {
                        Button(
                            onClick = {
                                val parsed = b.officialUrl.toUri()
                                if (parsed.scheme.equals("https", true) || parsed.scheme.equals("http", true)) {
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, parsed)) }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                pickLang(
                                    lang,
                                    "فتح المصدر الرسمي ($srcDisp)",
                                    "Ouvrir la source officielle ($srcDisp)",
                                    "Open official source ($srcDisp)",
                                    "Abrir fuente oficial ($srcDisp)"
                                )
                            )
                        }
                    }
                    Text(
                        pickLang(
                            lang,
                            "تلميح: إذا كانت لديك نسخة مرخصة على جهازك يمكنك استيرادها من شاشة المكتبة لقراءتها دون إنترنت.",
                            "Astuce : si vous disposez déjà d'une copie légale (TXT, OpenITI mARkdown, EPUB, PDF, HTML, JSON ou XML), importez-la depuis l'onglet Bibliothèque pour la lire hors ligne.",
                            "Tip: if you already own a licensed copy (TXT, OpenITI mARkdown, EPUB, PDF, HTML, JSON, or XML), import it from the Library tab for offline reading.",
                            "Consejo: si ya tienes una copia autorizada (TXT, EPUB, PDF, HTML, JSON o XML), impórtala desde la Biblioteca para leer sin conexión."
                        ),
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
                    lang = lang,
                    arabicDigits = arabicDigits,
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
                            val chapNumTxt = formatLocalizedDigits((chapter.chapterIndex + 1).toString(), arabicDigits)
                            val curTxt = formatLocalizedDigits((currentChapterIndex + 1).toString(), arabicDigits)
                            val totalTxt = formatLocalizedDigits(headers.size.toString(), arabicDigits)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val rawLabel = if (lang == AppLanguage.AR) {
                                    "الفصل $chapNumTxt"
                                } else {
                                    chapter.pageLabel.ifBlank { "Ch. $chapNumTxt" }
                                }
                                ProvenancePill(text = formatLocalizedDigits(rawLabel, arabicDigits))
                                Text(
                                    "$curTxt / $totalTxt",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = formatLocalizedDigits(chapter.title, arabicDigits),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            val bTitleForActions = if (lang == AppLanguage.AR) b.titleAr.ifBlank { b.titleLatin } else b.titleLatin.ifBlank { b.titleAr }
                            val shareText = "$bTitleForActions\n${chapter.title}\n\n${chapter.content}"
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        onExplainChapterWithAi(
                                            "$bTitleForActions · ${chapter.title}",
                                            chapter.content.take(900),
                                            pickLang(
                                                lang,
                                                "لخّص واشرح النقاط الأساسية في هذا الفصل بأمانة علمية دون اختلاق أي اقتباس.",
                                                "Résume et explique fidèlement les points essentiels de ce chapitre sans inventer de citation.",
                                                "Accurately summarize and explain the key points of this chapter without inventing citations.",
                                                "Resume y explica con fidelidad los puntos clave de este capítulo sin inventar citas."
                                            )
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).testTag("book_explain_ai_btn")
                                ) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        pickLang(lang, "تلخيص ذكي", "Résumer IA", "AI Summary", "Resumir IA"),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        context.getSystemService(ClipboardManager::class.java)
                                            ?.setPrimaryClip(ClipData.newPlainText(chapter.title, shareText))
                                        viewModel.showMessage(
                                            pickLang(lang, "تم نسخ الفصل.", "Chapitre copié.", "Chapter copied.", "Capítulo copiado.")
                                        )
                                    },
                                    modifier = Modifier.testTag("book_copy_chapter_btn")
                                ) {
                                    Icon(
                                        Icons.Filled.ContentCopy,
                                        contentDescription = pickLang(lang, "نسخ", "Copier", "Copy", "Copiar"),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val send = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, bTitleForActions)
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        runCatching {
                                            context.startActivity(Intent.createChooser(send, bTitleForActions))
                                        }
                                    },
                                    modifier = Modifier.testTag("book_share_chapter_btn")
                                ) {
                                    Icon(
                                        Icons.Filled.Share,
                                        contentDescription = pickLang(lang, "مشاركة", "Partager", "Share", "Compartir"),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    pickLang(lang, "حجم الخط:", "Police :", "Font size:", "Tamaño:"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                TextButton(
                                    onClick = { viewModel.setArabicFontSize((settings.arabicFontSizeSp - 2f).coerceAtLeast(18f)) },
                                    modifier = Modifier.testTag("book_font_dec_btn")
                                ) {
                                    Text(if (lang == AppLanguage.AR) "أ-" else "A-", fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    formatLocalizedDigits(settings.arabicFontSizeSp.toInt().toString(), arabicDigits),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                TextButton(
                                    onClick = { viewModel.setArabicFontSize((settings.arabicFontSizeSp + 2f).coerceAtMost(44f)) },
                                    modifier = Modifier.testTag("book_font_inc_btn")
                                ) {
                                    Text(if (lang == AppLanguage.AR) "أ+" else "A+", fontWeight = FontWeight.Bold)
                                }
                            }
                            CompositionLocalProvider(
                                LocalLayoutDirection provides if (isArabicContent) LayoutDirection.Rtl else LayoutDirection.Ltr
                            ) {
                                Text(
                                    text = formatLocalizedDigits(chapter.content, arabicDigits),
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
                            Text(pickLang(lang, "لا توجد فصول متاحة.", "Aucun chapitre disponible.", "No chapter available.", "No hay capítulos disponibles."))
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
                                Text(pickLang(lang, "السابق", "Précédent", "Previous", "Anterior"))
                            }
                            TextButton(onClick = {
                                val ch = currentChapter
                                val chNum = formatLocalizedDigits((currentChapterIndex + 1).toString(), arabicDigits)
                                viewModel.addLibraryBookmark(
                                    bookId = b.id,
                                    chapterIndex = currentChapterIndex,
                                    pageIndex = currentChapterIndex,
                                    label = ch?.title ?: pickLang(lang, "الفصل $chNum", "Chapitre $chNum", "Chapter $chNum", "Capítulo $chNum"),
                                    excerpt = ch?.content?.take(120).orEmpty()
                                )
                                viewModel.showMessage(pickLang(lang, "تمت إضافة العلامة.", "Signet ajouté.", "Bookmark added.", "Marcador añadido."))
                            }) {
                                Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(pickLang(lang, "علامة", "Marquer", "Bookmark", "Marcar"))
                            }
                            Button(
                                onClick = { if (currentChapterIndex < headers.lastIndex) currentChapterIndex++ },
                                enabled = currentChapterIndex < headers.lastIndex,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(pickLang(lang, "التالي", "Suivant", "Next", "Siguiente"))
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showToc) {
        val countStr = formatLocalizedDigits(headers.size.toString(), arabicDigits)
        ModalBottomSheet(onDismissRequest = { showToc = false }) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(
                    pickLang(lang, "الفصول ($countStr)", "Chapitres ($countStr)", "Chapters ($countStr)", "Capítulos ($countStr)"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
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
                                Text(formatLocalizedDigits(h.title, arabicDigits), modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (h.pageLabel.isNotBlank() && lang != AppLanguage.AR) {
                                    Text(formatLocalizedDigits(h.pageLabel, arabicDigits), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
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
                Text(
                    pickLang(lang, "البحث داخل الكتاب", "Recherche dans l'ouvrage", "Search inside book", "Buscar en el libro"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth().testTag("book_search_input"),
                    placeholder = { Text(pickLang(lang, "كلمة أو عبارة...", "Mot ou expression...", "Word or phrase...", "Palabra o frase...")) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.testTag("book_search_clear_btn")
                            ) {
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = pickLang(lang, "مسح", "Effacer", "Clear", "Limpiar")
                                )
                            }
                        }
                    },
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
                                Text(formatLocalizedDigits(hit.title, arabicDigits), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(formatLocalizedDigits(hit.content.take(160), arabicDigits), style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBookmarks) {
        val bmCount = formatLocalizedDigits(bookmarks.size.toString(), arabicDigits)
        ModalBottomSheet(onDismissRequest = { showBookmarks = false }) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    pickLang(lang, "العلامات ($bmCount)", "Signets ($bmCount)", "Bookmarks ($bmCount)", "Marcadores ($bmCount)"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (bookmarks.isEmpty()) {
                    Text(
                        pickLang(lang, "لا توجد علامات مسجلة لهذا الكتاب.", "Aucun signet enregistré pour cet ouvrage.", "No bookmarks saved for this book.", "No hay marcadores guardados para este libro."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
                                        Text(formatLocalizedDigits(bm.label, arabicDigits), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        if (bm.excerpt.isNotBlank()) {
                                            Text(formatLocalizedDigits(bm.excerpt, arabicDigits), style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    IconButton(onClick = { viewModel.deleteLibraryBookmark(bm.id) }) {
                                        Icon(Icons.Filled.BookmarkRemove, contentDescription = pickLang(lang, "حذف العلامة", "Supprimer signet", "Delete bookmark", "Eliminar marcador"))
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

    val infoBook = book
    if (showInfo && infoBook != null) {
        val info = infoBook
        val titleDisp = if (lang == AppLanguage.AR) info.titleAr.ifBlank { info.titleLatin } else info.titleLatin.ifBlank { info.titleAr }
        val authorDisp = if (lang == AppLanguage.AR) info.authorAr.ifBlank { info.authorLatin } else "${info.authorAr} (${info.authorLatin})"
        val srcDisp = if (lang == AppLanguage.AR) "مكتبة بسم الله المحلية" else info.sourceName
        AlertDialog(
            onDismissRequest = { showInfo = false },
            title = { Text(formatLocalizedDigits(titleDisp, arabicDigits)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(pickLang(lang, "المؤلف: $authorDisp", "Auteur : $authorDisp", "Author: $authorDisp", "Autor: $authorDisp"), style = MaterialTheme.typography.bodySmall)
                    Text(pickLang(lang, "المصدر: $srcDisp", "Source : $srcDisp", "Source: $srcDisp", "Fuente: $srcDisp"), style = MaterialTheme.typography.bodySmall)
                    if (info.edition.isNotBlank() && lang != AppLanguage.AR) {
                        Text(pickLang(lang, "", "Édition : ${info.edition}", "Edition: ${info.edition}", "Edición: ${info.edition}"), style = MaterialTheme.typography.bodySmall)
                    }
                    if (lang != AppLanguage.AR) {
                        Text(
                            pickLang(lang, "", "Format : ${info.format} · Accès : ${info.accessType}", "Format: ${info.format} · Access: ${info.accessType}", "Formato: ${info.format} · Acceso: ${info.accessType}"),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(pickLang(lang, "", "Licence : ${info.license}", "License: ${info.license}", "Licencia: ${info.license}"), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        if (info.rightsNote.isNotBlank()) Text(info.rightsNote, style = MaterialTheme.typography.bodySmall)
                        if (info.sha256 != null) Text("SHA-256 : ${info.sha256.take(18)}…", style = MaterialTheme.typography.labelSmall)
                    }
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
                            Text(pickLang(lang, "حذف هذا الملف المحلي", "Supprimer ce fichier local", "Delete this local file", "Eliminar este archivo local"), color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showInfo = false }) { Text(pickLang(lang, "إغلاق", "Fermer", "Close", "Cerrar")) }
            }
        )
    }

    val deleteBook = book
    if (showDeleteConfirm && deleteBook != null) {
        val delTitle = if (lang == AppLanguage.AR) deleteBook.titleAr.ifBlank { deleteBook.titleLatin } else deleteBook.titleLatin.ifBlank { deleteBook.titleAr }
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(pickLang(lang, "حذف الكتاب؟", "Supprimer l'ouvrage ?", "Delete book?", "¿Eliminar el libro?")) },
            text = {
                Text(
                    pickLang(
                        lang,
                        "سيتم حذف الملف المحلي والعلامات المرتبطة بـ «$delTitle» من هذا الجهاز.",
                        "Le fichier local et les signets associés à « $delTitle » seront supprimés de cet appareil.",
                        "The local file and bookmarks linked to \"$delTitle\" will be deleted from this device.",
                        "Se eliminarán de este dispositivo el archivo local y los marcadores de «$delTitle»."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteLibraryBook(deleteBook)
                    showDeleteConfirm = false
                    onBack()
                }) { Text(pickLang(lang, "حذف", "Supprimer", "Delete", "Eliminar"), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text(pickLang(lang, "إلغاء", "Annuler", "Cancel", "Cancelar")) }
            }
        )
    }
}

@Composable
private fun PdfPageReader(
    filePath: String,
    pageIndex: Int,
    totalPages: Int,
    lang: AppLanguage,
    arabicDigits: Boolean,
    onPageChange: (Int) -> Unit,
) {
    var bitmap by remember(filePath, pageIndex) { mutableStateOf<Bitmap?>(null) }
    var errorMsg by remember(filePath, pageIndex) { mutableStateOf<String?>(null) }

    LaunchedEffect(filePath, pageIndex) {
        errorMsg = null
        val rendered = withContext(Dispatchers.IO) {
            runCatching {
                val file = File(filePath)
                if (!file.exists()) error(pickLang(lang, "تعذر العثور على الملف على الجهاز.", "Fichier PDF introuvable sur l'appareil.", "PDF file not found on device.", "Archivo PDF no encontrado en el dispositivo."))
                ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                    PdfRenderer(pfd).use { renderer ->
                        val safeIdx = pageIndex.coerceIn(0, (renderer.pageCount - 1).coerceAtLeast(0))
                        renderer.openPage(safeIdx).use { page ->
                            val targetW = 1080
                            val targetH = ((page.height.toFloat() / page.width.coerceAtLeast(1)) * targetW).toInt().coerceIn(200, 2200)
                            val bmp = createBitmap(targetW, targetH)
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
            errorMsg = pickLang(lang, "تعذر عرض صفحة المستند.", "Erreur d'affichage PDF.", "Error rendering PDF page.", "Error al mostrar la página PDF.")
        }
    }

    DisposableEffect(filePath) {
        onDispose {
            bitmap?.recycle()
            bitmap = null
        }
    }

    val pCur = formatLocalizedDigits((pageIndex + 1).toString(), arabicDigits)
    val pTot = formatLocalizedDigits(totalPages.coerceAtLeast(1).toString(), arabicDigits)

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            val bmp = bitmap
            val err = errorMsg
            when {
                err != null -> Text(err, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
                bmp == null -> CircularProgressIndicator()
                else -> Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = pickLang(lang, "صفحة $pCur", "Page PDF $pCur", "PDF Page $pCur", "Página PDF $pCur"),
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
                    Text(pickLang(lang, "السابقة", "Page préc.", "Prev page", "Pág. ant."))
                }
                Text(
                    pickLang(lang, "صفحة $pCur / $pTot", "Page $pCur / $pTot", "Page $pCur / $pTot", "Pág. $pCur / $pTot"),
                    style = MaterialTheme.typography.labelLarge
                )
                Button(
                    onClick = { if (pageIndex < totalPages - 1) onPageChange(pageIndex + 1) },
                    enabled = pageIndex < totalPages - 1,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(pickLang(lang, "التالية", "Suivante", "Next page", "Siguiente"))
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                }
            }
        }
    }
}
