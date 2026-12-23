package com.example.i18n

import com.example.i18n.AppLanguage

/**
 * Returns strictly the string matching the active UI language without mixing
 * secondary Latin or Arabic subtitles into chrome or cards.
 */
fun pickLang(
    language: AppLanguage,
    ar: String,
    fr: String,
    en: String
): String = when (language) {
    AppLanguage.AR -> ar
    AppLanguage.FR -> fr
    AppLanguage.EN -> en
}

/**
 * Formats byte counts in a single localized representation.
 */
fun formatLocalizedSize(bytes: Long, language: AppLanguage): String {
    val safe = bytes.coerceAtLeast(0L)
    return if (safe >= 1024L * 1024L) {
        val mb = safe / (1024.0 * 1024.0)
        val unit = pickLang(language, "م.ب", "Mo", "MB")
        String.format(java.util.Locale.US, "%.1f %s", mb, unit)
    } else {
        val kb = (safe / 1024.0).coerceAtLeast(if (safe > 0) 1.0 else 0.0)
        val unit = pickLang(language, "ك.ب", "Ko", "KB")
        String.format(java.util.Locale.US, "%.0f %s", kb, unit)
    }
}

/**
 * Formats approximate MB counts (integers or decimals).
 */
fun formatLocalizedMb(mb: Double, language: AppLanguage): String {
    val unit = pickLang(language, "م.ب", "Mo", "MB")
    return if (mb >= 10.0) {
        String.format(java.util.Locale.US, "%.0f %s", mb, unit)
    } else {
        String.format(java.util.Locale.US, "%.1f %s", mb, unit)
    }
}
