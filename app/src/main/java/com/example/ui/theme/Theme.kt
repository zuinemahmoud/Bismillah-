package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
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

private val LightColors = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = EmeraldOnPrimaryLight,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = EmeraldOnContainerLight,
    secondary = BrassSecondaryLight,
    onSecondary = BrassOnSecondaryLight,
    secondaryContainer = BrassContainerLight,
    onSecondaryContainer = BrassOnContainerLight,
    tertiary = TealTertiaryLight,
    onTertiary = TealOnTertiaryLight,
    tertiaryContainer = TealContainerLight,
    onTertiaryContainer = TealOnContainerLight,
    background = ParchmentBackgroundLight,
    onBackground = ParchmentOnBackgroundLight,
    surface = ParchmentSurfaceLight,
    onSurface = ParchmentOnBackgroundLight,
    surfaceVariant = ParchmentSurfaceVariantLight,
    onSurfaceVariant = ParchmentOnSurfaceVariantLight,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F1E6),
    surfaceContainer = Color(0xFFF1EBDD),
    surfaceContainerHigh = Color(0xFFEBE4D4),
    surfaceContainerHighest = Color(0xFFE3DBCA),
    outline = ParchmentOutlineLight,
    outlineVariant = ParchmentOutlineVariantLight,
    error = ErrorRed,
)

private val DarkColors = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = EmeraldOnPrimaryDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = EmeraldOnContainerDark,
    secondary = BrassSecondaryDark,
    onSecondary = BrassOnSecondaryDark,
    secondaryContainer = BrassContainerDark,
    onSecondaryContainer = BrassOnContainerDark,
    tertiary = TealTertiaryDark,
    onTertiary = TealOnTertiaryDark,
    tertiaryContainer = TealContainerDark,
    onTertiaryContainer = TealOnContainerDark,
    background = MidnightBackgroundDark,
    onBackground = MidnightOnBackgroundDark,
    surface = MidnightSurfaceDark,
    onSurface = MidnightOnBackgroundDark,
    surfaceVariant = MidnightSurfaceVariantDark,
    onSurfaceVariant = MidnightOnSurfaceVariantDark,
    surfaceContainerLowest = Color(0xFF070E0C),
    surfaceContainerLow = Color(0xFF101B18),
    surfaceContainer = Color(0xFF14211E),
    surfaceContainerHigh = Color(0xFF192925),
    surfaceContainerHighest = Color(0xFF21332E),
    outline = MidnightOutlineDark,
    outlineVariant = MidnightOutlineVariantDark,
    error = ErrorRedDark,
)

private val OledColors = DarkColors.copy(
    background = OledBackground,
    surface = OledSurface,
    surfaceVariant = OledSurfaceVariant,
    surfaceContainerLowest = OledBackground,
    surfaceContainerLow = Color(0xFF080C0B),
    surfaceContainer = Color(0xFF0D1412),
    surfaceContainerHigh = Color(0xFF131D1A),
    surfaceContainerHighest = Color(0xFF1A2622),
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
)

val LocalReadingVisuals = staticCompositionLocalOf { ReadingVisuals() }

data class ResolvedThemePalette(
    val colorScheme: androidx.compose.material3.ColorScheme,
    val isDark: Boolean,
    val highContrast: Boolean,
    val nightComfortWarmth: Boolean,
)

fun resolveThemePalette(
    themeMode: ThemeMode,
    systemDark: Boolean,
    highContrast: Boolean,
    nightComfortWarmth: Boolean,
): ResolvedThemePalette {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.OLED -> true
    }

    val baseScheme = when (themeMode) {
        ThemeMode.OLED -> OledColors
        ThemeMode.DARK -> DarkColors
        ThemeMode.LIGHT -> LightColors
        ThemeMode.SYSTEM -> if (systemDark) DarkColors else LightColors
    }

    val finalScheme = when {
        highContrast && useDark -> baseScheme.copy(
            onBackground = Color.White,
            onSurface = Color.White,
            outline = Color(0xFFD0DCD6)
        )
        highContrast && !useDark -> baseScheme.copy(
            background = Color.White,
            surface = Color.White,
            onBackground = Color.Black,
            onSurface = Color.Black,
            outline = Color(0xFF2B2B2B)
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

    return ResolvedThemePalette(
        colorScheme = finalScheme,
        isDark = useDark,
        highContrast = highContrast,
        nightComfortWarmth = nightComfortWarmth,
    )
}

@Composable
fun RafiqIslamTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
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
    )

    CompositionLocalProvider(
        LocalReadingVisuals provides readingVisuals.copy(
            isDark = resolved.isDark,
            highContrast = resolved.highContrast,
            nightComfortWarmth = resolved.nightComfortWarmth,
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
