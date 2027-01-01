package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.IslamicCatalog
import com.example.data.catalog.LibraryCatalog
import com.example.data.local.LibraryBookEntity
import com.example.data.local.LibraryProgressEntity
import com.example.data.preferences.UserSettings
import com.example.domain.DailyPrayerTimes
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.i18n.formatLocalizedSize
import com.example.i18n.pickLang
import com.example.ui.RafiqViewModel
import com.example.ui.components.ArabicQuranText
import com.example.ui.components.ProvenancePill
import com.example.ui.components.formatLocalizedDigits

@Composable
fun LibraryScreen(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    books: List<LibraryBookEntity> = emptyList(),
    libraryProgress: List<LibraryProgressEntity> = emptyList(),
    prayerTimes: DailyPrayerTimes? = null,
    libraryBytesUsed: Long = 0L,
    initialTab: Int = 0,
    onOpenBook: (String) -> Unit = {},
    onToggleBookFavorite: (String, Boolean) -> Unit = { _, _ -> },
    onImportLocalBook: (Uri) -> Unit = {},
    onOpenDownloads: () -> Unit = {},
    onOpenPodcasts: () -> Unit = {},
    onOpenAudioHub: () -> Unit = {},
    onNavigateRoute: (String) -> Unit = {},
    onExplainHadithWithAi: (label: String, excerpt: String, question: String) -> Unit = { _, _, _ -> },
) {
    val s = LocalStrings.current
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val context = LocalContext.current
    var tabIndex by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 8)) }
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("all") }
    var selectedSource by remember { mutableStateOf("all") }
    var onlyFavorites by remember { mutableStateOf(false) }
    var onlyOffline by remember { mutableStateOf(false) }
    var hisnCategory by remember { mutableStateOf(com.example.data.catalog.HisnCategory.ALL) }
    var hisnStudentMode by remember(settings.homeMode) { mutableStateOf(settings.homeMode == "student") }
    val hisnRepeatCounts = remember { androidx.compose.runtime.mutableStateMapOf<String, Int>() }
    var hisnActiveSpeakingId by remember { mutableStateOf<String?>(null) }
    var selectedMatn by remember { mutableStateOf<com.example.data.catalog.MatnEntry?>(null) }
    val hisnSpeechManager = rememberHisnSpeechManager(lang)
    val computedPrayers = remember(
        prayerTimes,
        settings.selectedCityId, settings.useCustomLocation, settings.customLat, settings.customLng, settings.customTimeZoneId,
        settings.autoSyncNearestMosque, settings.nearestMosqueActive, settings.nearestMosqueLat, settings.nearestMosqueLng,
        settings.calculationMethodId, settings.asrJuristic, settings.highLatitudeRule, settings.prayerSource, settings.alAdhanCachedJson,
        settings.fajrOffsetMin, settings.dhuhrOffsetMin, settings.asrOffsetMin, settings.maghribOffsetMin, settings.ishaOffsetMin
    ) {
        prayerTimes ?: viewModel.computeTodayPrayers(settings)
    }
    val todayPrayers = computedPrayers
    val latestResumePair = remember(libraryProgress, books) {
        val booksById = books.associateBy { it.id }
        libraryProgress
            .sortedByDescending { it.updatedAt }
            .firstNotNullOfOrNull { p -> booksById[p.bookId]?.let { it to p } }
    }
    val filteredBooks = remember(books, selectedCategory, selectedSource, onlyFavorites, onlyOffline, search) {
        val qRaw = search.trim()
        val q = qRaw.lowercase()
        books.filter { b ->
            val catOk = selectedCategory == "all" || b.category == selectedCategory
            val srcOk = selectedSource == "all" || b.sourceId == selectedSource
            val favOk = !onlyFavorites || b.isFavorite
            val offlineReady = b.isDownloaded || b.accessType == "OFFLINE_BUNDLED" || b.accessType == "LOCAL_IMPORT"
            val offOk = !onlyOffline || offlineReady
            val qOk = q.isBlank() ||
                b.titleAr.contains(qRaw) ||
                b.titleLatin.lowercase().contains(q) ||
                b.authorAr.contains(qRaw) ||
                b.authorLatin.lowercase().contains(q) ||
                b.sourceName.lowercase().contains(q)
            catOk && srcOk && favOk && offOk && qOk
        }
    }

    // Zero-permission Android Storage Access Framework document picker (Google Play compliant)
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) onImportLocalBook(uri)
    }

    val tabs = listOf(
        pickLang(lang, "المكتبة", "Livres", "Books", "Libros"),
        pickLang(lang, "بحث وتحميل", "Rechercher & Télécharger", "Search & Download", "Buscar y descargar"),
        pickLang(lang, "المكتبة الشاملة", "Al-Shamela", "Al-Shamela", "Al-Shamela"),
        s.hadith,
        s.adhkar,
        s.tafsir,
        pickLang(lang, "المصادر", "Sources", "Sources", "Fuentes"),
        pickLang(lang, "علوم إسلامية", "Sciences", "Sciences", "Ciencias"),
        pickLang(lang, "المتون العلمية", "Mutûn", "Mutun", "Mutun"),
    )

    com.example.ui.components.SoberScreenBackdrop(
        darkImageRes = com.example.R.drawable.img_card_hadith_book,
        darkAlpha = 0.22f,
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(s.libraryTitle, style = MaterialTheme.typography.headlineMedium)
                    val booksNum = formatLocalizedDigits(books.size.toString(), arabicDigits)
                    val sizeStr = formatLocalizedSize(libraryBytesUsed, lang, arabicDigits)
                    Text(
                        pickLang(
                            lang,
                            "$booksNum كتاب · $sizeStr",
                            "$booksNum ouvrages · $sizeStr",
                            "$booksNum books · $sizeStr",
                            "$booksNum libros · $sizeStr"
                        ),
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
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("import_book_btn")
                ) {
                    Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(pickLang(lang, "استيراد", "Importer", "Import", "Importar"))
                }
            }
            if (tabIndex != 1 && tabIndex != 2) {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth().testTag("library_search_input"),
                    placeholder = { Text(s.searchHint) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (search.isNotEmpty()) {
                            IconButton(
                                onClick = { search = "" },
                                modifier = Modifier.testTag("library_search_clear_btn")
                            ) {
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = pickLang(lang, "مسح البحث", "Effacer la recherche", "Clear search", "Limpiar búsqueda")
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
            }
        }

        PrimaryScrollableTabRow(selectedTabIndex = tabIndex, edgePadding = 12.dp) {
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

        when (tabIndex) {
            // ===== TAB 1: Direct Online Book Search & Download (Internet Archive) =====
            1 -> OnlineBooksTabContent(
                viewModel = viewModel,
                settings = settings,
                onOpenBook = onOpenBook,
            )

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (tabIndex) {
                    // ===== TAB 0: Local & Offline Islamic Library Books =====
                    0 -> {
                        latestResumePair?.let { (resumeBook, progress) ->
                            item(key = "resume_last_read") {
                                val rTitle = if (lang == AppLanguage.AR) resumeBook.titleAr.ifBlank { resumeBook.titleLatin } else resumeBook.titleLatin.ifBlank { resumeBook.titleAr }
                                val chapNum = formatLocalizedDigits((progress.lastChapterIndex + 1).toString(), arabicDigits)
                                val totNum = formatLocalizedDigits(resumeBook.totalChapters.coerceAtLeast(1).toString(), arabicDigits)
                                val mins = progress.readingTimeSeconds / 60L
                                val minsLabel = if (mins > 0L) {
                                    " · " + pickLang(
                                        lang,
                                        "${formatLocalizedDigits(mins.toString(), arabicDigits)} د",
                                        "$mins min",
                                        "$mins min",
                                        "$mins min"
                                    )
                                } else ""
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenBook(resumeBook.id) }
                                        .testTag("library_resume_card")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.History,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                pickLang(lang, "متابعة آخر قراءة", "Reprendre la lecture", "Resume reading", "Continuar leyendo"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                formatLocalizedDigits(rTitle, arabicDigits),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                pickLang(
                                                    lang,
                                                    "الفصل $chapNum / $totNum$minsLabel",
                                                    "Ch. $chapNum / $totNum$minsLabel",
                                                    "Ch. $chapNum / $totNum$minsLabel",
                                                    "Cap. $chapNum / $totNum$minsLabel"
                                                ),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                        Button(
                                            onClick = { onOpenBook(resumeBook.id) },
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.testTag("library_resume_btn")
                                        ) {
                                            Text(pickLang(lang, "متابعة", "Reprendre", "Resume", "Seguir"))
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            val offlineBooksCount = books.count { it.isDownloaded || it.sourceId == "local" || it.sourceId == "rafiq_core" }
                            val offlineCountStr = formatLocalizedDigits(offlineBooksCount.toString(), arabicDigits)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = pickLang(
                                            lang,
                                            "مكتبتك الشاملة دون إنترنت ($offlineCountStr كتاب متاح)",
                                            "Bibliothèque hors ligne unifiée ($offlineCountStr ouvrages)",
                                            "Unified Offline Library ($offlineCountStr books ready)",
                                            "Biblioteca sin conexión unificada ($offlineCountStr libros)"
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = pickLang(
                                            lang,
                                            "تجمع كل الكتب والبودكاست والتلاوات المحمّلة للاستماع والقراءة في أي وقت.",
                                            "Regroupe tous vos livres, podcasts et audios téléchargés au même endroit.",
                                            "Groups all your downloaded books, podcasts, and audio recitations in one place.",
                                            "Reúne todos tus libros, pódcasts y audios descargados en un solo lugar."
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = onOpenDownloads,
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(pickLang(lang, "التنزيلات", "Téléchargés", "Downloads", "Descargas"), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        OutlinedButton(
                                            onClick = onOpenPodcasts,
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(pickLang(lang, "البودكاست", "Podcasts", "Podcasts", "Pódcasts"), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        OutlinedButton(
                                            onClick = onOpenAudioHub,
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(pickLang(lang, "الصوتيات", "Audio", "Audio", "Audio"), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        val links = listOf(
                                            "resume_quran" to pickLang(lang, "المصحف", "Coran", "Quran", "Corán"),
                                            "ramadan" to pickLang(lang, "رمضان", "Ramadan", "Ramadan", "Ramadán"),
                                            "encyclopedia" to pickLang(lang, "الموسوعة", "Encyclopédie", "Encyclopedia", "Enciclopedia"),
                                            "faqih" to pickLang(lang, "الفقيه", "Al-Faqih", "Al-Faqih", "Al-Faqih"),
                                        )
                                        items(links, key = { it.first }) { (route, label) ->
                                            FilterChip(
                                                selected = false,
                                                onClick = { onNavigateRoute(route) },
                                                label = { Text(label, maxLines = 1) },
                                                modifier = Modifier.testTag("library_link_$route")
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    FilterChip(
                                        selected = onlyFavorites,
                                        onClick = { onlyFavorites = !onlyFavorites },
                                        leadingIcon = { Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        label = { Text(pickLang(lang, "المفضلة", "Favoris", "Favorites", "Favoritos")) },
                                        modifier = Modifier.testTag("library_filter_favorites")
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = onlyOffline,
                                        onClick = { onlyOffline = !onlyOffline },
                                        leadingIcon = { Icon(Icons.Filled.CloudDone, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        label = { Text(pickLang(lang, "متاح دون إنترنت", "Hors ligne", "Offline ready", "Sin conexión")) },
                                        modifier = Modifier.testTag("library_filter_offline")
                                    )
                                }
                                item {
                                    val catNum = formatLocalizedDigits(LibraryCatalog.categories.size.toString(), arabicDigits)
                                    FilterChip(
                                        selected = selectedCategory == "all",
                                        onClick = { selectedCategory = "all" },
                                        label = { Text(pickLang(lang, "الكل ($catNum)", "Toutes ($catNum)", "All ($catNum)", "Todas ($catNum)")) }
                                    )
                                }
                                items(LibraryCatalog.categories, key = { it.id }) { cat ->
                                    FilterChip(
                                        selected = selectedCategory == cat.id,
                                        onClick = { selectedCategory = cat.id },
                                        label = { Text(cat.label(lang)) }
                                    )
                                }
                            }
                        }
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val srcFilters = listOf(
                                    "all" to pickLang(lang, "جميع المصادر", "Toutes sources", "All sources", "Todas las fuentes"),
                                    "shamela" to pickLang(lang, "الشاملة", "Al-Shamela", "Al-Shamela", "Al-Shamela"),
                                    "archive" to pickLang(lang, "الأرشيف", "Archive", "Archive", "Archivo"),
                                    "local" to pickLang(lang, "مستورد", "Importés", "Imported", "Importados"),
                                    "rafiq_core" to pickLang(lang, "دون إنترنت", "Hors ligne", "Offline", "Sin conexión"),
                                    "openiti" to pickLang(lang, "مدونة التراث الرقمي", "OpenITI", "OpenITI", "OpenITI"),
                                    "wikisource" to pickLang(lang, "ويكي مصدر", "Wikisource", "Wikisource", "Wikisource"),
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
                        if (filteredBooks.isEmpty()) {
                            item {
                                Text(
                                    text = pickLang(
                                        lang,
                                        "لا توجد كتب مطابقة لهذا التصفية. جرّب استيراد كتاب أو البحث في التبويب المجاور.",
                                        "Aucun ouvrage ne correspond à ce filtre. Essayez d'importer ou de rechercher en ligne.",
                                        "No books match this filter. Try importing a file or searching online.",
                                        "Ningún libro coincide con este filtro. Prueba a importar un archivo o buscar en línea."
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            items(filteredBooks, key = { it.id }) { b ->
                                LibraryBookCard(
                                    book = b,
                                    language = lang,
                                    arabicDigits = arabicDigits,
                                    onOpen = { onOpenBook(b.id) },
                                    onToggleFavorite = { onToggleBookFavorite(b.id, !b.isFavorite) },
                                    onOpenOfficialUrl = { url ->
                                        val parsed = url.toUri()
                                        if (parsed.scheme.equals("https", true) || parsed.scheme.equals("http", true)) {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, parsed))
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }

                    // ===== TAB 2: Live Al-Maktaba Al-Shamela MCP Integration =====
                    2 -> {
                        item {
                            ShamelaTabContent(
                                viewModel = viewModel,
                                settings = settings,
                                onOpenSavedBook = onOpenBook,
                            )
                        }
                    }

                    // ===== TAB 3: Paginated Full Hadith Browser =====
                    3 -> {
                        item {
                            HadithBrowserContent(
                                viewModel = viewModel,
                                settings = settings,
                                onOpenDownloads = onOpenDownloads,
                                onExplainWithAi = onExplainHadithWithAi,
                            )
                        }
                    }

                    // ===== TAB 4: Hisn al-Muslim & Adhkar (LOT 6) =====
                    4 -> {
                        hisnAlMuslimItems(
                            viewModel = viewModel,
                            settings = settings,
                            searchQuery = search,
                            selectedCategory = hisnCategory,
                            studentMode = hisnStudentMode,
                            onSelectCategory = { hisnCategory = it },
                            onToggleStudentMode = { hisnStudentMode = !hisnStudentMode },
                            speechManager = hisnSpeechManager,
                            repeatCounts = hisnRepeatCounts,
                            activeSpeakingId = hisnActiveSpeakingId,
                            onActiveSpeakingChange = { hisnActiveSpeakingId = it },
                            prayerTimes = todayPrayers,
                        )
                    }

                    // ===== TAB 5: Tafsir Editions =====
                    5 -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                            ) {
                                Text(s.tafsirDisclaimer, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(14.dp))
                            }
                        }
                        val qTafsir = search.trim().lowercase()
                        val filteredTafsirs = IslamicCatalog.tafsirEditions.filter { t ->
                            qTafsir.isBlank() ||
                                t.titleAr.contains(search.trim()) ||
                                t.titleFr.lowercase().contains(qTafsir) ||
                                t.titleEn.lowercase().contains(qTafsir) ||
                                t.authorAr.contains(search.trim()) ||
                                t.authorLatin.lowercase().contains(qTafsir)
                        }
                        items(filteredTafsirs, key = { it.id }) { t ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = t.title(lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = t.author(lang),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = pickLang(
                                            lang,
                                            "مصدر قرآني موثّق · إصدار معتمد",
                                            "Source : ${t.source} · Édition : ${t.edition}",
                                            "Source: ${t.source} · Edition: ${t.edition}",
                                            "Fuente: ${t.source} · Edición: ${t.edition}"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = pickLang(
                                            lang,
                                            "الترخيص: مفتوح وموثّق للاستخدام المعرفي",
                                            "Licence : ${t.license}",
                                            "License: ${t.license}",
                                            "Licencia: ${t.license}"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    OutlinedButton(
                                        onClick = { onNavigateRoute("resume_quran") },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.testTag("tafsir_open_quran_${t.id}")
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(pickLang(lang, "فتح المصحف", "Ouvrir le Coran", "Open Quran", "Abrir el Corán"))
                                    }
                                }
                            }
                        }
                    }

                    // ===== TAB 6: Sources & Licensing Audit Registry =====
                    6 -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                            ) {
                                Text(
                                    text = pickLang(
                                        lang,
                                        "سجل المصادر والتراخيص الرسمية المعتمدة داخل التطبيق.",
                                        "Registre juridique et technique des bibliothèques intégrées.",
                                        "Legal and technical registry of integrated source libraries.",
                                        "Registro legal y técnico de las bibliotecas integradas."
                                    ),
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
                                        Text(
                                            src.localizedName(lang),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(onClick = {
                                            val parsed = src.officialUrl.toUri()
                                            if (parsed.scheme.equals("https", true) || parsed.scheme.equals("http", true)) {
                                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, parsed)) }
                                            }
                                        }) {
                                            Icon(
                                                Icons.AutoMirrored.Filled.OpenInNew,
                                                contentDescription = pickLang(lang, "فتح الموقع الرسمي", "Ouvrir le site officiel", "Open official site", "Abrir sitio oficial")
                                            )
                                        }
                                    }
                                    Text(
                                        pickLang(
                                            lang,
                                            "المحتوى: ${src.localizedContentType(lang)}",
                                            "Contenu : ${src.localizedContentType(lang)}",
                                            "Content: ${src.localizedContentType(lang)}",
                                            "Contenido: ${src.localizedContentType(lang)}"
                                        ),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        pickLang(
                                            lang,
                                            "اللغات: ${src.localizedLanguages(lang)} · الصيغ: ${src.localizedFormats(lang)}",
                                            "Langues : ${src.localizedLanguages(lang)} · Formats : ${src.localizedFormats(lang)}",
                                            "Languages: ${src.localizedLanguages(lang)} · Formats: ${src.localizedFormats(lang)}",
                                            "Idiomas: ${src.localizedLanguages(lang)} · Formatos: ${src.localizedFormats(lang)}"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        pickLang(
                                            lang,
                                            "الترخيص: ${src.localizedLicense(lang)}",
                                            "Licence : ${src.localizedLicense(lang)}",
                                            "License: ${src.localizedLicense(lang)}",
                                            "Licencia: ${src.localizedLicense(lang)}"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }

                    // ===== TAB 7: Sciences =====
                    7 -> {
                        val qSci = search.trim().lowercase()
                        val filteredArticles = IslamicCatalog.libraryArticles.filter { art ->
                            qSci.isBlank() ||
                                art.titleAr.contains(search.trim()) ||
                                art.titleFr.lowercase().contains(qSci) ||
                                art.titleEn.lowercase().contains(qSci) ||
                                art.bodyAr.contains(search.trim()) ||
                                art.bodyFr.lowercase().contains(qSci) ||
                                art.bodyEn.lowercase().contains(qSci) ||
                                art.category.lowercase().contains(qSci)
                        }
                        items(filteredArticles, key = { it.id }) { art ->
                            val artTitle = pickLang(lang, art.titleAr, art.titleFr, art.titleEn, art.titleEn)
                            val artBody = pickLang(lang, art.bodyAr, art.bodyFr, art.bodyEn, art.bodyEn)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        artTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (lang == AppLanguage.AR) {
                                        ArabicQuranText(text = art.bodyAr, fontSizeOverrideSp = 19f)
                                    } else {
                                        Text(
                                            artBody,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text("${art.reference} · ${art.author}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            onExplainHadithWithAi(
                                                artTitle,
                                                artBody.take(900),
                                                pickLang(
                                                    lang,
                                                    "اشرح هذا الموضوع بأمانة علمية مع ذكر الأدلة والمصادر الموثّقة.",
                                                    "Explique et approfondis ce sujet avec rigueur et sources authentifiées.",
                                                    "Explain and expand on this topic accurately with authenticated sources.",
                                                    "Explica y profundiza este tema con rigor y fuentes auténticas."
                                                )
                                            )
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.testTag("science_ask_ai_${art.id}")
                                    ) {
                                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(pickLang(lang, "اسأل الفقيه", "Expliquer avec Al-Faqih", "Explain with Al-Faqih", "Explicar con Al-Faqih"))
                                    }
                                }
                            }
                        }
                    }

                    // ===== TAB 8: Classical Scientific Texts Shelf (المتون العلمية) =====
                    8 -> {
                        mutunShelfItems(
                            settings = settings,
                            searchQuery = search,
                            onSelectMatn = { selectedMatn = it },
                        )
                    }
                }
            }
        }
    }
    }

    selectedMatn?.let { matn ->
        MatnReaderSheet(
            matn = matn,
            settings = settings,
            onShowMessage = { viewModel.showMessage(it) },
            onDismiss = { selectedMatn = null },
        )
    }
}

@Composable
private fun LibraryBookCard(
    book: LibraryBookEntity,
    language: AppLanguage,
    arabicDigits: Boolean,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenOfficialUrl: (String) -> Unit,
) {
    val offlineReady = book.isDownloaded || book.accessType == "OFFLINE_BUNDLED" || book.accessType == "LOCAL_IMPORT"
    val displayTitle = if (language == AppLanguage.AR) {
        book.titleAr.ifBlank { book.titleLatin }
    } else {
        book.titleLatin.ifBlank { book.titleAr }
    }
    val displayAuthor = if (language == AppLanguage.AR) {
        book.authorAr.ifBlank { book.authorLatin }
    } else {
        book.authorLatin.ifBlank { book.authorAr }
    }
    val sourceLabel = if (language == AppLanguage.AR) {
        when (book.sourceId) {
            "shamela" -> "المكتبة الشاملة"
            "openiti" -> "مدونة التراث الرقمي"
            "archive" -> "أرشيف الإنترنت"
            "wikisource" -> "ويكي مصدر"
            "quranic_corpus" -> "المدونة الصرفية للقرآن"
            "local" -> "مستورد محليًا"
            else -> "مكتبة بسم الله"
        }
    } else {
        book.sourceName
    }
    val formatLabel = if (language == AppLanguage.AR) {
        when (book.format.uppercase()) {
            "PDF" -> "مستند مصوّر"
            "EPUB" -> "كتاب إلكتروني"
            "TXT" -> "ملف نصي"
            "HTML" -> "صفحة نصية"
            "XML" -> "بيانات منظمة"
            "JSON", "BUNDLE" -> "مضمّن"
            "OPENITI_MD" -> "نص مرقّم"
            "REFERENCE" -> "مرجع تعريفي"
            else -> "كتاب"
        }
    } else {
        book.format
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen() }
            .testTag("library_book_${book.id}"),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (offlineReady) Icons.Filled.CloudDone else Icons.Filled.Public,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (offlineReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = formatLocalizedDigits(sourceLabel, arabicDigits),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (offlineReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                ProvenancePill(text = formatLabel)
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        if (book.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = pickLang(language, "مفضلة", "Favori", "Favorite", "Favorito"),
                        tint = if (book.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(formatLocalizedDigits(displayTitle, arabicDigits), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(formatLocalizedDigits(displayAuthor, arabicDigits), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (book.description.isNotBlank() && language != AppLanguage.AR) {
                Text(
                    book.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                pickLang(
                    language,
                    "الحقوق: نص تراثي موثّق",
                    "Licence : ${book.license}",
                    "License: ${book.license}",
                    "Licencia: ${book.license}"
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onOpen, shape = RoundedCornerShape(6.dp), modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (offlineReady) {
                            pickLang(language, "قراءة دون إنترنت", "Lire hors ligne", "Read offline", "Leer sin conexión")
                        } else {
                            pickLang(language, "التفاصيل والحقوق", "Fiche & droits", "Details & rights", "Detalles y derechos")
                        },
                        maxLines = 1
                    )
                }
                if (book.officialUrl.isNotBlank()) {
                    OutlinedButton(onClick = { onOpenOfficialUrl(book.officialUrl) }, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(pickLang(language, "المصدر", "Officiel", "Official", "Oficial"))
                    }
                }
            }
        }
    }
}
