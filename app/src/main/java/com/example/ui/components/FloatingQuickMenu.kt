package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalLibrary
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Podcasts
import androidx.compose.material.icons.outlined.Radio
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.service.AudioPlaybackState
import kotlin.math.roundToInt

/** Pure helper: snap released X position to physical "left" or "right" screen edge. */
fun snapFloatingMenuDockSide(centerX: Float, containerWidth: Float): String {
    if (containerWidth <= 0f) return "right"
    return if (centerX < containerWidth / 2f) "left" else "right"
}

/** Pure helper: clamp vertical bias so the handle never hides behind top/bottom system chrome. */
fun clampFloatingMenuVerticalBias(bias: Float): Float = bias.coerceIn(0f, 0.72f)

data class QuickMenuItem(
    val key: String,
    val labelAr: String,
    val labelFr: String,
    val labelEn: String,
    val icon: ImageVector,
    val labelEs: String = labelEn,
    val category: String = "general",
) {
    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> labelAr
        AppLanguage.EN -> labelEn
        AppLanguage.FR -> labelFr
        AppLanguage.ES -> labelEs
    }
}

/**
 * Complete catalog of ALL app modules integrated into the intelligent floating hub.
 * Every icon is distinct and sober (outlined monochrome styling).
 */
val AllQuickMenuItems: List<QuickMenuItem> = listOf(
    QuickMenuItem("home", "الرئيسية", "Accueil", "Home", Icons.Outlined.Home, "Inicio", "core"),
    QuickMenuItem("quran", "القرآن", "Coran", "Quran", Icons.AutoMirrored.Filled.MenuBook, "Corán", "core"),
    QuickMenuItem("hadith", "الحديث", "Hadith", "Hadith", Icons.Outlined.AutoAwesome, "Hadiz", "core"),
    QuickMenuItem("resume_quran", "متابعة الورد", "Reprendre", "Resume", Icons.Outlined.BookmarkBorder, "Continuar", "core"),
    QuickMenuItem("quran_scripts", "المصاحف", "Éditions Coran", "Mushaf Scripts", Icons.Outlined.Palette, "Ediciones", "core"),
    QuickMenuItem("library", "المكتبة", "Bibliothèque", "Library", Icons.Outlined.LocalLibrary, "Biblioteca", "knowledge"),
    QuickMenuItem("radio_popup", "راديو عائم", "Pop-up Radio", "Radio Pop-up", Icons.Outlined.Radio, "Radio flotante", "media"),
    QuickMenuItem("audio_hub", "الصوتيات", "Audio", "Audio", Icons.Outlined.Headphones, "Audio", "media"),
    QuickMenuItem("radio", "الإذاعة", "Radios", "Radios", Icons.Outlined.Radio, "Radios", "media"),
    QuickMenuItem("podcasts", "البودكاست", "Podcasts", "Podcasts", Icons.Outlined.Podcasts, "Pódcasts", "media"),
    QuickMenuItem("downloads", "التنزيلات", "Hors ligne", "Downloads", Icons.Outlined.CloudDownload, "Descargas", "media"),
    QuickMenuItem("faqih", "الفقيه", "Al-Faqih", "Al-Faqih", Icons.Outlined.AutoAwesome, "Al-Faqih", "core"),
    QuickMenuItem("prayers", "الصلاة", "Prières", "Prayers", Icons.Outlined.AccessTime, "Oraciones", "worship"),
    QuickMenuItem("qibla", "القبلة", "Qibla", "Qibla", Icons.Outlined.Explore, "Qibla", "worship"),
    QuickMenuItem("adhkar", "الأذكار", "Adhkar", "Adhkar", Icons.Outlined.VolunteerActivism, "Adhkar", "worship"),
    QuickMenuItem("tasbih", "التسبيح", "Tasbih", "Tasbih", Icons.Outlined.TouchApp, "Tasbih", "worship"),
    QuickMenuItem("memorization", "الحفظ", "Hifz", "Hifz", Icons.Outlined.RecordVoiceOver, "Memorización", "knowledge"),
    QuickMenuItem("tajwid", "التجويد", "Tajwid", "Tajwid", Icons.Outlined.Palette, "Tajwid", "knowledge"),
    QuickMenuItem("calendar", "التقويم", "Calendrier", "Calendar", Icons.Outlined.CalendarMonth, "Calendario", "worship"),
    QuickMenuItem("ramadan", "رمضان", "Ramadan", "Ramadan", Icons.Outlined.NightsStay, "Ramadán", "worship"),
    QuickMenuItem("hajj_umrah", "الحج والعمرة", "Hajj & Omra", "Hajj & Umrah", Icons.Outlined.Mosque, "Hajj y Umrah", "worship"),
    QuickMenuItem("google_maps", "الخريطة والمساجد", "Google Maps", "Google Maps", Icons.Outlined.Explore, "Google Maps", "worship"),
    QuickMenuItem("asma", "أسماء الله", "99 Noms", "99 Names", Icons.Outlined.StarOutline, "99 Nombres", "knowledge"),
    QuickMenuItem("zakat", "الزكاة", "Zakat", "Zakat", Icons.Outlined.Calculate, "Zakat", "worship"),
    QuickMenuItem("encyclopedia", "الموسوعة", "Encyclopédie", "Encyclopedia", Icons.Outlined.GraphicEq, "Enciclopedia", "knowledge"),
    QuickMenuItem("learning", "التعلّم", "Apprendre", "Learning", Icons.Outlined.School, "Aprender", "knowledge"),
    QuickMenuItem("dashboard", "التقدّم", "Graphiques", "Progress", Icons.Outlined.BarChart, "Progreso", "worship"),
    QuickMenuItem("search", "بحث", "Recherche", "Search", Icons.Outlined.Search, "Buscar", "core"),
    QuickMenuItem("widgets", "الودجات", "Widgets", "Widgets", Icons.Outlined.Widgets, "Widgets", "system"),
    QuickMenuItem("quick_themes", "ثيم سريع", "Thèmes", "Themes", Icons.Outlined.Palette, "Temas", "popup"),
    QuickMenuItem("quick_typography", "الخط والكتابة", "Écriture", "Font", Icons.Outlined.FormatSize, "Escritura", "popup"),
    QuickMenuItem("quick_prayers", "أوقات اليوم", "Horaires", "Times", Icons.Outlined.AccessTime, "Horarios", "popup"),
    QuickMenuItem("quick_dua", "دعاء سريع", "Invocation", "Quick Dua", Icons.Outlined.VolunteerActivism, "Súplica", "popup"),
    QuickMenuItem("quick_ai", "سؤال سريع", "Question IA", "Quick AI", Icons.Outlined.AutoAwesome, "Pregunta IA", "popup"),
    QuickMenuItem("smart_popup", "النافذة الذكية", "Pop-up Intelligent", "Smart Hub", Icons.Outlined.AutoAwesome, "Ventana Inteligente", "popup"),
    QuickMenuItem("settings", "الإعدادات", "Réglages", "Settings", Icons.Outlined.Settings, "Ajustes", "system"),
)

