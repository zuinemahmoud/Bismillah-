package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.RafiqApplication
import com.example.ai.AiChatMessage
import com.example.ai.AiProviderProfile
import com.example.ai.AiProviderType
import com.example.ai.AiSourceCitation
import com.example.ai.ApiKeyStore
import com.example.data.backup.BackupManager
import com.example.data.catalog.HadithCatalog
import com.example.data.catalog.IslamicCatalog
import com.example.data.catalog.QuranCatalog
import com.example.data.catalog.RiwayaCatalog
import com.example.data.local.AyahEntity
import com.example.data.local.BackupSnapshotEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.ChapterHeader
import com.example.data.local.CollectionEntity
import com.example.data.local.CorrectionReportEntity
import com.example.data.local.DownloadItemEntity
import com.example.data.local.HadithCollectionMetaEntity
import com.example.data.local.HadithEntryEntity
import com.example.data.local.KhatmaPageEntity
import com.example.data.local.LibraryBookEntity
import com.example.data.local.LibraryBookmarkEntity
import com.example.data.local.LibraryChapterEntity
import com.example.data.local.LibraryProgressEntity
import com.example.data.local.MemorizationProgressEntity
import com.example.data.local.NoteEntity
import com.example.data.local.ReadingHistoryEntity
import com.example.data.local.RiwayaAyahEntity
import com.example.data.local.SurahEntity
import com.example.data.preferences.UserSettings
import com.example.data.catalog.IslamicRadioCatalog
import com.example.data.catalog.WorldRadioStation
import com.example.data.remote.OnlineBookResult
import com.example.data.remote.OnlineBookSearchClient
import com.example.data.remote.ShamelaHit
import com.example.data.remote.ShamelaPage
import com.example.domain.AsrJuristic
import com.example.domain.DailyPrayerTimes
import com.example.domain.HighLatitudeRule
import com.example.domain.PrayerMethod
import com.example.domain.PrayerTimeCalculator
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.service.AudioPlaybackState
import com.example.service.DownloadWorker
import com.example.service.PrayerAlarmScheduler
import com.example.ui.theme.ArabicFontChoice
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ThemePalette
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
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

sealed interface AiDiscoveryUiState {
    data object Idle : AiDiscoveryUiState
    data object Loading : AiDiscoveryUiState
    data class Done(val result: com.example.ai.ModelDiscoveryResult) : AiDiscoveryUiState
    data class Error(val message: String) : AiDiscoveryUiState
}

class RafiqViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as RafiqApplication
    private val prefs = app.preferences
    private val repo = app.quranRepository
    private val libraryRepo = app.libraryRepository
    private val bookImporter = app.bookImporter
    private val quranAssetLoader = app.quranAssetLoader
    private val riwayaDao = app.database.riwayaDao()
    private val hadithDao = app.database.hadithDao()
    private val backupDao = app.database.backupDao()
    private val khatmaDao = app.database.khatmaDao()
    private val podcastDao = app.database.podcastDao()
    private val encyclopediaDao = app.database.encyclopediaDao()
    private val tafsirCacheDao = app.database.tafsirCacheDao()
    private val recentSearchDao = app.database.recentSearchDao()
    private val tafsirStudyClient = com.example.data.remote.TafsirStudyClient()
    private val shamelaClient = app.shamelaClient
    val apiKeyStore = app.apiKeyStore
    private val openAiClient = app.openAiClient
    private val backupManager = app.backupManager
    val audio = app.audioController
    private val aiAssistant = app.aiAssistant

    private val _settingsLoaded = MutableStateFlow(false)
    val settingsLoaded: StateFlow<Boolean> = _settingsLoaded.asStateFlow()

    val settings: StateFlow<UserSettings> = prefs.settingsFlow
        .onEach { _settingsLoaded.value = true }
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

    val recentSearches: StateFlow<List<com.example.data.local.RecentSearchEntity>> = recentSearchDao.observeRecent()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cachedTafsirCount: StateFlow<Int> = tafsirCacheDao.observeCachedCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val libraryBooks: StateFlow<List<LibraryBookEntity>> = libraryRepo.books
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val libraryProgress: StateFlow<List<LibraryProgressEntity>> = libraryRepo.allProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val libraryBytesUsed: StateFlow<Long> = libraryRepo.totalLibraryBytes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val installedRiwayat: StateFlow<List<String>> = riwayaDao.observeInstalledRiwayat()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf(RiwayaCatalog.HAFS_ID, RiwayaCatalog.WARSH_ID))

    val hadithMeta: StateFlow<List<HadithCollectionMetaEntity>> = hadithDao.observeAllMeta()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val backupSnapshots: StateFlow<List<BackupSnapshotEntity>> = backupDao.observeSnapshots()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val podcastFeeds: StateFlow<List<com.example.data.local.PodcastFeedEntity>> = podcastDao.observeFeeds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val podcastEpisodes: StateFlow<List<com.example.data.local.PodcastEpisodeEntity>> = podcastDao.observeEpisodes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val podcastBytesUsed: StateFlow<Long> = podcastDao.observeDownloadedBytes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val encyclopediaFavorites: StateFlow<List<com.example.data.local.EncyclopediaFavoriteEntity>> = encyclopediaDao.observeFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val encyclopediaProgress: StateFlow<List<com.example.data.local.EncyclopediaProgressEntity>> = encyclopediaDao.observeProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _archiveSearchResults = MutableStateFlow<List<com.example.data.remote.ArchiveAudioItem>>(emptyList())
    val archiveSearchResults: StateFlow<List<com.example.data.remote.ArchiveAudioItem>> = _archiveSearchResults.asStateFlow()

    private val _isPodcastBusy = MutableStateFlow(false)
    val isPodcastBusy: StateFlow<Boolean> = _isPodcastBusy.asStateFlow()

    val audioState: StateFlow<AudioPlaybackState> = audio.state

    // Quran readiness & fetch states
    private val _isQuranCorpusReady = MutableStateFlow(false)
    val isQuranCorpusReady: StateFlow<Boolean> = _isQuranCorpusReady.asStateFlow()

    private val _corpusLoadError = MutableStateFlow<String?>(null)
    val corpusLoadError: StateFlow<String?> = _corpusLoadError.asStateFlow()

    private val _isFetchingSurah = MutableStateFlow(false)
    val isFetchingSurah: StateFlow<Boolean> = _isFetchingSurah.asStateFlow()

    private val _surahFetchError = MutableStateFlow<String?>(null)
    val surahFetchError: StateFlow<String?> = _surahFetchError.asStateFlow()

    private val _searchResults = MutableStateFlow<List<AyahEntity>>(emptyList())
    val searchResults: StateFlow<List<AyahEntity>> = _searchResults.asStateFlow()

    // Shamela MCP live state
    private val _shamelaHits = MutableStateFlow<List<ShamelaHit>>(emptyList())
    val shamelaHits: StateFlow<List<ShamelaHit>> = _shamelaHits.asStateFlow()

    private val _shamelaLoading = MutableStateFlow(false)
    val shamelaLoading: StateFlow<Boolean> = _shamelaLoading.asStateFlow()

    private val _shamelaError = MutableStateFlow<String?>(null)
    val shamelaError: StateFlow<String?> = _shamelaError.asStateFlow()

    private val _activeShamelaPage = MutableStateFlow<ShamelaPage?>(null)
    val activeShamelaPage: StateFlow<ShamelaPage?> = _activeShamelaPage.asStateFlow()

    private val _shamelaSaveProgress = MutableStateFlow<String?>(null)
    val shamelaSaveProgress: StateFlow<String?> = _shamelaSaveProgress.asStateFlow()

    private val _lastSavedShamelaBookId = MutableStateFlow<String?>(null)
    val lastSavedShamelaBookId: StateFlow<String?> = _lastSavedShamelaBookId.asStateFlow()

    private var shamelaSaveJob: kotlinx.coroutines.Job? = null
    private var quranSearchJob: kotlinx.coroutines.Job? = null
    private var shamelaSearchJob: kotlinx.coroutines.Job? = null
    private var onlineBookSearchJob: kotlinx.coroutines.Job? = null

    // World Islamic Radio state
    private val _worldRadios = MutableStateFlow(IslamicRadioCatalog.bundledStations)
    val worldRadios: StateFlow<List<WorldRadioStation>> = _worldRadios.asStateFlow()

    private val _radioLoading = MutableStateFlow(false)
    val radioLoading: StateFlow<Boolean> = _radioLoading.asStateFlow()

    private val _radioError = MutableStateFlow<String?>(null)
    val radioError: StateFlow<String?> = _radioError.asStateFlow()

    // Online Archive Books search & download state
    private val _onlineBooks = MutableStateFlow<List<OnlineBookResult>>(emptyList())
    val onlineBooks: StateFlow<List<OnlineBookResult>> = _onlineBooks.asStateFlow()

    private val _onlineBookLoading = MutableStateFlow(false)
    val onlineBookLoading: StateFlow<Boolean> = _onlineBookLoading.asStateFlow()

    private val _onlineBookError = MutableStateFlow<String?>(null)
    val onlineBookError: StateFlow<String?> = _onlineBookError.asStateFlow()

    private val _downloadingBookId = MutableStateFlow<String?>(null)
    val downloadingBookId: StateFlow<String?> = _downloadingBookId.asStateFlow()

    private val _downloadingBookProgress = MutableStateFlow(0)
    val downloadingBookProgress: StateFlow<Int> = _downloadingBookProgress.asStateFlow()

    private val _lastImportedOnlineBookId = MutableStateFlow<String?>(null)
    val lastImportedOnlineBookId: StateFlow<String?> = _lastImportedOnlineBookId.asStateFlow()

    // AI Assistant state
    private val _chatMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<AiChatMessage>> = _chatMessages.asStateFlow()

    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    private val _aiTestResult = MutableStateFlow<Pair<String, String>?>(null)
    val aiTestResult: StateFlow<Pair<String, String>?> = _aiTestResult.asStateFlow()

    private val _aiDiscoveryState = MutableStateFlow<AiDiscoveryUiState>(AiDiscoveryUiState.Idle)
    val aiDiscoveryState: StateFlow<AiDiscoveryUiState> = _aiDiscoveryState.asStateFlow()

    private val _pendingBackupPreview = MutableStateFlow<BackupManager.BackupPreview?>(null)
    val pendingBackupPreview: StateFlow<BackupManager.BackupPreview?> = _pendingBackupPreview.asStateFlow()

    // Nearest mosque auto-sync state (OpenStreetMap / Overpass)
    private val _nearestMosqueSyncState = MutableStateFlow<com.example.data.remote.NearestMosqueSyncState>(
        com.example.data.remote.NearestMosqueSyncState.Idle
    )
    val nearestMosqueSyncState: StateFlow<com.example.data.remote.NearestMosqueSyncState> =
        _nearestMosqueSyncState.asStateFlow()

    private val _nearbyMosques = MutableStateFlow<List<com.example.data.remote.NearestMosqueResult>>(emptyList())
    val nearbyMosques: StateFlow<List<com.example.data.remote.NearestMosqueResult>> = _nearbyMosques.asStateFlow()

    private var lastNearestMosqueAttemptMs: Long = 0L

    // Transient UI feedback
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        audio.onPodcastPositionUpdate = { epId, posMs ->
            viewModelScope.launch {
                podcastDao.updatePlaybackPosition(epId, posMs, System.currentTimeMillis())
            }
        }
        audio.onSurahPositionUpdate = { surahNum, reciterId, posMs ->
            saveAudioResume(surahNum, reciterId, posMs)
        }
        viewModelScope.launch {
            repo.ensureSeeded()
            runCatching { quranAssetLoader.ensureCompleteOfflineQuran() }
                .onSuccess {
                    _corpusLoadError.value = null
                    _isQuranCorpusReady.value = true
                }
                .onFailure { err ->
                    Log.e("RafiqViewModel", "Offline Quran corpus initialization failed", err)
                    _corpusLoadError.value = err.localizedMessage ?: "Échec du chargement du corpus coranique hors ligne."
                    _isQuranCorpusReady.value = false
                    _toastMessage.value = _corpusLoadError.value
                }
            libraryRepo.ensureSeeded()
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

    fun observeRiwayaAyahsForSurah(riwayaId: String, surahNumber: Int): Flow<List<RiwayaAyahEntity>> =
        riwayaDao.observeAyahsForSurah(riwayaId, surahNumber)

    fun observeAyahsForPage(page: Int): Flow<List<AyahEntity>> =
        repo.observeAyahsForPage(page)

    suspend fun getPageForAyah(surahNumber: Int, ayahNumber: Int): Int? =
        repo.getPageForAyah(surahNumber, ayahNumber)

    suspend fun getFirstPageForJuz(juz: Int): Int? =
        repo.getFirstPageForJuz(juz)

    suspend fun getFirstPageForHizb(hizb: Int): Int? =
        repo.getFirstPageForHizb(hizb)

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
        quranSearchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            _searchResults.value = emptyList()
            return
        }
        quranSearchJob = viewModelScope.launch {
            kotlinx.coroutines.delay(140L)
            _searchResults.value = repo.searchAyahs(trimmed)
        }
    }

    fun markReadingProgress(surah: Int, ayah: Int, page: Int) {
        viewModelScope.launch {
            val safePage = page.coerceIn(1, 604)
            val cycle = settings.value.khatmaCycle
            val existingPage = khatmaDao.getPage(safePage)
            val isNewInCycle = existingPage == null || existingPage.cycleNumber < cycle
            khatmaDao.upsertPage(
                KhatmaPageEntity(
                    page = safePage,
                    cycleNumber = cycle,
                    firstReadAt = existingPage?.firstReadAt ?: System.currentTimeMillis(),
                    lastReadAt = System.currentTimeMillis()
                )
            )
            val distinctCount = khatmaDao.countDistinctPagesInCycle(cycle)
            prefs.updateReadingProgress(
                surah = surah,
                ayah = ayah,
                page = safePage,
                isNewDistinctKhatmaPage = isNewInCycle,
                distinctKhatmaTotal = distinctCount
            )
            repo.logReading(surah, ayah, safePage)
        }
    }

    // ---- Universal Islamic Library ----

    fun importLocalBook(uri: android.net.Uri) {
        viewModelScope.launch {
            _toastMessage.value = "Importation de l'ouvrage en cours..."
            val result = bookImporter.importFromUri(uri)
            result.onSuccess { imported ->
                libraryRepo.saveImportedBook(imported.book, imported.chapters)
                _toastMessage.value = "Importé : ${imported.book.titleLatin} (${imported.book.totalChapters} sections)"
            }.onFailure { err ->
                _toastMessage.value = "Échec de l'import : ${err.localizedMessage ?: "format non pris en charge"}"
            }
        }
    }

    suspend fun getLibraryBook(bookId: String): LibraryBookEntity? = libraryRepo.getBook(bookId)
    suspend fun getLibraryChapterHeaders(bookId: String): List<ChapterHeader> = libraryRepo.getChapterHeaders(bookId)
    suspend fun getLibraryChapter(bookId: String, chapterIndex: Int): LibraryChapterEntity? = libraryRepo.getChapter(bookId, chapterIndex)
    suspend fun searchInLibraryBook(bookId: String, query: String): List<LibraryChapterEntity> = libraryRepo.searchInBook(bookId, query)
    fun observeLibraryBookmarks(bookId: String): Flow<List<LibraryBookmarkEntity>> = libraryRepo.observeBookmarksForBook(bookId)
    suspend fun getLibraryProgress(bookId: String): LibraryProgressEntity? = libraryRepo.getProgress(bookId)

    fun toggleLibraryFavorite(bookId: String, favorite: Boolean) {
        viewModelScope.launch { libraryRepo.toggleFavorite(bookId, favorite) }
    }

    fun addLibraryBookmark(bookId: String, chapterIndex: Int, pageIndex: Int, label: String, excerpt: String) {
        viewModelScope.launch { libraryRepo.addBookmark(bookId, chapterIndex, pageIndex, label, excerpt) }
    }

    fun deleteLibraryBookmark(id: Long) {
        viewModelScope.launch { libraryRepo.deleteBookmark(id) }
    }

    fun saveLibraryProgress(bookId: String, chapterIndex: Int, pageIndex: Int, addSeconds: Long = 0L) {
        viewModelScope.launch { libraryRepo.saveProgress(bookId, chapterIndex, pageIndex, addSeconds = addSeconds) }
    }

    fun deleteLibraryBook(book: LibraryBookEntity) {
        viewModelScope.launch {
            libraryRepo.deleteBookAndFile(book)
            _toastMessage.value = "Ouvrage supprimé de l'appareil."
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
            val already = downloads.value.find { it.id == id && it.status == "COMPLETED" }
            if (already != null) {
                _toastMessage.value = "${meta.nameLatin} est déjà téléchargée hors ligne."
                return@launch
            }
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
            val already = downloads.value.find { it.id == id && it.status == "COMPLETED" }
            if (already != null && already.localPath?.let { File(it).exists() } == true) {
                _toastMessage.value = "${meta.nameLatin} (${reciter.nameLatin}) est déjà disponible hors ligne."
                return@launch
            }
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

    fun enqueueFullTafsirDownload(editionId: String, label: String) {
        val id = "tafsir_$editionId"
        viewModelScope.launch {
            val item = DownloadItemEntity(
                id = id,
                title = "Tafsir complet : $label",
                subtitle = "114 sourates · 6 236 versets ($editionId)",
                contentType = "FULL_QURAN_TAFSIR",
                language = "ar",
                url = "https://api.alquran.cloud/v1/quran/$editionId",
                estimatedBytes = 4_800_000L,
                status = "QUEUED",
            )
            repo.upsertDownload(item)
            DownloadWorker.enqueue(app, id, settings.value.wifiOnlyDownloads)
            _toastMessage.value = "Téléchargement du Tafsir $label lancé."
        }
    }

    fun enqueueRiwayaDownload(riwayaId: String) {
        val info = RiwayaCatalog.byId(riwayaId)
        val url = info.downloadUrl ?: return
        val id = "riwaya_$riwayaId"
        viewModelScope.launch {
            val item = DownloadItemEntity(
                id = id,
                title = "Coran complet · ${info.nameFr}",
                subtitle = "${info.nameAr} · 114 sourates / 6 236 versets",
                contentType = "RIWAYA_PACK",
                language = "ar",
                url = url,
                estimatedBytes = info.estimatedBytes,
                status = "QUEUED",
            )
            repo.upsertDownload(item)
            DownloadWorker.enqueue(app, id, settings.value.wifiOnlyDownloads)
            _toastMessage.value = "Téléchargement ${info.nameFr} lancé."
        }
    }

    fun enqueueFullReciterDownload(reciterId: String) {
        enqueueSurahAudioRange(QuranCatalog.allSurahs.map { it.number }, reciterId)
    }

    fun enqueueSurahAudioRange(surahNumbers: List<Int>, reciterId: String) {
        val reciter = IslamicCatalog.reciters.find { it.id == reciterId } ?: IslamicCatalog.reciters.first()
        val lang = settings.value.language
        val targetNumbers = surahNumbers.distinct().filter { it in 1..114 }.sorted()
        if (targetNumbers.isEmpty()) return
        viewModelScope.launch {
            var queued = 0
            targetNumbers.forEach { num ->
                val meta = QuranCatalog.allSurahs.find { it.number == num } ?: return@forEach
                val id = "audio_${reciter.id}_${meta.number}"
                val already = downloads.value.find { it.id == id && it.status == "COMPLETED" }
                if (already == null || already.localPath?.let { File(it).exists() } != true) {
                    val item = DownloadItemEntity(
                        id = id,
                        title = pickLang(
                            lang,
                            "${meta.number}. ${meta.nameArabic}",
                            "${meta.number}. ${meta.nameLatin}",
                            "${meta.number}. ${meta.nameLatin}"
                        ),
                        subtitle = pickLang(
                            lang,
                            "${reciter.nameArabic} · صوتي",
                            "${reciter.nameLatin} · MP3",
                            "${reciter.nameLatin} · MP3",
                            "${reciter.nameLatin} · MP3",
                        ),
                        contentType = "SURAH_AUDIO",
                        language = "ar",
                        reciterId = reciter.id,
                        surahNumber = meta.number,
                        url = reciter.surahUrl(meta.number),
                        estimatedBytes = (meta.ayahCount * 180_000L).coerceAtLeast(350_000L),
                        status = "QUEUED",
                    )
                    repo.upsertDownload(item)
                    DownloadWorker.enqueue(app, id, settings.value.wifiOnlyDownloads)
                    queued++
                }
            }
            _toastMessage.value = if (queued == 0) {
                pickLang(
                    lang,
                    "السور المختارة محمّلة مسبقاً.",
                    "Les sourates sélectionnées sont déjà téléchargées.",
                    "Selected surahs are already downloaded."
                )
            } else {
                pickLang(
                    lang,
                    "تمت إضافة $queued سورة إلى قائمة التحميل.",
                    "$queued sourate(s) ajoutée(s) à la file de téléchargement.",
                    "Added $queued surah(s) to the download queue."
                )
            }
        }
    }

    fun enqueueHadithCollectionDownload(collectionId: String, includeTranslations: Boolean) {
        val info = HadithCatalog.byId(collectionId) ?: return
        if (info.availability != "FULL_DOWNLOADABLE") {
            _toastMessage.value = "Source ouverte complète indisponible pour ${info.titleLatin}."
            return
        }
        val id = "hadith_$collectionId"
        val langs = if (includeTranslations) info.availableLanguages.joinToString(",") else "ar"
        val est = if (includeTranslations) info.estimatedWithTranslationsBytes else info.estimatedArBytes
        viewModelScope.launch {
            val item = DownloadItemEntity(
                id = id,
                title = "${info.titleLatin} · ${info.titleAr}",
                subtitle = "${info.approxTotalHadiths} hadiths approx. ($langs)",
                contentType = "HADITH_PACK",
                language = langs,
                url = info.editionUrl("ar").orEmpty(),
                estimatedBytes = est,
                status = "QUEUED",
            )
            repo.upsertDownload(item)
            DownloadWorker.enqueue(app, id, settings.value.wifiOnlyDownloads)
        }
    }

    fun enqueueAllHadithCollections(collectionIds: List<String>, includeTranslations: Boolean) {
        collectionIds.forEach { enqueueHadithCollectionDownload(it, includeTranslations) }
        if (collectionIds.isNotEmpty()) {
            _toastMessage.value = "${collectionIds.size} collections de hadiths mises en file de téléchargement."
        }
    }

    fun deleteHadithCollection(collectionId: String) {
        DownloadWorker.cancel(app, "hadith_$collectionId")
        viewModelScope.launch {
            hadithDao.deleteCollectionEntries(collectionId)
            hadithDao.deleteCollectionMeta(collectionId)
            repo.deleteDownload("hadith_$collectionId")
            _toastMessage.value = "Collection supprimée du stockage local."
        }
    }

    fun deleteAllHadithDownloads() {
        HadithCatalog.downloadableCollections.forEach { DownloadWorker.cancel(app, "hadith_${it.id}") }
        viewModelScope.launch {
            hadithDao.clearAllEntries()
            hadithDao.clearAllMeta()
            downloads.value.filter { it.contentType == "HADITH_PACK" }.forEach { repo.deleteDownload(it.id) }
            _toastMessage.value = "Toutes les collections téléchargées ont été supprimées."
        }
    }

    fun pauseDownload(id: String) {
        DownloadWorker.cancel(app, id)
        viewModelScope.launch {
            val existing = downloads.value.find { it.id == id } ?: return@launch
            repo.upsertDownload(existing.copy(status = "PAUSED", updatedAt = System.currentTimeMillis()))
        }
    }

    fun resumeDownload(id: String) {
        viewModelScope.launch {
            val existing = downloads.value.find { it.id == id } ?: return@launch
            repo.upsertDownload(existing.copy(status = "QUEUED", errorMessage = null, updatedAt = System.currentTimeMillis()))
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
            when {
                item.contentType == "HADITH_PACK" -> {
                    val colId = item.id.removePrefix("hadith_")
                    hadithDao.deleteCollectionEntries(colId)
                    hadithDao.deleteCollectionMeta(colId)
                }
                item.contentType == "RIWAYA_PACK" -> {
                    val rId = item.id.removePrefix("riwaya_")
                    if (rId != RiwayaCatalog.WARSH_ID) riwayaDao.deleteRiwaya(rId)
                }
                else -> item.localPath?.let { path ->
                    if (!path.startsWith("room://")) runCatching { File(path).delete() }
                }
            }
            repo.deleteDownload(item.id)
        }
    }

    // ---- Paginated Hadith Queries ----

    suspend fun loadHadithPage(collectionId: String, language: String, page: Int, pageSize: Int = 25): List<HadithEntryEntity> =
        hadithDao.getPage(collectionId, language, pageSize, page * pageSize)

    suspend fun searchHadithCollection(collectionId: String, language: String, query: String): List<HadithEntryEntity> =
        hadithDao.searchInCollection(collectionId, language, query.trim())

    suspend fun getHadithTranslations(collectionId: String, hadithNumber: Int): List<HadithEntryEntity> =
        hadithDao.getTranslationsForNumber(collectionId, hadithNumber)

    // ---- Al-Maktaba Al-Shamela MCP Live Integration ----

    fun searchShamela(query: String, authorQuery: String = "", bookQuery: String = "") {
        if (query.isBlank()) return
        shamelaSearchJob?.cancel()
        shamelaSearchJob = viewModelScope.launch {
            _shamelaLoading.value = true
            _shamelaError.value = null
            shamelaClient.search(query = query, authorQuery = authorQuery, bookQuery = bookQuery)
                .onSuccess { hits -> _shamelaHits.value = hits }
                .onFailure { err ->
                    _shamelaError.value = err.localizedMessage ?: "Connexion à Shamela MCP impossible."
                }
            _shamelaLoading.value = false
        }
    }

    fun openShamelaPage(bookId: Int, pageId: Int) {
        viewModelScope.launch {
            _shamelaLoading.value = true
            _shamelaError.value = null
            shamelaClient.openPage(bookId, pageId)
                .onSuccess { page -> _activeShamelaPage.value = page }
                .onFailure { err ->
                    _shamelaError.value = err.localizedMessage ?: "Impossible d'ouvrir la page."
                }
            _shamelaLoading.value = false
        }
    }

    fun closeShamelaPage() {
        _activeShamelaPage.value = null
    }

    fun saveShamelaPageOffline(page: ShamelaPage) {
        saveShamelaPagesOffline(page, maxPages = 1)
    }

    fun cancelShamelaBatchSave() {
        shamelaSaveJob?.cancel()
        shamelaSaveJob = null
        _shamelaSaveProgress.value = null
    }

    fun saveShamelaPagesOffline(startPage: ShamelaPage, maxPages: Int) {
        val safeMax = maxPages.coerceIn(1, 10)
        val lang = settings.value.language
        shamelaSaveJob?.cancel()
        shamelaSaveJob = viewModelScope.launch {
            val collectedPages = ArrayList<ShamelaPage>()
            var current: ShamelaPage? = startPage
            var count = 0
            while (current != null && count < safeMax) {
                collectedPages += current
                count++
                _shamelaSaveProgress.value = pickLang(
                    lang,
                    "حفظ الصفحة $count من $safeMax…",
                    "Enregistrement page $count sur $safeMax…",
                    "Saving page $count of $safeMax…"
                )
                val nextId = current.nextPageId
                if (count < safeMax && nextId != null) {
                    kotlinx.coroutines.delay(250L)
                    val nextRes = shamelaClient.openPage(startPage.bookId, nextId)
                    current = nextRes.getOrNull()
                    if (current == null) break
                } else {
                    break
                }
            }

            if (collectedPages.isNotEmpty()) {
                val bookId = if (collectedPages.size == 1) {
                    "shamela_saved_${startPage.bookId}_${startPage.pageId}"
                } else {
                    "shamela_book_${startPage.bookId}_${startPage.pageId}_${collectedPages.size}"
                }
                val chapters = collectedPages.mapIndexed { idx, p ->
                    LibraryChapterEntity(
                        bookId = bookId,
                        chapterIndex = idx,
                        title = p.citationLabel,
                        pageLabel = pickLang(lang, "ص ${p.pageId}", "p. ${p.pageId}", "p. ${p.pageId}"),
                        content = p.text,
                    )
                }
                val totalBytes = collectedPages.sumOf { it.text.toByteArray(Charsets.UTF_8).size.toLong() }
                val book = LibraryBookEntity(
                    id = bookId,
                    titleAr = startPage.citationLabel,
                    titleLatin = startPage.citationLabel,
                    authorAr = "المكتبة الشاملة",
                    authorLatin = "Al-Maktaba Al-Shamela",
                    category = "sciences",
                    language = "ar",
                    sourceId = "shamela",
                    sourceName = pickLang(lang, "المكتبة الشاملة", "Al-Maktaba Al-Shamela", "Al-Maktaba Al-Shamela"),
                    edition = "shamela.ws/book/${startPage.bookId}/${startPage.pageId}",
                    officialUrl = startPage.citationUrl,
                    license = pickLang(lang, "نسخة شخصية للدراسة", "Copie personnelle d'étude", "Personal study copy"),
                    rightsNote = pickLang(
                        lang,
                        "صفحات محفوظة للقراءة دون إنترنت من الخادم الرسمي للمكتبة الشاملة.",
                        "Pages enregistrées hors ligne depuis le serveur MCP officiel en lecture seule.",
                        "Pages saved offline from the official read-only Shamela MCP server."
                    ),
                    accessType = "LOCAL_IMPORT",
                    format = "TXT",
                    description = startPage.text.take(200),
                    fileSizeBytes = totalBytes,
                    totalChapters = chapters.size,
                    isDownloaded = true,
                    verificationStatus = "shamela_mcp_live",
                )
                libraryRepo.saveImportedBook(book, chapters)
                _lastSavedShamelaBookId.value = bookId
                _toastMessage.value = pickLang(
                    lang,
                    "تم حفظ ${chapters.size} صفحة في مكتبتك للقراءة دون إنترنت.",
                    "${chapters.size} page(s) Shamela enregistrée(s) hors ligne dans la Bibliothèque.",
                    "Saved ${chapters.size} Shamela page(s) offline to your Library."
                )
            }
            _shamelaSaveProgress.value = null
        }
    }

    // ---- World Islamic Radio ----

    fun refreshLiveRadios() {
        val lang = settings.value.language
        viewModelScope.launch {
            _radioLoading.value = true
            _radioError.value = null
            IslamicRadioCatalog.fetchLiveRadios(lang)
                .onSuccess { list ->
                    _worldRadios.value = list
                    _toastMessage.value = pickLang(
                        lang,
                        "تم تحديث الإذاعات: ${list.size} محطة مباشرة.",
                        "Radios mises à jour : ${list.size} stations en direct.",
                        "Radios refreshed: ${list.size} live stations."
                    )
                }
                .onFailure { err ->
                    _radioError.value = err.localizedMessage ?: pickLang(
                        lang,
                        "تعذّر تحديث قائمة الإذاعات.",
                        "Impossible d'actualiser les stations.",
                        "Could not refresh radio stations."
                    )
                }
            _radioLoading.value = false
        }
    }

    fun toggleFavoriteRadio(stationId: String) {
        viewModelScope.launch { prefs.toggleFavoriteRadio(stationId) }
    }

    fun playWorldRadio(station: WorldRadioStation) {
        val lang = settings.value.language
        audio.playRadio(
            title = station.name(lang),
            subtitle = station.desc(lang),
            url = station.streamUrl,
            stationId = station.id
        )
    }

    // ---- Online Islamic Books Search & Direct Download (Internet Archive) ----

    fun searchOnlineBooks(query: String, languageFilter: String = "all") {
        val lang = settings.value.language
        onlineBookSearchJob?.cancel()
        onlineBookSearchJob = viewModelScope.launch {
            _onlineBookLoading.value = true
            _onlineBookError.value = null
            OnlineBookSearchClient.searchBooks(query, languageFilter)
                .onSuccess { items ->
                    _onlineBooks.value = items
                    if (items.isEmpty()) {
                        _toastMessage.value = pickLang(
                            lang,
                            "لم يتم العثور على كتب مطابقة.",
                            "Aucun livre correspondant trouvé.",
                            "No matching books found.",
                            "No se encontraron libros coincidentes."
                        )
                    }
                }
                .onFailure { err ->
                    _onlineBookError.value = err.localizedMessage?.takeUnless { lang == AppLanguage.AR } ?: pickLang(
                        lang,
                        "تعذّر البحث في الإنترنت.",
                        "Erreur de recherche en ligne.",
                        "Online search failed.",
                        "Error en la búsqueda en línea."
                    )
                }
            _onlineBookLoading.value = false
        }
    }

    fun downloadAndImportOnlineBook(item: OnlineBookResult) {
        val lang = settings.value.language
        if (_downloadingBookId.value != null) {
            _toastMessage.value = pickLang(
                lang,
                "يوجد تحميل كتاب جارٍ حالياً.",
                "Un téléchargement de livre est déjà en cours.",
                "A book download is already in progress.",
                "Ya hay una descarga de libro en curso."
            )
            return
        }
        viewModelScope.launch {
            _downloadingBookId.value = item.identifier
            _downloadingBookProgress.value = 0
            try {
                val filesRes = OnlineBookSearchClient.fetchDownloadableFiles(item.identifier)
                val files = filesRes.getOrThrow()
                val chosen = files.firstOrNull()
                    ?: throw IllegalStateException(
                        pickLang(
                            lang,
                            "لا يتوفر ملف نصي أو كتاب مناسب للتحميل.",
                            "Aucun fichier téléchargeable léger (TXT/EPUB/PDF) disponible.",
                            "No downloadable TXT/EPUB/PDF file available.",
                            "No hay archivo TXT/EPUB/PDF descargable disponible."
                        )
                    )
                val downloadedFile = OnlineBookSearchClient.downloadBookToTempFile(
                    context = app,
                    item = item,
                    file = chosen,
                    onProgress = { pct -> _downloadingBookProgress.value = pct }
                ).getOrThrow()

                val imported = bookImporter.importFromUri(android.net.Uri.fromFile(downloadedFile))
                    .getOrThrow()

                val bookId = "archive_${item.identifier}"
                val normalizedBook = imported.book.copy(
                    id = bookId,
                    titleAr = item.title,
                    titleLatin = item.title,
                    authorAr = item.creator.ifBlank { imported.book.authorAr },
                    authorLatin = item.creator.ifBlank { imported.book.authorLatin },
                    language = item.language.lowercase().take(2).ifBlank { imported.book.language },
                    sourceId = "archive",
                    sourceName = "Internet Archive",
                    officialUrl = item.detailsUrl,
                    license = item.licenseUrl.ifBlank { pickLang(lang, "متاح عام / راجع صفحة المصدر", "Accès ouvert / voir fiche source", "Open access / check source page", "Acceso abierto / ver ficha") },
                    description = item.description.ifBlank { imported.book.description },
                    isDownloaded = true,
                    verificationStatus = "archive_downloaded",
                )
                val normalizedChapters = imported.chapters.map { ch -> ch.copy(bookId = bookId) }
                libraryRepo.saveImportedBook(normalizedBook, normalizedChapters)
                runCatching { downloadedFile.delete() }
                _lastImportedOnlineBookId.value = bookId
                _toastMessage.value = pickLang(
                    lang,
                    "تم تحميل الكتاب وحفظه في مكتبتك: ${item.title}",
                    "Livre téléchargé dans votre Bibliothèque : ${item.title}",
                    "Book downloaded to your Library: ${item.title}",
                    "Libro descargado en tu biblioteca: ${item.title}"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _toastMessage.value = pickLang(
                    lang,
                    "تعذّر تحميل الكتاب حالياً.",
                    "Échec du téléchargement : ${e.localizedMessage ?: "erreur"}",
                    "Download failed: ${e.localizedMessage ?: "error"}",
                    "Error al descargar: ${e.localizedMessage ?: "error"}"
                )
            } finally {
                _downloadingBookId.value = null
                _downloadingBookProgress.value = 0
            }
        }
    }

    // ---- Prayer Calculations ----

    fun computeTodayPrayers(s: UserSettings = settings.value): DailyPrayerTimes =
        computePrayersForDate(s = s, dateCal = null)

    fun computePrayersForDate(
        s: UserSettings = settings.value,
        dateCal: java.util.Calendar?,
    ): DailyPrayerTimes {
        val loc = com.example.data.catalog.WorldRegionsCatalog.resolveActiveLocation(s)
        val method = PrayerMethod.fromId(s.calculationMethodId)
        val juristic = AsrJuristic.fromId(s.asrJuristic)
        val highLatRule = HighLatitudeRule.fromId(s.highLatitudeRule)
        val effectiveCal = dateCal ?: java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone(loc.timeZoneId))
        if (s.prayerSource == "aladhan" && dateCal == null && s.alAdhanCachedJson.isNotBlank()) {
            val todayIso = com.example.data.remote.AlAdhanClient.currentIsoDate(loc.timeZoneId)
            val cached = com.example.data.remote.AlAdhanClient.decodeCachedJson(s.alAdhanCachedJson)
            if (cached != null &&
                cached.isoDate == todayIso &&
                cached.methodId == method.id &&
                cached.asrJuristicId.equals(juristic.id, ignoreCase = true) &&
                kotlin.math.abs(cached.lat - loc.latitude) < 0.05 &&
                kotlin.math.abs(cached.lng - loc.longitude) < 0.05
            ) {
                return com.example.data.remote.AlAdhanClient.toDailyPrayerTimes(
                    cached = cached,
                    fajrOffsetMin = s.fajrOffsetMin,
                    dhuhrOffsetMin = s.dhuhrOffsetMin,
                    asrOffsetMin = s.asrOffsetMin,
                    maghribOffsetMin = s.maghribOffsetMin,
                    ishaOffsetMin = s.ishaOffsetMin,
                    dateCalendar = effectiveCal,
                    highLatitudeRule = highLatRule,
                )
            }
        }
        return PrayerTimeCalculator.calculate(
            latitude = loc.latitude,
            longitude = loc.longitude,
            timeZoneId = loc.timeZoneId,
            method = method,
            fajrOffsetMin = s.fajrOffsetMin,
            dhuhrOffsetMin = s.dhuhrOffsetMin,
            asrOffsetMin = s.asrOffsetMin,
            maghribOffsetMin = s.maghribOffsetMin,
            ishaOffsetMin = s.ishaOffsetMin,
            dateCalendar = effectiveCal,
            computeTomorrow = dateCal == null,
            asrJuristic = juristic,
            highLatitudeRule = highLatRule,
        )
    }

    fun scheduleAdhanNotifications() {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            runCatching { PrayerAlarmScheduler.scheduleDailyPrayers(app) }
        }
    }

    fun republishPersistentPrayerNotification() {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            runCatching { com.example.service.PersistentPrayerNotificationManager.syncNotificationAndSchedule(app) }
        }
    }

    fun setPersistentPrayerNotifConfig(
        enabled: Boolean? = null,
        showFollowing: Boolean? = null,
        showCity: Boolean? = null,
        useChronometer: Boolean? = null,
    ) = viewModelScope.launch {
        prefs.setPersistentPrayerNotifConfig(
            enabled = enabled,
            showFollowing = showFollowing,
            showCity = showCity,
            useChronometer = useChronometer,
        )
        republishPersistentPrayerNotification()
    }

    fun testAdhanAlert() {
        val lang = settings.value.language
        PrayerAlarmScheduler.showNotification(
            context = app,
            title = pickLang(lang, "بسم الله · تجربة الأذان", "Bismillah · Test Adhan", "Bismillah · Adhan Test", "Bismillah · Prueba de Adhan"),
            body = pickLang(
                lang,
                "تنبيهات الصلاة مفعّلة وتعمل بنجاح.",
                "Les alertes de prière sont actives et fonctionnelles.",
                "Prayer alerts are active and working properly.",
                "Las alertas de oración están activas y funcionando."
            ),
            isFajrSpecial = settings.value.fajrAdhanSpecial,
            notificationId = 9999
        )
    }

    // ---- Documentary AI Assistant ----

    private var activeAiJob: kotlinx.coroutines.Job? = null
    private var lastAiQuestion: String? = null

    fun askAi(question: String, appendUserMessage: Boolean = true) {
        val trimmed = question.trim()
        if (trimmed.isBlank() || !settings.value.aiEnabled) return

        // Cancel any previous in-flight generation to prevent overlapping stream corruption
        activeAiJob?.cancel()
        lastAiQuestion = trimmed

        val priorHistory = _chatMessages.value
        if (appendUserMessage) {
            val userMsg = AiChatMessage(id = UUID.randomUUID().toString(), isUser = true, text = trimmed)
            _chatMessages.update { it + userMsg }
        }
        _aiState.value = AiUiState.Loading

        activeAiJob = viewModelScope.launch {
            try {
                // Multi-source documentary retrieval BEFORE AI generation
                val sNow = settings.value
                val lNow = sNow.language
                val (citations, contextSnippet) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    val keywords = com.example.ai.AiRagQueryHelper.extractKeywords(trimmed)

                    val quranDef = async {
                        if (!sNow.aiSourceQuran) emptyList()
                        else repo.searchAyahs(trimmed).take(4)
                    }
                    val chaptersDef = async {
                        if (!sNow.aiSourceLibrary) emptyList()
                        else libraryRepo.searchAllChapters(trimmed).take(2)
                    }
                    val roomHadithsDef = async {
                        if (!sNow.aiSourceHadith) emptyList()
                        else hadithDao.searchAcrossAll(trimmed).take(2)
                    }
                    val catalogHadithsDef = async(kotlinx.coroutines.Dispatchers.Default) {
                        if (!sNow.aiSourceHadith || keywords.isEmpty()) emptyList()
                        else com.example.ai.AiRagQueryHelper.rankAndTake(
                            items = IslamicCatalog.hadiths,
                            keywords = keywords,
                            limit = 2,
                            titleSelector = { "${it.topic} ${it.collection} ${it.collectionAr}" },
                            bodySelector = { "${it.arabic} ${it.fr} ${it.en}" }
                        )
                    }
                    val articlesDef = async(kotlinx.coroutines.Dispatchers.Default) {
                        if (!sNow.aiSourceLibrary || keywords.isEmpty()) emptyList()
                        else com.example.ai.AiRagQueryHelper.rankAndTake(
                            items = IslamicCatalog.libraryArticles,
                            keywords = keywords,
                            limit = 2,
                            titleSelector = { "${it.titleAr} ${it.titleFr} ${it.titleEn} ${it.category}" },
                            bodySelector = { "${it.bodyAr} ${it.bodyFr} ${it.bodyEn} ${it.author} ${it.reference}" }
                        )
                    }

                    val foundCitations = mutableListOf<AiSourceCitation>()
                    val excerptLines = mutableListOf<String>()

                    val quranHits = quranDef.await()
                    val matchingAyahs = com.example.ai.AiRagQueryHelper.rankAndTake(
                        items = quranHits,
                        keywords = keywords,
                        limit = 3,
                        titleSelector = { "${it.surahNumber}:${it.ayahNumber}" },
                        bodySelector = { "${it.textUthmani} ${it.translationFr} ${it.translationEn} ${it.tafsirMuyassar}" }
                    ).ifEmpty { quranHits.take(3) }

                    matchingAyahs.forEach { a ->
                        val surahObj = QuranCatalog.surahByNumber(a.surahNumber)
                        val label = if (lNow == AppLanguage.AR) {
                            "سورة ${surahObj?.nameArabic ?: a.surahNumber} ${a.surahNumber}:${a.ayahNumber}"
                        } else {
                            "${surahObj?.nameLatin ?: "Surah ${a.surahNumber}"} ${a.surahNumber}:${a.ayahNumber}"
                        }
                        foundCitations += AiSourceCitation("QURAN", label, a.source)
                        val tafsirPart = a.tafsirMuyassar.ifBlank { a.tafsirIbnKathir.ifBlank { a.tafsirSadi } }
                        val transPart = when (lNow) {
                            AppLanguage.AR -> ""
                            AppLanguage.FR -> " | FR: ${a.translationFr}"
                            AppLanguage.EN, AppLanguage.ES -> " | EN: ${a.translationEn.ifBlank { a.translationFr }}"
                        }
                        excerptLines += com.example.ai.AiRagQueryHelper.compactSnippet(
                            "${if (lNow == AppLanguage.AR) "سورة ${surahObj?.nameArabic ?: a.surahNumber}" else "Surah ${surahObj?.nameLatin ?: a.surahNumber}"} (${a.surahNumber}:${a.ayahNumber}) — ${a.textUthmani}$transPart | Tafsir: $tafsirPart"
                        )
                    }

                    catalogHadithsDef.await().forEach { h ->
                        val colLabel = if (lNow == AppLanguage.AR) h.collectionLabel(lNow) else h.collection
                        val refLabel = if (lNow == AppLanguage.AR) h.referenceLabel(lNow, sNow.useArabicIndicNumerals) else h.reference
                        foundCitations += AiSourceCitation("HADITH", "$colLabel ($refLabel)", h.gradingLabel(lNow))
                        val transPart = when (lNow) {
                            AppLanguage.AR -> ""
                            AppLanguage.FR -> " | FR: ${h.fr}"
                            AppLanguage.EN, AppLanguage.ES -> " | EN: ${h.en.ifBlank { h.fr }}"
                        }
                        excerptLines += com.example.ai.AiRagQueryHelper.compactSnippet(
                            "Hadith [$colLabel - $refLabel - ${h.gradingLabel(lNow)}]: ${h.arabic}$transPart"
                        )
                    }

                    articlesDef.await().forEach { art ->
                        val artTitle = pickLang(lNow, art.titleAr, art.titleFr, art.titleEn, art.titleEn)
                        val artBody = pickLang(lNow, art.bodyAr, art.bodyFr, art.bodyEn, art.bodyEn)
                        foundCitations += AiSourceCitation("ARTICLE", artTitle, "${art.author} · ${art.reference}")
                        excerptLines += com.example.ai.AiRagQueryHelper.compactSnippet(
                            "Article [$artTitle - ${art.author} - ${art.reference}]: $artBody"
                        )
                    }

                    chaptersDef.await().forEach { ch ->
                        val bookMeta = libraryRepo.getBook(ch.bookId)
                        val bookLabel = if (lNow == AppLanguage.AR) (bookMeta?.titleAr ?: ch.bookId) else (bookMeta?.titleLatin ?: ch.bookId)
                        val authorLabel = if (lNow == AppLanguage.AR) (bookMeta?.authorAr ?: "") else (bookMeta?.authorLatin ?: "")
                        foundCitations += AiSourceCitation("BOOK", "$bookLabel (${ch.pageLabel.ifBlank { ch.title }})", authorLabel)
                        excerptLines += com.example.ai.AiRagQueryHelper.compactSnippet(
                            "Book [$bookLabel - $authorLabel - ${ch.title}]: ${ch.content}"
                        )
                    }

                    roomHadithsDef.await().forEach { h ->
                        val colObj = HadithCatalog.byId(h.collectionId)
                        val col = if (lNow == AppLanguage.AR) (colObj?.titleAr ?: h.collectionId) else (colObj?.titleLatin ?: h.collectionId)
                        foundCitations += AiSourceCitation("HADITH", "$col #${h.hadithNumber}", h.grading.ifBlank { h.source })
                        excerptLines += com.example.ai.AiRagQueryHelper.compactSnippet(
                            "Hadith [$col #${h.hadithNumber} - ${h.bookName}]: ${h.text}"
                        )
                    }
                    foundCitations.distinctBy { it.label } to com.example.ai.AiRagQueryHelper.joinWithBudget(excerptLines)
                }

                val s = settings.value
                val activeProfile = com.example.ai.AlFaqihProfile.fromId(s.aiProfileId)
                val systemPromptOverride = com.example.ai.AlFaqihCatalog.buildSystemPrompt(
                    profile = activeProfile,
                    personality = com.example.ai.AiPersonality.fromId(s.aiPersonality),
                    tone = com.example.ai.AiTone.fromId(s.aiTone),
                    depth = com.example.ai.AiDepth.fromId(s.aiDepth),
                    madhhabId = s.selectedMadhhabId,
                )
                val connections = com.example.data.preferences.UserPreferencesRepository.resolveAiConnections(s)
                    .filter { it.enabled }

                val result = if (connections.isNotEmpty()) {
                    val active = connections.find { it.slot == s.activeAiConnectionId } ?: connections.first()
                    val backup = connections.find { it.slot == s.backupAiConnectionId && it.slot != active.slot }
                        ?: connections.firstOrNull { it.slot != active.slot }
                    aiAssistant.askWithConnections(
                        question = trimmed,
                        history = priorHistory,
                        lang = s.language,
                        contextSnippet = contextSnippet,
                        primary = active to apiKeyStore.getApiKey(active.slot),
                        backup = backup?.let { it to apiKeyStore.getApiKey(it.slot) },
                        autoFailover = s.aiAutoFailover,
                        systemPromptOverride = systemPromptOverride,
                        onChunk = { partial -> _aiState.value = AiUiState.Streaming(partial) }
                    )
                } else {
                    val primaryProfile = buildAiProfile(ApiKeyStore.SLOT_PRIMARY, s)
                    val fallbackProfile = buildAiProfile(ApiKeyStore.SLOT_FALLBACK, s)
                    val primaryKey = apiKeyStore.getApiKey(ApiKeyStore.SLOT_PRIMARY)
                    val fallbackKey = apiKeyStore.getApiKey(ApiKeyStore.SLOT_FALLBACK)
                    aiAssistant.askWithDualProviders(
                        question = trimmed,
                        history = priorHistory,
                        lang = s.language,
                        contextSnippet = contextSnippet,
                        primaryProfile = primaryProfile,
                        primaryApiKey = primaryKey,
                        fallbackProfile = fallbackProfile,
                        fallbackApiKey = fallbackKey,
                        systemPromptOverride = systemPromptOverride,
                        onChunk = { partial -> _aiState.value = AiUiState.Streaming(partial) }
                    )
                }
                val l = s.language
                if (result.text.isNotBlank()) {
                    val cal = java.util.Calendar.getInstance()
                    val todayIso = "%04d-%02d-%02d".format(
                        cal.get(java.util.Calendar.YEAR),
                        cal.get(java.util.Calendar.MONTH) + 1,
                        cal.get(java.util.Calendar.DAY_OF_MONTH),
                    )
                    _chatMessages.update {
                        it + AiChatMessage(
                            id = UUID.randomUUID().toString(),
                            isUser = false,
                            text = result.text,
                            sources = citations,
                            providerUsed = result.providerUsed,
                            profileId = activeProfile.id,
                            generatedDate = todayIso,
                        )
                    }
                    _aiState.value = AiUiState.Idle
                } else {
                    _aiState.value = AiUiState.Error(
                        pickLang(
                            l,
                            "تم استلام رد فارغ من المزوّد.",
                            "Réponse vide reçue du fournisseur.",
                            "Empty response received from provider.",
                            "Respuesta vacía recibida del proveedor."
                        )
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("RafiqViewModel", "AI timed out", e)
                val l = settings.value.language
                _aiState.value = AiUiState.Error(
                    pickLang(
                        l,
                        "انتهت مهلة الاتصال. تحقّق من الشبكة أو أضف اتصالاً احتياطياً.",
                        "Délai dépassé. Vérifiez votre connexion ou configurez une API de secours.",
                        "Request timed out. Check your connection or configure a fallback provider.",
                        "Tiempo de espera agotado. Revisa tu conexión o configura una API de respaldo."
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("RafiqViewModel", "AI error", e)
                val l = settings.value.language
                _aiState.value = AiUiState.Error(
                    e.localizedMessage?.takeUnless { l == AppLanguage.AR } ?: pickLang(
                        l,
                        "حدث خطأ في المساعد الذكي.",
                        "Erreur de l'assistant IA.",
                        "AI assistant error.",
                        "Error del asistente de IA."
                    )
                )
            }
        }
    }

    fun retryLastAi() {
        val last = lastAiQuestion ?: _chatMessages.value.lastOrNull { it.isUser }?.text ?: return
        askAi(last, appendUserMessage = false)
    }

    fun stopAiGeneration() {
        activeAiJob?.cancel()
        activeAiJob = null
        _aiState.value = AiUiState.Idle
    }

    fun deleteAiMessage(id: String) {
        _chatMessages.update { list -> list.filterNot { it.id == id } }
    }

    fun askContextualAi(contextLabel: String, contextExcerpt: String, question: String) {
        val lang = settings.value.language
        val composed = if (contextExcerpt.isNotBlank()) {
            val header = pickLang(lang, "مقتطف محلي موثّق:", "Extrait local vérifié :", "Verified local excerpt:", "Extracto local verificado:")
            val qLabel = pickLang(lang, "السؤال:", "Question :", "Question:", "Pregunta:")
            "[$contextLabel]\n$header\n${contextExcerpt.take(900)}\n\n$qLabel $question"
        } else {
            "[$contextLabel] $question"
        }
        askAi(composed)
    }

    fun buildAiProfile(slot: String, s: UserSettings = settings.value): AiProviderProfile =
        if (slot == ApiKeyStore.SLOT_FALLBACK) {
            AiProviderProfile(
                slot = slot,
                enabled = s.fallbackAiEnabled,
                type = AiProviderType.fromKey(s.fallbackAiType),
                name = s.fallbackAiName,
                baseUrl = s.fallbackAiBaseUrl,
                endpointPath = s.fallbackAiEndpointPath,
                modelId = s.fallbackAiModelId,
                timeoutSeconds = s.fallbackAiTimeoutSec,
                temperature = s.fallbackAiTemperature,
                maxTokens = s.fallbackAiMaxTokens,
            )
        } else {
            AiProviderProfile(
                slot = slot,
                enabled = s.primaryAiEnabled,
                type = AiProviderType.fromKey(s.primaryAiType),
                name = s.primaryAiName,
                baseUrl = s.primaryAiBaseUrl,
                endpointPath = s.primaryAiEndpointPath,
                modelId = s.primaryAiModelId,
                timeoutSeconds = s.primaryAiTimeoutSec,
                temperature = s.primaryAiTemperature,
                maxTokens = s.primaryAiMaxTokens,
            )
        }

    private val geminiNativeClient = com.example.ai.GeminiNativeClient()

    fun detectModelsForForm(
        baseUrl: String,
        typedApiKey: String,
        existingConnectionId: String?,
        providerType: AiProviderType = AiProviderType.OPENAI_COMPATIBLE,
    ) {
        val effectiveKey = typedApiKey.trim().ifBlank {
            existingConnectionId?.let { apiKeyStore.getApiKey(it) }.orEmpty()
        }
        viewModelScope.launch {
            _aiDiscoveryState.value = AiDiscoveryUiState.Loading
            val res = if (providerType == AiProviderType.GEMINI_NATIVE || baseUrl.contains("generativelanguage.googleapis.com", ignoreCase = true)) {
                geminiNativeClient.discoverModels(baseUrl = baseUrl, apiKey = effectiveKey)
            } else {
                openAiClient.discoverModels(baseUrl = baseUrl, apiKey = effectiveKey)
            }
            res
                .onSuccess { out -> _aiDiscoveryState.value = AiDiscoveryUiState.Done(out) }
                .onFailure { err ->
                    _aiDiscoveryState.value = AiDiscoveryUiState.Error(
                        err.localizedMessage ?: "Impossible de détecter les modèles."
                    )
                }
        }
    }

    fun resetDiscoveryState() {
        _aiDiscoveryState.value = AiDiscoveryUiState.Idle
    }

    fun saveAiConnection(
        profile: AiProviderProfile,
        rawApiKey: String?,
        setAsActive: Boolean,
        setAsBackup: Boolean = false,
    ) = viewModelScope.launch {
        val sNow = settings.value
        val current = com.example.data.preferences.UserPreferencesRepository.resolveAiConnections(sNow).toMutableList()
        val idx = current.indexOfFirst { it.slot == profile.slot }
        if (idx >= 0) current[idx] = profile else current.add(profile)

        val trimmedKey = rawApiKey?.trim().orEmpty()
        if (trimmedKey.isNotEmpty()) {
            apiKeyStore.saveApiKey(profile.slot, trimmedKey)
        }

        val nextActive = when {
            setAsActive -> profile.slot
            sNow.activeAiConnectionId.isBlank() || current.none { it.slot == sNow.activeAiConnectionId } -> profile.slot
            else -> sNow.activeAiConnectionId
        }
        val nextBackup = when {
            setAsBackup && profile.slot != nextActive -> profile.slot
            sNow.backupAiConnectionId == nextActive -> ""
            else -> sNow.backupAiConnectionId
        }
        prefs.saveAiConnections(current, nextActive, nextBackup, sNow.aiAutoFailover)
        _toastMessage.value = "Connexion « ${profile.name.ifBlank { profile.modelId.ifBlank { "IA" } }} » enregistrée."
    }

    fun deleteAiConnection(connectionId: String) = viewModelScope.launch {
        val sNow = settings.value
        val updated = com.example.data.preferences.UserPreferencesRepository.resolveAiConnections(sNow)
            .filterNot { it.slot == connectionId }
        apiKeyStore.deleteApiKey(connectionId)
        val nextActive = if (sNow.activeAiConnectionId == connectionId) {
            updated.firstOrNull()?.slot.orEmpty()
        } else sNow.activeAiConnectionId
        val nextBackup = if (sNow.backupAiConnectionId == connectionId || sNow.backupAiConnectionId == nextActive) {
            updated.firstOrNull { it.slot != nextActive }?.slot.orEmpty()
        } else sNow.backupAiConnectionId
        prefs.saveAiConnections(updated, nextActive, nextBackup, sNow.aiAutoFailover)
        _toastMessage.value = "Connexion et clé API supprimées."
    }

    fun setActiveAiConnection(connectionId: String) = viewModelScope.launch {
        val sNow = settings.value
        val backup = if (sNow.backupAiConnectionId == connectionId) "" else sNow.backupAiConnectionId
        val current = com.example.data.preferences.UserPreferencesRepository.resolveAiConnections(sNow)
        prefs.saveAiConnections(current, connectionId, backup, sNow.aiAutoFailover)
        _toastMessage.value = "Connexion active mise à jour."
    }

    fun setBackupAiConnection(connectionId: String?) = viewModelScope.launch {
        prefs.setBackupAiConnectionId(connectionId.orEmpty())
    }

    fun setAiAutoFailover(enabled: Boolean) = viewModelScope.launch {
        prefs.setAiAutoFailover(enabled)
    }

    fun acceptAiExternalConsent() = viewModelScope.launch {
        prefs.setAiExternalConsentAccepted(true)
    }

    fun saveAiProviderProfile(profile: AiProviderProfile) = viewModelScope.launch {
        prefs.saveAiProviderProfile(profile)
        _toastMessage.value = "Profil « ${profile.name.ifBlank { profile.slot }} » enregistré."
    }

    fun saveAiApiKey(slot: String, key: String) {
        apiKeyStore.saveApiKey(slot, key)
        _toastMessage.value = "Clé API chiffrée via Android Keystore."
    }

    fun deleteAiApiKey(slot: String) {
        apiKeyStore.deleteApiKey(slot)
        _toastMessage.value = "Clé API supprimée."
    }

    fun testAiProvider(profile: AiProviderProfile, rawKeyOverride: String? = null) {
        viewModelScope.launch {
            _aiTestResult.value = profile.slot to "Test en cours..."
            val effectiveKey = rawKeyOverride?.trim().takeIf { !it.isNullOrBlank() }
                ?: apiKeyStore.getApiKey(profile.slot)
            val res = when (profile.type) {
                AiProviderType.FIREBASE_GEMINI -> runCatching {
                    aiAssistant.askWithDualProviders(
                        question = "Réponds uniquement OK.",
                        history = emptyList(),
                        lang = settings.value.language,
                        contextSnippet = "",
                        primaryProfile = profile.copy(enabled = true),
                        primaryApiKey = "",
                        fallbackProfile = AiProviderProfile(ApiKeyStore.SLOT_FALLBACK, enabled = false),
                        fallbackApiKey = "",
                        onChunk = {}
                    ).text.take(40)
                }.map { "Connexion Firebase OK : $it" }
                AiProviderType.GEMINI_NATIVE -> geminiNativeClient.testConnection(profile, effectiveKey)
                AiProviderType.OPENAI_COMPATIBLE -> openAiClient.testConnection(profile, effectiveKey)
            }
            _aiTestResult.value = profile.slot to res.fold(
                onSuccess = { "✓ $it" },
                onFailure = { "✗ ${it.localizedMessage ?: "Échec"}" }
            )
        }
    }

    // ---- Mission Globale setters (Onboarding, Quiet Mode, Automations, Hifz, Repeat, TTS) ----
    fun setOnboardingCompleted(done: Boolean) = viewModelScope.launch { prefs.setOnboardingCompleted(done) }
    fun setFloatingMenuEnabled(enabled: Boolean) = viewModelScope.launch { prefs.setFloatingMenuEnabled(enabled) }
    fun setFloatingMenuShortcuts(keys: Set<String>) = viewModelScope.launch { prefs.setFloatingMenuShortcuts(keys) }
    fun toggleFloatingMenuShortcut(key: String) = viewModelScope.launch {
        val current = settings.value.floatingMenuShortcuts.toMutableSet()
        if (!current.add(key)) {
            if (current.size > 2) current.remove(key)
        }
        prefs.setFloatingMenuShortcuts(current)
    }
    fun setFloatingMenuPosition(side: String, verticalBias: Float) = viewModelScope.launch {
        prefs.setFloatingMenuPosition(side, verticalBias)
    }
    fun resetFloatingMenuPosition() = viewModelScope.launch {
        prefs.setFloatingMenuPosition("right", 0.0f)
    }
    fun setFloatingMenuOption(optionKey: String, enabled: Boolean) = viewModelScope.launch {
        prefs.setFloatingMenuOption(optionKey, enabled)
    }
    fun toggleFavoriteAudioKey(audioKey: String) = viewModelScope.launch {
        prefs.toggleFavoriteAudioKey(audioKey)
    }
    fun setFloatingAudioPosition(xFraction: Float, yBias: Float) = viewModelScope.launch {
        prefs.setFloatingAudioPosition(xFraction, yBias)
    }
    fun updateSmartAlarmConfig(
        useExactAlarms: Boolean? = null,
        fajrWakeEnabled: Boolean? = null,
        fajrWakeMinBefore: Int? = null,
        lastThirdEnabled: Boolean? = null,
        lastThirdOffsetMin: Int? = null,
        fastingMonThuEnabled: Boolean? = null,
        fridayKahfEnabled: Boolean? = null,
        soundMode: String? = null,
    ) = viewModelScope.launch {
        prefs.setSmartAlarmConfig(
            useExactAlarms = useExactAlarms,
            fajrWakeEnabled = fajrWakeEnabled,
            fajrWakeMinBefore = fajrWakeMinBefore,
            lastThirdEnabled = lastThirdEnabled,
            lastThirdOffsetMin = lastThirdOffsetMin,
            fastingMonThuEnabled = fastingMonThuEnabled,
            fridayKahfEnabled = fridayKahfEnabled,
            soundMode = soundMode,
        )
        scheduleAdhanNotifications()
    }
    fun upsertCustomAlarm(entry: com.example.domain.CustomAlarmEntry) = viewModelScope.launch {
        val list = com.example.domain.CustomAlarmsCodec.decode(settings.value.customAlarmsJson).toMutableList()
        val idx = list.indexOfFirst { it.id == entry.id }
        if (idx >= 0) list[idx] = entry else list.add(entry)
        prefs.setCustomAlarmsJson(com.example.domain.CustomAlarmsCodec.encode(list))
        scheduleAdhanNotifications()
    }
    fun toggleCustomAlarm(alarmId: String, enabled: Boolean) = viewModelScope.launch {
        val list = com.example.domain.CustomAlarmsCodec.decode(settings.value.customAlarmsJson).map {
            if (it.id == alarmId) it.copy(enabled = enabled) else it
        }
        prefs.setCustomAlarmsJson(com.example.domain.CustomAlarmsCodec.encode(list))
        scheduleAdhanNotifications()
    }
    fun deleteCustomAlarm(alarmId: String) = viewModelScope.launch {
        val list = com.example.domain.CustomAlarmsCodec.decode(settings.value.customAlarmsJson).filterNot { it.id == alarmId }
        prefs.setCustomAlarmsJson(com.example.domain.CustomAlarmsCodec.encode(list))
        scheduleAdhanNotifications()
    }
    fun setFloatingNotifEnabled(enabled: Boolean) = viewModelScope.launch { prefs.setFloatingNotifEnabled(enabled) }
    fun setFloatingNotifSoundEnabled(enabled: Boolean) = viewModelScope.launch { prefs.setFloatingNotifSoundEnabled(enabled) }
    fun setFloatingNotifSoundStyle(styleKey: String) = viewModelScope.launch { prefs.setFloatingNotifSoundStyle(styleKey) }
    fun setMushafDarkInkStyle(enabled: Boolean) = viewModelScope.launch { prefs.setMushafDarkInkStyle(enabled) }
    fun setMushafKeepScreenOn(enabled: Boolean) = viewModelScope.launch { prefs.setMushafKeepScreenOn(enabled) }
    fun recordRecentQuickRoute(route: String) = viewModelScope.launch { prefs.recordRecentQuickRoute(route) }
    fun previewSoberBeep(styleKey: String = settings.value.floatingNotifSoundStyle) {
        com.example.service.SoberSoundNotifier.playBeep(
            context = getApplication(),
            kind = com.example.service.SoberBeepKind.fromKey(styleKey),
            muteAllNotifications = settings.value.muteAllNotifications,
            floatingNotifSoundEnabled = true,
            forcePreview = true,
        )
    }
    fun updateQuietMode(enabled: Boolean? = null, durationMin: Int? = null, useDnd: Boolean? = null) = viewModelScope.launch {
        prefs.setQuietModeConfig(enabled = enabled, durationMin = durationMin, useDnd = useDnd)
    }
    fun setAutomationEnabled(key: String, enabled: Boolean) = viewModelScope.launch {
        prefs.setAutomationEnabled(key, enabled)
        val updated = settings.value.let { s ->
            when (key) {
                "morning_adhkar" -> s.copy(autoAdhkarMorning = enabled)
                "evening_adhkar" -> s.copy(autoAdhkarEvening = enabled)
                "quran_daily" -> s.copy(autoQuranDaily = enabled)
                "hifz_review" -> s.copy(autoHifzReminder = enabled)
                "friday_kahf" -> s.copy(autoFridayKahf = enabled)
                "sleep_reminder" -> s.copy(autoSleepReminder = enabled)
                else -> s
            }
        }
        com.example.domain.AutomationScheduler.syncAll(getApplication(), updated)
    }
    fun saveHifzReviewJson(json: String) = viewModelScope.launch { prefs.saveHifzReviewJson(json) }
    fun setQuranRepeat(target: Int, pauseSec: Int) = viewModelScope.launch { prefs.setQuranRepeat(target, pauseSec) }
    fun setTtsPreferences(voiceName: String, rate: Float) = viewModelScope.launch { prefs.setTtsPreferences(voiceName, rate) }

    // ---- Dual Independent Backups ----

    fun createInternalBackup(slot: String, includeMediaRefs: Boolean) {
        viewModelScope.launch {
            backupManager.createInternalBackup(slot, includeMediaRefs)
                .onSuccess { snap -> _toastMessage.value = "${snap.label} créée (${snap.itemSummary})." }
                .onFailure { err -> _toastMessage.value = "Échec sauvegarde : ${err.localizedMessage}" }
        }
    }

    fun exportBackupToUri(slot: String, uri: android.net.Uri, includeMediaRefs: Boolean) {
        viewModelScope.launch {
            backupManager.exportToUri(slot, uri, includeMediaRefs)
                .onSuccess { snap -> _toastMessage.value = "Export réussi : ${snap.itemSummary}" }
                .onFailure { err -> _toastMessage.value = "Échec export : ${err.localizedMessage}" }
        }
    }

    fun restoreInternalBackup(slot: String) {
        viewModelScope.launch {
            backupManager.restoreFromInternalSlot(slot)
                .onSuccess { msg -> _toastMessage.value = msg }
                .onFailure { err -> _toastMessage.value = "Échec restauration : ${err.localizedMessage}" }
        }
    }

    fun restoreBackupFromUri(uri: android.net.Uri) {
        viewModelScope.launch {
            backupManager.restoreFromUri(uri)
                .onSuccess { msg -> _toastMessage.value = msg }
                .onFailure { err -> _toastMessage.value = "Échec import : ${err.localizedMessage}" }
        }
    }

    fun inspectInternalBackup(slot: String) {
        viewModelScope.launch {
            backupManager.inspectInternalSlot(slot)
                .onSuccess { preview -> _pendingBackupPreview.value = preview }
                .onFailure { err -> _toastMessage.value = "Sauvegarde invalide : ${err.localizedMessage}" }
        }
    }

    fun inspectBackupUri(uri: android.net.Uri) {
        viewModelScope.launch {
            backupManager.inspectUri(uri)
                .onSuccess { preview -> _pendingBackupPreview.value = preview }
                .onFailure { err -> _toastMessage.value = "Fichier invalide : ${err.localizedMessage}" }
        }
    }

    fun confirmPendingBackupRestore() {
        val preview = _pendingBackupPreview.value ?: return
        _pendingBackupPreview.value = null
        viewModelScope.launch {
            backupManager.restoreFromJson(preview.rawEnvelope)
                .onSuccess { msg -> _toastMessage.value = msg }
                .onFailure { err -> _toastMessage.value = "Échec restauration : ${err.localizedMessage}" }
        }
    }

    fun dismissBackupPreview() {
        _pendingBackupPreview.value = null
    }

    fun clearAiChat() {
        _chatMessages.value = emptyList()
        _aiState.value = AiUiState.Idle
    }

    // ---- Preferences ----

    fun setLanguage(lang: AppLanguage) = viewModelScope.launch {
        prefs.setLanguage(lang)
        republishPersistentPrayerNotification()
        com.example.widget.WidgetStyleHelper.refreshAllWidgets(getApplication())
    }
    fun setWidgetOpacityPercent(percent: Int) = viewModelScope.launch {
        prefs.setWidgetOpacityPercent(percent)
        com.example.widget.WidgetStyleHelper.refreshAllWidgets(getApplication())
    }
    fun setWidgetThemeKey(themeKey: String) = viewModelScope.launch {
        prefs.setWidgetThemeKey(themeKey)
        com.example.widget.WidgetStyleHelper.refreshAllWidgets(getApplication())
    }
    fun setWidgetAnimatedMotifs(enabled: Boolean) = viewModelScope.launch {
        prefs.setWidgetAnimatedMotifs(enabled)
        com.example.widget.WidgetStyleHelper.refreshAllWidgets(getApplication())
    }
    fun setWidgetShowCountdownSeconds(enabled: Boolean) = viewModelScope.launch {
        prefs.setWidgetShowCountdownSeconds(enabled)
        com.example.widget.WidgetStyleHelper.refreshAllWidgets(getApplication())
    }
    fun setWidgetHighContrast(enabled: Boolean) = viewModelScope.launch {
        prefs.setWidgetHighContrast(enabled)
        com.example.widget.WidgetStyleHelper.refreshAllWidgets(getApplication())
    }
    fun setWidgetTextScale(scale: Float) = viewModelScope.launch {
        prefs.setWidgetTextScale(scale)
        com.example.widget.WidgetStyleHelper.refreshAllWidgets(getApplication())
    }
    fun setHasOpenedQuranOnce(opened: Boolean) = viewModelScope.launch {
        prefs.setHasOpenedQuranOnce(opened)
    }
    fun refreshWidgetsNow() {
        com.example.widget.WidgetStyleHelper.refreshAllWidgets(getApplication())
    }
    fun setUseArabicIndicNumerals(useArabicIndic: Boolean) = viewModelScope.launch {
        prefs.setUseArabicIndicNumerals(useArabicIndic)
        republishPersistentPrayerNotification()
        com.example.widget.WidgetStyleHelper.refreshAllWidgets(getApplication())
    }
    fun setMuteAllNotifications(muted: Boolean) = viewModelScope.launch {
        prefs.setMuteAllNotifications(muted)
        scheduleAdhanNotifications()
    }
    fun setKhatmaConfig(wirdPages: Int? = null, reminderHour: Int? = null, reminderMin: Int? = null) =
        viewModelScope.launch { prefs.setKhatmaConfig(wirdPages, reminderHour, reminderMin) }
    fun incrementKhatmaWird() = viewModelScope.launch { prefs.incrementKhatmaWird() }
    fun addKhatmaStudySeconds(seconds: Long) = viewModelScope.launch { prefs.addKhatmaStudySeconds(seconds) }
    fun resetKhatmaWirds() = viewModelScope.launch { prefs.resetKhatmaWirds() }
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { prefs.setThemeMode(mode) }
    fun setThemePalette(palette: ThemePalette) = viewModelScope.launch { prefs.setThemePalette(palette) }
    fun setAsrJuristic(juristicId: String) = viewModelScope.launch {
        prefs.setAsrJuristic(juristicId)
        scheduleAdhanNotifications()
        republishPersistentPrayerNotification()
        com.example.widget.WidgetStyleHelper.refreshAllWidgets(getApplication())
    }
    fun setHighLatitudeRule(ruleId: String) = viewModelScope.launch {
        prefs.setHighLatitudeRule(ruleId)
        scheduleAdhanNotifications()
        republishPersistentPrayerNotification()
        com.example.widget.WidgetStyleHelper.refreshAllWidgets(getApplication())
    }
    fun setSelectedMadhhab(madhhabId: String) = viewModelScope.launch {
        prefs.setSelectedMadhhab(madhhabId)
    }
    fun setMushafModeEnabled(enabled: Boolean) = viewModelScope.launch { prefs.setMushafModeEnabled(enabled) }
    fun resetThemeToSystem() = viewModelScope.launch {
        prefs.setThemeMode(ThemeMode.DARK)
        prefs.setThemePalette(ThemePalette.CORDOBA_GOLD)
        prefs.setHighContrast(false)
        prefs.setNightComfort(false)
    }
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
        prefs.setAutoSyncNearestMosque(false)
        prefs.setCity(cityId)
        prefs.clearAlAdhanCache()
        com.example.data.catalog.IslamicCatalogExtras.allCities.find { it.id == cityId }?.let { prefs.setCalculationMethod(it.defaultMethodId) }
        _nearestMosqueSyncState.value = com.example.data.remote.NearestMosqueSyncState.Idle
        scheduleAdhanNotifications()
        republishPersistentPrayerNotification()
        com.example.widget.WidgetStyleHelper.refreshAllWidgets(getApplication())
    }
    fun setCustomWorldLocation(
        selected: com.example.ui.components.SelectedWorldLocation,
        autoApplyConfig: Boolean,
    ) = viewModelScope.launch {
        prefs.setAutoSyncNearestMosque(false)
        prefs.setCustomLocation(
            countryCode = selected.countryCode,
            regionName = selected.regionName,
            cityNameLatin = selected.cityNameLatin,
            cityNameAr = selected.cityNameAr,
            lat = selected.latitude,
            lng = selected.longitude,
            timeZoneId = selected.timeZoneId,
            autoApplyConfig = autoApplyConfig,
            methodId = selected.suggestedMethodId,
            asrJuristic = selected.suggestedAsrJuristic,
            use24Hour = selected.suggestedUse24Hour,
        )
        prefs.clearAlAdhanCache()
        _nearestMosqueSyncState.value = com.example.data.remote.NearestMosqueSyncState.Idle
        if (settings.value.prayerSource == "aladhan") {
            refreshAlAdhanTimes(silent = true)
        }
        scheduleAdhanNotifications()
        republishPersistentPrayerNotification()
        com.example.widget.WidgetStyleHelper.refreshAllWidgets(getApplication())
    }
    fun setAutoSyncNearestMosque(enabled: Boolean) = viewModelScope.launch {
        prefs.setAutoSyncNearestMosque(enabled)
        prefs.clearAlAdhanCache()
        if (enabled) {
            syncNearestMosque(forceRefresh = true, silent = false)
        } else {
            _nearestMosqueSyncState.value = com.example.data.remote.NearestMosqueSyncState.Idle
            scheduleAdhanNotifications()
            republishPersistentPrayerNotification()
            com.example.widget.WidgetStyleHelper.refreshAllWidgets(getApplication())
        }
    }
    fun selectNearbyMosque(mosque: com.example.data.remote.NearestMosqueResult) = viewModelScope.launch {
        val lang = settings.value.language
        prefs.saveNearestMosque(
            name = mosque.name,
            nameAr = mosque.nameAr,
            latitude = mosque.latitude,
            longitude = mosque.longitude,
            distanceMeters = mosque.distanceMeters,
            address = mosque.address,
            updatedAtMs = System.currentTimeMillis(),
        )
        prefs.clearAlAdhanCache()
        _nearestMosqueSyncState.value = com.example.data.remote.NearestMosqueSyncState.Synced(
            mosque = mosque,
            nearby = _nearbyMosques.value,
        )
        if (settings.value.prayerSource == "aladhan") {
            refreshAlAdhanTimes(silent = true)
        }
        scheduleAdhanNotifications()
        republishPersistentPrayerNotification()
        com.example.widget.WidgetStyleHelper.refreshAllWidgets(getApplication())
        val dist = com.example.data.remote.NearestMosqueClient.formatDistance(
            mosque.distanceMeters, lang, settings.value.useArabicIndicNumerals
        )
        _toastMessage.value = pickLang(
            lang,
            "تم ضبط المواقيت على ${mosque.displayName(lang)} ($dist)",
            "Horaires réglés sur ${mosque.displayName(lang)} ($dist)",
            "Prayer times synced to ${mosque.displayName(lang)} ($dist)",
            "Horarios ajustados a ${mosque.displayName(lang)} ($dist)",
        )
    }
    fun syncNearestMosque(
        forceRefresh: Boolean = false,
        silent: Boolean = false,
    ) = viewModelScope.launch {
        val s = settings.value
        val lang = s.language
        if (!forceRefresh && !s.autoSyncNearestMosque) return@launch

        if (!com.example.data.remote.NearestMosqueClient.hasLocationPermission(app)) {
            _nearestMosqueSyncState.value = com.example.data.remote.NearestMosqueSyncState.PermissionNeeded
            if (!silent) {
                _toastMessage.value = pickLang(
                    lang,
                    "اسمح بالوصول إلى الموقع لتحديد أقرب مسجد تلقائيًا.",
                    "Autorisez la localisation pour trouver la mosquée la plus proche.",
                    "Allow location access to find the nearest mosque.",
                    "Permite el acceso a la ubicación para encontrar la mezquita más cercana.",
                )
            }
            return@launch
        }

        val now = System.currentTimeMillis()
        if (silent && !forceRefresh && now - lastNearestMosqueAttemptMs < 30_000L) return@launch
        lastNearestMosqueAttemptMs = now

        _nearestMosqueSyncState.value = com.example.data.remote.NearestMosqueSyncState.Locating
        val deviceLoc = com.example.data.remote.NearestMosqueClient.fetchBestLastKnownLocation(app)
        if (deviceLoc == null) {
            _nearestMosqueSyncState.value = com.example.data.remote.NearestMosqueSyncState.NoSignal
            if (!silent) {
                _toastMessage.value = pickLang(
                    lang,
                    "إشارة الموقع غير متاحة حاليًا — يمكنك اختيار مدينتك يدويًا.",
                    "Signal GPS indisponible pour le moment — votre ville actuelle reste active.",
                    "GPS signal unavailable — keeping your current city.",
                    "Señal GPS no disponible — se mantiene tu ciudad actual.",
                )
            }
            return@launch
        }

        // Skip redundant network lookup if already synced nearby recently (< 6h and < 500m move)
        if (!forceRefresh && s.isNearestMosqueSynced()) {
            val ageMs = now - s.nearestMosqueUpdatedAtMs
            val movedMeters = com.example.data.remote.NearestMosqueClient.haversineMeters(
                deviceLoc.latitude, deviceLoc.longitude,
                s.nearestMosqueLat, s.nearestMosqueLng,
            )
            if (ageMs in 0L..(6L * 3_600_000L) && movedMeters < 500.0) {
                val cachedMosque = com.example.data.remote.NearestMosqueResult(
                    name = s.nearestMosqueName,
                    nameAr = s.nearestMosqueNameAr,
                    latitude = s.nearestMosqueLat,
                    longitude = s.nearestMosqueLng,
                    distanceMeters = movedMeters.toInt().coerceAtLeast(0),
                    address = s.nearestMosqueAddress,
                )
                _nearestMosqueSyncState.value = com.example.data.remote.NearestMosqueSyncState.Synced(
                    mosque = cachedMosque,
                    nearby = _nearbyMosques.value,
                )
                return@launch
            }
        }

        _nearestMosqueSyncState.value = com.example.data.remote.NearestMosqueSyncState.Searching
        val result = com.example.data.remote.NearestMosqueClient.findNearestMosques(
            latitude = deviceLoc.latitude,
            longitude = deviceLoc.longitude,
        )
        result.onSuccess { mosques ->
            if (mosques.isEmpty()) {
                _nearbyMosques.value = emptyList()
                _nearestMosqueSyncState.value = com.example.data.remote.NearestMosqueSyncState.NotFound
                if (!silent) {
                    _toastMessage.value = pickLang(
                        lang,
                        "لم يُعثر على مسجد قريب في خرائط الشوارع المفتوحة ضمن ١٥ كم.",
                        "Aucune mosquée trouvée sur OpenStreetMap dans un rayon de 15 km.",
                        "No mosque found on OpenStreetMap within 15 km.",
                        "No se encontró ninguna mezquita en OpenStreetMap en 15 km.",
                    )
                }
                return@onSuccess
            }
            _nearbyMosques.value = mosques
            val closest = mosques.first()
            prefs.saveNearestMosque(
                name = closest.name,
                nameAr = closest.nameAr,
                latitude = closest.latitude,
                longitude = closest.longitude,
                distanceMeters = closest.distanceMeters,
                address = closest.address,
                updatedAtMs = System.currentTimeMillis(),
            )
            prefs.clearAlAdhanCache()
            _nearestMosqueSyncState.value = com.example.data.remote.NearestMosqueSyncState.Synced(
                mosque = closest,
                nearby = mosques,
            )
            if (settings.value.prayerSource == "aladhan") {
                refreshAlAdhanTimes(silent = true)
            }
            scheduleAdhanNotifications()
            republishPersistentPrayerNotification()
            com.example.widget.WidgetStyleHelper.refreshAllWidgets(getApplication())
            if (!silent) {
                val dist = com.example.data.remote.NearestMosqueClient.formatDistance(
                    closest.distanceMeters, lang, settings.value.useArabicIndicNumerals
                )
                _toastMessage.value = pickLang(
                    lang,
                    "تمت المزامنة مع أقرب مسجد: ${closest.displayName(lang)} ($dist)",
                    "Synchronisé avec ${closest.displayName(lang)} ($dist)",
                    "Synced with nearest mosque: ${closest.displayName(lang)} ($dist)",
                    "Sincronizado con ${closest.displayName(lang)} ($dist)",
                )
            }
        }.onFailure { err ->
            _nearestMosqueSyncState.value = com.example.data.remote.NearestMosqueSyncState.Error(
                err.message ?: "network"
            )
            if (!silent) {
                _toastMessage.value = pickLang(
                    lang,
                    "تعذر الاتصال بقاعدة المساجد — يتم استخدام موقعك الحالي.",
                    "Service mosquées indisponible hors ligne — votre ville reste active.",
                    "Mosque lookup offline — keeping your current location.",
                    "Búsqueda de mezquitas sin conexión — se mantiene tu ubicación.",
                )
            }
        }
    }
    fun setUse24HourFormat(use24h: Boolean) = viewModelScope.launch {
        prefs.setUse24HourFormat(use24h)
        republishPersistentPrayerNotification()
        com.example.widget.WidgetStyleHelper.refreshAllWidgets(getApplication())
    }
    fun setPrayerSource(source: String) = viewModelScope.launch {
        prefs.setPrayerSource(source)
        if (source == "aladhan") {
            refreshAlAdhanTimes(silent = false)
        }
        scheduleAdhanNotifications()
        com.example.widget.WidgetStyleHelper.refreshAllWidgets(getApplication())
    }
    fun setHomeMode(mode: String) = viewModelScope.launch {
        prefs.setHomeMode(mode)
    }
    fun refreshAlAdhanTimes(silent: Boolean = false) = viewModelScope.launch {
        val s = settings.value
        val loc = com.example.data.catalog.WorldRegionsCatalog.resolveActiveLocation(s)
        val method = PrayerMethod.fromId(s.calculationMethodId)
        val juristic = AsrJuristic.fromId(s.asrJuristic)
        val lang = s.language
        val result = com.example.data.remote.AlAdhanClient.fetchTodayTimings(
            latitude = loc.latitude,
            longitude = loc.longitude,
            timeZoneId = loc.timeZoneId,
            method = method,
            asrJuristic = juristic,
        )
        result.onSuccess { payload ->
            prefs.setAlAdhanCache(payload.isoDate, payload.rawJson)
            scheduleAdhanNotifications()
            com.example.widget.WidgetStyleHelper.refreshAllWidgets(getApplication())
            if (!silent) {
                _toastMessage.value = pickLang(
                    lang,
                    "تم تحديث المواقيت من المصدر المباشر.",
                    "Horaires synchronisés via AlAdhan.",
                    "Prayer times synced via AlAdhan.",
                    "Horarios sincronizados con AlAdhan."
                )
            }
        }.onFailure {
            if (!silent) {
                _toastMessage.value = pickLang(
                    lang,
                    "تعذر الاتصال — يتم استخدام الحساب الفلكي المحلي.",
                    "Hors ligne — calcul astronomique local utilisé.",
                    "Offline — using local astronomical calculation.",
                    "Sin conexión — usando cálculo local."
                )
            }
        }
    }
    fun setCalculationMethod(id: String) = viewModelScope.launch {
        prefs.setCalculationMethod(id)
        prefs.clearAlAdhanCache()
        if (settings.value.prayerSource == "aladhan") {
            refreshAlAdhanTimes(silent = true)
        }
        scheduleAdhanNotifications()
        com.example.widget.WidgetStyleHelper.refreshAllWidgets(getApplication())
    }
    fun setAdhanEnabled(enabled: Boolean) = viewModelScope.launch {
        prefs.setAdhanEnabled(enabled)
        scheduleAdhanNotifications()
    }
    fun setPrayerAdhanEnabled(prayer: com.example.domain.PrayerName, enabled: Boolean) = viewModelScope.launch {
        prefs.setPrayerAdhanEnabled(prayer, enabled)
        scheduleAdhanNotifications()
    }
    fun setPrayerAdhanMode(prayer: com.example.domain.PrayerName, mode: String) = viewModelScope.launch {
        prefs.setPrayerAdhanMode(prayer, mode)
        scheduleAdhanNotifications()
    }
    fun setMuezzin(id: String) = viewModelScope.launch {
        prefs.setMuezzin(id)
        scheduleAdhanNotifications()
    }
    fun importCustomAdhanAudio(uri: android.net.Uri) = viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
        val lang = settings.value.language
        val result = com.example.service.AdhanAudioPlayer.importFromUri(app, uri)
        result.onSuccess { imported ->
            prefs.setCustomAdhanAudio(imported.filePath, imported.displayName)
            scheduleAdhanNotifications()
            _toastMessage.value = pickLang(
                lang,
                "تم استيراد ملف الأذان: ${imported.displayName}",
                "Audio d'Adhan importé : ${imported.displayName}",
                "Adhan audio imported: ${imported.displayName}",
                "Audio de Adhan importado: ${imported.displayName}",
            )
        }.onFailure { err ->
            val msg = err.message.orEmpty()
            _toastMessage.value = when {
                msg.contains("FILE_TOO_LARGE") -> pickLang(
                    lang,
                    "حجم الملف يتجاوز 25 ميجابايت.",
                    "Fichier trop volumineux (max 25 Mo).",
                    "File too large (max 25 MB).",
                    "Archivo demasiado grande (máx. 25 MB).",
                )
                msg.contains("INVALID_MIME") -> pickLang(
                    lang,
                    "يرجى اختيار ملف صوتي صالح.",
                    "Veuillez choisir un fichier audio valide.",
                    "Please select a valid audio file.",
                    "Por favor, elige un archivo de audio válido.",
                )
                else -> pickLang(
                    lang,
                    "تعذر استيراد الملف الصوتي.",
                    "Impossible d'importer le fichier audio.",
                    "Could not import audio file.",
                    "No se pudo importar el archivo de audio.",
                )
            }
        }
    }
    fun clearCustomAdhanAudio() = viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
        val currentPath = settings.value.customAdhanFilePath
        com.example.service.AdhanAudioPlayer.deleteCustomAudio(app, currentPath)
        prefs.setCustomAdhanAudio("", "")
        scheduleAdhanNotifications()
        val lang = settings.value.language
        _toastMessage.value = pickLang(
            lang,
            "تم حذف ملف الأذان المستورد والعودة لنغمة النظام.",
            "Audio importé supprimé — retour à la sonnerie système.",
            "Imported audio removed — reverted to system tone.",
            "Audio importado eliminado — se volvió al tono del sistema.",
        )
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
    fun saveIstighfar(count: Int, target: Int, phraseIndex: Int) = viewModelScope.launch {
        prefs.saveIstighfar(count, target, phraseIndex)
        com.example.widget.WidgetStyleHelper.refreshAllWidgets(getApplication())
    }
    fun toggleFavoriteDhikr(id: String) = viewModelScope.launch {
        prefs.toggleFavoriteDhikr(id)
    }
    fun setShowTransliterationInDhikr(show: Boolean) = viewModelScope.launch {
        prefs.setShowTransliterationInDhikr(show)
    }
    fun clearIstighfarHistory() = viewModelScope.launch {
        prefs.clearIstighfarHistory()
    }
    suspend fun loadAyahsByRefs(refs: List<Pair<Int, Int>>): Map<String, AyahEntity> {
        val result = mutableMapOf<String, AyahEntity>()
        refs.forEach { (s, a) ->
            repo.getAyah(s, a)?.let { result["quran_${s}_$a"] = it }
        }
        return result
    }
    fun saveAudioResume(surahNumber: Int, reciterId: String, positionMs: Long) = viewModelScope.launch {
        if (surahNumber in 1..114) {
            prefs.saveAudioResume(surahNumber, reciterId, positionMs)
        }
    }
    fun resumeLastAudio() {
        val s = settings.value
        if (s.lastAudioSurah !in 1..114) return
        val reciterId = s.lastAudioReciterId.ifBlank { s.activeReciterId }
        audio.playSurahAtPosition(s.lastAudioSurah, reciterId, s.lastAudioPositionMs)
    }
    fun createAudioPlaylist(name: String, initialSurahs: List<Int> = emptyList()) = viewModelScope.launch {
        val next = com.example.data.catalog.AudioPlaylistCodec.createPlaylist(
            rawJson = settings.value.audioPlaylistsJson,
            name = name,
            initialSurahs = initialSurahs,
        )
        prefs.saveAudioPlaylistsJson(next)
    }
    fun deleteAudioPlaylist(playlistId: String) = viewModelScope.launch {
        val next = com.example.data.catalog.AudioPlaylistCodec.deletePlaylist(
            rawJson = settings.value.audioPlaylistsJson,
            playlistId = playlistId,
        )
        prefs.saveAudioPlaylistsJson(next)
    }
    fun toggleSurahInAudioPlaylist(playlistId: String, surahNumber: Int) = viewModelScope.launch {
        val next = com.example.data.catalog.AudioPlaylistCodec.toggleSurah(
            rawJson = settings.value.audioPlaylistsJson,
            playlistId = playlistId,
            surahNumber = surahNumber,
        )
        prefs.saveAudioPlaylistsJson(next)
    }
    fun setAlFaqihPreferences(
        profileId: String? = null,
        personality: String? = null,
        tone: String? = null,
        depth: String? = null,
        ttsModel: String? = null,
        sttModel: String? = null,
        voiceName: String? = null,
    ) = viewModelScope.launch {
        prefs.setAlFaqihPreferences(profileId, personality, tone, depth, ttsModel, sttModel, voiceName)
    }
    fun clearPersonalData() = viewModelScope.launch {
        repo.clearPersonalData()
        _toastMessage.value = "Local notes and bookmarks cleared."
    }
    fun setActiveRiwaya(riwayaId: String) = viewModelScope.launch {
        prefs.setActiveRiwaya(riwayaId)
        val lang = settings.value.language
        val riwaya = RiwayaCatalog.byId(riwayaId)
        _toastMessage.value = pickLang(
            lang,
            "تم اختيار القراءة: ${riwaya.nameAr}",
            "Lecture sélectionnée : ${riwaya.nameFr}",
            "Reading selected: ${riwaya.nameFr}",
            "Lectura seleccionada: ${riwaya.nameFr}"
        )
    }
    fun setReaderOrientation(mode: String) = viewModelScope.launch { prefs.setReaderOrientation(mode) }
    fun setHadithIncludeTranslations(include: Boolean) = viewModelScope.launch { prefs.setHadithIncludeTranslations(include) }
    fun setHijriOffsetDays(days: Int) = viewModelScope.launch {
        prefs.setHijriOffsetDays(days)
        republishPersistentPrayerNotification()
        com.example.widget.WidgetStyleHelper.refreshAllWidgets(getApplication())
    }
    fun setAiSourceFilters(quran: Boolean, hadith: Boolean, library: Boolean) = viewModelScope.launch {
        prefs.setAiSourceFilters(quran, hadith, library)
    }
    fun setTasbihVibrate(enabled: Boolean) = viewModelScope.launch { prefs.setTasbihVibrate(enabled) }
    fun updateQuizBestScore(score: Int) = viewModelScope.launch { prefs.updateQuizBestScore(score) }

    // ---- Pre-Prayer & Islamic Calendar Event Reminders ----

    fun setPrayerPreReminderEnabled(prayer: com.example.domain.PrayerName, enabled: Boolean) = viewModelScope.launch {
        prefs.setPrayerPreReminderEnabled(prayer, enabled)
        scheduleAdhanNotifications()
    }
    fun setPrayerSoundMode(mode: String) = viewModelScope.launch {
        prefs.setPrayerSoundMode(mode)
        scheduleAdhanNotifications()
    }
    fun setPrayerVibrate(enabled: Boolean) = viewModelScope.launch {
        prefs.setPrayerVibrate(enabled)
        scheduleAdhanNotifications()
    }
    fun setEventReminders(
        ramadan: Boolean? = null,
        suhurIftar: Boolean? = null,
        eid: Boolean? = null,
        arafatAshura: Boolean? = null,
        fastingDays: Boolean? = null,
    ) = viewModelScope.launch {
        prefs.setEventReminders(ramadan, suhurIftar, eid, arafatAshura, fastingDays)
        scheduleAdhanNotifications()
    }

    // ---- Podcasts & Islamic Stories ----

    fun syncRssFeed(
        rssUrl: String,
        category: String,
        language: String,
        isKidsSafe: Boolean,
        contentKind: String,
    ) = viewModelScope.launch {
        _isPodcastBusy.value = true
        val l = settings.value.language
        val res = com.example.data.remote.PodcastRssParser.fetchAndParseFeed(rssUrl, category, language, isKidsSafe, contentKind)
        res.onSuccess { parsed ->
            podcastDao.upsertFeed(parsed.feed)
            podcastDao.upsertEpisodes(parsed.episodes)
            _toastMessage.value = pickLang(
                l,
                "تمت مزامنة القناة: ${parsed.episodes.size} حلقة",
                "Flux synchronisé : ${parsed.episodes.size} épisode(s) (${parsed.feed.title})",
                "Feed synced: ${parsed.episodes.size} episode(s) (${parsed.feed.title})",
                "Canal sincronizado: ${parsed.episodes.size} episodio(s) (${parsed.feed.title})"
            )
        }.onFailure { e ->
            _toastMessage.value = pickLang(
                l,
                "تعذّرت مزامنة القناة الصوتية.",
                "Erreur RSS : ${e.localizedMessage ?: "flux inaccessible"}",
                "RSS error: ${e.localizedMessage ?: "feed unreachable"}",
                "Error RSS: ${e.localizedMessage ?: "canal inaccesible"}"
            )
        }
        _isPodcastBusy.value = false
    }

    fun searchArchiveAudio(query: String) = viewModelScope.launch {
        if (query.isBlank()) return@launch
        _isPodcastBusy.value = true
        val l = settings.value.language
        val res = com.example.data.remote.PodcastRssParser.searchArchiveAudio(query)
        res.onSuccess { items ->
            _archiveSearchResults.value = items
            if (items.isEmpty()) {
                _toastMessage.value = pickLang(
                    l,
                    "لم يتم العثور على صوتيات مطابقة.",
                    "Aucun audio trouvé sur Archive.org.",
                    "No audio found on Archive.org.",
                    "No se encontró audio en Archive.org."
                )
            }
        }.onFailure { e ->
            _toastMessage.value = pickLang(
                l,
                "تعذّر البحث في المكتبة الصوتية (الشبكة غير متاحة).",
                "Erreur Archive.org : ${e.localizedMessage ?: "réseau indisponible"}",
                "Archive.org error: ${e.localizedMessage ?: "network unavailable"}",
                "Error de Archive.org: ${e.localizedMessage ?: "red no disponible"}"
            )
        }
        _isPodcastBusy.value = false
    }

    fun importArchiveCollection(item: com.example.data.remote.ArchiveAudioItem) = viewModelScope.launch {
        _isPodcastBusy.value = true
        val l = settings.value.language
        val preset = com.example.data.catalog.PodcastCatalog.archivePresets.find { item.title.contains(it.query, true) }
        val res = com.example.data.remote.PodcastRssParser.fetchArchiveItemEpisodes(
            item = item,
            category = preset?.category ?: "stories_prophets",
            contentKind = preset?.contentKind ?: "documented",
            isKidsSafe = preset?.isKidsSafe ?: false,
        )
        res.onSuccess { parsed ->
            podcastDao.upsertFeed(parsed.feed)
            podcastDao.upsertEpisodes(parsed.episodes)
            _toastMessage.value = pickLang(
                l,
                "تمت إضافة ${parsed.episodes.size} حلقة صوتية",
                "${parsed.episodes.size} épisode(s) ajoutés depuis Archive.org",
                "${parsed.episodes.size} episode(s) added from Archive.org",
                "${parsed.episodes.size} episodio(s) añadidos desde Archive.org"
            )
        }.onFailure { e ->
            _toastMessage.value = pickLang(
                l,
                "تعذّر تحميل المجموعة الصوتية.",
                "Impossible de charger la collection : ${e.localizedMessage}",
                "Could not load collection: ${e.localizedMessage}",
                "No se pudo cargar la colección: ${e.localizedMessage}"
            )
        }
        _isPodcastBusy.value = false
    }

    fun playPodcastEpisode(
        ep: com.example.data.local.PodcastEpisodeEntity,
        queue: List<com.example.data.local.PodcastEpisodeEntity>,
    ) {
        val startIdx = queue.indexOfFirst { it.id == ep.id }.coerceAtLeast(0)
        viewModelScope.launch {
            podcastDao.updatePlaybackPosition(ep.id, ep.lastPositionMs, System.currentTimeMillis())
        }
        audio.playPodcastEpisodes(queue.ifEmpty { listOf(ep) }, startIdx)
    }

    fun appendPodcastToQueue(ep: com.example.data.local.PodcastEpisodeEntity) {
        audio.appendPodcastToQueue(ep)
        _toastMessage.value = "Ajouté à la file : ${ep.title}"
    }

    fun togglePodcastFavorite(episodeId: String, fav: Boolean) = viewModelScope.launch {
        podcastDao.setFavorite(episodeId, fav)
    }

    fun enqueuePodcastDownload(episodeId: String) = viewModelScope.launch {
        val lang = settings.value.language
        val wifiOnly = settings.value.wifiOnlyDownloads
        podcastDao.updateDownloadState(episodeId, false, null, 0L, "QUEUED", 0, null)
        com.example.service.PodcastDownloadWorker.enqueue(getApplication(), episodeId, wifiOnly)
        _toastMessage.value = if (wifiOnly) {
            pickLang(lang, "تمت جدولة التحميل (عبر واي فاي فقط)", "Téléchargement planifié (Wi-Fi uniquement)", "Download queued (Wi-Fi only)")
        } else {
            pickLang(lang, "بدأ تحميل الحلقة", "Téléchargement démarré", "Episode download started")
        }
    }

    fun enqueuePodcastBatchDownload(episodeIds: List<String>) = viewModelScope.launch {
        val lang = settings.value.language
        val wifiOnly = settings.value.wifiOnlyDownloads
        val unique = episodeIds.distinct()
        var queued = 0
        unique.forEach { epId ->
            val ep = podcastDao.getEpisode(epId)
            val alreadyDone = ep != null && ep.isDownloaded && !ep.localPath.isNullOrBlank() && File(ep.localPath).exists()
            if (ep != null && !alreadyDone) {
                podcastDao.updateDownloadState(epId, false, null, 0L, "QUEUED", 0, null)
                com.example.service.PodcastDownloadWorker.enqueue(getApplication(), epId, wifiOnly)
                queued++
            }
        }
        _toastMessage.value = if (queued == 0) {
            pickLang(lang, "الحلقات المختارة محمّلة مسبقاً.", "Les épisodes sélectionnés sont déjà téléchargés.", "Selected episodes are already downloaded.")
        } else {
            pickLang(
                lang,
                "تمت إضافة $queued حلقة إلى قائمة التحميل.",
                "$queued épisode(s) ajouté(s) à la file de téléchargement.",
                "Queued $queued episode(s) for download."
            )
        }
    }

    fun deletePodcastLocalFile(episodeId: String) = viewModelScope.launch {
        com.example.service.PodcastDownloadWorker.cancel(getApplication(), episodeId)
        val ep = podcastDao.getEpisode(episodeId)
        ep?.localPath?.let { runCatching { File(it).delete() } }
        podcastDao.updateDownloadState(episodeId, false, null, 0L, "IDLE", 0, null)
        _toastMessage.value = "Fichier hors ligne supprimé."
    }

    fun deletePodcastFeed(feedId: String) = viewModelScope.launch {
        podcastDao.deleteNonSavedEpisodesForFeed(feedId)
        podcastDao.deleteFeed(feedId)
        _toastMessage.value = "Flux RSS supprimé (téléchargements/favoris conservés)."
    }

    fun addPodcastBookmark(episodeId: String, positionMs: Long, label: String) = viewModelScope.launch {
        podcastDao.insertBookmark(
            com.example.data.local.PodcastBookmarkEntity(
                episodeId = episodeId,
                positionMs = positionMs,
                label = label,
            )
        )
        _toastMessage.value = "Marque-page audio enregistré."
    }

    // ---- Encyclopédie de l'Islam ----

    fun toggleEncyclopediaFavorite(itemId: String, section: String, title: String) = viewModelScope.launch {
        val exists = encyclopediaFavorites.value.any { it.itemId == itemId }
        if (exists) {
            encyclopediaDao.removeFavorite(itemId)
        } else {
            encyclopediaDao.upsertFavorite(
                com.example.data.local.EncyclopediaFavoriteEntity(itemId = itemId, section = section, title = title)
            )
        }
    }

    fun recordEncyclopediaProgress(itemId: String, section: String, lastSectionIndex: Int) = viewModelScope.launch {
        encyclopediaDao.upsertProgress(
            com.example.data.local.EncyclopediaProgressEntity(
                itemId = itemId,
                section = section,
                lastSectionIndex = lastSectionIndex,
            )
        )
        if (section == "prophet") {
            prefs.recordQuranStoryRead(itemId)
        }
    }

    fun recordQuranStoryRead(storyId: String) = viewModelScope.launch {
        prefs.recordQuranStoryRead(storyId)
    }

    // ---- On-Demand Tafsir Study Sheet (Offline-First Cache) ----

    fun observeCachedTafsirsForAyah(surah: Int, ayah: Int): Flow<List<com.example.data.local.TafsirCacheEntity>> =
        tafsirCacheDao.observeForAyah(surah, ayah)

    suspend fun fetchOrLoadTafsir(
        surah: Int,
        ayah: Int,
        editionId: String,
        forceRefresh: Boolean = false,
    ): Result<com.example.data.local.TafsirCacheEntity> {
        if (!forceRefresh) {
            tafsirCacheDao.getCached(surah, ayah, editionId)?.let { return Result.success(it) }
        }
        val edition = com.example.data.remote.TafsirStudyClient.byId(editionId)
        val res = tafsirStudyClient.fetchTafsirForAyah(surah, ayah, edition)
        res.onSuccess { entry -> tafsirCacheDao.upsert(entry) }
        return res
    }

    // ---- Recent Universal Searches (Local Only, Separate from Favorites) ----

    fun recordRecentSearch(query: String, resultCount: Int) = viewModelScope.launch {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@launch
        val norm = com.example.data.catalog.UniversalLibrarySearch.normalizeArabic(trimmed)
        if (norm.length < 2) return@launch
        recentSearchDao.upsert(
            com.example.data.local.RecentSearchEntity(
                normalizedQuery = norm,
                displayQuery = trimmed,
                resultCount = resultCount,
            )
        )
    }

    fun deleteRecentSearch(normalizedQuery: String) = viewModelScope.launch {
        recentSearchDao.deleteOne(normalizedQuery)
    }

    fun clearRecentSearches() = viewModelScope.launch {
        recentSearchDao.clearAll()
    }

    // ---- Quality of Life: "Ma journée" Home Customization & Reader Spacing ----

    fun setHomeCardVisibility(key: String, visible: Boolean) = viewModelScope.launch {
        prefs.setHomeCardVisibility(key, visible)
    }

    fun resetHomeLayoutDefaults() = viewModelScope.launch {
        prefs.resetHomeLayoutDefaults()
        _toastMessage.value = "Présentation « Ma journée » réinitialisée."
    }

    fun setAyahSpacingDp(spacing: Float) = viewModelScope.launch {
        prefs.setAyahSpacingDp(spacing)
    }

    // ---- Final Enrichment: Home presets, ordering, daily tracking, Hadith favs, Zakat history, Learning ----

    fun setHomeLayoutPreset(preset: com.example.domain.HomeLayoutPreset) = viewModelScope.launch {
        prefs.setHomeLayoutPreset(preset)
    }

    fun moveHomeCard(currentOrderCsv: String, key: String, direction: Int) = viewModelScope.launch {
        val current = com.example.domain.HomeDashboardModel.resolveOrder(currentOrderCsv)
        val updated = com.example.domain.HomeDashboardModel.moveCard(current, key, direction)
        prefs.saveHomeCardOrder(com.example.domain.HomeDashboardModel.encodeOrder(updated))
    }

    fun toggleDailyPrayerChecked(prayerKey: String) = viewModelScope.launch {
        prefs.toggleDailyPrayerChecked(prayerKey)
    }

    fun setPrayerForDate(isoDate: String, prayerKey: String, checked: Boolean) = viewModelScope.launch {
        prefs.setPrayerForDate(isoDate, prayerKey, checked)
    }

    fun setDailyDhikrTarget(target: Int) = viewModelScope.launch {
        prefs.setDailyDhikrTarget(target)
        com.example.widget.WidgetStyleHelper.refreshAllWidgets(getApplication())
    }

    fun setDailyGoalPages(pages: Int) = viewModelScope.launch {
        prefs.setDailyGoal(pages)
    }

    fun saveRamadanState(state: com.example.domain.RamadanTrackerState) = viewModelScope.launch {
        prefs.saveRamadanStateJson(com.example.domain.RamadanStateCodec.encode(state))
    }

    fun saveHajjUmrahState(state: com.example.domain.HajjUmrahTrackerState) = viewModelScope.launch {
        prefs.saveHajjUmrahStateJson(com.example.domain.HajjUmrahStateCodec.encode(state))
    }

    fun toggleDailyTaskChecked(taskKey: String) = viewModelScope.launch {
        prefs.toggleDailyTaskChecked(taskKey)
    }

    fun toggleFavoriteHadith(hadithId: String) = viewModelScope.launch {
        prefs.toggleFavoriteHadith(hadithId)
    }

    fun saveHadithNote(hadithKey: String, noteText: String, currentJson: String) = viewModelScope.launch {
        val updated = com.example.data.catalog.HadithStudyHelper.upsertNote(currentJson, hadithKey, noteText)
        prefs.saveHadithNotesJson(updated)
    }

    fun saveZakatHistoryEntry(entry: com.example.domain.ZakatHistoryEntry, existingJson: String) = viewModelScope.launch {
        val updated = listOf(entry) + com.example.domain.ZakatCalculator.decodeHistory(existingJson)
        prefs.saveZakatHistoryJson(com.example.domain.ZakatCalculator.encodeHistory(updated))
        _toastMessage.value = "Calcul Zakat enregistré dans l'historique."
    }

    fun clearZakatHistory() = viewModelScope.launch {
        prefs.saveZakatHistoryJson("")
    }

    fun toggleLearningStepCompleted(stepKey: String) = viewModelScope.launch {
        prefs.toggleLearningStepCompleted(stepKey)
    }

    override fun onCleared() {
        activeAiJob?.cancel()
        shamelaSaveJob?.cancel()
        quranSearchJob?.cancel()
        shamelaSearchJob?.cancel()
        onlineBookSearchJob?.cancel()
        audio.onPodcastPositionUpdate = null
        audio.onSurahPositionUpdate = null
        super.onCleared()
    }
}
