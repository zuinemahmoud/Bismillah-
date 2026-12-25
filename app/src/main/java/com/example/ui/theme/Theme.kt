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

/**
 * Rich collection of 14 curated themes (preserving the 4 original keys for full backward compatibility).
 * Each palette defines harmonious light, dark, and Mushaf reading paper tones.
 */
enum class ThemePalette(
    val key: String,
    val labelFr: String,
    val labelEn: String,
    val labelAr: String,
    val descriptionFr: String,
    val descriptionEn: String,
    val descriptionAr: String,
    val swatchHex: Long,
    val accentHex: Long,
    val paperHex: Long,
    val suggestedMode: ThemeMode? = null,
) {
    MUSHAF_CREAM(
        "mushaf_cream", "Crème Mushaf", "Mushaf Cream", "كريمي المصحف",
        "Papier ivoire traditionnel & or ancien", "Classic ivory paper & antique gold", "ورق عاجي تقليدي وذهب هادئ",
        0xFF7B5B29, 0xFFB8924A, 0xFFFBF5E6
    ),
    SAGE_GREEN(
        "sage_green", "Vert Marocain", "Moroccan Green", "أخضر مغربي",
        "Zellige émeraude, sauge & crème", "Emerald zellige, sage & cream", "أخضر زليج ومريمية وكريمي",
        0xFF2D604E, 0xFFB59652, 0xFFFCF8ED
    ),
    OLIVE(
        "olive", "Olivier", "Olive", "زيتوني",
        "Feuille d'olivier, mousse & lin", "Olive leaf, moss & linen", "ورق الزيتون وكتان دافئ",
        0xFF4E5D2F, 0xFF9C8B4F, 0xFFF8F6EC
    ),
    SOFT_BLUE(
        "soft_blue", "Bleu Andalous", "Andalusian Blue", "أزرق أندلسي",
        "Bleu de Fès, ardoise douce & parchemin", "Fez blue, soft slate & parchment", "أزرق فاسي ورمادي ناعم",
        0xFF345E7D, 0xFF7B9AB0, 0xFFF9F8F3
    ),
    CHEFCHAOUEN(
        "chefchaouen", "Azur Chefchaouen", "Chefchaouen Azure", "أزرق شفشاون",
        "Bleu azur lumineux & chaux blanche", "Bright azure & limewashed white", "أزرق مشرق وأبيض ناصع",
        0xFF1F6FA8, 0xFF4DA3D9, 0xFFF4F9FD
    ),
    SAHARA_SAND(
        "sahara_sand", "Sable du Sahara", "Sahara Sand", "رمال الصحراء",
        "Dune dorée, ocre clair & ivoire", "Golden dune, soft ochre & ivory", "كثبان ذهبية ومغرة ناعمة",
        0xFF9A6E3A, 0xFFCFA161, 0xFFFBF4E6
    ),
    SOFT_BROWN(
        "soft_brown", "Marron Doux", "Warm Brown", "بني دافئ",
        "Noisette, cèdre de l'Atlas & beige", "Hazelnut, Atlas cedar & beige", "بندق وأرز الأطلس وبيج",
        0xFF6B4C35, 0xFFAD8A62, 0xFFFBF6EC
    ),
    SOFT_ORANGE(
        "soft_orange", "Terre de Marrakech", "Marrakech Clay", "طين مراكش",
        "Terre cuite douce, abricot & ivoire", "Soft terracotta, apricot & ivory", "طين دافئ ومشمشي وعاجي",
        0xFF9A4D2E, 0xFFC48B62, 0xFFFDF9F2
    ),
    SEPIA(
        "sepia", "Sépia Manuscrit", "Manuscript Sepia", "سيبيا المخطوطات",
        "Parchemin ancien & encre brune", "Aged parchment & sepia ink", "رق قديم وحبر بني",
        0xFF6D4C2D, 0xFFA67B4E, 0xFFF3E7D0
    ),
    LAVENDER(
        "lavender", "Lavande", "Lavender", "خزامى",
        "Lavande apaisante, prune & perle", "Calming lavender, plum & pearl", "خزامى هادئة ولؤلؤي",
        0xFF5E4B8B, 0xFF9582C0, 0xFFF8F6FC
    ),
    MIDNIGHT(
        "midnight", "Nuit de Médine", "Medina Midnight", "ليل المدينة",
        "Indigo nocturne & dorure douce", "Night indigo & soft gilt", "نيلي ليلي وتذهيب هادئ",
        0xFF283A63, 0xFFD4B56A, 0xFF141B29,
        suggestedMode = ThemeMode.DARK
    ),
    PURE_OLED(
        "pure_oled", "Noir Pur AMOLED", "Pure Black AMOLED", "أسود فائق التوفير",
        "Noir intégral économe en batterie", "True black battery saver", "أسود خالص لتوفير البطارية",
        0xFF0A0A0A, 0xFF88CBAF, 0xFF050606,
        suggestedMode = ThemeMode.OLED
    ),
    LIGHT_CLASSIC(
        "light_classic", "Clair Classique", "Light Classic", "فاتح كلاسيكي",
        "Blanc net & vert émeraude discret", "Crisp white & subtle emerald", "أبيض نقي وأخضر هادئ",
        0xFF1E6B52, 0xFF5E8C7A, 0xFFFFFFFF,
        suggestedMode = ThemeMode.LIGHT
    ),
    DARK_CLASSIC(
        "dark_classic", "Sombre Classique", "Dark Classic", "داكن كلاسيكي",
        "Anthracite reposant & sauge lumineuse", "Restful charcoal & bright sage", "فحمي مريح ومريمية مشرقة",
        0xFF263238, 0xFF80CBC4, 0xFF161D20,
        suggestedMode = ThemeMode.DARK
    );

    fun label(lang: String): String = when (lang) {
        "ar" -> labelAr
        "en" -> labelEn
        "es" -> when (this) {
            MUSHAF_CREAM -> "Crema Mushaf"
            SAGE_GREEN -> "Verde Marroquí"
            OLIVE -> "Olivo"
            SOFT_BLUE -> "Azul Andalusí"
            CHEFCHAOUEN -> "Azul Chauen"
            SAHARA_SAND -> "Arena del Sáhara"
            SOFT_BROWN -> "Marrón Cálido"
            SOFT_ORANGE -> "Tierra de Marrakech"
            SEPIA -> "Sepia Manuscrito"
            LAVENDER -> "Lavanda"
            MIDNIGHT -> "Noche de Medina"
            PURE_OLED -> "Negro Puro"
            LIGHT_CLASSIC -> "Claro Clásico"
            DARK_CLASSIC -> "Oscuro Clásico"
        }
        else -> labelFr
    }

    fun description(lang: String): String = when (lang) {
        "ar" -> descriptionAr
        "en" -> descriptionEn
        "es" -> when (this) {
            MUSHAF_CREAM -> "Papel marfil clásico y oro antiguo"
            SAGE_GREEN -> "Zellige esmeralda, salvia y crema"
            OLIVE -> "Hoja de olivo, musgo y lino"
            SOFT_BLUE -> "Azul de Fez, pizarra suave y pergamino"
            CHEFCHAOUEN -> "Azul brillante y blanco cal"
            SAHARA_SAND -> "Duna dorada, ocre suave y marfil"
            SOFT_BROWN -> "Avellana, cedro del Atlas y beige"
            SOFT_ORANGE -> "Terracota suave, albaricoque y marfil"
            SEPIA -> "Pergamino antiguo y tinta sepia"
            LAVENDER -> "Lavanda relajante, ciruela y perla"
            MIDNIGHT -> "Índigo nocturno y dorado suave"
            PURE_OLED -> "Negro puro para ahorrar batería"
            LIGHT_CLASSIC -> "Blanco nítido y esmeralda sutil"
            DARK_CLASSIC -> "Carbón sereno y salvia luminosa"
        }
        else -> descriptionFr
    }

    companion object {
        fun fromKey(key: String): ThemePalette = entries.find { it.key == key } ?: SAGE_GREEN
    }
}

