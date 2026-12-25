package com.example.i18n

/**
 * Returns strictly the string matching the active UI language without mixing
 * secondary Latin or Arabic subtitles into chrome or cards.
 */
fun pickLang(
    language: AppLanguage,
    ar: String,
    fr: String,
    en: String,
    es: String = en,
): String = when (language) {
    AppLanguage.AR -> ar
    AppLanguage.FR -> fr
    AppLanguage.EN -> en
    AppLanguage.ES -> es
}

/**
 * Converts digits inside any string between Western (0-9) and Eastern Arabic-Indic (٠-٩).
 */
fun convertDigits(text: String, useArabicIndic: Boolean): String = buildString(text.length) {
    for (ch in text) {
        append(
            when {
                useArabicIndic && ch in '0'..'9' -> ('٠'.code + (ch.code - '0'.code)).toChar()
                !useArabicIndic && ch in '٠'..'٩' -> ('0'.code + (ch.code - '٠'.code)).toChar()
                else -> ch
            }
        )
    }
}

/**
 * Formats byte counts in a single localized representation honoring numeral choice.
 */
fun formatLocalizedSize(
    bytes: Long,
    language: AppLanguage,
    useArabicIndic: Boolean = false,
): String {
    val safe = bytes.coerceAtLeast(0L)
    val raw = if (safe >= 1024L * 1024L) {
        val mb = safe / (1024.0 * 1024.0)
        val unit = pickLang(language, "م.ب", "Mo", "MB", "MB")
        String.format(java.util.Locale.US, "%.1f %s", mb, unit)
    } else {
        val kb = (safe / 1024.0).coerceAtLeast(if (safe > 0) 1.0 else 0.0)
        val unit = pickLang(language, "ك.ب", "Ko", "KB", "KB")
        String.format(java.util.Locale.US, "%.0f %s", kb, unit)
    }
    return convertDigits(raw, useArabicIndic)
}

/**
 * Formats approximate MB counts (integers or decimals) honoring numeral choice.
 */
fun formatLocalizedMb(
    mb: Double,
    language: AppLanguage,
    useArabicIndic: Boolean = false,
): String {
    val unit = pickLang(language, "م.ب", "Mo", "MB", "MB")
    val raw = if (mb >= 10.0) {
        String.format(java.util.Locale.US, "%.0f %s", mb, unit)
    } else {
        String.format(java.util.Locale.US, "%.1f %s", mb, unit)
    }
    return convertDigits(raw, useArabicIndic)
}

