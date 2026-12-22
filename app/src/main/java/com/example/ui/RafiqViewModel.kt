package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.RafiqApplication
import com.example.ai.AiChatMessage
import com.example.data.catalog.IslamicCatalog
import com.example.data.catalog.QuranCatalog
import com.example.data.local.AyahEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.CollectionEntity
import com.example.data.local.CorrectionReportEntity
import com.example.data.local.DownloadItemEntity
import com.example.data.local.MemorizationProgressEntity
import com.example.data.local.NoteEntity
import com.example.data.local.ReadingHistoryEntity
import com.example.data.local.SurahEntity
import com.example.data.preferences.UserSettings
import com.example.domain.DailyPrayerTimes
import com.example.domain.PrayerMethod
import com.example.domain.PrayerTimeCalculator
import com.example.i18n.AppLanguage
import com.example.service.AudioPlaybackState
import com.example.service.DownloadWorker
import com.example.service.PrayerAlarmScheduler
import com.example.ui.theme.ArabicFontChoice
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

class RafiqViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as RafiqApplication
    private val prefs = app.preferences
    private val repo = app.quranRepository
    val audio = app.audioController
    private val aiAssistant = app.aiAssistant

    val settings: StateFlow<UserSettings> = prefs.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserSettings())

    val surahs: StateFlow<List<SurahEntity>> = repo.surahs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), QuranCatalog.allSurahs)

    val bookmarks: StateFlow<List<BookmarkEntity>> = repo.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<NoteEntity>> = repo.notes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val collections: StateFlow<List<CollectionEntity>> = repo.collections
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val history: StateFlow<List<ReadingHistoryEntity>> = repo.history
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val memorization: StateFlow<List<MemorizationProgressEntity>> = repo.memorization
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reports: StateFlow<List<CorrectionReportEntity>> = repo.reports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloads: StateFlow<List<DownloadItemEntity>> = repo.downloads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalDownloadBytes: StateFlow<Long> = repo.totalDownloadBytes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val audioState: StateFlow<AudioPlaybackState> = audio.state

    // Quran fetch & search states
    private val _isFetchingSurah = MutableStateFlow(false)
    val isFetchingSurah: StateFlow<Boolean> = _isFetchingSurah.asStateFlow()

    private val _surahFetchError = MutableStateFlow<String?>(null)
    val surahFetchError: StateFlow<String?> = _surahFetchError.asStateFlow()

    private val _searchResults = MutableStateFlow<List<AyahEntity>>(emptyList())
    val searchResults: StateFlow<List<AyahEntity>> = _searchResults.asStateFlow()

    // AI Assistant state
    private val _chatMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<AiChatMessage>> = _chatMessages.asStateFlow()

    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    // Transient UI feedback
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
        }
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    fun clearMessage() {
        _toastMessage.value = null
    }

    fun observeAyahsForSurah(surahNumber: Int): Flow<List<AyahEntity>> =
        repo.observeAyahsForSurah(surahNumber)

    fun observeAyahsForPage(page: Int): Flow<List<AyahEntity>> =
        repo.observeAyahsForPage(page)

    fun clearSurahError() {
        _surahFetchError.value = null
    }

    fun fetchFullSurah(surahNumber: Int) {
        if (_isFetchingSurah.value) return
        viewModelScope.launch {
            _isFetchingSurah.value = true
            _surahFetchError.value = null
            val res = repo.fetchAndCacheSurah(surahNumber)
            res.onSuccess { count ->
                _toastMessage.value = "Surah $surahNumber verified & cached ($count ayat)"
            }.onFailure { err ->
                _surahFetchError.value = err.localizedMessage ?: "Unable to download surah. Check connection."
            }
            _isFetchingSurah.value = false
        }
    }

    fun searchQuran(query: String) {
        viewModelScope.launch {
            _searchResults.value = repo.searchAyahs(query)
        }
    }

    fun markReadingProgress(surah: Int, ayah: Int, page: Int) {
        viewModelScope.launch {
            prefs.updateReadingProgress(surah, ayah, page)
            repo.logReading(surah, ayah, page)
        }
    }

    fun toggleBookmark(surah: Int, ayah: Int, label: String, currentlySaved: Boolean) {
        viewModelScope.launch {
            repo.toggleBookmark(surah, ayah, label, currentlySaved)
        }
    }

    fun saveNote(surah: Int, ayah: Int, text: String) {
        viewModelScope.launch {
            repo.saveNote(surah, ayah, text)
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch { repo.deleteNote(id) }
    }

    fun createCollection(title: String, desc: String = "") {
        viewModelScope.launch {
            if (title.isNotBlank()) repo.createCollection(title, desc)
        }
    }

    fun addAyahToCollection(collectionId: Long, surah: Int, ayah: Int) {
        viewModelScope.launch {
            repo.addAyahToCollection(collectionId, surah, ayah)
        }
    }

    fun deleteCollection(id: Long) {
        viewModelScope.launch { repo.deleteCollection(id) }
    }

    fun updateMemorization(surahNumber: Int, memorizedCount: Int, totalAyahs: Int, mastery: Int) {
        viewModelScope.launch {
            repo.updateMemorization(surahNumber, memorizedCount, totalAyahs, mastery)
        }
    }

    fun submitCorrectionReport(reference: String, fieldType: String, description: String) {
        viewModelScope.launch {
            repo.submitCorrectionReport(reference, fieldType, description)
        }
    }

    // ---- Downloads (WorkManager) ----

    fun enqueueSurahTextDownload(surahNumber: Int) {
        val meta = QuranCatalog.surahByNumber(surahNumber) ?: return
        val id = "text_$surahNumber"
        viewModelScope.launch {
            val item = DownloadItemEntity(
                id = id,
                title = "${meta.nameLatin} · ${meta.nameArabic}",
                subtitle = "Uthmani + FR + EN + Tafsirs (${meta.ayahCount} ayat)",
                contentType = "SURAH_TEXT",
                language = "ar/fr/en",
                surahNumber = surahNumber,
                url = "https://api.alquran.cloud/v1/surah/$surahNumber",
                estimatedBytes = meta.ayahCount * 1400L,
                status = "QUEUED",
            )
            repo.upsertDownload(item)
            DownloadWorker.enqueue(app, id, settings.value.wifiOnlyDownloads)
        }
    }

    fun enqueueSurahAudioDownload(surahNumber: Int, reciterId: String) {
        val meta = QuranCatalog.surahByNumber(surahNumber) ?: return
        val reciter = IslamicCatalog.reciters.find { it.id == reciterId } ?: IslamicCatalog.reciters.first()
        val id = "audio_${reciter.id}_$surahNumber"
        viewModelScope.launch {
            val item = DownloadItemEntity(
                id = id,
                title = "${meta.nameLatin} · ${reciter.nameLatin}",
                subtitle = "${meta.nameArabic} · MP3 128 kbps",
                contentType = "SURAH_AUDIO",
                language = "ar",
                reciterId = reciter.id,
                surahNumber = surahNumber,
                url = reciter.surahUrl(surahNumber),
                estimatedBytes = (meta.ayahCount * 180_000L).coerceAtLeast(350_000L),
                status = "QUEUED",
            )
            repo.upsertDownload(item)
            DownloadWorker.enqueue(app, id, settings.value.wifiOnlyDownloads)
        }
    }

    fun cancelDownload(id: String) {
        DownloadWorker.cancel(app, id)
        viewModelScope.launch { repo.deleteDownload(id) }
    }

    fun deleteDownload(item: DownloadItemEntity) {
        DownloadWorker.cancel(app, item.id)
        viewModelScope.launch {
            item.localPath?.let { path ->
                if (!path.startsWith("room://")) {
                    runCatching { File(path).delete() }
                }
            }
            repo.deleteDownload(item.id)
        }
    }

    // ---- Prayer Calculations ----

    fun computeTodayPrayers(s: UserSettings = settings.value): DailyPrayerTimes {
        val city = IslamicCatalog.cities.find { it.id == s.selectedCityId } ?: IslamicCatalog.cities.first()
        val method = PrayerMethod.fromId(s.calculationMethodId)
        return PrayerTimeCalculator.calculate(
            latitude = city.latitude,
            longitude = city.longitude,
            timeZoneId = city.timeZoneId,
            method = method,
            fajrOffsetMin = s.fajrOffsetMin,
            dhuhrOffsetMin = s.dhuhrOffsetMin,
            asrOffsetMin = s.asrOffsetMin,
            maghribOffsetMin = s.maghribOffsetMin,
            ishaOffsetMin = s.ishaOffsetMin,
        )
    }

    fun scheduleAdhanNotifications() {
        runCatching { PrayerAlarmScheduler.scheduleDailyPrayers(app) }
    }

    fun testAdhanAlert() {
        PrayerAlarmScheduler.showNotification(
            context = app,
            title = "Rafiq Islam · Test Adhan",
            body = "Les alertes de prière sont actives et fonctionnelles.",
            isFajrSpecial = settings.value.fajrAdhanSpecial,
            notificationId = 9999
        )
    }

    // ---- Documentary AI Assistant ----

    fun askAi(question: String) {
        val trimmed = question.trim()
        if (trimmed.isBlank() || !settings.value.aiEnabled) return

        val userMsg = AiChatMessage(id = UUID.randomUUID().toString(), isUser = true, text = trimmed)
        val priorHistory = _chatMessages.value
        _chatMessages.update { it + userMsg }
        _aiState.value = AiUiState.Loading

        viewModelScope.launch {
            try {
                // Ground response with real local Quran/Tafsir excerpts when relevant
                val matchingAyahs = repo.searchAyahs(trimmed).take(3)
                val contextSnippet = matchingAyahs.joinToString("\n") { a ->
                    "Surah ${a.surahNumber}:${a.ayahNumber} — ${a.textUthmani} | FR: ${a.translationFr} | EN: ${a.translationEn} | Al-Muyassar: ${a.tafsirMuyassar}"
                }

                val fullReply = aiAssistant.askStream(
                    question = trimmed,
                    history = priorHistory,
                    lang = settings.value.language,
                    contextSnippet = contextSnippet,
                    onChunk = { partial ->
                        _aiState.value = AiUiState.Streaming(partial)
                    }
                )
                if (fullReply.isNotBlank()) {
                    _chatMessages.update {
                        it + AiChatMessage(id = UUID.randomUUID().toString(), isUser = false, text = fullReply)
                    }
                    _aiState.value = AiUiState.Idle
                } else {
                    _aiState.value = AiUiState.Error("Empty response received from model.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("RafiqViewModel", "AI timed out", e)
                _aiState.value = AiUiState.Error("The request timed out. Please check your connection and retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("RafiqViewModel", "AI error", e)
                _aiState.value = AiUiState.Error(e.localizedMessage ?: "AI Assistant error. Please retry.")
            }
        }
    }

    fun clearAiChat() {
        _chatMessages.value = emptyList()
        _aiState.value = AiUiState.Idle
    }

    // ---- Preferences ----

    fun setLanguage(lang: AppLanguage) = viewModelScope.launch { prefs.setLanguage(lang) }
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { prefs.setThemeMode(mode) }
    fun setArabicFont(font: ArabicFontChoice) = viewModelScope.launch { prefs.setArabicFont(font) }
    fun setArabicFontSize(sp: Float) = viewModelScope.launch { prefs.setArabicFontSize(sp) }
    fun setLatinFontScale(scale: Float) = viewModelScope.launch { prefs.setLatinFontScale(scale) }
    fun setLineHeightMultiplier(mult: Float) = viewModelScope.launch { prefs.setLineHeightMultiplier(mult) }
    fun setHighContrast(enabled: Boolean) = viewModelScope.launch { prefs.setHighContrast(enabled) }
    fun setNightComfort(enabled: Boolean) = viewModelScope.launch { prefs.setNightComfort(enabled) }
    fun setShowTranslationFr(enabled: Boolean) = viewModelScope.launch { prefs.setShowTranslationFr(enabled) }
    fun setShowTranslationEn(enabled: Boolean) = viewModelScope.launch { prefs.setShowTranslationEn(enabled) }
    fun setTajwidColors(enabled: Boolean) = viewModelScope.launch { prefs.setTajwidColors(enabled) }
    fun setReciter(id: String) = viewModelScope.launch { prefs.setReciter(id) }
    fun setPlaybackSpeed(speed: Float) = viewModelScope.launch {
        prefs.setPlaybackSpeed(speed)
        audio.setPlaybackSpeed(speed)
    }
    fun setAutoScroll(enabled: Boolean) = viewModelScope.launch { prefs.setAutoScroll(enabled) }
    fun setDailyGoal(pages: Int) = viewModelScope.launch { prefs.setDailyGoal(pages) }
    fun setCity(cityId: String) = viewModelScope.launch {
        prefs.setCity(cityId)
        IslamicCatalog.cities.find { it.id == cityId }?.let { prefs.setCalculationMethod(it.defaultMethodId) }
        scheduleAdhanNotifications()
    }
    fun setCalculationMethod(id: String) = viewModelScope.launch {
        prefs.setCalculationMethod(id)
        scheduleAdhanNotifications()
    }
    fun setAdhanEnabled(enabled: Boolean) = viewModelScope.launch {
        prefs.setAdhanEnabled(enabled)
        scheduleAdhanNotifications()
    }
    fun setFajrAdhanSpecial(enabled: Boolean) = viewModelScope.launch {
        prefs.setFajrAdhanSpecial(enabled)
        scheduleAdhanNotifications()
    }
    fun setPreReminderMinutes(min: Int) = viewModelScope.launch {
        prefs.setPreReminderMinutes(min)
        scheduleAdhanNotifications()
    }
    fun setSilentMode(enabled: Boolean) = viewModelScope.launch {
        prefs.setSilentMode(enabled)
        scheduleAdhanNotifications()
    }
    fun setWifiOnlyDownloads(enabled: Boolean) = viewModelScope.launch { prefs.setWifiOnlyDownloads(enabled) }
    fun setAiEnabled(enabled: Boolean) = viewModelScope.launch { prefs.setAiEnabled(enabled) }
    fun setPrayerOffsets(f: Int, d: Int, a: Int, m: Int, i: Int) = viewModelScope.launch {
        prefs.setPrayerOffsets(f, d, a, m, i)
        scheduleAdhanNotifications()
    }
    fun saveTasbih(count: Int, target: Int, phraseIndex: Int) = viewModelScope.launch {
        prefs.saveTasbih(count, target, phraseIndex)
    }
    fun clearPersonalData() = viewModelScope.launch {
        repo.clearPersonalData()
        _toastMessage.value = "Local notes and bookmarks cleared."
    }
}