private data class PaletteTokens(
    val primaryLight: Color,
    val containerLight: Color,
    val onContainerLight: Color,
    val secondaryLight: Color,
    val bgLight: Color,
    val surfaceVarLight: Color,
    val onSurfaceLight: Color,
    val paperLight: Color,
    val borderLight: Color,
    val primaryDark: Color,
    val onPrimaryDark: Color,
    val containerDark: Color,
    val onContainerDark: Color,
    val secondaryDark: Color,
    val bgDark: Color,
    val surfaceVarDark: Color,
    val onSurfaceDark: Color,
    val paperDark: Color,
    val borderDark: Color,
)

private fun buildLight(t: PaletteTokens): ColorScheme = lightColorScheme(
    primary = t.primaryLight,
    onPrimary = Color.White,
    primaryContainer = t.containerLight,
    onPrimaryContainer = t.onContainerLight,
    secondary = t.secondaryLight,
    onSecondary = Color.White,
    secondaryContainer = t.surfaceVarLight,
    onSecondaryContainer = t.onSurfaceLight,
    tertiary = t.secondaryLight,
    onTertiary = Color.White,
    tertiaryContainer = t.containerLight,
    onTertiaryContainer = t.onContainerLight,
    background = t.bgLight,
    onBackground = t.onSurfaceLight,
    surface = t.bgLight,
    onSurface = t.onSurfaceLight,
    surfaceVariant = t.surfaceVarLight,
    onSurfaceVariant = t.onSurfaceLight.copy(alpha = 0.78f),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = lerpColor(t.bgLight, t.surfaceVarLight, 0.35f),
    surfaceContainer = lerpColor(t.bgLight, t.surfaceVarLight, 0.65f),
    surfaceContainerHigh = t.surfaceVarLight,
    surfaceContainerHighest = lerpColor(t.surfaceVarLight, t.primaryLight, 0.08f),
    outline = t.onSurfaceLight.copy(alpha = 0.45f),
    outlineVariant = t.onSurfaceLight.copy(alpha = 0.16f),
    error = ErrorRed,
)

