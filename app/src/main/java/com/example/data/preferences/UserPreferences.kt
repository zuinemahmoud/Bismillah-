package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.i18n.AppLanguage
import com.example.ui.theme.ArabicFontChoice
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "rafiq_preferences")

data class UserSettings(
    val language: AppLanguage = AppLanguage.FR,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val arabicFont: ArabicFontChoice = ArabicFontChoice.AMIRI,
    val arabicFontSizeSp: Float = 28f,
    val latinFontScale: Float = 1.0f,
    val lineHeightMultiplier: Float = 1.95f,
    val highContrast: Boolean = false,
    val nightComfortWarmth: Boolean = false,
    val showTranslationFr: Boolean = true,
    val showTranslationEn: Boolean = false,
    val tajwidColorsEnabled: Boolean = false,
    val activeReciterId: String = "ar.alafasy",
    val playbackSpeed: Float = 1.0f,
    val autoScrollAudio: Boolean = true,
    val lastSurah: Int = 1,
    val lastAyah: Int = 1,
    val lastPage: Int = 1,
    val pagesReadToday: Int = 0,
    val totalPagesRead: Int = 0,
    val dailyGoalPages: Int = 4,
    val khatmaCount: Int = 0,
    val selectedCityId: String = "rabat",
    val calculationMethodId: String = "HABOUS_MOROCCO",
    val fajrOffsetMin: Int = 0,
    val dhuhrOffsetMin: Int = 0,
    val asrOffsetMin: Int = 0,
    val maghribOffsetMin: Int = 0,
    val ishaOffsetMin: Int = 0,
    val adhanEnabled: Boolean = true,
    val adhanFajr: Boolean = true,
    val adhanDhuhr: Boolean = true,
    val adhanAsr: Boolean = true,
    val adhanMaghrib: Boolean = true,
    val adhanIsha: Boolean = true,
    val fajrAdhanSpecial: Boolean = true,
    val preReminderMinutes: Int = 15,
    val silentMode: Boolean = false,
    val muezzinId: String = "makkah",
    val wifiOnlyDownloads: Boolean = true,
    val aiEnabled: Boolean = true,
    val tasbihCount: Int = 0,
    val tasbihTarget: Int = 33,
    val tasbihPhraseIndex: Int = 0,
    val khatmaCycle: Int = 1,
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ARABIC_FONT = stringPreferencesKey("arabic_font")
        val ARABIC_SIZE = floatPreferencesKey("arabic_size")
        val LATIN_SCALE = floatPreferencesKey("latin_scale")
        val LINE_HEIGHT = floatPreferencesKey("line_height")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val NIGHT_COMFORT = booleanPreferencesKey("night_comfort")
        val SHOW_TR_FR = booleanPreferencesKey("show_tr_fr")
        val SHOW_TR_EN = booleanPreferencesKey("show_tr_en")
        val TAJWID_COLORS = booleanPreferencesKey("tajwid_colors")
        val RECITER_ID = stringPreferencesKey("reciter_id")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val AUTO_SCROLL = booleanPreferencesKey("auto_scroll")
        val LAST_SURAH = intPreferencesKey("last_surah")
        val LAST_AYAH = intPreferencesKey("last_ayah")
        val LAST_PAGE = intPreferencesKey("last_page")
        val PAGES_TODAY = intPreferencesKey("pages_today")
        val TOTAL_PAGES = intPreferencesKey("total_pages")
        val DAILY_GOAL = intPreferencesKey("daily_goal")
        val KHATMA_COUNT = intPreferencesKey("khatma_count")
        val CITY_ID = stringPreferencesKey("city_id")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val FAJR_OFFSET = intPreferencesKey("fajr_offset")
        val DHUHR_OFFSET = intPreferencesKey("dhuhr_offset")
        val ASR_OFFSET = intPreferencesKey("asr_offset")
        val MAGHRIB_OFFSET = intPreferencesKey("maghrib_offset")
        val ISHA_OFFSET = intPreferencesKey("isha_offset")
        val ADHAN_ENABLED = booleanPreferencesKey("adhan_enabled")
        val ADHAN_FAJR = booleanPreferencesKey("adhan_fajr")
        val ADHAN_DHUHR = booleanPreferencesKey("adhan_dhuhr")
        val ADHAN_ASR = booleanPreferencesKey("adhan_asr")
        val ADHAN_MAGHRIB = booleanPreferencesKey("adhan_maghrib")
        val ADHAN_ISHA = booleanPreferencesKey("adhan_isha")
        val FAJR_SPECIAL = booleanPreferencesKey("fajr_special")
        val PRE_REMINDER = intPreferencesKey("pre_reminder")
        val SILENT_MODE = booleanPreferencesKey("silent_mode")
        val MUEZZIN_ID = stringPreferencesKey("muezzin_id")
        val WIFI_ONLY = booleanPreferencesKey("wifi_only")
        val AI_ENABLED = booleanPreferencesKey("ai_enabled")
        val TASBIH_COUNT = intPreferencesKey("tasbih_count")
        val TASBIH_TARGET = intPreferencesKey("tasbih_target")
        val TASBIH_PHRASE = intPreferencesKey("tasbih_phrase")
        val READ_DATE = stringPreferencesKey("read_date")
        val READ_PAGES_TODAY_SET = stringPreferencesKey("read_pages_today_set")
        val KHATMA_CYCLE = intPreferencesKey("khatma_cycle")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { p ->
        UserSettings(
            language = AppLanguage.fromCode(p[Keys.LANGUAGE] ?: "fr"),
            themeMode = ThemeMode.fromKey(p[Keys.THEME_MODE] ?: "system"),
            arabicFont = ArabicFontChoice.fromKey(p[Keys.ARABIC_FONT] ?: "amiri"),
            arabicFontSizeSp = p[Keys.ARABIC_SIZE] ?: 28f,
            latinFontScale = p[Keys.LATIN_SCALE] ?: 1.0f,
            lineHeightMultiplier = p[Keys.LINE_HEIGHT] ?: 1.95f,
            highContrast = p[Keys.HIGH_CONTRAST] ?: false,
            nightComfortWarmth = p[Keys.NIGHT_COMFORT] ?: false,
            showTranslationFr = p[Keys.SHOW_TR_FR] ?: true,
            showTranslationEn = p[Keys.SHOW_TR_EN] ?: false,
            tajwidColorsEnabled = p[Keys.TAJWID_COLORS] ?: false,
            activeReciterId = p[Keys.RECITER_ID] ?: "ar.alafasy",
            playbackSpeed = p[Keys.PLAYBACK_SPEED] ?: 1.0f,
            autoScrollAudio = p[Keys.AUTO_SCROLL] ?: true,
            lastSurah = p[Keys.LAST_SURAH] ?: 1,
            lastAyah = p[Keys.LAST_AYAH] ?: 1,
            lastPage = p[Keys.LAST_PAGE] ?: 1,
            pagesReadToday = if (p[Keys.READ_DATE] == currentIsoDate()) (p[Keys.PAGES_TODAY] ?: 0) else 0,
            totalPagesRead = p[Keys.TOTAL_PAGES] ?: 0,
            dailyGoalPages = p[Keys.DAILY_GOAL] ?: 4,
            khatmaCount = p[Keys.KHATMA_COUNT] ?: 0,
            selectedCityId = p[Keys.CITY_ID] ?: "rabat",
            calculationMethodId = p[Keys.CALC_METHOD] ?: "HABOUS_MOROCCO",
            fajrOffsetMin = p[Keys.FAJR_OFFSET] ?: 0,
            dhuhrOffsetMin = p[Keys.DHUHR_OFFSET] ?: 0,
            asrOffsetMin = p[Keys.ASR_OFFSET] ?: 0,
            maghribOffsetMin = p[Keys.MAGHRIB_OFFSET] ?: 0,
            ishaOffsetMin = p[Keys.ISHA_OFFSET] ?: 0,
            adhanEnabled = p[Keys.ADHAN_ENABLED] ?: true,
            adhanFajr = p[Keys.ADHAN_FAJR] ?: true,
            adhanDhuhr = p[Keys.ADHAN_DHUHR] ?: true,
            adhanAsr = p[Keys.ADHAN_ASR] ?: true,
            adhanMaghrib = p[Keys.ADHAN_MAGHRIB] ?: true,
            adhanIsha = p[Keys.ADHAN_ISHA] ?: true,
            fajrAdhanSpecial = p[Keys.FAJR_SPECIAL] ?: true,
            preReminderMinutes = p[Keys.PRE_REMINDER] ?: 15,
            silentMode = p[Keys.SILENT_MODE] ?: false,
            muezzinId = p[Keys.MUEZZIN_ID] ?: "makkah",
            wifiOnlyDownloads = p[Keys.WIFI_ONLY] ?: true,
            aiEnabled = p[Keys.AI_ENABLED] ?: true,
            tasbihCount = p[Keys.TASBIH_COUNT] ?: 0,
            tasbihTarget = p[Keys.TASBIH_TARGET] ?: 33,
            tasbihPhraseIndex = p[Keys.TASBIH_PHRASE] ?: 0,
            khatmaCycle = p[Keys.KHATMA_CYCLE] ?: 1,
        )
    }

    suspend fun setLanguage(lang: AppLanguage) = context.dataStore.edit { it[Keys.LANGUAGE] = lang.code }
    suspend fun setThemeMode(mode: ThemeMode) = context.dataStore.edit { it[Keys.THEME_MODE] = mode.key }
    suspend fun setArabicFont(font: ArabicFontChoice) = context.dataStore.edit { it[Keys.ARABIC_FONT] = font.key }
    suspend fun setArabicFontSize(sp: Float) = context.dataStore.edit { it[Keys.ARABIC_SIZE] = sp.coerceIn(18f, 44f) }
    suspend fun setLatinFontScale(scale: Float) = context.dataStore.edit { it[Keys.LATIN_SCALE] = scale.coerceIn(0.85f, 1.3f) }
    suspend fun setLineHeightMultiplier(mult: Float) = context.dataStore.edit { it[Keys.LINE_HEIGHT] = mult.coerceIn(1.5f, 2.6f) }
    suspend fun setHighContrast(enabled: Boolean) = context.dataStore.edit { it[Keys.HIGH_CONTRAST] = enabled }
    suspend fun setNightComfort(enabled: Boolean) = context.dataStore.edit { it[Keys.NIGHT_COMFORT] = enabled }
    suspend fun setShowTranslationFr(enabled: Boolean) = context.dataStore.edit { it[Keys.SHOW_TR_FR] = enabled }
    suspend fun setShowTranslationEn(enabled: Boolean) = context.dataStore.edit { it[Keys.SHOW_TR_EN] = enabled }
    suspend fun setTajwidColors(enabled: Boolean) = context.dataStore.edit { it[Keys.TAJWID_COLORS] = enabled }
    suspend fun setReciter(id: String) = context.dataStore.edit { it[Keys.RECITER_ID] = id }
    suspend fun setPlaybackSpeed(speed: Float) = context.dataStore.edit { it[Keys.PLAYBACK_SPEED] = speed }
    suspend fun setAutoScroll(enabled: Boolean) = context.dataStore.edit { it[Keys.AUTO_SCROLL] = enabled }
    /**
     * Records reading progress without double-counting revisited pages on the same day.
     * Automatically resets the daily page counter at midnight.
     */
    suspend fun updateReadingProgress(surah: Int, ayah: Int, page: Int, isNewDistinctKhatmaPage: Boolean = false, distinctKhatmaTotal: Int = -1) = context.dataStore.edit { p ->
        val today = currentIsoDate()
        val storedDate = p[Keys.READ_DATE]
        val todaySet: MutableSet<String> = if (storedDate == today) {
            p[Keys.READ_PAGES_TODAY_SET].orEmpty().split(',').filter { it.isNotBlank() }.toMutableSet()
        } else {
            mutableSetOf()
        }
        val pageKey = page.coerceIn(1, 604).toString()
        val newlyReadToday = todaySet.add(pageKey)
        p[Keys.READ_DATE] = today
        p[Keys.READ_PAGES_TODAY_SET] = todaySet.joinToString(",")
        p[Keys.LAST_SURAH] = surah
        p[Keys.LAST_AYAH] = ayah
        p[Keys.LAST_PAGE] = page.coerceIn(1, 604)
        p[Keys.PAGES_TODAY] = todaySet.size

        if (newlyReadToday && isNewDistinctKhatmaPage) {
            val total = if (distinctKhatmaTotal >= 0) distinctKhatmaTotal else (p[Keys.TOTAL_PAGES] ?: 0) + 1
            p[Keys.TOTAL_PAGES] = total
            if (distinctKhatmaTotal >= 604) {
                p[Keys.KHATMA_COUNT] = (p[Keys.KHATMA_COUNT] ?: 0) + 1
                p[Keys.KHATMA_CYCLE] = (p[Keys.KHATMA_CYCLE] ?: 1) + 1
            }
        } else if (distinctKhatmaTotal >= 0) {
            p[Keys.TOTAL_PAGES] = distinctKhatmaTotal
        }
    }
    suspend fun setDailyGoal(pages: Int) = context.dataStore.edit { it[Keys.DAILY_GOAL] = pages.coerceIn(1, 50) }
    suspend fun setCity(cityId: String) = context.dataStore.edit { it[Keys.CITY_ID] = cityId }
    suspend fun setCalculationMethod(methodId: String) = context.dataStore.edit { it[Keys.CALC_METHOD] = methodId }
    suspend fun setAdhanEnabled(enabled: Boolean) = context.dataStore.edit { it[Keys.ADHAN_ENABLED] = enabled }
    suspend fun setPrayerAdhanEnabled(prayer: com.example.domain.PrayerName, enabled: Boolean) = context.dataStore.edit { p ->
        when (prayer) {
            com.example.domain.PrayerName.FAJR -> p[Keys.ADHAN_FAJR] = enabled
            com.example.domain.PrayerName.DHUHR -> p[Keys.ADHAN_DHUHR] = enabled
            com.example.domain.PrayerName.ASR -> p[Keys.ADHAN_ASR] = enabled
            com.example.domain.PrayerName.MAGHRIB -> p[Keys.ADHAN_MAGHRIB] = enabled
            com.example.domain.PrayerName.ISHA -> p[Keys.ADHAN_ISHA] = enabled
            else -> Unit
        }
    }
    suspend fun setFajrAdhanSpecial(enabled: Boolean) = context.dataStore.edit { it[Keys.FAJR_SPECIAL] = enabled }
    suspend fun setPreReminderMinutes(min: Int) = context.dataStore.edit { it[Keys.PRE_REMINDER] = min }
    suspend fun setSilentMode(enabled: Boolean) = context.dataStore.edit { it[Keys.SILENT_MODE] = enabled }
    suspend fun setMuezzin(id: String) = context.dataStore.edit { it[Keys.MUEZZIN_ID] = id }
    suspend fun setWifiOnlyDownloads(enabled: Boolean) = context.dataStore.edit { it[Keys.WIFI_ONLY] = enabled }
    suspend fun setAiEnabled(enabled: Boolean) = context.dataStore.edit { it[Keys.AI_ENABLED] = enabled }
    suspend fun setPrayerOffsets(fajr: Int, dhuhr: Int, asr: Int, maghrib: Int, isha: Int) = context.dataStore.edit {
        it[Keys.FAJR_OFFSET] = fajr
        it[Keys.DHUHR_OFFSET] = dhuhr
        it[Keys.ASR_OFFSET] = asr
        it[Keys.MAGHRIB_OFFSET] = maghrib
        it[Keys.ISHA_OFFSET] = isha
    }
    suspend fun saveTasbih(count: Int, target: Int, phraseIndex: Int) = context.dataStore.edit {
        it[Keys.TASBIH_COUNT] = count
        it[Keys.TASBIH_TARGET] = target
        it[Keys.TASBIH_PHRASE] = phraseIndex
    }

    private fun currentIsoDate(): String {
        val cal = java.util.Calendar.getInstance()
        val y = cal.get(java.util.Calendar.YEAR)
        val m = cal.get(java.util.Calendar.MONTH) + 1
        val d = cal.get(java.util.Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(y, m, d)
    }
}
