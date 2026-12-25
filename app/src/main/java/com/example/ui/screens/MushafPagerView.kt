package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.catalog.QuranCatalog
import com.example.data.catalog.RiwayaCatalog
import com.example.data.local.AyahEntity
import com.example.data.local.BookmarkEntity
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.i18n.convertDigits
import com.example.i18n.pickLang
import com.example.service.AudioPlaybackState
import com.example.ui.RafiqViewModel
import com.example.ui.components.ArabicQuranText
import com.example.ui.components.formatLocalizedDigits
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalReadingVisuals
import kotlinx.coroutines.launch

/**
 * Pure helper for progressive Hifz word masking.
 * level 0 = full text; level 1 = keep first 2 words & mask remainder; level 2 = full mask.
 */
fun maskAyahForHifz(text: String, level: Int): String {
    return when (level) {
        1 -> {
            val words = text.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            if (words.size <= 2) "••••"
            else words.take(2).joinToString(" ") + "  " + words.drop(2).joinToString(" ") { "•••" }
        }
        2 -> "••••••"
        else -> text
    }
}

/**
 * Genuine RTL paginated Madani Mushaf reader (pages 1..604) backed exclusively by authentic
 * Room `ayahs.page` metadata for Hafs. Loads only the active page into memory to stay light
 * on 4 GB RAM devices (e.g., Samsung Galaxy A05s).
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun MushafPagerView(
    initialPage: Int,
    viewModel: RafiqViewModel,
    settings: UserSettings,
    audioState: AudioPlaybackState,
    bookmarks: List<BookmarkEntity>,
    hifzMaskLevel: Int,
    selectedStudyAyah: AyahEntity?,
    onOpenStudySheet: (AyahEntity) -> Unit,
    onSelectQuickActions: (AyahEntity) -> Unit,
    onPageChanged: (page: Int, firstAyah: AyahEntity?) -> Unit,
    externalJumpPage: Int? = null,
    externalJumpTick: Int = 0,
) {
    val s = LocalStrings.current
    val visuals = LocalReadingVisuals.current
    val scope = rememberCoroutineScope()
    val safeInitial = initialPage.coerceIn(1, 604) - 1
    val pagerState = rememberPagerState(initialPage = safeInitial) { 604 }
    var showJumpDialog by remember { mutableStateOf(false) }
    val revealedInSession = remember { mutableStateMapOf<Int, Boolean>() }

    // Sync initial page when jumping in from Surah/Juz/Hizb selection
    LaunchedEffect(initialPage) {
        val target = initialPage.coerceIn(1, 604) - 1
        if (pagerState.currentPage != target && kotlin.math.abs(pagerState.currentPage - target) > 1) {
            pagerState.scrollToPage(target)
        }
    }

    // Explicit jump triggered by side Index Drawer / User Log sheet
    LaunchedEffect(externalJumpTick) {
        if (externalJumpTick > 0 && externalJumpPage != null) {
            val target = (externalJumpPage.coerceIn(1, 604) - 1)
            pagerState.scrollToPage(target)
        }
    }

    // Clear per-ayah reveal state whenever mask mode toggles
    LaunchedEffect(hifzMaskLevel) {
        revealedInSession.clear()
    }

    // Auto-follow audio playback to the corresponding authentic page
    LaunchedEffect(audioState.surahNumber, audioState.currentAyahNumber, settings.autoScrollAudio) {
        if (settings.autoScrollAudio && audioState.surahNumber > 0 && audioState.currentAyahNumber > 0) {
            val targetPage = viewModel.getPageForAyah(audioState.surahNumber, audioState.currentAyahNumber)
            if (targetPage != null && targetPage in 1..604 && pagerState.currentPage != targetPage - 1) {
                pagerState.animateScrollToPage(targetPage - 1)
            }
        }
    }

    val currentPageNum = pagerState.currentPage + 1
    val currentPageAyahs by viewModel.observeAyahsForPage(currentPageNum)
        .collectAsStateWithLifecycle(initialValue = emptyList())

    LaunchedEffect(currentPageNum, currentPageAyahs.firstOrNull()?.globalNumber) {
        val first = currentPageAyahs.firstOrNull()
        onPageChanged(currentPageNum, first)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // RTL HorizontalPager so swiping right-to-left advances naturally through the Mushaf
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 0,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("mushaf_horizontal_pager"),
            ) { pageIndex ->
                val pageNumber = pageIndex + 1
                val pageAyahs by viewModel.observeAyahsForPage(pageNumber)
                    .collectAsStateWithLifecycle(initialValue = emptyList())

                MushafSinglePage(
                    pageNumber = pageNumber,
                    ayahs = pageAyahs,
                    settings = settings,
                    visuals = visuals,
                    audioState = audioState,
                    bookmarks = bookmarks,
                    hifzMaskLevel = hifzMaskLevel,
                    revealedInSession = revealedInSession,
                    selectedStudyAyah = selectedStudyAyah,
                    onToggleReveal = { gn -> revealedInSession[gn] = !(revealedInSession[gn] ?: false) },
                    onOpenStudySheet = onOpenStudySheet,
                    onSelectQuickActions = onSelectQuickActions,
                    onPlayAyah = { ayah ->
                        val meta = QuranCatalog.surahByNumber(ayah.surahNumber)
                        viewModel.audio.playAyahQueue(
                            ayah.surahNumber,
                            ayah.ayahNumber,
                            meta?.ayahCount ?: ayah.ayahNumber,
                            settings.activeReciterId
                        )
                    }
                )
            }
        }

        // Compact bottom navigation bar for page turning & direct jump
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 3.dp,
            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        if (pagerState.currentPage > 0) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                        }
                    },
                    enabled = pagerState.currentPage > 0,
                    modifier = Modifier.testTag("mushaf_prev_page_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = pickLang(settings.language, "الصفحة السابقة", "Page précédente", "Previous page", "Página anterior")
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    border = BorderStroke(0.8.dp, visuals.mushafBorder.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { showJumpDialog = true }
                        .testTag("mushaf_page_jump_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val firstAyah = currentPageAyahs.firstOrNull()
                        val surahLabel = firstAyah?.let {
                            val m = QuranCatalog.surahByNumber(it.surahNumber)
                            if (settings.language == AppLanguage.AR) m?.nameArabic else m?.nameLatin
                        }.orEmpty()
                        val pDisplay = formatLocalizedDigits(currentPageNum.toString(), settings.useArabicIndicNumerals)
                        val tDisplay = formatLocalizedDigits("604", settings.useArabicIndicNumerals)
                        val jDisplay = firstAyah?.juz?.let { formatLocalizedDigits(it.toString(), settings.useArabicIndicNumerals) }
                        Text(
                            text = buildString {
                                append("${s.pageLabel} $pDisplay / $tDisplay")
                                if (jDisplay != null) {
                                    append(" · ${s.juzLabel} $jDisplay")
                                    if (surahLabel.isNotBlank()) append(" · $surahLabel")
                                }
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = {
                        if (pagerState.currentPage < 603) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        }
                    },
                    enabled = pagerState.currentPage < 603,
                    modifier = Modifier.testTag("mushaf_next_page_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = pickLang(settings.language, "الصفحة التالية", "Page suivante", "Next page", "Página siguiente")
                    )
                }
            }
        }
    }

    if (showJumpDialog) {
        MushafJumpDialog(
            currentPage = currentPageNum,
            language = settings.language,
            arabicDigits = settings.useArabicIndicNumerals,
            viewModel = viewModel,
            onJumpToPage = { page ->
                showJumpDialog = false
                scope.launch { pagerState.scrollToPage((page - 1).coerceIn(0, 603)) }
            },
            onDismiss = { showJumpDialog = false }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
private fun MushafSinglePage(
    pageNumber: Int,
    ayahs: List<AyahEntity>,
    settings: UserSettings,
    visuals: com.example.ui.theme.ReadingVisuals,
    audioState: AudioPlaybackState,
    bookmarks: List<BookmarkEntity>,
    hifzMaskLevel: Int,
    revealedInSession: Map<Int, Boolean>,
    selectedStudyAyah: AyahEntity?,
    onToggleReveal: (Int) -> Unit,
    onOpenStudySheet: (AyahEntity) -> Unit,
    onSelectQuickActions: (AyahEntity) -> Unit,
    onPlayAyah: (AyahEntity) -> Unit,
) {
    val s = LocalStrings.current
    val scrollState = rememberScrollState()
    val surahNumbersOnPage = remember(ayahs) { ayahs.map { it.surahNumber }.distinct() }
    val firstAyah = ayahs.firstOrNull()
    val juzLabel = firstAyah?.juz
    val hizbLabel = firstAyah?.hizb

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .heightIn(min = 420.dp),
            shape = RoundedCornerShape(18.dp),
            color = visuals.mushafPaper,
            border = BorderStroke(1.6.dp, visuals.mushafBorder),
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Page Metadata Header (exact Juz, Hizb, Surah(s) from authentic Room rows)
                if (firstAyah != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val jHdr = juzLabel?.let { formatLocalizedDigits(it.toString(), settings.useArabicIndicNumerals) } ?: "—"
                        val hHdr = hizbLabel?.let { formatLocalizedDigits(it.toString(), settings.useArabicIndicNumerals) } ?: "—"
                        Text(
                            text = "${s.juzLabel} $jHdr · ${s.hizbLabel} $hHdr",
                            style = MaterialTheme.typography.labelMedium,
                            color = visuals.mushafBorder,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = surahNumbersOnPage.mapNotNull { QuranCatalog.surahByNumber(it)?.nameArabic }.joinToString(" · "),
                            fontFamily = AmiriFontFamily,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    HorizontalDivider(color = visuals.mushafBorder.copy(alpha = 0.45f))
                }

                if (ayahs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.dp)
                            val pageDisp = formatLocalizedDigits(pageNumber.toString(), settings.useArabicIndicNumerals)
                            Text(
                                text = pickLang(
                                    settings.language,
                                    "جارٍ تحميل الصفحة $pageDisp…",
                                    "Chargement de la page $pageDisp…",
                                    "Loading page $pageDisp…",
                                    "Cargando página $pageDisp…"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    // Render grouped by surah so headers and Basmala appear accurately where each surah begins
                    val grouped = remember(ayahs) {
                        buildList<Pair<Int, List<AyahEntity>>> {
                            var currentSn = -1
                            var bucket = mutableListOf<AyahEntity>()
                            ayahs.forEach { a ->
                                if (a.surahNumber != currentSn) {
                                    if (bucket.isNotEmpty()) add(currentSn to bucket)
                                    currentSn = a.surahNumber
                                    bucket = mutableListOf(a)
                                } else {
                                    bucket.add(a)
                                }
                            }
                            if (bucket.isNotEmpty()) add(currentSn to bucket)
                        }
                    }

                    grouped.forEach { (sn, groupAyahs) ->
                        val meta = QuranCatalog.surahByNumber(sn)
                        val startsHere = groupAyahs.firstOrNull()?.ayahNumber == 1
                        if (startsHere && meta != null) {
                            ElMohafezSurahHeader(
                                surahNameAr = meta.nameArabic,
                                subtitle = if (settings.language == AppLanguage.AR) {
                                    "${formatLocalizedDigits(meta.ayahCount.toString(), settings.useArabicIndicNumerals)} ${s.versesCount} · ${if (meta.revelationType == "meccan") s.mechan else s.medinan}"
                                } else {
                                    "${meta.nameLatin} · ${formatLocalizedDigits(meta.ayahCount.toString(), settings.useArabicIndicNumerals)} ${s.versesCount} · ${if (meta.revelationType == "meccan") s.mechan else s.medinan}"
                                },
                                borderColor = visuals.mushafBorder,
                                paperColor = visuals.mushafPaper
                            )
                            if (sn != 1 && sn != 9) {
                                ArabicQuranText(
                                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    textAlign = TextAlign.Center,
                                    fontSizeOverrideSp = (settings.arabicFontSizeSp * 0.88f)
                                )
                            }
                        }

                        // Continuous RTL block with tappable / long-clickable verse segments
                        groupAyahs.forEach { ayah ->
                            val isPlaying = audioState.surahNumber == ayah.surahNumber &&
                                audioState.currentAyahNumber == ayah.ayahNumber &&
                                audioState.isPlaying
                            val isStudySelected = selectedStudyAyah?.globalNumber == ayah.globalNumber
                            val isBookmarked = bookmarks.any { it.surahNumber == ayah.surahNumber && it.ayahNumber == ayah.ayahNumber }
                            val isMasked = hifzMaskLevel > 0 && !(revealedInSession[ayah.globalNumber] ?: false)
                            val displayText = if (isMasked) maskAyahForHifz(ayah.textUthmani, hifzMaskLevel) else ayah.textUthmani

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .combinedClickable(
                                        onClick = {
                                            if (isMasked) onToggleReveal(ayah.globalNumber)
                                            else onSelectQuickActions(ayah)
                                        },
                                        onLongClick = { onOpenStudySheet(ayah) }
                                    )
                                    .testTag("mushaf_page_${pageNumber}_ayah_${ayah.surahNumber}_${ayah.ayahNumber}"),
                                shape = RoundedCornerShape(10.dp),
                                color = when {
                                    isStudySelected -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                                    isPlaying -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                    else -> visuals.mushafPaper
                                },
                                border = when {
                                    isStudySelected -> BorderStroke(1.2.dp, MaterialTheme.colorScheme.secondary)
                                    isPlaying -> BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                                    else -> null
                                }
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val suffix = buildString {
                                        if (ayah.sajda) append(" ۩")
                                    }
                                    ArabicQuranText(
                                        text = displayText + suffix,
                                        ayahNumber = ayah.ayahNumber,
                                        tajwidEnabled = settings.tajwidColorsEnabled && !isMasked,
                                        textAlign = TextAlign.Right,
                                        fontSizeOverrideSp = settings.arabicFontSizeSp
                                    )
                                    if (hifzMaskLevel > 0) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            IconButton(
                                                onClick = { onToggleReveal(ayah.globalNumber) },
                                                modifier = Modifier.testTag("mushaf_reveal_${ayah.ayahNumber}")
                                            ) {
                                                Icon(
                                                    imageVector = if (isMasked) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                                    contentDescription = if (isMasked) {
                                                        pickLang(settings.language, "إظهار الآية", "Révéler le verset", "Reveal verse", "Mostrar aleya")
                                                    } else {
                                                        pickLang(settings.language, "إخفاء الآية", "Masquer le verset", "Hide verse", "Ocultar aleya")
                                                    },
                                                    modifier = Modifier.size(18.dp),
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            IconButton(onClick = { onPlayAyah(ayah) }) {
                                                Icon(Icons.Filled.PlayArrow, contentDescription = s.listenAyah, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                    if (isBookmarked) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Bookmark,
                                                contentDescription = s.bookmarked,
                                                modifier = Modifier.size(13.dp),
                                                tint = MaterialTheme.colorScheme.secondary
                                            )
                                            Text(
                                                text = formatLocalizedDigits("${ayah.surahNumber}:${ayah.ayahNumber}", settings.useArabicIndicNumerals),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                    }
                                    if (settings.showTranslationFr && ayah.translationFr.isNotBlank()) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                            Text(
                                                text = "${ayah.surahNumber}:${ayah.ayahNumber} · ${ayah.translationFr}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                    if (settings.showTranslationEn && ayah.translationEn.isNotBlank()) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                            Text(
                                                text = ayah.translationEn,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Accessible numbered chips row for direct single-tap access to Tafsir & Asbab al-Nuzul
                    Spacer(Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ayahs.forEach { a ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .combinedClickable(
                                        onClick = { onOpenStudySheet(a) },
                                        onLongClick = { onOpenStudySheet(a) }
                                    )
                                    .testTag("mushaf_ayah_chip_${a.ayahNumber}")
                            ) {
                                Text(
                                    text = "﴿${formatLocalizedDigits(a.ayahNumber.toString(), settings.useArabicIndicNumerals)}﴾",
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    HorizontalDivider(color = visuals.mushafBorder.copy(alpha = 0.35f))
                    val riwayaInfo = remember(settings.activeRiwayaId) { RiwayaCatalog.byId(settings.activeRiwayaId) }
                    val jStr = formatLocalizedDigits((juzLabel ?: 1).toString(), settings.useArabicIndicNumerals)
                    val hStr = formatLocalizedDigits((hizbLabel ?: 1).toString(), settings.useArabicIndicNumerals)
                    val pBadge = formatLocalizedDigits(pageNumber.toString(), settings.useArabicIndicNumerals)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .testTag("mushaf_page_footer_$pageNumber"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (settings.language == AppLanguage.AR) riwayaInfo.nameAr else riwayaInfo.name(settings.language).substringBefore(" '"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = visuals.mushafBorder.copy(alpha = 0.16f),
                            border = BorderStroke(0.8.dp, visuals.mushafBorder.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = "﴿$pBadge﴾",
                                fontFamily = AmiriFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "${s.juzLabel} $jStr · ${s.hizbLabel} $hStr",
                            style = MaterialTheme.typography.labelSmall,
                            color = visuals.mushafBorder
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ElMohafezSurahHeader(
    surahNameAr: String,
    subtitle: String,
    borderColor: Color,
    paperColor: Color,
) {
    val gold = Color(0xFFD4A024)
    val darkMedallion = MaterialTheme.colorScheme.surfaceContainerLowest
    val accentGreen = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
        ) {
            val w = size.width
            val h = size.height
            // Outer scalloped-corner ornate border
            drawRoundRect(
                color = darkMedallion,
                topLeft = Offset(4f, 4f),
                size = Size(w - 8f, h - 8f),
                cornerRadius = CornerRadius(24f, 24f)
            )
            drawRoundRect(
                color = gold.copy(alpha = 0.85f),
                topLeft = Offset(4f, 4f),
                size = Size(w - 8f, h - 8f),
                cornerRadius = CornerRadius(24f, 24f),
                style = Stroke(width = 3f)
            )
            drawRoundRect(
                color = borderColor.copy(alpha = 0.45f),
                topLeft = Offset(12f, 10f),
                size = Size(w - 24f, h - 20f),
                cornerRadius = CornerRadius(18f, 18f),
                style = Stroke(width = 1.5f)
            )
            // Left and right floral golden rosettes
            val rosetteOffsets = listOf(w * 0.10f, w * 0.90f)
            rosetteOffsets.forEach { cx ->
                val cy = h / 2f
                drawCircle(color = accentGreen.copy(alpha = 0.25f), radius = 20f, center = Offset(cx, cy))
                drawCircle(color = gold.copy(alpha = 0.9f), radius = 14f, center = Offset(cx, cy), style = Stroke(width = 2.2f))
                val diamond = Path().apply {
                    moveTo(cx, cy - 10f)
                    lineTo(cx + 10f, cy)
                    lineTo(cx, cy + 10f)
                    lineTo(cx - 10f, cy)
                    close()
                }
                drawPath(diamond, color = gold.copy(alpha = 0.65f))
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth(0.68f)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "سُورَةُ $surahNameAr",
                fontFamily = AmiriFontFamily,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MushafJumpDialog(
    currentPage: Int,
    language: AppLanguage,
    arabicDigits: Boolean,
    viewModel: RafiqViewModel,
    onJumpToPage: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var pageInput by remember { mutableStateOf(formatLocalizedDigits(currentPage.toString(), arabicDigits)) }
    var juzInput by remember { mutableStateOf("") }
    var hizbInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val r1 = formatLocalizedDigits("1", arabicDigits)
    val r30 = formatLocalizedDigits("30", arabicDigits)
    val r60 = formatLocalizedDigits("60", arabicDigits)
    val r604 = formatLocalizedDigits("604", arabicDigits)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                pickLang(
                    language,
                    "الانتقال إلى صفحة / جزء / حزب",
                    "Aller à une page / Juz / Hizb",
                    "Jump to page / Juz / Hizb",
                    "Ir a página / Yuz / Hizb"
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = pageInput,
                    onValueChange = {
                        pageInput = it.filter { ch -> ch.isDigit() || ch in '٠'..'٩' }.take(3)
                        errorMsg = null
                    },
                    label = { Text(pickLang(language, "الصفحة ($r1 – $r604)", "Page ($r1 – $r604)", "Page ($r1 – $r604)", "Página ($r1 – $r604)")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("mushaf_jump_page_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = juzInput,
                        onValueChange = { juzInput = it.filter { ch -> ch.isDigit() || ch in '٠'..'٩' }.take(2) },
                        label = { Text(pickLang(language, "الجزء ($r1–$r30)", "Juz ($r1–$r30)", "Juz ($r1–$r30)", "Yuz ($r1–$r30)")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = hizbInput,
                        onValueChange = { hizbInput = it.filter { ch -> ch.isDigit() || ch in '٠'..'٩' }.take(2) },
                        label = { Text(pickLang(language, "الحزب ($r1–$r60)", "Hizb ($r1–$r60)", "Hizb ($r1–$r60)", "Hizb ($r1–$r60)")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                if (errorMsg != null) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onJumpToPage(1) }, modifier = Modifier.weight(1f)) {
                        Text(pickLang(language, "ص $r1", "p. $r1", "p. $r1", "p. $r1"))
                    }
                    OutlinedButton(onClick = { onJumpToPage(293) }, modifier = Modifier.weight(1f)) {
                        Text(pickLang(language, "الكهف", "Al-Kahf", "Al-Kahf", "Al-Kahf"))
                    }
                    OutlinedButton(onClick = { onJumpToPage(604) }, modifier = Modifier.weight(1f)) {
                        Text(pickLang(language, "ص $r604", "p. $r604", "p. $r604", "p. $r604"))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val j = convertDigits(juzInput, false).toIntOrNull()
                    val h = convertDigits(hizbInput, false).toIntOrNull()
                    val p = convertDigits(pageInput, false).toIntOrNull()
                    scope.launch {
                        when {
                            j != null && j in 1..30 -> {
                                val target = viewModel.getFirstPageForJuz(j)
                                val jDisp = formatLocalizedDigits(j.toString(), arabicDigits)
                                if (target != null) onJumpToPage(target)
                                else errorMsg = pickLang(language, "الجزء $jDisp غير متوفر دون اتصال.", "Juz $jDisp introuvable hors ligne.", "Juz $jDisp unavailable offline.", "Yuz $jDisp no disponible sin conexión.")
                            }
                            h != null && h in 1..60 -> {
                                val target = viewModel.getFirstPageForHizb(h)
                                val hDisp = formatLocalizedDigits(h.toString(), arabicDigits)
                                if (target != null) onJumpToPage(target)
                                else errorMsg = pickLang(language, "الحزب $hDisp غير متوفر دون اتصال.", "Hizb $hDisp introuvable hors ligne.", "Hizb $hDisp unavailable offline.", "Hizb $hDisp no disponible sin conexión.")
                            }
                            p != null && p in 1..604 -> onJumpToPage(p)
                            else -> errorMsg = pickLang(
                                language,
                                "أدخل صفحة ($r1–$r604) أو جزءاً ($r1–$r30) أو حزباً ($r1–$r60).",
                                "Entrez une page ($r1–$r604), un Juz ($r1–$r30) ou un Hizb ($r1–$r60).",
                                "Enter a page ($r1–$r604), Juz ($r1–$r30), or Hizb ($r1–$r60).",
                                "Ingresa una página ($r1–$r604), Yuz ($r1–$r30) o Hizb ($r1–$r60)."
                            )
                        }
                    }
                },
                modifier = Modifier.testTag("mushaf_jump_confirm_btn")
            ) { Text(pickLang(language, "فتح", "Ouvrir", "Open", "Abrir")) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(pickLang(language, "إلغاء", "Annuler", "Cancel", "Cancelar")) }
        }
    )
}