private fun buildDark(t: PaletteTokens): ColorScheme = darkColorScheme(
    primary = t.primaryDark,
    onPrimary = t.onPrimaryDark,
    primaryContainer = t.containerDark,
    onPrimaryContainer = t.onContainerDark,
    secondary = t.secondaryDark,
    onSecondary = t.onPrimaryDark,
    secondaryContainer = t.surfaceVarDark,
    onSecondaryContainer = t.onSurfaceDark,
    tertiary = t.secondaryDark,
    onTertiary = t.onPrimaryDark,
    tertiaryContainer = t.containerDark,
    onTertiaryContainer = t.onContainerDark,
    background = t.bgDark,
    onBackground = t.onSurfaceDark,
    surface = t.bgDark,
    onSurface = t.onSurfaceDark,
    surfaceVariant = t.surfaceVarDark,
    onSurfaceVariant = t.onSurfaceDark.copy(alpha = 0.78f),
    surfaceContainerLowest = lerpColor(Color.Black, t.bgDark, 0.6f),
    surfaceContainerLow = lerpColor(t.bgDark, t.surfaceVarDark, 0.4f),
    surfaceContainer = lerpColor(t.bgDark, t.surfaceVarDark, 0.7f),
    surfaceContainerHigh = t.surfaceVarDark,
    surfaceContainerHighest = lerpColor(t.surfaceVarDark, Color.White, 0.08f),
    outline = t.onSurfaceDark.copy(alpha = 0.42f),
    outlineVariant = t.onSurfaceDark.copy(alpha = 0.16f),
    error = ErrorRedDark,
)

private fun lerpColor(a: Color, b: Color, t: Float): Color = Color(
    red = a.red + (b.red - a.red) * t,
    green = a.green + (b.green - a.green) * t,
    blue = a.blue + (b.blue - a.blue) * t,
    alpha = 1f,
)

