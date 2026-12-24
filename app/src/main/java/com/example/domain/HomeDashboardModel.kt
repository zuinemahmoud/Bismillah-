package com.example.domain

/**
 * Home dashboard ("Ma Journée") layout presets and safe card reordering helpers.
 */
enum class HomeLayoutPreset(val key: String, val labelFr: String, val labelAr: String, val labelEn: String) {
    MINIMAL("minimal", "Minimaliste", "مختصر", "Minimal"),
    COMPLETE("complete", "Complète", "شامل", "Complete"),
    CUSTOM("custom", "Personnalisée", "مخصّص", "Custom");

    companion object {
        fun fromKey(key: String): HomeLayoutPreset = entries.firstOrNull { it.key == key } ?: COMPLETE
    }
}

object HomeDashboardModel {
    val defaultCardOrder: List<String> = listOf(
        "prayers",
        "continue",
        "hifz",
        "faqih",
        "podcast",
        "reciter",
        "tools",
        "events",
        "discovery",
        "hadith",
        "dua",
    )

    val minimalVisibleKeys: Set<String> = setOf("prayers", "continue", "faqih", "dua")
    val completeVisibleKeys: Set<String> = defaultCardOrder.toSet()

    fun resolveOrder(savedCsv: String): List<String> {
        val saved = savedCsv.split(",")
            .map { it.trim() }
            .filter { it in defaultCardOrder }
            .distinct()
        val missing = defaultCardOrder.filter { it !in saved }
        return saved + missing
    }

    fun moveCard(order: List<String>, key: String, direction: Int): List<String> {
        val idx = order.indexOf(key)
        if (idx == -1) return order
        val newIdx = (idx + direction).coerceIn(0, order.lastIndex)
        if (newIdx == idx) return order
        val mutable = order.toMutableList()
        val item = mutable.removeAt(idx)
        mutable.add(newIdx, item)
        return mutable
    }

    fun encodeOrder(order: List<String>): String =
        order.filter { it in defaultCardOrder }.distinct().joinToString(",")

    fun labelForCard(key: String, langCode: String): String = when (langCode) {
        "ar" -> when (key) {
            "prayers" -> "الصلوات الخمس ومتابعتها"
            "continue" -> "متابعة القراءة والهدف"
            "hifz" -> "تقدم الحفظ والمراجعة"
            "faqih" -> "اختصار الفقيه"
            "podcast" -> "آخر بودكاست أو قصة"
            "reciter" -> "القارئ المختار"
            "tools" -> "الأدوات السريعة"
            "events" -> "المناسبات الإسلامية القادمة"
            "discovery" -> "كلمة اليوم من القرآن"
            "hadith" -> "حديث اليوم"
            "dua" -> "دعاء اللحظة"
            else -> key
        }
        "en" -> when (key) {
            "prayers" -> "Five Prayers & Check-off"
            "continue" -> "Continue Reading & Goal"
            "hifz" -> "Hifz & Review Progress"
            "faqih" -> "Al-Faqih Shortcut"
            "podcast" -> "Last Podcast / Story"
            "reciter" -> "Selected Reciter"
            "tools" -> "Quick Tools"
            "events" -> "Upcoming Islamic Events"
            "discovery" -> "Word of the Day"
            "hadith" -> "Hadith of the Day"
            "dua" -> "Dua of the Moment"
            else -> key
        }
        else -> when (key) {
            "prayers" -> "5 prières & suivi du jour"
            "continue" -> "Continuer ma lecture & objectif"
            "hifz" -> "Progression Hifz & révision"
            "faqih" -> "Accès rapide الفقيه (Al-Faqih)"
            "podcast" -> "Dernier podcast / histoire"
            "reciter" -> "Récitateur sélectionné"
            "tools" -> "Raccourcis rapides"
            "events" -> "Événements islamiques à venir"
            "discovery" -> "Mot coranique du jour"
            "hadith" -> "Hadith du jour"
            "dua" -> "Invocation du moment"
            else -> key
        }
    }
}
