package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ThemeMode(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark"),
    OLED("oled");

    companion object {
        fun fromKey(key: String): ThemeMode = entries.find { it.key == key } ?: SYSTEM
    }
}

enum class ThemePalette(
    val key: String,
    val labelFr: String,
    val labelEn: String,
    val labelAr: String,
    val descriptionFr: String,
) {
    SAGE_GREEN("sage_green", "Vert doux", "Soft Green", "أخضر هادئ", "Sauge, olive douce & crème"),
    SOFT_ORANGE("soft_orange", "Orange doux", "Soft Orange", "برتقالي دافئ", "Abricot, terre cuite & ivoire"),
    SOFT_BLUE("soft_blue", "Bleu doux", "Soft Blue", "أزرق هادئ", "Bleu ardoise, pastel & crème"),
    SOFT_BROWN("soft_brown", "Marron doux", "Soft Brown", "بني دافئ", "Sable, beige & noisette");

    companion object {
        fun fromKey(key: String): ThemePalette = entries.find { it.key == key } ?: SAGE_GREEN
    }
}

private val SageLightColors = lightColorScheme(
    primary = SagePrimaryLight,
    onPrimary = SageOnPrimaryLight,
    primaryContainer = SageContainerLight,
    onPrimaryContainer = SageOnContainerLight,
    secondary = SageSecondaryLight,
    onSecondary = SageOnSecondaryLight,
    secondaryContainer = SageSecondaryContainerLight,
    onSecondaryContainer = SageOnSecondaryContainerLight,
    tertiary = SageTertiaryLight,
    onTertiary = SageOnTertiaryLight,
    tertiaryContainer = SageTertiaryContainerLight,
    onTertiaryContainer = SageOnTertiaryContainerLight,
    background = SageBackgroundLight,
    onBackground = SageOnBackgroundLight,
    surface = SageSurfaceLight,
    onSurface = SageOnBackgroundLight,
    surfaceVariant = SageSurfaceVariantLight,
    onSurfaceVariant = SageOnSurfaceVariantLight,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3EFE4),
    surfaceContainer = Color(0xFFECE7D9),
    surfaceContainerHigh = Color(0xFFE5DFCE),
    surfaceContainerHighest = Color(0xFFDCD5C1),
    outline = SageOutlineLight,
    outlineVariant = SageOutlineVariantLight,
    error = ErrorRed,
)

private val SageDarkColors = darkColorScheme(
    primary = SagePrimaryDark,
    onPrimary = SageOnPrimaryDark,
    primaryContainer = SageContainerDark,
    onPrimaryContainer = SageOnContainerDark,
    secondary = SageSecondaryDark,
    onSecondary = SageOnSecondaryDark,
    secondaryContainer = SageSecondaryContainerDark,
    onSecondaryContainer = SageOnSecondaryContainerDark,
    tertiary = SageTertiaryDark,
    onTertiary = SageOnTertiaryDark,
    tertiaryContainer = SageTertiaryContainerDark,
    onTertiaryContainer = SageOnTertiaryContainerDark,
    background = SageBackgroundDark,
    onBackground = SageOnBackgroundDark,
    surface = SageSurfaceDark,
    onSurface = SageOnBackgroundDark,
    surfaceVariant = SageSurfaceVariantDark,
    onSurfaceVariant = SageOnSurfaceVariantDark,
    surfaceContainerLowest = Color(0xFF0A100D),
    surfaceContainerLow = Color(0xFF18221E),
    surfaceContainer = Color(0xFF1D2823),
    surfaceContainerHigh = Color(0xFF24312B),
    surfaceContainerHighest = Color(0xFF2D3B34),
    outline = SageOutlineDark,
    outlineVariant = SageOutlineVariantDark,
    error = ErrorRedDark,
)