private val PaletteTokenMap: Map<ThemePalette, PaletteTokens> = mapOf(
    ThemePalette.MUSHAF_CREAM to PaletteTokens(
        Color(0xFF7B5B29), Color(0xFFF3E4C4), Color(0xFF332308), Color(0xFF9A7740),
        Color(0xFFFAF4E6), Color(0xFFEDE2CB), Color(0xFF231B10), Color(0xFFFBF5E6), Color(0xFFB8924A),
        Color(0xFFE2C281), Color(0xFF3C2B0C), Color(0xFF563F18), Color(0xFFF7E7C6), Color(0xFFCBB282),
        Color(0xFF15120C), Color(0xFF262016), Color(0xFFF0E6D4), Color(0xFF1A150E), Color(0xFFD2B26B),
    ),
    ThemePalette.SAGE_GREEN to PaletteTokens(
        SagePrimaryLight, SageContainerLight, SageOnContainerLight, SageSecondaryLight,
        SageBackgroundLight, SageSurfaceVariantLight, SageOnBackgroundLight, SageMushafPaperLight, SageMushafBorderLight,
        SagePrimaryDark, SageOnPrimaryDark, SageContainerDark, SageOnContainerDark, SageSecondaryDark,
        SageBackgroundDark, SageSurfaceVariantDark, SageOnBackgroundDark, SageMushafPaperDark, SageMushafBorderDark,
    ),
    ThemePalette.OLIVE to PaletteTokens(
        Color(0xFF4E5D2F), Color(0xFFE0E8CA), Color(0xFF1E260C), Color(0xFF7B7645),
        Color(0xFFF6F4E8), Color(0xFFE6E3D0), Color(0xFF1F2217), Color(0xFFF8F6EC), Color(0xFF9C8B4F),
        Color(0xFFB7C98F), Color(0xFF232C11), Color(0xFF3A4620), Color(0xFFE2EBC9), Color(0xFFCAC38D),
        Color(0xFF11140E), Color(0xFF22271B), Color(0xFFE7E9DD), Color(0xFF171B13), Color(0xFFB5A467),
    ),
    ThemePalette.SOFT_BLUE to PaletteTokens(
        BluePrimaryLight, BlueContainerLight, BlueOnContainerLight, BlueSecondaryLight,
        BlueBackgroundLight, BlueSurfaceVariantLight, BlueOnBackgroundLight, BlueMushafPaperLight, BlueMushafBorderLight,
        BluePrimaryDark, BlueOnPrimaryDark, BlueContainerDark, BlueOnContainerDark, BlueSecondaryDark,
        BlueBackgroundDark, BlueSurfaceVariantDark, BlueOnBackgroundDark, BlueMushafPaperDark, BlueMushafBorderDark,
    ),
    ThemePalette.CHEFCHAOUEN to PaletteTokens(
        Color(0xFF1F6FA8), Color(0xFFD3E9FA), Color(0xFF0A2C47), Color(0xFF2E858B),
        Color(0xFFF3F8FD), Color(0xFFE0ECF6), Color(0xFF11202D), Color(0xFFF7FBFF), Color(0xFF4DA3D9),
        Color(0xFF83C5F5), Color(0xFF073252), Color(0xFF154E78), Color(0xFFD6ECFC), Color(0xFF7FD1D6),
        Color(0xFF0C151D), Color(0xFF1A2936), Color(0xFFE2EDF7), Color(0xFF111D28), Color(0xFF69B3E4),
    ),
    ThemePalette.SAHARA_SAND to PaletteTokens(
        Color(0xFF9A6E3A), Color(0xFFF6E3C6), Color(0xFF3B240A), Color(0xFF8D6F52),
        Color(0xFFFBF4E6), Color(0xFFEDE0CB), Color(0xFF281F15), Color(0xFFFDF6E9), Color(0xFFCFA161),
        Color(0xFFE5BA82), Color(0xFF422A0B), Color(0xFF5D3E18), Color(0xFFF8E6CE), Color(0xFFD1B797),
        Color(0xFF17120D), Color(0xFF2A2118), Color(0xFFF2E6D7), Color(0xFF1D1610), Color(0xFFDDB072),
    ),
    ThemePalette.SOFT_BROWN to PaletteTokens(
        BrownPrimaryLight, BrownContainerLight, BrownOnContainerLight, BrownSecondaryLight,
        BrownBackgroundLight, BrownSurfaceVariantLight, BrownOnBackgroundLight, BrownMushafPaperLight, BrownMushafBorderLight,
        BrownPrimaryDark, BrownOnPrimaryDark, BrownContainerDark, BrownOnContainerDark, BrownSecondaryDark,
        BrownBackgroundDark, BrownSurfaceVariantDark, BrownOnBackgroundDark, BrownMushafPaperDark, BrownMushafBorderDark,
    ),
    ThemePalette.SOFT_ORANGE to PaletteTokens(
        OrangePrimaryLight, OrangeContainerLight, OrangeOnContainerLight, OrangeSecondaryLight,
        OrangeBackgroundLight, OrangeSurfaceVariantLight, OrangeOnBackgroundLight, OrangeMushafPaperLight, OrangeMushafBorderLight,
        OrangePrimaryDark, OrangeOnPrimaryDark, OrangeContainerDark, OrangeOnContainerDark, OrangeSecondaryDark,
        OrangeBackgroundDark, OrangeSurfaceVariantDark, OrangeOnBackgroundDark, OrangeMushafPaperDark, OrangeMushafBorderDark,
    ),
    ThemePalette.SEPIA to PaletteTokens(
        Color(0xFF6D4C2D), Color(0xFFE8D5B8), Color(0xFF2C1B0B), Color(0xFF856947),
        Color(0xFFF2E6CE), Color(0xFFE4D4B5), Color(0xFF2E2216), Color(0xFFF3E7D0), Color(0xFFA67B4E),
        Color(0xFFD7B287), Color(0xFF36210C), Color(0xFF4E341B), Color(0xFFEFDEC7), Color(0xFFC5AE8C),
        Color(0xFF18130D), Color(0xFF2A2218), Color(0xFFEFE3CE), Color(0xFF1E1810), Color(0xFFB98E60),
    ),
    ThemePalette.LAVENDER to PaletteTokens(
        Color(0xFF5E4B8B), Color(0xFFE6DFF5), Color(0xFF221640), Color(0xFF7B6B9B),
        Color(0xFFF7F5FB), Color(0xFFEAE5F3), Color(0xFF1E1A26), Color(0xFFFAF8FE), Color(0xFF9582C0),
        Color(0xFFC9BAEB), Color(0xFF2D1E52), Color(0xFF45336F), Color(0xFFEDE7FA), Color(0xFFC3B5DF),
        Color(0xFF12101A), Color(0xFF242030), Color(0xFFECE8F4), Color(0xFF181522), Color(0xFFAA99D2),
    ),
    ThemePalette.MIDNIGHT to PaletteTokens(
        Color(0xFF283A63), Color(0xFFD6E0F5), Color(0xFF0E1B3A), Color(0xFFD4A024),
        Color(0xFFF4F6FB), Color(0xFFE2E6F0), Color(0xFF141A29), Color(0xFFF8F9FD), Color(0xFF9E8349),
        Color(0xFFE2B43B), Color(0xFF181408), Color(0xFF222230), Color(0xFFF7E5B2), Color(0xFFD4A024),
        Color(0xFF121218), Color(0xFF1C1C26), Color(0xFFEDEDF2), Color(0xFF10131C), Color(0xFFD4A024),
    ),
    ThemePalette.PURE_OLED to PaletteTokens(
        Color(0xFF255B4B), Color(0xFFD2E5DB), Color(0xFF0E2B22), Color(0xFF526E65),
        Color(0xFFF8F9F8), Color(0xFFE7ECEA), Color(0xFF151918), Color(0xFFFFFFFF), Color(0xFF7B9E92),
        Color(0xFF7FD9B7), Color(0xFF082E20), Color(0xFF153D2F), Color(0xFFCDECE0), Color(0xFFD0B675),
        OledBackground, OledSurfaceVariant, Color(0xFFECEFEF), Color(0xFF050606), Color(0xFF6B9E8A),
    ),
    ThemePalette.LIGHT_CLASSIC to PaletteTokens(
        Color(0xFF1E6B52), Color(0xFFD1EAE0), Color(0xFF0B2F23), Color(0xFF4F665E),
        Color(0xFFFFFFFF), Color(0xFFF0F3F1), Color(0xFF161A18), Color(0xFFFFFFFF), Color(0xFF89A99C),
        Color(0xFF7FD1B2), Color(0xFF093627), Color(0xFF154E3A), Color(0xFFCFEFE2), Color(0xFF9CC0B3),
        Color(0xFF121614), Color(0xFF212824), Color(0xFFE7ECEA), Color(0xFF171D1A), Color(0xFF79B39D),
    ),
    ThemePalette.DARK_CLASSIC to PaletteTokens(
        Color(0xFF2F5E62), Color(0xFFD2E6E7), Color(0xFF0E2B2D), Color(0xFF5C6B73),
        Color(0xFFF5F7F8), Color(0xFFE5EAEC), Color(0xFF1A2023), Color(0xFFFAFBFB), Color(0xFF7D9BA0),
        Color(0xFF80CBC4), Color(0xFF093430), Color(0xFF194B47), Color(0xFFCDEEEB), Color(0xFFB0BEC5),
        Color(0xFF12181B), Color(0xFF222B30), Color(0xFFE5ECEF), Color(0xFF161D20), Color(0xFF6FA8A2),
    ),
)

val RafiqShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

data class ReadingVisuals(
    val arabicFontChoice: ArabicFontChoice = ArabicFontChoice.AMIRI_QURAN,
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
    val useDark = when {
        palette == ThemePalette.PURE_OLED && themeMode == ThemeMode.SYSTEM -> true
        themeMode == ThemeMode.SYSTEM -> systemDark
        themeMode == ThemeMode.LIGHT -> false
        themeMode == ThemeMode.DARK || themeMode == ThemeMode.OLED -> true
        else -> systemDark
    }

    val tokens = PaletteTokenMap[palette] ?: PaletteTokenMap.getValue(ThemePalette.SAGE_GREEN)
    val rawScheme = if (useDark) buildDark(tokens) else buildLight(tokens)

    val useOled = themeMode == ThemeMode.OLED || (palette == ThemePalette.PURE_OLED && useDark)
    val baseScheme = if (useOled) {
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

    val paperBase = if (useDark) tokens.paperDark else tokens.paperLight
    val borderBase = if (useDark) tokens.borderDark else tokens.borderLight
    val accentBase = if (useDark) tokens.secondaryDark else tokens.secondaryLight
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
        useOled -> Color(0xFF060707)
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
