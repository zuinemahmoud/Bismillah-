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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.i18n.pickLang
import com.example.service.AudioPlaybackState
import com.example.ui.RafiqViewModel
import com.example.ui.components.ArabicQuranText
import com.example.ui.components.ProvenancePill
import com.example.ui.components.UTHMANI_BASMALA
import com.example.ui.components.cleanQuranDisplayText
import com.example.ui.components.detectDoubleTapWithoutConsuming
import com.example.ui.components.formatLocalizedDigits
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFamily
import com.example.ui.theme.ArabicFontChoice
import com.example.ui.theme.LocalReadingVisuals
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun QuranReaderScreen(
    surahNumber: Int,
    initialAyah: Int,
    viewModel: RafiqViewModel,
    settings: UserSettings,
    settingsLoaded: Boolean = true,
    audioState: AudioPlaybackState,
    bookmarks: List<BookmarkEntity>,
    collections: List<CollectionEntity>,
    onBack: () -> Unit,
    onOpenAudioPlayer: () -> Unit,
    onFullscreenChanged: (Boolean) -> Unit = {},
    onExplainAyahWithAi: (String) -> Unit = {},
    onNavigateRoute: (String) -> Unit = {},
    onSwitchSurah: (Int, Int) -> Unit = { _, _ -> },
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

    val scope = rememberCoroutineScope()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()

    var mushafMode by remember(settings.mushafModeEnabled) { mutableStateOf(settings.mushafModeEnabled) }
    var activeMushafPage by remember(surahNumber, initialAyah, settings.lastPage) {
        mutableIntStateOf(
            if (surahNumber == settings.lastSurah && settings.lastPage in 1..604) settings.lastPage
            else surah.startPage.coerceIn(1, 604)
        )
    }
    var isFullscreen by remember { mutableStateOf(false) }
    var initialAutoFullscreenHandled by remember { mutableStateOf(false) }
    var showRiwayaSheet by remember { mutableStateOf(false) }
    var showIndexDrawer by remember { mutableStateOf(false) }
    var showUserLog by remember { mutableStateOf(false) }
    var showMainMenu by remember { mutableStateOf(false) }
    var showOptionsSheet by remember { mutableStateOf(false) }
    var jumpRequestPage by remember { mutableStateOf<Int?>(null) }
    var jumpRequestTick by remember { mutableIntStateOf(0) }
    var showTranslationsPanel by remember { mutableStateOf(settings.showTranslationFr || settings.showTranslationEn) }
    var selectedAyah by remember { mutableStateOf<AyahEntity?>(null) }
    var studyAyah by remember { mutableStateOf<AyahEntity?>(null) }
    var studyInitialTab by remember { mutableIntStateOf(0) }
    var thematicHighlightEnabled by remember { mutableStateOf(false) }
    var showTafsirFor by remember { mutableStateOf<AyahEntity?>(null) }
    var showNoteFor by remember { mutableStateOf<AyahEntity?>(null) }
    var showReportFor by remember { mutableStateOf<AyahEntity?>(null) }
    var showCollectionPickerFor by remember { mutableStateOf<AyahEntity?>(null) }
    // 0 = full text, 1 = progressive word masking (first 2 words visible), 2 = fully hidden
    var hifzMaskLevel by remember { mutableIntStateOf(0) }
    val revealedInteractive = remember { androidx.compose.runtime.mutableStateMapOf<Int, Boolean>() }
    val hideTextForMemorization = hifzMaskLevel > 0

    // Auto-fullscreen starting from the 2nd time the Quran reader is opened
    LaunchedEffect(settingsLoaded) {
        if (settingsLoaded && !initialAutoFullscreenHandled) {
            initialAutoFullscreenHandled = true
            if (settings.hasOpenedQuranOnce) {
                isFullscreen = true
            } else {
                viewModel.setHasOpenedQuranOnce(true)
            }
        }
    }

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

    // Keep screen awake while reading if enabled
    LaunchedEffect(settings.mushafKeepScreenOn) {
        view.keepScreenOn = settings.mushafKeepScreenOn
    }

    DisposableEffect(Unit) {
        onDispose {
            view.keepScreenOn = false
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

    val useDarkMushafChrome = mushafMode && settings.mushafDarkInkStyle
    val isReaderDarkNow = if (mushafMode) settings.mushafDarkInkStyle else visuals.isDark
    val readerBgColor = if (useDarkMushafChrome) androidx.compose.ui.graphics.Color(0xFF0A0B0D) else MaterialTheme.colorScheme.background
    val topBarBgColor = if (useDarkMushafChrome) androidx.compose.ui.graphics.Color(0xFF101114) else MaterialTheme.colorScheme.surfaceContainerLow
    val topBarInkColor = if (useDarkMushafChrome) androidx.compose.ui.graphics.Color(0xFFEBE6D9) else MaterialTheme.colorScheme.onSurface
    val goldAccent = androidx.compose.ui.graphics.Color(0xFFD4AA49)
    val warshSafeFont = remember(settings.arabicFont) {
        when (settings.arabicFont) {
            ArabicFontChoice.AMIRI,
            ArabicFontChoice.SCHEHERAZADE,
            ArabicFontChoice.NOTO_NASKH -> settings.arabicFont.toFontFamily()
            else -> AmiriFontFamily
        }
    }
    val readerSafeFont = remember(settings.arabicFont, settings.activeRiwayaId) {
        if (settings.activeRiwayaId != RiwayaCatalog.HAFS_ID) {
            warshSafeFont
        } else {
            when (settings.arabicFont) {
                ArabicFontChoice.AMIRI_QURAN,
                ArabicFontChoice.AMIRI,
                ArabicFontChoice.SCHEHERAZADE,
                ArabicFontChoice.HARMATTAN,
                ArabicFontChoice.LATEEF,
                ArabicFontChoice.NOTO_NASKH -> settings.arabicFont.toFontFamily()
                else -> AmiriQuranFamily
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(readerBgColor)
    ) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Top reader bar (hidden in immersive fullscreen)
        if (!isFullscreen) {
        Surface(
            color = topBarBgColor,
            contentColor = topBarInkColor,
            tonalElevation = if (useDarkMushafChrome) 0.dp else 2.dp
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("reader_back_btn")) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = pickLang(settings.language, "رجوع", "Retour", "Back", "Volver"),
                            tint = if (useDarkMushafChrome) goldAccent else topBarInkColor
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (useDarkMushafChrome) androidx.compose.ui.graphics.Color(0xFF1B1D22) else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f),
                        border = if (useDarkMushafChrome) BorderStroke(0.6.dp, goldAccent.copy(alpha = 0.35f)) else null,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showIndexDrawer = true }
                            .testTag("reader_index_pill")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val pageLabelNum = formatLocalizedDigits(activeMushafPage.toString(), settings.useArabicIndicNumerals)
                            val surahNumDisp = formatLocalizedDigits(surah.number.toString(), settings.useArabicIndicNumerals)
                            Text(
                                text = if (settings.language == AppLanguage.AR) "$surahNumDisp- ${surah.nameArabic} ﴿$pageLabelNum﴾" else "$surahNumDisp. ${surah.nameLatin} · ${surah.nameArabic}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = topBarInkColor,
                                maxLines = 1
                            )
                            Text(
                                text = "${s.juzLabel} ${formatLocalizedDigits(surah.startJuz.toString(), settings.useArabicIndicNumerals)} · ${s.hizbLabel} ${formatLocalizedDigits(surah.startHizb.toString(), settings.useArabicIndicNumerals)} · ${s.pageLabel} $pageLabelNum",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (useDarkMushafChrome) goldAccent.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                    IconButton(
                        onClick = { showUserLog = true },
                        modifier = Modifier.testTag("reader_user_log_btn")
                    ) {
                        Icon(
                            Icons.Outlined.Person,
                            contentDescription = pickLang(settings.language, "سجل المستخدم", "Journal de lecture", "User Log", "Registro de lectura"),
                            tint = if (useDarkMushafChrome) goldAccent else MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(
                        onClick = { showOptionsSheet = true },
                        modifier = Modifier.testTag("reader_options_btn")
                    ) {
                        Icon(
                            Icons.Filled.Tune,
                            contentDescription = pickLang(settings.language, "إعدادات المصحف", "Options Mushaf", "Mushaf Options", "Opciones Mushaf"),
                            tint = if (useDarkMushafChrome) topBarInkColor else MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = { showMainMenu = true },
                        modifier = Modifier.testTag("reader_main_menu_btn")
                    ) {
                        Icon(
                            Icons.Filled.Menu,
                            contentDescription = pickLang(settings.language, "القائمة الرئيسية", "Menu principal", "Main Menu", "Menú principal"),
                            tint = topBarInkColor
                        )
                    }
                }

                // Controls row: Mushaf vs Interactive, Riwaya selector, Tajwid, Fullscreen, Audio, Orientation
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = !mushafMode,
                        onClick = {
                            mushafMode = false
                            viewModel.setMushafModeEnabled(false)
                        },
                        label = { Text(pickLang(settings.language, "قراءة", "Lecture", "Reading", "Lectura")) },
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
                        label = {
                            Text(
                                if (settings.language == AppLanguage.AR) activeRiwaya.nameAr
                                else activeRiwaya.name(settings.language).substringBefore(" '")
                            )
                        },
                        modifier = Modifier.testTag("riwaya_selector_chip")
                    )
                    Spacer(Modifier.weight(1f))
                    IconButton(
                        onClick = {
                            val nextDark = !isReaderDarkNow
                            viewModel.setMushafDarkInkStyle(nextDark)
                            viewModel.setThemeMode(if (nextDark) ThemeMode.DARK else ThemeMode.LIGHT)
                        },
                        modifier = Modifier.testTag("reader_theme_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (isReaderDarkNow) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = if (isReaderDarkNow) {
                                pickLang(settings.language, "الوضع الفاتح", "Mode clair", "Light mode", "Modo claro")
                            } else {
                                pickLang(settings.language, "الوضع الداكن", "Mode sombre", "Dark mode", "Modo oscuro")
                            },
                            tint = if (isReaderDarkNow) goldAccent else MaterialTheme.colorScheme.primary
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
                        Icon(
                            Icons.Filled.Fullscreen,
                            contentDescription = pickLang(settings.language, "ملء الشاشة", "Plein écran", "Fullscreen", "Pantalla completa")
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
                    IconButton(onClick = {
                        val next = when (settings.readerOrientation) {
                            "auto" -> "portrait"
                            "portrait" -> "landscape"
                            else -> "auto"
                        }
                        viewModel.setReaderOrientation(next)
                        val label = when (next) {
                            "portrait" -> pickLang(settings.language, "عمودي", "portrait", "portrait", "vertical")
                            "landscape" -> pickLang(settings.language, "أفقي", "paysage", "landscape", "horizontal")
                            else -> pickLang(settings.language, "تلقائي", "auto", "auto", "automático")
                        }
                        viewModel.showMessage(pickLang(settings.language, "الاتجاه: $label", "Orientation : $label", "Orientation: $label", "Orientación: $label"))
                    }) {
                        Icon(Icons.Filled.ScreenRotation, contentDescription = pickLang(settings.language, "الاتجاه", "Orientation", "Orientation", "Orientación"))
                    }
                }
            }
        }

        // Clean Arabic-first toolbar: FR/EN appear ONLY when user taps Translations
        val anyTranslationOn = settings.showTranslationFr || settings.showTranslationEn
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = showTranslationsPanel || anyTranslationOn,
                    onClick = { showTranslationsPanel = !showTranslationsPanel },
                    label = {
                        Text(
                            pickLang(
                                settings.language,
                                "الترجمات",
                                "Traductions",
                                "Translations",
                                "Traducciones"
                            ),
                            maxLines = 1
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
                        val half = formatLocalizedDigits("1/2", settings.useArabicIndicNumerals)
                        Text(
                            when (hifzMaskLevel) {
                                1 -> pickLang(settings.language, "حفظ ½", "Hifz $half", "Hifz $half", "Hifz $half")
                                2 -> pickLang(settings.language, "حفظ •••", "Hifz •••", "Hifz •••", "Hifz •••")
                                else -> s.memorization
                            },
                            maxLines = 1
                        )
                    },
                    modifier = Modifier.testTag("reader_hifz_mask_chip")
                )
                FilterChip(
                    selected = thematicHighlightEnabled,
                    onClick = { thematicHighlightEnabled = !thematicHighlightEnabled },
                    label = {
                        Text(
                            pickLang(
                                settings.language,
                                "الموضوعي",
                                "Thématique",
                                "Thematic",
                                "Temático"
                            ),
                            maxLines = 1
                        )
                    },
                    modifier = Modifier.testTag("reader_thematic_toggle")
                )
                FilterChip(
                    selected = false,
                    onClick = {
                        val target = displayAyahs.firstOrNull { it.page == activeMushafPage }
                            ?: displayAyahs.firstOrNull()
                        if (target != null) {
                            studyInitialTab = 6
                            studyAyah = target
                        }
                    },
                    label = {
                        Text(
                            pickLang(
                                settings.language,
                                "علوم السورة",
                                "Sciences",
                                "Sciences",
                                "Ciencias"
                            ),
                            maxLines = 1
                        )
                    },
                    modifier = Modifier.testTag("reader_surah_sciences_chip")
                )
            }
            IconButton(onClick = { viewModel.setArabicFontSize(settings.arabicFontSizeSp - 2f) }) {
                Icon(Icons.Filled.ZoomOut, contentDescription = pickLang(settings.language, "تصغير الخط", "Réduire", "Smaller Arabic", "Reducir texto"))
            }
            IconButton(onClick = { viewModel.setArabicFontSize(settings.arabicFontSizeSp + 2f) }) {
                Icon(Icons.Filled.ZoomIn, contentDescription = pickLang(settings.language, "تكبير الخط", "Agrandir", "Larger Arabic", "Ampliar texto"))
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
                    label = { Text(pickLang(settings.language, "الفرنسية (حميد الله)", "Français (Hamidullah)", "French (Hamidullah)", "Francés (Hamidullah)")) },
                    modifier = Modifier.testTag("reader_translation_fr_chip")
                )
                FilterChip(
                    selected = settings.showTranslationEn,
                    onClick = { viewModel.setShowTranslationEn(!settings.showTranslationEn) },
                    label = { Text(pickLang(settings.language, "الإنجليزية (صحيح)", "Anglais (Saheeh)", "English (Saheeh)", "Inglés (Saheeh)")) },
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
                        pickLang(
                            settings.language,
                            "${activeRiwaya.nameAr} غير محمّلة بعد (عرض مؤقت برواية حفص).",
                            "${activeRiwaya.nameFr} non encore téléchargée (affichage temporaire Hafs).",
                            "${activeRiwaya.nameEn} not downloaded yet (temporary Hafs display).",
                            "${activeRiwaya.nameEn} aún no descargada (vista temporal Hafs)."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { viewModel.enqueueRiwayaDownload(activeRiwaya.id) }) {
                        Text(pickLang(settings.language, "تحميل", "Télécharger", "Download", "Descargar"))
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
                        text = fetchError ?: s.onlineRequired,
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
                    studyInitialTab = 0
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
                },
                onOpenRiwayaSheet = { showRiwayaSheet = true },
                externalJumpPage = jumpRequestPage,
                externalJumpTick = jumpRequestTick,
                thematicHighlightEnabled = thematicHighlightEnabled,
                isFullscreen = isFullscreen,
                onToggleFullscreen = { isFullscreen = !isFullscreen },
            )
        } else if (mushafMode) {
            // Honest non-Hafs riwaya fallback: never fabricate or borrow Hafs 604-page pagination for Warsh
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (isFullscreen) Modifier.statusBarsPadding() else Modifier)
                    .detectDoubleTapWithoutConsuming { isFullscreen = !isFullscreen }
                    .verticalScroll(rememberScrollState())
                    .padding(if (isFullscreen) 4.dp else 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!isFullscreen) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
                    ) {
                        val pages604 = formatLocalizedDigits("604", settings.useArabicIndicNumerals)
                        Text(
                            text = pickLang(
                                settings.language,
                                "ترقيم الصفحات الرسمي غير موثّق لرواية ${activeRiwaya.nameAr}: التزاماً بالدقة التوثيقية لا يُطبَّق ترقيم حفص ($pages604 صفحات) على هذه الرواية. القراءة الكاملة بالسورة متاحة أدناه.",
                                "Pagination officielle non vérifiée pour ${activeRiwaya.nameFr} : par rigueur documentaire, la numérotation Hafs ($pages604 pages) n'est pas appliquée à cette riwaya. Lecture intégrale par sourate conservée ci-dessous.",
                                "Official pagination is not verified for ${activeRiwaya.nameEn}: for documentary accuracy, Hafs $pages604-page numbering is not applied to this riwaya. Full surah reading remains available below.",
                                "La paginación oficial no está verificada para ${activeRiwaya.nameEn}: por rigor documental, no se aplica la numeración Hafs ($pages604 páginas). La lectura por sura sigue disponible abajo."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                val nonHafsPaper = if (settings.mushafDarkInkStyle) androidx.compose.ui.graphics.Color(0xFF0D0E10) else visuals.mushafPaper
                val nonHafsInk = if (settings.mushafDarkInkStyle) androidx.compose.ui.graphics.Color(0xFFF3EFE4) else MaterialTheme.colorScheme.onSurface
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(if (isFullscreen) 0.dp else 18.dp),
                    color = nonHafsPaper,
                    border = if (isFullscreen) null else BorderStroke(1.6.dp, visuals.mushafBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = if (isFullscreen) 12.dp else 18.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = if (settings.mushafDarkInkStyle) androidx.compose.ui.graphics.Color(0xFF1A1E24) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, if (settings.mushafDarkInkStyle) goldAccent.copy(alpha = 0.45f) else visuals.mushafBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "سُورَةُ ${surah.nameArabic}",
                                    fontFamily = warshSafeFont,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (settings.mushafDarkInkStyle) goldAccent else MaterialTheme.colorScheme.primary
                                )
                                val ayahsDisp = formatLocalizedDigits(surah.ayahCount.toString(), settings.useArabicIndicNumerals)
                                Text(
                                    text = if (settings.language == AppLanguage.AR) "${activeRiwaya.nameAr} · $ayahsDisp ${s.versesCount}" else "${surah.nameLatin} · ${activeRiwaya.name(settings.language)} · $ayahsDisp ${s.versesCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (settings.mushafDarkInkStyle) nonHafsInk.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (surahNumber != 1 && surahNumber != 9) {
                            Spacer(Modifier.height(14.dp))
                            ArabicQuranText(
                                text = UTHMANI_BASMALA,
                                textAlign = TextAlign.Center,
                                fontSizeOverrideSp = (settings.arabicFontSizeSp * 0.9f),
                                textColorOverride = nonHafsInk,
                                fontFamilyOverride = warshSafeFont
                            )
                        }

                        Spacer(Modifier.height(16.dp))
                        val combined = displayAyahs.joinToString("  ") { a ->
                            val cleanText = cleanQuranDisplayText(
                                raw = a.textUthmani,
                                surahNumber = a.surahNumber,
                                ayahNumber = a.ayahNumber,
                                stripLeadingBasmala = true
                            )
                            val aDisp = formatLocalizedDigits(a.ayahNumber.toString(), settings.useArabicIndicNumerals)
                            if (hideTextForMemorization) "${maskAyahForHifz(cleanText, hifzMaskLevel)} ﴿$aDisp﴾"
                            else "$cleanText ﴿$aDisp﴾"
                        }
                        if (combined.isNotBlank()) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                ArabicQuranText(
                                    text = combined,
                                    tajwidEnabled = settings.tajwidColorsEnabled && !hideTextForMemorization,
                                    darkInkTealStyle = settings.mushafDarkInkStyle,
                                    textAlign = TextAlign.Justify,
                                    textColorOverride = nonHafsInk,
                                    fontFamilyOverride = warshSafeFont
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(if (isFullscreen) 24.dp else 84.dp))
            }
        } else {
            // Interactive Verse-by-Verse Mode
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (isFullscreen) Modifier.statusBarsPadding() else Modifier)
                    .detectDoubleTapWithoutConsuming { isFullscreen = !isFullscreen },
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = if (isFullscreen) 18.dp else 8.dp, bottom = if (isFullscreen) 32.dp else 100.dp),
                verticalArrangement = Arrangement.spacedBy(settings.ayahSpacingDp.dp)
            ) {
                // Basmala header (except Al-Fatihah where it is ayah 1, and At-Tawbah)
                if (surahNumber != 1 && surahNumber != 9) {
                    item {
                        ArabicQuranText(
                            text = UTHMANI_BASMALA,
                            textAlign = TextAlign.Center,
                            fontSizeOverrideSp = 24f,
                            fontFamilyOverride = readerSafeFont,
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
                                        text = formatLocalizedDigits("${ayah.surahNumber}:${ayah.ayahNumber}", settings.useArabicIndicNumerals),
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
                                        val refDisp = formatLocalizedDigits("${ayah.surahNumber}:${ayah.ayahNumber}", settings.useArabicIndicNumerals)
                                        Icon(
                                            Icons.Outlined.Info,
                                            contentDescription = pickLang(
                                                settings.language,
                                                "التفسير وأسباب النزول ($refDisp)",
                                                "Tafsir et circonstances de révélation ($refDisp)",
                                                "Tafsir and revelation context ($refDisp)",
                                                "Tafsir y contexto de revelación ($refDisp)"
                                            ),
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
                                            val bmLabel = if (settings.language == AppLanguage.AR) "سورة ${surah.nameArabic} ${ayah.surahNumber}:${ayah.ayahNumber}" else "${surah.nameLatin} ${ayah.surahNumber}:${ayah.ayahNumber}"
                                            viewModel.toggleBookmark(ayah.surahNumber, ayah.ayahNumber, bmLabel, isSaved)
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

                            val cleanAyahText = cleanQuranDisplayText(
                                raw = ayah.textUthmani,
                                surahNumber = ayah.surahNumber,
                                ayahNumber = ayah.ayahNumber,
                                stripLeadingBasmala = true
                            )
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
                                            text = maskAyahForHifz(cleanAyahText, 1),
                                            ayahNumber = ayah.ayahNumber,
                                            tajwidEnabled = false,
                                            fontFamilyOverride = readerSafeFont
                                        )
                                    } else {
                                        Text(
                                            text = pickLang(
                                                settings.language,
                                                "••• (${s.memorization} — اضغط للإظهار) •••",
                                                "••• (${s.memorization} — toucher pour révéler) •••",
                                                "••• (${s.memorization} — tap to reveal) •••",
                                                "••• (${s.memorization} — toca para mostrar) •••"
                                            ),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                ArabicQuranText(
                                    text = cleanAyahText,
                                    ayahNumber = ayah.ayahNumber,
                                    tajwidEnabled = settings.tajwidColorsEnabled,
                                    darkInkTealStyle = visuals.isDark,
                                    fontFamilyOverride = readerSafeFont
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

        // Single discrete expand/exit icon button ONLY while in immersive fullscreen
        if (isFullscreen) {
            Surface(
                shape = CircleShape,
                color = (if (isReaderDarkNow) androidx.compose.ui.graphics.Color(0xFF1A1C20) else MaterialTheme.colorScheme.surfaceContainerHigh).copy(alpha = 0.72f),
                border = BorderStroke(0.7.dp, if (isReaderDarkNow) goldAccent.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(12.dp)
            ) {
                IconButton(
                    onClick = { isFullscreen = false },
                    modifier = Modifier.testTag("exit_fullscreen_pill")
                ) {
                    Icon(
                        imageVector = Icons.Filled.FullscreenExit,
                        contentDescription = pickLang(
                            settings.language,
                            "إنهاء ملء الشاشة",
                            "Quitter le plein écran",
                            "Exit fullscreen",
                            "Salir de pantalla completa"
                        ),
                        tint = if (isReaderDarkNow) androidx.compose.ui.graphics.Color(0xFFF3EFE4) else MaterialTheme.colorScheme.onSurface
                    )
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
                    text = pickLang(settings.language, "اختيار الرواية القرآنية", "Choisir la lecture (Riwāya)", "Choose Quran Riwaya", "Elegir lectura (Riwāya)"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = pickLang(
                        settings.language,
                        "تُحفظ كل رواية بشكل مستقل تام دون خلط للنصوص. روايتا حفص وورش مدمجتان بالكامل دون اتصال.",
                        "Chaque transmission est conservée séparément sans jamais mélanger les textes. Hafs et Warsh sont intégrés 100 % hors ligne.",
                        "Each transmission is stored separately without ever mixing texts. Hafs and Warsh are bundled 100% offline.",
                        "Cada transmisión se conserva por separado sin mezclar textos. Hafs y Warsh están integradas sin conexión."
                    ),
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
                                    text = if (settings.language == AppLanguage.AR) info.nameAr else "${info.name(settings.language)} · ${info.nameAr}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                ProvenancePill(
                                    text = when {
                                        info.bundledAsset != null -> pickLang(settings.language, "مدمجة دون اتصال", "Hors ligne", "Offline", "Sin conexión")
                                        isInstalled -> pickLang(settings.language, "مثبّتة", "Installée", "Installed", "Instalada")
                                        else -> pickLang(settings.language, "متاحة للتحميل", "À télécharger", "Downloadable", "Descargable")
                                    }
                                )
                            }
                            Text(
                                text = info.localizedNumberingSystem(settings.language, settings.useArabicIndicNumerals),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = info.localizedNotes(settings.language),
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
                                    Text(
                                        pickLang(
                                            settings.language,
                                            "تحميل (${info.nameAr})",
                                            "Télécharger (${info.nameFr})",
                                            "Download (${info.nameEn})",
                                            "Descargar (${info.nameEn})"
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
                Text(
                    text = RiwayaCatalog.unavailableStudyNoteFor(settings.language),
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
                val refDigits = formatLocalizedDigits("${ayah.surahNumber}:${ayah.ayahNumber}", settings.useArabicIndicNumerals)
                Text(
                    text = if (settings.language == AppLanguage.AR) "سورة ${ayahSurah.nameArabic} · $refDigits" else "${ayahSurah.nameLatin} (${ayahSurah.nameArabic}) · $refDigits",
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
                    ActionPill(
                        Icons.AutoMirrored.Filled.MenuBook,
                        pickLang(
                            settings.language,
                            "دراسة وتفسير (${formatLocalizedDigits("6", settings.useArabicIndicNumerals)} تبويبات)",
                            "Étude & Tafsir (6 onglets)",
                            "Study & Tafsir (6 tabs)",
                            "Estudio y Tafsir (6 pestañas)"
                        )
                    ) {
                        studyAyah = ayah
                        selectedAyah = null
                    }
                    ActionPill(Icons.Filled.ContentCopy, s.copy) {
                        val trPart = buildString {
                            if (settings.showTranslationFr && ayah.translationFr.isNotBlank()) append("\n\n${ayah.translationFr}")
                            if (settings.showTranslationEn && ayah.translationEn.isNotBlank()) append("\n\n${ayah.translationEn}")
                        }
                        val refName = if (settings.language == AppLanguage.AR) "سورة ${surah.nameArabic}" else surah.nameLatin
                        val cleanCopyText = cleanQuranDisplayText(ayah.textUthmani, ayah.surahNumber, ayah.ayahNumber, stripLeadingBasmala = false)
                        val copyStr = "$cleanCopyText$trPart\n— $refName $refDigits"
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText(if (settings.language == AppLanguage.AR) "آية" else "Quran", copyStr))
                        viewModel.showMessage(s.copiedMsg)
                        selectedAyah = null
                    }
                    ActionPill(Icons.Filled.Share, s.share) {
                        val trPart = buildString {
                            if (settings.showTranslationFr && ayah.translationFr.isNotBlank()) append("\n\n${ayah.translationFr}")
                            if (settings.showTranslationEn && ayah.translationEn.isNotBlank()) append("\n\n${ayah.translationEn}")
                        }
                        val refName = when (settings.language) {
                            AppLanguage.AR -> "سورة ${surah.nameArabic}"
                            AppLanguage.ES -> "Corán ${surah.nameLatin}"
                            AppLanguage.EN -> "Quran ${surah.nameLatin}"
                            AppLanguage.FR -> "Coran ${surah.nameLatin}"
                        }
                        val cleanShareText = cleanQuranDisplayText(ayah.textUthmani, ayah.surahNumber, ayah.ayahNumber, stripLeadingBasmala = false)
                        val shareStr = "$cleanShareText$trPart\n— $refName $refDigits"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareStr)
                        }
                        context.startActivity(Intent.createChooser(intent, s.share))
                        selectedAyah = null
                    }
                    ActionPill(if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder, if (isSaved) s.bookmarked else s.bookmark) {
                        val bmLabel = if (settings.language == AppLanguage.AR) "سورة ${surah.nameArabic} $refDigits" else "${surah.nameLatin} $refDigits"
                        viewModel.toggleBookmark(ayah.surahNumber, ayah.ayahNumber, bmLabel, isSaved)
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
                        val memProg = formatLocalizedDigits("${ayah.ayahNumber}/${surah.ayahCount}", settings.useArabicIndicNumerals)
                        viewModel.showMessage(
                            pickLang(
                                settings.language,
                                "تم تحديث الحفظ: $memProg",
                                "Mémorisation mise à jour : $memProg",
                                "Memorization updated: $memProg",
                                "Memorización actualizada: $memProg"
                            )
                        )
                        selectedAyah = null
                    }
                    ActionPill(Icons.Filled.Flag, s.reportError) {
                        showReportFor = ayah
                        selectedAyah = null
                    }
                }
                Text(
                    text = if (settings.language == AppLanguage.AR) {
                        "${s.provenance}: مجمع الملك فهد لطباعة المصحف الشريف · ${activeRiwaya.nameAr}"
                    } else {
                        "${s.provenance}: ${ayah.source} · ${ayah.edition} · ${ayah.verifiedAt}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    // Tafsir Comparison Sheet (Strictly separate per scholar — never merged or AI-generated)
    showTafsirFor?.let { ayah ->
        val refDigits = formatLocalizedDigits("${ayah.surahNumber}:${ayah.ayahNumber}", settings.useArabicIndicNumerals)
        ModalBottomSheet(onDismissRequest = { showTafsirFor = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (settings.language == AppLanguage.AR) "${s.tafsirComparison} · سورة ${surah.nameArabic} $refDigits" else "${s.tafsirComparison} · ${surah.nameLatin} $refDigits",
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

                TafsirAuthorCard(
                    if (settings.language == AppLanguage.AR) "التفسير الميسر" else "التفسير الميسر · At-Tafsir al-Muyassar",
                    ayah.tafsirMuyassar.ifBlank {
                        pickLang(
                            settings.language,
                            "حمّل السورة كاملة لعرض هذا التفسير.",
                            "Téléchargez la sourate complète pour afficher ce tafsir.",
                            "Download the full surah to view this tafsir.",
                            "Descarga la sura completa para ver este tafsir."
                        )
                    }
                )
                if (ayah.tafsirIbnKathir.isNotBlank()) {
                    TafsirAuthorCard(
                        if (settings.language == AppLanguage.AR) "تفسير ابن كثير" else "تفسير ابن كثير · Tafsir Ibn Kathir",
                        ayah.tafsirIbnKathir
                    )
                }
                if (ayah.tafsirSadi.isNotBlank()) {
                    TafsirAuthorCard(
                        if (settings.language == AppLanguage.AR) "تيسير الكريم الرحمن — السعدي" else "تيسير الكريم الرحمن · Tafsir As-Sa'di",
                        ayah.tafsirSadi
                    )
                }
                if (ayah.tafsirJalalayn.isNotBlank()) {
                    TafsirAuthorCard(
                        if (settings.language == AppLanguage.AR) "تفسير الجلالين" else "تفسير الجلالين · Tafsir al-Jalalayn",
                        ayah.tafsirJalalayn
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // Add Note Dialog
    showNoteFor?.let { ayah ->
        var noteText by remember { mutableStateOf("") }
        val refDigits = formatLocalizedDigits("${ayah.surahNumber}:${ayah.ayahNumber}", settings.useArabicIndicNumerals)
        AlertDialog(
            onDismissRequest = { showNoteFor = null },
            title = { Text("${s.addNote} · $refDigits") },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    placeholder = {
                        Text(
                            pickLang(
                                settings.language,
                                "اكتب تدبرًا أو ملاحظة دراسية...",
                                "Écrivez une réflexion ou une note d'étude...",
                                "Write a reflection or study note...",
                                "Escribe una reflexión o nota de estudio..."
                            )
                        )
                    }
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
        val refDigits = formatLocalizedDigits("${ayah.surahNumber}:${ayah.ayahNumber}", settings.useArabicIndicNumerals)
        AlertDialog(
            onDismissRequest = { showReportFor = null },
            title = { Text("${s.reportError} · $refDigits") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        pickLang(
                            settings.language,
                            "النص القرآني محمي بصرامة. يُسجّل بلاغك محليًا مع بيانات المصدر للمراجعة.",
                            "Le texte coranique est strictement protégé. Votre signalement est enregistré localement avec les métadonnées de provenance.",
                            "Quran text is strictly protected. Your report is logged locally with provenance metadata for verification.",
                            "El texto coránico está estrictamente protegido. Tu reporte se guarda localmente con metadatos para revisión."
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        placeholder = {
                            Text(
                                pickLang(
                                    settings.language,
                                    "صف الملاحظة في النص أو المرجع...",
                                    "Décrivez le problème de traduction ou de référence...",
                                    "Describe the translation/reference issue...",
                                    "Describe el problema en traducción o referencia..."
                                )
                            )
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (desc.isNotBlank()) {
                        viewModel.submitCorrectionReport("${ayah.surahNumber}:${ayah.ayahNumber}", "translation_or_tafsir", desc)
                        viewModel.showMessage(
                            pickLang(
                                settings.language,
                                "تم حفظ البلاغ في سجل المراجعة.",
                                "Signalement enregistré dans le journal de provenance.",
                                "Report saved in provenance log.",
                                "Reporte guardado en el registro."
                            )
                        )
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
                        Text(
                            pickLang(
                                settings.language,
                                "أنشئ مجموعة أولًا من تبويب المجموعات في المصحف.",
                                "Créez d'abord une collection dans l'onglet Collections du Coran.",
                                "Create a collection from the Quran Hub Collections tab first.",
                                "Crea primero una colección en la pestaña Colecciones."
                            )
                        )
                    } else {
                        collections.forEach { col ->
                            OutlinedButton(
                                onClick = {
                                    viewModel.addAyahToCollection(col.id, ayah.surahNumber, ayah.ayahNumber)
                                    viewModel.showMessage(
                                        pickLang(
                                            settings.language,
                                            "أُضيفت إلى ${col.title}",
                                            "Ajouté à ${col.title}",
                                            "Added to ${col.title}",
                                            "Añadido a ${col.title}"
                                        )
                                    )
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
            initialTab = studyInitialTab,
            onAddNote = {
                showNoteFor = targetAyah
                studyAyah = null
            },
            onExplainWithAi = { prompt ->
                studyAyah = null
                onExplainAyahWithAi(prompt)
            },
            onDismiss = {
                studyAyah = null
                studyInitialTab = 0
            },
        )
    }

    // El-Mohafez Index Sheet ("قائمة السور" | "الجزء")
    if (showIndexDrawer) {
        ElMohafezIndexSheet(
            settings = settings,
            currentSurahNumber = surahNumber,
            onSelectSurah = { targetSurah, startPage ->
                showIndexDrawer = false
                if (mushafMode && settings.activeRiwayaId == RiwayaCatalog.HAFS_ID) {
                    jumpRequestPage = startPage
                    jumpRequestTick++
                } else {
                    onSwitchSurah(targetSurah, 1)
                }
            },
            onSelectJuz = { juz ->
                showIndexDrawer = false
                scope.launch {
                    val page = viewModel.getFirstPageForJuz(juz)
                    if (page != null && mushafMode && settings.activeRiwayaId == RiwayaCatalog.HAFS_ID) {
                        jumpRequestPage = page
                        jumpRequestTick++
                    } else {
                        val sMeta = QuranCatalog.allSurahs.firstOrNull { it.startJuz >= juz } ?: QuranCatalog.allSurahs.last()
                        onSwitchSurah(sMeta.number, 1)
                    }
                }
            },
            onDismiss = { showIndexDrawer = false }
        )
    }

    // El-Mohafez User Log Sheet ("سجل المستخدم": المفضلة | الملاحظات | الفواصل | السجل)
    if (showUserLog) {
        ElMohafezUserLogSheet(
            settings = settings,
            bookmarks = bookmarks,
            notes = notes,
            history = history,
            onJumpToSurahAyah = { targetSurah, targetAyah, page ->
                showUserLog = false
                if (page != null && mushafMode && settings.activeRiwayaId == RiwayaCatalog.HAFS_ID) {
                    jumpRequestPage = page
                    jumpRequestTick++
                } else {
                    onSwitchSurah(targetSurah, targetAyah)
                }
            },
            onDeleteBookmark = { sn, an -> viewModel.toggleBookmark(sn, an, "", true) },
            onDeleteNote = { noteId -> viewModel.deleteNote(noteId) },
            onDismiss = { showUserLog = false }
        )
    }

    // El-Mohafez Quick Main Menu Sheet ("القائمة الرئيسية")
    if (showMainMenu) {
        ElMohafezMainMenuSheet(
            settings = settings,
            onOpenQuranHub = onBack,
            onOpenRiwayaSheet = { showRiwayaSheet = true },
            onOpenTafsirStudy = {
                val first = displayAyahs.firstOrNull()
                if (first != null) studyAyah = first else onNavigateRoute("library")
            },
            onNavigateRoute = { route -> onNavigateRoute(route) },
            onDismiss = { showMainMenu = false }
        )
    }

    if (showOptionsSheet) {
        ElMohafezOptionsSheet(
            settings = settings,
            mushafMode = mushafMode,
            hifzMaskLevel = hifzMaskLevel,
            onSetMushafMode = { enabled ->
                mushafMode = enabled
                viewModel.setMushafModeEnabled(enabled)
            },
            onSetDarkInkStyle = { viewModel.setMushafDarkInkStyle(it) },
            onSetArabicFont = { viewModel.setArabicFont(it) },
            onSetArabicFontSize = { viewModel.setArabicFontSize(it) },
            onSetLineHeight = { viewModel.setLineHeightMultiplier(it) },
            onSetTajwid = { viewModel.setTajwidColors(it) },
            onSetTranslationFr = { viewModel.setShowTranslationFr(it) },
            onSetTranslationEn = { viewModel.setShowTranslationEn(it) },
            onSetHifzMaskLevel = { lvl ->
                hifzMaskLevel = lvl
                revealedInteractive.clear()
            },
            onSetRepeat = { target, pause -> viewModel.setQuranRepeat(target, pause) },
            onSetAutoScroll = { viewModel.setAutoScroll(it) },
            onSetKeepScreenOn = { viewModel.setMushafKeepScreenOn(it) },
            onSetOrientation = { viewModel.setReaderOrientation(it) },
            onOpenRiwayaSheet = { showRiwayaSheet = true },
            onDismiss = { showOptionsSheet = false }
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