private val OrangeLightColors = lightColorScheme(
    primary = OrangePrimaryLight,
    onPrimary = OrangeOnPrimaryLight,
    primaryContainer = OrangeContainerLight,
    onPrimaryContainer = OrangeOnContainerLight,
    secondary = OrangeSecondaryLight,
    onSecondary = OrangeOnSecondaryLight,
    secondaryContainer = OrangeSecondaryContainerLight,
    onSecondaryContainer = OrangeOnSecondaryContainerLight,
    tertiary = OrangeTertiaryLight,
    onTertiary = OrangeOnTertiaryLight,
    tertiaryContainer = OrangeTertiaryContainerLight,
    onTertiaryContainer = OrangeOnTertiaryContainerLight,
    background = OrangeBackgroundLight,
    onBackground = OrangeOnBackgroundLight,
    surface = OrangeSurfaceLight,
    onSurface = OrangeOnBackgroundLight,
    surfaceVariant = OrangeSurfaceVariantLight,
    onSurfaceVariant = OrangeOnSurfaceVariantLight,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6EFE4),
    surfaceContainer = Color(0xFFEFE5D7),
    surfaceContainerHigh = Color(0xFFE8DCCB),
    surfaceContainerHighest = Color(0xFFDFD0BC),
    outline = OrangeOutlineLight,
    outlineVariant = OrangeOutlineVariantLight,
    error = ErrorRed,
)

private val OrangeDarkColors = darkColorScheme(
    primary = OrangePrimaryDark,
    onPrimary = OrangeOnPrimaryDark,
    primaryContainer = OrangeContainerDark,
    onPrimaryContainer = OrangeOnContainerDark,
    secondary = OrangeSecondaryDark,
    onSecondary = OrangeOnSecondaryDark,
    secondaryContainer = OrangeSecondaryContainerDark,
    onSecondaryContainer = OrangeOnSecondaryContainerDark,
    tertiary = OrangeTertiaryDark,
    onTertiary = OrangeOnTertiaryDark,
    tertiaryContainer = OrangeTertiaryContainerDark,
    onTertiaryContainer = OrangeOnTertiaryContainerDark,
    background = OrangeBackgroundDark,
    onBackground = OrangeOnBackgroundDark,
    surface = OrangeSurfaceDark,
    onSurface = OrangeOnBackgroundDark,
    surfaceVariant = OrangeSurfaceVariantDark,
    onSurfaceVariant = OrangeOnSurfaceVariantDark,
    surfaceContainerLowest = Color(0xFF100B08),
    surfaceContainerLow = Color(0xFF221A15),
    surfaceContainer = Color(0xFF291F19),
    surfaceContainerHigh = Color(0xFF32261F),
    surfaceContainerHighest = Color(0xFF3C2E26),
    outline = OrangeOutlineDark,
    outlineVariant = OrangeOutlineVariantDark,
    error = ErrorRedDark,
)

private val BlueLightColors = lightColorScheme(
    primary = BluePrimaryLight,
    onPrimary = BlueOnPrimaryLight,
    primaryContainer = BlueContainerLight,
    onPrimaryContainer = BlueOnContainerLight,
    secondary = BlueSecondaryLight,
    onSecondary = BlueOnSecondaryLight,
    secondaryContainer = BlueSecondaryContainerLight,
    onSecondaryContainer = BlueOnSecondaryContainerLight,
    tertiary = BlueTertiaryLight,
    onTertiary = BlueOnTertiaryLight,
    tertiaryContainer = BlueTertiaryContainerLight,
    onTertiaryContainer = BlueOnTertiaryContainerLight,
    background = BlueBackgroundLight,
    onBackground = BlueOnBackgroundLight,
    surface = BlueSurfaceLight,
    onSurface = BlueOnBackgroundLight,
    surfaceVariant = BlueSurfaceVariantLight,
    onSurfaceVariant = BlueOnSurfaceVariantLight,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F0EB),
    surfaceContainer = Color(0xFFE7E8E2),
    surfaceContainerHigh = Color(0xFFDCE0DC),
    surfaceContainerHighest = Color(0xFFD0D6D4),
    outline = BlueOutlineLight,
    outlineVariant = BlueOutlineVariantLight,
    error = ErrorRed,
)

