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
 * Rich collection of 42 curated high-contrast themes (preserving all original keys for full backward compatibility).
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
    ),
    ROYAL_EMERALD(
        "royal_emerald", "Émeraude Royal", "Royal Emerald", "زمردي ملكي",
        "Vert profond à fort contraste & or vif", "Deep high-contrast emerald & bright gold", "أخضر عميق واضح التباين وذهب مشرق",
        0xFF0E4D3B, 0xFFD4AF37, 0xFF0B1C16,
        suggestedMode = ThemeMode.DARK
    ),
    CORDOBA_GOLD(
        "cordoba_gold", "Or de Cordoue", "Cordoba Gold", "ذهب قرطبة",
        "Obsidienne chaude & dorure lumineuse", "Warm obsidian & luminous antique gold", "أسود دافئ وتذهيب واضح ومشرق",
        0xFF1E1B16, 0xFFE2B84A, 0xFF110F0B,
        suggestedMode = ThemeMode.DARK
    ),
    AL_AQSA_STONE(
        "al_aqsa_stone", "Pierre d'Al-Aqsa", "Al-Aqsa Stone", "حجر الأقصى",
        "Calcaire clair & encre charcoal très lisible", "Crisp Jerusalem stone & bold charcoal ink", "حجر فاتح وخط داكن شديد الوضوح",
        0xFF5A4E3C, 0xFFB8923E, 0xFFFAF7F0,
        suggestedMode = ThemeMode.LIGHT
    ),
    FEZ_INDIGO(
        "fez_indigo", "Indigo de Fès", "Fez Indigo", "نيلي فاسي",
        "Bleu zellige intense & perle brillante", "Rich zellige indigo & bright pearl ink", "أزرق زليج عميق وحبر لؤلؤي واضح",
        0xFF1A325C, 0xFF6BB7F0, 0xFF0C1628,
        suggestedMode = ThemeMode.DARK
    ),
    DAMASCUS_ROSE(
        "damascus_rose", "Rose de Damas", "Damascus Rose", "ورد دمشقي",
        "Bordeaux doux & ivoire haute lisibilité", "Muted rosewood & crisp ivory contrast", "عنابي هادئ وتباين عاجي واضح",
        0xFF6E2E42, 0xFFC78697, 0xFFFBF5F7,
        suggestedMode = ThemeMode.LIGHT
    ),
    MECCA_MARBLE(
        "mecca_marble", "Marbre de La Mecque", "Makkah Marble", "رخام الحرم",
        "Blanc pur, noir d'encre & or discret", "Pure white marble, deep ink & subtle gold", "رخام أبيض نقي وخط أسود واضح",
        0xFF1A1A1A, 0xFFC59B27, 0xFFFFFFFF,
        suggestedMode = ThemeMode.LIGHT
    ),
    OBSIDIAN_TEAL(
        "obsidian_teal", "Obsidienne Sarcelle", "Obsidian Teal", "داكن فيروزي",
        "Noir d'encre El-Mohafez & turquoise apaisant", "El-Mohafez obsidian & calm teal accents", "حبر داكن ولمسات فيروزية هادئة",
        0xFF0E1113, 0xFF43C6B9, 0xFF0D0E10,
        suggestedMode = ThemeMode.DARK
    ),
    QAYRAWAN_AMBER(
        "qayrawan_amber", "Ambre de Kairouan", "Kairouan Amber", "عنبر القيروان",
        "Ambre cuivré & contraste nocturne élevé", "Warm amber brass & crisp night contrast", "نحاسي دافئ وتباين ليلي قوي",
        0xFF4A2E14, 0xFFE3A857, 0xFF18110A,
        suggestedMode = ThemeMode.DARK
    ),
    GRANADA_NIGHT(
        "granada_night", "Nuit de Grenade", "Granada Night", "ليل غرناطة",
        "Grenat profond, nuit d'Alhambra & or clair", "Deep Alhambra garnet & bright gilt", "عقيقي داكن وتذهيب مشرق",
        0xFF3E1823, 0xFFE6BE68, 0xFF170D11,
        suggestedMode = ThemeMode.DARK
    ),
    BAGHDAD_INK(
        "baghdad_ink", "Encre de Bagdad", "Baghdad Ink", "حبر بغداد",
        "Papier bibliothèque & encre caligraphique noire", "House of Wisdom paper & rich calligraphic ink", "ورق تراثي وحبر خط عربي واضح",
        0xFF2B241E, 0xFFA67C3D, 0xFFF7F2E8,
        suggestedMode = ThemeMode.LIGHT
    ),
    MADINAH_WHITE(
        "madinah_white", "Lumière de Médine", "Madinah Light", "نور المدينة",
        "Marbre nacré lumineux & vert émeraude net", "Luminous pearl marble & crisp emerald", "رخام لؤلؤي مشرق وأخضر ناصع",
        0xFF0E6B4F, 0xFF2D9B78, 0xFFFFFFFF,
        suggestedMode = ThemeMode.LIGHT
    ),
    ZANZIBAR_SPICE(
        "zanzibar_spice", "Épice de Zanzibar", "Zanzibar Spice", "قرنفل زنجبار",
        "Cannelle profonde, acajou & crème chaude", "Deep clove, mahogany & warm cream", "قرنفل دافئ وتباين كريمي واضح",
        0xFF5D2A1E, 0xFFD99559, 0xFFFAF3EC,
        suggestedMode = ThemeMode.LIGHT
    ),
    ISTANBUL_BOSPHORUS(
        "istanbul_bosphorus", "Bleu Bosphore", "Bosphorus Blue", "أزرق البوسفور",
        "Bleu turquoise Iznik & contraste limpide", "Iznik turquoise blue & crisp contrast", "فيروزي إزنيق وتباين صافٍ",
        0xFF0E4B63, 0xFF5BC3E0, 0xFF0B1C24,
        suggestedMode = ThemeMode.DARK
    ),
    SHIRAZ_GARDEN(
        "shiraz_garden", "Jardin de Chiraz", "Shiraz Garden", "بستان شيراز",
        "Vert cyprès reposant & fleurs de jasmin", "Restful cypress green & jasmine ivory", "أخضر سروي مريح وعاجي مشرق",
        0xFF25563E, 0xFF8CC4A1, 0xFFF4F9F5,
        suggestedMode = ThemeMode.LIGHT
    ),
    ATLAS_SLATE(
        "atlas_slate", "Ardoise de l'Atlas", "Atlas Slate", "أردواز الأطلس",
        "Gris minéral sobre & argent très lisible", "Sober mineral slate & crisp silver ink", "رمادي صخري رصين وحبر فضي واضح",
        0xFF2F3A44, 0xFF9EB4C7, 0xFF14191E,
        suggestedMode = ThemeMode.DARK
    ),
    YEMEN_COFFEE(
        "yemen_coffee", "Moka du Yémen", "Yemen Mocha", "قهوة اليمن",
        "Brun torréfié profond & parchemin doré", "Deep roasted mocha & golden parchment", "بني داكن وورق ذهبي دافئ",
        0xFF3E2618, 0xFFD7A56B, 0xFF18110C,
        suggestedMode = ThemeMode.DARK
    ),
    SAMARKAND_AZURE(
        "samarkand_azure", "Azur de Samarcande", "Samarkand Azure", "أزرق سمرقند",
        "Bleu coupole profond & dorure contrastée", "Deep dome azure & crisp gilt contrast", "أزرق قبة وتذهيب واضح التباين",
        0xFF14426D, 0xFF69C5E8, 0xFF0B1826,
        suggestedMode = ThemeMode.DARK
    ),
    ALEPPO_CEDAR(
        "aleppo_cedar", "Cèdre d'Alep", "Aleppo Cedar", "أرز حلب",
        "Vert antique reposant & papier chaud clair", "Aged cedar green & crisp warm paper", "أخضر عتيق وورق دافئ واضح",
        0xFF375942, 0xFF9E8852, 0xFFF7F5ED,
        suggestedMode = ThemeMode.LIGHT
    ),
    TIMBUKTU_OCHRE(
        "timbuktu_ochre", "Ocre de Tombouctou", "Timbuktu Ochre", "مغرة تمبكتو",
        "Terre ocre nocturne & lueur manuscrite", "Night earthen ochre & bright manuscript glow", "مغرة ترابية ليلية وتباين مشرق",
        0xFF5C3A21, 0xFFE6B067, 0xFF1A120C,
        suggestedMode = ThemeMode.DARK
    ),
    MUSCAT_PEARL(
        "muscat_pearl", "Perle de Mascate", "Muscat Pearl", "لؤلؤة مسقط",
        "Nacre claire, sarcelle marine & encre nette", "Bright sea pearl, teal & bold ink", "لؤلؤي بحري وخط داكن صافٍ",
        0xFF1C5F6E, 0xFF64A6B4, 0xFFF7FBFB,
        suggestedMode = ThemeMode.LIGHT
    ),
    CAIRO_SUNSET(
        "cairo_sunset", "Soir du Caire", "Cairo Dusk", "غسق القاهرة",
        "Cuivre crépusculaire & nuit lisible", "Twilight copper & crisp night contrast", "نحاسي مسائي وتباين ليلي مريح",
        0xFF4A2524, 0xFFDF946E, 0xFF191010,
        suggestedMode = ThemeMode.DARK
    ),
    RIYADH_SAND(
        "riyadh_sand", "Dune de Riyad", "Riyadh Dune", "كثبان الرياض",
        "Sable lumineux, bordures nettes & encre sombre", "Bright dune sand, crisp borders & dark ink", "رملي مشرق وحدود واضحة للقراءة",
        0xFF7D5D33, 0xFFC89B54, 0xFFFCF7EE,
        suggestedMode = ThemeMode.LIGHT
    ),
    QUDS_GOLD(
        "quds_gold", "Or d'Al-Quds", "Al-Quds Gold", "ذهب القدس",
        "Dôme doré rayonnant & pierre nocturne nette", "Radiant golden dome & crisp night stone", "قبة ذهبية مضيئة وتباين ليلي صافٍ",
        0xFF5A4315, 0xFFEBC554, 0xFF15120A,
        suggestedMode = ThemeMode.DARK
    ),
    NILE_EMERALD(
        "nile_emerald", "Émeraude du Nil", "Nile Emerald", "زمرد النيل",
        "Vert profond du Nil & ivoire très lisible", "Deep Nile emerald & crisp readable ivory", "أخضر نيلي عميق وعاجي واضح",
        0xFF105B4B, 0xFF3FA88C, 0xFFF3FAF7,
        suggestedMode = ThemeMode.LIGHT
    ),
    ALGIERS_WHITE(
        "algiers_white", "Blanc d'Alger", "Algiers White", "بياض الجزائر",
        "Chaux blanche pure & bleu Casbah contrasté", "Pure Casbah white & crisp Mediterranean blue", "أبيض ناصع وأزرق متوسطي متباين",
        0xFF164D73, 0xFF3A82B5, 0xFFFFFFFF,
        suggestedMode = ThemeMode.LIGHT
    ),
    TUNIS_JASMIN(
        "tunis_jasmin", "Jasmin de Tunis", "Tunis Jasmine", "ياسمين تونس",
        "Jasmin nacré & vert médina apaisant", "Pearlescent jasmine & calm medina green", "ياسمين لؤلؤي وأخضر مدينة هادئ",
        0xFF285F52, 0xFF9C8949, 0xFFFBF9F2,
        suggestedMode = ThemeMode.LIGHT
    ),
    DOHA_PEARL(
        "doha_pearl", "Nacre de Doha", "Doha Pearl", "دانة الدوحة",
        "Greige nocturne élégant & perle nacrée", "Refined desert dusk & luminous pearl ink", "ليلي رصين ولؤلؤي مشرق واضح",
        0xFF3B2433, 0xFFE0B8C9, 0xFF161015,
        suggestedMode = ThemeMode.DARK
    ),
    NOOR_NEBULA(
        "noor_nebula", "Nébuleuse Noor", "Noor Dusk", "شفق النور",
        "Bleu nuit velours & lueur stellaire dorée", "Velvet night indigo & golden starlight", "نيلي مخملي وتوهج نجمي ذهبي",
        0xFF1B2447, 0xFFEAC25A, 0xFF0E1220,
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
            ROYAL_EMERALD -> "Esmeralda Real"
            CORDOBA_GOLD -> "Oro de Córdoba"
            AL_AQSA_STONE -> "Piedra de Al-Aqsa"
            FEZ_INDIGO -> "Índigo de Fez"
            DAMASCUS_ROSE -> "Rosa de Damasco"
            MECCA_MARBLE -> "Mármol de La Meca"
            OBSIDIAN_TEAL -> "Obsidiana Turquesa"
            QAYRAWAN_AMBER -> "Ámbar de Kairuán"
            GRANADA_NIGHT -> "Noche de Granada"
            BAGHDAD_INK -> "Tinta de Bagdad"
            MADINAH_WHITE -> "Luz de Medina"
            ZANZIBAR_SPICE -> "Especia de Zanzíbar"
            ISTANBUL_BOSPHORUS -> "Azul del Bósforo"
            SHIRAZ_GARDEN -> "Jardín de Shiraz"
            ATLAS_SLATE -> "Pizarra del Atlas"
            YEMEN_COFFEE -> "Moka de Yemen"
            SAMARKAND_AZURE -> "Azul de Samarcanda"
            ALEPPO_CEDAR -> "Cedro de Alepo"
            TIMBUKTU_OCHRE -> "Ocre de Tombuctú"
            MUSCAT_PEARL -> "Perla de Mascate"
            CAIRO_SUNSET -> "Atardecer de El Cairo"
            RIYADH_SAND -> "Duna de Riad"
            QUDS_GOLD -> "Oro de Al-Quds"
            NILE_EMERALD -> "Esmeralda del Nilo"
            ALGIERS_WHITE -> "Blanco de Argel"
            TUNIS_JASMIN -> "Jazmín de Túnez"
            DOHA_PEARL -> "Nácar de Doha"
            NOOR_NEBULA -> "Crepúsculo Noor"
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
            ROYAL_EMERALD -> "Esmeralda profundo y oro brillante"
            CORDOBA_GOLD -> "Obsidiana cálida y oro luminoso"
            AL_AQSA_STONE -> "Piedra clara y tinta oscura nítida"
            FEZ_INDIGO -> "Índigo intenso y contraste perlado"
            DAMASCUS_ROSE -> "Burdeos suave y contraste marfil"
            MECCA_MARBLE -> "Blanco puro, tinta negra y oro sutil"
            OBSIDIAN_TEAL -> "Obsidiana El-Mohafez y turquesa sereno"
            QAYRAWAN_AMBER -> "Ámbar cálido y lectura nocturna nítida"
            GRANADA_NIGHT -> "Granate profundo y dorado brillante"
            BAGHDAD_INK -> "Papel clásico y tinta caligráfica"
            MADINAH_WHITE -> "Mármol luminoso y verde esmeralda"
            ZANZIBAR_SPICE -> "Clavo cálido y contraste crema"
            ISTANBUL_BOSPHORUS -> "Turquesa Iznik y contraste nítido"
            SHIRAZ_GARDEN -> "Verde ciprés sereno y jazmín"
            ATLAS_SLATE -> "Pizarra mineral y plata legible"
            YEMEN_COFFEE -> "Moka profundo y pergamino dorado"
            SAMARKAND_AZURE -> "Azul cúpula profundo y dorado nítido"
            ALEPPO_CEDAR -> "Verde cedro antiguo y papel cálido"
            TIMBUKTU_OCHRE -> "Ocre nocturno y brillo manuscrito"
            MUSCAT_PEARL -> "Perla marina, verde azulado y tinta nítida"
            CAIRO_SUNSET -> "Cobre crepuscular y lectura nocturna clara"
            RIYADH_SAND -> "Arena luminosa y bordes bien definidos"
            QUDS_GOLD -> "Cúpula dorada y piedra nocturna nítida"
            NILE_EMERALD -> "Verde del Nilo profundo y marfil legible"
            ALGIERS_WHITE -> "Blanco puro y azul mediterráneo contrastado"
            TUNIS_JASMIN -> "Jazmín nacarado y verde medina sereno"
            DOHA_PEARL -> "Ocaso refinado y contraste perlado"
            NOOR_NEBULA -> "Índigo aterciopelado y luz dorada"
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
    onSurfaceVariant = t.onSurfaceLight.copy(alpha = 0.89f),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = lerpColor(t.bgLight, t.surfaceVarLight, 0.35f),
    surfaceContainer = lerpColor(t.bgLight, t.surfaceVarLight, 0.65f),
    surfaceContainerHigh = t.surfaceVarLight,
    surfaceContainerHighest = lerpColor(t.surfaceVarLight, t.primaryLight, 0.10f),
    outline = t.onSurfaceLight.copy(alpha = 0.62f),
    outlineVariant = t.onSurfaceLight.copy(alpha = 0.28f),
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
    onSurfaceVariant = t.onSurfaceDark.copy(alpha = 0.90f),
    surfaceContainerLowest = lerpColor(Color.Black, t.bgDark, 0.6f),
    surfaceContainerLow = lerpColor(t.bgDark, t.surfaceVarDark, 0.45f),
    surfaceContainer = lerpColor(t.bgDark, t.surfaceVarDark, 0.72f),
    surfaceContainerHigh = t.surfaceVarDark,
    surfaceContainerHighest = lerpColor(t.surfaceVarDark, Color.White, 0.12f),
    outline = t.onSurfaceDark.copy(alpha = 0.60f),
    outlineVariant = t.onSurfaceDark.copy(alpha = 0.26f),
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
    ThemePalette.ROYAL_EMERALD to PaletteTokens(
        Color(0xFF0E5A44), Color(0xFFCDEEE1), Color(0xFF062C21), Color(0xFF9F7A1F),
        Color(0xFFF4F8F6), Color(0xFFE0ECE7), Color(0xFF10201B), Color(0xFFF7FBF9), Color(0xFF1F7A5E),
        Color(0xFF5FD4AB), Color(0xFF04261B), Color(0xFF133E30), Color(0xFFDDF9EE), Color(0xFFE3BE54),
        Color(0xFF091410), Color(0xFF142720), Color(0xFFF2F7F4), Color(0xFF0B1C16), Color(0xFFD4AF37),
    ),
    ThemePalette.CORDOBA_GOLD to PaletteTokens(
        Color(0xFF6E4E12), Color(0xFFF5E6C4), Color(0xFF2E1F04), Color(0xFF8B691E),
        Color(0xFFFAF6EE), Color(0xFFEDE4D2), Color(0xFF1F1910), Color(0xFFFBF8F1), Color(0xFFA88332),
        Color(0xFFE8C15A), Color(0xFF241A04), Color(0xFF3A2E14), Color(0xFFFAEEC8), Color(0xFFD9AE3F),
        Color(0xFF0D0B08), Color(0xFF1E1A12), Color(0xFFF6F1E6), Color(0xFF110F0B), Color(0xFFE2B84A),
    ),
    ThemePalette.AL_AQSA_STONE to PaletteTokens(
        Color(0xFF4A3F2E), Color(0xFFECE5D8), Color(0xFF1E1912), Color(0xFF8A6922),
        Color(0xFFFAF7F0), Color(0xFFECE6D9), Color(0xFF19150E), Color(0xFFFCF9F3), Color(0xFF8A7B64),
        Color(0xFFDCC38E), Color(0xFF261D0D), Color(0xFF3D3426), Color(0xFFF4ECDA), Color(0xFFD4AF37),
        Color(0xFF14120E), Color(0xFF24201A), Color(0xFFF4F0E8), Color(0xFF181510), Color(0xFFC5A355),
    ),
    ThemePalette.FEZ_INDIGO to PaletteTokens(
        Color(0xFF1A3C6E), Color(0xFFD4E4FA), Color(0xFF091B36), Color(0xFF2B6F9C),
        Color(0xFFF3F6FB), Color(0xFFE0E8F3), Color(0xFF101B2B), Color(0xFFF8FAFE), Color(0xFF4E78AD),
        Color(0xFF7EC2F5), Color(0xFF07213B), Color(0xFF18365C), Color(0xFFDCEEFF), Color(0xFFE0BA58),
        Color(0xFF09101D), Color(0xFF152238), Color(0xFFF0F5FC), Color(0xFF0C1628), Color(0xFF6BB7F0),
    ),
    ThemePalette.DAMASCUS_ROSE to PaletteTokens(
        Color(0xFF732B42), Color(0xFFF5DADF), Color(0xFF330C18), Color(0xFF8F5464),
        Color(0xFFFBF5F7), Color(0xFFEEE1E5), Color(0xFF221217), Color(0xFFFDF9FA), Color(0xFFA66677),
        Color(0xFFEAA6B8), Color(0xFF380D1B), Color(0xFF4F2130), Color(0xFFFCE4EA), Color(0xFFD8B06A),
        Color(0xFF160E11), Color(0xFF26181D), Color(0xFFF6EDF0), Color(0xFF1B1115), Color(0xFFC78697),
    ),
    ThemePalette.MECCA_MARBLE to PaletteTokens(
        Color(0xFF1A1A1A), Color(0xFFECECEC), Color(0xFF0A0A0A), Color(0xFF8F6C14),
        Color(0xFFFFFFFF), Color(0xFFF1F1EF), Color(0xFF111111), Color(0xFFFFFFFF), Color(0xFF757575),
        Color(0xFFE6C25A), Color(0xFF1C1400), Color(0xFF2E2A1E), Color(0xFFFAF1D2), Color(0xFFD4AF37),
        Color(0xFF0F0F0F), Color(0xFF1F1F1F), Color(0xFFF5F5F5), Color(0xFF121212), Color(0xFFC59B27),
    ),
    ThemePalette.OBSIDIAN_TEAL to PaletteTokens(
        Color(0xFF126B63), Color(0xFFCCEBE8), Color(0xFF042D29), Color(0xFF8C6E26),
        Color(0xFFF3F8F8), Color(0xFFE0ECEB), Color(0xFF0E1B1A), Color(0xFFF7FBFB), Color(0xFF3D8F87),
        Color(0xFF4FD6C9), Color(0xFF022623), Color(0xFF113834), Color(0xFFD2FAF6), Color(0xFFE0B454),
        Color(0xFF0A0C0E), Color(0xFF171C20), Color(0xFFF3EFE4), Color(0xFF0D0E10), Color(0xFF43C6B9),
    ),
    ThemePalette.QAYRAWAN_AMBER to PaletteTokens(
        Color(0xFF7A4512), Color(0xFFF6DFC2), Color(0xFF331B04), Color(0xFF9C6423),
        Color(0xFFFBF6EE), Color(0xFFEDE1D0), Color(0xFF24170B), Color(0xFFFDF9F3), Color(0xFFB37939),
        Color(0xFFF0B762), Color(0xFF2B1702), Color(0xFF452C12), Color(0xFFFCE8C9), Color(0xFFE3A857),
        Color(0xFF120C07), Color(0xFF23180E), Color(0xFFF6EDE2), Color(0xFF18110A), Color(0xFFE3A857),
    ),
    ThemePalette.GRANADA_NIGHT to PaletteTokens(
        Color(0xFF6B2237), Color(0xFFF5D8E0), Color(0xFF2E0814), Color(0xFF9E7423),
        Color(0xFFFBF5F6), Color(0xFFEDE0E4), Color(0xFF211116), Color(0xFFFDF9FA), Color(0xFFA05B6F),
        Color(0xFFF0A8BC), Color(0xFF380918), Color(0xFF4D1E2E), Color(0xFFFCE4EB), Color(0xFFE6BE68),
        Color(0xFF120A0D), Color(0xFF24151B), Color(0xFFF6ECEF), Color(0xFF170D11), Color(0xFFE6BE68),
    ),
    ThemePalette.BAGHDAD_INK to PaletteTokens(
        Color(0xFF2B241E), Color(0xFFEBE2D3), Color(0xFF14100C), Color(0xFF8C632B),
        Color(0xFFF7F2E8), Color(0xFFEAE1D1), Color(0xFF1A140F), Color(0xFFFAF5EA), Color(0xFF8E7A60),
        Color(0xFFDEC18A), Color(0xFF261C0A), Color(0xFF3B3022), Color(0xFFF7ECD6), Color(0xFFCFA764),
        Color(0xFF120F0B), Color(0xFF221C16), Color(0xFFF2ECE2), Color(0xFF17130E), Color(0xFFCFA764),
    ),
    ThemePalette.MADINAH_WHITE to PaletteTokens(
        Color(0xFF0E6B4F), Color(0xFFCAEEE1), Color(0xFF032D20), Color(0xFF2D9B78),
        Color(0xFFFFFFFF), Color(0xFFEFF5F2), Color(0xFF101916), Color(0xFFFFFFFF), Color(0xFF4D947E),
        Color(0xFF6FE0B8), Color(0xFF032C1F), Color(0xFF104031), Color(0xFFD5FAEC), Color(0xFFD7B65D),
        Color(0xFF0B1210), Color(0xFF16221E), Color(0xFFF0F6F3), Color(0xFF0E1714), Color(0xFF6FE0B8),
    ),
    ThemePalette.ZANZIBAR_SPICE to PaletteTokens(
        Color(0xFF6E3122), Color(0xFFF6DFD5), Color(0xFF331108), Color(0xFFA0642A),
        Color(0xFFFAF3EC), Color(0xFFEEE0D3), Color(0xFF241510), Color(0xFFFDF8F2), Color(0xFFB37256),
        Color(0xFFEBAA85), Color(0xFF381408), Color(0xFF4E261A), Color(0xFFFBE6DA), Color(0xFFE0AA6B),
        Color(0xFF140C09), Color(0xFF261813), Color(0xFFF5ECE6), Color(0xFF1A100C), Color(0xFFD99559),
    ),
    ThemePalette.ISTANBUL_BOSPHORUS to PaletteTokens(
        Color(0xFF0E536E), Color(0xFFCCEBF7), Color(0xFF042636), Color(0xFF2585A6),
        Color(0xFFF3F9FC), Color(0xFFDFECF2), Color(0xFF0E1D24), Color(0xFFF8FCFE), Color(0xFF3D89A8),
        Color(0xFF6FD0F0), Color(0xFF042A3A), Color(0xFF113E52), Color(0xFFD8F3FD), Color(0xFFE4BC5C),
        Color(0xFF081217), Color(0xFF13242E), Color(0xFFEFF7FA), Color(0xFF0B1C24), Color(0xFF5BC3E0),
    ),
    ThemePalette.SHIRAZ_GARDEN to PaletteTokens(
        Color(0xFF25563E), Color(0xFFD2EBD9), Color(0xFF0C2B1B), Color(0xFF588A6B),
        Color(0xFFF4F9F5), Color(0xFFE2ECE4), Color(0xFF132018), Color(0xFFF9FCF9), Color(0xFF6B9C7C),
        Color(0xFF8BD4A6), Color(0xFF0A2E1A), Color(0xFF1B402A), Color(0xFFD9F6E3), Color(0xFFD7BC71),
        Color(0xFF0D1410), Color(0xFF1A261E), Color(0xFFEDF5EF), Color(0xFF111A14), Color(0xFF8CC4A1),
    ),
    ThemePalette.ATLAS_SLATE to PaletteTokens(
        Color(0xFF2F404F), Color(0xFFD8E1E8), Color(0xFF111B24), Color(0xFF5A7185),
        Color(0xFFF4F6F8), Color(0xFFE3E8EC), Color(0xFF151C22), Color(0xFFFAFBFD), Color(0xFF6D8294),
        Color(0xFFA9C3DA), Color(0xFF12212E), Color(0xFF263440), Color(0xFFE2EDF7), Color(0xFFC6D6E3),
        Color(0xFF0F1317), Color(0xFF1D242B), Color(0xFFECEFF2), Color(0xFF14191E), Color(0xFF9EB4C7),
    ),
    ThemePalette.YEMEN_COFFEE to PaletteTokens(
        Color(0xFF4D2E1D), Color(0xFFF0DFD1), Color(0xFF241309), Color(0xFF8A5D36),
        Color(0xFFFAF5EF), Color(0xFFECE2D6), Color(0xFF22160F), Color(0xFFFDF9F4), Color(0xFF9B704F),
        Color(0xFFE5BA85), Color(0xFF331B07), Color(0xFF4A311E), Color(0xFFFAE9D2), Color(0xFFD7A56B),
        Color(0xFF120D09), Color(0xFF241A13), Color(0xFFF4EDE6), Color(0xFF18110C), Color(0xFFD7A56B),
    ),
    ThemePalette.SAMARKAND_AZURE to PaletteTokens(
        Color(0xFF14426D), Color(0xFFCDE3F7), Color(0xFF061E36), Color(0xFF2882A8),
        Color(0xFFF2F7FC), Color(0xFFDEEAF5), Color(0xFF0F1B26), Color(0xFFF7FAFE), Color(0xFF4981B0),
        Color(0xFF72CBF0), Color(0xFF042538), Color(0xFF123656), Color(0xFFD9F1FC), Color(0xFFE4BC5C),
        Color(0xFF08111A), Color(0xFF132232), Color(0xFFEEF5FB), Color(0xFF0B1826), Color(0xFF69C5E8),
    ),
    ThemePalette.ALEPPO_CEDAR to PaletteTokens(
        Color(0xFF375942), Color(0xFFD8E8DC), Color(0xFF122719), Color(0xFF8A7542),
        Color(0xFFF7F5ED), Color(0xFFE7E5D8), Color(0xFF1B201A), Color(0xFFFAF8F2), Color(0xFF7D8E79),
        Color(0xFF9ED0AE), Color(0xFF0F2B19), Color(0xFF223D2B), Color(0xFFDFF4E5), Color(0xFFD1B77B),
        Color(0xFF101511), Color(0xFF1E2720), Color(0xFFEDF2ED), Color(0xFF151C16), Color(0xFF9E8852),
    ),
    ThemePalette.TIMBUKTU_OCHRE to PaletteTokens(
        Color(0xFF6E4322), Color(0xFFF6E1CC), Color(0xFF2F1A08), Color(0xFF9E682B),
        Color(0xFFFAF4EC), Color(0xFFECE1D3), Color(0xFF24170D), Color(0xFFFDF8F1), Color(0xFFB37E4B),
        Color(0xFFF0B86B), Color(0xFF301A04), Color(0xFF472C16), Color(0xFFFBE9CF), Color(0xFFE6B067),
        Color(0xFF130D08), Color(0xFF241911), Color(0xFFF6EDE3), Color(0xFF1A120C), Color(0xFFE6B067),
    ),
    ThemePalette.MUSCAT_PEARL to PaletteTokens(
        Color(0xFF1C5F6E), Color(0xFFCDE9EE), Color(0xFF072B33), Color(0xFF568D9A),
        Color(0xFFF7FBFB), Color(0xFFE3EEF0), Color(0xFF101E22), Color(0xFFFBFEFE), Color(0xFF5A8D99),
        Color(0xFF78C7D6), Color(0xFF042930), Color(0xFF143C45), Color(0xFFD7F3F8), Color(0xFFDAB66A),
        Color(0xFF0A1316), Color(0xFF152529), Color(0xFFEDF5F7), Color(0xFF0E1B1F), Color(0xFF64A6B4),
    ),
    ThemePalette.CAIRO_SUNSET to PaletteTokens(
        Color(0xFF6B312E), Color(0xFFF5DCD9), Color(0xFF30100E), Color(0xFFA66041),
        Color(0xFFFAF4F3), Color(0xFFECE1DF), Color(0xFF231413), Color(0xFFFDF8F7), Color(0xFFB0726B),
        Color(0xFFEB9F86), Color(0xFF36120A), Color(0xFF4A2524), Color(0xFFFCE5DE), Color(0xFFE2AE6A),
        Color(0xFF130C0C), Color(0xFF251818), Color(0xFFF5ECEB), Color(0xFF191010), Color(0xFFDF946E),
    ),
    ThemePalette.RIYADH_SAND to PaletteTokens(
        Color(0xFF7D5D33), Color(0xFFF5E6CD), Color(0xFF33230C), Color(0xFF9F7A44),
        Color(0xFFFCF7EE), Color(0xFFEDE4D2), Color(0xFF221B11), Color(0xFFFDF9F2), Color(0xFF9E8255),
        Color(0xFFE3BE7B), Color(0xFF302006), Color(0xFF4A371A), Color(0xFFFAECCF), Color(0xFFCFA35E),
        Color(0xFF12100B), Color(0xFF262016), Color(0xFFF2ECE1), Color(0xFF1B160F), Color(0xFFC89B54),
    ),
    ThemePalette.QUDS_GOLD to PaletteTokens(
        Color(0xFF6B5016), Color(0xFFF7EAC8), Color(0xFF2C1E04), Color(0xFF9C761E),
        Color(0xFFFAF6EB), Color(0xFFEDE3CA), Color(0xFF1C170D), Color(0xFFFCF9F0), Color(0xFFAD872F),
        Color(0xFFEBC554), Color(0xFF261C03), Color(0xFF403110), Color(0xFFFCEFC8), Color(0xFFE0B84B),
        Color(0xFF110E08), Color(0xFF211B10), Color(0xFFF5EFE0), Color(0xFF16130B), Color(0xFFEBC554),
    ),
    ThemePalette.NILE_EMERALD to PaletteTokens(
        Color(0xFF105B4B), Color(0xFFCCECE3), Color(0xFF042B22), Color(0xFF348470),
        Color(0xFFF3FAF7), Color(0xFFDFEDE8), Color(0xFF0E1D19), Color(0xFFF7FCFA), Color(0xFF3FA88C),
        Color(0xFF63D9BA), Color(0xFF03281F), Color(0xFF114034), Color(0xFFD5F9EE), Color(0xFFD5B762),
        Color(0xFF091310), Color(0xFF152520), Color(0xFFEEF6F3), Color(0xFF0D1915), Color(0xFF63D9BA),
    ),
    ThemePalette.ALGIERS_WHITE to PaletteTokens(
        Color(0xFF164D73), Color(0xFFD3E7F7), Color(0xFF062136), Color(0xFF3574A1),
        Color(0xFFFFFFFF), Color(0xFFECF2F7), Color(0xFF0F1922), Color(0xFFFFFFFF), Color(0xFF5D8BB0),
        Color(0xFF7DC0EE), Color(0xFF05243A), Color(0xFF143B59), Color(0xFFD8EEFC), Color(0xFFB5D8F0),
        Color(0xFF0B1218), Color(0xFF17232E), Color(0xFFEDF3F8), Color(0xFF0F1820), Color(0xFF7DC0EE),
    ),
    ThemePalette.TUNIS_JASMIN to PaletteTokens(
        Color(0xFF285F52), Color(0xFFD5EAE3), Color(0xFF0B2922), Color(0xFF8C793B),
        Color(0xFFFBF9F2), Color(0xFFECE9DD), Color(0xFF161D19), Color(0xFFFDFCF7), Color(0xFF748D82),
        Color(0xFF8BD4BE), Color(0xFF092A21), Color(0xFF194237), Color(0xFFD9F5EC), Color(0xFFDFC87D),
        Color(0xFF0E1412), Color(0xFF1C2622), Color(0xFFF0F3EE), Color(0xFF131B18), Color(0xFF8BD4BE),
    ),
    ThemePalette.DOHA_PEARL to PaletteTokens(
        Color(0xFF5E334D), Color(0xFFF2DCE9), Color(0xFF2B0E20), Color(0xFF8A5976),
        Color(0xFFFAF5F8), Color(0xFFECE1E8), Color(0xFF20131B), Color(0xFFFCF9FB), Color(0xFF9E6E8B),
        Color(0xFFE0B8C9), Color(0xFF2E1220), Color(0xFF472538), Color(0xFFFCE6F0), Color(0xFFDCC38E),
        Color(0xFF120C10), Color(0xFF22171E), Color(0xFFF4ECF1), Color(0xFF181016), Color(0xFFE0B8C9),
    ),
    ThemePalette.NOOR_NEBULA to PaletteTokens(
        Color(0xFF233063), Color(0xFFD7DFF8), Color(0xFF0B1333), Color(0xFF916E22),
        Color(0xFFF4F6FC), Color(0xFFE2E6F2), Color(0xFF121626), Color(0xFFF8F9FD), Color(0xFF5C6C9E),
        Color(0xFF97B2F7), Color(0xFF0B173A), Color(0xFF1F2B57), Color(0xFFE0E9FF), Color(0xFFEAC25A),
        Color(0xFF0B0E1A), Color(0xFF161C30), Color(0xFFEDF0FA), Color(0xFF0E1220), Color(0xFFEAC25A),
    ),
)

val RafiqShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(10.dp),
    extraLarge = RoundedCornerShape(12.dp),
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
