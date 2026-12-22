package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.material3.Button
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
import com.example.data.preferences.UserSettings
import com.example.data.remote.ArchiveAudioItem
import com.example.data.remote.PodcastRssParser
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
    val context = LocalContext.current
    val feeds by viewModel.podcastFeeds.collectAsStateWithLifecycle()
    val episodes by viewModel.podcastEpisodes.collectAsStateWithLifecycle()
    val bytesUsed by viewModel.podcastBytesUsed.collectAsStateWithLifecycle()
    val archiveResults by viewModel.archiveSearchResults.collectAsStateWithLifecycle()
    val isArchiveLoading by viewModel.isPodcastBusy.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedLang by remember { mutableStateOf("all") }
    var selectedCat by remember { mutableStateOf("all") }
    var kidsOnly by remember { mutableStateOf(false) }
    var showPlayerSheet by remember { mutableStateOf(openPlayerInitially && audioState.isPodcast) }
    var deleteConfirmEp by remember { mutableStateOf<PodcastEpisodeEntity?>(null) }

    // RSS add form state
    var rssUrlInput by remember { mutableStateOf("") }
    var rssCatInput by remember { mutableStateOf("reminders") }
    var rssLangInput by remember { mutableStateOf("ar") }
    var rssKidsInput by remember { mutableStateOf(false) }
    var rssKindInput by remember { mutableStateOf("podcast") }

    // Archive.org search state
    var archiveQuery by remember { mutableStateOf("قصص الأنبياء") }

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

    val continueListening = remember(episodes) {
        episodes.filter { it.lastPositionMs > 5_000L }.sortedByDescending { it.lastPlayedAt }.take(5)
    }
    val favoriteEpisodes = remember(filteredEpisodes) { filteredEpisodes.filter { it.isFavorite } }
    val downloadedEpisodes = remember(filteredEpisodes) {
        filteredEpisodes.filter { it.isDownloaded || it.downloadStatus in listOf("DOWNLOADING", "QUEUED", "PAUSED") }
    }

    val tabs = listOf("Découvrir", "Archive.org", "Favoris", "Hors ligne", "Sources RSS")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("podcasts_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Podcasts & Histoires", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("الـبودكاست والقصص الإسلامية · ${formatStorage(bytesUsed)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            if (audioState.isPodcast) {
                IconButton(onClick = { showPlayerSheet = true }, modifier = Modifier.testTag("podcast_open_player_btn")) {
                    Icon(Icons.Filled.Podcasts, contentDescription = "Ouvrir le lecteur audio", tint = MaterialTheme.colorScheme.primary)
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
            // 0: Découvrir / Bibliothèque
            0 -> LazyColumn(
                contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 110.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Rechercher titre, auteur, sujet...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("podcast_search_input")
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = kidsOnly,
                                onClick = { kidsOnly = !kidsOnly },
                                leadingIcon = { Icon(Icons.Filled.ChildCare, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text("Enfants") },
                                modifier = Modifier.testTag("podcast_kids_filter")
                            )
                        }
                        items(listOf("all" to "Toutes", "ar" to "العربية", "fr" to "FR", "en" to "EN")) { (code, lbl) ->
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
                            FilterChip(selected = selectedCat == "all", onClick = { selectedCat = "all" }, label = { Text("Toutes catégories") })
                        }
                        items(PodcastCatalog.categories, key = { it.id }) { cat ->
                            FilterChip(
                                selected = selectedCat == cat.id,
                                onClick = { selectedCat = cat.id },
                                label = { Text(if (settings.language.code == "ar") cat.labelAr else cat.labelFr) }
                            )
                        }
                    }
                }

                if (continueListening.isNotEmpty()) {
                    item { Text("Continuer l'écoute", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                    items(continueListening, key = { "cont_${it.id}" }) { ep ->
                        EpisodeCard(
                            ep = ep,
                            isCurrent = audioState.activeEpisodeId == ep.id,
                            isPlaying = audioState.activeEpisodeId == ep.id && audioState.isPlaying,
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
                                Text("Aucun faux catalogue affiché", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(
                                    "Bismillah ne fabrique pas d'épisodes fictifs. Chargez des collections audio publiques depuis Archive.org ou ajoutez un flux RSS officiel (Muslim Central, SeekersGuidance, Yaqeen, histoires arabes الفصحى).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { selectedTab = 1 }) { Text("Explorer Archive.org") }
                                    OutlinedButton(onClick = { selectedTab = 4 }) { Text("Ajouter un RSS") }
                                }
                            }
                        }
                    }
                } else {
                    item { Text("Épisodes (${filteredEpisodes.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                    items(filteredEpisodes, key = { it.id }) { ep ->
                        EpisodeCard(
                            ep = ep,
                            isCurrent = audioState.activeEpisodeId == ep.id,
                            isPlaying = audioState.activeEpisodeId == ep.id && audioState.isPlaying,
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
                        "Recherche officielle API Internet Archive (sans scraping). Vérifiez la licence affichée sur chaque collection.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = archiveQuery,
                            onValueChange = { archiveQuery = it },
                            placeholder = { Text("Ex. قصص الأنبياء, Sira, Stories...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("archive_search_input")
                        )
                        Button(
                            onClick = { viewModel.searchArchiveAudio(archiveQuery) },
                            enabled = !isArchiveLoading,
                            modifier = Modifier.testTag("archive_search_btn")
                        ) {
                            Icon(Icons.Filled.Search, contentDescription = "Rechercher")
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
                                label = { Text(if (settings.language.code == "ar") preset.labelAr else preset.labelFr) }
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
                        onImport = {
                            viewModel.importArchiveCollection(item)
                            selectedTab = 0
                        }
                    )
                }
            }

            // 2: Favoris
            2 -> LazyColumn(
                contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 110.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (favoriteEpisodes.isEmpty()) {
                    item { Text("Aucun épisode favori pour le moment.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                } else {
                    items(favoriteEpisodes, key = { it.id }) { ep ->
                        EpisodeCard(
                            ep = ep,
                            isCurrent = audioState.activeEpisodeId == ep.id,
                            isPlaying = audioState.activeEpisodeId == ep.id && audioState.isPlaying,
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

            // 3: Mes téléchargements / Hors ligne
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
                                Text("Mes téléchargements audio", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("Espace utilisé : ${formatStorage(bytesUsed)}", style = MaterialTheme.typography.bodySmall)
                            }
                            Text(if (settings.wifiOnlyDownloads) "Wi-Fi seul" else "Tous réseaux", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                if (downloadedEpisodes.isEmpty()) {
                    item { Text("Aucun épisode téléchargé hors ligne.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                } else {
                    items(downloadedEpisodes, key = { it.id }) { ep ->
                        EpisodeCard(
                            ep = ep,
                            isCurrent = audioState.activeEpisodeId == ep.id,
                            isPlaying = audioState.activeEpisodeId == ep.id && audioState.isPlaying,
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

            // 4: Sources RSS officielles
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
                                Text("Ajouter un flux RSS officiel (HTTPS)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            OutlinedTextField(
                                value = rssUrlInput,
                                onValueChange = { rssUrlInput = it },
                                label = { Text("URL du flux RSS (.xml)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("rss_url_input")
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("ar" to "AR", "fr" to "FR", "en" to "EN").forEach { (c, l) ->
                                    FilterChip(selected = rssLangInput == c, onClick = { rssLangInput = c }, label = { Text(l) })
                                }
                                listOf("podcast" to "Podcast", "documented" to "Historique", "educational" to "Éducatif").forEach { (k, l) ->
                                    FilterChip(selected = rssKindInput == k, onClick = { rssKindInput = k }, label = { Text(l) })
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Adapté aux enfants", style = MaterialTheme.typography.bodySmall)
                                Switch(checked = rssKidsInput, onCheckedChange = { rssKidsInput = it })
                            }
                            Button(
                                onClick = {
                                    viewModel.syncRssFeed(rssUrlInput, rssCatInput, rssLangInput, rssKidsInput, rssKindInput)
                                    rssUrlInput = ""
                                },
                                enabled = rssUrlInput.isNotBlank() && !isArchiveLoading,
                                modifier = Modifier.fillMaxWidth().testTag("rss_add_btn")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Synchroniser le flux RSS")
                            }
                        }
                    }
                }
                item {
                    Text("Où trouver des flux RSS légaux ?", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                items(PodcastCatalog.rssGuideSources, key = { it.first }) { (name, info) ->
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
                    item { Text("Flux enregistrés (${feeds.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
                    items(feeds, key = { it.id }) { feed ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(feed.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text("${feed.author} · ${feed.provenance}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(feed.license, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(onClick = { viewModel.deletePodcastFeed(feed.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Supprimer ce flux")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirmed local file deletion dialog (never deletes silently)
    deleteConfirmEp?.let { ep ->
        AlertDialog(
            onDismissRequest = { deleteConfirmEp = null },
            title = { Text("Supprimer le fichier hors ligne ?") },
            text = { Text("« ${ep.title} » sera retiré du stockage local (${formatStorage(ep.localSizeBytes)}). Les favoris et la position de lecture sont conservés.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deletePodcastLocalFile(ep.id)
                    deleteConfirmEp = null
                }) { Text("Supprimer", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmEp = null }) { Text("Annuler") }
            }
        )
    }

    // Integrated full podcast player bottom sheet
    if (showPlayerSheet) {
        val activeEp = episodes.find { it.id == audioState.activeEpisodeId }
        ModalBottomSheet(onDismissRequest = { showPlayerSheet = false }) {
            PodcastPlayerSheetContent(
                ep = activeEp,
                audioState = audioState,
                viewModel = viewModel,
                onShare = { text ->
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    runCatching { context.startActivity(Intent.createChooser(send, "Partager")) }
                }
            )
        }
    }
}

@Composable
private fun EpisodeCard(
    ep: PodcastEpisodeEntity,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onPlay: () -> Unit,
    onQueue: () -> Unit,
    onFavorite: () -> Unit,
    onDownload: () -> Unit,
    onDeleteLocal: () -> Unit,
    onOpenPlayer: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { if (isCurrent) onOpenPlayer() else onPlay() },
        shape = RoundedCornerShape(16.dp),
        color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(if (isCurrent) 1.2.dp else 0.6.dp, if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(ep.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text("${ep.author} · ${ep.language.uppercase()} · ${formatDuration(ep.durationSec)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onPlay) {
                    Icon(if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = if (isPlaying) "Pause" else "Écouter", tint = MaterialTheme.colorScheme.primary)
                }
            }
            if (ep.description.isNotBlank()) {
                Text(ep.description, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                ProvenancePill(text = PodcastCatalog.contentKindLabel(ep.contentKind))
                if (ep.isKidsSafe) ProvenancePill(text = "Enfants")
                if (ep.isDownloaded) ProvenancePill(text = "Hors ligne")
            }
            if (ep.downloadStatus == "DOWNLOADING") {
                LinearProgressIndicator(progress = { ep.downloadProgress / 100f }, modifier = Modifier.fillMaxWidth())
            }
            if (ep.errorMessage != null && ep.downloadStatus in listOf("ERROR", "PAUSED")) {
                Text(ep.errorMessage, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(ep.provenance, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row {
                    IconButton(onClick = onQueue) {
                        Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = "Ajouter à la file")
                    }
                    IconButton(onClick = onFavorite) {
                        Icon(if (ep.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, contentDescription = "Favori")
                    }
                    if (ep.isDownloaded) {
                        IconButton(onClick = onDeleteLocal) {
                            Icon(Icons.Filled.DownloadDone, contentDescription = "Supprimer le fichier hors ligne", tint = MaterialTheme.colorScheme.primary)
                        }
                    } else {
                        IconButton(onClick = onDownload) {
                            Icon(Icons.Filled.CloudDownload, contentDescription = "Télécharger hors ligne")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArchiveItemCard(item: ArchiveAudioItem, onImport: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text("${item.creator} · ${item.language.uppercase()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            if (item.description.isNotBlank()) {
                Text(item.description, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Text("Licence : ${item.licenseUrl}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            OutlinedButton(onClick = onImport, modifier = Modifier.align(Alignment.End)) {
                Text("Charger les épisodes audio")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PodcastPlayerSheetContent(
    ep: PodcastEpisodeEntity?,
    audioState: AudioPlaybackState,
    viewModel: RafiqViewModel,
    onShare: (String) -> Unit,
) {
    var showTranscript by remember { mutableStateOf(false) }
    var bookmarkNote by remember { mutableStateOf("") }
    val cues = remember(ep?.transcriptText) {
        val raw = ep?.transcriptText.orEmpty()
        if (raw.contains("-->")) PodcastRssParser.parseSrtOrVtt(raw) else emptyList()
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(audioState.title.ifBlank { "Aucun épisode actif" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(audioState.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        val dur = audioState.durationMs.coerceAtLeast(1L).toFloat()
        Slider(
            value = audioState.positionMs.toFloat().coerceIn(0f, dur),
            onValueChange = { viewModel.audio.seekTo(it.toLong()) },
            valueRange = 0f..dur
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatDuration((audioState.positionMs / 1000L).toInt()), style = MaterialTheme.typography.labelSmall)
            Text(formatDuration((audioState.durationMs / 1000L).toInt()), style = MaterialTheme.typography.labelSmall)
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { viewModel.audio.skipPrevious() }) { Icon(Icons.Filled.SkipPrevious, contentDescription = "Précédent") }
            IconButton(onClick = { viewModel.audio.seekBy(-15_000L) }) { Icon(Icons.Filled.Replay10, contentDescription = "Reculer 15s") }
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(56.dp).clickable { viewModel.audio.togglePlayPause() }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (audioState.isPlaying) "Pause" else "Lecture",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
            IconButton(onClick = { viewModel.audio.seekBy(15_000L) }) { Icon(Icons.Filled.Forward10, contentDescription = "Avancer 15s") }
            IconButton(onClick = { viewModel.audio.skipNext() }) { Icon(Icons.Filled.SkipNext, contentDescription = "Suivant") }
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { spd ->
                FilterChip(
                    selected = audioState.playbackSpeed == spd,
                    onClick = { viewModel.setPlaybackSpeed(spd) },
                    label = { Text("${spd}x") }
                )
            }
            listOf(0 to "Minuteur Off", 15 to "15m", 30 to "30m", 60 to "60m").forEach { (min, lbl) ->
                FilterChip(
                    selected = (min == 0 && audioState.sleepTimerRemainingSec == 0) ||
                        (min > 0 && audioState.sleepTimerRemainingSec in ((min - 1) * 60)..(min * 60)),
                    onClick = { viewModel.audio.setSleepTimer(min) },
                    label = { Text(lbl) }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { showTranscript = !showTranscript }) {
                Icon(Icons.Filled.Subtitles, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Transcription")
            }
            OutlinedButton(onClick = {
                val txt = "${audioState.title}\n${audioState.subtitle}\nSource : ${ep?.provenance.orEmpty()}"
                onShare(txt)
            }) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Partager")
            }
            IconButton(onClick = { viewModel.audio.stopAndClear() }) {
                Icon(Icons.Filled.StopCircle, contentDescription = "Arrêter")
            }
        }

        if (ep != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = bookmarkNote,
                    onValueChange = { bookmarkNote = it },
                    placeholder = { Text("Marque-page à ${formatDuration((audioState.positionMs / 1000L).toInt())}") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = {
                    viewModel.addPodcastBookmark(ep.id, audioState.positionMs, bookmarkNote.ifBlank { "Repère audio" })
                    bookmarkNote = ""
                }) {
                    Icon(Icons.Filled.BookmarkAdd, contentDescription = "Ajouter marque-page")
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
                                    "${formatDuration((cue.startMs / 1000L).toInt())} · ${cue.text}",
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
                            "Aucune transcription fournie par la source. Bismillah n'invente pas de transcription attribuée à l'auteur.",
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

private fun formatStorage(bytes: Long): String {
    if (bytes <= 0L) return "0 Mo"
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb < 1.0) "${bytes / 1024} Ko" else String.format(Locale.US, "%.1f Mo", mb)
}