private val BlueDarkColors = darkColorScheme(
    primary = BluePrimaryDark,
    onPrimary = BlueOnPrimaryDark,
    primaryContainer = BlueContainerDark,
    onPrimaryContainer = BlueOnContainerDark,
    secondary = BlueSecondaryDark,
    onSecondary = BlueOnSecondaryDark,
    secondaryContainer = BlueSecondaryContainerDark,
    onSecondaryContainer = BlueOnSecondaryContainerDark,
    tertiary = BlueTertiaryDark,
    onTertiary = BlueOnTertiaryDark,
    tertiaryContainer = BlueTertiaryContainerDark,
    onTertiaryContainer = BlueOnTertiaryContainerDark,
    background = BlueBackgroundDark,
    onBackground = BlueOnBackgroundDark,
    surface = BlueSurfaceDark,
    onSurface = BlueOnBackgroundDark,
    surfaceVariant = BlueSurfaceVariantDark,
    onSurfaceVariant = BlueOnSurfaceVariantDark,
    surfaceContainerLowest = Color(0xFF090D11),
    surfaceContainerLow = Color(0xFF182028),
    surfaceContainer = Color(0xFF1D2731),
    surfaceContainerHigh = Color(0xFF24303C),
    surfaceContainerHighest = Color(0xFF2D3B49),
    outline = BlueOutlineDark,
    outlineVariant = BlueOutlineVariantDark,
    error = ErrorRedDark,
)

private val BrownLightColors = lightColorScheme(
    primary = BrownPrimaryLight,
    onPrimary = BrownOnPrimaryLight,
    primaryContainer = BrownContainerLight,
    onPrimaryContainer = BrownOnContainerLight,
    secondary = BrownSecondaryLight,
    onSecondary = BrownOnSecondaryLight,
    secondaryContainer = BrownSecondaryContainerLight,
    onSecondaryContainer = BrownOnSecondaryContainerLight,
    tertiary = BrownTertiaryLight,
    onTertiary = BrownOnTertiaryLight,
    tertiaryContainer = BrownTertiaryContainerLight,
    onTertiaryContainer = BrownOnTertiaryContainerLight,
    background = BrownBackgroundLight,
    onBackground = BrownOnBackgroundLight,
    surface = BrownSurfaceLight,
    onSurface = BrownOnBackgroundLight,
    surfaceVariant = BrownSurfaceVariantLight,
    onSurfaceVariant = BrownOnSurfaceVariantLight,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2EADF),
    surfaceContainer = Color(0xFFEAE0D2),
    surfaceContainerHigh = Color(0xFFE1D5C4),
    surfaceContainerHighest = Color(0xFFD6C8B4),
    outline = BrownOutlineLight,
    outlineVariant = BrownOutlineVariantLight,
    error = ErrorRed,
)

private val BrownDarkColors = darkColorScheme(
    primary = BrownPrimaryDark,
    onPrimary = BrownOnPrimaryDark,
    primaryContainer = BrownContainerDark,
    onPrimaryContainer = BrownOnContainerDark,
    secondary = BrownSecondaryDark,
    onSecondary = BrownOnSecondaryDark,
    secondaryContainer = BrownSecondaryContainerDark,
    onSecondaryContainer = BrownOnSecondaryContainerDark,
    tertiary = BrownTertiaryDark,
    onTertiary = BrownOnTertiaryDark,
    tertiaryContainer = BrownTertiaryContainerDark,
    onTertiaryContainer = BrownOnTertiaryContainerDark,
    background = BrownBackgroundDark,
    onBackground = BrownOnBackgroundDark,
    surface = BrownSurfaceDark,
    onSurface = BrownOnBackgroundDark,
    surfaceVariant = BrownSurfaceVariantDark,
    onSurfaceVariant = BrownOnSurfaceVariantDark,
    surfaceContainerLowest = Color(0xFF0E0B08),
    surfaceContainerLow = Color(0xFF211B16),
    surfaceContainer = Color(0xFF28211B),
    surfaceContainerHigh = Color(0xFF302820),
    surfaceContainerHighest = Color(0xFF393027),
    outline = BrownOutlineDark,
    outlineVariant = BrownOutlineVariantDark,
    error = ErrorRedDark,
)

val RafiqShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

data class ReadingVisuals(
    val arabicFontChoice: ArabicFontChoice = ArabicFontChoice.AMIRI,
    val arabicFontSizeSp: Float = 28f,
    val lineHeightMultiplier: Float = 1.95f,
    val nightComfortWarmth: Boolean = false,
    val highContrast: Boolean = false,
    val isDark: Boolean = false,
    val palette: ThemePalette = ThemePalette.SAGE_GREEN,
    val mushafPaper: Color = SageMushafPaperLight,
    val mushafBorder: Color = SageMushafBorderLight,
    val mushafAccent: Color = SageSecondaryLight,
    val heroScrimStart: Color = Color(0xF01C3B30),
    val heroScrimMid: Color = Color(0xD92D604E),
    val heroScrimEnd: Color = Color(0x452D604E),
)

val LocalReadingVisuals = staticCompositionLocalOf { ReadingVisuals() }

data class ResolvedThemePalette(
    val colorScheme: ColorScheme,
    val palette: ThemePalette,
    val isDark: Boolean,
    val highContrast: Boolean,
    val nightComfortWarmth: Boolean,
    val mushafPaper: Color,
    val mushafBorder: Color,
    val mushafAccent: Color,
    val heroScrimStart: Color,
    val heroScrimMid: Color,
    val heroScrimEnd: Color,
)

