package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.catalog.QuranCatalog
import com.example.data.local.AyahEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.CollectionEntity
import com.example.data.preferences.UserSettings
import com.example.i18n.LocalStrings
import com.example.service.AudioPlaybackState
import com.example.ui.RafiqViewModel
import com.example.ui.components.ArabicQuranText
import com.example.ui.components.ProvenancePill
import com.example.ui.components.toArabicIndicDigits
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.LocalReadingVisuals
import com.example.ui.theme.MushafBorderGold
import com.example.ui.theme.MushafPaperNight
import com.example.ui.theme.MushafPaperWarm

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuranReaderScreen(
    surahNumber: Int,
    initialAyah: Int,
    viewModel: RafiqViewModel,
    settings: UserSettings,
    audioState: AudioPlaybackState,
    bookmarks: List<BookmarkEntity>,
    collections: List<CollectionEntity>,
    onBack: () -> Unit,
    onOpenAudioPlayer: () -> Unit,
) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    val context = LocalContext.current
    val visuals = LocalReadingVisuals.current
    val surah = QuranCatalog.surahByNumber(surahNumber) ?: QuranCatalog.allSurahs.first()

    val ayahs by viewModel.observeAyahsForSurah(surahNumber).collectAsStateWithLifecycle(initialValue = emptyList())
    val isFetching by viewModel.isFetchingSurah.collectAsStateWithLifecycle()
    val fetchError by viewModel.surahFetchError.collectAsStateWithLifecycle()

    var mushafMode by remember { mutableStateOf(false) }
    var selectedAyah by remember { mutableStateOf<AyahEntity?>(null) }
    var showTafsirFor by remember { mutableStateOf<AyahEntity?>(null) }
    var showNoteFor by remember { mutableStateOf<AyahEntity?>(null) }
    var showReportFor by remember { mutableStateOf<AyahEntity?>(null) }
    var showCollectionPickerFor by remember { mutableStateOf<AyahEntity?>(null) }
    var hideTextForMemorization by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    // Track last reading position
    LaunchedEffect(surahNumber, initialAyah) {
        viewModel.markReadingProgress(surahNumber, initialAyah, surah.startPage)
    }

    // Auto-scroll when ayah-by-ayah audio sync advances
    LaunchedEffect(audioState.currentAyahNumber, audioState.surahNumber, settings.autoScrollAudio) {
        if (settings.autoScrollAudio && audioState.surahNumber == surahNumber && audioState.currentAyahNumber > 0) {
            val idx = ayahs.indexOfFirst { it.ayahNumber == audioState.currentAyahNumber }
            if (idx >= 0) {
                listState.animateScrollToItem((idx + 1).coerceAtLeast(0))
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top reader bar
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 2.dp
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("reader_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${surah.number}. ${surah.nameLatin} · ${surah.nameArabic}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = "${s.juzLabel} ${surah.startJuz} · ${s.hizbLabel} ${surah.startHizb} · ${s.pageLabel} ${surah.startPage} · ${surah.ayahCount} ${s.versesCount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { viewModel.setTajwidColors(!settings.tajwidColorsEnabled) },
                        modifier = Modifier.testTag("reader_tajwid_toggle")
                    ) {
                        Icon(
                            Icons.Filled.Palette,
                            contentDescription = s.tajwid,
                            tint = if (settings.tajwidColorsEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            viewModel.audio.playSurah(surahNumber, settings.activeReciterId)
                            onOpenAudioPlayer()
                        },
                        modifier = Modifier.testTag("reader_play_surah_btn")
                    ) {
                        Icon(Icons.Filled.GraphicEq, contentDescription = s.audioPlayer, tint = MaterialTheme.colorScheme.primary)
                    }
                }

                // Controls row: Mushaf vs Interactive, FR/EN translation toggles, Font Zoom
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = !mushafMode,
                        onClick = { mushafMode = false },
                        label = { Text(s.modeInteractive) },
                        modifier = Modifier.testTag("mode_interactive_chip")
                    )
                    FilterChip(
                        selected = mushafMode,
                        onClick = { mushafMode = true },
                        label = { Text(s.modeMushaf) },
                        modifier = Modifier.testTag("mode_mushaf_chip")
                    )
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { viewModel.setArabicFontSize(settings.arabicFontSizeSp - 2f) }) {
                        Icon(Icons.Filled.ZoomOut, contentDescription = "Smaller Arabic")
                    }
                    IconButton(onClick = { viewModel.setArabicFontSize(settings.arabicFontSizeSp + 2f) }) {
                        Icon(Icons.Filled.ZoomIn, contentDescription = "Larger Arabic")
                    }
                }
            }
        }

        // Translation / Memorization bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!mushafMode) {
                FilterChip(
                    selected = settings.showTranslationFr,
                    onClick = { viewModel.setShowTranslationFr(!settings.showTranslationFr) },
                    label = { Text("FR") }
                )
                FilterChip(
                    selected = settings.showTranslationEn,
                    onClick = { viewModel.setShowTranslationEn(!settings.showTranslationEn) },
                    label = { Text("EN") }
                )
            }
            FilterChip(
                selected = hideTextForMemorization,
                onClick = { hideTextForMemorization = !hideTextForMemorization },
                label = { Text(s.memorization) }
            )
            Spacer(Modifier.weight(1f))
            ProvenancePill(text = if (ayahs.size >= surah.ayahCount) s.offlineReady else "${ayahs.size}/${surah.ayahCount}")
        }

        // Download prompt if Surah not yet fully cached
        if (ayahs.size < surah.ayahCount) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (fetchError != null) fetchError!! else s.onlineRequired,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Button(
                        onClick = { viewModel.fetchFullSurah(surahNumber) },
                        enabled = !isFetching,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("fetch_full_surah_btn")
                    ) {
                        if (isFetching) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text(s.fetching)
                        } else {
                            Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(s.fetchSurah)
                        }
                    }
                }
            }
        }

        // Main Reading Area
        if (mushafMode) {
            // Ornate Madani Mushaf continuous RTL page layout
            val paperColor = if (visuals.isDark) MushafPaperNight else MushafPaperWarm
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = paperColor,
                    border = BorderStroke(1.8.dp, MushafBorderGold)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Decorative Surah Header Frame
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, MushafBorderGold)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "سُورَةُ ${surah.nameArabic}",
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${surah.nameLatin} · ${surah.ayahCount} ${s.versesCount} · ${s.pageLabel} ${surah.startPage}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (surahNumber != 1 && surahNumber != 9) {
                            Spacer(Modifier.height(14.dp))
                            ArabicQuranText(
                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                textAlign = TextAlign.Center,
                                fontSizeOverrideSp = (settings.arabicFontSizeSp * 0.9f)
                            )
                        }

                        Spacer(Modifier.height(16.dp))
                        val combined = ayahs.joinToString("  ") { a ->
                            if (hideTextForMemorization) "﴿${a.ayahNumber.toArabicIndicDigits()}﴾  ••••••"
                            else "${a.textUthmani} ﴿${a.ayahNumber.toArabicIndicDigits()}﴾"
                        }
                        if (combined.isNotBlank()) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                ArabicQuranText(
                                    text = combined,
                                    tajwidEnabled = settings.tajwidColorsEnabled,
                                    textAlign = TextAlign.Justify
                                )
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        Text(
                            text = "— ${s.pageLabel} ${surah.startPage.toArabicIndicDigits()} —",
                            fontFamily = AmiriFontFamily,
                            fontSize = 15.sp,
                            color = MushafBorderGold
                        )
                    }
                }
                Spacer(Modifier.height(84.dp))
            }
        } else {
            // Interactive Verse-by-Verse Mode
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Basmala header (except Al-Fatihah where it is ayah 1, and At-Tawbah)
                if (surahNumber != 1 && surahNumber != 9) {
                    item {
                        ArabicQuranText(
                            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                            textAlign = TextAlign.Center,
                            fontSizeOverrideSp = 24f,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }

                items(ayahs, key = { it.globalNumber }) { ayah ->
                    val isCurrentlyPlaying = audioState.surahNumber == surahNumber &&
                        audioState.currentAyahNumber == ayah.ayahNumber &&
                        audioState.isPlaying
                    val isSaved = bookmarks.any { it.surahNumber == ayah.surahNumber && it.ayahNumber == ayah.ayahNumber }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedAyah = ayah
                                viewModel.markReadingProgress(ayah.surahNumber, ayah.ayahNumber, ayah.page)
                            }
                            .testTag("ayah_card_${ayah.ayahNumber}"),
                        shape = RoundedCornerShape(18.dp),
                        color = if (isCurrentlyPlaying) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                        else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            width = if (isCurrentlyPlaying) 1.5.dp else 0.6.dp,
                            color = if (isCurrentlyPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isCurrentlyPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "${ayah.surahNumber}:${ayah.ayahNumber}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCurrentlyPlaying) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            viewModel.audio.playAyahQueue(ayah.surahNumber, ayah.ayahNumber, surah.ayahCount, settings.activeReciterId)
                                        },
                                        modifier = Modifier.testTag("play_ayah_${ayah.ayahNumber}")
                                    ) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = s.listenAyah, tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(
                                        onClick = { showTafsirFor = ayah },
                                        modifier = Modifier.testTag("tafsir_ayah_${ayah.ayahNumber}")
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = s.viewTafsir, tint = MaterialTheme.colorScheme.secondary)
                                    }
                                    IconButton(
                                        onClick = {
                                            viewModel.toggleBookmark(ayah.surahNumber, ayah.ayahNumber, "${surah.nameLatin} ${ayah.surahNumber}:${ayah.ayahNumber}", isSaved)
                                        }
                                    ) {
                                        Icon(
                                            if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                            contentDescription = s.bookmark,
                                            tint = if (isSaved) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            if (hideTextForMemorization) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { selectedAyah = ayah }
                                        .padding(18.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "••• (${s.memorization} — tap to reveal) •••",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                ArabicQuranText(
                                    text = ayah.textUthmani,
                                    ayahNumber = ayah.ayahNumber,
                                    tajwidEnabled = settings.tajwidColorsEnabled
                                )
                            }

                            if (settings.showTranslationFr && ayah.translationFr.isNotBlank()) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                Text(
                                    text = ayah.translationFr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (settings.showTranslationEn && ayah.translationEn.isNotBlank()) {
                                Text(
                                    text = ayah.translationEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Contextual Ayah Actions Bottom Sheet
    selectedAyah?.let { ayah ->
        val isSaved = bookmarks.any { it.surahNumber == ayah.surahNumber && it.ayahNumber == ayah.ayahNumber }
        ModalBottomSheet(onDismissRequest = { selectedAyah = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${surah.nameLatin} (${surah.nameArabic}) · ${ayah.surahNumber}:${ayah.ayahNumber}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                ArabicQuranText(text = ayah.textUthmani, ayahNumber = ayah.ayahNumber, fontSizeOverrideSp = 22f)
                HorizontalDivider()
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ActionPill(Icons.Filled.PlayArrow, s.listenAyah) {
                        viewModel.audio.playAyahQueue(ayah.surahNumber, ayah.ayahNumber, surah.ayahCount, settings.activeReciterId)
                        selectedAyah = null
                    }
                    ActionPill(Icons.Filled.Repeat, s.repeatAyah) {
                        viewModel.audio.playAyahQueue(ayah.surahNumber, ayah.ayahNumber, ayah.ayahNumber, settings.activeReciterId)
                        selectedAyah = null
                    }
                    ActionPill(Icons.AutoMirrored.Filled.MenuBook, s.viewTafsir) {
                        showTafsirFor = ayah
                        selectedAyah = null
                    }
                    ActionPill(Icons.Filled.ContentCopy, s.copy) {
                        val copyStr = "${ayah.textUthmani}\n\n${ayah.translationFr}\n— ${surah.nameLatin} ${ayah.surahNumber}:${ayah.ayahNumber}"
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Quran", copyStr))
                        viewModel.showMessage(s.copiedMsg)
                        selectedAyah = null
                    }
                    ActionPill(Icons.Filled.Share, s.share) {
                        val shareStr = "${ayah.textUthmani}\n\n${ayah.translationFr}\n— Coran ${surah.nameLatin} ${ayah.surahNumber}:${ayah.ayahNumber}"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareStr)
                        }
                        context.startActivity(Intent.createChooser(intent, s.share))
                        selectedAyah = null
                    }
                    ActionPill(if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder, if (isSaved) s.bookmarked else s.bookmark) {
                        viewModel.toggleBookmark(ayah.surahNumber, ayah.ayahNumber, "${surah.nameLatin} ${ayah.surahNumber}:${ayah.ayahNumber}", isSaved)
                        selectedAyah = null
                    }
                    ActionPill(Icons.Filled.EditNote, s.addNote) {
                        showNoteFor = ayah
                        selectedAyah = null
                    }
                    ActionPill(Icons.Filled.Folder, s.addToCollection) {
                        showCollectionPickerFor = ayah
                        selectedAyah = null
                    }
                    ActionPill(Icons.Filled.RecordVoiceOver, s.memorize) {
                        viewModel.updateMemorization(surahNumber, ayah.ayahNumber, surah.ayahCount, 2)
                        viewModel.showMessage("Memorization updated: ${ayah.ayahNumber}/${surah.ayahCount}")
                        selectedAyah = null
                    }
                    ActionPill(Icons.Filled.Flag, s.reportError) {
                        showReportFor = ayah
                        selectedAyah = null
                    }
                }
                Text(
                    text = "${s.provenance}: ${ayah.source} · ${ayah.edition} · ${ayah.verifiedAt}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    // Tafsir Comparison Sheet (Strictly separate per scholar — never merged or AI-generated)
    showTafsirFor?.let { ayah ->
        ModalBottomSheet(onDismissRequest = { showTafsirFor = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${s.tafsirComparison} · ${surah.nameLatin} ${ayah.surahNumber}:${ayah.ayahNumber}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                ) {
                    Text(
                        text = s.tafsirDisclaimer,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                ArabicQuranText(text = ayah.textUthmani, ayahNumber = ayah.ayahNumber, fontSizeOverrideSp = 22f)

                TafsirAuthorCard("التفسير الميسر · At-Tafsir al-Muyassar", ayah.tafsirMuyassar.ifBlank { "Téléchargez la sourate complète pour afficher ce tafsir." })
                if (ayah.tafsirIbnKathir.isNotBlank()) {
                    TafsirAuthorCard("تفسير ابن كثير · Tafsir Ibn Kathir", ayah.tafsirIbnKathir)
                }
                if (ayah.tafsirSadi.isNotBlank()) {
                    TafsirAuthorCard("تيسير الكريم الرحمن · Tafsir As-Sa'di", ayah.tafsirSadi)
                }
                if (ayah.tafsirJalalayn.isNotBlank()) {
                    TafsirAuthorCard("تفسير الجلالين · Tafsir al-Jalalayn", ayah.tafsirJalalayn)
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // Add Note Dialog
    showNoteFor?.let { ayah ->
        var noteText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNoteFor = null },
            title = { Text("${s.addNote} · ${ayah.surahNumber}:${ayah.ayahNumber}") },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    placeholder = { Text("Write a reflection or study note...") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.saveNote(ayah.surahNumber, ayah.ayahNumber, noteText)
                    viewModel.showMessage(s.noteSaved)
                    showNoteFor = null
                }) { Text(s.save) }
            },
            dismissButton = {
                TextButton(onClick = { showNoteFor = null }) { Text(s.cancelBtn) }
            }
        )
    }

    // Documentary Correction Report Dialog
    showReportFor?.let { ayah ->
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showReportFor = null },
            title = { Text("${s.reportError} · ${ayah.surahNumber}:${ayah.ayahNumber}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Quran text is strictly protected. Your report is logged locally with provenance metadata for verification.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        placeholder = { Text("Describe the translation/reference issue...") }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (desc.isNotBlank()) {
                        viewModel.submitCorrectionReport("${ayah.surahNumber}:${ayah.ayahNumber}", "translation_or_tafsir", desc)
                        viewModel.showMessage("Report saved in provenance log.")
                    }
                    showReportFor = null
                }) { Text(s.save) }
            },
            dismissButton = { TextButton(onClick = { showReportFor = null }) { Text(s.cancelBtn) } }
        )
    }

    // Collection Picker Dialog
    showCollectionPickerFor?.let { ayah ->
        AlertDialog(
            onDismissRequest = { showCollectionPickerFor = null },
            title = { Text(s.addToCollection) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (collections.isEmpty()) {
                        Text("Create a collection from the Quran Hub Collections tab first.")
                    } else {
                        collections.forEach { col ->
                            OutlinedButton(
                                onClick = {
                                    viewModel.addAyahToCollection(col.id, ayah.surahNumber, ayah.ayahNumber)
                                    viewModel.showMessage("Added to ${col.title}")
                                    showCollectionPickerFor = null
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(col.title)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCollectionPickerFor = null }) { Text(s.close) } }
        )
    }
}

@Composable
private fun ActionPill(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun TafsirAuthorCard(title: String, body: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            ArabicQuranText(text = body, fontSizeOverrideSp = 19f)
        }
    }
}
