package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val PlusJakartaSansFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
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

enum class ArabicFontChoice(val key: String, val label: String) {
    AMIRI("amiri", "Amiri (Mushaf)"),
    SCHEHERAZADE("scheherazade", "Scheherazade New"),
    NOTO_NASKH("noto_naskh", "Noto Naskh Arabic");

    fun toFontFamily(): FontFamily = when (this) {
        AMIRI -> AmiriFontFamily
        SCHEHERAZADE -> ScheherazadeNewFamily
        NOTO_NASKH -> NotoNaskhArabicFamily
    }

    companion object {
        fun fromKey(key: String): ArabicFontChoice = entries.find { it.key == key } ?: AMIRI
    }
}

fun buildAppTypography(isArabicUi: Boolean, latinScale: Float = 1.0f): Typography {
    val uiFamily = if (isArabicUi) NotoNaskhArabicFamily else PlusJakartaSansFamily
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
