package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val NunitoFontFamily = FontFamily(
    Font(R.font.nunito, FontWeight.Normal),
    Font(R.font.nunito, FontWeight.Medium),
    Font(R.font.nunito, FontWeight.SemiBold),
    Font(R.font.nunito, FontWeight.Bold),
)

val PlusJakartaSansFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
)

val ReadexProFontFamily = FontFamily(
    Font(R.font.readex_pro, FontWeight.Normal),
    Font(R.font.readex_pro, FontWeight.Medium),
    Font(R.font.readex_pro, FontWeight.SemiBold),
    Font(R.font.readex_pro, FontWeight.Bold),
)

val NotoSansArabicFamily = FontFamily(
    Font(R.font.noto_sans_arabic, FontWeight.Normal),
    Font(R.font.noto_sans_arabic, FontWeight.Medium),
    Font(R.font.noto_sans_arabic, FontWeight.SemiBold),
    Font(R.font.noto_sans_arabic, FontWeight.Bold),
)

val AmiriQuranFamily = FontFamily(
    Font(R.font.amiri_quran, FontWeight.Normal),
)

val AmiriFontFamily = FontFamily(
    Font(R.font.amiri, FontWeight.Normal),
    Font(R.font.amiri, FontWeight.Bold),
)

val NotoNaskhArabicFamily = FontFamily(
    Font(R.font.noto_naskh_arabic, FontWeight.Normal),
    Font(R.font.noto_naskh_arabic, FontWeight.Medium),
    Font(R.font.noto_naskh_arabic, FontWeight.Bold),
)

val ScheherazadeNewFamily = FontFamily(
    Font(R.font.scheherazade_new, FontWeight.Normal),
    Font(R.font.scheherazade_new, FontWeight.Bold),
)

val HarmattanFontFamily = FontFamily(
    Font(R.font.harmattan, FontWeight.Normal),
    Font(R.font.harmattan, FontWeight.Bold),
)

val LateefFontFamily = FontFamily(
    Font(R.font.lateef, FontWeight.Normal),
    Font(R.font.lateef, FontWeight.Bold),
)

val MirzaFontFamily = FontFamily(
    Font(R.font.mirza, FontWeight.Normal),
    Font(R.font.mirza, FontWeight.Bold),
)

val KatibehFontFamily = FontFamily(
    Font(R.font.katibeh, FontWeight.Normal),
)

val ArefRuqaaFontFamily = FontFamily(
    Font(R.font.aref_ruqaa, FontWeight.Normal),
    Font(R.font.aref_ruqaa, FontWeight.Bold),
)

val ReemKufiFontFamily = FontFamily(
    Font(R.font.reem_kufi, FontWeight.Normal),
    Font(R.font.reem_kufi, FontWeight.Bold),
)

/**
 * Curated authentic Arabic & Quranic bundled fonts (10 local TTF scripts via Google Fonts / font-util).
 * Note: Clearly distinguishes authentic Uthmani Mushaf typography (Amiri Quran) from traditional Maghrebi-inspired
 * Naskh scripts (Harmattan, Lateef) and decorative/calligraphic styles (Katibeh, Aref Ruqaa, Reem Kufi).
 */