/**
 * Runtime context supplied to the floating menu so it ranks intelligent shortcuts dynamically.
 */
data class FloatingMenuContext(
    val currentRoute: String = "home",
    val nextPrayerLabel: String = "",
    val nextPrayerCountdown: String = "",
    val minutesToNextPrayer: Long = 999L,
    val isFriday: Boolean = false,
    val hasActiveAudio: Boolean = false,
    val recentRoutes: List<String> = emptyList(),
    val soundEnabled: Boolean = true,
    // Phase 3: mode switching, last read resume, and customization toggles
    val homeMode: String = "normal",
    val lastSurahNumber: Int = 1,
    val lastAyahNumber: Int = 1,
    val lastPageNumber: Int = 1,
    val lastSurahLabel: String = "",
    val showModeSwitch: Boolean = true,
    val showPrayerStrip: Boolean = true,
    val showLastRead: Boolean = true,
    val showAudioStrip: Boolean = true,
    val autoDimWhenIdle: Boolean = true,
    val dockSide: String = "right",
    val verticalBias: Float = 0.0f,
    val isRamadanSeason: Boolean = false,
    val ramadanRemainingLabel: String = "",
)

/**
 * Pure testable ranking function selecting the top 4 intelligent contextual actions.
 */
fun computeSmartQuickActions(
    context: FloatingMenuContext,
    enabledKeys: Set<String> = emptySet(),
): List<QuickMenuItem> {
    val byKey = AllQuickMenuItems.associateBy { it.key }
    val ranked = LinkedHashSet<String>()

    // 1. Time-critical prayer awareness
    if (context.minutesToNextPrayer in 0..25) {
        ranked.add("prayers")
        ranked.add("qibla")
    }
    // 2. Active audio media awareness (promote immediately when playing)
    if (context.hasActiveAudio && context.currentRoute != "audio_hub") {
        ranked.add("radio_popup")
        ranked.add("audio_hub")
    }
    // 3. Friday awareness (Surah Al-Kahf / Quran)
    if (context.isFriday) {
        ranked.add("resume_quran")
    }
    // 3b. Ramadan season awareness (active or within ~3-4 months)
    if (context.isRamadanSeason && context.currentRoute != "ramadan") {
        ranked.add("ramadan")
    }
    // 4. Screen-aware suggestions
    when (context.currentRoute) {
        "quran_reader", "quran" -> {
            ranked.add("memorization")
            ranked.add("tajwid")
            ranked.add("audio_hub")
            ranked.add("search")
        }
        "library", "book_reader" -> {
            ranked.add("search")
            ranked.add("downloads")
            ranked.add("faqih")
            ranked.add("resume_quran")
        }
        "audio_hub", "radio", "podcasts" -> {
            ranked.add("downloads")
            ranked.add("resume_quran")
            ranked.add("adhkar")
        }
        "prayer", "qibla" -> {
            ranked.add("google_maps")
            ranked.add("adhkar")
            ranked.add("tasbih")
            ranked.add("calendar")
        }
        "companion", "adhkar" -> {
            ranked.add("tasbih")
            ranked.add("resume_quran")
            ranked.add("prayers")
            ranked.add("asma")
        }
        "ramadan" -> {
            ranked.add("resume_quran")
            ranked.add("prayers")
            ranked.add("zakat")
            ranked.add("adhkar")
        }
        "hajj_umrah" -> {
            ranked.add("google_maps")
            ranked.add("adhkar")
            ranked.add("prayers")
            ranked.add("faqih")
        }
        "google_maps" -> {
            ranked.add("prayers")
            ranked.add("qibla")
            ranked.add("hajj_umrah")
            ranked.add("ramadan")
        }
        "learning", "encyclopedia" -> {
            ranked.add("library")
            ranked.add("faqih")
            ranked.add("asma")
            ranked.add("resume_quran")
        }
        "dashboard", "memorization", "tajwid" -> {
            ranked.add("resume_quran")
            ranked.add("audio_hub")
            ranked.add("learning")
            ranked.add("calendar")
        }
        "zakat", "calendar" -> {
            ranked.add("ramadan")
            ranked.add("prayers")
            ranked.add("faqih")
            ranked.add("library")
        }
        "tasbih", "istighfar", "asma" -> {
            ranked.add("adhkar")
            ranked.add("resume_quran")
            ranked.add("prayers")
            ranked.add("dashboard")
        }
        "widgets", "settings" -> {
            ranked.add("quick_themes")
            ranked.add("quick_typography")
            ranked.add("prayers")
            ranked.add("resume_quran")
        }
        else -> {
            if (context.lastSurahNumber > 0) ranked.add("resume_quran")
            ranked.add("hadith")
            ranked.add("tasbih")
            ranked.add("prayers")
            ranked.add("faqih")
        }
    }
    // 5. User's recent/habitual quick routes
    context.recentRoutes.forEach { key ->
        if (key in byKey && key != context.currentRoute) {
            ranked.add(key)
        }
    }
    // 6. User-pinned fallback
    enabledKeys.forEach { key ->
        if (key in byKey && key != context.currentRoute) {
            ranked.add(key)
        }
    }

    return ranked
        .filter { it != context.currentRoute }
        .mapNotNull { byKey[it] }
        .take(4)
}

