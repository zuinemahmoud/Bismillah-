package com.example.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.ScreenRotation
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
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
import com.example.data.catalog.RiwayaCatalog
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
import com.example.ui.theme.LocalReadingVisuals

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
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
    onFullscreenChanged: (Boolean) -> Unit = {},
    onExplainAyahWithAi: (String) -> Unit = {},
) {
    val s = LocalStrings.current
    val context = LocalContext.current
    val view = LocalView.current
    val activity = context as? Activity
    val visuals = LocalReadingVisuals.current
    val surah = QuranCatalog.surahByNumber(surahNumber) ?: QuranCatalog.allSurahs.first()

    val ayahs by viewModel.observeAyahsForSurah(surahNumber).collectAsStateWithLifecycle(initialValue = emptyList())
    val activeRiwaya = remember(settings.activeRiwayaId) { RiwayaCatalog.byId(settings.activeRiwayaId) }
    val installedRiwayat by viewModel.installedRiwayat.collectAsStateWithLifecycle()
    val riwayaRows by viewModel.observeRiwayaAyahsForSurah(settings.activeRiwayaId, surahNumber)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val riwayaTextByAyah = remember(riwayaRows, settings.activeRiwayaId) {
        if (settings.activeRiwayaId == RiwayaCatalog.HAFS_ID) emptyMap()
        else riwayaRows.associate { it.ayahNumber to it.textArabic }
    }
    val displayAyahs = remember(ayahs, riwayaTextByAyah, settings.activeRiwayaId) {
        if (settings.activeRiwayaId == RiwayaCatalog.HAFS_ID || riwayaTextByAyah.isEmpty()) ayahs
        else ayahs.map { a ->
            riwayaTextByAyah[a.ayahNumber]?.let { alt -> a.copy(textUthmani = alt) } ?: a
        }
    }

    val isFetching by viewModel.isFetchingSurah.collectAsStateWithLifecycle()
    val fetchError by viewModel.surahFetchError.collectAsStateWithLifecycle()

    var mushafMode by remember(settings.mushafModeEnabled) { mutableStateOf(settings.mushafModeEnabled) }
    var activeMushafPage by remember(surahNumber, initialAyah, settings.lastPage) {
        mutableIntStateOf(
            if (surahNumber == settings.lastSurah && settings.lastPage in 1..604) settings.lastPage
            else surah.startPage.coerceIn(1, 604)
        )
    }
    var isFullscreen by remember { mutableStateOf(false) }
    var showRiwayaSheet by remember { mutableStateOf(false) }
    var showTranslationsPanel by remember { mutableStateOf(settings.showTranslationFr || settings.showTranslationEn) }
    var selectedAyah by remember { mutableStateOf<AyahEntity?>(null) }
    var studyAyah by remember { mutableStateOf<AyahEntity?>(null) }
    var showTafsirFor by remember { mutableStateOf<AyahEntity?>(null) }
    var showNoteFor by remember { mutableStateOf<AyahEntity?>(null) }
    var showReportFor by remember { mutableStateOf<AyahEntity?>(null) }
    var showCollectionPickerFor by remember { mutableStateOf<AyahEntity?>(null) }
    // 0 = full text, 1 = progressive word masking (first 2 words visible), 2 = fully hidden
    var hifzMaskLevel by remember { mutableIntStateOf(0) }
    val revealedInteractive = remember { androidx.compose.runtime.mutableStateMapOf<Int, Boolean>() }
    val hideTextForMemorization = hifzMaskLevel > 0

    // Resolve authentic page when entering Mushaf mode for a specific surah/ayah
    LaunchedEffect(surahNumber, initialAyah) {
        val exactPage = viewModel.getPageForAyah(surahNumber, initialAyah)
        if (exactPage != null && exactPage in 1..604) {
            activeMushafPage = exactPage
        }
    }

    // Exit fullscreen cleanly on back press before leaving reader
    BackHandler {
        if (isFullscreen) isFullscreen = false else onBack()
    }

    // Real Android 15 / API 35+ immersive fullscreen via WindowInsetsControllerCompat
    LaunchedEffect(isFullscreen) {
        onFullscreenChanged(isFullscreen)
        val window = activity?.window ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (isFullscreen) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    // Orientation preference lock
    LaunchedEffect(settings.readerOrientation) {
        activity?.requestedOrientation = when (settings.readerOrientation) {
            "portrait" -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            "landscape" -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            else -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            onFullscreenChanged(false)
            activity?.window?.let { win ->
                WindowCompat.getInsetsController(win, view).show(WindowInsetsCompat.Type.systemBars())
            }
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    val listState = rememberLazyListState()

    // Track last reading position
    LaunchedEffect(surahNumber, initialAyah) {
        val resolvedPage = viewModel.getPageForAyah(surahNumber, initialAyah) ?: surah.startPage
        viewModel.markReadingProgress(surahNumber, initialAyah, resolvedPage)
    }

    // Auto-scroll when ayah-by-ayah audio sync advances
    LaunchedEffect(audioState.currentAyahNumber, audioState.surahNumber, settings.autoScrollAudio) {
        if (settings.autoScrollAudio && audioState.surahNumber == surahNumber && audioState.currentAyahNumber > 0) {
            val idx = displayAyahs.indexOfFirst { it.ayahNumber == audioState.currentAyahNumber }
            if (idx >= 0) {
                listState.animateScrollToItem((idx + 1).coerceAtLeast(0))
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Top reader bar (hidden in immersive fullscreen)
        if (!isFullscreen) {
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
                        onClick = { isFullscreen = true },
                        modifier = Modifier.testTag("reader_fullscreen_btn")
                    ) {
                        Icon(Icons.Filled.Fullscreen, contentDescription = "Plein écran")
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

                // Controls row: Mushaf vs Interactive, Riwaya selector, Orientation, Font Zoom
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = !mushafMode,
                        onClick = {
                            mushafMode = false
                            viewModel.setMushafModeEnabled(false)
                        },
                        label = { Text("Lecture") },
                        modifier = Modifier.testTag("mode_interactive_chip")
                    )
                    FilterChip(
                        selected = mushafMode,
                        onClick = {
                            mushafMode = true
                            viewModel.setMushafModeEnabled(true)
                        },
                        label = { Text(s.modeMushaf) },
                        modifier = Modifier.testTag("mode_mushaf_chip")
                    )
                    FilterChip(
                        selected = true,
                        onClick = { showRiwayaSheet = true },
                        label = { Text(activeRiwaya.nameFr.substringBefore(" '")) },
                        modifier = Modifier.testTag("riwaya_selector_chip")
                    )
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = {
                        val next = when (settings.readerOrientation) {
                            "auto" -> "portrait"
                            "portrait" -> "landscape"
                            else -> "auto"
                        }
                        viewModel.setReaderOrientation(next)
                        viewModel.showMessage("Orientation : $next")
                    }) {
                        Icon(Icons.Filled.ScreenRotation, contentDescription = "Orientation")
                    }
                }
            }
        }

        // Clean Arabic-first toolbar: FR/EN appear ONLY when user taps Translations
        val anyTranslationOn = settings.showTranslationFr || settings.showTranslationEn
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = showTranslationsPanel || anyTranslationOn,
                onClick = { showTranslationsPanel = !showTranslationsPanel },
                label = {
                    Text(
                        com.example.i18n.pickLang(
                            settings.language,
                            "الترجمات",
                            "Traductions",
                            "Translations"
                        )
                    )
                },
                modifier = Modifier.testTag("reader_translations_toggle")
            )
            FilterChip(
                selected = hifzMaskLevel > 0,
                onClick = {
                    hifzMaskLevel = (hifzMaskLevel + 1) % 3
                    revealedInteractive.clear()
                },
                label = {
                    Text(
                        when (hifzMaskLevel) {
                            1 -> com.example.i18n.pickLang(settings.language, "حفظ ½", "Hifz 1/2", "Hifz 1/2")
                            2 -> com.example.i18n.pickLang(settings.language, "حفظ •••", "Hifz •••", "Hifz •••")
                            else -> s.memorization
                        }
                    )
                },
                modifier = Modifier.testTag("reader_hifz_mask_chip")
            )
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { viewModel.setArabicFontSize(settings.arabicFontSizeSp - 2f) }) {
                Icon(Icons.Filled.ZoomOut, contentDescription = com.example.i18n.pickLang(settings.language, "تصغير الخط", "Réduire", "Smaller Arabic"))
            }
            IconButton(onClick = { viewModel.setArabicFontSize(settings.arabicFontSizeSp + 2f) }) {
                Icon(Icons.Filled.ZoomIn, contentDescription = com.example.i18n.pickLang(settings.language, "تكبير الخط", "Agrandir", "Larger Arabic"))
            }
        }
        if (showTranslationsPanel) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = settings.showTranslationFr,
                    onClick = { viewModel.setShowTranslationFr(!settings.showTranslationFr) },
                    label = { Text(com.example.i18n.pickLang(settings.language, "الفرنسية (حميد الله)", "Français (Hamidullah)", "French (Hamidullah)")) },
                    modifier = Modifier.testTag("reader_translation_fr_chip")
                )
                FilterChip(
                    selected = settings.showTranslationEn,
                    onClick = { viewModel.setShowTranslationEn(!settings.showTranslationEn) },
                    label = { Text(com.example.i18n.pickLang(settings.language, "الإنجليزية (صحيح)", "Anglais (Saheeh)", "English (Saheeh)")) },
                    modifier = Modifier.testTag("reader_translation_en_chip")
                )
            }
        }
        } // end if (!isFullscreen)

        // Show honest notice if selected non-Hafs riwaya isn't downloaded yet
        if (settings.activeRiwayaId != RiwayaCatalog.HAFS_ID && riwayaTextByAyah.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        com.example.i18n.pickLang(
                            settings.language,
                            "${activeRiwaya.nameAr} غير محمّلة بعد (عرض مؤقت برواية حفص).",
                            "${activeRiwaya.nameFr} non encore téléchargée (affichage temporaire Hafs).",
                            "${activeRiwaya.nameEn} not downloaded yet (temporary Hafs display)."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { viewModel.enqueueRiwayaDownload(activeRiwaya.id) }) {
                        Text(com.example.i18n.pickLang(settings.language, "تحميل", "Télécharger", "Download"))
                    }
                }
            }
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
        if (mushafMode && settings.activeRiwayaId == RiwayaCatalog.HAFS_ID) {
            // Genuine RTL paginated Madani Mushaf (604 verified pages from Room)
            MushafPagerView(
                initialPage = activeMushafPage,
                viewModel = viewModel,
                settings = settings,
                audioState = audioState,
                bookmarks = bookmarks,
                hifzMaskLevel = hifzMaskLevel,
                selectedStudyAyah = studyAyah,
                onOpenStudySheet = { ayah ->
                    studyAyah = ayah
                    viewModel.markReadingProgress(ayah.surahNumber, ayah.ayahNumber, ayah.page)
                },
                onSelectQuickActions = { ayah ->
                    selectedAyah = ayah
                    viewModel.markReadingProgress(ayah.surahNumber, ayah.ayahNumber, ayah.page)
                },
                onPageChanged = { page, first ->
                    activeMushafPage = page
                    if (first != null) {
                        viewModel.markReadingProgress(first.surahNumber, first.ayahNumber, page)
                    }
                }
            )
        } else if (mushafMode) {
            // Honest non-Hafs riwaya fallback: never fabricate or borrow Hafs 604-page pagination for Warsh
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = com.example.i18n.pickLang(
                            settings.language,
                            "ترقيم الصفحات الرسمي غير موثّق لرواية ${activeRiwaya.nameAr}: التزاماً بالدقة التوثيقية لا يُطبَّق ترقيم حفص (604 صفحات) على هذه الرواية. القراءة الكاملة بالسورة متاحة أدناه.",
                            "Pagination officielle non vérifiée pour ${activeRiwaya.nameFr} : par rigueur documentaire, la numérotation Hafs (604 pages) n'est pas appliquée à cette riwaya. Lecture intégrale par sourate conservée ci-dessous.",
                            "Official pagination is not verified for ${activeRiwaya.nameEn}: for documentary accuracy, Hafs 604-page numbering is not applied to this riwaya. Full surah reading remains available below."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = visuals.mushafPaper,
                    border = BorderStroke(1.6.dp, visuals.mushafBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, visuals.mushafBorder)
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
                                    text = "${surah.nameLatin} · ${activeRiwaya.nameFr} · ${surah.ayahCount} ${s.versesCount}",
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
                        val combined = displayAyahs.joinToString("  ") { a ->
                            if (hideTextForMemorization) "${maskAyahForHifz(a.textUthmani, hifzMaskLevel)} ﴿${a.ayahNumber.toArabicIndicDigits()}﴾"
                            else "${a.textUthmani} ﴿${a.ayahNumber.toArabicIndicDigits()}﴾"
                        }
                        if (combined.isNotBlank()) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                ArabicQuranText(
                                    text = combined,
                                    tajwidEnabled = settings.tajwidColorsEnabled && !hideTextForMemorization,
                                    textAlign = TextAlign.Justify
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                displayAyahs.forEach { a ->
                                    val isStudySelected = studyAyah?.globalNumber == a.globalNumber
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isStudySelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                        modifier = Modifier
                                            .combinedClickable(
                                                onClick = { studyAyah = a },
                                                onLongClick = { studyAyah = a }
                                            )
                                            .testTag("mushaf_ayah_chip_${a.ayahNumber}")
                                    ) {
                                        Text(
                                            text = "﴿${a.ayahNumber.toArabicIndicDigits()}﴾",
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 15.sp,
                                            color = if (isStudySelected) MaterialTheme.colorScheme.onPrimary
                                            else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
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
                verticalArrangement = Arrangement.spacedBy(settings.ayahSpacingDp.dp)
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

                items(displayAyahs, key = { it.globalNumber }) { ayah ->
                    val isCurrentlyPlaying = audioState.surahNumber == surahNumber &&
                        audioState.currentAyahNumber == ayah.ayahNumber &&
                        audioState.isPlaying
                    val isSaved = bookmarks.any { it.surahNumber == ayah.surahNumber && it.ayahNumber == ayah.ayahNumber }

                    val isStudyHighlighted = studyAyah?.globalNumber == ayah.globalNumber
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .combinedClickable(
                                onClick = {
                                    selectedAyah = ayah
                                    viewModel.markReadingProgress(ayah.surahNumber, ayah.ayahNumber, ayah.page)
                                },
                                onLongClick = {
                                    studyAyah = ayah
                                    viewModel.markReadingProgress(ayah.surahNumber, ayah.ayahNumber, ayah.page)
                                }
                            )
                            .testTag("ayah_card_${ayah.ayahNumber}"),
                        shape = RoundedCornerShape(18.dp),
                        color = when {
                            isStudyHighlighted -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                            isCurrentlyPlaying -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            else -> MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(
                            width = if (isCurrentlyPlaying || isStudyHighlighted) 1.6.dp else 0.6.dp,
                            color = when {
                                isStudyHighlighted -> MaterialTheme.colorScheme.secondary
                                isCurrentlyPlaying -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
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
                                        onClick = { studyAyah = ayah },
                                        modifier = Modifier.testTag("info_ayah_${ayah.ayahNumber}")
                                    ) {
                                        Icon(
                                            Icons.Outlined.Info,
                                            contentDescription = "Tafsir et circonstances de révélation (${ayah.surahNumber}:${ayah.ayahNumber})",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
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

                            val isMasked = hifzMaskLevel > 0 && !(revealedInteractive[ayah.globalNumber] ?: false)
                            if (isMasked) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { revealedInteractive[ayah.globalNumber] = true }
                                        .padding(14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (hifzMaskLevel == 1) {
                                        ArabicQuranText(
                                            text = maskAyahForHifz(ayah.textUthmani, 1),
                                            ayahNumber = ayah.ayahNumber,
                                            tajwidEnabled = false
                                        )
                                    } else {
                                        Text(
                                            text = "••• (${s.memorization} — toucher pour révéler) •••",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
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
    } // end Column

        // Discrete floating controls ONLY while in true immersive fullscreen
        if (isFullscreen) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (audioState.hasActiveTrack) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        IconButton(
                            onClick = { viewModel.audio.togglePlayPause() },
                            modifier = Modifier.testTag("fullscreen_audio_toggle")
                        ) {
                            Icon(
                                imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (audioState.isPlaying) s.pause else s.play,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.9f),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .clickable { isFullscreen = false }
                        .testTag("exit_fullscreen_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FullscreenExit,
                            contentDescription = "Quitter le plein écran",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Quitter",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    } // end Box

    // Riwaya Selection Bottom Sheet (strictly separate editions; never mixed)
    if (showRiwayaSheet) {
        ModalBottomSheet(onDismissRequest = { showRiwayaSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Choisir la lecture (Riwāya)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Chaque transmission est conservée séparément sans jamais mélanger les textes. Hafs et Warsh sont intégrés 100 % hors ligne.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                RiwayaCatalog.allRiwayat.forEach { info ->
                    val isSelected = settings.activeRiwayaId == info.id
                    val isInstalled = info.bundledAsset != null || installedRiwayat.contains(info.id)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.setActiveRiwaya(info.id)
                                showRiwayaSheet = false
                            }
                            .testTag("riwaya_option_${info.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                        else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            width = if (isSelected) 1.4.dp else 0.6.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${info.nameFr} · ${info.nameAr}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                ProvenancePill(
                                    text = when {
                                        info.bundledAsset != null -> "Hors ligne"
                                        isInstalled -> "Installée"
                                        else -> "À télécharger"
                                    }
                                )
                            }
                            Text(
                                text = info.numberingSystem,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = info.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!isInstalled && info.downloadUrl != null) {
                                Spacer(Modifier.height(4.dp))
                                OutlinedButton(
                                    onClick = {
                                        viewModel.enqueueRiwayaDownload(info.id)
                                        showRiwayaSheet = false
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Télécharger (${info.nameFr})")
                                }
                            }
                        }
                    }
                }
                Text(
                    text = RiwayaCatalog.unavailableStudyNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // Contextual Ayah Actions Bottom Sheet
    selectedAyah?.let { ayah ->
        val ayahSurah = QuranCatalog.surahByNumber(ayah.surahNumber) ?: surah
        val isSaved = bookmarks.any { it.surahNumber == ayah.surahNumber && it.ayahNumber == ayah.ayahNumber }
        ModalBottomSheet(onDismissRequest = { selectedAyah = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${ayahSurah.nameLatin} (${ayahSurah.nameArabic}) · ${ayah.surahNumber}:${ayah.ayahNumber}",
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
                    ActionPill(Icons.AutoMirrored.Filled.MenuBook, "Étude & Tafsir (6 onglets)") {
                        studyAyah = ayah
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

    // 6-Tab Ayah Study Sheet (Long-press or accessible Info button)
    studyAyah?.let { targetAyah ->
        val targetSurah = QuranCatalog.surahByNumber(targetAyah.surahNumber) ?: surah
        val isSaved = bookmarks.any { it.surahNumber == targetAyah.surahNumber && it.ayahNumber == targetAyah.ayahNumber }
        AyahStudySheet(
            ayah = targetAyah,
            surah = targetSurah,
            allSurahAyahs = if (targetAyah.surahNumber == surahNumber) displayAyahs else listOf(targetAyah),
            isBookmarked = isSaved,
            settings = settings,
            viewModel = viewModel,
            onAddNote = {
                showNoteFor = targetAyah
                studyAyah = null
            },
            onExplainWithAi = { prompt ->
                studyAyah = null
                onExplainAyahWithAi(prompt)
            },
            onDismiss = { studyAyah = null },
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
