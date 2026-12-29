package com.example.ui.screens

import android.content.Intent
import android.os.StatFs
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.RssFeed
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.catalog.PodcastCatalog
import com.example.data.local.PodcastEpisodeEntity
import com.example.i18n.AppLanguage
import com.example.data.preferences.UserSettings
import com.example.data.remote.ArchiveAudioItem
import com.example.data.remote.PodcastRssParser
import com.example.i18n.formatLocalizedMb
import com.example.i18n.formatLocalizedSize
import com.example.i18n.pickLang
import com.example.service.AudioPlaybackState
import com.example.ui.RafiqViewModel
import com.example.ui.components.ProvenancePill
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PodcastsScreen(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    audioState: AudioPlaybackState,
    openPlayerInitially: Boolean = false,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    com.example.ui.components.SoberScreenBackdrop(
        darkImageRes = com.example.R.drawable.img_card_desert_stars,
        darkAlpha = 0.24f,
    ) {
        PodcastsContent(
            viewModel = viewModel,
            settings = settings,
            audioState = audioState,
            openPlayerInitially = openPlayerInitially,
            showHeader = true,
            onBack = onBack,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PodcastsContent(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    audioState: AudioPlaybackState,
    openPlayerInitially: Boolean = false,
    showHeader: Boolean = false,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val fmt: (String) -> String = { text -> com.example.i18n.convertDigits(text, arabicDigits) }
    val context = LocalContext.current
    val feeds by viewModel.podcastFeeds.collectAsStateWithLifecycle()
    val episodes by viewModel.podcastEpisodes.collectAsStateWithLifecycle()
    val bytesUsed by viewModel.podcastBytesUsed.collectAsStateWithLifecycle()
    val archiveResults by viewModel.archiveSearchResults.collectAsStateWithLifecycle()
    val isArchiveLoading by viewModel.isPodcastBusy.collectAsStateWithLifecycle()

    val freeSpaceBytes = remember {
        runCatching { StatFs(context.filesDir.absolutePath).availableBytes }.getOrDefault(0L)
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedLang by remember { mutableStateOf("all") }
    var selectedCat by remember { mutableStateOf("all") }
    var kidsOnly by remember { mutableStateOf(false) }
    var showPlayerSheet by remember { mutableStateOf(openPlayerInitially && audioState.isPodcast) }
    var deleteConfirmEp by remember { mutableStateOf<PodcastEpisodeEntity?>(null) }

    // Easy batch download multi-select state
    var multiSelectMode by remember { mutableStateOf(false) }
    val selectedEpisodeIds = remember { mutableStateListOf<String>() }

    // RSS add form state
    var rssUrlInput by remember { mutableStateOf("") }
    var rssCatInput by remember { mutableStateOf("reminders") }
    var rssLangInput by remember { mutableStateOf(lang.code) }
    var rssKidsInput by remember { mutableStateOf(false) }
    var rssKindInput by remember { mutableStateOf("podcast") }

    // Archive search state
    var archiveQuery by remember {
        mutableStateOf(
            pickLang(lang, "قصص الأنبياء", "histoires des prophètes", "stories of the prophets", "historias de los profetas")
        )
    }

    val filteredEpisodes = remember(episodes, searchQuery, selectedLang, selectedCat, kidsOnly) {
        episodes.filter { ep ->
            val matchQ = searchQuery.isBlank() ||
                ep.title.contains(searchQuery, ignoreCase = true) ||
                ep.author.contains(searchQuery, ignoreCase = true) ||
                ep.description.contains(searchQuery, ignoreCase = true)
            val matchLang = selectedLang == "all" || ep.language.startsWith(selectedLang, ignoreCase = true)
            val matchCat = selectedCat == "all" || ep.category == selectedCat
            val matchKids = !kidsOnly || ep.isKidsSafe
            matchQ && matchLang && matchCat && matchKids
        }
    }

    val undownloadedFiltered = remember(filteredEpisodes) {
        filteredEpisodes.filter { !it.isDownloaded }
    }

    val continueListening = remember(episodes) {
        episodes.filter { it.lastPositionMs > 5_000L }.sortedByDescending { it.lastPlayedAt }.take(5)
    }
    val favoriteEpisodes = remember(filteredEpisodes) { filteredEpisodes.filter { it.isFavorite } }
    val downloadedEpisodes = remember(filteredEpisodes) {
        filteredEpisodes.filter { it.isDownloaded || it.downloadStatus in listOf("DOWNLOADING", "QUEUED", "PAUSED") }
    }

    val tabs = listOf(
        pickLang(lang, "اكتشف", "Découvrir", "Discover", "Descubrir"),
        pickLang(lang, "الأرشيف الصوتي", "Archive.org", "Archive.org", "Archive.org"),
        pickLang(lang, "المفضلة", "Favoris", "Favorites", "Favoritos"),
        pickLang(lang, "دون إنترنت", "Hors ligne", "Offline", "Sin conexión"),
        pickLang(lang, "مصادر الصوتيات", "Sources RSS", "RSS Sources", "Fuentes RSS"),
    )

    Column(
        modifier = modifier
    ) {
        if (showHeader) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("podcasts_back_btn")) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = pickLang(lang, "رجوع", "Retour", "Back", "Volver")
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        pickLang(lang, "البودكاست والقصص", "Podcasts & Histoires", "Podcasts & Stories", "Pódcasts e Historias"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        formatLocalizedSize(bytesUsed, lang, arabicDigits),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (filteredEpisodes.isNotEmpty() && selectedTab == 0) {
                    IconButton(
                        onClick = {
                            multiSelectMode = !multiSelectMode
                            if (!multiSelectMode) selectedEpisodeIds.clear()
                        },
                        modifier = Modifier.testTag("podcast_multiselect_toggle")
                    ) {
                        Icon(
                            Icons.Filled.Checklist,
                            contentDescription = pickLang(lang, "تحديد متعدد", "Sélection multiple", "Multi-select", "Selección múltiple"),
                            tint = if (multiSelectMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (audioState.isPodcast) {
                    IconButton(onClick = { showPlayerSheet = true }, modifier = Modifier.testTag("podcast_open_player_btn")) {
                        Icon(
                            Icons.Filled.Podcasts,
                            contentDescription = pickLang(lang, "فتح المشغّل", "Ouvrir le lecteur", "Open player", "Abrir reproductor"),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        PrimaryScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, maxLines = 1) },
                    modifier = Modifier.testTag("podcast_tab_$idx")
                )
            }
        }

        when (selectedTab) {
            // 0: Discover / Library + Easy Batch Download Bar
            0 -> LazyColumn(
                contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 110.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(pickLang(lang, "ابحث بالعنوان أو المؤلف…", "Rechercher titre, auteur, sujet…", "Search title, author, topic…", "Buscar título, autor, tema…"))
                        },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("podcast_search_input")
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = kidsOnly,
                                onClick = { kidsOnly = !kidsOnly },
                                leadingIcon = { Icon(Icons.Filled.ChildCare, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text(pickLang(lang, "للأطفال", "Enfants", "Kids", "Niños")) },
                                modifier = Modifier.testTag("podcast_kids_filter")
                            )
                        }
                        val langFilters = listOf(
                            "all" to pickLang(lang, "الكل", "Toutes", "All", "Todos"),
                            "ar" to pickLang(lang, "العربية", "Arabe", "Arabic", "Árabe"),
                            "fr" to pickLang(lang, "الفرنسية", "Français", "French", "Francés"),
                            "en" to pickLang(lang, "الإنجليزية", "Anglais", "English", "Inglés"),
                            "es" to pickLang(lang, "الإسبانية", "Espagnol", "Spanish", "Español"),
                        )
                        items(langFilters) { (code, lbl) ->
                            FilterChip(
                                selected = selectedLang == code,
                                onClick = { selectedLang = code },
                                label = { Text(lbl) }
                            )
                        }
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedCat == "all",
                                onClick = { selectedCat = "all" },
                                label = { Text(pickLang(lang, "كل التصنيفات", "Toutes catégories", "All categories", "Todas categorías")) }
                            )
                        }
                        items(PodcastCatalog.categories, key = { it.id }) { cat ->
                            FilterChip(
                                selected = selectedCat == cat.id,
                                onClick = { selectedCat = cat.id },
                                label = { Text(cat.label(lang)) }
                            )
                        }
                    }
                }

                // Easy Batch Download Card
                if (undownloadedFiltered.isNotEmpty()) {
                    item(key = "batch_download_bar") {
                        BatchPodcastDownloadCard(
                            language = lang,
                            arabicDigits = arabicDigits,
                            undownloaded = undownloadedFiltered,
                            freeSpaceBytes = freeSpaceBytes,
                            multiSelectMode = multiSelectMode,
                            selectedIds = selectedEpisodeIds,
                            onQuickDownloadCount = { count ->
                                val targets = if (count <= 0) undownloadedFiltered else undownloadedFiltered.take(count)
                                viewModel.enqueuePodcastBatchDownload(targets.map { it.id })
                            },
                            onSelectAll = {
                                multiSelectMode = true
                                selectedEpisodeIds.clear()
                                selectedEpisodeIds.addAll(undownloadedFiltered.map { it.id })
                            },
                            onClearSelection = {
                                selectedEpisodeIds.clear()
                            },
                            onDownloadSelected = {
                                viewModel.enqueuePodcastBatchDownload(selectedEpisodeIds.toList())
                                selectedEpisodeIds.clear()
                                multiSelectMode = false
                            }
                        )
                    }
                }

                if (continueListening.isNotEmpty()) {
                    item {
                        Text(
                            pickLang(lang, "متابعة الاستماع", "Continuer l'écoute", "Continue listening", "Continuar escuchando"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(continueListening, key = { "cont_${it.id}" }) { ep ->
                        EpisodeCard(
                            ep = ep,
                            language = lang,
                            arabicDigits = arabicDigits,
                            isCurrent = audioState.activeEpisodeId == ep.id,
                            isPlaying = audioState.activeEpisodeId == ep.id && audioState.isPlaying,
                            showCheckbox = false,
                            isChecked = false,
                            onCheckedChange = {},
                            onPlay = {
                                viewModel.playPodcastEpisode(ep, continueListening)
                                showPlayerSheet = true
                            },
                            onQueue = { viewModel.appendPodcastToQueue(ep) },
                            onFavorite = { viewModel.togglePodcastFavorite(ep.id, !ep.isFavorite) },
                            onDownload = { viewModel.enqueuePodcastDownload(ep.id) },
                            onDeleteLocal = { deleteConfirmEp = ep },
                            onOpenPlayer = { showPlayerSheet = true },
                        )
                    }
                }

                if (episodes.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    pickLang(lang, "ابدأ بإضافة حلقات حقيقية", "Ajoutez vos premières émissions", "Add your first real shows", "Añade tus primeros programas"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    pickLang(
                                        lang,
                                        "حمّل مجموعات صوتية مفتوحة من الأرشيف أو أضف رابط بث صوتي رسمي لتستمع إليها وتنزّلها دفعة واحدة دون إنترنت.",
                                        "Chargez des collections audio publiques depuis Archive.org ou ajoutez un flux RSS officiel pour écouter et télécharger par lots.",
                                        "Load public audio collections from Archive.org or add an official RSS feed to listen and batch-download offline.",
                                        "Carga colecciones de audio públicas o añade un canal RSS oficial para escuchar y descargar por lotes."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { selectedTab = 1 }) {
                                        Text(pickLang(lang, "استكشف الصوتيات", "Explorer Archive.org", "Explore Archive.org", "Explorar Archive.org"))
                                    }
                                    OutlinedButton(onClick = { selectedTab = 4 }) {
                                        Text(pickLang(lang, "إضافة مصدر صوتي", "Ajouter RSS", "Add RSS", "Añadir RSS"))
                                    }
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Text(
                            fmt(pickLang(lang, "الحلقات (${filteredEpisodes.size})", "Épisodes (${filteredEpisodes.size})", "Episodes (${filteredEpisodes.size})", "Episodios (${filteredEpisodes.size})")),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(filteredEpisodes, key = { it.id }) { ep ->
                        val isChecked = ep.id in selectedEpisodeIds
                        EpisodeCard(
                            ep = ep,
                            language = lang,
                            arabicDigits = arabicDigits,
                            isCurrent = audioState.activeEpisodeId == ep.id,
                            isPlaying = audioState.activeEpisodeId == ep.id && audioState.isPlaying,
                            showCheckbox = multiSelectMode && !ep.isDownloaded,
                            isChecked = isChecked,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    if (!isChecked) selectedEpisodeIds.add(ep.id)
                                } else {
                                    selectedEpisodeIds.remove(ep.id)
                                }
                            },
                            onPlay = {
                                viewModel.playPodcastEpisode(ep, filteredEpisodes)
                                showPlayerSheet = true
                            },
                            onQueue = { viewModel.appendPodcastToQueue(ep) },
                            onFavorite = { viewModel.togglePodcastFavorite(ep.id, !ep.isFavorite) },
                            onDownload = { viewModel.enqueuePodcastDownload(ep.id) },
                            onDeleteLocal = { deleteConfirmEp = ep },
                            onOpenPlayer = { showPlayerSheet = true },
                        )
                    }
                }
            }

            // 1: Archive.org real public audio search
            1 -> LazyColumn(
                contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 110.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        pickLang(
                            lang,
                            "بحث رسمي مباشر في أرشيف الصوتيات للمقاطع والدروس والقصص الإسلامية.",
                            "Recherche officielle API Internet Archive. Vérifiez la licence de chaque collection.",
                            "Official Internet Archive API search. Check each collection's license.",
                            "Búsqueda oficial en la API de Internet Archive. Verifique la licencia de cada colección."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = archiveQuery,
                            onValueChange = { archiveQuery = it },
                            placeholder = {
                                Text(pickLang(lang, "مثال: قصص الأنبياء، السيرة…", "Ex. Sira, Histoires…", "e.g. Seerah, Stories…", "Ej. Sira, Historias…"))
                            },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("archive_search_input")
                        )
                        Button(
                            onClick = { viewModel.searchArchiveAudio(archiveQuery) },
                            enabled = !isArchiveLoading,
                            modifier = Modifier.testTag("archive_search_btn")
                        ) {
                            Icon(Icons.Filled.Search, contentDescription = pickLang(lang, "بحث", "Rechercher", "Search", "Buscar"))
                        }
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PodcastCatalog.archivePresets, key = { it.id }) { preset ->
                            FilterChip(
                                selected = archiveQuery == preset.query,
                                onClick = {
                                    archiveQuery = preset.query
                                    viewModel.searchArchiveAudio(preset.query)
                                },
                                label = { Text(preset.label(lang)) }
                            )
                        }
                    }
                }
                if (isArchiveLoading) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                }
                items(archiveResults, key = { it.identifier }) { item ->
                    ArchiveItemCard(
                        item = item,
                        language = lang,
                        onImport = {
                            viewModel.importArchiveCollection(item)
                            selectedTab = 0
                        }
                    )
                }
            }

            // 2: Favorites + quick download all favorites button
            2 -> LazyColumn(
                contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 110.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val undownloadedFavs = favoriteEpisodes.filter { !it.isDownloaded }
                if (undownloadedFavs.isNotEmpty()) {
                    item {
                        Button(
                            onClick = { viewModel.enqueuePodcastBatchDownload(undownloadedFavs.map { it.id }) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                fmt(
                                    pickLang(
                                        lang,
                                        "تحميل كل المفضلة (${undownloadedFavs.size})",
                                        "Télécharger tous les favoris (${undownloadedFavs.size})",
                                        "Download all favorites (${undownloadedFavs.size})",
                                        "Descargar favoritos (${undownloadedFavs.size})"
                                    )
                                )
                            )
                        }
                    }
                }
                if (favoriteEpisodes.isEmpty()) {
                    item {
                        Text(
                            pickLang(lang, "لا توجد حلقات في المفضلة بعد.", "Aucun épisode favori pour le moment.", "No favorite episodes yet.", "Aún no hay episodios favoritos."),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(favoriteEpisodes, key = { it.id }) { ep ->
                        EpisodeCard(
                            ep = ep,
                            language = lang,
                            arabicDigits = arabicDigits,
                            isCurrent = audioState.activeEpisodeId == ep.id,
                            isPlaying = audioState.activeEpisodeId == ep.id && audioState.isPlaying,
                            showCheckbox = false,
                            isChecked = false,
                            onCheckedChange = {},
                            onPlay = {
                                viewModel.playPodcastEpisode(ep, favoriteEpisodes)
                                showPlayerSheet = true
                            },
                            onQueue = { viewModel.appendPodcastToQueue(ep) },
                            onFavorite = { viewModel.togglePodcastFavorite(ep.id, !ep.isFavorite) },
                            onDownload = { viewModel.enqueuePodcastDownload(ep.id) },
                            onDeleteLocal = { deleteConfirmEp = ep },
                            onOpenPlayer = { showPlayerSheet = true },
                        )
                    }
                }
            }

            // 3: Offline Downloads
            3 -> LazyColumn(
                contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 110.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    pickLang(lang, "التحميلات الصوتية", "Mes téléchargements audio", "My audio downloads", "Mis descargas de audio"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    pickLang(
                                        lang,
                                        "المستخدم: ${formatLocalizedSize(bytesUsed, lang, arabicDigits)} · المتاح: ${formatLocalizedSize(freeSpaceBytes, lang, arabicDigits)}",
                                        "Utilisé : ${formatLocalizedSize(bytesUsed, lang, arabicDigits)} · Libre : ${formatLocalizedSize(freeSpaceBytes, lang, arabicDigits)}",
                                        "Used: ${formatLocalizedSize(bytesUsed, lang, arabicDigits)} · Free: ${formatLocalizedSize(freeSpaceBytes, lang, arabicDigits)}",
                                        "Usado: ${formatLocalizedSize(bytesUsed, lang, arabicDigits)} · Libre: ${formatLocalizedSize(freeSpaceBytes, lang, arabicDigits)}"
                                    ),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text(
                                if (settings.wifiOnlyDownloads) {
                                    pickLang(lang, "عبر الشبكة اللاسلكية فقط", "Wi-Fi seul", "Wi-Fi only", "Solo Wi-Fi")
                                } else {
                                    pickLang(lang, "كل الشبكات", "Tous réseaux", "All networks", "Todas las redes")
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                if (downloadedEpisodes.isEmpty()) {
                    item {
                        Text(
                            pickLang(lang, "لا توجد حلقات محمّلة بعد.", "Aucun épisode téléchargé hors ligne.", "No offline episodes yet.", "Aún no hay episodios sin conexión."),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(downloadedEpisodes, key = { it.id }) { ep ->
                        EpisodeCard(
                            ep = ep,
                            language = lang,
                            arabicDigits = arabicDigits,
                            isCurrent = audioState.activeEpisodeId == ep.id,
                            isPlaying = audioState.activeEpisodeId == ep.id && audioState.isPlaying,
                            showCheckbox = false,
                            isChecked = false,
                            onCheckedChange = {},
                            onPlay = {
                                viewModel.playPodcastEpisode(ep, downloadedEpisodes)
                                showPlayerSheet = true
                            },
                            onQueue = { viewModel.appendPodcastToQueue(ep) },
                            onFavorite = { viewModel.togglePodcastFavorite(ep.id, !ep.isFavorite) },
                            onDownload = { viewModel.enqueuePodcastDownload(ep.id) },
                            onDeleteLocal = { deleteConfirmEp = ep },
                            onOpenPlayer = { showPlayerSheet = true },
                        )
                    }
                }
            }

            // 4: Official RSS Sources
            4 -> LazyColumn(
                contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 110.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.RssFeed, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    pickLang(lang, "إضافة مصدر صوتي رسمي", "Ajouter un flux RSS officiel", "Add an official RSS feed", "Añadir fuente RSS oficial"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            OutlinedTextField(
                                value = rssUrlInput,
                                onValueChange = { rssUrlInput = it },
                                label = { Text(pickLang(lang, "رابط التلقيم الصوتي", "URL du flux RSS (.xml)", "RSS feed URL (.xml)", "URL del canal RSS (.xml)")) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("rss_url_input")
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(
                                    "ar" to pickLang(lang, "عربي", "FR/AR: AR", "AR", "AR"),
                                    "fr" to pickLang(lang, "فرنسي", "FR", "FR", "FR"),
                                    "en" to pickLang(lang, "إنجليزي", "EN", "EN", "EN"),
                                    "es" to pickLang(lang, "إسباني", "ES", "ES", "ES")
                                ).forEach { (c, l) ->
                                    FilterChip(selected = rssLangInput == c, onClick = { rssLangInput = c }, label = { Text(l) })
                                }
                                listOf(
                                    "podcast" to pickLang(lang, "بودكاست", "Podcast", "Podcast", "Pódcast"),
                                    "documented" to pickLang(lang, "تاريخي", "Historique", "Historical", "Histórico"),
                                    "educational" to pickLang(lang, "تعليمي", "Éducatif", "Educational", "Educativo")
                                ).forEach { (k, l) ->
                                    FilterChip(selected = rssKindInput == k, onClick = { rssKindInput = k }, label = { Text(l) })
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(pickLang(lang, "مناسب للأطفال", "Adapté aux enfants", "Kids safe", "Apto para niños"), style = MaterialTheme.typography.bodySmall)
                                Switch(checked = rssKidsInput, onCheckedChange = { rssKidsInput = it })
                            }
                            Button(
                                onClick = {
                                    viewModel.syncRssFeed(rssUrlInput, rssCatInput, rssLangInput, rssKidsInput, rssKindInput)
                                    rssUrlInput = ""
                                },
                                enabled = rssUrlInput.isNotBlank() && !isArchiveLoading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("rss_add_btn")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(pickLang(lang, "مزامنة المصدر", "Synchroniser le flux RSS", "Sync RSS feed", "Sincronizar fuente"))
                            }
                        }
                    }
                }
                item {
                    Text(
                        pickLang(lang, "أمثلة لمصادر رسمية موثوقة", "Où trouver des flux RSS légaux ?", "Where to find official RSS feeds?", "¿Dónde encontrar fuentes RSS oficiales?"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(PodcastCatalog.rssGuideItems, key = { it.titleLatin }) { src ->
                    val name = if (lang == AppLanguage.AR) src.titleAr else src.titleLatin
                    val info = pickLang(lang, src.descAr, src.descFr, src.descEn, src.descEs)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(info, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (feeds.isNotEmpty()) {
                    item {
                        Text(
                            fmt(pickLang(lang, "المصادر المحفوظة (${feeds.size})", "Flux enregistrés (${feeds.size})", "Saved feeds (${feeds.size})", "Fuentes guardadas (${feeds.size})")),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(feeds, key = { it.id }) { feed ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(feed.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    val metaLine = if (lang == AppLanguage.AR) feed.author else "${feed.author} · ${feed.provenance}"
                                    Text(metaLine, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { viewModel.deletePodcastFeed(feed.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = pickLang(lang, "حذف المصدر", "Supprimer ce flux", "Delete feed", "Eliminar fuente"))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirmed local file deletion dialog
    deleteConfirmEp?.let { ep ->
        AlertDialog(
            onDismissRequest = { deleteConfirmEp = null },
            title = { Text(pickLang(lang, "حذف الملف المحمّل؟", "Supprimer le fichier hors ligne ?", "Delete offline file?", "¿Eliminar archivo local?")) },
            text = {
                Text(
                    pickLang(
                        lang,
                        "سيتم حذف «${ep.title}» من التخزين المحلي (${formatLocalizedSize(ep.localSizeBytes, lang, arabicDigits)}). ستبقى المفضلة وموضع الاستماع محفوظين.",
                        "« ${ep.title} » sera retiré du stockage local (${formatLocalizedSize(ep.localSizeBytes, lang, arabicDigits)}). Les favoris sont conservés.",
                        "'${ep.title}' will be removed from local storage (${formatLocalizedSize(ep.localSizeBytes, lang, arabicDigits)}). Favorites and progress are kept.",
                        "Se eliminará '${ep.title}' del almacenamiento local (${formatLocalizedSize(ep.localSizeBytes, lang, arabicDigits)})."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deletePodcastLocalFile(ep.id)
                    deleteConfirmEp = null
                }) { Text(pickLang(lang, "حذف", "Supprimer", "Delete", "Eliminar"), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmEp = null }) { Text(pickLang(lang, "إلغاء", "Annuler", "Cancel", "Cancelar")) }
            }
        )
    }

    // Integrated full podcast player bottom sheet
    if (showPlayerSheet) {
        val activeEp = episodes.find { it.id == audioState.activeEpisodeId }
        ModalBottomSheet(onDismissRequest = { showPlayerSheet = false }) {
            PodcastPlayerSheetContent(
                ep = activeEp,
                language = lang,
                arabicDigits = arabicDigits,
                audioState = audioState,
                viewModel = viewModel,
                onShare = { text ->
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    runCatching {
                        context.startActivity(
                            Intent.createChooser(send, pickLang(lang, "مشاركة", "Partager", "Share", "Compartir"))
                        )
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BatchPodcastDownloadCard(
    language: AppLanguage,
    arabicDigits: Boolean,
    undownloaded: List<PodcastEpisodeEntity>,
    freeSpaceBytes: Long,
    multiSelectMode: Boolean,
    selectedIds: List<String>,
    onQuickDownloadCount: (Int) -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onDownloadSelected: () -> Unit,
) {
    val fmt: (String) -> String = { com.example.i18n.convertDigits(it, arabicDigits) }
    val estMbPerEp = 12.0
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = pickLang(
                        language,
                        "تحميل سريع لعدة حلقات",
                        "Téléchargement rapide par lot",
                        "Quick batch download",
                        "Descarga rápida por lotes"
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = pickLang(
                        language,
                        "المتاح: ${formatLocalizedSize(freeSpaceBytes, language, arabicDigits)}",
                        "Libre : ${formatLocalizedSize(freeSpaceBytes, language, arabicDigits)}",
                        "Free: ${formatLocalizedSize(freeSpaceBytes, language, arabicDigits)}",
                        "Libre: ${formatLocalizedSize(freeSpaceBytes, language, arabicDigits)}"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text(
                text = fmt(
                    pickLang(
                        language,
                        "اختر عدد الحلقات غير المحمّلة (${undownloaded.size} متوفرة):",
                        "Choisissez combien télécharger (${undownloaded.size} disponibles) :",
                        "Pick how many to download (${undownloaded.size} available):",
                        "Elige cuántos descargar (${undownloaded.size} disponibles):"
                    )
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val presets = listOf(1, 3, 5, 10, 25).filter { it <= undownloaded.size }
                items(presets) { n ->
                    AssistChip(
                        onClick = { onQuickDownloadCount(n) },
                        label = {
                            Text(
                                fmt(
                                    pickLang(
                                        language,
                                        "$n (${formatLocalizedMb(n * estMbPerEp, language, arabicDigits)})",
                                        "$n (~${formatLocalizedMb(n * estMbPerEp, language, arabicDigits)})",
                                        "$n (~${formatLocalizedMb(n * estMbPerEp, language, arabicDigits)})",
                                        "$n (~${formatLocalizedMb(n * estMbPerEp, language, arabicDigits)})"
                                    )
                                )
                            )
                        },
                        modifier = Modifier.testTag("podcast_batch_$n")
                    )
                }
                item {
                    AssistChip(
                        onClick = { onQuickDownloadCount(0) },
                        label = {
                            Text(fmt(pickLang(language, "الكل (${undownloaded.size})", "Tout (${undownloaded.size})", "All (${undownloaded.size})", "Todos (${undownloaded.size})")))
                        },
                        modifier = Modifier.testTag("podcast_batch_all")
                    )
                }
            }
            if (multiSelectMode || selectedIds.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(onClick = onSelectAll) {
                        Text(pickLang(language, "تحديد الكل", "Tout cocher", "Select all", "Marcar todo"))
                    }
                    OutlinedButton(onClick = onClearSelection) {
                        Text(pickLang(language, "إلغاء التحديد", "Aucun", "None", "Ninguno"))
                    }
                    Button(
                        onClick = onDownloadSelected,
                        enabled = selectedIds.isNotEmpty(),
                        modifier = Modifier.testTag("podcast_download_selected_btn")
                    ) {
                        Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(fmt(pickLang(language, "تحميل (${selectedIds.size})", "Télécharger (${selectedIds.size})", "Download (${selectedIds.size})", "Descargar (${selectedIds.size})")))
                    }
                }
            }
        }
    }
}

@Composable
private fun EpisodeCard(
    ep: PodcastEpisodeEntity,
    language: AppLanguage,
    arabicDigits: Boolean,
    isCurrent: Boolean,
    isPlaying: Boolean,
    showCheckbox: Boolean,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onPlay: () -> Unit,
    onQueue: () -> Unit,
    onFavorite: () -> Unit,
    onDownload: () -> Unit,
    onDeleteLocal: () -> Unit,
    onOpenPlayer: () -> Unit,
) {
    val fmt: (String) -> String = { com.example.i18n.convertDigits(it, arabicDigits) }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                if (showCheckbox) onCheckedChange(!isChecked)
                else if (isCurrent) onOpenPlayer()
                else onPlay()
            },
        shape = RoundedCornerShape(16.dp),
        color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(if (isCurrent) 1.2.dp else 0.6.dp, if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (showCheckbox) {
                    Checkbox(checked = isChecked, onCheckedChange = onCheckedChange)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(ep.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(fmt("${ep.author} · ${formatDuration(ep.durationSec)}"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onPlay) {
                    Icon(
                        if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) pickLang(language, "إيقاف مؤقت", "Pause", "Pause", "Pausar") else pickLang(language, "تشغيل", "Écouter", "Listen", "Escuchar"),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            if (ep.description.isNotBlank()) {
                Text(ep.description, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (ep.isKidsSafe) ProvenancePill(text = pickLang(language, "للأطفال", "Enfants", "Kids", "Niños"))
                if (ep.isDownloaded) ProvenancePill(text = pickLang(language, "دون إنترنت", "Hors ligne", "Offline", "Sin conexión"))
            }
            if (ep.downloadStatus == "DOWNLOADING") {
                LinearProgressIndicator(progress = { ep.downloadProgress / 100f }, modifier = Modifier.fillMaxWidth())
            }
            if (ep.errorMessage != null && ep.downloadStatus in listOf("ERROR", "PAUSED")) {
                Text(ep.errorMessage, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                val provText = if (language == AppLanguage.AR) pickLang(language, "مصدر صوتي موثّق", "", "") else ep.provenance
                Text(provText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row {
                    IconButton(onClick = onQueue) {
                        Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = pickLang(language, "أضف للقائمة", "Ajouter à la file", "Add to queue", "Añadir a la cola"))
                    }
                    IconButton(onClick = onFavorite) {
                        Icon(if (ep.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, contentDescription = pickLang(language, "مفضلة", "Favori", "Favorite", "Favorito"))
                    }
                    if (ep.isDownloaded) {
                        IconButton(onClick = onDeleteLocal) {
                            Icon(Icons.Filled.DownloadDone, contentDescription = pickLang(language, "حذف الملف", "Supprimer le fichier", "Delete file", "Eliminar archivo"), tint = MaterialTheme.colorScheme.primary)
                        }
                    } else {
                        IconButton(onClick = onDownload) {
                            Icon(Icons.Filled.CloudDownload, contentDescription = pickLang(language, "تحميل", "Télécharger", "Download", "Descargar"))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArchiveItemCard(
    item: ArchiveAudioItem,
    language: AppLanguage,
    onImport: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            if (item.creator.isNotBlank()) {
                Text(item.creator, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            if (item.description.isNotBlank()) {
                Text(item.description, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(onClick = onImport, modifier = Modifier.align(Alignment.End)) {
                Text(pickLang(language, "تحميل الحلقات", "Charger les épisodes", "Load episodes", "Cargar episodios"))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PodcastPlayerSheetContent(
    ep: PodcastEpisodeEntity?,
    language: AppLanguage,
    arabicDigits: Boolean,
    audioState: AudioPlaybackState,
    viewModel: RafiqViewModel,
    onShare: (String) -> Unit,
) {
    val fmt: (String) -> String = { com.example.i18n.convertDigits(it, arabicDigits) }
    var showTranscript by remember { mutableStateOf(false) }
    var bookmarkNote by remember { mutableStateOf("") }
    val cues = remember(ep?.transcriptText) {
        val raw = ep?.transcriptText.orEmpty()
        if (raw.contains("-->")) PodcastRssParser.parseSrtOrVtt(raw) else emptyList()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            audioState.displayTitle(language, arabicDigits).ifBlank { pickLang(language, "لا توجد حلقة نشطة", "Aucun épisode actif", "No active episode", "Sin episodio activo") },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(fmt(audioState.displaySubtitle(language)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        val dur = audioState.durationMs.coerceAtLeast(1L).toFloat()
        Slider(
            value = audioState.positionMs.toFloat().coerceIn(0f, dur),
            onValueChange = { viewModel.audio.seekTo(it.toLong()) },
            valueRange = 0f..dur
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(fmt(formatDuration((audioState.positionMs / 1000L).toInt())), style = MaterialTheme.typography.labelSmall)
            Text(fmt(formatDuration((audioState.durationMs / 1000L).toInt())), style = MaterialTheme.typography.labelSmall)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.audio.skipPrevious() }) {
                Icon(Icons.Filled.SkipPrevious, contentDescription = pickLang(language, "السابق", "Précédent", "Previous", "Anterior"))
            }
            IconButton(onClick = { viewModel.audio.seekBy(-15_000L) }) {
                Icon(Icons.Filled.Replay10, contentDescription = pickLang(language, "رجوع ١٥ ثانية", "Reculer 15s", "Back 15s", "Retroceder 15s"))
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(56.dp)
                    .clickable { viewModel.audio.togglePlayPause() }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (audioState.isPlaying) pickLang(language, "إيقاف مؤقت", "Pause", "Pause", "Pausar") else pickLang(language, "تشغيل", "Lecture", "Play", "Reproducir"),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
            IconButton(onClick = { viewModel.audio.seekBy(15_000L) }) {
                Icon(Icons.Filled.Forward10, contentDescription = pickLang(language, "تقديم ١٥ ثانية", "Avancer 15s", "Forward 15s", "Adelantar 15s"))
            }
            IconButton(onClick = { viewModel.audio.skipNext() }) {
                Icon(Icons.Filled.SkipNext, contentDescription = pickLang(language, "التالي", "Suivant", "Next", "Siguiente"))
            }
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { spd ->
                FilterChip(
                    selected = audioState.playbackSpeed == spd,
                    onClick = { viewModel.setPlaybackSpeed(spd) },
                    label = { Text(fmt("${spd}×")) }
                )
            }
            listOf(
                0 to pickLang(language, "إيقاف المؤقّت", "Minuteur Off", "Timer Off", "Sin temporizador"),
                15 to pickLang(language, "15 د", "15m", "15m", "15m"),
                30 to pickLang(language, "30 د", "30m", "30m", "30m"),
                60 to pickLang(language, "60 د", "60m", "60m", "60m")
            ).forEach { (min, lbl) ->
                FilterChip(
                    selected = (min == 0 && audioState.sleepTimerRemainingSec == 0) ||
                        (min > 0 && audioState.sleepTimerRemainingSec in ((min - 1) * 60)..(min * 60)),
                    onClick = { viewModel.audio.setSleepTimer(min) },
                    label = { Text(fmt(lbl)) }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { showTranscript = !showTranscript }) {
                Icon(Icons.Filled.Subtitles, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(pickLang(language, "النص", "Transcription", "Transcript", "Transcripción"))
            }
            OutlinedButton(onClick = {
                val txt = "${audioState.title}\n${audioState.subtitle}"
                onShare(txt)
            }) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(pickLang(language, "مشاركة", "Partager", "Share", "Compartir"))
            }
            IconButton(onClick = { viewModel.audio.stopAndClear() }) {
                Icon(Icons.Filled.StopCircle, contentDescription = pickLang(language, "إيقاف", "Arrêter", "Stop", "Detener"))
            }
        }

        if (ep != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = bookmarkNote,
                    onValueChange = { bookmarkNote = it },
                    placeholder = {
                        Text(
                            fmt(
                                pickLang(
                                    language,
                                    "علامة عند ${formatDuration((audioState.positionMs / 1000L).toInt())}",
                                    "Repère à ${formatDuration((audioState.positionMs / 1000L).toInt())}",
                                    "Bookmark at ${formatDuration((audioState.positionMs / 1000L).toInt())}",
                                    "Marcador en ${formatDuration((audioState.positionMs / 1000L).toInt())}"
                                )
                            )
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = {
                    viewModel.addPodcastBookmark(
                        ep.id,
                        audioState.positionMs,
                        bookmarkNote.ifBlank { pickLang(language, "علامة صوتية", "Repère audio", "Audio bookmark", "Marcador de audio") }
                    )
                    bookmarkNote = ""
                }) {
                    Icon(Icons.Filled.BookmarkAdd, contentDescription = pickLang(language, "حفظ العلامة", "Enregistrer repère", "Save bookmark", "Guardar marcador"))
                }
            }
        }

        if (showTranscript) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    when {
                        cues.isNotEmpty() -> {
                            cues.take(8).forEach { cue ->
                                val active = audioState.positionMs in cue.startMs..cue.endMs
                                Text(
                                    fmt("${formatDuration((cue.startMs / 1000L).toInt())} · ${cue.text}"),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.clickable { viewModel.audio.seekTo(cue.startMs) }
                                )
                            }
                        }
                        !ep?.transcriptText.isNullOrBlank() -> Text(
                            ep.transcriptText,
                            style = MaterialTheme.typography.bodySmall
                        )
                        else -> Text(
                            pickLang(
                                language,
                                "لا يوجد نص تفريغ مرفق مع هذه الحلقة.",
                                "Aucune transcription fournie par la source.",
                                "No transcript provided by the source.",
                                "No hay transcripción disponible para este episodio."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

private fun formatDuration(totalSec: Int): String {
    if (totalSec <= 0) return "0:00"
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
    else String.format(Locale.US, "%d:%02d", m, s)
}
