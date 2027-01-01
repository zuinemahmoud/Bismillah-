package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.i18n.AppLanguage
import com.example.ui.theme.ArabicFontChoice
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ThemePalette
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "rafiq_preferences")

data class UserSettings(
    val language: AppLanguage = AppLanguage.AR,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val themePalette: ThemePalette = ThemePalette.CORDOBA_GOLD,
    val arabicFont: ArabicFontChoice = ArabicFontChoice.AMIRI_QURAN,
    val arabicFontSizeSp: Float = 26f,
    val latinFontScale: Float = 1.0f,
    val lineHeightMultiplier: Float = 1.85f,
    val highContrast: Boolean = false,
    val nightComfortWarmth: Boolean = false,
    val showTranslationFr: Boolean = false,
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
    val selectedCityId: String = "makkah",
    val calculationMethodId: String = "MWL",
    val highLatitudeRule: String = "ANGLE_BASED",
    val fajrOffsetMin: Int = 0,
    val dhuhrOffsetMin: Int = 0,
    val asrOffsetMin: Int = 0,
    val maghribOffsetMin: Int = 0,
    val ishaOffsetMin: Int = 0,
    val asrJuristic: String = "STANDARD", // "STANDARD" (Shafi'i/Maliki/Hanbali 1x) or "HANAFI" (2x)
    val mushafModeEnabled: Boolean = false,
    val adhanEnabled: Boolean = true,
    val adhanFajr: Boolean = true,
    val adhanDhuhr: Boolean = true,
    val adhanAsr: Boolean = true,
    val adhanMaghrib: Boolean = true,
    val adhanIsha: Boolean = true,
    val fajrAdhanSpecial: Boolean = true,
    val preReminderMinutes: Int = 15,
    val silentMode: Boolean = false,
    val muezzinId: String = com.example.data.catalog.MuezzinCatalog.DEFAULT_MUEZZIN_ID,
    val wifiOnlyDownloads: Boolean = true,
    val aiEnabled: Boolean = true,
    val tasbihCount: Int = 0,
    val tasbihTarget: Int = 33,
    val tasbihPhraseIndex: Int = 0,
    val khatmaCycle: Int = 1,
    // V9/V10: Riwaya & Immersive reader orientation
    val activeRiwayaId: String = "hafs",
    val readerOrientation: String = "auto", // "auto", "portrait", "landscape"
    // V9/V10: Dual independent AI providers (API keys stored EXCLUSIVELY in Android Keystore ApiKeyStore)
    val primaryAiEnabled: Boolean = true,
    val primaryAiType: String = "firebase", // "openai" or "firebase"
    val primaryAiName: String = "Gemini (Firebase optionnel)",
    val primaryAiBaseUrl: String = "",
    val primaryAiEndpointPath: String = "/chat/completions",
    val primaryAiModelId: String = "",
    val primaryAiTimeoutSec: Int = 30,
    val primaryAiTemperature: Float = 0.2f,
    val primaryAiMaxTokens: Int = 1024,
    val fallbackAiEnabled: Boolean = false,
    val fallbackAiType: String = "openai",
    val fallbackAiName: String = "API de secours",
    val fallbackAiBaseUrl: String = "",
    val fallbackAiEndpointPath: String = "/chat/completions",
    val fallbackAiModelId: String = "",
    val fallbackAiTimeoutSec: Int = 30,
    val fallbackAiTemperature: Float = 0.2f,
    val fallbackAiMaxTokens: Int = 1024,
    // V9/V10: Hadith download preference
    val hadithIncludeTranslations: Boolean = true,
    // Bismillah Mission 1: Calendar lunar offset, AI source toggles, Tasbih vibration, Learning progress
    val hijriOffsetDays: Int = 0, // -2..+2 manual lunar observation adjustment
    val aiSourceQuran: Boolean = true,
    val aiSourceHadith: Boolean = true,
    val aiSourceLibrary: Boolean = true,
    val tasbihVibrate: Boolean = true,
    val quizBestScore: Int = 0,
    // Independent pre-prayer reminders, sound/vibration, and Islamic calendar event reminders
    val preRemindFajr: Boolean = true,
    val preRemindDhuhr: Boolean = true,
    val preRemindAsr: Boolean = true,
    val preRemindMaghrib: Boolean = true,
    val preRemindIsha: Boolean = true,
    val prayerSoundMode: String = "default", // "default", "alarm", "silent"
    val prayerVibrate: Boolean = true,
    val eventRemindRamadan: Boolean = true,
    val eventRemindSuhurIftar: Boolean = false,
    val eventRemindEid: Boolean = true,
    val eventRemindArafatAshura: Boolean = true,
    val eventRemindFastingDays: Boolean = false,
    // Quality of Life: customizable "Ma journée" dashboard & reader comfort
    val homeShowPrayers: Boolean = true,
    val homeShowContinue: Boolean = true,
    val homeShowPodcast: Boolean = true,
    val homeShowReciter: Boolean = true,
    val homeShowTools: Boolean = true,
    val homeShowDiscovery: Boolean = true,
    val homeShowHadith: Boolean = true,
    val homeShowDua: Boolean = true,
    val ayahSpacingDp: Float = 12f,
    // Universal multi-connection AI (metadata ONLY in DataStore; keys strictly in Android Keystore ApiKeyStore)
    val aiConnectionsJson: String = "",
    val activeAiConnectionId: String = "",
    val backupAiConnectionId: String = "",
    val aiAutoFailover: Boolean = true,
    val aiExternalConsentAccepted: Boolean = false,
    val favoriteRadioIds: Set<String> = emptySet(),
    // Mission Globale: Onboarding, theme revert, floating menu, quiet mode, automations, Hifz, TTS
    val onboardingCompleted: Boolean = false,
    val previousThemePaletteKey: String = "sage_green",
    val floatingMenuEnabled: Boolean = true,
    val floatingMenuShortcuts: Set<String> = setOf("faqih", "search", "quran", "adhkar", "tasbih", "qibla", "prayers", "settings"),
    val quietModeEnabled: Boolean = false,
    val quietModeDurationMin: Int = 20,
    val quietModeUseDnd: Boolean = true,
    val quietModePrayers: Set<String> = setOf("FAJR", "DHUHR", "ASR", "MAGHRIB", "ISHA"),
    val autoAdhkarMorning: Boolean = false,
    val autoAdhkarEvening: Boolean = false,
    val autoQuranDaily: Boolean = false,
    val autoHifzReminder: Boolean = false,
    val autoFridayKahf: Boolean = false,
    val autoSleepReminder: Boolean = false,
    val hifzReviewJson: String = "",
    val hifzDailyGoalAyahs: Int = 5,
    val quranRepeatTarget: Int = 1,
    val quranRepeatPauseSec: Int = 0,
    val ttsArabicVoiceName: String = "",
    val ttsSpeechRate: Float = 0.95f,
    val seenTutorials: Set<String> = emptySet(),
    // Final Enrichment: Home presets & ordering, daily tracking, Hadith favs, Zakat history, Learning progress
    val homeLayoutPreset: String = "complete",
    val homeCardOrderCsv: String = "",
    val homeShowHifz: Boolean = true,
    val homeShowFaqih: Boolean = true,
    val homeShowEvents: Boolean = true,
    val dailyPrayersChecked: Set<String> = emptySet(),
    val dailyTasksChecked: Set<String> = emptySet(),
    val favoriteHadithIds: Set<String> = emptySet(),
    val zakatHistoryJson: String = "",
    val completedLearningSteps: Set<String> = emptySet(),
    // Glassmorphic animated widget customization
    val widgetOpacityPercent: Int = 45,
    val widgetThemeKey: String = "emerald_glass",
    val widgetAnimatedMotifs: Boolean = true,
    val widgetShowCountdownSeconds: Boolean = true,
    val widgetHighContrast: Boolean = false,
    val widgetTextScale: Float = 1.0f,
    // Salaat First & El-Mohafez inspired settings & Khatma tracker
    val useArabicIndicNumerals: Boolean = false,
    val muteAllNotifications: Boolean = false,
    val khatmaWirdPages: Int = 20,
    val khatmaCompletedWirds: Int = 0,
    val khatmaTotalSeconds: Long = 0L,
    val khatmaReminderHour: Int = 9,
    val khatmaReminderMin: Int = 0,
    // Floating notifications with sober beep & El-Mohafez Mushaf options & Smart quick menu memory
    val floatingNotifEnabled: Boolean = true,
    val floatingNotifSoundEnabled: Boolean = true,
    val floatingNotifSoundStyle: String = "soft_chime",
    val mushafDarkInkStyle: Boolean = false,
    val mushafKeepScreenOn: Boolean = true,
    val hasOpenedQuranOnce: Boolean = false,
    val recentQuickRoutesCsv: String = "",
    // Phase 1: World regions, custom GPS/Leaflet coordinates, 12h/24h format, optional AlAdhan source
    val useCustomLocation: Boolean = false,
    val customCountryCode: String = "SA",
    val customRegionName: String = "",
    val customCityName: String = "",
    val customCityNameAr: String = "",
    val customLat: Double = 21.4225,
    val customLng: Double = 39.8262,
    val customTimeZoneId: String = "Asia/Riyadh",
    val use24HourFormat: Boolean = true,
    val prayerSource: String = "local", // "local" (Adhan offline) or "aladhan" (optional HTTPS API)
    val alAdhanCachedDate: String = "",
    val alAdhanCachedJson: String = "",
    // Phase 2: Home mode ("normal" clean default vs "student" full existing interface)
    val homeMode: String = "normal",
    // Phase 3: Draggable smart floating menu position & contextual options
    val floatingMenuSide: String = "right", // "left" or "right"
    val floatingMenuVerticalBias: Float = 0.0f, // 0f (bottom) .. 0.72f (upper-mid)
    val floatingMenuShowModeSwitch: Boolean = true,
    val floatingMenuShowPrayerStrip: Boolean = true,
    val floatingMenuShowLastRead: Boolean = true,
    val floatingMenuShowAudioStrip: Boolean = true,
    val floatingMenuAutoDim: Boolean = true,
    // Phase 4: Unified draggable floating audio player position & favorites
    val favoriteAudioKeys: Set<String> = emptySet(),
    val floatingAudioXFraction: Float = 0.0f, // 0f (left) .. 1f (right)
    val floatingAudioYBias: Float = 0.0f, // 0f (bottom) .. 0.72f (upper-mid)
    // Phase 5: Smart & custom alarms (exact alarms when granted on Android 12+, standard fallback otherwise)
    val useExactAlarms: Boolean = true,
    val smartFajrWakeEnabled: Boolean = false,
    val smartFajrWakeMinutesBefore: Int = 20,
    val smartLastThirdWakeEnabled: Boolean = false,
    val smartLastThirdOffsetMin: Int = 0,
    val smartFastingMonThuEnabled: Boolean = false,
    val smartFridayKahfEnabled: Boolean = false,
    val smartAlarmSoundMode: String = "alarm", // "alarm", "default", "silent"
    val customAlarmsJson: String = "",
    // LOT 1: Persistent Pre-Prayer Countdown Notification
    val persistentPrayerNotifEnabled: Boolean = true,
    val persistentPrayerNotifShowFollowing: Boolean = true,
    val persistentPrayerNotifShowCity: Boolean = true,
    val persistentPrayerNotifUseChronometer: Boolean = true,
    // LOT 3: Pluralistic Jurisprudence School ("unspecified" neutral default; never imposed)
    val selectedMadhhabId: String = com.example.data.catalog.FiqhSchoolCatalog.DEFAULT_MADHHAB_ID,
    // LOT 4: Dedicated offline Istighfar widget state (personal goal resets daily at midnight)
    val istighfarCount: Int = 0,
    val istighfarTarget: Int = 100,
    val istighfarPhraseIndex: Int = 0,
    // LOT 5: Per-prayer Adhan alert modes ("silent" / "vibrate" / "full") & SAF local audio
    val adhanModeFajr: String = "full",
    val adhanModeDhuhr: String = "full",
    val adhanModeAsr: String = "full",
    val adhanModeMaghrib: String = "full",
    val adhanModeIsha: String = "full",
    val customAdhanFilePath: String = "",
    val customAdhanDisplayName: String = "",
    // LOT 6: Istighfar daily history, favorite Hisn/Istighfar IDs, transliteration toggle & reminder
    val favoriteDhikrIds: Set<String> = emptySet(),
    val istighfarHistoryJson: String = "",
    val showTransliterationInDhikr: Boolean = false,
    val autoIstighfarReminder: Boolean = false,
    // LOT 7: Quran audio playlists & listening resume
    val audioPlaylistsJson: String = "",
    val lastAudioSurah: Int = 0,
    val lastAudioReciterId: String = "",
    val lastAudioPositionMs: Long = 0L,
    // LOT 8: Al-Faqih profiles, personality, tone, depth & verified Gemini TTS/STT config
    val aiProfileId: String = "faqih",
    val aiPersonality: String = "calm",
    val aiTone: String = "neutral",
    val aiDepth: String = "standard",
    val geminiTtsModel: String = "gemini-3.8-flash-tts",
    val geminiSttModel: String = "gemini-transcribe-live-1",
    val geminiVoiceName: String = "Charon",
    // LOT 9: Personal Hadith study notes (JSON map: "colId_num" -> note text)
    val hadithNotesJson: String = "",
    // Nearest mosque automatic prayer synchronization (OpenStreetMap / Overpass)
    val autoSyncNearestMosque: Boolean = true,
    val nearestMosqueActive: Boolean = false,
    val nearestMosqueName: String = "",
    val nearestMosqueNameAr: String = "",
    val nearestMosqueLat: Double = 0.0,
    val nearestMosqueLng: Double = 0.0,
    val nearestMosqueDistanceMeters: Int = -1,
    val nearestMosqueUpdatedAtMs: Long = 0L,
    val nearestMosqueAddress: String = "",
    // Progress Dashboard rolling 90-day history & distinct Quranic stories read
    val progressHistoryJson: String = "",
    val readQuranStoryIds: Set<String> = emptySet(),
    // Ramadan module persistent tracker (fasts, Tarawih, 30-Juz Khatm, last 10 nights, Zakat al-Fitr)
    val ramadanStateJson: String = "",
    // Hajj & Omra interactive step tracker & Tawaf/Sa'i live counters
    val hajjUmrahStateJson: String = "",
) {
    fun isNearestMosqueSynced(): Boolean =
        autoSyncNearestMosque &&
            nearestMosqueActive &&
            nearestMosqueLat.isFinite() &&
            nearestMosqueLng.isFinite() &&
            nearestMosqueLat in -90.0..90.0 &&
            nearestMosqueLng in -180.0..180.0

    fun adhanModeFor(prayer: com.example.domain.PrayerName): String = when (prayer) {
        com.example.domain.PrayerName.FAJR -> adhanModeFajr
        com.example.domain.PrayerName.DHUHR -> adhanModeDhuhr
        com.example.domain.PrayerName.ASR -> adhanModeAsr
        com.example.domain.PrayerName.MAGHRIB -> adhanModeMaghrib
        com.example.domain.PrayerName.ISHA -> adhanModeIsha
        else -> "silent"
    }
}

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val THEME_PALETTE = stringPreferencesKey("theme_palette")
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
        val HIGH_LATITUDE_RULE = stringPreferencesKey("p1_high_latitude_rule")
        val FAJR_OFFSET = intPreferencesKey("fajr_offset")
        val DHUHR_OFFSET = intPreferencesKey("dhuhr_offset")
        val ASR_OFFSET = intPreferencesKey("asr_offset")
        val MAGHRIB_OFFSET = intPreferencesKey("maghrib_offset")
        val ISHA_OFFSET = intPreferencesKey("isha_offset")
        val ASR_JURISTIC = stringPreferencesKey("asr_juristic")
        val MUSHAF_MODE = booleanPreferencesKey("mushaf_mode")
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
        val ACTIVE_RIWAYA = stringPreferencesKey("active_riwaya")
        val READER_ORIENTATION = stringPreferencesKey("reader_orientation")
        val PRIMARY_AI_ENABLED = booleanPreferencesKey("p_ai_enabled")
        val PRIMARY_AI_TYPE = stringPreferencesKey("p_ai_type")
        val PRIMARY_AI_NAME = stringPreferencesKey("p_ai_name")
        val PRIMARY_AI_BASE_URL = stringPreferencesKey("p_ai_base_url")
        val PRIMARY_AI_ENDPOINT = stringPreferencesKey("p_ai_endpoint")
        val PRIMARY_AI_MODEL = stringPreferencesKey("p_ai_model")
        val PRIMARY_AI_TIMEOUT = intPreferencesKey("p_ai_timeout")
        val PRIMARY_AI_TEMP = floatPreferencesKey("p_ai_temp")
        val PRIMARY_AI_MAX_TOKENS = intPreferencesKey("p_ai_max_tokens")
        val FALLBACK_AI_ENABLED = booleanPreferencesKey("f_ai_enabled")
        val FALLBACK_AI_TYPE = stringPreferencesKey("f_ai_type")
        val FALLBACK_AI_NAME = stringPreferencesKey("f_ai_name")
        val FALLBACK_AI_BASE_URL = stringPreferencesKey("f_ai_base_url")
        val FALLBACK_AI_ENDPOINT = stringPreferencesKey("f_ai_endpoint")
        val FALLBACK_AI_MODEL = stringPreferencesKey("f_ai_model")
        val FALLBACK_AI_TIMEOUT = intPreferencesKey("f_ai_timeout")
        val FALLBACK_AI_TEMP = floatPreferencesKey("f_ai_temp")
        val FALLBACK_AI_MAX_TOKENS = intPreferencesKey("f_ai_max_tokens")
        val HADITH_INCLUDE_TR = booleanPreferencesKey("hadith_include_tr")
        val HIJRI_OFFSET_DAYS = intPreferencesKey("hijri_offset_days")
        val AI_SRC_QURAN = booleanPreferencesKey("ai_src_quran")
        val AI_SRC_HADITH = booleanPreferencesKey("ai_src_hadith")
        val AI_SRC_LIBRARY = booleanPreferencesKey("ai_src_library")
        val TASBIH_VIBRATE = booleanPreferencesKey("tasbih_vibrate")
        val QUIZ_BEST_SCORE = intPreferencesKey("quiz_best_score")
        val PRE_REMIND_FAJR = booleanPreferencesKey("pre_remind_fajr")
        val PRE_REMIND_DHUHR = booleanPreferencesKey("pre_remind_dhuhr")
        val PRE_REMIND_ASR = booleanPreferencesKey("pre_remind_asr")
        val PRE_REMIND_MAGHRIB = booleanPreferencesKey("pre_remind_maghrib")
        val PRE_REMIND_ISHA = booleanPreferencesKey("pre_remind_isha")
        val PRAYER_SOUND_MODE = stringPreferencesKey("prayer_sound_mode")
        val PRAYER_VIBRATE = booleanPreferencesKey("prayer_vibrate")
        val EVT_RAMADAN = booleanPreferencesKey("evt_ramadan")
        val EVT_SUHUR_IFTAR = booleanPreferencesKey("evt_suhur_iftar")
        val EVT_EID = booleanPreferencesKey("evt_eid")
        val EVT_ARAFAT_ASHURA = booleanPreferencesKey("evt_arafat_ashura")
        val EVT_FASTING = booleanPreferencesKey("evt_fasting")
        val HOME_SHOW_PRAYERS = booleanPreferencesKey("home_show_prayers")
        val HOME_SHOW_CONTINUE = booleanPreferencesKey("home_show_continue")
        val HOME_SHOW_PODCAST = booleanPreferencesKey("home_show_podcast")
        val HOME_SHOW_RECITER = booleanPreferencesKey("home_show_reciter")
        val HOME_SHOW_TOOLS = booleanPreferencesKey("home_show_tools")
        val HOME_SHOW_DISCOVERY = booleanPreferencesKey("home_show_discovery")
        val HOME_SHOW_HADITH = booleanPreferencesKey("home_show_hadith")
        val HOME_SHOW_DUA = booleanPreferencesKey("home_show_dua")
        val AYAH_SPACING_DP = floatPreferencesKey("ayah_spacing_dp")
        val AI_CONNECTIONS_JSON = stringPreferencesKey("ai_connections_json")
        val AI_ACTIVE_ID = stringPreferencesKey("ai_active_id")
        val AI_BACKUP_ID = stringPreferencesKey("ai_backup_id")
        val AI_AUTO_FAILOVER = booleanPreferencesKey("ai_auto_failover")
        val AI_EXTERNAL_CONSENT = booleanPreferencesKey("ai_external_consent")
        val FAVORITE_RADIO_IDS = stringPreferencesKey("favorite_radio_ids")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val PREV_THEME_PALETTE = stringPreferencesKey("prev_theme_palette")
        val FLOATING_MENU_ENABLED = booleanPreferencesKey("floating_menu_enabled")
        val FLOATING_MENU_SHORTCUTS = stringPreferencesKey("floating_menu_shortcuts")
        val QUIET_MODE_ENABLED = booleanPreferencesKey("quiet_mode_enabled")
        val QUIET_MODE_DURATION = intPreferencesKey("quiet_mode_duration_min")
        val QUIET_MODE_DND = booleanPreferencesKey("quiet_mode_use_dnd")
        val QUIET_MODE_PRAYERS = stringPreferencesKey("quiet_mode_prayers")
        val AUTO_ADHKAR_MORNING = booleanPreferencesKey("auto_adhkar_morning")
        val AUTO_ADHKAR_EVENING = booleanPreferencesKey("auto_adhkar_evening")
        val AUTO_QURAN_DAILY = booleanPreferencesKey("auto_quran_daily")
        val AUTO_HIFZ_REMINDER = booleanPreferencesKey("auto_hifz_reminder")
        val AUTO_FRIDAY_KAHF = booleanPreferencesKey("auto_friday_kahf")
        val AUTO_SLEEP_REMINDER = booleanPreferencesKey("auto_sleep_reminder")
        val HIFZ_REVIEW_JSON = stringPreferencesKey("hifz_review_json")
        val HIFZ_DAILY_GOAL = intPreferencesKey("hifz_daily_goal_ayahs")
        val QURAN_REPEAT_TARGET = intPreferencesKey("quran_repeat_target")
        val QURAN_REPEAT_PAUSE = intPreferencesKey("quran_repeat_pause_sec")
        val TTS_ARABIC_VOICE = stringPreferencesKey("tts_arabic_voice")
        val TTS_SPEECH_RATE = floatPreferencesKey("tts_speech_rate")
        val SEEN_TUTORIALS = stringPreferencesKey("seen_tutorials")
        val HOME_LAYOUT_PRESET = stringPreferencesKey("home_layout_preset")
        val HOME_CARD_ORDER = stringPreferencesKey("home_card_order_csv")
        val HOME_SHOW_HIFZ = booleanPreferencesKey("home_show_hifz")
        val HOME_SHOW_FAQIH = booleanPreferencesKey("home_show_faqih")
        val HOME_SHOW_EVENTS = booleanPreferencesKey("home_show_events")
        val DAILY_PRAYERS_DATE = stringPreferencesKey("daily_prayers_date")
        val DAILY_PRAYERS_SET = stringPreferencesKey("daily_prayers_set")
        val DAILY_TASKS_DATE = stringPreferencesKey("daily_tasks_date")
        val DAILY_TASKS_SET = stringPreferencesKey("daily_tasks_set")
        val FAVORITE_HADITH_IDS = stringPreferencesKey("favorite_hadith_ids")
        val ZAKAT_HISTORY_JSON = stringPreferencesKey("zakat_history_json")
        val COMPLETED_LEARNING_STEPS = stringPreferencesKey("completed_learning_steps")
        val WIDGET_OPACITY_PERCENT = intPreferencesKey("widget_opacity_percent")
        val WIDGET_THEME_KEY = stringPreferencesKey("widget_theme_key")
        val WIDGET_ANIMATED_MOTIFS = booleanPreferencesKey("widget_animated_motifs")
        val WIDGET_SHOW_COUNTDOWN_SECONDS = booleanPreferencesKey("widget_show_countdown_seconds")
        val WIDGET_HIGH_CONTRAST = booleanPreferencesKey("widget_high_contrast")
        val WIDGET_TEXT_SCALE = floatPreferencesKey("widget_text_scale")
        val USE_ARABIC_INDIC_NUMERALS = booleanPreferencesKey("use_arabic_indic_numerals")
        val MUTE_ALL_NOTIFICATIONS = booleanPreferencesKey("mute_all_notifications")
        val KHATMA_WIRD_PAGES = intPreferencesKey("khatma_wird_pages")
        val KHATMA_COMPLETED_WIRDS = intPreferencesKey("khatma_completed_wirds")
        val KHATMA_TOTAL_SECONDS = longPreferencesKey("khatma_total_seconds")
        val KHATMA_REMINDER_HOUR = intPreferencesKey("khatma_reminder_hour")
        val KHATMA_REMINDER_MIN = intPreferencesKey("khatma_reminder_min")
        val FLOATING_NOTIF_ENABLED = booleanPreferencesKey("floating_notif_enabled")
        val FLOATING_NOTIF_SOUND_ENABLED = booleanPreferencesKey("floating_notif_sound_enabled")
        val FLOATING_NOTIF_SOUND_STYLE = stringPreferencesKey("floating_notif_sound_style")
        val MUSHAF_DARK_INK_STYLE = booleanPreferencesKey("mushaf_dark_ink_style")
        val MUSHAF_KEEP_SCREEN_ON = booleanPreferencesKey("mushaf_keep_screen_on")
        val HAS_OPENED_QURAN_ONCE = booleanPreferencesKey("has_opened_quran_once")
        val RECENT_QUICK_ROUTES_CSV = stringPreferencesKey("recent_quick_routes_csv")
        val USE_CUSTOM_LOCATION = booleanPreferencesKey("p1_use_custom_location")
        val CUSTOM_COUNTRY_CODE = stringPreferencesKey("p1_custom_country_code")
        val CUSTOM_REGION_NAME = stringPreferencesKey("p1_custom_region_name")
        val CUSTOM_CITY_NAME = stringPreferencesKey("p1_custom_city_name")
        val CUSTOM_CITY_NAME_AR = stringPreferencesKey("p1_custom_city_name_ar")
        val CUSTOM_LAT = stringPreferencesKey("p1_custom_lat")
        val CUSTOM_LNG = stringPreferencesKey("p1_custom_lng")
        val CUSTOM_TZ_ID = stringPreferencesKey("p1_custom_tz_id")
        val USE_24H_FORMAT = booleanPreferencesKey("p1_use_24h_format")
        val PRAYER_SOURCE = stringPreferencesKey("p1_prayer_source")
        val ALADHAN_CACHED_DATE = stringPreferencesKey("p1_aladhan_cached_date")
        val ALADHAN_CACHED_JSON = stringPreferencesKey("p1_aladhan_cached_json")
        val HOME_MODE = stringPreferencesKey("p2_home_mode")
        val FLOATING_MENU_SIDE = stringPreferencesKey("p3_floating_menu_side")
        val FLOATING_MENU_VERTICAL_BIAS = floatPreferencesKey("p3_floating_menu_vbias")
        val FLOATING_MENU_SHOW_MODE_SWITCH = booleanPreferencesKey("p3_floating_menu_mode_switch")
        val FLOATING_MENU_SHOW_PRAYER_STRIP = booleanPreferencesKey("p3_floating_menu_prayer_strip")
        val FLOATING_MENU_SHOW_LAST_READ = booleanPreferencesKey("p3_floating_menu_last_read")
        val FLOATING_MENU_SHOW_AUDIO_STRIP = booleanPreferencesKey("p3_floating_menu_audio_strip")
        val FLOATING_MENU_AUTO_DIM = booleanPreferencesKey("p3_floating_menu_auto_dim")
        val FAVORITE_AUDIO_KEYS = stringPreferencesKey("p4_favorite_audio_keys")
        val FLOATING_AUDIO_X_FRAC = floatPreferencesKey("p4_floating_audio_x_frac")
        val FLOATING_AUDIO_Y_BIAS = floatPreferencesKey("p4_floating_audio_y_bias")
        val USE_EXACT_ALARMS = booleanPreferencesKey("p5_use_exact_alarms")
        val SMART_FAJR_WAKE_ENABLED = booleanPreferencesKey("p5_smart_fajr_wake_enabled")
        val SMART_FAJR_WAKE_MIN = intPreferencesKey("p5_smart_fajr_wake_min")
        val SMART_LAST_THIRD_ENABLED = booleanPreferencesKey("p5_smart_last_third_enabled")
        val SMART_LAST_THIRD_OFFSET = intPreferencesKey("p5_smart_last_third_offset")
        val SMART_FASTING_MON_THU = booleanPreferencesKey("p5_smart_fasting_mon_thu")
        val SMART_FRIDAY_KAHF = booleanPreferencesKey("p5_smart_friday_kahf")
        val SMART_ALARM_SOUND_MODE = stringPreferencesKey("p5_smart_alarm_sound_mode")
        val CUSTOM_ALARMS_JSON = stringPreferencesKey("p5_custom_alarms_json")
        val PERSISTENT_PRAYER_NOTIF_ENABLED = booleanPreferencesKey("l1_persistent_prayer_notif_enabled")
        val PERSISTENT_PRAYER_NOTIF_SHOW_FOLLOWING = booleanPreferencesKey("l1_persistent_prayer_notif_show_following")
        val PERSISTENT_PRAYER_NOTIF_SHOW_CITY = booleanPreferencesKey("l1_persistent_prayer_notif_show_city")
        val PERSISTENT_PRAYER_NOTIF_USE_CHRONOMETER = booleanPreferencesKey("l1_persistent_prayer_notif_use_chronometer")
        val SELECTED_MADHHAB = stringPreferencesKey("l3_selected_madhhab")
        val ISTIGHFAR_COUNT = intPreferencesKey("l4_istighfar_count")
        val ISTIGHFAR_TARGET = intPreferencesKey("l4_istighfar_target")
        val ISTIGHFAR_PHRASE = intPreferencesKey("l4_istighfar_phrase")
        val ISTIGHFAR_DATE = stringPreferencesKey("l4_istighfar_date")
        val ADHAN_MODE_FAJR = stringPreferencesKey("l5_adhan_mode_fajr")
        val ADHAN_MODE_DHUHR = stringPreferencesKey("l5_adhan_mode_dhuhr")
        val ADHAN_MODE_ASR = stringPreferencesKey("l5_adhan_mode_asr")
        val ADHAN_MODE_MAGHRIB = stringPreferencesKey("l5_adhan_mode_maghrib")
        val ADHAN_MODE_ISHA = stringPreferencesKey("l5_adhan_mode_isha")
        val CUSTOM_ADHAN_FILE_PATH = stringPreferencesKey("l5_custom_adhan_file_path")
        val CUSTOM_ADHAN_DISPLAY_NAME = stringPreferencesKey("l5_custom_adhan_display_name")
        val FAVORITE_DHIKR_IDS = stringPreferencesKey("l6_favorite_dhikr_ids")
        val ISTIGHFAR_HISTORY_JSON = stringPreferencesKey("l6_istighfar_history_json")
        val SHOW_TRANSLITERATION_DHIKR = booleanPreferencesKey("l6_show_transliteration_dhikr")
        val AUTO_ISTIGHFAR_REMINDER = booleanPreferencesKey("l6_auto_istighfar_reminder")
        val AUDIO_PLAYLISTS_JSON = stringPreferencesKey("l7_audio_playlists_json")
        val LAST_AUDIO_SURAH = intPreferencesKey("l7_last_audio_surah")
        val LAST_AUDIO_RECITER_ID = stringPreferencesKey("l7_last_audio_reciter_id")
        val LAST_AUDIO_POSITION_MS = longPreferencesKey("l7_last_audio_position_ms")
        val AI_PROFILE_ID = stringPreferencesKey("l8_ai_profile_id")
        val AI_PERSONALITY = stringPreferencesKey("l8_ai_personality")
        val AI_TONE = stringPreferencesKey("l8_ai_tone")
        val AI_DEPTH = stringPreferencesKey("l8_ai_depth")
        val GEMINI_TTS_MODEL = stringPreferencesKey("l8_gemini_tts_model")
        val GEMINI_STT_MODEL = stringPreferencesKey("l8_gemini_stt_model")
        val GEMINI_VOICE_NAME = stringPreferencesKey("l8_gemini_voice_name")
        val HADITH_NOTES_JSON = stringPreferencesKey("l9_hadith_notes_json")
        val AUTO_SYNC_NEAREST_MOSQUE = booleanPreferencesKey("nm_auto_sync_enabled")
        val NEAREST_MOSQUE_ACTIVE = booleanPreferencesKey("nm_active")
        val NEAREST_MOSQUE_NAME = stringPreferencesKey("nm_name")
        val NEAREST_MOSQUE_NAME_AR = stringPreferencesKey("nm_name_ar")
        val NEAREST_MOSQUE_LAT = stringPreferencesKey("nm_lat")
        val NEAREST_MOSQUE_LNG = stringPreferencesKey("nm_lng")
        val NEAREST_MOSQUE_DIST_M = intPreferencesKey("nm_distance_meters")
        val NEAREST_MOSQUE_UPDATED_MS = longPreferencesKey("nm_updated_ms")
        val NEAREST_MOSQUE_ADDRESS = stringPreferencesKey("nm_address")
        val PROGRESS_HISTORY_JSON = stringPreferencesKey("pd_progress_history_json")
        val READ_QURAN_STORY_IDS = stringPreferencesKey("pd_read_quran_story_ids")
        val RAMADAN_STATE_JSON = stringPreferencesKey("ramadan_state_json")
        val HAJJ_UMRAH_STATE_JSON = stringPreferencesKey("hajj_umrah_state_json")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { p ->
        UserSettings(
            language = AppLanguage.fromCode(p[Keys.LANGUAGE] ?: "ar"),
            themeMode = ThemeMode.fromKey(p[Keys.THEME_MODE] ?: ThemeMode.DARK.key),
            themePalette = ThemePalette.fromKey(p[Keys.THEME_PALETTE] ?: ThemePalette.CORDOBA_GOLD.key),
            arabicFont = ArabicFontChoice.fromKey(p[Keys.ARABIC_FONT] ?: ArabicFontChoice.AMIRI_QURAN.key),
            arabicFontSizeSp = p[Keys.ARABIC_SIZE] ?: 26f,
            latinFontScale = p[Keys.LATIN_SCALE] ?: 1.0f,
            lineHeightMultiplier = p[Keys.LINE_HEIGHT] ?: 1.85f,
            highContrast = p[Keys.HIGH_CONTRAST] ?: false,
            nightComfortWarmth = p[Keys.NIGHT_COMFORT] ?: false,
            showTranslationFr = p[Keys.SHOW_TR_FR] ?: false,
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
            selectedCityId = p[Keys.CITY_ID] ?: "makkah",
            calculationMethodId = p[Keys.CALC_METHOD] ?: "MWL",
            highLatitudeRule = p[Keys.HIGH_LATITUDE_RULE] ?: "ANGLE_BASED",
            fajrOffsetMin = p[Keys.FAJR_OFFSET] ?: 0,
            dhuhrOffsetMin = p[Keys.DHUHR_OFFSET] ?: 0,
            asrOffsetMin = p[Keys.ASR_OFFSET] ?: 0,
            maghribOffsetMin = p[Keys.MAGHRIB_OFFSET] ?: 0,
            ishaOffsetMin = p[Keys.ISHA_OFFSET] ?: 0,
            asrJuristic = p[Keys.ASR_JURISTIC] ?: "STANDARD",
            mushafModeEnabled = p[Keys.MUSHAF_MODE] ?: false,
            adhanEnabled = p[Keys.ADHAN_ENABLED] ?: true,
            adhanFajr = p[Keys.ADHAN_FAJR] ?: true,
            adhanDhuhr = p[Keys.ADHAN_DHUHR] ?: true,
            adhanAsr = p[Keys.ADHAN_ASR] ?: true,
            adhanMaghrib = p[Keys.ADHAN_MAGHRIB] ?: true,
            adhanIsha = p[Keys.ADHAN_ISHA] ?: true,
            fajrAdhanSpecial = p[Keys.FAJR_SPECIAL] ?: true,
            preReminderMinutes = p[Keys.PRE_REMINDER] ?: 15,
            silentMode = p[Keys.SILENT_MODE] ?: false,
            muezzinId = p[Keys.MUEZZIN_ID] ?: com.example.data.catalog.MuezzinCatalog.DEFAULT_MUEZZIN_ID,
            wifiOnlyDownloads = p[Keys.WIFI_ONLY] ?: true,
            aiEnabled = p[Keys.AI_ENABLED] ?: true,
            tasbihCount = p[Keys.TASBIH_COUNT] ?: 0,
            tasbihTarget = p[Keys.TASBIH_TARGET] ?: 33,
            tasbihPhraseIndex = p[Keys.TASBIH_PHRASE] ?: 0,
            khatmaCycle = p[Keys.KHATMA_CYCLE] ?: 1,
            activeRiwayaId = p[Keys.ACTIVE_RIWAYA] ?: "hafs",
            readerOrientation = p[Keys.READER_ORIENTATION] ?: "auto",
            primaryAiEnabled = p[Keys.PRIMARY_AI_ENABLED] ?: true,
            primaryAiType = p[Keys.PRIMARY_AI_TYPE] ?: "firebase",
            primaryAiName = p[Keys.PRIMARY_AI_NAME] ?: "Gemini (Firebase optionnel)",
            primaryAiBaseUrl = p[Keys.PRIMARY_AI_BASE_URL] ?: "",
            primaryAiEndpointPath = p[Keys.PRIMARY_AI_ENDPOINT] ?: "/chat/completions",
            primaryAiModelId = p[Keys.PRIMARY_AI_MODEL] ?: "",
            primaryAiTimeoutSec = p[Keys.PRIMARY_AI_TIMEOUT] ?: 30,
            primaryAiTemperature = p[Keys.PRIMARY_AI_TEMP] ?: 0.2f,
            primaryAiMaxTokens = p[Keys.PRIMARY_AI_MAX_TOKENS] ?: 1024,
            fallbackAiEnabled = p[Keys.FALLBACK_AI_ENABLED] ?: false,
            fallbackAiType = p[Keys.FALLBACK_AI_TYPE] ?: "openai",
            fallbackAiName = p[Keys.FALLBACK_AI_NAME] ?: "API de secours",
            fallbackAiBaseUrl = p[Keys.FALLBACK_AI_BASE_URL] ?: "",
            fallbackAiEndpointPath = p[Keys.FALLBACK_AI_ENDPOINT] ?: "/chat/completions",
            fallbackAiModelId = p[Keys.FALLBACK_AI_MODEL] ?: "",
            fallbackAiTimeoutSec = p[Keys.FALLBACK_AI_TIMEOUT] ?: 30,
            fallbackAiTemperature = p[Keys.FALLBACK_AI_TEMP] ?: 0.2f,
            fallbackAiMaxTokens = p[Keys.FALLBACK_AI_MAX_TOKENS] ?: 1024,
            hadithIncludeTranslations = p[Keys.HADITH_INCLUDE_TR] ?: true,
            hijriOffsetDays = (p[Keys.HIJRI_OFFSET_DAYS] ?: 0).coerceIn(-2, 2),
            aiSourceQuran = p[Keys.AI_SRC_QURAN] ?: true,
            aiSourceHadith = p[Keys.AI_SRC_HADITH] ?: true,
            aiSourceLibrary = p[Keys.AI_SRC_LIBRARY] ?: true,
            tasbihVibrate = p[Keys.TASBIH_VIBRATE] ?: true,
            quizBestScore = p[Keys.QUIZ_BEST_SCORE] ?: 0,
            preRemindFajr = p[Keys.PRE_REMIND_FAJR] ?: true,
            preRemindDhuhr = p[Keys.PRE_REMIND_DHUHR] ?: true,
            preRemindAsr = p[Keys.PRE_REMIND_ASR] ?: true,
            preRemindMaghrib = p[Keys.PRE_REMIND_MAGHRIB] ?: true,
            preRemindIsha = p[Keys.PRE_REMIND_ISHA] ?: true,
            prayerSoundMode = p[Keys.PRAYER_SOUND_MODE] ?: "default",
            prayerVibrate = p[Keys.PRAYER_VIBRATE] ?: true,
            eventRemindRamadan = p[Keys.EVT_RAMADAN] ?: true,
            eventRemindSuhurIftar = p[Keys.EVT_SUHUR_IFTAR] ?: false,
            eventRemindEid = p[Keys.EVT_EID] ?: true,
            eventRemindArafatAshura = p[Keys.EVT_ARAFAT_ASHURA] ?: true,
            eventRemindFastingDays = p[Keys.EVT_FASTING] ?: false,
            homeShowPrayers = p[Keys.HOME_SHOW_PRAYERS] ?: true,
            homeShowContinue = p[Keys.HOME_SHOW_CONTINUE] ?: true,
            homeShowPodcast = p[Keys.HOME_SHOW_PODCAST] ?: true,
            homeShowReciter = p[Keys.HOME_SHOW_RECITER] ?: true,
            homeShowTools = p[Keys.HOME_SHOW_TOOLS] ?: true,
            homeShowDiscovery = p[Keys.HOME_SHOW_DISCOVERY] ?: true,
            homeShowHadith = p[Keys.HOME_SHOW_HADITH] ?: true,
            homeShowDua = p[Keys.HOME_SHOW_DUA] ?: true,
            ayahSpacingDp = p[Keys.AYAH_SPACING_DP] ?: 12f,
            aiConnectionsJson = p[Keys.AI_CONNECTIONS_JSON] ?: "",
            activeAiConnectionId = p[Keys.AI_ACTIVE_ID] ?: "",
            backupAiConnectionId = p[Keys.AI_BACKUP_ID] ?: "",
            aiAutoFailover = p[Keys.AI_AUTO_FAILOVER] ?: true,
            aiExternalConsentAccepted = p[Keys.AI_EXTERNAL_CONSENT] ?: false,
            favoriteRadioIds = p[Keys.FAVORITE_RADIO_IDS]
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.toSet()
                ?: emptySet(),
            onboardingCompleted = p[Keys.ONBOARDING_DONE] ?: false,
            previousThemePaletteKey = p[Keys.PREV_THEME_PALETTE] ?: ThemePalette.CORDOBA_GOLD.key,
            floatingMenuEnabled = p[Keys.FLOATING_MENU_ENABLED] ?: true,
            floatingMenuShortcuts = p[Keys.FLOATING_MENU_SHORTCUTS]
                ?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet()
                ?.takeIf { it.isNotEmpty() }
                ?: setOf("faqih", "search", "quran", "adhkar", "tasbih", "qibla", "prayers", "settings"),
            quietModeEnabled = p[Keys.QUIET_MODE_ENABLED] ?: false,
            quietModeDurationMin = (p[Keys.QUIET_MODE_DURATION] ?: 20).coerceIn(5, 60),
            quietModeUseDnd = p[Keys.QUIET_MODE_DND] ?: true,
            quietModePrayers = p[Keys.QUIET_MODE_PRAYERS]
                ?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet()
                ?: setOf("FAJR", "DHUHR", "ASR", "MAGHRIB", "ISHA"),
            autoAdhkarMorning = p[Keys.AUTO_ADHKAR_MORNING] ?: false,
            autoAdhkarEvening = p[Keys.AUTO_ADHKAR_EVENING] ?: false,
            autoQuranDaily = p[Keys.AUTO_QURAN_DAILY] ?: false,
            autoHifzReminder = p[Keys.AUTO_HIFZ_REMINDER] ?: false,
            autoFridayKahf = p[Keys.AUTO_FRIDAY_KAHF] ?: false,
            autoSleepReminder = p[Keys.AUTO_SLEEP_REMINDER] ?: false,
            hifzReviewJson = p[Keys.HIFZ_REVIEW_JSON] ?: "",
            hifzDailyGoalAyahs = (p[Keys.HIFZ_DAILY_GOAL] ?: 5).coerceIn(1, 50),
            quranRepeatTarget = (p[Keys.QURAN_REPEAT_TARGET] ?: 1).coerceIn(0, 100), // 0 = infinite
            quranRepeatPauseSec = (p[Keys.QURAN_REPEAT_PAUSE] ?: 0).coerceIn(0, 15),
            ttsArabicVoiceName = p[Keys.TTS_ARABIC_VOICE] ?: "",
            ttsSpeechRate = (p[Keys.TTS_SPEECH_RATE] ?: 0.95f).coerceIn(0.6f, 1.5f),
            seenTutorials = p[Keys.SEEN_TUTORIALS]
                ?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet()
                ?: emptySet(),
            homeLayoutPreset = p[Keys.HOME_LAYOUT_PRESET] ?: "complete",
            homeCardOrderCsv = p[Keys.HOME_CARD_ORDER] ?: "",
            homeShowHifz = p[Keys.HOME_SHOW_HIFZ] ?: true,
            homeShowFaqih = p[Keys.HOME_SHOW_FAQIH] ?: true,
            homeShowEvents = p[Keys.HOME_SHOW_EVENTS] ?: true,
            dailyPrayersChecked = if (p[Keys.DAILY_PRAYERS_DATE] == currentIsoDate()) {
                p[Keys.DAILY_PRAYERS_SET]?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet() ?: emptySet()
            } else emptySet(),
            dailyTasksChecked = if (p[Keys.DAILY_TASKS_DATE] == currentIsoDate()) {
                p[Keys.DAILY_TASKS_SET]?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet() ?: emptySet()
            } else emptySet(),
            favoriteHadithIds = p[Keys.FAVORITE_HADITH_IDS]?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet() ?: emptySet(),
            zakatHistoryJson = p[Keys.ZAKAT_HISTORY_JSON] ?: "",
            completedLearningSteps = p[Keys.COMPLETED_LEARNING_STEPS]?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet() ?: emptySet(),
            widgetOpacityPercent = (p[Keys.WIDGET_OPACITY_PERCENT] ?: 45).coerceIn(10, 95),
            widgetThemeKey = p[Keys.WIDGET_THEME_KEY] ?: "emerald_glass",
            widgetAnimatedMotifs = p[Keys.WIDGET_ANIMATED_MOTIFS] ?: true,
            widgetShowCountdownSeconds = p[Keys.WIDGET_SHOW_COUNTDOWN_SECONDS] ?: true,
            widgetHighContrast = p[Keys.WIDGET_HIGH_CONTRAST] ?: false,
            widgetTextScale = (p[Keys.WIDGET_TEXT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.4f),
            useArabicIndicNumerals = p[Keys.USE_ARABIC_INDIC_NUMERALS] ?: false,
            muteAllNotifications = p[Keys.MUTE_ALL_NOTIFICATIONS] ?: false,
            khatmaWirdPages = (p[Keys.KHATMA_WIRD_PAGES] ?: 20).coerceIn(1, 100),
            khatmaCompletedWirds = (p[Keys.KHATMA_COMPLETED_WIRDS] ?: 0).coerceAtLeast(0),
            khatmaTotalSeconds = (p[Keys.KHATMA_TOTAL_SECONDS] ?: 0L).coerceAtLeast(0L),
            khatmaReminderHour = (p[Keys.KHATMA_REMINDER_HOUR] ?: 9).coerceIn(0, 23),
            khatmaReminderMin = (p[Keys.KHATMA_REMINDER_MIN] ?: 0).coerceIn(0, 59),
            floatingNotifEnabled = p[Keys.FLOATING_NOTIF_ENABLED] ?: true,
            floatingNotifSoundEnabled = p[Keys.FLOATING_NOTIF_SOUND_ENABLED] ?: true,
            floatingNotifSoundStyle = p[Keys.FLOATING_NOTIF_SOUND_STYLE] ?: "soft_chime",
            mushafDarkInkStyle = p[Keys.MUSHAF_DARK_INK_STYLE] ?: false,
            mushafKeepScreenOn = p[Keys.MUSHAF_KEEP_SCREEN_ON] ?: true,
            hasOpenedQuranOnce = p[Keys.HAS_OPENED_QURAN_ONCE] ?: false,
            recentQuickRoutesCsv = p[Keys.RECENT_QUICK_ROUTES_CSV] ?: "",
            useCustomLocation = p[Keys.USE_CUSTOM_LOCATION] ?: false,
            customCountryCode = p[Keys.CUSTOM_COUNTRY_CODE] ?: "SA",
            customRegionName = p[Keys.CUSTOM_REGION_NAME] ?: "",
            customCityName = p[Keys.CUSTOM_CITY_NAME] ?: "",
            customCityNameAr = p[Keys.CUSTOM_CITY_NAME_AR] ?: "",
            customLat = p[Keys.CUSTOM_LAT]?.toDoubleOrNull() ?: 21.4225,
            customLng = p[Keys.CUSTOM_LNG]?.toDoubleOrNull() ?: 39.8262,
            customTimeZoneId = p[Keys.CUSTOM_TZ_ID] ?: "Asia/Riyadh",
            use24HourFormat = p[Keys.USE_24H_FORMAT] ?: true,
            prayerSource = p[Keys.PRAYER_SOURCE] ?: "local",
            alAdhanCachedDate = p[Keys.ALADHAN_CACHED_DATE] ?: "",
            alAdhanCachedJson = p[Keys.ALADHAN_CACHED_JSON] ?: "",
            homeMode = if (p[Keys.HOME_MODE] == "student") "student" else "normal",
            floatingMenuSide = if (p[Keys.FLOATING_MENU_SIDE] == "left") "left" else "right",
            floatingMenuVerticalBias = (p[Keys.FLOATING_MENU_VERTICAL_BIAS] ?: 0.0f).coerceIn(0f, 0.72f),
            floatingMenuShowModeSwitch = p[Keys.FLOATING_MENU_SHOW_MODE_SWITCH] ?: true,
            floatingMenuShowPrayerStrip = p[Keys.FLOATING_MENU_SHOW_PRAYER_STRIP] ?: true,
            floatingMenuShowLastRead = p[Keys.FLOATING_MENU_SHOW_LAST_READ] ?: true,
            floatingMenuShowAudioStrip = p[Keys.FLOATING_MENU_SHOW_AUDIO_STRIP] ?: true,
            floatingMenuAutoDim = p[Keys.FLOATING_MENU_AUTO_DIM] ?: true,
            favoriteAudioKeys = p[Keys.FAVORITE_AUDIO_KEYS]
                ?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet()
                ?: emptySet(),
            floatingAudioXFraction = (p[Keys.FLOATING_AUDIO_X_FRAC] ?: 0.0f).coerceIn(0f, 1f),
            floatingAudioYBias = (p[Keys.FLOATING_AUDIO_Y_BIAS] ?: 0.0f).coerceIn(0f, 0.72f),
            useExactAlarms = p[Keys.USE_EXACT_ALARMS] ?: true,
            smartFajrWakeEnabled = p[Keys.SMART_FAJR_WAKE_ENABLED] ?: false,
            smartFajrWakeMinutesBefore = (p[Keys.SMART_FAJR_WAKE_MIN] ?: 20).coerceIn(5, 90),
            smartLastThirdWakeEnabled = p[Keys.SMART_LAST_THIRD_ENABLED] ?: false,
            smartLastThirdOffsetMin = (p[Keys.SMART_LAST_THIRD_OFFSET] ?: 0).coerceIn(-45, 45),
            smartFastingMonThuEnabled = p[Keys.SMART_FASTING_MON_THU] ?: false,
            smartFridayKahfEnabled = p[Keys.SMART_FRIDAY_KAHF] ?: false,
            smartAlarmSoundMode = p[Keys.SMART_ALARM_SOUND_MODE]?.takeIf { it in setOf("alarm", "default", "silent") } ?: "alarm",
            customAlarmsJson = p[Keys.CUSTOM_ALARMS_JSON] ?: "",
            persistentPrayerNotifEnabled = p[Keys.PERSISTENT_PRAYER_NOTIF_ENABLED] ?: true,
            persistentPrayerNotifShowFollowing = p[Keys.PERSISTENT_PRAYER_NOTIF_SHOW_FOLLOWING] ?: true,
            persistentPrayerNotifShowCity = p[Keys.PERSISTENT_PRAYER_NOTIF_SHOW_CITY] ?: true,
            persistentPrayerNotifUseChronometer = p[Keys.PERSISTENT_PRAYER_NOTIF_USE_CHRONOMETER] ?: true,
            selectedMadhhabId = p[Keys.SELECTED_MADHHAB]?.takeIf {
                it == com.example.data.catalog.FiqhSchoolCatalog.DEFAULT_MADHHAB_ID ||
                    com.example.data.catalog.FiqhSchoolCatalog.byId(it) != null
            } ?: com.example.data.catalog.FiqhSchoolCatalog.DEFAULT_MADHHAB_ID,
            istighfarCount = if (p[Keys.ISTIGHFAR_DATE] == currentIsoDate()) {
                (p[Keys.ISTIGHFAR_COUNT] ?: 0).coerceAtLeast(0)
            } else 0,
            istighfarTarget = (p[Keys.ISTIGHFAR_TARGET] ?: 100).coerceIn(1, 10_000),
            istighfarPhraseIndex = (p[Keys.ISTIGHFAR_PHRASE] ?: 0).coerceAtLeast(0),
            adhanModeFajr = sanitizeAdhanMode(p[Keys.ADHAN_MODE_FAJR], p[Keys.ADHAN_FAJR] ?: true),
            adhanModeDhuhr = sanitizeAdhanMode(p[Keys.ADHAN_MODE_DHUHR], p[Keys.ADHAN_DHUHR] ?: true),
            adhanModeAsr = sanitizeAdhanMode(p[Keys.ADHAN_MODE_ASR], p[Keys.ADHAN_ASR] ?: true),
            adhanModeMaghrib = sanitizeAdhanMode(p[Keys.ADHAN_MODE_MAGHRIB], p[Keys.ADHAN_MAGHRIB] ?: true),
            adhanModeIsha = sanitizeAdhanMode(p[Keys.ADHAN_MODE_ISHA], p[Keys.ADHAN_ISHA] ?: true),
            customAdhanFilePath = p[Keys.CUSTOM_ADHAN_FILE_PATH] ?: "",
            customAdhanDisplayName = p[Keys.CUSTOM_ADHAN_DISPLAY_NAME] ?: "",
            favoriteDhikrIds = p[Keys.FAVORITE_DHIKR_IDS]
                ?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet()
                ?: emptySet(),
            istighfarHistoryJson = p[Keys.ISTIGHFAR_HISTORY_JSON] ?: "",
            showTransliterationInDhikr = p[Keys.SHOW_TRANSLITERATION_DHIKR] ?: false,
            autoIstighfarReminder = p[Keys.AUTO_ISTIGHFAR_REMINDER] ?: false,
            audioPlaylistsJson = p[Keys.AUDIO_PLAYLISTS_JSON] ?: "",
            lastAudioSurah = p[Keys.LAST_AUDIO_SURAH] ?: 0,
            lastAudioReciterId = p[Keys.LAST_AUDIO_RECITER_ID] ?: "",
            lastAudioPositionMs = p[Keys.LAST_AUDIO_POSITION_MS] ?: 0L,
            aiProfileId = p[Keys.AI_PROFILE_ID] ?: "faqih",
            aiPersonality = p[Keys.AI_PERSONALITY] ?: "calm",
            aiTone = p[Keys.AI_TONE] ?: "neutral",
            aiDepth = p[Keys.AI_DEPTH] ?: "standard",
            geminiTtsModel = p[Keys.GEMINI_TTS_MODEL] ?: "gemini-3.8-flash-tts",
            geminiSttModel = p[Keys.GEMINI_STT_MODEL] ?: "gemini-transcribe-live-1",
            geminiVoiceName = p[Keys.GEMINI_VOICE_NAME] ?: "Charon",
            hadithNotesJson = p[Keys.HADITH_NOTES_JSON] ?: "",
            autoSyncNearestMosque = p[Keys.AUTO_SYNC_NEAREST_MOSQUE] ?: true,
            nearestMosqueActive = p[Keys.NEAREST_MOSQUE_ACTIVE] ?: false,
            nearestMosqueName = p[Keys.NEAREST_MOSQUE_NAME] ?: "",
            nearestMosqueNameAr = p[Keys.NEAREST_MOSQUE_NAME_AR] ?: "",
            nearestMosqueLat = p[Keys.NEAREST_MOSQUE_LAT]?.toDoubleOrNull() ?: 0.0,
            nearestMosqueLng = p[Keys.NEAREST_MOSQUE_LNG]?.toDoubleOrNull() ?: 0.0,
            nearestMosqueDistanceMeters = p[Keys.NEAREST_MOSQUE_DIST_M] ?: -1,
            nearestMosqueUpdatedAtMs = p[Keys.NEAREST_MOSQUE_UPDATED_MS] ?: 0L,
            nearestMosqueAddress = p[Keys.NEAREST_MOSQUE_ADDRESS] ?: "",
            progressHistoryJson = p[Keys.PROGRESS_HISTORY_JSON] ?: "",
            readQuranStoryIds = p[Keys.READ_QURAN_STORY_IDS]
                ?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet()
                ?: emptySet(),
            ramadanStateJson = p[Keys.RAMADAN_STATE_JSON] ?: "",
            hajjUmrahStateJson = p[Keys.HAJJ_UMRAH_STATE_JSON] ?: "",
        )
    }

    suspend fun setLanguage(lang: AppLanguage) = context.dataStore.edit { it[Keys.LANGUAGE] = lang.code }
    suspend fun toggleFavoriteRadio(stationId: String) = context.dataStore.edit { p ->
        val current = p[Keys.FAVORITE_RADIO_IDS]
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.toMutableSet()
            ?: mutableSetOf()
        if (!current.add(stationId)) {
            current.remove(stationId)
        }
        p[Keys.FAVORITE_RADIO_IDS] = current.joinToString(",")
    }
    suspend fun setThemeMode(mode: ThemeMode) = context.dataStore.edit { it[Keys.THEME_MODE] = mode.key }
    suspend fun setThemePalette(palette: ThemePalette) = context.dataStore.edit { p ->
        val current = p[Keys.THEME_PALETTE] ?: ThemePalette.CORDOBA_GOLD.key
        if (current != palette.key) p[Keys.PREV_THEME_PALETTE] = current
        p[Keys.THEME_PALETTE] = palette.key
    }
    suspend fun setOnboardingCompleted(done: Boolean) = context.dataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    suspend fun setFloatingMenuEnabled(enabled: Boolean) = context.dataStore.edit { it[Keys.FLOATING_MENU_ENABLED] = enabled }
    suspend fun setFloatingMenuShortcuts(keys: Set<String>) = context.dataStore.edit {
        it[Keys.FLOATING_MENU_SHORTCUTS] = keys.joinToString(",")
    }
    suspend fun setFloatingMenuPosition(side: String, verticalBias: Float) = context.dataStore.edit {
        it[Keys.FLOATING_MENU_SIDE] = if (side == "left") "left" else "right"
        it[Keys.FLOATING_MENU_VERTICAL_BIAS] = verticalBias.coerceIn(0f, 0.72f)
    }
    suspend fun setFloatingMenuOption(optionKey: String, enabled: Boolean) = context.dataStore.edit { p ->
        when (optionKey) {
            "mode_switch" -> p[Keys.FLOATING_MENU_SHOW_MODE_SWITCH] = enabled
            "prayer_strip" -> p[Keys.FLOATING_MENU_SHOW_PRAYER_STRIP] = enabled
            "last_read" -> p[Keys.FLOATING_MENU_SHOW_LAST_READ] = enabled
            "audio_strip" -> p[Keys.FLOATING_MENU_SHOW_AUDIO_STRIP] = enabled
            "auto_dim" -> p[Keys.FLOATING_MENU_AUTO_DIM] = enabled
        }
    }
    suspend fun toggleFavoriteAudioKey(audioKey: String) = context.dataStore.edit { p ->
        val clean = audioKey.trim()
        if (clean.isEmpty()) return@edit
        val current = p[Keys.FAVORITE_AUDIO_KEYS]
            ?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.toMutableSet()
            ?: mutableSetOf()
        if (!current.add(clean)) current.remove(clean)
        p[Keys.FAVORITE_AUDIO_KEYS] = current.joinToString(",")
    }
    suspend fun setFloatingAudioPosition(xFraction: Float, yBias: Float) = context.dataStore.edit {
        it[Keys.FLOATING_AUDIO_X_FRAC] = xFraction.coerceIn(0f, 1f)
        it[Keys.FLOATING_AUDIO_Y_BIAS] = yBias.coerceIn(0f, 0.72f)
    }
    suspend fun setSmartAlarmConfig(
        useExactAlarms: Boolean? = null,
        fajrWakeEnabled: Boolean? = null,
        fajrWakeMinBefore: Int? = null,
        lastThirdEnabled: Boolean? = null,
        lastThirdOffsetMin: Int? = null,
        fastingMonThuEnabled: Boolean? = null,
        fridayKahfEnabled: Boolean? = null,
        soundMode: String? = null,
    ) = context.dataStore.edit { p ->
        useExactAlarms?.let { p[Keys.USE_EXACT_ALARMS] = it }
        fajrWakeEnabled?.let { p[Keys.SMART_FAJR_WAKE_ENABLED] = it }
        fajrWakeMinBefore?.let { p[Keys.SMART_FAJR_WAKE_MIN] = it.coerceIn(5, 90) }
        lastThirdEnabled?.let { p[Keys.SMART_LAST_THIRD_ENABLED] = it }
        lastThirdOffsetMin?.let { p[Keys.SMART_LAST_THIRD_OFFSET] = it.coerceIn(-45, 45) }
        fastingMonThuEnabled?.let { p[Keys.SMART_FASTING_MON_THU] = it }
        fridayKahfEnabled?.let { p[Keys.SMART_FRIDAY_KAHF] = it }
        soundMode?.takeIf { it in setOf("alarm", "default", "silent") }?.let { p[Keys.SMART_ALARM_SOUND_MODE] = it }
    }
    suspend fun setCustomAlarmsJson(json: String) = context.dataStore.edit {
        it[Keys.CUSTOM_ALARMS_JSON] = json
    }
    suspend fun setFloatingNotifEnabled(enabled: Boolean) = context.dataStore.edit {
        it[Keys.FLOATING_NOTIF_ENABLED] = enabled
    }
    suspend fun setFloatingNotifSoundEnabled(enabled: Boolean) = context.dataStore.edit {
        it[Keys.FLOATING_NOTIF_SOUND_ENABLED] = enabled
    }
    suspend fun setFloatingNotifSoundStyle(styleKey: String) = context.dataStore.edit {
        it[Keys.FLOATING_NOTIF_SOUND_STYLE] = styleKey
    }
    suspend fun setMushafDarkInkStyle(enabled: Boolean) = context.dataStore.edit {
        it[Keys.MUSHAF_DARK_INK_STYLE] = enabled
    }
    suspend fun setMushafKeepScreenOn(enabled: Boolean) = context.dataStore.edit {
        it[Keys.MUSHAF_KEEP_SCREEN_ON] = enabled
    }
    suspend fun recordRecentQuickRoute(route: String) = context.dataStore.edit { p ->
        val clean = route.trim()
        if (clean.isBlank()) return@edit
        val existing = p[Keys.RECENT_QUICK_ROUTES_CSV]
            ?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() && it != clean }
            ?: emptyList()
        p[Keys.RECENT_QUICK_ROUTES_CSV] = (listOf(clean) + existing).take(8).joinToString(",")
    }
    suspend fun setQuietModeConfig(
        enabled: Boolean? = null,
        durationMin: Int? = null,
        useDnd: Boolean? = null,
        prayers: Set<String>? = null,
    ) = context.dataStore.edit { p ->
        enabled?.let { p[Keys.QUIET_MODE_ENABLED] = it }
        durationMin?.let { p[Keys.QUIET_MODE_DURATION] = it.coerceIn(5, 60) }
        useDnd?.let { p[Keys.QUIET_MODE_DND] = it }
        prayers?.let { p[Keys.QUIET_MODE_PRAYERS] = it.joinToString(",") }
    }
    suspend fun setAutomationEnabled(key: String, enabled: Boolean) = context.dataStore.edit { p ->
        when (key) {
            "morning_adhkar" -> p[Keys.AUTO_ADHKAR_MORNING] = enabled
            "evening_adhkar" -> p[Keys.AUTO_ADHKAR_EVENING] = enabled
            "istighfar_daily" -> p[Keys.AUTO_ISTIGHFAR_REMINDER] = enabled
            "quran_daily" -> p[Keys.AUTO_QURAN_DAILY] = enabled
            "hifz_review" -> p[Keys.AUTO_HIFZ_REMINDER] = enabled
            "friday_kahf" -> p[Keys.AUTO_FRIDAY_KAHF] = enabled
            "sleep_reminder" -> p[Keys.AUTO_SLEEP_REMINDER] = enabled
        }
    }
    suspend fun saveHifzReviewJson(json: String) = context.dataStore.edit { it[Keys.HIFZ_REVIEW_JSON] = json }
    suspend fun setHifzDailyGoalAyahs(goal: Int) = context.dataStore.edit { it[Keys.HIFZ_DAILY_GOAL] = goal.coerceIn(1, 50) }
    suspend fun setQuranRepeat(target: Int, pauseSec: Int) = context.dataStore.edit { p ->
        p[Keys.QURAN_REPEAT_TARGET] = target.coerceIn(0, 100)
        p[Keys.QURAN_REPEAT_PAUSE] = pauseSec.coerceIn(0, 15)
    }
    suspend fun setTtsPreferences(voiceName: String, rate: Float) = context.dataStore.edit { p ->
        p[Keys.TTS_ARABIC_VOICE] = voiceName
        p[Keys.TTS_SPEECH_RATE] = rate.coerceIn(0.6f, 1.5f)
    }
    suspend fun markTutorialSeen(moduleId: String) = context.dataStore.edit { p ->
        val current = p[Keys.SEEN_TUTORIALS]?.split(",")?.filter { it.isNotBlank() }?.toMutableSet() ?: mutableSetOf()
        current.add(moduleId)
        p[Keys.SEEN_TUTORIALS] = current.joinToString(",")
    }
    suspend fun resetSeenTutorials() = context.dataStore.edit { it[Keys.SEEN_TUTORIALS] = "" }
    suspend fun setAsrJuristic(juristicId: String) = context.dataStore.edit { it[Keys.ASR_JURISTIC] = juristicId }
    suspend fun setMushafModeEnabled(enabled: Boolean) = context.dataStore.edit { it[Keys.MUSHAF_MODE] = enabled }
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
        p[Keys.PROGRESS_HISTORY_JSON] = com.example.domain.ProgressHistoryCodec.upsertQuranPages(
            rawJson = p[Keys.PROGRESS_HISTORY_JSON].orEmpty(),
            isoDate = today,
            pagesToday = todaySet.size,
        )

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
    suspend fun setCity(cityId: String) = context.dataStore.edit {
        it[Keys.CITY_ID] = cityId
        it[Keys.USE_CUSTOM_LOCATION] = false
        it[Keys.NEAREST_MOSQUE_ACTIVE] = false
    }
    suspend fun setCustomLocation(
        countryCode: String,
        regionName: String,
        cityNameLatin: String,
        cityNameAr: String,
        lat: Double,
        lng: Double,
        timeZoneId: String,
        autoApplyConfig: Boolean = true,
        methodId: String? = null,
        asrJuristic: String? = null,
        use24Hour: Boolean? = null,
    ) = context.dataStore.edit { p ->
        p[Keys.USE_CUSTOM_LOCATION] = true
        p[Keys.NEAREST_MOSQUE_ACTIVE] = false
        p[Keys.CUSTOM_COUNTRY_CODE] = countryCode.uppercase(java.util.Locale.ROOT)
        p[Keys.CUSTOM_REGION_NAME] = regionName
        p[Keys.CUSTOM_CITY_NAME] = cityNameLatin
        p[Keys.CUSTOM_CITY_NAME_AR] = cityNameAr
        p[Keys.CUSTOM_LAT] = lat.toString()
        p[Keys.CUSTOM_LNG] = lng.toString()
        p[Keys.CUSTOM_TZ_ID] = timeZoneId
        if (autoApplyConfig) {
            methodId?.let { p[Keys.CALC_METHOD] = it }
            asrJuristic?.let { p[Keys.ASR_JURISTIC] = it }
            use24Hour?.let { p[Keys.USE_24H_FORMAT] = it }
        }
    }
    suspend fun setAutoSyncNearestMosque(enabled: Boolean) = context.dataStore.edit { p ->
        p[Keys.AUTO_SYNC_NEAREST_MOSQUE] = enabled
        if (!enabled) {
            p[Keys.NEAREST_MOSQUE_ACTIVE] = false
        }
    }
    suspend fun saveNearestMosque(
        name: String,
        nameAr: String,
        latitude: Double,
        longitude: Double,
        distanceMeters: Int,
        address: String = "",
        updatedAtMs: Long = System.currentTimeMillis(),
    ) = context.dataStore.edit { p ->
        p[Keys.AUTO_SYNC_NEAREST_MOSQUE] = true
        p[Keys.NEAREST_MOSQUE_ACTIVE] = true
        p[Keys.NEAREST_MOSQUE_NAME] = name
        p[Keys.NEAREST_MOSQUE_NAME_AR] = nameAr
        p[Keys.NEAREST_MOSQUE_LAT] = latitude.toString()
        p[Keys.NEAREST_MOSQUE_LNG] = longitude.toString()
        p[Keys.NEAREST_MOSQUE_DIST_M] = distanceMeters.coerceAtLeast(0)
        p[Keys.NEAREST_MOSQUE_UPDATED_MS] = updatedAtMs
        p[Keys.NEAREST_MOSQUE_ADDRESS] = address
    }
    suspend fun clearNearestMosque() = context.dataStore.edit { p ->
        p[Keys.NEAREST_MOSQUE_ACTIVE] = false
        p[Keys.NEAREST_MOSQUE_NAME] = ""
        p[Keys.NEAREST_MOSQUE_NAME_AR] = ""
        p[Keys.NEAREST_MOSQUE_DIST_M] = -1
        p[Keys.NEAREST_MOSQUE_UPDATED_MS] = 0L
        p[Keys.NEAREST_MOSQUE_ADDRESS] = ""
    }
    suspend fun setUse24HourFormat(use24h: Boolean) = context.dataStore.edit { it[Keys.USE_24H_FORMAT] = use24h }
    suspend fun setPrayerSource(source: String) = context.dataStore.edit {
        it[Keys.PRAYER_SOURCE] = if (source == "aladhan") "aladhan" else "local"
    }
    suspend fun setHomeMode(mode: String) = context.dataStore.edit {
        it[Keys.HOME_MODE] = if (mode == "student") "student" else "normal"
    }
    suspend fun setAlAdhanCache(isoDate: String, rawJson: String) = context.dataStore.edit {
        it[Keys.ALADHAN_CACHED_DATE] = isoDate
        it[Keys.ALADHAN_CACHED_JSON] = rawJson
    }
    suspend fun clearAlAdhanCache() = context.dataStore.edit {
        it[Keys.ALADHAN_CACHED_DATE] = ""
        it[Keys.ALADHAN_CACHED_JSON] = ""
    }
    suspend fun setCalculationMethod(methodId: String) = context.dataStore.edit { it[Keys.CALC_METHOD] = methodId }
    suspend fun setHighLatitudeRule(ruleId: String) = context.dataStore.edit {
        it[Keys.HIGH_LATITUDE_RULE] = com.example.domain.HighLatitudeRule.fromId(ruleId).id
    }
    suspend fun setSelectedMadhhab(madhhabId: String) = context.dataStore.edit {
        val valid = if (com.example.data.catalog.FiqhSchoolCatalog.byId(madhhabId) != null) {
            madhhabId
        } else {
            com.example.data.catalog.FiqhSchoolCatalog.DEFAULT_MADHHAB_ID
        }
        it[Keys.SELECTED_MADHHAB] = valid
    }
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
    suspend fun setPreReminderMinutes(min: Int) = context.dataStore.edit { it[Keys.PRE_REMINDER] = min.coerceIn(0, 120) }
    suspend fun setPrayerPreReminderEnabled(prayer: com.example.domain.PrayerName, enabled: Boolean) = context.dataStore.edit { p ->
        when (prayer) {
            com.example.domain.PrayerName.FAJR -> p[Keys.PRE_REMIND_FAJR] = enabled
            com.example.domain.PrayerName.DHUHR -> p[Keys.PRE_REMIND_DHUHR] = enabled
            com.example.domain.PrayerName.ASR -> p[Keys.PRE_REMIND_ASR] = enabled
            com.example.domain.PrayerName.MAGHRIB -> p[Keys.PRE_REMIND_MAGHRIB] = enabled
            com.example.domain.PrayerName.ISHA -> p[Keys.PRE_REMIND_ISHA] = enabled
            else -> Unit
        }
    }
    suspend fun setPrayerSoundMode(mode: String) = context.dataStore.edit { it[Keys.PRAYER_SOUND_MODE] = mode }
    suspend fun setPrayerVibrate(enabled: Boolean) = context.dataStore.edit { it[Keys.PRAYER_VIBRATE] = enabled }
    suspend fun setEventReminders(
        ramadan: Boolean? = null,
        suhurIftar: Boolean? = null,
        eid: Boolean? = null,
        arafatAshura: Boolean? = null,
        fastingDays: Boolean? = null,
    ) = context.dataStore.edit { p ->
        ramadan?.let { p[Keys.EVT_RAMADAN] = it }
        suhurIftar?.let { p[Keys.EVT_SUHUR_IFTAR] = it }
        eid?.let { p[Keys.EVT_EID] = it }
        arafatAshura?.let { p[Keys.EVT_ARAFAT_ASHURA] = it }
        fastingDays?.let { p[Keys.EVT_FASTING] = it }
    }
    suspend fun setPrayerAdhanMode(prayer: com.example.domain.PrayerName, mode: String) = context.dataStore.edit { p ->
        val safe = if (mode in VALID_ADHAN_MODES) mode else "full"
        when (prayer) {
            com.example.domain.PrayerName.FAJR -> {
                p[Keys.ADHAN_MODE_FAJR] = safe
                p[Keys.ADHAN_FAJR] = true
            }
            com.example.domain.PrayerName.DHUHR -> {
                p[Keys.ADHAN_MODE_DHUHR] = safe
                p[Keys.ADHAN_DHUHR] = true
            }
            com.example.domain.PrayerName.ASR -> {
                p[Keys.ADHAN_MODE_ASR] = safe
                p[Keys.ADHAN_ASR] = true
            }
            com.example.domain.PrayerName.MAGHRIB -> {
                p[Keys.ADHAN_MODE_MAGHRIB] = safe
                p[Keys.ADHAN_MAGHRIB] = true
            }
            com.example.domain.PrayerName.ISHA -> {
                p[Keys.ADHAN_MODE_ISHA] = safe
                p[Keys.ADHAN_ISHA] = true
            }
            else -> Unit
        }
    }
    suspend fun setCustomAdhanAudio(filePath: String, displayName: String) = context.dataStore.edit { p ->
        p[Keys.CUSTOM_ADHAN_FILE_PATH] = filePath
        p[Keys.CUSTOM_ADHAN_DISPLAY_NAME] = displayName
        if (filePath.isNotBlank()) {
            p[Keys.MUEZZIN_ID] = com.example.data.catalog.MuezzinCatalog.USER_IMPORTED_ID
        } else if (p[Keys.MUEZZIN_ID] == com.example.data.catalog.MuezzinCatalog.USER_IMPORTED_ID) {
            p[Keys.MUEZZIN_ID] = com.example.data.catalog.MuezzinCatalog.DEFAULT_MUEZZIN_ID
        }
    }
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
        val today = currentIsoDate()
        val safeCount = count.coerceAtLeast(0)
        it[Keys.TASBIH_COUNT] = safeCount
        it[Keys.TASBIH_TARGET] = target
        it[Keys.TASBIH_PHRASE] = phraseIndex
        it[Keys.PROGRESS_HISTORY_JSON] = com.example.domain.ProgressHistoryCodec.upsertTasbihCount(
            rawJson = it[Keys.PROGRESS_HISTORY_JSON].orEmpty(),
            isoDate = today,
            count = safeCount,
        )
    }
    suspend fun saveIstighfar(count: Int, target: Int, phraseIndex: Int) = context.dataStore.edit {
        val safeCount = count.coerceAtLeast(0)
        val safeTarget = target.coerceIn(1, 10_000)
        val today = currentIsoDate()
        it[Keys.ISTIGHFAR_COUNT] = safeCount
        it[Keys.ISTIGHFAR_TARGET] = safeTarget
        it[Keys.ISTIGHFAR_PHRASE] = phraseIndex.coerceAtLeast(0)
        it[Keys.ISTIGHFAR_DATE] = today
        it[Keys.ISTIGHFAR_HISTORY_JSON] = com.example.data.catalog.IstighfarHistoryCodec.upsertToday(
            rawJson = it[Keys.ISTIGHFAR_HISTORY_JSON].orEmpty(),
            isoDate = today,
            count = safeCount,
            target = safeTarget,
        )
    }
    suspend fun toggleFavoriteDhikr(id: String) = context.dataStore.edit { p ->
        val clean = id.trim()
        if (clean.isEmpty()) return@edit
        val current = p[Keys.FAVORITE_DHIKR_IDS]
            ?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.toMutableSet()
            ?: mutableSetOf()
        if (!current.add(clean)) current.remove(clean)
        p[Keys.FAVORITE_DHIKR_IDS] = current.joinToString(",")
    }
    suspend fun setShowTransliterationInDhikr(show: Boolean) = context.dataStore.edit {
        it[Keys.SHOW_TRANSLITERATION_DHIKR] = show
    }
    suspend fun clearIstighfarHistory() = context.dataStore.edit {
        it[Keys.ISTIGHFAR_HISTORY_JSON] = ""
    }
    suspend fun saveAudioPlaylistsJson(json: String) = context.dataStore.edit {
        it[Keys.AUDIO_PLAYLISTS_JSON] = json
    }
    suspend fun saveAudioResume(surahNumber: Int, reciterId: String, positionMs: Long) = context.dataStore.edit {
        it[Keys.LAST_AUDIO_SURAH] = surahNumber.coerceIn(0, 114)
        it[Keys.LAST_AUDIO_RECITER_ID] = reciterId
        it[Keys.LAST_AUDIO_POSITION_MS] = positionMs.coerceAtLeast(0L)
    }
    suspend fun setAlFaqihPreferences(
        profileId: String? = null,
        personality: String? = null,
        tone: String? = null,
        depth: String? = null,
        ttsModel: String? = null,
        sttModel: String? = null,
        voiceName: String? = null,
    ) = context.dataStore.edit { p ->
        profileId?.let { p[Keys.AI_PROFILE_ID] = it }
        personality?.let { p[Keys.AI_PERSONALITY] = it }
        tone?.let { p[Keys.AI_TONE] = it }
        depth?.let { p[Keys.AI_DEPTH] = it }
        ttsModel?.let { p[Keys.GEMINI_TTS_MODEL] = it }
        sttModel?.let { p[Keys.GEMINI_STT_MODEL] = it }
        voiceName?.let { p[Keys.GEMINI_VOICE_NAME] = it }
    }
    suspend fun setActiveRiwaya(riwayaId: String) = context.dataStore.edit { it[Keys.ACTIVE_RIWAYA] = riwayaId }
    suspend fun setReaderOrientation(mode: String) = context.dataStore.edit { it[Keys.READER_ORIENTATION] = mode }
    suspend fun setHadithIncludeTranslations(include: Boolean) = context.dataStore.edit { it[Keys.HADITH_INCLUDE_TR] = include }
    suspend fun setHijriOffsetDays(days: Int) = context.dataStore.edit { it[Keys.HIJRI_OFFSET_DAYS] = days.coerceIn(-2, 2) }
    suspend fun setAiSourceFilters(quran: Boolean, hadith: Boolean, library: Boolean) = context.dataStore.edit {
        it[Keys.AI_SRC_QURAN] = quran
        it[Keys.AI_SRC_HADITH] = hadith
        it[Keys.AI_SRC_LIBRARY] = library
    }
    suspend fun setTasbihVibrate(enabled: Boolean) = context.dataStore.edit { it[Keys.TASBIH_VIBRATE] = enabled }
    suspend fun updateQuizBestScore(score: Int) = context.dataStore.edit {
        val current = it[Keys.QUIZ_BEST_SCORE] ?: 0
        if (score > current) it[Keys.QUIZ_BEST_SCORE] = score
    }

    suspend fun saveAiProviderProfile(profile: com.example.ai.AiProviderProfile) = context.dataStore.edit { p ->
        if (profile.slot == com.example.ai.ApiKeyStore.SLOT_FALLBACK) {
            p[Keys.FALLBACK_AI_ENABLED] = profile.enabled
            p[Keys.FALLBACK_AI_TYPE] = profile.type.key
            p[Keys.FALLBACK_AI_NAME] = profile.name
            p[Keys.FALLBACK_AI_BASE_URL] = profile.baseUrl
            p[Keys.FALLBACK_AI_ENDPOINT] = profile.endpointPath
            p[Keys.FALLBACK_AI_MODEL] = profile.modelId
            p[Keys.FALLBACK_AI_TIMEOUT] = profile.timeoutSeconds.coerceIn(5, 120)
            p[Keys.FALLBACK_AI_TEMP] = profile.temperature.coerceIn(0f, 2f)
            p[Keys.FALLBACK_AI_MAX_TOKENS] = profile.maxTokens.coerceIn(64, 8192)
        } else {
            p[Keys.PRIMARY_AI_ENABLED] = profile.enabled
            p[Keys.PRIMARY_AI_TYPE] = profile.type.key
            p[Keys.PRIMARY_AI_NAME] = profile.name
            p[Keys.PRIMARY_AI_BASE_URL] = profile.baseUrl
            p[Keys.PRIMARY_AI_ENDPOINT] = profile.endpointPath
            p[Keys.PRIMARY_AI_MODEL] = profile.modelId
            p[Keys.PRIMARY_AI_TIMEOUT] = profile.timeoutSeconds.coerceIn(5, 120)
            p[Keys.PRIMARY_AI_TEMP] = profile.temperature.coerceIn(0f, 2f)
            p[Keys.PRIMARY_AI_MAX_TOKENS] = profile.maxTokens.coerceIn(64, 8192)
        }
    }

    suspend fun setHomeCardVisibility(key: String, visible: Boolean) = context.dataStore.edit { p ->
        when (key) {
            "prayers" -> p[Keys.HOME_SHOW_PRAYERS] = visible
            "continue" -> p[Keys.HOME_SHOW_CONTINUE] = visible
            "hifz" -> p[Keys.HOME_SHOW_HIFZ] = visible
            "faqih" -> p[Keys.HOME_SHOW_FAQIH] = visible
            "podcast" -> p[Keys.HOME_SHOW_PODCAST] = visible
            "reciter" -> p[Keys.HOME_SHOW_RECITER] = visible
            "tools" -> p[Keys.HOME_SHOW_TOOLS] = visible
            "events" -> p[Keys.HOME_SHOW_EVENTS] = visible
            "discovery" -> p[Keys.HOME_SHOW_DISCOVERY] = visible
            "hadith" -> p[Keys.HOME_SHOW_HADITH] = visible
            "dua" -> p[Keys.HOME_SHOW_DUA] = visible
        }
        p[Keys.HOME_LAYOUT_PRESET] = "custom"
    }

    suspend fun setHomeLayoutPreset(preset: com.example.domain.HomeLayoutPreset) = context.dataStore.edit { p ->
        p[Keys.HOME_LAYOUT_PRESET] = preset.key
        if (preset != com.example.domain.HomeLayoutPreset.CUSTOM) {
            val visible = if (preset == com.example.domain.HomeLayoutPreset.MINIMAL) {
                com.example.domain.HomeDashboardModel.minimalVisibleKeys
            } else {
                com.example.domain.HomeDashboardModel.completeVisibleKeys
            }
            p[Keys.HOME_SHOW_PRAYERS] = "prayers" in visible
            p[Keys.HOME_SHOW_CONTINUE] = "continue" in visible
            p[Keys.HOME_SHOW_HIFZ] = "hifz" in visible
            p[Keys.HOME_SHOW_FAQIH] = "faqih" in visible
            p[Keys.HOME_SHOW_PODCAST] = "podcast" in visible
            p[Keys.HOME_SHOW_RECITER] = "reciter" in visible
            p[Keys.HOME_SHOW_TOOLS] = "tools" in visible
            p[Keys.HOME_SHOW_EVENTS] = "events" in visible
            p[Keys.HOME_SHOW_DISCOVERY] = "discovery" in visible
            p[Keys.HOME_SHOW_HADITH] = "hadith" in visible
            p[Keys.HOME_SHOW_DUA] = "dua" in visible
        }
    }

    suspend fun saveHomeCardOrder(orderCsv: String) = context.dataStore.edit { p ->
        p[Keys.HOME_CARD_ORDER] = orderCsv
        p[Keys.HOME_LAYOUT_PRESET] = "custom"
    }

    suspend fun toggleDailyPrayerChecked(prayerKey: String) = context.dataStore.edit { p ->
        val today = currentIsoDate()
        val current = if (p[Keys.DAILY_PRAYERS_DATE] == today) {
            p[Keys.DAILY_PRAYERS_SET]?.split(",")?.filter { it.isNotBlank() }?.toMutableSet() ?: mutableSetOf()
        } else mutableSetOf()
        if (!current.add(prayerKey)) current.remove(prayerKey)
        p[Keys.DAILY_PRAYERS_DATE] = today
        p[Keys.DAILY_PRAYERS_SET] = current.joinToString(",")
        p[Keys.PROGRESS_HISTORY_JSON] = com.example.domain.ProgressHistoryCodec.upsertPrayerSet(
            rawJson = p[Keys.PROGRESS_HISTORY_JSON].orEmpty(),
            isoDate = today,
            prayers = current,
        )
    }

    suspend fun setPrayerForDate(isoDate: String, prayerKey: String, checked: Boolean) = context.dataStore.edit { p ->
        val cleanDate = isoDate.trim()
        val cleanKey = prayerKey.trim().uppercase(java.util.Locale.ROOT)
        if (cleanDate.isBlank() || cleanKey !in com.example.domain.ProgressHistoryCodec.FIVE_PRAYERS) return@edit
        val existingEntries = com.example.domain.ProgressHistoryCodec.decode(p[Keys.PROGRESS_HISTORY_JSON].orEmpty())
        val existingSet = existingEntries.firstOrNull { it.isoDate == cleanDate }?.prayersDone?.toMutableSet() ?: mutableSetOf()
        val today = currentIsoDate()
        if (cleanDate == today && p[Keys.DAILY_PRAYERS_DATE] == today) {
            p[Keys.DAILY_PRAYERS_SET]?.split(",")?.filter { it.isNotBlank() }?.forEach {
                existingSet.add(it.uppercase(java.util.Locale.ROOT))
            }
        }
        if (checked) existingSet.add(cleanKey) else existingSet.remove(cleanKey)
        p[Keys.PROGRESS_HISTORY_JSON] = com.example.domain.ProgressHistoryCodec.upsertPrayerSet(
            rawJson = p[Keys.PROGRESS_HISTORY_JSON].orEmpty(),
            isoDate = cleanDate,
            prayers = existingSet,
        )
        if (cleanDate == today) {
            p[Keys.DAILY_PRAYERS_DATE] = today
            p[Keys.DAILY_PRAYERS_SET] = existingSet.joinToString(",")
        }
    }

    suspend fun setDailyDhikrTarget(target: Int) = context.dataStore.edit { p ->
        val safeTarget = target.coerceIn(1, 10_000)
        p[Keys.ISTIGHFAR_TARGET] = safeTarget
        val today = currentIsoDate()
        val currentCount = if (p[Keys.ISTIGHFAR_DATE] == today) (p[Keys.ISTIGHFAR_COUNT] ?: 0) else 0
        p[Keys.ISTIGHFAR_HISTORY_JSON] = com.example.data.catalog.IstighfarHistoryCodec.upsertToday(
            rawJson = p[Keys.ISTIGHFAR_HISTORY_JSON].orEmpty(),
            isoDate = today,
            count = currentCount,
            target = safeTarget,
        )
    }

    suspend fun saveRamadanStateJson(json: String) = context.dataStore.edit { p ->
        p[Keys.RAMADAN_STATE_JSON] = json
    }

    suspend fun saveHajjUmrahStateJson(json: String) = context.dataStore.edit { p ->
        p[Keys.HAJJ_UMRAH_STATE_JSON] = json
    }

    suspend fun recordQuranStoryRead(storyId: String) = context.dataStore.edit { p ->
        val clean = storyId.trim()
        if (clean.isBlank()) return@edit
        val today = currentIsoDate()
        val current = p[Keys.READ_QURAN_STORY_IDS]
            ?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.toMutableSet()
            ?: mutableSetOf()
        current.add(clean)
        p[Keys.READ_QURAN_STORY_IDS] = current.joinToString(",")
        p[Keys.PROGRESS_HISTORY_JSON] = com.example.domain.ProgressHistoryCodec.recordStoryRead(
            rawJson = p[Keys.PROGRESS_HISTORY_JSON].orEmpty(),
            isoDate = today,
            storyId = clean,
        )
    }

    suspend fun toggleDailyTaskChecked(taskKey: String) = context.dataStore.edit { p ->
        val today = currentIsoDate()
        val current = if (p[Keys.DAILY_TASKS_DATE] == today) {
            p[Keys.DAILY_TASKS_SET]?.split(",")?.filter { it.isNotBlank() }?.toMutableSet() ?: mutableSetOf()
        } else mutableSetOf()
        if (!current.add(taskKey)) current.remove(taskKey)
        p[Keys.DAILY_TASKS_DATE] = today
        p[Keys.DAILY_TASKS_SET] = current.joinToString(",")
    }

    suspend fun toggleFavoriteHadith(hadithId: String) = context.dataStore.edit { p ->
        val current = p[Keys.FAVORITE_HADITH_IDS]?.split(",")?.filter { it.isNotBlank() }?.toMutableSet() ?: mutableSetOf()
        if (!current.add(hadithId)) current.remove(hadithId)
        p[Keys.FAVORITE_HADITH_IDS] = current.joinToString(",")
    }

    suspend fun saveHadithNotesJson(json: String) = context.dataStore.edit { p ->
        p[Keys.HADITH_NOTES_JSON] = json
    }

    suspend fun saveZakatHistoryJson(json: String) = context.dataStore.edit { p ->
        p[Keys.ZAKAT_HISTORY_JSON] = json
    }

    suspend fun toggleLearningStepCompleted(stepKey: String) = context.dataStore.edit { p ->
        val current = p[Keys.COMPLETED_LEARNING_STEPS]?.split(",")?.filter { it.isNotBlank() }?.toMutableSet() ?: mutableSetOf()
        if (!current.add(stepKey)) current.remove(stepKey)
        p[Keys.COMPLETED_LEARNING_STEPS] = current.joinToString(",")
    }

    suspend fun setWidgetOpacityPercent(percent: Int) = context.dataStore.edit { p ->
        p[Keys.WIDGET_OPACITY_PERCENT] = percent.coerceIn(10, 95)
    }

    suspend fun setWidgetThemeKey(themeKey: String) = context.dataStore.edit { p ->
        p[Keys.WIDGET_THEME_KEY] = themeKey
    }

    suspend fun setWidgetAnimatedMotifs(enabled: Boolean) = context.dataStore.edit { p ->
        p[Keys.WIDGET_ANIMATED_MOTIFS] = enabled
    }

    suspend fun setWidgetShowCountdownSeconds(enabled: Boolean) = context.dataStore.edit { p ->
        p[Keys.WIDGET_SHOW_COUNTDOWN_SECONDS] = enabled
    }

    suspend fun setWidgetHighContrast(enabled: Boolean) = context.dataStore.edit { p ->
        p[Keys.WIDGET_HIGH_CONTRAST] = enabled
    }

    suspend fun setWidgetTextScale(scale: Float) = context.dataStore.edit { p ->
        p[Keys.WIDGET_TEXT_SCALE] = scale.coerceIn(0.85f, 1.4f)
    }

    suspend fun setHasOpenedQuranOnce(opened: Boolean) = context.dataStore.edit { p ->
        p[Keys.HAS_OPENED_QURAN_ONCE] = opened
    }

    suspend fun setUseArabicIndicNumerals(useArabicIndic: Boolean) = context.dataStore.edit { p ->
        p[Keys.USE_ARABIC_INDIC_NUMERALS] = useArabicIndic
    }

    suspend fun setMuteAllNotifications(muted: Boolean) = context.dataStore.edit { p ->
        p[Keys.MUTE_ALL_NOTIFICATIONS] = muted
    }

    suspend fun setPersistentPrayerNotifConfig(
        enabled: Boolean? = null,
        showFollowing: Boolean? = null,
        showCity: Boolean? = null,
        useChronometer: Boolean? = null,
    ) = context.dataStore.edit { p ->
        enabled?.let { p[Keys.PERSISTENT_PRAYER_NOTIF_ENABLED] = it }
        showFollowing?.let { p[Keys.PERSISTENT_PRAYER_NOTIF_SHOW_FOLLOWING] = it }
        showCity?.let { p[Keys.PERSISTENT_PRAYER_NOTIF_SHOW_CITY] = it }
        useChronometer?.let { p[Keys.PERSISTENT_PRAYER_NOTIF_USE_CHRONOMETER] = it }
    }

    suspend fun setKhatmaConfig(wirdPages: Int? = null, reminderHour: Int? = null, reminderMin: Int? = null) =
        context.dataStore.edit { p ->
            wirdPages?.let { p[Keys.KHATMA_WIRD_PAGES] = it.coerceIn(1, 100) }
            reminderHour?.let { p[Keys.KHATMA_REMINDER_HOUR] = it.coerceIn(0, 23) }
            reminderMin?.let { p[Keys.KHATMA_REMINDER_MIN] = it.coerceIn(0, 59) }
        }

    suspend fun incrementKhatmaWird() = context.dataStore.edit { p ->
        p[Keys.KHATMA_COMPLETED_WIRDS] = ((p[Keys.KHATMA_COMPLETED_WIRDS] ?: 0) + 1)
    }

    suspend fun addKhatmaStudySeconds(seconds: Long) = context.dataStore.edit { p ->
        if (seconds > 0L) {
            p[Keys.KHATMA_TOTAL_SECONDS] = (p[Keys.KHATMA_TOTAL_SECONDS] ?: 0L) + seconds
        }
    }

    suspend fun resetKhatmaWirds() = context.dataStore.edit { p ->
        p[Keys.KHATMA_COMPLETED_WIRDS] = 0
        p[Keys.KHATMA_TOTAL_SECONDS] = 0L
    }

    suspend fun resetHomeLayoutDefaults() = context.dataStore.edit { p ->
        p[Keys.HOME_LAYOUT_PRESET] = "complete"
        p[Keys.HOME_CARD_ORDER] = ""
        p[Keys.HOME_SHOW_PRAYERS] = true
        p[Keys.HOME_SHOW_CONTINUE] = true
        p[Keys.HOME_SHOW_HIFZ] = true
        p[Keys.HOME_SHOW_FAQIH] = true
        p[Keys.HOME_SHOW_PODCAST] = true
        p[Keys.HOME_SHOW_RECITER] = true
        p[Keys.HOME_SHOW_TOOLS] = true
        p[Keys.HOME_SHOW_EVENTS] = true
        p[Keys.HOME_SHOW_DISCOVERY] = true
        p[Keys.HOME_SHOW_HADITH] = true
        p[Keys.HOME_SHOW_DUA] = true
    }

    suspend fun setAyahSpacingDp(spacing: Float) = context.dataStore.edit {
        it[Keys.AYAH_SPACING_DP] = spacing.coerceIn(6f, 28f)
    }

    suspend fun saveAiConnections(
        connections: List<com.example.ai.AiProviderProfile>,
        activeId: String,
        backupId: String,
        autoFailover: Boolean,
    ) = context.dataStore.edit { p ->
        p[Keys.AI_CONNECTIONS_JSON] = encodeAiConnections(connections)
        p[Keys.AI_ACTIVE_ID] = activeId
        p[Keys.AI_BACKUP_ID] = backupId
        p[Keys.AI_AUTO_FAILOVER] = autoFailover
    }

    suspend fun setActiveAiConnectionId(id: String) = context.dataStore.edit {
        it[Keys.AI_ACTIVE_ID] = id
    }

    suspend fun setBackupAiConnectionId(id: String) = context.dataStore.edit {
        it[Keys.AI_BACKUP_ID] = id
    }

    suspend fun setAiAutoFailover(enabled: Boolean) = context.dataStore.edit {
        it[Keys.AI_AUTO_FAILOVER] = enabled
    }

    suspend fun setAiExternalConsentAccepted(accepted: Boolean) = context.dataStore.edit {
        it[Keys.AI_EXTERNAL_CONSENT] = accepted
    }

    /**
     * Restores non-secret user preferences from a verified backup JSON object.
     * NEVER touches AI connection credentials or Keystore material.
     */
    suspend fun restoreBackupPreferences(p: org.json.JSONObject) = context.dataStore.edit { prefs ->
        if (p.has("language")) prefs[Keys.LANGUAGE] = AppLanguage.fromCode(p.optString("language", "ar")).code
        if (p.has("themeMode")) prefs[Keys.THEME_MODE] = ThemeMode.fromKey(p.optString("themeMode", ThemeMode.DARK.key)).key
        if (p.has("themePalette")) prefs[Keys.THEME_PALETTE] = ThemePalette.fromKey(p.optString("themePalette", ThemePalette.CORDOBA_GOLD.key)).key
        if (p.has("highContrast")) prefs[Keys.HIGH_CONTRAST] = p.optBoolean("highContrast", false)
        if (p.has("nightComfortWarmth")) prefs[Keys.NIGHT_COMFORT] = p.optBoolean("nightComfortWarmth", false)
        if (p.has("mushafModeEnabled")) prefs[Keys.MUSHAF_MODE] = p.optBoolean("mushafModeEnabled", false)
        if (p.has("asrJuristic")) prefs[Keys.ASR_JURISTIC] = p.optString("asrJuristic", "STANDARD")
        if (p.has("arabicFont")) prefs[Keys.ARABIC_FONT] = ArabicFontChoice.fromKey(p.optString("arabicFont", ArabicFontChoice.AMIRI_QURAN.key)).key
        if (p.has("arabicFontSizeSp")) prefs[Keys.ARABIC_SIZE] = p.optDouble("arabicFontSizeSp", 26.0).toFloat().coerceIn(18f, 44f)
        if (p.has("latinFontScale")) prefs[Keys.LATIN_SCALE] = p.optDouble("latinFontScale", 1.0).toFloat().coerceIn(0.85f, 1.3f)
        if (p.has("lineHeightMultiplier")) prefs[Keys.LINE_HEIGHT] = p.optDouble("lineHeightMultiplier", 1.85).toFloat().coerceIn(1.5f, 2.6f)
        if (p.has("ayahSpacingDp")) prefs[Keys.AYAH_SPACING_DP] = p.optDouble("ayahSpacingDp", 12.0).toFloat().coerceIn(6f, 28f)
        if (p.has("showTranslationFr")) prefs[Keys.SHOW_TR_FR] = p.optBoolean("showTranslationFr", false)
        if (p.has("showTranslationEn")) prefs[Keys.SHOW_TR_EN] = p.optBoolean("showTranslationEn", false)
        if (p.has("tajwidColorsEnabled")) prefs[Keys.TAJWID_COLORS] = p.optBoolean("tajwidColorsEnabled", false)
        if (p.has("wifiOnlyDownloads")) prefs[Keys.WIFI_ONLY] = p.optBoolean("wifiOnlyDownloads", true)
        if (p.has("dailyGoalPages")) prefs[Keys.DAILY_GOAL] = p.optInt("dailyGoalPages", 4).coerceIn(1, 50)
        if (p.has("selectedCityId")) prefs[Keys.CITY_ID] = p.optString("selectedCityId", "makkah")
        if (p.has("calculationMethodId")) prefs[Keys.CALC_METHOD] = p.optString("calculationMethodId", "MWL")
        if (p.has("highLatitudeRule")) prefs[Keys.HIGH_LATITUDE_RULE] = com.example.domain.HighLatitudeRule.fromId(p.optString("highLatitudeRule", "ANGLE_BASED")).id
        if (p.has("activeRiwayaId")) prefs[Keys.ACTIVE_RIWAYA] = p.optString("activeRiwayaId", "hafs")
        if (p.has("lastSurah")) prefs[Keys.LAST_SURAH] = p.optInt("lastSurah", 1).coerceIn(1, 114)
        if (p.has("lastAyah")) prefs[Keys.LAST_AYAH] = p.optInt("lastAyah", 1).coerceAtLeast(1)
        if (p.has("lastPage")) prefs[Keys.LAST_PAGE] = p.optInt("lastPage", 1).coerceIn(1, 604)
        if (p.has("useArabicIndicNumerals")) prefs[Keys.USE_ARABIC_INDIC_NUMERALS] = p.optBoolean("useArabicIndicNumerals", false)
        if (p.has("muteAllNotifications")) prefs[Keys.MUTE_ALL_NOTIFICATIONS] = p.optBoolean("muteAllNotifications", false)
        if (p.has("floatingNotifEnabled")) prefs[Keys.FLOATING_NOTIF_ENABLED] = p.optBoolean("floatingNotifEnabled", true)
        if (p.has("floatingNotifSoundEnabled")) prefs[Keys.FLOATING_NOTIF_SOUND_ENABLED] = p.optBoolean("floatingNotifSoundEnabled", true)
        if (p.has("floatingNotifSoundStyle")) prefs[Keys.FLOATING_NOTIF_SOUND_STYLE] = p.optString("floatingNotifSoundStyle", "soft_chime")
        if (p.has("mushafDarkInkStyle")) prefs[Keys.MUSHAF_DARK_INK_STYLE] = p.optBoolean("mushafDarkInkStyle", true)
        if (p.has("mushafKeepScreenOn")) prefs[Keys.MUSHAF_KEEP_SCREEN_ON] = p.optBoolean("mushafKeepScreenOn", true)
        if (p.has("use24HourFormat")) prefs[Keys.USE_24H_FORMAT] = p.optBoolean("use24HourFormat", true)
        if (p.has("prayerSource")) prefs[Keys.PRAYER_SOURCE] = if (p.optString("prayerSource") == "aladhan") "aladhan" else "local"
        if (p.has("homeMode")) prefs[Keys.HOME_MODE] = if (p.optString("homeMode") == "student") "student" else "normal"
        if (p.has("floatingMenuSide")) prefs[Keys.FLOATING_MENU_SIDE] = if (p.optString("floatingMenuSide") == "left") "left" else "right"
        if (p.has("floatingMenuVerticalBias")) prefs[Keys.FLOATING_MENU_VERTICAL_BIAS] = p.optDouble("floatingMenuVerticalBias", 0.0).toFloat().coerceIn(0f, 0.72f)
        if (p.has("floatingMenuAutoDim")) prefs[Keys.FLOATING_MENU_AUTO_DIM] = p.optBoolean("floatingMenuAutoDim", true)
        if (p.has("persistentPrayerNotifEnabled")) prefs[Keys.PERSISTENT_PRAYER_NOTIF_ENABLED] = p.optBoolean("persistentPrayerNotifEnabled", true)
        if (p.has("persistentPrayerNotifShowFollowing")) prefs[Keys.PERSISTENT_PRAYER_NOTIF_SHOW_FOLLOWING] = p.optBoolean("persistentPrayerNotifShowFollowing", true)
        if (p.has("persistentPrayerNotifShowCity")) prefs[Keys.PERSISTENT_PRAYER_NOTIF_SHOW_CITY] = p.optBoolean("persistentPrayerNotifShowCity", true)
        if (p.has("persistentPrayerNotifUseChronometer")) prefs[Keys.PERSISTENT_PRAYER_NOTIF_USE_CHRONOMETER] = p.optBoolean("persistentPrayerNotifUseChronometer", true)
        if (p.has("selectedMadhhabId")) {
            val raw = p.optString("selectedMadhhabId", com.example.data.catalog.FiqhSchoolCatalog.DEFAULT_MADHHAB_ID)
            prefs[Keys.SELECTED_MADHHAB] = if (com.example.data.catalog.FiqhSchoolCatalog.byId(raw) != null) {
                raw
            } else {
                com.example.data.catalog.FiqhSchoolCatalog.DEFAULT_MADHHAB_ID
            }
        }
        if (p.has("istighfarTarget")) prefs[Keys.ISTIGHFAR_TARGET] = p.optInt("istighfarTarget", 100).coerceIn(1, 10_000)
        if (p.has("istighfarPhraseIndex")) prefs[Keys.ISTIGHFAR_PHRASE] = p.optInt("istighfarPhraseIndex", 0).coerceAtLeast(0)
        if (p.has("muezzinId")) prefs[Keys.MUEZZIN_ID] = p.optString("muezzinId", com.example.data.catalog.MuezzinCatalog.DEFAULT_MUEZZIN_ID)
        if (p.has("adhanModeFajr")) prefs[Keys.ADHAN_MODE_FAJR] = sanitizeAdhanMode(p.optString("adhanModeFajr"), true)
        if (p.has("adhanModeDhuhr")) prefs[Keys.ADHAN_MODE_DHUHR] = sanitizeAdhanMode(p.optString("adhanModeDhuhr"), true)
        if (p.has("adhanModeAsr")) prefs[Keys.ADHAN_MODE_ASR] = sanitizeAdhanMode(p.optString("adhanModeAsr"), true)
        if (p.has("adhanModeMaghrib")) prefs[Keys.ADHAN_MODE_MAGHRIB] = sanitizeAdhanMode(p.optString("adhanModeMaghrib"), true)
        if (p.has("adhanModeIsha")) prefs[Keys.ADHAN_MODE_ISHA] = sanitizeAdhanMode(p.optString("adhanModeIsha"), true)
        if (p.has("showTransliterationInDhikr")) prefs[Keys.SHOW_TRANSLITERATION_DHIKR] = p.optBoolean("showTransliterationInDhikr", false)
        if (p.has("autoIstighfarReminder")) prefs[Keys.AUTO_ISTIGHFAR_REMINDER] = p.optBoolean("autoIstighfarReminder", false)
        if (p.has("istighfarHistoryJson")) prefs[Keys.ISTIGHFAR_HISTORY_JSON] = p.optString("istighfarHistoryJson", "")
        if (p.has("progressHistoryJson")) prefs[Keys.PROGRESS_HISTORY_JSON] = p.optString("progressHistoryJson", "")
        if (p.has("readQuranStoryIds")) prefs[Keys.READ_QURAN_STORY_IDS] = p.optString("readQuranStoryIds", "")
        if (p.has("ramadanStateJson")) prefs[Keys.RAMADAN_STATE_JSON] = p.optString("ramadanStateJson", "")
        if (p.has("hajjUmrahStateJson")) prefs[Keys.HAJJ_UMRAH_STATE_JSON] = p.optString("hajjUmrahStateJson", "")
        if (p.has("favoriteDhikrIds")) {
            prefs[Keys.FAVORITE_DHIKR_IDS] = p.optString("favoriteDhikrIds", "")
        }
        if (p.has("audioPlaylistsJson")) prefs[Keys.AUDIO_PLAYLISTS_JSON] = p.optString("audioPlaylistsJson", "")
        if (p.has("aiProfileId")) prefs[Keys.AI_PROFILE_ID] = p.optString("aiProfileId", "faqih")
        if (p.has("aiPersonality")) prefs[Keys.AI_PERSONALITY] = p.optString("aiPersonality", "calm")
        if (p.has("aiTone")) prefs[Keys.AI_TONE] = p.optString("aiTone", "neutral")
        if (p.has("aiDepth")) prefs[Keys.AI_DEPTH] = p.optString("aiDepth", "standard")
        if (p.has("hadithNotesJson")) prefs[Keys.HADITH_NOTES_JSON] = p.optString("hadithNotesJson", "")
        if (p.has("autoSyncNearestMosque")) {
            val enabled = p.optBoolean("autoSyncNearestMosque", true)
            prefs[Keys.AUTO_SYNC_NEAREST_MOSQUE] = enabled
            if (!enabled) prefs[Keys.NEAREST_MOSQUE_ACTIVE] = false
        }
    }

    companion object {
        val VALID_ADHAN_MODES: Set<String> = setOf("silent", "vibrate", "full")

        fun sanitizeAdhanMode(raw: String?, legacyEnabled: Boolean): String {
            if (raw != null && raw in VALID_ADHAN_MODES) return raw
            return if (legacyEnabled) "full" else "silent"
        }
        fun encodeAiConnections(connections: List<com.example.ai.AiProviderProfile>): String {
            val arr = org.json.JSONArray()
            connections.forEach { c ->
                arr.put(
                    org.json.JSONObject().apply {
                        put("id", c.slot)
                        put("enabled", c.enabled)
                        put("type", c.type.key)
                        put("name", c.name)
                        put("baseUrl", c.baseUrl)
                        put("endpointPath", c.endpointPath)
                        put("modelId", c.modelId)
                        put("timeoutSeconds", c.timeoutSeconds)
                        put("temperature", c.temperature.toDouble())
                        put("maxTokens", c.maxTokens)
                    }
                )
            }
            return arr.toString()
        }

        fun decodeAiConnections(rawJson: String): List<com.example.ai.AiProviderProfile> {
            if (rawJson.isBlank()) return emptyList()
            return runCatching {
                val arr = org.json.JSONArray(rawJson)
                buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val id = o.optString("id").trim()
                        if (id.isBlank()) continue
                        add(
                            com.example.ai.AiProviderProfile(
                                slot = id,
                                enabled = o.optBoolean("enabled", true),
                                type = com.example.ai.AiProviderType.fromKey(o.optString("type", "openai")),
                                name = o.optString("name", ""),
                                baseUrl = o.optString("baseUrl", ""),
                                endpointPath = o.optString("endpointPath", "/chat/completions"),
                                modelId = o.optString("modelId", ""),
                                timeoutSeconds = o.optInt("timeoutSeconds", 30).coerceIn(5, 120),
                                temperature = o.optDouble("temperature", 0.2).toFloat().coerceIn(0f, 2f),
                                maxTokens = o.optInt("maxTokens", 1024).coerceIn(64, 8192),
                            )
                        )
                    }
                }
            }.getOrDefault(emptyList())
        }

        /**
         * Resolves effective list of saved AI connections.
         * Migrates legacy primary/fallback slots transparently if `aiConnectionsJson` is empty
         * and a custom URL was previously configured.
         */
        fun resolveAiConnections(s: UserSettings): List<com.example.ai.AiProviderProfile> {
            val saved = decodeAiConnections(s.aiConnectionsJson)
            if (saved.isNotEmpty()) return saved
            val migrated = mutableListOf<com.example.ai.AiProviderProfile>()
            if (s.primaryAiBaseUrl.isNotBlank() || s.primaryAiModelId.isNotBlank()) {
                migrated += com.example.ai.AiProviderProfile(
                    slot = com.example.ai.ApiKeyStore.SLOT_PRIMARY,
                    enabled = s.primaryAiEnabled,
                    type = com.example.ai.AiProviderType.fromKey(s.primaryAiType),
                    name = s.primaryAiName,
                    baseUrl = s.primaryAiBaseUrl,
                    endpointPath = s.primaryAiEndpointPath,
                    modelId = s.primaryAiModelId,
                    timeoutSeconds = s.primaryAiTimeoutSec,
                    temperature = s.primaryAiTemperature,
                    maxTokens = s.primaryAiMaxTokens,
                )
            }
            if (s.fallbackAiBaseUrl.isNotBlank() || s.fallbackAiModelId.isNotBlank()) {
                migrated += com.example.ai.AiProviderProfile(
                    slot = com.example.ai.ApiKeyStore.SLOT_FALLBACK,
                    enabled = s.fallbackAiEnabled,
                    type = com.example.ai.AiProviderType.fromKey(s.fallbackAiType),
                    name = s.fallbackAiName,
                    baseUrl = s.fallbackAiBaseUrl,
                    endpointPath = s.fallbackAiEndpointPath,
                    modelId = s.fallbackAiModelId,
                    timeoutSeconds = s.fallbackAiTimeoutSec,
                    temperature = s.fallbackAiTemperature,
                    maxTokens = s.fallbackAiMaxTokens,
                )
            }
            return migrated
        }
    }

    private fun currentIsoDate(): String {
        val cal = java.util.Calendar.getInstance()
        val y = cal.get(java.util.Calendar.YEAR)
        val m = cal.get(java.util.Calendar.MONTH) + 1
        val d = cal.get(java.util.Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(y, m, d)
    }
}