fun resolveThemePalette(
    themeMode: ThemeMode,
    systemDark: Boolean,
    highContrast: Boolean,
    nightComfortWarmth: Boolean,
    palette: ThemePalette = ThemePalette.SAGE_GREEN,
): ResolvedThemePalette {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.OLED -> true
    }

    val rawScheme = when (palette) {
        ThemePalette.SAGE_GREEN -> if (useDark) SageDarkColors else SageLightColors
        ThemePalette.SOFT_ORANGE -> if (useDark) OrangeDarkColors else OrangeLightColors
        ThemePalette.SOFT_BLUE -> if (useDark) BlueDarkColors else BlueLightColors
        ThemePalette.SOFT_BROWN -> if (useDark) BrownDarkColors else BrownLightColors
    }

    val baseScheme = if (themeMode == ThemeMode.OLED) {
        rawScheme.copy(
            background = OledBackground,
            surface = OledSurface,
            surfaceVariant = OledSurfaceVariant,
            surfaceContainerLowest = OledBackground,
            surfaceContainerLow = Color(0xFF0A0B0A),
            surfaceContainer = Color(0xFF101211),
            surfaceContainerHigh = Color(0xFF161917),
            surfaceContainerHighest = Color(0xFF1E221F),
        )
    } else {
        rawScheme
    }

    val (paperBase, borderBase, accentBase) = when (palette) {
        ThemePalette.SAGE_GREEN -> Triple(
            if (useDark) SageMushafPaperDark else SageMushafPaperLight,
            if (useDark) SageMushafBorderDark else SageMushafBorderLight,
            if (useDark) SageSecondaryDark else SageSecondaryLight,
        )
        ThemePalette.SOFT_ORANGE -> Triple(
            if (useDark) OrangeMushafPaperDark else OrangeMushafPaperLight,
            if (useDark) OrangeMushafBorderDark else OrangeMushafBorderLight,
            if (useDark) OrangeSecondaryDark else OrangeSecondaryLight,
        )
        ThemePalette.SOFT_BLUE -> Triple(
            if (useDark) BlueMushafPaperDark else BlueMushafPaperLight,
            if (useDark) BlueMushafBorderDark else BlueMushafBorderLight,
            if (useDark) BlueSecondaryDark else BlueSecondaryLight,
        )
        ThemePalette.SOFT_BROWN -> Triple(
            if (useDark) BrownMushafPaperDark else BrownMushafPaperLight,
            if (useDark) BrownMushafBorderDark else BrownMushafBorderLight,
            if (useDark) BrownSecondaryDark else BrownSecondaryLight,
        )
    }

    val scrimBase = if (useDark) rawScheme.primaryContainer else rawScheme.primary

    val finalScheme = when {
        highContrast && useDark -> baseScheme.copy(
            onBackground = Color.White,
            onSurface = Color.White,
            outline = Color(0xFFD6DDD9),
        )
        highContrast && !useDark -> baseScheme.copy(
            background = Color.White,
            surface = Color.White,
            onBackground = Color.Black,
            onSurface = Color.Black,
            outline = Color(0xFF2B2B2B),
        )
        nightComfortWarmth && useDark -> baseScheme.copy(
            background = Color(0xFF14110C),
            surface = Color(0xFF1A1610),
            surfaceContainerLow = Color(0xFF1E1912),
            surfaceContainer = Color(0xFF241E15),
            onBackground = Color(0xFFF3E7D2),
            onSurface = Color(0xFFF3E7D2),
        )
        nightComfortWarmth && !useDark -> baseScheme.copy(
            background = Color(0xFFF7EFE0),
            surface = Color(0xFFFBF4E6),
            surfaceContainerLow = Color(0xFFF2E8D5),
            surfaceContainer = Color(0xFFECE0CA),
            onBackground = Color(0xFF2C2318),
            onSurface = Color(0xFF2C2318),
        )
        else -> baseScheme
    }

    val finalPaper = when {
        highContrast && useDark -> Color.Black
        highContrast && !useDark -> Color.White
        themeMode == ThemeMode.OLED -> Color(0xFF070808)
        nightComfortWarmth && useDark -> Color(0xFF1A150F)
        nightComfortWarmth && !useDark -> Color(0xFFF9F1DF)
        else -> paperBase
    }

    return ResolvedThemePalette(
        colorScheme = finalScheme,
        palette = palette,
        isDark = useDark,
        highContrast = highContrast,
        nightComfortWarmth = nightComfortWarmth,
        mushafPaper = finalPaper,
        mushafBorder = borderBase,
        mushafAccent = accentBase,
        heroScrimStart = scrimBase.copy(alpha = 0.94f),
        heroScrimMid = scrimBase.copy(alpha = 0.80f),
        heroScrimEnd = scrimBase.copy(alpha = 0.25f),
    )
}

@Composable
fun RafiqIslamTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    themePalette: ThemePalette = ThemePalette.SAGE_GREEN,
    isArabicUi: Boolean = false,
    latinScale: Float = 1.0f,
    highContrast: Boolean = false,
    readingVisuals: ReadingVisuals = ReadingVisuals(),
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val resolved = resolveThemePalette(
        themeMode = themeMode,
        systemDark = systemDark,
        highContrast = highContrast,
        nightComfortWarmth = readingVisuals.nightComfortWarmth,
        palette = themePalette,
    )

    CompositionLocalProvider(
        LocalReadingVisuals provides readingVisuals.copy(
            isDark = resolved.isDark,
            highContrast = resolved.highContrast,
            nightComfortWarmth = resolved.nightComfortWarmth,
            palette = resolved.palette,
            mushafPaper = resolved.mushafPaper,
            mushafBorder = resolved.mushafBorder,
            mushafAccent = resolved.mushafAccent,
            heroScrimStart = resolved.heroScrimStart,
            heroScrimMid = resolved.heroScrimMid,
            heroScrimEnd = resolved.heroScrimEnd,
        )
    ) {
        MaterialTheme(
            colorScheme = resolved.colorScheme,
            typography = buildAppTypography(isArabicUi = isArabicUi, latinScale = latinScale),
            shapes = RafiqShapes,
            content = content,
        )
    }
}
