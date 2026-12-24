package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.QuranCatalog
import com.example.data.local.AyahEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.CollectionEntity
import com.example.data.local.SurahEntity
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.ui.components.ArabicQuranText
import com.example.ui.components.toArabicIndicDigits
import com.example.ui.theme.AmiriFontFamily

@Composable
fun QuranHubScreen(
    surahs: List<SurahEntity>,
    bookmarks: List<BookmarkEntity>,
    collections: List<CollectionEntity>,
    searchResults: List<AyahEntity>,
    settings: UserSettings,
    onSearch: (String) -> Unit,
    onOpenSurah: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onPlaySurah: (surahNumber: Int) -> Unit,
    onDownloadSurah: (surahNumber: Int) -> Unit,
    onCreateCollection: (title: String, desc: String) -> Unit,
    onDeleteCollection: (Long) -> Unit,
    onRemoveBookmark: (Int, Int) -> Unit,
    onUpdateRepeat: (target: Int, pauseSec: Int) -> Unit = { _, _ -> },
    onSaveHifzReviews: (String) -> Unit = {},
) {
    val s = LocalStrings.current
    var query by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showNewCollectionDialog by remember { mutableStateOf(false) }

    LaunchedEffect(query) {
        if (query.isNotBlank()) onSearch(query)
    }

    val filteredSurahs = remember(surahs, query) {
        if (query.isBlank()) surahs
        else {
            val q = query.trim().lowercase()
            surahs.filter {
                it.nameLatin.lowercase().contains(q) ||
                    it.nameArabic.contains(query.trim()) ||
                    it.meaningFr.lowercase().contains(q) ||
                    it.meaningEn.lowercase().contains(q) ||
                    it.number.toString() == q
            }
        }
    }

    var selectedSpace by remember { mutableIntStateOf(0) } // 0=Reading, 1=Listening, 2=Hifz, 3=Review, 4=Reflection
    val reviewEntries = remember(settings.hifzReviewJson) {
        com.example.domain.QuranReviewScheduler.decode(settings.hifzReviewJson)
    }
    val spaces = remember(settings.language) {
        when (settings.language) {
            AppLanguage.AR -> listOf("القراءة", "الاستماع", "الحفظ", "المراجعة", "التدبر")
            AppLanguage.EN -> listOf("Reading", "Listening", "Hifz", "Review", "Tafsir")
            AppLanguage.FR -> listOf("Lecture", "Écoute", "Hifz", "Révision", "Tadabbur")
        }
    }
    val tabs = listOf(s.tabSurahs, s.tabJuz, s.tabBookmarks, s.tabCollections)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = s.quranTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quran_search_input"),
                placeholder = { Text(s.searchQuranHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = s.close)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
            )
        }

        if (query.isBlank()) {
            androidx.compose.foundation.lazy.LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(spaces.size) { idx ->
                    FilterChip(
                        selected = selectedSpace == idx,
                        onClick = { selectedSpace = idx },
                        label = { Text(spaces[idx], maxLines = 1) },
                        modifier = Modifier.testTag("quran_space_$idx")
                    )
                }
            }
            if (selectedSpace == 0) {
                PrimaryTabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.testTag("quran_tab_$idx")
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (query.isNotBlank()) {
                if (filteredSurahs.isNotEmpty()) {
                    item {
                        Text(
                            text = "${s.tabSurahs} (${filteredSurahs.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(filteredSurahs, key = { "sr_${it.number}" }) { surah ->
                        SurahListRow(
                            surah = surah,
                            lang = settings.language,
                            onClick = { onOpenSurah(surah.number, 1) },
                            onPlay = { onPlaySurah(surah.number) },
                            onDownload = { onDownloadSurah(surah.number) }
                        )
                    }
                }
                if (searchResults.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "${s.versesCount} (${searchResults.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(searchResults, key = { "ay_${it.surahNumber}_${it.ayahNumber}" }) { ayah ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenSurah(ayah.surahNumber, ayah.ayahNumber) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                val meta = QuranCatalog.surahByNumber(ayah.surahNumber)
                                Text(
                                    text = "${meta?.nameLatin ?: ""} · ${ayah.surahNumber}:${ayah.ayahNumber}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                ArabicQuranText(text = ayah.textUthmani, ayahNumber = ayah.ayahNumber, fontSizeOverrideSp = 22f)
                                Text(
                                    text = if (settings.language == AppLanguage.EN) ayah.translationEn else ayah.translationFr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                if (filteredSurahs.isEmpty() && searchResults.isEmpty()) {
                    item {
                        Text(
                            text = "0 results in offline cache. Download full Surahs for complete Arabic/FR/EN search.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            } else if (selectedSpace == 1) {
                // Listening space: quick audio playback + reciters + repeat settings
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = when (settings.language) {
                                    AppLanguage.AR -> "الاستماع والتلاوات"
                                    AppLanguage.EN -> "Audio Listening"
                                    AppLanguage.FR -> "Écoute & Récitateurs"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (settings.language) {
                                    AppLanguage.AR -> "التكرار: ${if (settings.quranRepeatTarget == 0) "∞" else "${settings.quranRepeatTarget}×"} · الوقفة: ${settings.quranRepeatPauseSec}ث"
                                    AppLanguage.EN -> "Repeat: ${if (settings.quranRepeatTarget == 0) "∞" else "${settings.quranRepeatTarget}×"} · Pause: ${settings.quranRepeatPauseSec}s"
                                    AppLanguage.FR -> "Répétition : ${if (settings.quranRepeatTarget == 0) "∞" else "${settings.quranRepeatTarget}×"} · Pause : ${settings.quranRepeatPauseSec}s"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(onClick = { onPlaySurah(settings.lastSurah) }) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    when (settings.language) {
                                        AppLanguage.AR -> "تشغيل آخر سورة"
                                        AppLanguage.EN -> "Play last Surah"
                                        AppLanguage.FR -> "Lire la dernière sourate"
                                    }
                                )
                            }
                        }
                    }
                }
                items(surahs, key = { "listen_${it.number}" }) { surah ->
                    SurahListRow(
                        surah = surah,
                        lang = settings.language,
                        onClick = { onPlaySurah(surah.number) },
                        onPlay = { onPlaySurah(surah.number) },
                        onDownload = { onDownloadSurah(surah.number) }
                    )
                }
            } else if (selectedSpace == 2) {
                item {
                    QuranHifzStudioPanel(
                        surahs = surahs,
                        activeSurahNumber = settings.lastSurah,
                        sampleVerseArabic = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ الرَّحْمَٰنِ الرَّحِيمِ",
                        lang = settings.language,
                        reviewEntries = reviewEntries,
                        repeatTarget = settings.quranRepeatTarget,
                        repeatPauseSec = settings.quranRepeatPauseSec,
                        onPlaySurah = onPlaySurah,
                        onOpenSurah = onOpenSurah,
                        onUpdateRepeat = onUpdateRepeat,
                        onSaveReviewEntries = { list ->
                            onSaveHifzReviews(com.example.domain.QuranReviewScheduler.encode(list))
                        }
                    )
                }
            } else if (selectedSpace == 3) {
                item {
                    QuranReviewDashboardPanel(
                        reviewEntries = reviewEntries,
                        pagesReadToday = settings.pagesReadToday,
                        totalPagesRead = settings.totalPagesRead,
                        lang = settings.language,
                        onOpenSurah = onOpenSurah,
                        onGradeEntry = { entry, quality ->
                            val updated = com.example.domain.QuranReviewScheduler.scheduleNext(entry, quality)
                            val nextList = reviewEntries.filterNot { it.key == entry.key } + updated
                            onSaveHifzReviews(com.example.domain.QuranReviewScheduler.encode(nextList))
                        }
                    )
                }
            } else if (selectedSpace == 4) {
                item {
                    QuranReflectionAndTajwidPanel(
                        lang = settings.language,
                        activeRiwayaId = settings.activeRiwayaId
                    )
                }
            } else {
                when (selectedTab) {
                    0 -> {
                        items(surahs, key = { it.number }) { surah ->
                            SurahListRow(
                                surah = surah,
                                lang = settings.language,
                                onClick = { onOpenSurah(surah.number, 1) },
                                onPlay = { onPlaySurah(surah.number) },
                                onDownload = { onDownloadSurah(surah.number) }
                            )
                        }
                    }
                    1 -> {
                        val juzItems = (1..30).toList()
                        items(juzItems, key = { "juz_$it" }) { juz ->
                            val firstSurah = surahs.firstOrNull { it.startJuz >= juz }
                                ?: surahs.lastOrNull()
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { if (firstSurah != null) onOpenSurah(firstSurah.number, 1) },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = "${s.juzLabel} $juz",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${s.hizbLabel} ${juz * 2 - 1} – ${juz * 2} · ${firstSurah?.nameLatin ?: ""}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "الجزء ${juz.toArabicIndicDigits()}",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 20.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                    2 -> {
                        if (bookmarks.isEmpty()) {
                            item {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow
                                ) {
                                    Column(
                                        modifier = Modifier.padding(28.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            Icons.Filled.Bookmark,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                            modifier = Modifier.size(40.dp)
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = "No bookmarks yet. Tap any verse in the reader to save it.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            items(bookmarks, key = { "bm_${it.surahNumber}_${it.ayahNumber}" }) { bm ->
                                val meta = QuranCatalog.surahByNumber(bm.surahNumber)
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenSurah(bm.surahNumber, bm.ayahNumber) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${meta?.nameLatin ?: "Surah"} · ${bm.surahNumber}:${bm.ayahNumber}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = bm.label,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        IconButton(onClick = { onRemoveBookmark(bm.surahNumber, bm.ayahNumber) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = s.delete)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    3 -> {
                        item {
                            Button(
                                onClick = { showNewCollectionDialog = true },
                                modifier = Modifier.fillMaxWidth().testTag("new_collection_btn"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(s.addToCollection)
                            }
                        }
                        items(collections, key = { "col_${it.id}" }) { col ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(col.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        if (col.description.isNotBlank()) {
                                            Text(col.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    IconButton(onClick = { onDeleteCollection(col.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = s.delete)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewCollectionDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewCollectionDialog = false },
            title = { Text(s.addToCollection) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank()) onCreateCollection(title, desc)
                    showNewCollectionDialog = false
                }) { Text(s.save) }
            },
            dismissButton = {
                TextButton(onClick = { showNewCollectionDialog = false }) { Text(s.cancelBtn) }
            }
        )
    }
}

@Composable
private fun SurahListRow(
    surah: SurahEntity,
    lang: AppLanguage,
    onClick: () -> Unit,
    onPlay: () -> Unit,
    onDownload: () -> Unit,
) {
    val s = LocalStrings.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("surah_row_${surah.number}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = surah.number.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = surah.nameLatin,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val meaning = when (lang) {
                    AppLanguage.EN -> surah.meaningEn
                    else -> surah.meaningFr
                }
                val rev = if (surah.revelationType == "meccan") s.mechan else s.medinan
                Text(
                    text = "$meaning · $rev · ${surah.ayahCount} ${s.versesCount} · p.${surah.startPage}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = surah.nameArabic,
                fontFamily = AmiriFontFamily,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            IconButton(onClick = onPlay, modifier = Modifier.testTag("play_surah_${surah.number}")) {
                Icon(Icons.Filled.PlayArrow, contentDescription = s.play, tint = MaterialTheme.colorScheme.primary)
            }
            if (surah.isOfflineCached) {
                Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = s.offlineReady,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else {
                IconButton(onClick = onDownload, modifier = Modifier.testTag("dl_surah_${surah.number}")) {
                    Icon(
                        Icons.Filled.CloudDownload,
                        contentDescription = s.download,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