enum class ArabicFontChoice(
    val key: String,
    val label: String,
    val labelAr: String,
    val labelFr: String,
    val labelEn: String,
    val styleTagFr: String,
    val styleTagEn: String,
    val styleTagAr: String,
    val isQuranRecommended: Boolean = true,
) {
    READEX_PRO(
        "readex_pro", "Readex Pro (Modern Rounded)",
        "ريدكس برو (عصري وناعم)", "Readex Pro (Moderne arrondi)", "Readex Pro (Modern rounded)",
        "Moderne & doux", "Modern & rounded", "عصري ومريح", true
    ),
    NOTO_SANS_ARABIC(
        "noto_sans_arabic", "Noto Sans Arabic (Clean)",
        "نوتو سانس (حديث وواضح)", "Noto Sans Arabic (Épuré)", "Noto Sans Arabic (Clean)",
        "Épuré & net", "Clean & crisp", "بسيط وواضح", true
    ),
    AMIRI_QURAN(
        "amiri_quran", "Amiri Quran (Uthmani)",
        "أميري قرآن (عثماني أصيل)", "Amiri Quran (Mushaf authentique)", "Amiri Quran (Authentic Mushaf)",
        "Recommandée Coran", "Quran recommended", "موصى به للمصحف", true
    ),
    AMIRI(
        "amiri", "Amiri (Mushaf)",
        "أميري (نسخ كلاسيكي)", "Amiri (Naskh classique)", "Amiri (Classic Naskh)",
        "Recommandée Coran", "Quran recommended", "موصى به للمصحف", true
    ),
    HARMATTAN(
        "harmattan", "Harmattan (Maghrebi-style)",
        "هرمتان (بطابع مغربي وشمال إفريقي)", "Harmattan (Inspiration maghrébine)", "Harmattan (Maghrebi-inspired)",
        "Style maghrébin clair", "Clear Maghrebi style", "طابع مغربي واضح", true
    ),
    LATEEF(
        "lateef", "Lateef (Soft Maghrebi)",
        "لطيف (خط سلس وواضح)", "Lateef (Calligraphie fluide)", "Lateef (Fluid calligraphy)",
        "Lecture longue", "Long reading", "قراءة مريحة", true
    ),
    SCHEHERAZADE(
        "scheherazade", "Scheherazade New",
        "شهرزاد (تشكيل دقيق)", "Scheherazade New (Voyelles nettes)", "Scheherazade New (Clear harakat)",
        "Voyelles précises", "Crisp diacritics", "تشكيل واضح", true
    ),
    NOTO_NASKH(
        "noto_naskh", "Noto Naskh Arabic",
        "نوتو نسخ (معاصر)", "Noto Naskh Arabic (Moderne)", "Noto Naskh Arabic (Modern)",
        "Clarté maximale", "High clarity", "وضوح عالٍ", true
    ),
    MIRZA(
        "mirza", "Mirza (Calligraphic Naskh)",
        "ميرزا (نسخ فني)", "Mirza (Naskh calligraphié)", "Mirza (Calligraphic Naskh)",
        "Élégant", "Elegant", "أنيق", true
    ),
    KATIBEH(
        "katibeh", "Katibeh (Traditional)",
        "كاتبة (تقليدي مزخرف)", "Katibeh (Traditionnel)", "Katibeh (Traditional)",
        "Ornemental", "Ornamental", "زخرفي", false
    ),
    AREF_RUQAA(
        "aref_ruqaa", "Aref Ruqaa (Ruqaa)",
        "عارف رقعة (خط الرقعة)", "Aref Ruqaa (Style Ruq'ah)", "Aref Ruqaa (Ruqaa script)",
        "Titres & invocations", "Headers & Duas", "عناوين وأدعية", false
    ),
    REEM_KUFI(
        "reem_kufi", "Reem Kufi (Kufi)",
        "ريم كوفي (خط كوفي)", "Reem Kufi (Calligraphie Koufique)", "Reem Kufi (Kufic script)",
        "En-têtes & sourates", "Surah headers", "ترويسات السور", false
    );

    fun toFontFamily(): FontFamily = when (this) {
        READEX_PRO -> ReadexProFontFamily
        NOTO_SANS_ARABIC -> NotoSansArabicFamily
        AMIRI_QURAN -> AmiriQuranFamily
        AMIRI -> AmiriFontFamily
        HARMATTAN -> HarmattanFontFamily
        LATEEF -> LateefFontFamily
        SCHEHERAZADE -> ScheherazadeNewFamily
        NOTO_NASKH -> NotoNaskhArabicFamily
        MIRZA -> MirzaFontFamily
        KATIBEH -> KatibehFontFamily
        AREF_RUQAA -> ArefRuqaaFontFamily
        REEM_KUFI -> ReemKufiFontFamily
    }

    fun localizedLabel(lang: String): String = when (lang) {
        "ar" -> labelAr
        "en" -> labelEn
        "es" -> when (this) {
            READEX_PRO -> "Readex Pro (Moderno redondeado)"
            NOTO_SANS_ARABIC -> "Noto Sans Arabic (Limpio)"
            AMIRI_QURAN -> "Amiri Quran (Mushaf auténtico)"
            AMIRI -> "Amiri (Naskh clásico)"
            HARMATTAN -> "Harmattan (Estilo magrebí)"
            LATEEF -> "Lateef (Caligrafía fluida)"
            SCHEHERAZADE -> "Scheherazade New (Vocalización clara)"
            NOTO_NASKH -> "Noto Naskh Arabic (Moderno)"
            MIRZA -> "Mirza (Naskh caligráfico)"
            KATIBEH -> "Katibeh (Tradicional)"
            AREF_RUQAA -> "Aref Ruqaa (Estilo Ruqaa)"
            REEM_KUFI -> "Reem Kufi (Caligrafía cúfica)"
        }
        else -> labelFr
    }

    fun localizedTag(lang: String): String = when (lang) {
        "ar" -> styleTagAr
        "en" -> styleTagEn
        "es" -> when (this) {
            READEX_PRO -> "Moderno y suave"
            NOTO_SANS_ARABIC -> "Limpio y nítido"
            AMIRI_QURAN, AMIRI -> "Recomendado Corán"
            HARMATTAN -> "Estilo magrebí claro"
            LATEEF -> "Lectura larga"
            SCHEHERAZADE -> "Diacríticos nítidos"
            NOTO_NASKH -> "Alta claridad"
            MIRZA -> "Elegante"
            KATIBEH -> "Ornamental"
            AREF_RUQAA -> "Títulos y súplicas"
            REEM_KUFI -> "Encabezados de suras"
        }
        else -> styleTagFr
    }

    companion object {
        fun fromKey(key: String): ArabicFontChoice = entries.find { it.key == key } ?: READEX_PRO
    }
}

fun buildAppTypography(isArabicUi: Boolean, latinScale: Float = 1.0f): Typography {
    val uiFamily = if (isArabicUi) ReadexProFontFamily else NunitoFontFamily
    return Typography(
        displayLarge = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (32f * latinScale).sp,
            lineHeight = (40f * latinScale).sp,
            letterSpacing = (-0.5).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (24f * latinScale).sp,
            lineHeight = (32f * latinScale).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (20f * latinScale).sp,
            lineHeight = (28f * latinScale).sp
        ),
        titleLarge = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (18f * latinScale).sp,
            lineHeight = (26f * latinScale).sp
        ),
        titleMedium = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (16f * latinScale).sp,
            lineHeight = (23f * latinScale).sp
        ),
        titleSmall = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (14f * latinScale).sp,
            lineHeight = (20f * latinScale).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (15.5f * latinScale).sp,
            lineHeight = (24f * latinScale).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (14f * latinScale).sp,
            lineHeight = (21f * latinScale).sp
        ),
        bodySmall = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (12.5f * latinScale).sp,
            lineHeight = (18f * latinScale).sp
        ),
        labelLarge = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (14f * latinScale).sp,
            lineHeight = (20f * latinScale).sp
        ),
        labelMedium = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (12f * latinScale).sp,
            lineHeight = (16f * latinScale).sp
        ),
        labelSmall = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (11f * latinScale).sp,
            lineHeight = (14f * latinScale).sp
        ),
    )
}
