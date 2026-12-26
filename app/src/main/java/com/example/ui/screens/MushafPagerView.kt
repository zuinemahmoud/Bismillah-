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
import androidx.compose.material.icons.filled.KeyboardArrowDown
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
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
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
import com.example.ui.components.formatArabicWithTajwid
import com.example.ui.components.formatLocalizedDigits
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFamily
import com.example.ui.theme.ArabicFontChoice
import com.example.ui.theme.LocalReadingVisuals
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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
 * Pure helper generating authentic El-Mohafez Hizb metadata for the bottom bar.
 */
fun formatHizbFooterLabel(
    hizb: Int,
    juz: Int,
    lang: AppLanguage,
    arabicDigits: Boolean,
): String {
    val hStr = formatLocalizedDigits(hizb.toString(), arabicDigits)
    val jStr = formatLocalizedDigits(juz.toString(), arabicDigits)
    return when (lang) {
        AppLanguage.AR -> "الحزب $hStr · الجزء $jStr"
        AppLanguage.FR -> "Hizb $hStr · Juz $jStr"
        AppLanguage.EN -> "Hizb $hStr · Juz $jStr"
        AppLanguage.ES -> "Hizb $hStr · Yuz $jStr"
    }
}

/**
 * Genuine RTL paginated Mushaf reader (pages 1..604) faithfully styled after El-Mohafez Quran:
 * - Matte obsidian dark-ink canvas with warm ivory calligraphy (toggleable with theme paper)
 * - Ornate gold & teal floral arabesque Surah Header cartouche
 * - Continuous justified RTL Quranic script with inline diamond ayah markers & subtle teal Tajwid accents
 * - Bottom bar matching El-Mohafez: Hizb/Juz label · compact page jump pill (٥٠ ⌄) · active Riwayah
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
    onOpenRiwayaSheet: () -> Unit = {},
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

    val darkInk = settings.mushafDarkInkStyle
    val barBg = if (darkInk) Color(0xFF101114) else MaterialTheme.colorScheme.surfaceContainerLow
    val barInk = if (darkInk) Color(0xFFE7E2D6) else MaterialTheme.colorScheme.onSurface
    val barMuted = if (darkInk) Color(0xFF9C988E) else MaterialTheme.colorScheme.onSurfaceVariant
    val gold = Color(0xFFD4AA49)

    LaunchedEffect(initialPage) {
        val target = initialPage.coerceIn(1, 604) - 1
        if (pagerState.currentPage != target && kotlin.math.abs(pagerState.currentPage - target) > 1) {
            pagerState.scrollToPage(target)
        }
    }

    LaunchedEffect(externalJumpTick) {
        if (externalJumpTick > 0 && externalJumpPage != null) {
            val target = (externalJumpPage.coerceIn(1, 604) - 1)
            pagerState.scrollToPage(target)
        }
    }

    LaunchedEffect(hifzMaskLevel) {
        revealedInSession.clear()
    }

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
        onPageChanged(currentPageNum, currentPageAyahs.firstOrNull())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (darkInk) Color(0xFF0A0B0D) else MaterialTheme.colorScheme.background)
    ) {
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
                    darkInk = darkInk,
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

        // Authentic El-Mohafez Bottom Bar: Riwayah · Compact Page Pill (٥٠ ⌄) · Hizb/Juz
        val firstAyah = currentPageAyahs.firstOrNull()
        val riwayaInfo = remember(settings.activeRiwayaId) { RiwayaCatalog.byId(settings.activeRiwayaId) }
        val pDisplay = formatLocalizedDigits(currentPageNum.toString(), settings.useArabicIndicNumerals)
        val hizbFooter = firstAyah?.let {
            formatHizbFooterLabel(it.hizb, it.juz, settings.language, settings.useArabicIndicNumerals)
        } ?: "${s.pageLabel} $pDisplay"

        Surface(
            color = barBg,
            border = BorderStroke(0.5.dp, if (darkInk) gold.copy(alpha = 0.2f) else MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Hizb / Juz side label
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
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
                            contentDescription = pickLang(settings.language, "الصفحة السابقة", "Page précédente", "Previous page", "Página anterior"),
                            tint = if (pagerState.currentPage > 0) barMuted else barMuted.copy(alpha = 0.3f)
                        )
                    }
                    Text(
                        text = hizbFooter,
                        style = MaterialTheme.typography.labelSmall,
                        color = barMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Centered El-Mohafez page pill: ٥٠ ⌄
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (darkInk) Color(0xFF1D1F24) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                    border = BorderStroke(0.8.dp, gold.copy(alpha = if (darkInk) 0.45f else 0.6f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { showJumpDialog = true }
                        .testTag("mushaf_page_jump_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = pDisplay,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (darkInk) gold else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = pickLang(settings.language, "الانتقال إلى صفحة", "Aller à la page", "Jump to page", "Ir a página"),
                            tint = if (darkInk) gold else MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Riwayah side label (tappable) + next page arrow
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (settings.language == AppLanguage.AR) riwayaInfo.nameAr else riwayaInfo.name(settings.language).substringBefore(" '"),
                        style = MaterialTheme.typography.labelSmall,
                        color = barInk.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onOpenRiwayaSheet() }
                            .padding(horizontal = 4.dp)
                    )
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
                            contentDescription = pickLang(settings.language, "الصفحة التالية", "Page suivante", "Next page", "Página siguiente"),
                            tint = if (pagerState.currentPage < 603) barMuted else barMuted.copy(alpha = 0.3f)
                        )
                    }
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
    darkInk: Boolean,
    onToggleReveal: (Int) -> Unit,
    onOpenStudySheet: (AyahEntity) -> Unit,
    onSelectQuickActions: (AyahEntity) -> Unit,
    onPlayAyah: (AyahEntity) -> Unit,
) {
    val s = LocalStrings.current
    val scrollState = rememberScrollState()

    val pageSurface = if (darkInk) Color(0xFF0D0E10) else visuals.mushafPaper
    val pageBorder = if (darkInk) Color(0xFFC9A23F).copy(alpha = 0.32f) else visuals.mushafBorder
    val inkPrimary = if (darkInk) Color(0xFFF3EFE4) else MaterialTheme.colorScheme.onSurface
    val goldAccent = Color(0xFFD4AA49)
    val tealAccent = Color(0xFF42C2B6)
    val markerColor = if (darkInk) Color(0xFFE7E2D4) else visuals.mushafBorder
    val activeFont = remember(settings.arabicFont) {
        if (settings.arabicFont == ArabicFontChoice.AMIRI) AmiriQuranFamily
        else settings.arabicFont.toFontFamily()
    }
    val hasTranslationsOn = settings.showTranslationFr || settings.showTranslationEn

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = if (darkInk) 4.dp else 10.dp, vertical = if (darkInk) 2.dp else 8.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .heightIn(min = 480.dp),
            shape = RoundedCornerShape(if (darkInk) 10.dp else 18.dp),
            color = pageSurface,
            border = if (darkInk) BorderStroke(0.6.dp, pageBorder) else BorderStroke(1.6.dp, pageBorder),
            shadowElevation = if (darkInk) 0.dp else 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (ayahs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 2.dp,
                                color = if (darkInk) goldAccent else MaterialTheme.colorScheme.primary
                            )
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
                                color = if (darkInk) Color(0xFFB5B0A4) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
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

                    val bookmarkedKeys = remember(bookmarks) {
                        bookmarks.map { it.surahNumber to it.ayahNumber }.toSet()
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
                                    "${meta.nameLatin} · ${formatLocalizedDigits(meta.ayahCount.toString(), settings.useArabicIndicNumerals)} ${s.versesCount}"
                                },
                                darkInk = darkInk,
                                borderColor = pageBorder,
                            )
                            if (sn != 1 && sn != 9) {
                                ArabicQuranText(
                                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    textAlign = TextAlign.Center,
                                    fontSizeOverrideSp = (settings.arabicFontSizeSp * 0.86f).coerceIn(18f, 30f),
                                    textColorOverride = inkPrimary,
                                    fontFamilyOverride = activeFont,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                        }

                        if (!hasTranslationsOn && hifzMaskLevel == 0) {
                            // TRUE CONTINUOUS EL-MOHAFEZ MUSHAF FLOW (just like reference photo ca4f49f8.jpg!)
                            val continuousAnnotated = remember(
                                groupAyahs,
                                settings.tajwidColorsEnabled,
                                settings.useArabicIndicNumerals,
                                audioState.surahNumber,
                                audioState.currentAyahNumber,
                                audioState.isPlaying,
                                selectedStudyAyah?.globalNumber,
                                bookmarkedKeys,
                                darkInk
                            ) {
                                buildAnnotatedString {
                                    groupAyahs.forEachIndexed { idx, ayah ->
                                        val isPlaying = audioState.surahNumber == ayah.surahNumber &&
                                            audioState.currentAyahNumber == ayah.ayahNumber &&
                                            audioState.isPlaying
                                        val isStudySelected = selectedStudyAyah?.globalNumber == ayah.globalNumber
                                        val isBookmarked = (ayah.surahNumber to ayah.ayahNumber) in bookmarkedKeys
                                        val bgHighlight = when {
                                            isStudySelected -> goldAccent.copy(alpha = 0.24f)
                                            isPlaying -> tealAccent.copy(alpha = 0.22f)
                                            else -> Color.Transparent
                                        }
                                        val verseAnnotated = formatArabicWithTajwid(
                                            text = ayah.textUthmani + if (ayah.sajda) " ۩" else "",
                                            enabled = settings.tajwidColorsEnabled,
                                            darkInkTealStyle = darkInk
                                        )
                                        withLink(
                                            LinkAnnotation.Clickable(
                                                tag = "ayah_${ayah.globalNumber}",
                                                styles = TextLinkStyles(
                                                    style = SpanStyle(background = bgHighlight)
                                                ),
                                                linkInteractionListener = {
                                                    onSelectQuickActions(ayah)
                                                }
                                            )
                                        ) {
                                            append(verseAnnotated)
                                            append(" ")
                                            val numStr = formatLocalizedDigits(
                                                ayah.ayahNumber.toString(),
                                                useArabicIndic = if (settings.language == AppLanguage.AR && !settings.useArabicIndicNumerals) false else settings.useArabicIndicNumerals
                                            )
                                            withStyle(
                                                SpanStyle(
                                                    color = if (isBookmarked) goldAccent else markerColor,
                                                    fontSize = (settings.arabicFontSizeSp * 0.72f).sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            ) {
                                                append("﴿$numStr﴾")
                                            }
                                            if (idx < groupAyahs.lastIndex) append(" ")
                                        }
                                    }
                                }
                            }

                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = continuousAnnotated,
                                    fontFamily = activeFont,
                                    fontSize = settings.arabicFontSizeSp.sp,
                                    lineHeight = (settings.arabicFontSizeSp * (settings.lineHeightMultiplier.coerceAtLeast(1.95f))).sp,
                                    textAlign = TextAlign.Justify,
                                    color = inkPrimary,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp, vertical = 4.dp)
                                        .testTag("mushaf_page_${pageNumber}_continuous_text")
                                )
                            }
                        } else {
                            // Interactive Hifz Masking / Translation view (when explicitly requested by user)
                            groupAyahs.forEach { ayah ->
                                val isPlaying = audioState.surahNumber == ayah.surahNumber &&
                                    audioState.currentAyahNumber == ayah.ayahNumber &&
                                    audioState.isPlaying
                                val isStudySelected = selectedStudyAyah?.globalNumber == ayah.globalNumber
                                val isBookmarked = (ayah.surahNumber to ayah.ayahNumber) in bookmarkedKeys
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
                                        isStudySelected -> goldAccent.copy(alpha = 0.16f)
                                        isPlaying -> tealAccent.copy(alpha = 0.16f)
                                        else -> Color.Transparent
                                    },
                                    border = when {
                                        isStudySelected -> BorderStroke(1.dp, goldAccent)
                                        isPlaying -> BorderStroke(1.dp, tealAccent)
                                        else -> null
                                    }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        ArabicQuranText(
                                            text = displayText + if (ayah.sajda) " ۩" else "",
                                            ayahNumber = ayah.ayahNumber,
                                            tajwidEnabled = settings.tajwidColorsEnabled && !isMasked,
                                            darkInkTealStyle = darkInk,
                                            textAlign = TextAlign.Right,
                                            fontSizeOverrideSp = settings.arabicFontSizeSp,
                                            textColorOverride = inkPrimary,
                                            fontFamilyOverride = activeFont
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
                                                        tint = if (darkInk) goldAccent else MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                                IconButton(onClick = { onPlayAyah(ayah) }) {
                                                    Icon(
                                                        Icons.Filled.PlayArrow,
                                                        contentDescription = s.listenAyah,
                                                        modifier = Modifier.size(18.dp),
                                                        tint = inkPrimary
                                                    )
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
                                                    tint = goldAccent
                                                )
                                                Text(
                                                    text = formatLocalizedDigits("${ayah.surahNumber}:${ayah.ayahNumber}", settings.useArabicIndicNumerals),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = goldAccent
                                                )
                                            }
                                        }
                                        if (settings.showTranslationFr && ayah.translationFr.isNotBlank()) {
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                                Text(
                                                    text = "${ayah.surahNumber}:${ayah.ayahNumber} · ${ayah.translationFr}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = if (darkInk) Color(0xFFBCB7AA) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        }
                                        if (settings.showTranslationEn && ayah.translationEn.isNotBlank()) {
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                                Text(
                                                    text = ayah.translationEn,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (darkInk) Color(0xFFA8A396) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Subtle quick ayah selector row at foot of page for single-tap Tafsir & Study access
                    Spacer(Modifier.height(6.dp))
                    HorizontalDivider(color = pageBorder.copy(alpha = 0.25f))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ayahs.forEach { a ->
                            val isSaved = (a.surahNumber to a.ayahNumber) in bookmarkedKeys
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSaved) goldAccent.copy(alpha = 0.2f)
                                else if (darkInk) Color(0xFF1A1C21) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                border = if (isSaved) BorderStroke(0.8.dp, goldAccent) else null,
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
                                    fontSize = 13.sp,
                                    color = if (isSaved || darkInk) goldAccent else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Ornate El-Mohafez inspired Surah Header Cartouche:
 * Dark centered calligraphic plaque flanked by symmetrical golden-amber & teal floral rosettes.
 */
