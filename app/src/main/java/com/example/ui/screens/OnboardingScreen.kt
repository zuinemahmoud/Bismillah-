package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocalLibrary
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Radio
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.IslamicCatalogExtras
import com.example.data.preferences.UserSettings
import com.example.domain.AsrJuristic
import com.example.domain.HighLatitudeRule
import com.example.domain.PrayerMethod
import com.example.i18n.AppLanguage
import com.example.service.SoberBeepKind
import com.example.service.SoberSoundNotifier
import com.example.ui.components.drawBismillahOctagram
import com.example.ui.components.drawMinimalistDiamond
import com.example.ui.components.formatLocalizedDigits
import com.example.ui.theme.ArabicFontChoice
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ThemePalette
import com.example.util.AndroidCompatHelper
import kotlin.math.min

private fun oText(lang: AppLanguage, ar: String, fr: String, en: String, es: String) = when (lang) {
    AppLanguage.AR -> ar
    AppLanguage.EN -> en
    AppLanguage.FR -> fr
    AppLanguage.ES -> es
}

const val ONBOARDING_TOTAL_STEPS = 8

/**
 * Modern, calm, interactive 8-step first-launch guide.
 * - Immediately lets users choose Language (AR / FR / EN / ES) and Numeral System (123 / ١٢٣).
 * - Personalizes Mushaf style (Obsidian & Gold vs Paper), Riwayah, Script, City, Method, Daily Goals, Theme & Alerts.
 * - Never forces sensitive permissions (GPS, mic, DND, notifications) during onboarding.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    settings: UserSettings,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectUseArabicIndicNumerals: (Boolean) -> Unit = {},
    onSelectRiwaya: (String) -> Unit,
    onSelectFont: (ArabicFontChoice) -> Unit,
    onSelectMushafDarkInk: (Boolean) -> Unit = {},
    onSelectCity: (String) -> Unit,
    onSelectMethod: (String) -> Unit = {},
    onSelectAsrJuristic: (String) -> Unit = {},
    onSelectHighLatitudeRule: (String) -> Unit = {},
    onSelectMadhhab: (String) -> Unit = {},
    onApplyWorldLocation: (com.example.ui.components.SelectedWorldLocation, Boolean) -> Unit = { _, _ -> },
    onSelectUse24Hour: (Boolean) -> Unit = {},
    onSelectKhatmaWird: (Int) -> Unit = {},
    onSelectTasbihTarget: (Int) -> Unit = {},
    onSelectPalette: (ThemePalette) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit = {},
    onToggleFloatingNotif: (Boolean) -> Unit = {},
    onToggleFloatingSound: (Boolean) -> Unit = {},
    onFinish: () -> Unit,
) {
    val context = LocalContext.current
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val goldAccent = Color(0xFFD4AF37)
    var step by remember { mutableIntStateOf(0) }
    val totalSteps = ONBOARDING_TOTAL_STEPS

    BackHandler(enabled = step > 0) {
        step -= 1
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceContainerLow,
                        MaterialTheme.colorScheme.background,
                    )
                )
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Minimalist animated Islamic geometric background reacting to step progression
        OnboardingGeometricBackdrop(
            step = step,
            goldAccent = goldAccent,
            primaryColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Modern Top Progress Bar with animated pill indicators
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        border = BorderStroke(0.6.dp, goldAccent.copy(alpha = 0.45f)),
                    ) {
                        Text(
                            text = formatLocalizedDigits("${step + 1} / $totalSteps", arabicDigits),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                    TextButton(
                        onClick = onFinish,
                        modifier = Modifier.heightIn(min = 48.dp).testTag("onboarding_skip_btn"),
                    ) {
                        Text(oText(lang, "تخطي", "Passer", "Skip", "Saltar"))
                    }
                }

                // Animated step pill indicator row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(totalSteps) { index ->
                        val active = index == step
                        val done = index < step
                        val targetWidth by animateDpAsState(
                            targetValue = if (active) 26.dp else 10.dp,
                            animationSpec = tween(260),
                            label = "onboard_dot_w",
                        )
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(targetWidth)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        active -> goldAccent
                                        done -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.outlineVariant
                                    }
                                )
                        )
                    }
                }
            }

            // Animated Step Body
            AnimatedContent(
                targetState = step,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                transitionSpec = {
                    val forward = targetState > initialState
                    (slideInHorizontally(animationSpec = tween(260)) { w -> if (forward) w / 4 else -w / 4 } +
                        fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(animationSpec = tween(220)) { w -> if (forward) -w / 4 else w / 4 } +
                            fadeOut(tween(180)))
                },
                label = "onboarding_step_content",
            ) { currentStep ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    val heroIcon = when (currentStep) {
                        0 -> Icons.Outlined.Language
                        1 -> Icons.AutoMirrored.Filled.MenuBook
                        2 -> Icons.Outlined.AccessTime
                        3 -> Icons.Outlined.Flag
                        4 -> Icons.Outlined.School
                        5 -> Icons.AutoMirrored.Filled.LibraryBooks
                        6 -> Icons.Outlined.Palette
                        else -> Icons.Outlined.NotificationsActive
                    }
                    OnboardingHeroEmblem(
                        icon = heroIcon,
                        goldAccent = goldAccent,
                        primaryColor = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                    )

                    when (currentStep) {
                        0 -> OnboardingStepLanguage(
                            settings = settings,
                            lang = lang,
                            arabicDigits = arabicDigits,
                            goldAccent = goldAccent,
                            onSelectLanguage = onSelectLanguage,
                            onSelectUseArabicIndicNumerals = onSelectUseArabicIndicNumerals,
                        )
                        1 -> OnboardingStepMushaf(
                            settings = settings,
                            lang = lang,
                            goldAccent = goldAccent,
                            onSelectRiwaya = onSelectRiwaya,
                            onSelectFont = onSelectFont,
                            onSelectMushafDarkInk = onSelectMushafDarkInk,
                        )
                        2 -> OnboardingStepCity(
                            settings = settings,
                            lang = lang,
                            onSelectMethod = onSelectMethod,
                            onSelectAsrJuristic = onSelectAsrJuristic,
                            onSelectHighLatitudeRule = onSelectHighLatitudeRule,
                            onSelectMadhhab = onSelectMadhhab,
                            onApplyWorldLocation = onApplyWorldLocation,
                            onSelectUse24Hour = onSelectUse24Hour,
                        )
                        3 -> OnboardingStepGoals(
                            settings = settings,
                            lang = lang,
                            arabicDigits = arabicDigits,
                            onSelectKhatmaWird = onSelectKhatmaWird,
                            onSelectTasbihTarget = onSelectTasbihTarget,
                        )
                        4 -> OnboardingStepSpaces(lang = lang, arabicDigits = arabicDigits)
                        5 -> OnboardingStepModules(lang = lang)
                        6 -> OnboardingStepThemes(
                            settings = settings,
                            lang = lang,
                            goldAccent = goldAccent,
                            onSelectPalette = onSelectPalette,
                            onSelectThemeMode = onSelectThemeMode,
                        )
                        else -> OnboardingStepAlertsAndFinish(
                            settings = settings,
                            lang = lang,
                            arabicDigits = arabicDigits,
                            goldAccent = goldAccent,
                            onToggleFloatingNotif = onToggleFloatingNotif,
                            onToggleFloatingSound = onToggleFloatingSound,
                            onTestBeep = {
                                SoberSoundNotifier.playBeep(
                                    context = context,
                                    kind = SoberBeepKind.fromKey(settings.floatingNotifSoundStyle),
                                    muteAllNotifications = false,
                                    floatingNotifSoundEnabled = true,
                                    forcePreview = true,
                                )
                            },
                        )
                    }
                }
            }

            // Modern Bottom Navigation Buttons
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step -= 1 },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 52.dp).testTag("onboarding_prev_btn"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(oText(lang, "السابق", "Précédent", "Previous", "Anterior"), fontWeight = FontWeight.SemiBold)
                    }
                }
                Button(
                    onClick = { if (step < totalSteps - 1) step += 1 else onFinish() },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(if (step > 0) 1.35f else 1f).heightIn(min = 52.dp).testTag("onboarding_next_btn"),
                ) {
                    if (step == totalSteps - 1) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(oText(lang, "ابدأ الآن", "Commencer", "Get Started", "Empezar"), fontWeight = FontWeight.Bold)
                    } else {
                        Text(oText(lang, "التالي", "Suivant", "Next", "Siguiente"), fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnboardingStepLanguage(
    settings: UserSettings,
    lang: AppLanguage,
    arabicDigits: Boolean,
    goldAccent: Color,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectUseArabicIndicNumerals: (Boolean) -> Unit,
) {
    Text(
        "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
        fontFamily = ArabicFontChoice.AMIRI_QURAN.toFontFamily(),
        fontSize = 30.sp,
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.Center,
    )
    Text(
        oText(lang, "مرحبًا بك في بسم الله", "Bienvenue dans Bismillah", "Welcome to Bismillah", "Bienvenido a Bismillah"),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    Text(
        oText(
            lang,
            "رفيقك اليومي للقرآن الكريم، مواقيت الصلاة، الأذكار والعلم النافع. اختر لغتك ونظام الأرقام للبدء.",
            "Votre compagnon quotidien pour le Coran, les prières, les adhkar et le savoir. Choisissez votre langue et votre numérotation.",
            "Your daily companion for the Quran, prayer times, adhkar, and sacred knowledge. Pick your language and numeral style.",
            "Tu compañero diario para el Corán, las oraciones, los adhkar y el saber. Elige tu idioma y numeración."
        ),
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                oText(lang, "اللغة الأساسية", "Langue principale", "Primary Language", "Idioma principal"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                AppLanguage.entries.forEach { l ->
                    FilterChip(
                        selected = settings.language == l,
                        onClick = { onSelectLanguage(l) },
                        label = { Text(l.nativeName, fontWeight = if (settings.language == l) FontWeight.Bold else FontWeight.Normal) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("onboard_lang_${l.code}"),
                    )
                }
            }
            Text(
                text = oText(
                    lang,
                    "الواجهة والتنبيهات والمحتوى بالعربية الخالصة بالكامل.",
                    "Interface en français avec textes sacrés en arabe et traduction.",
                    "English interface with sacred Arabic texts and translation.",
                    "Interfaz en español con textos sagrados en árabe y traducción.",
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Text(
                oText(lang, "نظام الأرقام", "Système numérique", "Numeral System", "Sistema numérico"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                FilterChip(
                    selected = !settings.useArabicIndicNumerals,
                    onClick = { onSelectUseArabicIndicNumerals(false) },
                    label = { Text(oText(lang, "أرقام عادية (1، 2، 3)", "Standards (1, 2, 3)", "Standard (1, 2, 3)", "Estándar (1, 2, 3)")) },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("onboard_numerals_latin"),
                )
                FilterChip(
                    selected = settings.useArabicIndicNumerals,
                    onClick = { onSelectUseArabicIndicNumerals(true) },
                    label = { Text(oText(lang, "أرقام عربية (١، ٢، ٣)", "Arabes (١, ٢, ٣)", "Arabic-Indic (١, ٢, ٣)", "Árabes (١, ٢, ٣)")) },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("onboard_numerals_arabic"),
                )
            }
        }
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(0.7.dp, goldAccent.copy(alpha = 0.5f)),
    ) {
        Text(
            text = formatLocalizedDigits(
                oText(lang, "معاينة: الفجر 05:12 · سورة 2 آية 255", "Aperçu : Fajr 05:12 · Sourate 2:255", "Preview: Fajr 05:12 · Surah 2:255", "Vista previa: Fajr 05:12 · Sura 2:255"),
                arabicDigits,
            ),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnboardingStepMushaf(
    settings: UserSettings,
    lang: AppLanguage,
    goldAccent: Color,
    onSelectRiwaya: (String) -> Unit,
    onSelectFont: (ArabicFontChoice) -> Unit,
    onSelectMushafDarkInk: (Boolean) -> Unit,
) {
    Text(
        oText(lang, "المصحف والرواية والخط", "Mushaf, Riwaya & Calligraphie", "Mushaf, Riwaya & Script", "Mushaf, Riwaya y Caligrafía"),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    // Dark Ink vs Paper Preview Card
    val darkInk = settings.mushafDarkInkStyle
    val previewBg = if (darkInk) Color(0xFF0D0E10) else MaterialTheme.colorScheme.surfaceContainerLow
    val previewInk = if (darkInk) Color(0xFFF3EFE4) else MaterialTheme.colorScheme.onSurface
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = previewBg,
        border = BorderStroke(1.dp, goldAccent.copy(alpha = if (darkInk) 0.7f else 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "﴿ إِنَّ مَعَ الْعُسْرِ يُسْرًا ﴾",
                fontFamily = settings.arabicFont.toFontFamily(),
                fontSize = 26.sp,
                color = previewInk,
                textAlign = TextAlign.Center,
            )
            Text(
                text = oText(
                    lang,
                    if (darkInk) "نمط الحبر الداكن والذهب" else "نمط ورق المظهر",
                    if (darkInk) "Style Encre & Or" else "Style Papier du thème",
                    if (darkInk) "Obsidian & Gold Style" else "Theme Paper Style",
                    if (darkInk) "Estilo Tinta y Oro" else "Estilo Papel del tema",
                ),
                style = MaterialTheme.typography.labelMedium,
                color = goldAccent,
            )
        }
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
        FilterChip(
            selected = settings.mushafDarkInkStyle,
            onClick = { onSelectMushafDarkInk(true) },
            label = { Text(oText(lang, "داكن وذهبي", "Encre & Or", "Obsidian & Gold", "Tinta y Oro")) },
            modifier = Modifier.heightIn(min = 48.dp).testTag("onboard_mushaf_dark"),
        )
        FilterChip(
            selected = !settings.mushafDarkInkStyle,
            onClick = { onSelectMushafDarkInk(false) },
            label = { Text(oText(lang, "ورق المظهر", "Papier du thème", "Theme Paper", "Papel del tema")) },
            modifier = Modifier.heightIn(min = 48.dp).testTag("onboard_mushaf_paper"),
        )
    }
    Text(
        oText(lang, "الرواية المعتمدة", "Riwaya préférée", "Preferred Riwaya", "Riwaya preferida"),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
        FilterChip(
            selected = settings.activeRiwayaId == "hafs",
            onClick = { onSelectRiwaya("hafs") },
            label = { Text(oText(lang, "حفص عن عاصم", "Hafs 'an 'Asim", "Hafs 'an 'Asim", "Hafs 'an 'Asim")) },
            modifier = Modifier.heightIn(min = 48.dp),
        )
        FilterChip(
            selected = settings.activeRiwayaId == "warsh",
            onClick = { onSelectRiwaya("warsh") },
            label = { Text(oText(lang, "ورش عن نافع", "Warsh 'an Nafi'", "Warsh 'an Nafi'", "Warsh 'an Nafi'")) },
            modifier = Modifier.heightIn(min = 48.dp),
        )
        FilterChip(
            selected = settings.activeRiwayaId == "qalun",
            onClick = { onSelectRiwaya("qalun") },
            label = { Text(oText(lang, "قالون عن نافع", "Qalun 'an Nafi'", "Qalun 'an Nafi'", "Qalun 'an Nafi'")) },
            modifier = Modifier.heightIn(min = 48.dp),
        )
    }
    Text(
        oText(lang, "الخط القرآني", "Écriture coranique", "Quran Script", "Escritura coránica"),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        listOf(
            ArabicFontChoice.AMIRI_QURAN,
            ArabicFontChoice.HARMATTAN,
            ArabicFontChoice.LATEEF,
            ArabicFontChoice.SCHEHERAZADE,
            ArabicFontChoice.NOTO_NASKH,
            ArabicFontChoice.MIRZA,
        ).forEach { f ->
            FilterChip(
                selected = settings.arabicFont == f,
                onClick = { onSelectFont(f) },
                label = { Text(f.localizedLabel(lang.code)) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnboardingStepCity(
    settings: UserSettings,
    lang: AppLanguage,
    onSelectMethod: (String) -> Unit,
    onSelectAsrJuristic: (String) -> Unit,
    onSelectHighLatitudeRule: (String) -> Unit,
    onSelectMadhhab: (String) -> Unit,
    onApplyWorldLocation: (com.example.ui.components.SelectedWorldLocation, Boolean) -> Unit,
    onSelectUse24Hour: (Boolean) -> Unit,
) {
    Text(
        oText(lang, "البلد، المنطقة والمدينة", "Pays, Région & Ville", "Country, Region & City", "País, región y ciudad"),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    Text(
        oText(
            lang,
            "اختر موقعك من القائمة الكاملة لجميع دول العالم أو عبر الخريطة التفاعلية والموقع الجغرافي.",
            "Choisissez votre lieu via la liste mondiale hors ligne, la carte interactive ou le GPS.",
            "Pick your location via the full offline world list, interactive map, or GPS.",
            "Elige tu ubicación mediante la lista mundial, el mapa interactivo o el GPS."
        ),
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    com.example.ui.components.LeafletMapLocationPicker(
        settings = settings,
        lang = lang,
        onApplyLocation = onApplyWorldLocation,
        compactMode = true,
    )
    Text(
        oText(lang, "صيغة الوقت", "Format de l'heure", "Time Format", "Formato horario"),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = settings.use24HourFormat,
            onClick = { onSelectUse24Hour(true) },
            label = { Text(oText(lang, "٢٤ ساعة", "24h", "24-hour", "24h")) },
            modifier = Modifier.heightIn(min = 48.dp).testTag("onboard_time_24h"),
        )
        FilterChip(
            selected = !settings.use24HourFormat,
            onClick = { onSelectUse24Hour(false) },
            label = { Text(oText(lang, "١٢ ساعة", "12h", "12-hour", "12h")) },
            modifier = Modifier.heightIn(min = 48.dp).testTag("onboard_time_12h"),
        )
    }
    Text(
        oText(lang, "طريقة الحساب", "Méthode de calcul", "Calculation Method", "Método de cálculo"),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        PrayerMethod.entries.forEach { m ->
            FilterChip(
                selected = settings.calculationMethodId == m.id,
                onClick = { onSelectMethod(m.id) },
                label = { Text(m.label(lang.code), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.heightIn(min = 48.dp).testTag("onboard_method_${m.id.lowercase()}"),
            )
        }
    }
    Text(
        oText(lang, "المذهب الفقهي للعصر", "École juridique (Asr)", "Juristic School (Asr)", "Escuela jurídica (Asr)"),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        AsrJuristic.entries.forEach { j ->
            FilterChip(
                selected = settings.asrJuristic.equals(j.id, ignoreCase = true),
                onClick = { onSelectAsrJuristic(j.id) },
                label = { Text(j.label(lang.code), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.heightIn(min = 48.dp).testTag("onboard_asr_${j.id.lowercase()}"),
            )
        }
    }
    Text(
        oText(lang, "قاعدة خطوط العرض العليا", "Règle hautes latitudes", "High-Latitude Rule", "Regla altas latitudes"),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        HighLatitudeRule.entries.forEach { rule ->
            FilterChip(
                selected = settings.highLatitudeRule.equals(rule.id, ignoreCase = true),
                onClick = { onSelectHighLatitudeRule(rule.id) },
                label = { Text(rule.label(lang.code), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.heightIn(min = 48.dp).testTag("onboard_highlat_${rule.id.lowercase()}"),
            )
        }
    }
    Text(
        oText(lang, "المذهب الفقهي (اختياري)", "École juridique (Fiqh, optionnel)", "Jurisprudence School (optional)", "Escuela jurídica (opcional)"),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        FilterChip(
            selected = settings.selectedMadhhabId == com.example.data.catalog.FiqhSchoolCatalog.DEFAULT_MADHHAB_ID,
            onClick = { onSelectMadhhab(com.example.data.catalog.FiqhSchoolCatalog.DEFAULT_MADHHAB_ID) },
            label = { Text(com.example.data.catalog.FiqhSchoolCatalog.unspecifiedLabel.get(lang), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.heightIn(min = 48.dp).testTag("onboard_madhhab_unspecified"),
        )
        com.example.data.catalog.FiqhSchoolCatalog.schools.forEach { school ->
            FilterChip(
                selected = settings.selectedMadhhabId == school.id,
                onClick = { onSelectMadhhab(school.id) },
                label = { Text(school.name.get(lang), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.heightIn(min = 48.dp).testTag("onboard_madhhab_${school.id}"),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnboardingStepGoals(
    settings: UserSettings,
    lang: AppLanguage,
    arabicDigits: Boolean,
    onSelectKhatmaWird: (Int) -> Unit,
    onSelectTasbihTarget: (Int) -> Unit,
) {
    Text(
        oText(lang, "أهدافك اليومية", "Vos objectifs quotidiens", "Your Daily Goals", "Tus metas diarias"),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    Text(
        oText(
            lang,
            "ابدأ بخطة هادئة وثابتة للقرآن والذكر، ويمكنك تعديلها في أي وقت.",
            "Commencez avec un rythme régulier pour le Coran et le dhikr, modifiable à tout moment.",
            "Start with a steady, peaceful Quran and dhikr routine you can adjust anytime.",
            "Empieza con un ritmo constante de Corán y dhikr que podrás ajustar cuando quieras."
        ),
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                oText(lang, "الورد اليومي من القرآن", "Wird quotidien du Coran", "Daily Quran Wird", "Wird diario del Corán"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                listOf(4, 10, 20, 40).forEach { pages ->
                    FilterChip(
                        selected = settings.khatmaWirdPages == pages,
                        onClick = { onSelectKhatmaWird(pages) },
                        label = {
                            Text(
                                formatLocalizedDigits(
                                    oText(lang, "$pages صفحات", "$pages pages", "$pages pages", "$pages páginas"),
                                    arabicDigits,
                                )
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("onboard_wird_$pages"),
                    )
                }
            }
            Text(
                oText(lang, "هدف التسبيح السريع", "Objectif Tasbih rapide", "Quick Tasbih Target", "Meta rápida de Tasbih"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                listOf(33, 99, 100).forEach { target ->
                    FilterChip(
                        selected = settings.tasbihTarget == target,
                        onClick = { onSelectTasbihTarget(target) },
                        label = { Text(formatLocalizedDigits("$target", arabicDigits)) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("onboard_tasbih_$target"),
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingStepSpaces(lang: AppLanguage, arabicDigits: Boolean) {
    Text(
        oText(lang, "فضاءات القرآن الخمسة", "Les 5 espaces Coran", "5 Quran Learning Spaces", "5 Espacios del Corán"),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OnboardingFeatureTile(
            icon = Icons.AutoMirrored.Filled.MenuBook,
            title = oText(lang, "القراءة المصحفية", "Lecture Mushaf", "Mushaf Reading", "Lectura Mushaf"),
            desc = oText(lang, "نص متصل مريح بعلامات الآيات والروايات.", "Flux continu élégant avec marqueurs et riwaya.", "Continuous calligraphic flow with riwaya markers.", "Flujo continuo con marcadores y riwaya."),
        )
        OnboardingFeatureTile(
            icon = Icons.Outlined.Headphones,
            title = oText(lang, "الاستماع والتكرار", "Écoute & répétition", "Listening & Loops", "Escucha y repetición"),
            desc = oText(lang, "تلاوات عالية الجودة مع تكرار الآيات في الخلفية.", "Récitations en arrière-plan avec boucle par verset.", "Background recitations with per-ayah loops.", "Recitaciones en segundo plano con bucle por aleya."),
        )
        OnboardingFeatureTile(
            icon = Icons.Outlined.RecordVoiceOver,
            title = oText(lang, "الحفظ الموجّه", "Hifz guidé", "Guided Hifz", "Hifz guiado"),
            desc = formatLocalizedDigits(
                oText(lang, "إخفاء تدريجي للكلمات ومراجعة متباعدة (1 ← 30 يومًا).", "Masquage progressif et révision espacée (J+1 → J+30).", "Progressive masking and spaced review (D+1 → D+30).", "Ocultamiento progresivo y repaso espaciado (D+1 → D+30)."),
                arabicDigits,
            ),
        )
        OnboardingFeatureTile(
            icon = Icons.Outlined.AutoAwesome,
            title = oText(lang, "التدبر والتجويد", "Tadabbur & Tajwid", "Tafsir & Tajwid", "Tafsir y Tajwid"),
            desc = oText(lang, "تلوين أحكام التجويد وتفاسير موثوقة متصلة بكل آية.", "Codes couleur Tajwid et tafsir liés à chaque verset.", "Tajwid color cues and tafsir linked to every verse.", "Colores de Tajwid y tafsir ligados a cada aleya."),
        )
    }
}

@Composable
private fun OnboardingStepModules(lang: AppLanguage) {
    Text(
        oText(lang, "وحدات منفصلة وواضحة", "Modules clairs et séparés", "Cleanly Separated Modules", "Módulos claros y separados"),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OnboardingFeatureTile(
            icon = Icons.Outlined.LocalLibrary,
            title = oText(lang, "المكتبة المقروءة والحديث", "Livres écrits & Hadiths", "Written Books & Hadith", "Libros escritos y Hadiz"),
            desc = oText(lang, "كتب موثقة وأحاديث وتفاسير جاهزة للقراءة والبحث.", "Ouvrages vérifiés, hadiths et annotations locales.", "Verified books, hadith collections, and local notes.", "Libros verificados, hadices y notas locales."),
        )
        OnboardingFeatureTile(
            icon = Icons.Outlined.Radio,
            title = oText(lang, "الصوتيات والإذاعات المباشرة", "Audio, Radio & Podcasts", "Audio, Radio & Podcasts", "Audio, Radio y Pódcasts"),
            desc = oText(lang, "قسم مستقل للتلاوات والإذاعات الإسلامية والبرامج.", "Espace dédié aux récitateurs, radios directes et séries.", "Dedicated hub for reciters, live radio, and series.", "Espacio dedicado para recitadores, radio en vivo y series."),
        )
        OnboardingFeatureTile(
            icon = Icons.Outlined.CloudDownload,
            title = oText(lang, "مركز التنزيلات دون إنترنت", "Centre hors ligne", "Offline Downloads Center", "Centro sin conexión"),
            desc = oText(lang, "إدارة واضحة للتنزيلات للاستخدام في السفر بلا شبكة.", "Téléchargements maîtrisés pour un accès sans internet.", "Controlled downloads ready whenever you're offline.", "Descargas organizadas listas para usar sin internet."),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnboardingStepThemes(
    settings: UserSettings,
    lang: AppLanguage,
    goldAccent: Color,
    onSelectPalette: (ThemePalette) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
) {
    Text(
        oText(lang, "المظهر وراحة العين", "Thèmes & confort visuel", "Themes & Visual Comfort", "Temas y confort visual"),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    val showcased = listOf(
        ThemePalette.MIDNIGHT,
        ThemePalette.SAGE_GREEN,
        ThemePalette.MUSHAF_CREAM,
        ThemePalette.ISTANBUL_BOSPHORUS,
        ThemePalette.MECCA_MARBLE,
        ThemePalette.OBSIDIAN_TEAL,
        ThemePalette.SEPIA,
        ThemePalette.PURE_OLED,
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        showcased.forEach { p ->
            val selected = settings.themePalette == p
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(if (selected) 1.5.dp else 0.7.dp, if (selected) goldAccent else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .widthIn(min = 128.dp)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSelectPalette(p) }
                    .testTag("onboard_theme_${p.key}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color(p.swatchHex)),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(Color(p.accentHex)),
                        )
                    }
                    Text(
                        text = p.label(lang.code),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
    Text(
        oText(lang, "وضع الإضاءة", "Mode d'affichage", "Display Mode", "Modo de pantalla"),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
        val modes = listOf(
            ThemeMode.SYSTEM to oText(lang, "النظام", "Système", "System", "Sistema"),
            ThemeMode.LIGHT to oText(lang, "فاتح", "Clair", "Light", "Claro"),
            ThemeMode.DARK to oText(lang, "داكن", "Sombre", "Dark", "Oscuro"),
            ThemeMode.OLED to oText(lang, "أسود خالص", "Noir pur", "Pure OLED", "Negro puro"),
        )
        modes.forEach { (mode, label) ->
            FilterChip(
                selected = settings.themeMode == mode,
                onClick = { onSelectThemeMode(mode) },
                label = { Text(label) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
    }
}

@Composable
private fun OnboardingStepAlertsAndFinish(
    settings: UserSettings,
    lang: AppLanguage,
    arabicDigits: Boolean,
    goldAccent: Color,
    onToggleFloatingNotif: (Boolean) -> Unit,
    onToggleFloatingSound: (Boolean) -> Unit,
    onTestBeep: () -> Unit,
) {
    Text(
        oText(lang, "التنبيهات الذكية والودجات", "Alertes discrètes & Hub intelligent", "Smart Alerts & Floating Hub", "Avisos discretos y Hub"),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.8.dp, goldAccent.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        oText(lang, "الإشعارات العائمة الراقية", "Notifications flottantes", "Floating In-App Alerts", "Avisos flotantes"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        oText(lang, "بطاقات تنبيه خفيفة قابلة للسحب للأعلى", "Bandeaux élégants avec glissement", "Gentle swipe-dismiss notification cards", "Tarjetas suaves deslizables"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = settings.floatingNotifEnabled,
                    onCheckedChange = onToggleFloatingNotif,
                    modifier = Modifier.testTag("onboard_floating_notif_switch"),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        oText(lang, "صوت تنبيه هادئ", "Bip sonore discret", "Sober Audible Beep", "Sonido discreto"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        oText(lang, "يحترم تلقائيًا وضع الصمت والاهتزاز", "Respecte le mode silencieux du téléphone", "Respects silent and vibrate phone modes", "Respeta el modo silencio del teléfono"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = settings.floatingNotifSoundEnabled,
                    onCheckedChange = onToggleFloatingSound,
                    modifier = Modifier.testTag("onboard_floating_sound_switch"),
                )
            }
            OutlinedButton(
                onClick = onTestBeep,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("onboard_test_beep_btn"),
            ) {
                Icon(Icons.AutoMirrored.Outlined.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(oText(lang, "جرّب صوت التنبيه الهادئ", "Tester le bip discret", "Preview sober beep", "Probar aviso sonoro"))
            }
        }
    }
    OnboardingFeatureTile(
        icon = Icons.Outlined.TouchApp,
        title = oText(lang, "الزر العائم الذكي", "Bouton flottant intelligent", "Intelligent Floating Hub", "Botón flotante inteligente"),
        desc = oText(lang, "وصول فوري ذكي إلى جميع وحدات التطبيق والعداد السريع.", "Accès contextuel à tous les modules, audio et Tasbih +1.", "Context-aware access to all modules, audio & quick Tasbih.", "Acceso inteligente a todos los módulos, audio y Tasbih."),
    )
    OnboardingFeatureTile(
        icon = Icons.Outlined.Widgets,
        title = formatLocalizedDigits(oText(lang, "8 ودجات شفافة متحركة", "8 widgets transparents animés", "8 Animated Glass Widgets", "8 widgets animados"), arabicDigits),
        desc = oText(lang, "عدّاد تنازلي حي وزخارف إسلامية هادئة على الشاشة الرئيسية.", "Compte à rebours en direct et motifs apaisants.", "Live prayer countdowns with serene geometric motifs.", "Cuenta atrás en vivo y motivos geométricos."),
    )
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Text(
                text = formatLocalizedDigits(
                    AndroidCompatHelper.compatBadgeLabel(lang),
                    arabicDigits,
                ),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun OnboardingFeatureTile(
    icon: ImageVector,
    title: String,
    desc: String,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun OnboardingGeometricBackdrop(
    step: Int,
    goldAccent: Color,
    primaryColor: Color,
    modifier: Modifier = Modifier,
) {
    val stepRotation by animateFloatAsState(
        targetValue = step * 18f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "onboard_step_rot",
    )
    val ambient = rememberInfiniteTransition(label = "onboard_ambient")
    val pulse by ambient.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "onboard_pulse",
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cornerRadius = min(w, h) * 0.28f

        // Soft top-center ambient halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    goldAccent.copy(alpha = 0.08f),
                    Color.Transparent,
                ),
                center = Offset(w / 2f, h * 0.16f),
                radius = min(w, h) * 0.44f * pulse,
            ),
            radius = min(w, h) * 0.44f * pulse,
            center = Offset(w / 2f, h * 0.16f),
        )

        // Minimalist corner Rub el Hizb watermark (top-end)
        val topCenter = Offset(w * 0.96f, h * 0.06f)
        rotate(degrees = stepRotation, pivot = topCenter) {
            drawBismillahOctagram(
                center = topCenter,
                halfSide = cornerRadius * 0.46f,
                color = goldAccent.copy(alpha = 0.11f),
                strokeWidth = 0.9.dp.toPx(),
            )
        }
        drawCircle(
            color = primaryColor.copy(alpha = 0.06f),
            radius = cornerRadius * 0.85f,
            center = topCenter,
            style = Stroke(width = 0.8.dp.toPx()),
        )

        // Minimalist bottom-start concentric arcs
        val bottomCenter = Offset(w * 0.04f, h * 0.94f)
        rotate(degrees = -stepRotation * 0.7f, pivot = bottomCenter) {
            drawBismillahOctagram(
                center = bottomCenter,
                halfSide = cornerRadius * 0.42f,
                color = goldAccent.copy(alpha = 0.10f),
                strokeWidth = 0.9.dp.toPx(),
            )
        }
        drawCircle(
            color = primaryColor.copy(alpha = 0.05f),
            radius = cornerRadius * 0.78f,
            center = bottomCenter,
            style = Stroke(width = 0.8.dp.toPx()),
        )

        // Delicate diamond accents
        drawMinimalistDiamond(
            center = Offset(w * 0.10f, h * 0.14f),
            radius = 3.dp.toPx(),
            color = goldAccent.copy(alpha = 0.28f),
        )
        drawMinimalistDiamond(
            center = Offset(w * 0.90f, h * 0.82f),
            radius = 2.6.dp.toPx(),
            color = goldAccent.copy(alpha = 0.24f),
        )
    }
}

@Composable
private fun OnboardingHeroEmblem(
    icon: ImageVector,
    goldAccent: Color,
    primaryColor: Color,
    containerColor: Color,
) {
    val infinite = rememberInfiniteTransition(label = "hero_emblem_rot")
    val slowAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 36_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "hero_angle",
    )
    Box(
        modifier = Modifier.size(92.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val r = size.minDimension / 2f
            rotate(degrees = slowAngle, pivot = center) {
                drawBismillahOctagram(
                    center = center,
                    halfSide = r * 0.62f,
                    color = goldAccent.copy(alpha = 0.40f),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            drawCircle(
                color = goldAccent.copy(alpha = 0.18f),
                radius = r * 0.92f,
                center = center,
                style = Stroke(width = 0.8.dp.toPx()),
            )
        }
        Surface(
            shape = CircleShape,
            color = containerColor,
            border = BorderStroke(1.2.dp, goldAccent.copy(alpha = 0.65f)),
            modifier = Modifier.size(62.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = primaryColor,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
    }
}
