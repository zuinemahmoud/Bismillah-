package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Explore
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.service.AudioPlaybackState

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
    QuickMenuItem("asma", "أسماء الله", "99 Noms", "99 Names", Icons.Outlined.StarOutline, "99 Nombres", "knowledge"),
    QuickMenuItem("zakat", "الزكاة", "Zakat", "Zakat", Icons.Outlined.Calculate, "Zakat", "worship"),
    QuickMenuItem("encyclopedia", "الموسوعة", "Encyclopédie", "Encyclopedia", Icons.Outlined.GraphicEq, "Enciclopedia", "knowledge"),
    QuickMenuItem("learning", "التعلّم", "Apprendre", "Learning", Icons.Outlined.School, "Aprender", "knowledge"),
    QuickMenuItem("search", "بحث", "Recherche", "Search", Icons.Outlined.Search, "Buscar", "core"),
    QuickMenuItem("widgets", "الودجات", "Widgets", "Widgets", Icons.Outlined.Widgets, "Widgets", "system"),
    QuickMenuItem("quick_themes", "ثيم سريع", "Thèmes", "Themes", Icons.Outlined.Palette, "Temas", "popup"),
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
    // 2. Friday awareness (Surah Al-Kahf / Quran)
    if (context.isFriday) {
        ranked.add("resume_quran")
    }
    // 3. Screen-aware suggestions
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
            ranked.add("adhkar")
            ranked.add("tasbih")
            ranked.add("calendar")
        }
        "companion", "adhkar" -> {
            ranked.add("tasbih")
            ranked.add("resume_quran")
            ranked.add("prayers")
        }
        else -> {
            ranked.add("resume_quran")
            ranked.add("faqih")
            ranked.add("tasbih")
            ranked.add("prayers")
        }
    }
    // 4. Active audio media awareness
    if (context.hasActiveAudio && context.currentRoute != "audio_hub") {
        ranked.add("audio_hub")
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
 * Intelligent, context-aware, fully integrated floating quick hub.
 * Gives one-handed access to ALL modules, live prayer countdown, active audio controls,
 * subtle beep toggle, and dynamically ranked smart suggestions.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FloatingQuickMenu(
    lang: AppLanguage,
    enabledKeys: Set<String>,
    useArabicIndic: Boolean = false,
    menuContext: FloatingMenuContext = FloatingMenuContext(),
    audioState: AudioPlaybackState = AudioPlaybackState(),
    onToggleAudioPlay: () -> Unit = {},
    onAudioNext: () -> Unit = {},
    onToggleSoundBeep: () -> Unit = {},
    onQuickTasbihPlusOne: () -> Unit = {},
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    var showAllModules by remember { mutableStateOf(false) }
    val smartItems = remember(menuContext, enabledKeys) {
        computeSmartQuickActions(menuContext, enabledKeys)
    }
    val pinnedOrAll = remember(enabledKeys, showAllModules) {
        if (showAllModules) AllQuickMenuItems
        else AllQuickMenuItems.filter { it.key in enabledKeys || it.key == "audio_hub" || it.key == "downloads" || it.key == "library" }
            .ifEmpty { AllQuickMenuItems.take(8) }
    }
    val goldAccent = Color(0xFFC9A23F)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + expandVertically(
                expandFrom = Alignment.Bottom,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
            ),
            exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom),
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.99f),
                shadowElevation = 12.dp,
                tonalElevation = 6.dp,
                border = BorderStroke(1.2.dp, goldAccent.copy(alpha = 0.62f)),
                modifier = Modifier
                    .widthIn(min = 280.dp, max = 342.dp)
                    .heightIn(max = 500.dp)
                    .testTag("floating_quick_menu_panel")
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header: Next Prayer Intelligence Strip + Sober Beep Toggle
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
                                .clickable {
                                    expanded = false
                                    onSelect("prayers")
                                }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = pickLang(lang, "الوصول الذكي السريع", "Accès intelligent", "Smart Quick Hub", "Acceso inteligente"),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = goldAccent,
                                maxLines = 1
                            )
                            if (menuContext.nextPrayerLabel.isNotBlank()) {
                                val cd = formatLocalizedDigits(menuContext.nextPrayerCountdown, useArabicIndic)
                                Text(
                                    text = "${menuContext.nextPrayerLabel} · $cd",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = goldAccent.copy(alpha = 0.2f),
                            border = BorderStroke(0.9.dp, goldAccent.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    expanded = false
                                    onSelect("smart_popup")
                                }
                                .testTag("quick_menu_smart_popup_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = goldAccent, modifier = Modifier.size(15.dp))
                                Text(
                                    text = pickLang(lang, "ذكية", "Smart", "Smart", "Smart"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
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
                    }

                    // Instant Pop-up Quick Actions strip (1-tap without leaving current screen)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        val popups = listOf(
                            Triple("quick_themes", Icons.Outlined.Palette, pickLang(lang, "ثيم", "Thème", "Theme", "Tema")),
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
                                    .clickable {
                                        expanded = false
                                        onSelect(key)
                                    }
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

                    // Active audio mini-controls (only when audio track active)
                    if (audioState.hasActiveTrack) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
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
                                    .clickable {
                                        expanded = false
                                        onSelect(item.key)
                                    }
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
                        // Instant Tasbih +1 without leaving current screen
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
                                .clickable { showAllModules = !showAllModules }
                                .testTag("quick_menu_toggle_all")
                        ) {
                            Text(
                                text = if (showAllModules) {
                                    pickLang(lang, "اختصار", "Réduire", "Less", "Menos")
                                } else {
                                    pickLang(lang, "الكل (${formatLocalizedDigits(AllQuickMenuItems.size.toString(), useArabicIndic)})", "Tout (${AllQuickMenuItems.size})", "All (${AllQuickMenuItems.size})", "Todo (${AllQuickMenuItems.size})")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = goldAccent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Compact 3-column sober icon grid covering ALL modules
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
                                            .clickable {
                                                expanded = false
                                                onSelect(item.key)
                                            }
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

        // Main Floating Trigger Button (matte obsidian/primary + gold ring accent when audio playing)
        Box(contentAlignment = Alignment.Center) {
            if (audioState.isPlaying && !expanded) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(goldAccent.copy(alpha = 0.25f))
                )
            }
            FloatingActionButton(
                onClick = { expanded = !expanded },
                shape = CircleShape,
                containerColor = if (expanded) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.primary,
                contentColor = if (expanded) goldAccent else MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .size(52.dp)
                    .testTag("floating_quick_menu_fab")
            ) {
                Icon(
                    imageVector = if (expanded) Icons.Filled.Close else Icons.Filled.GridView,
                    contentDescription = pickLang(lang, "القائمة الذكية السريعة", "Menu intelligent", "Smart quick menu", "Menú rápido inteligente"),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