@Composable
private fun ElMohafezSurahHeader(
    surahNameAr: String,
    subtitle: String,
    darkInk: Boolean,
    borderColor: Color,
) {
    val gold = Color(0xFFD4AA49)
    val teal = Color(0xFF3E9C94)
    val cream = Color(0xFFF3EFE2)
    val plaqueBg = if (darkInk) Color(0xFF0A0B0D) else MaterialTheme.colorScheme.surfaceContainerLowest
    val inkText = if (darkInk) cream else MaterialTheme.colorScheme.onSurface

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
        ) {
            val w = size.width
            val h = size.height
            val cy = h / 2f

            // Outer ornate frame
            drawRoundRect(
                color = plaqueBg,
                topLeft = Offset(4f, 4f),
                size = Size(w - 8f, h - 8f),
                cornerRadius = CornerRadius(h * 0.45f, h * 0.45f)
            )
            drawRoundRect(
                color = gold.copy(alpha = 0.9f),
                topLeft = Offset(4f, 4f),
                size = Size(w - 8f, h - 8f),
                cornerRadius = CornerRadius(h * 0.45f, h * 0.45f),
                style = Stroke(width = 2.6f)
            )
            drawRoundRect(
                color = borderColor.copy(alpha = 0.55f),
                topLeft = Offset(10f, 9f),
                size = Size(w - 20f, h - 18f),
                cornerRadius = CornerRadius(h * 0.36f, h * 0.36f),
                style = Stroke(width = 1.2f)
            )

            // Center cartouche plaque enclosing the Surah calligraphy
            val plaqueW = w * 0.52f
            val plaqueX = (w - plaqueW) / 2f
            drawRoundRect(
                color = plaqueBg,
                topLeft = Offset(plaqueX, 7f),
                size = Size(plaqueW, h - 14f),
                cornerRadius = CornerRadius(h * 0.38f, h * 0.38f)
            )
            drawRoundRect(
                color = gold.copy(alpha = 0.85f),
                topLeft = Offset(plaqueX, 7f),
                size = Size(plaqueW, h - 14f),
                cornerRadius = CornerRadius(h * 0.38f, h * 0.38f),
                style = Stroke(width = 1.8f)
            )

            // Left & right floral arabesque rosettes (gold petals + teal core + cream center)
            listOf(w * 0.13f, w * 0.87f).forEach { cx ->
                // 8-petal floral ring
                for (k in 0 until 8) {
                    val angle = k * PI / 4.0
                    val px = cx + (13f * cos(angle)).toFloat()
                    val py = cy + (13f * sin(angle)).toFloat()
                    drawCircle(
                        color = if (k % 2 == 0) gold.copy(alpha = 0.82f) else teal.copy(alpha = 0.65f),
                        radius = 6.5f,
                        center = Offset(px, py)
                    )
                }
                drawCircle(color = plaqueBg, radius = 9.5f, center = Offset(cx, cy))
                drawCircle(color = gold.copy(alpha = 0.9f), radius = 9.5f, center = Offset(cx, cy), style = Stroke(width = 1.4f))
                val star = Path().apply {
                    moveTo(cx, cy - 5.5f)
                    lineTo(cx + 5.5f, cy)
                    lineTo(cx, cy + 5.5f)
                    lineTo(cx - 5.5f, cy)
                    close()
                }
                drawPath(star, color = cream.copy(alpha = 0.88f))
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth(0.50f)
                .padding(horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "سُورَةُ $surahNameAr",
                fontFamily = AmiriQuranFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.Normal,
                color = inkText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = gold.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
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