/**
 * Intelligent, draggable (left/right edge-snap with memorized position), context-aware
 * floating quick hub visible in both Normal and Étudiant modes.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FloatingQuickMenu(
    lang: AppLanguage,
    enabledKeys: Set<String>,
    useArabicIndic: Boolean = false,
    menuContext: FloatingMenuContext = FloatingMenuContext(),
    audioState: AudioPlaybackState = AudioPlaybackState(),
    bottomClearanceDp: Float = 14f,
    onToggleAudioPlay: () -> Unit = {},
    onAudioNext: () -> Unit = {},
    onToggleSoundBeep: () -> Unit = {},
    onQuickTasbihPlusOne: () -> Unit = {},
    onSwitchHomeMode: (String) -> Unit = {},
    onPositionChanged: (side: String, verticalBias: Float) -> Unit = { _, _ -> },
    onOpenSettings: () -> Unit = {},
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val appDirection = LocalLayoutDirection.current
    var expanded by remember { mutableStateOf(false) }
    var showAllModules by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }

    val smartItems = remember(menuContext, enabledKeys) {
        computeSmartQuickActions(menuContext, enabledKeys)
    }
    val pinnedOrAll = remember(enabledKeys, showAllModules) {
        if (showAllModules) AllQuickMenuItems
        else AllQuickMenuItems.filter {
            it.key in enabledKeys || it.key == "audio_hub" || it.key == "downloads" || it.key == "library"
        }.ifEmpty { AllQuickMenuItems.take(8) }
    }
    val goldAccent = Color(0xFFC9A23F)
    val isPrayerImminent = menuContext.minutesToNextPrayer in 0..25
    val isLeftDocked = menuContext.dockSide == "left"
    val targetAlpha = when {
        expanded || isDragging || audioState.isPlaying || isPrayerImminent -> 1f
        menuContext.autoDimWhenIdle -> 0.80f
        else -> 0.96f
    }
    val fabAlpha by animateFloatAsState(
        targetValue = targetAlpha,
        label = "floating_fab_alpha",
    )

    // Physical LTR coordinate space ensures "left" is always screen-left and "right" is always screen-right, even in Arabic RTL.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            modifier = modifier.fillMaxSize(),
        ) {
            val containerWidthPx = with(density) { maxWidth.toPx() }
            val containerHeightPx = with(density) { maxHeight.toPx() }
            val edgeMarginPx = with(density) { 12.dp.toPx() }
            val fabSizeDp = 52.dp
            val fabSizePx = with(density) { fabSizeDp.toPx() }
            val bottomClearPx = with(density) { bottomClearanceDp.dp.toPx() }
            val topSafePx = with(density) { 16.dp.toPx() }
            val maxBottomOffsetPx = (containerHeightPx - fabSizePx - bottomClearPx - topSafePx).coerceAtLeast(0f)

            val dockedXPx = if (isLeftDocked) edgeMarginPx else (containerWidthPx - fabSizePx - edgeMarginPx).coerceAtLeast(edgeMarginPx)
            val persistedBottomOffsetPx = clampFloatingMenuVerticalBias(menuContext.verticalBias) * maxBottomOffsetPx

            val targetX = if (isDragging) {
                dragX.coerceIn(edgeMarginPx, (containerWidthPx - fabSizePx - edgeMarginPx).coerceAtLeast(edgeMarginPx))
            } else {
                dockedXPx
            }
            val targetBottomPx = if (isDragging) {
                dragY.coerceIn(0f, maxBottomOffsetPx)
            } else {
                persistedBottomOffsetPx
            }

            val animatedXDp by animateDpAsState(
                targetValue = with(density) { targetX.toDp() },
                animationSpec = if (isDragging) spring(stiffness = Spring.StiffnessHigh) else spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                label = "fab_snap_x",
            )
            val openDownward = !isDragging && menuContext.verticalBias > 0.48f

            // Dismiss scrim only when expanded so tapping outside closes cleanly without blocking content otherwise
            if (expanded) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.22f))
                        .clickable { expanded = false }
                )
            }

            val panelAlignment = if (isLeftDocked) Alignment.BottomStart else Alignment.BottomEnd
            val topPanelAlignment = if (isLeftDocked) Alignment.TopStart else Alignment.TopEnd

            if (expanded) {
                val safePanelMaxHeight = (maxHeight - 110.dp).coerceIn(260.dp, 500.dp)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            start = 12.dp,
                            end = 12.dp,
                            top = if (openDownward) 72.dp else 16.dp,
                            bottom = if (openDownward) 16.dp else (bottomClearanceDp.dp + 64.dp),
                        ),
                    contentAlignment = if (openDownward) topPanelAlignment else panelAlignment,
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides appDirection) {
                        AnimatedVisibility(
                            visible = expanded,
                            enter = fadeIn() + expandVertically(
                                expandFrom = if (openDownward) Alignment.Top else Alignment.Bottom,
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                            ),
                            exit = fadeOut() + shrinkVertically(
                                shrinkTowards = if (openDownward) Alignment.Top else Alignment.Bottom
                            ),
                        ) {
                            FloatingQuickMenuPanel(
                                lang = lang,
                                menuContext = menuContext,
                                audioState = audioState,
                                smartItems = smartItems,
                                pinnedOrAll = pinnedOrAll,
                                showAllModules = showAllModules,
                                useArabicIndic = useArabicIndic,
                                goldAccent = goldAccent,
                                isPrayerImminent = isPrayerImminent,
                                maxPanelHeight = safePanelMaxHeight,
                                onToggleShowAll = { showAllModules = !showAllModules },
                                onToggleAudioPlay = onToggleAudioPlay,
                                onAudioNext = onAudioNext,
                                onToggleSoundBeep = onToggleSoundBeep,
                                onQuickTasbihPlusOne = onQuickTasbihPlusOne,
                                onSwitchHomeMode = { next ->
                                    expanded = false
                                    onSwitchHomeMode(next)
                                },
                                onToggleSide = {
                                    val nextSide = if (isLeftDocked) "right" else "left"
                                    onPositionChanged(nextSide, clampFloatingMenuVerticalBias(menuContext.verticalBias))
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                },
                                onOpenSettings = {
                                    expanded = false
                                    onOpenSettings()
                                },
                                onSelect = { key ->
                                    expanded = false
                                    onSelect(key)
                                },
                            )
                        }
                    }
                }
            }

            // Draggable Floating Action Button anchored in physical screen coordinates
            val fabTopPx = (containerHeightPx - bottomClearPx - fabSizePx - targetBottomPx).coerceIn(topSafePx, (containerHeightPx - bottomClearPx - fabSizePx).coerceAtLeast(topSafePx))
            val fabOffsetXPx = with(density) { animatedXDp.toPx() }.roundToInt()

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .offset { IntOffset(x = fabOffsetXPx, y = fabTopPx.roundToInt()) }
                    .alpha(fabAlpha)
                    .pointerInput(containerWidthPx, maxBottomOffsetPx, dockedXPx, persistedBottomOffsetPx, expanded) {
                        detectDragGestures(
                            onDragStart = {
                                if (!expanded) {
                                    isDragging = true
                                    dragX = dockedXPx
                                    dragY = persistedBottomOffsetPx
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            },
                            onDragCancel = {
                                isDragging = false
                            },
                            onDragEnd = {
                                if (isDragging) {
                                    val nextSide = snapFloatingMenuDockSide(dragX + fabSizePx / 2f, containerWidthPx)
                                    val nextBias = if (maxBottomOffsetPx > 0f) {
                                        clampFloatingMenuVerticalBias(dragY / maxBottomOffsetPx)
                                    } else 0f
                                    isDragging = false
                                    onPositionChanged(nextSide, nextBias)
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            },
                            onDrag = { change, dragAmount ->
                                if (!expanded) {
                                    change.consume()
                                    dragX += dragAmount.x
                                    dragY -= dragAmount.y // upward drag increases bottom offset
                                }
                            },
                        )
                    }
            ) {
                if ((audioState.isPlaying || isPrayerImminent) && !expanded) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(
                                if (isPrayerImminent) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.28f)
                                else goldAccent.copy(alpha = 0.25f)
                            )
                    )
                }
                FloatingActionButton(
                    onClick = { expanded = !expanded },
                    shape = CircleShape,
                    containerColor = if (expanded) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.primary,
                    contentColor = if (expanded) goldAccent else MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .size(fabSizeDp)
                        .testTag("floating_quick_menu_fab")
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Filled.Close else Icons.Filled.GridView,
                        contentDescription = pickLang(lang, "القائمة الذكية السريعة", "Menu intelligent", "Smart quick menu", "Menú rápido inteligente"),
                        modifier = Modifier.size(24.dp)
                    )
                }
                // Subtle dot indicator when docked and a prayer is imminent or audio is active
                if (!expanded && (audioState.isPlaying || isPrayerImminent)) {
                    Box(
                        modifier = Modifier
                            .align(if (isLeftDocked) Alignment.TopEnd else Alignment.TopStart)
                            .offset(x = if (isLeftDocked) (-2).dp else 2.dp, y = 2.dp)
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isPrayerImminent) MaterialTheme.colorScheme.error else goldAccent)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FloatingQuickMenuPanel(
    lang: AppLanguage,
    menuContext: FloatingMenuContext,
    audioState: AudioPlaybackState,
    smartItems: List<QuickMenuItem>,
    pinnedOrAll: List<QuickMenuItem>,
    showAllModules: Boolean,
    useArabicIndic: Boolean,
    goldAccent: Color,
    isPrayerImminent: Boolean,
    maxPanelHeight: androidx.compose.ui.unit.Dp,
    onToggleShowAll: () -> Unit,
    onToggleAudioPlay: () -> Unit,
    onAudioNext: () -> Unit,
    onToggleSoundBeep: () -> Unit,
    onQuickTasbihPlusOne: () -> Unit,
    onSwitchHomeMode: (String) -> Unit,
    onToggleSide: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelect: (String) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.99f),
        shadowElevation = 12.dp,
        tonalElevation = 6.dp,
        border = BorderStroke(1.2.dp, goldAccent.copy(alpha = 0.62f)),
        modifier = Modifier
            .widthIn(min = 280.dp, max = 342.dp)
            .heightIn(max = maxPanelHeight)
            .testTag("floating_quick_menu_panel")
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header: Next Prayer Intelligence Strip + Side Dock + Settings + Beep
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onSelect("prayers") }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = pickLang(lang, "الوصول الذكي السريع", "Accès intelligent", "Smart Quick Hub", "Acceso inteligente"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = goldAccent,
                        maxLines = 1
                    )
                    if (menuContext.showPrayerStrip && menuContext.nextPrayerLabel.isNotBlank()) {
                        val cd = formatLocalizedDigits(menuContext.nextPrayerCountdown, useArabicIndic)
                        Text(
                            text = "${menuContext.nextPrayerLabel} · $cd",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isPrayerImminent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onToggleSide,
                    modifier = Modifier.testTag("quick_menu_toggle_side")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SwapHoriz,
                        contentDescription = pickLang(lang, "نقل يساراً أو يميناً", "Déplacer gauche/droite", "Move left/right", "Mover izquierda/derecha"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onToggleSoundBeep,
                    modifier = Modifier.testTag("quick_menu_beep_toggle")
                ) {
                    Icon(
                        imageVector = if (menuContext.soundEnabled) Icons.AutoMirrored.Outlined.VolumeUp else Icons.AutoMirrored.Outlined.VolumeOff,
                        contentDescription = pickLang(lang, "صوت التنبيهات", "Son des notifications", "Notification beep", "Sonido de avisos"),
                        tint = if (menuContext.soundEnabled) goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("quick_menu_open_settings")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = pickLang(lang, "تخصيص القائمة", "Personnaliser le menu", "Customize menu", "Personalizar menú"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            if (menuContext.isRamadanSeason && menuContext.ramadanRemainingLabel.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = goldAccent.copy(alpha = 0.14f),
                    border = BorderStroke(0.8.dp, goldAccent.copy(alpha = 0.48f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelect("ramadan") }
                        .testTag("quick_menu_ramadan_strip"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = pickLang(lang, "خاص برمضان", "Spécial Ramadan", "Ramadan Special", "Especial Ramadán"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = goldAccent,
                        )
                        Text(
                            text = menuContext.ramadanRemainingLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Phase 3: Integrated Normal <-> Étudiant mode switcher
            if (menuContext.showModeSwitch) {
                val isStudent = menuContext.homeMode == "student"
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        val modes = listOf(
                            "normal" to pickLang(lang, "عادي", "Normal", "Normal", "Normal"),
                            "student" to pickLang(lang, "طالب العلم", "Étudiant", "Student", "Estudiante"),
                        )
                        modes.forEach { (key, label) ->
                            val selected = (key == "student") == isStudent
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { if (!selected) onSwitchHomeMode(key) }
                                    .testTag("quick_menu_mode_$key"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                ) {
                                    Icon(
                                        imageVector = if (key == "student") Icons.Outlined.School else Icons.Outlined.Home,
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Contextual Last Reading shortcut pill
            if (menuContext.showLastRead && menuContext.lastSurahLabel.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelect("resume_quran") }
                        .testTag("quick_menu_last_read_strip"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = formatLocalizedDigits(
                                pickLang(
                                    lang,
                                    "آخر قراءة: ${menuContext.lastSurahLabel} · ص ${menuContext.lastPageNumber}",
                                    "Dernière lecture : ${menuContext.lastSurahLabel} · p. ${menuContext.lastPageNumber}",
                                    "Last read: ${menuContext.lastSurahLabel} · p. ${menuContext.lastPageNumber}",
                                    "Última lectura: ${menuContext.lastSurahLabel} · p. ${menuContext.lastPageNumber}"
                                ),
                                useArabicIndic
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Active audio mini-controls (when enabled and audio track active)
            if (menuContext.showAudioStrip && audioState.hasActiveTrack) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect("radio_popup") }
                        .testTag("quick_menu_active_audio_strip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.Headphones,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = audioState.displayTitle(lang, useArabicIndic),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onToggleAudioPlay,
                            modifier = Modifier.testTag("quick_menu_audio_toggle")
                        ) {
                            Icon(
                                imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = pickLang(lang, "تشغيل/إيقاف", "Lecture/Pause", "Play/Pause", "Reproducir/Pausa"),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        if (!audioState.isRadio) {
                            IconButton(onClick = onAudioNext) {
                                Icon(
                                    imageVector = Icons.Filled.SkipNext,
                                    contentDescription = pickLang(lang, "التالي", "Suivant", "Next", "Siguiente"),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Instant Pop-up Quick Actions strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                val popups = listOf(
                    Triple("quick_themes", Icons.Outlined.Palette, pickLang(lang, "ثيم", "Thème", "Theme", "Tema")),
                    Triple("quick_typography", Icons.Outlined.FormatSize, pickLang(lang, "الخط", "Texte", "Font", "Letra")),
                    Triple("quick_prayers", Icons.Outlined.AccessTime, pickLang(lang, "صلاة", "Prières", "Times", "Horas")),
                    Triple("quick_dua", Icons.Outlined.VolunteerActivism, pickLang(lang, "دعاء", "Dua", "Dua", "Dua")),
                    Triple("quick_ai", Icons.Outlined.AutoAwesome, pickLang(lang, "الفقيه", "IA", "AI", "IA")),
                    Triple("radio_popup", Icons.Outlined.Radio, pickLang(lang, "راديو", "Radio", "Radio", "Radio")),
                )
                popups.forEach { (key, icon, shortLabel) ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.8.dp, goldAccent.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clickable { onSelect(key) }
                            .testTag("quick_menu_popup_$key"),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(icon, contentDescription = shortLabel, tint = goldAccent, modifier = Modifier.size(16.dp))
                            Text(
                                text = shortLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Smart Contextual Row + Quick Tasbih +1
            Text(
                text = pickLang(lang, "مقترحة لك الآن", "Suggérés maintenant", "Suggested now", "Sugerido ahora"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                smartItems.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = goldAccent.copy(alpha = 0.16f),
                        border = BorderStroke(0.9.dp, goldAccent.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onSelect(item.key) }
                            .testTag("quick_menu_smart_${item.key}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                item.icon,
                                contentDescription = item.label(lang),
                                tint = goldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                item.label(lang),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f),
                    border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onQuickTasbihPlusOne() }
                        .testTag("quick_menu_tasbih_plus_one")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Outlined.TouchApp, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(15.dp))
                        Text(
                            text = formatLocalizedDigits("+1", useArabicIndic) + " " + pickLang(lang, "تسبيح", "Tasbih", "Tasbih", "Tasbih"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            // Header toggle: Pinned vs ALL modules
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (showAllModules) {
                        pickLang(lang, "جميع أقسام التطبيق", "Tous les modules", "All App Modules", "Todos los módulos")
                    } else {
                        pickLang(lang, "الاختصارات الأساسية", "Raccourcis", "Quick Shortcuts", "Atajos")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    border = BorderStroke(0.7.dp, goldAccent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onToggleShowAll() }
                        .testTag("quick_menu_toggle_all")
                ) {
                    Text(
                        text = if (showAllModules) {
                            pickLang(lang, "اختصار", "Réduire", "Less", "Menos")
                        } else {
                            pickLang(
                                lang,
                                "الكل (${formatLocalizedDigits(AllQuickMenuItems.size.toString(), useArabicIndic)})",
                                "Tout (${AllQuickMenuItems.size})",
                                "All (${AllQuickMenuItems.size})",
                                "Todo (${AllQuickMenuItems.size})"
                            )
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = goldAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Compact 3-column sober icon grid
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                pinnedOrAll.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowItems.forEach { item ->
                            val isCurrent = item.key == menuContext.currentRoute
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isCurrent) goldAccent.copy(alpha = 0.24f)
                                else MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(
                                    if (isCurrent) 1.2.dp else 0.7.dp,
                                    if (isCurrent) goldAccent else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clickable { onSelect(item.key) }
                                    .testTag("quick_menu_item_${item.key}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.label(lang),
                                        tint = if (isCurrent) goldAccent else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(19.dp)
                                    )
                                    Text(
                                        text = item.label(lang),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = if (isCurrent) goldAccent else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
