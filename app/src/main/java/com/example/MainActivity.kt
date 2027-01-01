package com.example

import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.i18n.LocalStrings
import com.example.i18n.stringsFor
import com.example.ui.RafiqViewModel
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.screens.AsmaUlHusnaScreen
import com.example.ui.screens.AssistantScreen
import com.example.ui.screens.AudioPlayerScreen
import com.example.ui.screens.AudioRadioHubScreen
import com.example.ui.screens.BookReaderScreen
import com.example.ui.screens.CompanionScreen
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.EncyclopediaScreen
import com.example.ui.screens.GoogleMapsHubScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IslamicCalendarScreen
import com.example.ui.screens.IstighfarScreen
import com.example.ui.screens.LearningScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.MemorizationScreen
import com.example.ui.screens.PodcastsScreen
import com.example.ui.screens.PrayerAndQiblaScreen
import com.example.ui.screens.ProgressDashboardScreen
import com.example.ui.screens.QuranHubScreen
import com.example.ui.screens.QuranReaderScreen
import com.example.ui.screens.RadioScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TajwidGuideScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.screens.WorldRadioScreen
import com.example.ui.screens.ZakatCalculatorScreen
import com.example.ui.screens.WidgetGalleryScreen
import com.example.ui.theme.RafiqIslamTheme
import com.example.ui.theme.ReadingVisuals

private sealed class ActiveScreen {
    data object Home : ActiveScreen()
    data object QuranHub : ActiveScreen()
    data class Library(val initialTab: Int = 0) : ActiveScreen()
    data object Companion : ActiveScreen()
    data object Assistant : ActiveScreen()
    data class QuranReader(val surah: Int, val ayah: Int) : ActiveScreen()
    data class BookReader(val bookId: String) : ActiveScreen()
    data object AudioPlayer : ActiveScreen()
    data class AudioHub(val initialTab: Int = 0, val openPodcastPlayer: Boolean = false) : ActiveScreen()
    data object Downloads : ActiveScreen()
    data class Prayer(val startOnQibla: Boolean = false) : ActiveScreen()
    data object Settings : ActiveScreen()
    data object Tasbih : ActiveScreen()
    data object Istighfar : ActiveScreen()
    data object Asma : ActiveScreen()
    data object Zakat : ActiveScreen()
    data object Tajwid : ActiveScreen()
    data object Memorization : ActiveScreen()
    data object Radio : ActiveScreen()
    data object IslamicCalendar : ActiveScreen()
    data object Learning : ActiveScreen()
    data class Podcasts(val openPlayer: Boolean = false) : ActiveScreen()
    data class Encyclopedia(val initialTab: Int = 0) : ActiveScreen()
    data object Dashboard : ActiveScreen()
    data class Ramadan(val initialTab: Int = 0) : ActiveScreen()
    data object HajjUmrah : ActiveScreen()
    data object GoogleMaps : ActiveScreen()
    data object Widgets : ActiveScreen()
    data object Onboarding : ActiveScreen()
}

class MainActivity : ComponentActivity() {
    private val pendingWidgetRoute = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)
        pendingWidgetRoute.value = intent?.getStringExtra("extra_open_route")

        enableEdgeToEdge()
        setContent {
            RafiqAppRoot(
                pendingRoute = pendingWidgetRoute.value,
                onPendingRouteConsumed = { pendingWidgetRoute.value = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingWidgetRoute.value = intent.getStringExtra("extra_open_route")
    }
}

@Composable
fun RafiqAppRoot(
    viewModel: RafiqViewModel = viewModel(),
    pendingRoute: String? = null,
    onPendingRouteConsumed: () -> Unit = {},
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val settingsLoaded by viewModel.settingsLoaded.collectAsStateWithLifecycle()
    val surahs by viewModel.surahs.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val collections by viewModel.collections.collectAsStateWithLifecycle()
    val memorization by viewModel.memorization.collectAsStateWithLifecycle()
    val downloads by viewModel.downloads.collectAsStateWithLifecycle()
    val totalDownloadBytes by viewModel.totalDownloadBytes.collectAsStateWithLifecycle()
    val libraryBooks by viewModel.libraryBooks.collectAsStateWithLifecycle()
    val libraryProgress by viewModel.libraryProgress.collectAsStateWithLifecycle()
    val libraryBytesUsed by viewModel.libraryBytesUsed.collectAsStateWithLifecycle()
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val worldRadios by viewModel.worldRadios.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val isQuranCorpusReady by viewModel.isQuranCorpusReady.collectAsStateWithLifecycle()
    val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()
    val nearestMosqueSyncState by viewModel.nearestMosqueSyncState.collectAsStateWithLifecycle()
    val encyclopediaProgress by viewModel.encyclopediaProgress.collectAsStateWithLifecycle()
    val readProphetIds = remember(encyclopediaProgress) {
        encyclopediaProgress.filter { it.section == "prophet" }.map { it.itemId }.toSet()
    }

    val locationPermLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[android.Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.syncNearestMosque(forceRefresh = true, silent = false)
        } else {
            viewModel.showMessage(
                com.example.i18n.pickLang(
                    settings.language,
                    "تم رفض إذن الموقع — يمكنك اختيار مدينتك يدويًا.",
                    "Permission GPS refusée — votre ville actuelle reste active.",
                    "Location denied — keeping your selected city.",
                    "Permiso denegado — se mantiene tu ciudad actual."
                )
            )
        }
    }
    val requestNearestMosqueSync: () -> Unit = {
        if (com.example.data.remote.NearestMosqueClient.hasLocationPermission(context)) {
            viewModel.syncNearestMosque(forceRefresh = true, silent = false)
        } else {
            locationPermLauncher.launch(
                arrayOf(
                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION,
                )
            )
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    var activeFloatingNotif by remember { mutableStateOf<com.example.ui.components.FloatingNotification?>(null) }
    LaunchedEffect(toastMsg) {
        toastMsg?.let { raw ->
            val formatted = com.example.i18n.convertDigits(raw, settings.useArabicIndicNumerals)
            val notifType = com.example.ui.components.FloatingNotification.inferNotifType(raw)
            if (settings.floatingNotifEnabled) {
                activeFloatingNotif = com.example.ui.components.FloatingNotification(
                    message = formatted,
                    type = notifType,
                    playSound = settings.floatingNotifSoundEnabled
                )
                if (settings.floatingNotifSoundEnabled && !settings.muteAllNotifications) {
                    val soundKind = when (notifType) {
                        com.example.ui.components.FloatingNotifType.INFO -> com.example.service.SoberBeepKind.fromKey(settings.floatingNotifSoundStyle)
                        else -> notifType.toBeepKind()
                    }
                    com.example.service.SoberSoundNotifier.playBeep(
                        context = context,
                        kind = soundKind,
                        muteAllNotifications = settings.muteAllNotifications,
                        floatingNotifSoundEnabled = settings.floatingNotifSoundEnabled,
                    )
                }
            } else {
                snackbarHostState.showSnackbar(formatted)
            }
            viewModel.clearMessage()
        }
    }

    val strings = remember(settings.language) { stringsFor(settings.language) }
    val layoutDir = if (settings.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val prayerTimes = remember(
        settings.selectedCityId, settings.useCustomLocation, settings.customLat, settings.customLng, settings.customTimeZoneId,
        settings.autoSyncNearestMosque, settings.nearestMosqueActive, settings.nearestMosqueLat, settings.nearestMosqueLng,
        settings.nearestMosqueName, settings.nearestMosqueDistanceMeters,
        settings.calculationMethodId, settings.asrJuristic, settings.highLatitudeRule, settings.prayerSource, settings.alAdhanCachedJson,
        settings.fajrOffsetMin, settings.dhuhrOffsetMin, settings.asrOffsetMin, settings.maghribOffsetMin, settings.ishaOffsetMin
    ) {
        viewModel.computeTodayPrayers(settings)
    }

    var activeTab by remember { mutableIntStateOf(0) }
    var activeScreen by remember {
        mutableStateOf<ActiveScreen>(
            ActiveScreen.QuranReader(
                surah = settings.lastSurah.takeIf { it in 1..114 } ?: 1,
                ayah = settings.lastAyah.takeIf { it > 0 } ?: 1
            )
        )
    }
    var isReaderFullscreen by remember { mutableStateOf(false) }
    var hasAutoNavigatedOnboarding by remember { mutableStateOf(false) }
    var audioPopupMode by remember { mutableStateOf(com.example.ui.components.AudioPopupMode.HIDDEN) }
    LaunchedEffect(audioState.hasActiveTrack) {
        if (audioState.hasActiveTrack && audioPopupMode == com.example.ui.components.AudioPopupMode.HIDDEN) {
            audioPopupMode = com.example.ui.components.AudioPopupMode.MINIMIZED
        } else if (!audioState.hasActiveTrack && audioPopupMode == com.example.ui.components.AudioPopupMode.MINIMIZED) {
            audioPopupMode = com.example.ui.components.AudioPopupMode.HIDDEN
        }
    }
    var showQuranScriptsSheet by remember { mutableStateOf(false) }
    var showQuickThemePopup by remember { mutableStateOf(false) }
    var showQuickTypographyPopup by remember { mutableStateOf(false) }
    var showQuickPrayerPopup by remember { mutableStateOf(false) }
    var showQuickDuaPopup by remember { mutableStateOf(false) }
    var showQuickAiPopup by remember { mutableStateOf(false) }
    var showSmartPopup by remember { mutableStateOf(false) }

    LaunchedEffect(settingsLoaded, settings.onboardingCompleted) {
        if (settingsLoaded && !hasAutoNavigatedOnboarding) {
            hasAutoNavigatedOnboarding = true
            if (!settings.onboardingCompleted && pendingRoute.isNullOrBlank()) {
                activeScreen = ActiveScreen.Onboarding
            } else if (settings.hasOpenedQuranOnce && activeScreen is ActiveScreen.QuranReader) {
                isReaderFullscreen = true
            }
        }
    }

    LaunchedEffect(settingsLoaded) {
        if (settingsLoaded) {
            viewModel.republishPersistentPrayerNotification()
            viewModel.syncNearestMosque(silent = true)
        }
    }

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, settingsLoaded) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME && settingsLoaded) {
                viewModel.republishPersistentPrayerNotification()
                viewModel.refreshWidgetsNow()
                viewModel.syncNearestMosque(silent = true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun navigateToRootTab(tabIdx: Int, libraryInitialTab: Int = 0) {
        activeTab = tabIdx
        activeScreen = when (tabIdx) {
            0 -> ActiveScreen.Home
            1 -> ActiveScreen.QuranHub
            2 -> ActiveScreen.Library(initialTab = libraryInitialTab)
            3 -> ActiveScreen.Companion
            else -> ActiveScreen.Assistant
        }
    }

    fun navigateRoute(route: String) {
        if (route !in setOf("home", "settings")) {
            viewModel.recordRecentQuickRoute(route)
        }
        when (route) {
            "home" -> navigateToRootTab(0)
            "resume_quran" -> activeScreen = ActiveScreen.QuranReader(settings.lastSurah, settings.lastAyah)
            "qibla" -> activeScreen = ActiveScreen.Prayer(startOnQibla = true)
            "prayer" -> activeScreen = ActiveScreen.Prayer(startOnQibla = false)
            "downloads" -> activeScreen = ActiveScreen.Downloads
            "library" -> navigateToRootTab(2, libraryInitialTab = 0)
            "hadith" -> navigateToRootTab(2, libraryInitialTab = 3)
            "tafsir" -> navigateToRootTab(2, libraryInitialTab = 5)
            "quran_scripts" -> showQuranScriptsSheet = true
            "radio_popup" -> audioPopupMode = com.example.ui.components.AudioPopupMode.EXPANDED
            "quick_themes" -> showQuickThemePopup = true
            "quick_typography" -> showQuickTypographyPopup = true
            "quick_prayers" -> showQuickPrayerPopup = true
            "quick_dua" -> showQuickDuaPopup = true
            "quick_ai" -> showQuickAiPopup = true
            "smart_popup" -> showSmartPopup = true
            "tajwid" -> activeScreen = ActiveScreen.Tajwid
            "memorization" -> activeScreen = ActiveScreen.Memorization
            "audio_hub" -> activeScreen = ActiveScreen.AudioHub(initialTab = 0)
            "radio" -> activeScreen = ActiveScreen.AudioHub(initialTab = 1)
            "podcasts" -> activeScreen = ActiveScreen.AudioHub(initialTab = 2)
            "audio_downloads" -> activeScreen = ActiveScreen.AudioHub(initialTab = 3)
            "tasbih" -> activeScreen = ActiveScreen.Tasbih
            "istighfar" -> activeScreen = ActiveScreen.Istighfar
            "asma" -> activeScreen = ActiveScreen.Asma
            "zakat" -> activeScreen = ActiveScreen.Zakat
            "calendar" -> activeScreen = ActiveScreen.IslamicCalendar
            "learning" -> activeScreen = ActiveScreen.Learning
            "encyclopedia" -> activeScreen = ActiveScreen.Encyclopedia(initialTab = 0)
            "encyclopedia_prophets" -> activeScreen = ActiveScreen.Encyclopedia(initialTab = 1)
            "dashboard", "progress" -> activeScreen = ActiveScreen.Dashboard
            "ramadan" -> activeScreen = ActiveScreen.Ramadan(initialTab = 0)
            "ramadan_guide" -> activeScreen = ActiveScreen.Ramadan(initialTab = 4)
            "hajj_umrah", "hajj", "omra", "umrah" -> activeScreen = ActiveScreen.HajjUmrah
            "google_maps" -> activeScreen = ActiveScreen.GoogleMaps
            "widgets" -> activeScreen = ActiveScreen.Widgets
            "onboarding" -> activeScreen = ActiveScreen.Onboarding
            "settings" -> activeScreen = ActiveScreen.Settings
            "assistant", "faqih" -> navigateToRootTab(4)
            "quran" -> navigateToRootTab(1)
            "search" -> navigateToRootTab(1)
            "adhkar" -> navigateToRootTab(3)
            "hisn" -> navigateToRootTab(2, libraryInitialTab = 4)
            "prayers" -> activeScreen = ActiveScreen.Prayer(startOnQibla = false)
            "audio" -> activeScreen = if (audioState.isPodcast) {
                ActiveScreen.AudioHub(initialTab = 2, openPodcastPlayer = true)
            } else {
                ActiveScreen.AudioHub(initialTab = 0)
            }
            "mosques" -> {
                val geoIntent = Intent(Intent.ACTION_VIEW, "geo:0,0?q=mosquee".toUri()).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { context.startActivity(geoIntent) }
                    .onFailure {
                        viewModel.showMessage(
                            com.example.i18n.pickLang(
                                settings.language,
                                "لا يوجد تطبيق خرائط متاح على هذا الجهاز.",
                                "Aucune application de cartes disponible sur cet appareil.",
                                "No map app available on this device.",
                                "No hay aplicación de mapas disponible en este dispositivo."
                            )
                        )
                    }
            }
        }
    }

    LaunchedEffect(pendingRoute) {
        if (!pendingRoute.isNullOrBlank()) {
            navigateRoute(pendingRoute)
            onPendingRouteConsumed()
        }
    }

    val isMainTabScreen = activeScreen is ActiveScreen.Home ||
        activeScreen is ActiveScreen.QuranHub ||
        activeScreen is ActiveScreen.Library ||
        activeScreen is ActiveScreen.Companion ||
        activeScreen is ActiveScreen.Assistant

    CompositionLocalProvider(
        LocalStrings provides strings,
        LocalLayoutDirection provides layoutDir,
    ) {
        RafiqIslamTheme(
            themeMode = settings.themeMode,
            themePalette = settings.themePalette,
            isArabicUi = settings.language.isRtl,
            latinScale = settings.latinFontScale,
            highContrast = settings.highContrast,
            readingVisuals = ReadingVisuals(
                arabicFontChoice = settings.arabicFont,
                arabicFontSizeSp = settings.arabicFontSizeSp,
                lineHeightMultiplier = settings.lineHeightMultiplier,
                nightComfortWarmth = settings.nightComfortWarmth,
            )
        ) {
            val isDarkNow = com.example.ui.theme.LocalReadingVisuals.current.isDark
            DisposableEffect(isDarkNow) {
                val activity = context as? ComponentActivity
                val transparent = android.graphics.Color.TRANSPARENT
                activity?.enableEdgeToEdge(
                    statusBarStyle = if (isDarkNow) {
                        SystemBarStyle.dark(transparent)
                    } else {
                        SystemBarStyle.light(transparent, transparent)
                    },
                    navigationBarStyle = if (isDarkNow) {
                        SystemBarStyle.dark(transparent)
                    } else {
                        SystemBarStyle.light(transparent, transparent)
                    }
                )
                onDispose { }
            }
            val suppressChrome = activeScreen is ActiveScreen.QuranReader && isReaderFullscreen
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                contentWindowInsets = if (suppressChrome) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!suppressChrome) Column {
                        if (isMainTabScreen) {
                            val navAccent = if (com.example.ui.theme.LocalReadingVisuals.current.isDark) {
                                Color(0xFFD4AF37)
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                            val navItemColors = NavigationBarItemDefaults.colors(
                                selectedIconColor = navAccent,
                                selectedTextColor = navAccent,
                                indicatorColor = navAccent.copy(alpha = 0.14f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                tonalElevation = 2.dp,
                            ) {
                                Column {
                                    HorizontalDivider(
                                        thickness = 0.6.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                    )
                                    NavigationBar(
                                        containerColor = Color.Transparent,
                                        tonalElevation = 0.dp,
                                        windowInsets = WindowInsets(0, 0, 0, 0),
                                    ) {
                                        NavigationBarItem(
                                            selected = activeTab == 0,
                                            onClick = { navigateToRootTab(0) },
                                            colors = navItemColors,
                                            icon = { Icon(if (activeTab == 0) Icons.Filled.Home else Icons.Outlined.Home, contentDescription = strings.navHome) },
                                            label = { Text(strings.navHome, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                            modifier = Modifier.testTag("nav_home")
                                        )
                                        NavigationBarItem(
                                            selected = activeTab == 1,
                                            onClick = { navigateToRootTab(1) },
                                            colors = navItemColors,
                                            icon = { Icon(if (activeTab == 1) Icons.AutoMirrored.Filled.MenuBook else Icons.AutoMirrored.Outlined.MenuBook, contentDescription = strings.navQuran) },
                                            label = { Text(strings.navQuran, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                            modifier = Modifier.testTag("nav_quran")
                                        )
                                        NavigationBarItem(
                                            selected = activeTab == 2,
                                            onClick = { navigateToRootTab(2) },
                                            colors = navItemColors,
                                            icon = { Icon(if (activeTab == 2) Icons.Filled.LocalLibrary else Icons.Outlined.LocalLibrary, contentDescription = strings.navLibrary) },
                                            label = { Text(strings.navLibrary, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                            modifier = Modifier.testTag("nav_library")
                                        )
                                        NavigationBarItem(
                                            selected = activeTab == 3,
                                            onClick = { navigateToRootTab(3) },
                                            colors = navItemColors,
                                            icon = { Icon(if (activeTab == 3) Icons.Filled.Explore else Icons.Outlined.Explore, contentDescription = strings.navCompanion) },
                                            label = { Text(strings.navCompanion, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                            modifier = Modifier.testTag("nav_companion")
                                        )
                                        NavigationBarItem(
                                            selected = activeTab == 4,
                                            onClick = { navigateToRootTab(4) },
                                            colors = navItemColors,
                                            icon = { Icon(if (activeTab == 4) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome, contentDescription = strings.navAssistant) },
                                            label = { Text(strings.navAssistant, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                            modifier = Modifier.testTag("nav_assistant")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    when (val screen = activeScreen) {
                        is ActiveScreen.Home -> {
                            val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
                            val podcastEpisodes by viewModel.podcastEpisodes.collectAsStateWithLifecycle()
                            val lastPlayedPodcast = remember(podcastEpisodes) {
                                podcastEpisodes.firstOrNull { it.lastPlayedAt > 0L }
                            }
                            HomeScreen(
                                settings = settings,
                                prayerTimes = prayerTimes,
                                downloads = downloads,
                                memorizedAyahsCount = memorization.sumOf { it.ayahsMemorized },
                                isQuranCorpusReady = isQuranCorpusReady,
                                recentSearches = recentSearches,
                                lastPlayedPodcast = lastPlayedPodcast,
                                onOpenQuranReader = { surah, ayah -> activeScreen = ActiveScreen.QuranReader(surah, ayah) },
                                onOpenAudioPlayer = { activeScreen = ActiveScreen.AudioHub(initialTab = 0) },
                                onPlayLastSurah = { viewModel.audio.playSurah(settings.lastSurah, settings.activeReciterId) },
                                onNavigateRoute = ::navigateRoute,
                                onRecordRecentSearch = { q, c -> viewModel.recordRecentSearch(q, c) },
                                onDeleteRecentSearch = { n -> viewModel.deleteRecentSearch(n) },
                                onClearRecentSearches = { viewModel.clearRecentSearches() },
                                onTogglePrayerChecked = { pKey -> viewModel.toggleDailyPrayerChecked(pKey) },
                                onSelectHomePreset = { preset -> viewModel.setHomeLayoutPreset(preset) },
                                onMoveHomeCard = { key, dir -> viewModel.moveHomeCard(settings.homeCardOrderCsv, key, dir) },
                                onToggleHomeCard = { k, v -> viewModel.setHomeCardVisibility(k, v) },
                                onResetHomeLayout = { viewModel.resetHomeLayoutDefaults() },
                                onAskAi = { q ->
                                    viewModel.askAi(q)
                                    navigateToRootTab(4)
                                },
                                onToggleFloatingSound = {
                                    val next = !settings.floatingNotifSoundEnabled
                                    viewModel.setFloatingNotifSoundEnabled(next)
                                    if (next) {
                                        viewModel.previewSoberBeep()
                                    }
                                    viewModel.showMessage(
                                        com.example.i18n.pickLang(
                                            settings.language,
                                            if (next) "تم تفعيل صوت التنبيهات الهادئ." else "تم كتم صوت التنبيهات.",
                                            if (next) "Bip discret des notifications activé." else "Son des notifications coupé.",
                                            if (next) "Sober notification beep enabled." else "Notification beep muted.",
                                            if (next) "Aviso sonoro discreto activado." else "Sonido de avisos silenciado."
                                        )
                                    )
                                },
                                onQuickTasbihPlusOne = {
                                    val nextCount = settings.tasbihCount + 1
                                    viewModel.saveTasbih(nextCount, settings.tasbihTarget, settings.tasbihPhraseIndex)
                                    if (settings.tasbihVibrate) {
                                        com.example.util.AndroidCompatHelper.triggerSoberHaptic(
                                            context,
                                            isStrong = nextCount % settings.tasbihTarget.coerceAtLeast(1) == 0
                                        )
                                    }
                                    if (settings.floatingNotifSoundEnabled && !settings.muteAllNotifications) {
                                        com.example.service.SoberSoundNotifier.playBeep(
                                            context = context,
                                            kind = if (nextCount % settings.tasbihTarget.coerceAtLeast(1) == 0) {
                                                com.example.service.SoberBeepKind.SUCCESS
                                            } else {
                                                com.example.service.SoberBeepKind.SUBTLE_TICK
                                            },
                                            muteAllNotifications = settings.muteAllNotifications,
                                            floatingNotifSoundEnabled = settings.floatingNotifSoundEnabled,
                                        )
                                    }
                                    if (nextCount % settings.tasbihTarget.coerceAtLeast(1) == 0) {
                                        viewModel.showMessage(
                                            com.example.i18n.pickLang(
                                                settings.language,
                                                "تم إتمام دورة التسبيح ($nextCount).",
                                                "Cycle de Tasbih complété ($nextCount).",
                                                "Tasbih cycle completed ($nextCount).",
                                                "Ciclo de Tasbih completado ($nextCount)."
                                            )
                                        )
                                    }
                                },
                                onSelectHomeMode = { viewModel.setHomeMode(it) },
                                typographyActions = com.example.ui.components.TypographyQuickActions(
                                    onSelectArabicFont = { viewModel.setArabicFont(it) },
                                    onSetArabicFontSize = { viewModel.setArabicFontSize(it) },
                                    onSetLatinFontScale = { viewModel.setLatinFontScale(it) },
                                    onSetLineHeightMultiplier = { viewModel.setLineHeightMultiplier(it) },
                                    onToggleArabicDigits = { viewModel.setUseArabicIndicNumerals(!settings.useArabicIndicNumerals) },
                                    onResetDefaults = {
                                        viewModel.setArabicFont(com.example.ui.theme.ArabicFontChoice.READEX_PRO)
                                        viewModel.setArabicFontSize(26f)
                                        viewModel.setLatinFontScale(1.0f)
                                        viewModel.setLineHeightMultiplier(1.85f)
                                        viewModel.setUseArabicIndicNumerals(false)
                                    },
                                    onOpenPopup = { showQuickTypographyPopup = true },
                                ),
                                nearestMosqueSyncState = nearestMosqueSyncState,
                                onSyncNearestMosque = requestNearestMosqueSync,
                                encyclopediaReadProphetIds = readProphetIds,
                                onMarkStoryRead = { storyId -> viewModel.recordQuranStoryRead(storyId) },
                            )
                        }

                        is ActiveScreen.QuranHub -> QuranHubScreen(
                            surahs = surahs,
                            bookmarks = bookmarks,
                            collections = collections,
                            searchResults = searchResults,
                            settings = settings,
                            onSearch = { viewModel.searchQuran(it) },
                            onOpenSurah = { s, a -> activeScreen = ActiveScreen.QuranReader(s, a) },
                            onPlaySurah = { s -> viewModel.audio.playSurah(s, settings.activeReciterId) },
                            onDownloadSurah = { s ->
                                viewModel.enqueueSurahTextDownload(s)
                                viewModel.showMessage(
                                    com.example.i18n.pickLang(
                                        settings.language,
                                        "تمت إضافة السورة رقم $s لقائمة التنزيل دون إنترنت.",
                                        "Sourate $s ajoutée au téléchargement hors ligne.",
                                        "Queued Surah $s for offline reading.",
                                        "Sura $s añadida a descargas sin conexión."
                                    )
                                )
                            },
                            onCreateCollection = { t, d -> viewModel.createCollection(t, d) },
                            onDeleteCollection = { id -> viewModel.deleteCollection(id) },
                            onRemoveBookmark = { s, a -> viewModel.toggleBookmark(s, a, "", true) },
                            onUpdateRepeat = { target, pauseSec -> viewModel.setQuranRepeat(target, pauseSec) },
                            onSaveHifzReviews = { json -> viewModel.saveHifzReviewJson(json) },
                            onUpdateKhatmaConfig = { wp, h, m -> viewModel.setKhatmaConfig(wp, h, m) },
                            onCompleteWird = {
                                viewModel.incrementKhatmaWird()
                                viewModel.showMessage(
                                    com.example.i18n.pickLang(
                                        settings.language,
                                        "تم تسجيل إتمام الورد اليومي، بارك الله فيك.",
                                        "Wird quotidien enregistré, BarakAllahu fik.",
                                        "Daily Wird logged, BarakAllahu fik.",
                                        "Wird diario registrado, BarakAllahu fik."
                                    )
                                )
                            },
                            onResetKhatma = { viewModel.resetKhatmaWirds() },
                            onOpenQuranScripts = { showQuranScriptsSheet = true },
                            prayerTimes = prayerTimes,
                            onOpenRamadan = { activeScreen = ActiveScreen.Ramadan(initialTab = 0) },
                        )

                        is ActiveScreen.QuranReader -> QuranReaderScreen(
                            surahNumber = screen.surah,
                            initialAyah = screen.ayah,
                            viewModel = viewModel,
                            settings = settings,
                            settingsLoaded = settingsLoaded,
                            audioState = audioState,
                            bookmarks = bookmarks,
                            collections = collections,
                            onBack = {
                                isReaderFullscreen = false
                                navigateToRootTab(activeTab)
                            },
                            onOpenAudioPlayer = {
                                isReaderFullscreen = false
                                activeScreen = ActiveScreen.AudioHub(initialTab = 0)
                            },
                            onFullscreenChanged = { isReaderFullscreen = it },
                            onExplainAyahWithAi = { prompt ->
                                isReaderFullscreen = false
                                viewModel.askAi(prompt)
                                navigateRoute("assistant")
                            },
                            onNavigateRoute = { route ->
                                isReaderFullscreen = false
                                navigateRoute(route)
                            },
                            onSwitchSurah = { sn, an ->
                                activeScreen = ActiveScreen.QuranReader(sn, an)
                            }
                        )

                        is ActiveScreen.AudioPlayer -> AudioPlayerScreen(
                            viewModel = viewModel,
                            settings = settings,
                            audioState = audioState,
                            onBack = { navigateToRootTab(activeTab) }
                        )

                        is ActiveScreen.AudioHub -> AudioRadioHubScreen(
                            viewModel = viewModel,
                            settings = settings,
                            audioState = audioState,
                            downloads = downloads,
                            initialTab = screen.initialTab,
                            openPodcastPlayer = screen.openPodcastPlayer,
                            onOpenDownloads = { activeScreen = ActiveScreen.Downloads },
                            onBack = { navigateToRootTab(activeTab) }
                        )

                        is ActiveScreen.Downloads -> DownloadsScreen(
                            viewModel = viewModel,
                            settings = settings,
                            downloads = downloads,
                            totalBytesUsed = totalDownloadBytes,
                            onBack = { navigateToRootTab(activeTab) }
                        )

                        is ActiveScreen.Prayer -> PrayerAndQiblaScreen(
                            viewModel = viewModel,
                            settings = settings,
                            prayerTimes = prayerTimes,
                            startOnQibla = screen.startOnQibla,
                            onOpenWidgets = { activeScreen = ActiveScreen.Widgets },
                            onBack = { navigateToRootTab(activeTab) }
                        )

                        is ActiveScreen.Library -> LibraryScreen(
                            viewModel = viewModel,
                            settings = settings,
                            books = libraryBooks,
                            libraryProgress = libraryProgress,
                            prayerTimes = prayerTimes,
                            libraryBytesUsed = libraryBytesUsed,
                            initialTab = screen.initialTab,
                            onOpenBook = { id -> activeScreen = ActiveScreen.BookReader(id) },
                            onToggleBookFavorite = { id, fav -> viewModel.toggleLibraryFavorite(id, fav) },
                            onImportLocalBook = { uri -> viewModel.importLocalBook(uri) },
                            onOpenDownloads = { activeScreen = ActiveScreen.Downloads },
                            onOpenPodcasts = { activeScreen = ActiveScreen.AudioHub(initialTab = 2) },
                            onOpenAudioHub = { activeScreen = ActiveScreen.AudioHub(initialTab = 0) },
                            onNavigateRoute = ::navigateRoute,
                            onExplainHadithWithAi = { l, ex, q ->
                                viewModel.askContextualAi(l, ex, q)
                                navigateToRootTab(4)
                            }
                        )

                        is ActiveScreen.BookReader -> BookReaderScreen(
                            bookId = screen.bookId,
                            viewModel = viewModel,
                            settings = settings,
                            onExplainChapterWithAi = { l, ex, q ->
                                viewModel.askContextualAi(l, ex, q)
                                navigateToRootTab(4)
                            },
                            onBack = { navigateToRootTab(2) }
                        )

                        is ActiveScreen.Companion -> CompanionScreen(
                            settings = settings,
                            memorization = memorization,
                            prayerTimes = prayerTimes,
                            onToggleDailyTask = { key -> viewModel.toggleDailyTaskChecked(key) },
                            onOpenQuranSurah = { s -> activeScreen = ActiveScreen.QuranReader(s, 1) },
                            onNavigateRoute = ::navigateRoute
                        )

                        is ActiveScreen.Assistant -> AssistantScreen(
                            viewModel = viewModel,
                            settings = settings,
                            messages = chatMessages,
                            aiState = aiState,
                            onOpenAiSettings = { activeScreen = ActiveScreen.Settings }
                        )

                        is ActiveScreen.Settings -> SettingsScreen(
                            viewModel = viewModel,
                            settings = settings,
                            reports = reports,
                            onOpenWidgets = { activeScreen = ActiveScreen.Widgets },
                            onReplayOnboarding = { activeScreen = ActiveScreen.Onboarding },
                            onBack = { navigateToRootTab(activeTab) }
                        )

                        is ActiveScreen.Widgets -> com.example.ui.screens.WidgetGalleryScreen(
                            lang = settings.language,
                            settings = settings,
                            prayerTimes = prayerTimes,
                            onSetOpacity = { viewModel.setWidgetOpacityPercent(it) },
                            onSetThemeKey = { viewModel.setWidgetThemeKey(it) },
                            onSetAnimatedMotifs = { viewModel.setWidgetAnimatedMotifs(it) },
                            onSetShowCountdownSeconds = { viewModel.setWidgetShowCountdownSeconds(it) },
                            onRefreshWidgets = { viewModel.refreshWidgetsNow() },
                            onBack = { activeScreen = ActiveScreen.Settings }
                        )

                        is ActiveScreen.Onboarding -> com.example.ui.screens.OnboardingScreen(
                            settings = settings,
                            onSelectLanguage = { viewModel.setLanguage(it) },
                            onSelectUseArabicIndicNumerals = { viewModel.setUseArabicIndicNumerals(it) },
                            onSelectRiwaya = { viewModel.setActiveRiwaya(it) },
                            onSelectFont = { viewModel.setArabicFont(it) },
                            onSelectMushafDarkInk = { viewModel.setMushafDarkInkStyle(it) },
                            onSelectCity = { viewModel.setCity(it) },
                            onSelectMethod = { viewModel.setCalculationMethod(it) },
                            onSelectAsrJuristic = { viewModel.setAsrJuristic(it) },
                            onSelectHighLatitudeRule = { viewModel.setHighLatitudeRule(it) },
                            onSelectMadhhab = { viewModel.setSelectedMadhhab(it) },
                            onApplyWorldLocation = { selected, autoApply -> viewModel.setCustomWorldLocation(selected, autoApply) },
                            onSelectUse24Hour = { viewModel.setUse24HourFormat(it) },
                            onSelectKhatmaWird = { viewModel.setKhatmaConfig(wirdPages = it) },
                            onSelectTasbihTarget = { viewModel.saveTasbih(settings.tasbihCount, it, settings.tasbihPhraseIndex) },
                            onSelectPalette = { viewModel.setThemePalette(it) },
                            onSelectThemeMode = { viewModel.setThemeMode(it) },
                            onToggleFloatingNotif = { viewModel.setFloatingNotifEnabled(it) },
                            onToggleFloatingSound = { viewModel.setFloatingNotifSoundEnabled(it) },
                            onFinish = {
                                viewModel.setOnboardingCompleted(true)
                                navigateToRootTab(0)
                            }
                        )

                        is ActiveScreen.Tasbih -> TasbihScreen(
                            viewModel = viewModel,
                            settings = settings,
                            onOpenIstighfar = { activeScreen = ActiveScreen.Istighfar },
                            onBack = { navigateToRootTab(activeTab) }
                        )
                        is ActiveScreen.Istighfar -> IstighfarScreen(
                            viewModel = viewModel,
                            settings = settings,
                            onOpenQuranRef = { s, a -> activeScreen = ActiveScreen.QuranReader(s, a) },
                            onBack = { navigateToRootTab(activeTab) }
                        )
                        is ActiveScreen.Asma -> AsmaUlHusnaScreen(settings) { navigateToRootTab(activeTab) }
                        is ActiveScreen.Zakat -> ZakatCalculatorScreen(viewModel = viewModel, settings = settings) { navigateToRootTab(activeTab) }
                        is ActiveScreen.Tajwid -> TajwidGuideScreen(settings) { navigateToRootTab(activeTab) }
                        is ActiveScreen.Memorization -> MemorizationScreen(
                            viewModel = viewModel,
                            memorization = memorization,
                            language = settings.language,
                            useArabicIndic = settings.useArabicIndicNumerals,
                            onOpenSurah = { s -> activeScreen = ActiveScreen.QuranReader(s, 1) },
                            onBack = { navigateToRootTab(activeTab) }
                        )
                        is ActiveScreen.Radio -> WorldRadioScreen(viewModel, settings) { navigateToRootTab(activeTab) }
                        is ActiveScreen.IslamicCalendar -> IslamicCalendarScreen(
                            viewModel = viewModel,
                            settings = settings,
                            onNavigateRoute = ::navigateRoute,
                            onBack = { navigateToRootTab(activeTab) },
                        )
                        is ActiveScreen.Learning -> LearningScreen(
                            viewModel = viewModel,
                            settings = settings,
                            memorization = memorization,
                            prayerTimes = prayerTimes,
                            onOpenMemorization = { activeScreen = ActiveScreen.Memorization },
                            onOpenQuran = { navigateToRootTab(1) },
                            onOpenLibrary = { navigateToRootTab(2, libraryInitialTab = 3) },
                            onOpenEncyclopedia = { activeScreen = ActiveScreen.Encyclopedia(initialTab = 0) },
                            onOpenRamadan = { activeScreen = ActiveScreen.Ramadan(initialTab = 0) },
                            onAskAi = { prompt ->
                                viewModel.askAi(prompt)
                                navigateToRootTab(4)
                            },
                            onBack = { navigateToRootTab(activeTab) }
                        )
                        is ActiveScreen.Podcasts -> PodcastsScreen(
                            viewModel = viewModel,
                            settings = settings,
                            audioState = audioState,
                            openPlayerInitially = screen.openPlayer,
                            onBack = { navigateToRootTab(activeTab) }
                        )
                        is ActiveScreen.Encyclopedia -> EncyclopediaScreen(
                            viewModel = viewModel,
                            settings = settings,
                            onOpenQuranRef = { s, a -> activeScreen = ActiveScreen.QuranReader(s, a) },
                            onExplainWithAi = { l, ex, q ->
                                viewModel.askContextualAi(l, ex, q)
                                navigateToRootTab(4)
                            },
                            initialTab = screen.initialTab,
                            onBack = { navigateToRootTab(activeTab) }
                        )
                        is ActiveScreen.Dashboard -> ProgressDashboardScreen(
                            settings = settings,
                            encyclopediaReadProphetIds = readProphetIds,
                            onTogglePrayerChecked = { pKey -> viewModel.toggleDailyPrayerChecked(pKey) },
                            onQuickIstighfarPlusOne = {
                                val nextCount = settings.istighfarCount + 1
                                viewModel.saveIstighfar(nextCount, settings.istighfarTarget, settings.istighfarPhraseIndex)
                                if (settings.tasbihVibrate) {
                                    com.example.util.AndroidCompatHelper.triggerSoberHaptic(
                                        context,
                                        isStrong = settings.istighfarTarget > 0 && nextCount % settings.istighfarTarget == 0
                                    )
                                }
                                if (settings.floatingNotifSoundEnabled && !settings.muteAllNotifications) {
                                    com.example.service.SoberSoundNotifier.playBeep(
                                        context = context,
                                        kind = if (settings.istighfarTarget > 0 && nextCount % settings.istighfarTarget == 0) {
                                            com.example.service.SoberBeepKind.SUCCESS
                                        } else {
                                            com.example.service.SoberBeepKind.SUBTLE_TICK
                                        },
                                        muteAllNotifications = settings.muteAllNotifications,
                                        floatingNotifSoundEnabled = settings.floatingNotifSoundEnabled,
                                    )
                                }
                            },
                            onNavigateRoute = ::navigateRoute,
                            onBack = { navigateToRootTab(activeTab) },
                            onSetPrayerForDate = { iso, pKey, checked ->
                                viewModel.setPrayerForDate(iso, pKey, checked)
                            },
                            onUpdateDhikrTarget = { newTarget ->
                                viewModel.setDailyDhikrTarget(newTarget)
                            },
                            onUpdateQuranGoalPages = { newPages ->
                                viewModel.setDailyGoalPages(newPages)
                            },
                            onSetMuteAllNotifications = { muted ->
                                viewModel.setMuteAllNotifications(muted)
                            },
                        )
                        is ActiveScreen.Ramadan -> com.example.ui.screens.RamadanScreen(
                            settings = settings,
                            prayerTimes = prayerTimes,
                            onSaveState = { st -> viewModel.saveRamadanState(st) },
                            onSetSuhurIftarReminder = { enabled ->
                                viewModel.setEventReminders(suhurIftar = enabled)
                            },
                            onOpenQuranReader = { surah, ayah ->
                                activeScreen = ActiveScreen.QuranReader(surah, ayah)
                            },
                            onAskFaqih = { prompt ->
                                viewModel.askAi(prompt)
                                navigateToRootTab(4)
                            },
                            initialTab = screen.initialTab,
                            onBack = { navigateToRootTab(activeTab) },
                        )
                        is ActiveScreen.HajjUmrah -> com.example.ui.screens.HajjUmrahScreen(
                            settings = settings,
                            onSaveState = { st -> viewModel.saveHajjUmrahState(st) },
                            onOpenQibla = { activeScreen = ActiveScreen.Prayer(startOnQibla = true) },
                            onBack = { navigateToRootTab(activeTab) },
                        )
                        is ActiveScreen.GoogleMaps -> GoogleMapsHubScreen(
                            viewModel = viewModel,
                            settings = settings,
                            onBack = { navigateToRootTab(activeTab) },
                        )
                        is ActiveScreen.Widgets -> WidgetGalleryScreen(
                            lang = settings.language,
                            settings = settings,
                            prayerTimes = prayerTimes,
                            onSetOpacity = { viewModel.setWidgetOpacityPercent(it) },
                            onSetThemeKey = { viewModel.setWidgetThemeKey(it) },
                            onSetAnimatedMotifs = { viewModel.setWidgetAnimatedMotifs(it) },
                            onSetShowCountdownSeconds = { viewModel.setWidgetShowCountdownSeconds(it) },
                            onSetHighContrast = { viewModel.setWidgetHighContrast(it) },
                            onSetTextScale = { viewModel.setWidgetTextScale(it) },
                            onRefreshWidgets = { viewModel.refreshWidgetsNow() },
                            onBack = { navigateToRootTab(activeTab) },
                        )
                    }

                    // Intelligent, fully integrated Floating Quick Menu (available across screens, hidden in fullscreen/Onboarding/Assistant)
                    val hideFloatingMenu = suppressChrome ||
                        activeScreen is ActiveScreen.Assistant ||
                        activeScreen is ActiveScreen.Onboarding
                    if (settings.floatingMenuEnabled && !hideFloatingMenu) {
                        val currentRouteKey = when (activeScreen) {
                            is ActiveScreen.Home -> "home"
                            is ActiveScreen.QuranHub -> "quran"
                            is ActiveScreen.QuranReader -> "quran_reader"
                            is ActiveScreen.Library -> "library"
                            is ActiveScreen.BookReader -> "book_reader"
                            is ActiveScreen.Companion -> "companion"
                            is ActiveScreen.AudioHub, is ActiveScreen.AudioPlayer -> "audio_hub"
                            is ActiveScreen.Radio -> "radio"
                            is ActiveScreen.Podcasts -> "podcasts"
                            is ActiveScreen.Downloads -> "downloads"
                            is ActiveScreen.Prayer -> "prayer"
                            is ActiveScreen.Tasbih -> "tasbih"
                            is ActiveScreen.Istighfar -> "istighfar"
                            is ActiveScreen.Memorization -> "memorization"
                            is ActiveScreen.Tajwid -> "tajwid"
                            is ActiveScreen.IslamicCalendar -> "calendar"
                            is ActiveScreen.Asma -> "asma"
                            is ActiveScreen.Zakat -> "zakat"
                            is ActiveScreen.Encyclopedia -> "encyclopedia"
                            is ActiveScreen.Dashboard -> "dashboard"
                            is ActiveScreen.Ramadan -> "ramadan"
                            is ActiveScreen.HajjUmrah -> "hajj_umrah"
                            is ActiveScreen.GoogleMaps -> "google_maps"
                            is ActiveScreen.Learning -> "learning"
                            is ActiveScreen.Widgets -> "widgets"
                            is ActiveScreen.Settings -> "settings"
                            else -> "home"
                        }
                        val nowMs = com.example.ui.components.rememberLifecycleTimeMillis(30_000L)
                        val (nextPrayerName, nextPrayerMs) = prayerTimes.nextPrayer(nowMs)
                        val minToNext = ((nextPrayerMs - nowMs).coerceAtLeast(0L) / 60_000L)
                        val cdStr = if (settings.language == com.example.i18n.AppLanguage.AR) {
                            "${minToNext / 60} س %02d د".format(minToNext % 60)
                        } else {
                            "${minToNext / 60}h %02dm".format(minToNext % 60)
                        }
                        val isFriday = remember(nowMs / 3_600_000L) {
                            java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_WEEK) == java.util.Calendar.FRIDAY
                        }
                        val recentList = remember(settings.recentQuickRoutesCsv) {
                            settings.recentQuickRoutesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        }
                        val lastSurahObj = remember(settings.lastSurah) {
                            com.example.data.catalog.QuranCatalog.surahByNumber(settings.lastSurah)
                        }
                        val lastSurahLabel = if (lastSurahObj != null) {
                            if (settings.language == com.example.i18n.AppLanguage.AR) lastSurahObj.nameArabic else lastSurahObj.nameLatin
                        } else ""
                        val ramadanActiveLoc = remember(
                            settings.selectedCityId,
                            settings.useCustomLocation,
                            settings.customTimeZoneId,
                        ) {
                            com.example.data.catalog.WorldRegionsCatalog.resolveActiveLocation(settings)
                        }
                        val ramadanMomentMenu = remember(
                            prayerTimes,
                            nowMs / 60_000L,
                            ramadanActiveLoc.timeZoneId,
                            settings.hijriOffsetDays,
                        ) {
                            com.example.domain.RamadanCalculator.computeMoment(
                                prayerTimes = prayerTimes,
                                nowMs = nowMs,
                                timeZoneId = ramadanActiveLoc.timeZoneId,
                                hijriOffsetDays = settings.hijriOffsetDays,
                            )
                        }
                        val isRamadanMenuSeason = com.example.domain.RamadanCalculator.isRamadanSpecialSeason(ramadanMomentMenu)
                        val ramadanMenuLabel = if (isRamadanMenuSeason) {
                            com.example.domain.RamadanCalculator.formatRemainingUntilRamadan(
                                moment = ramadanMomentMenu,
                                lang = settings.language,
                                arabicDigits = settings.useArabicIndicNumerals,
                            )
                        } else ""
                        val menuCtx = com.example.ui.components.FloatingMenuContext(
                            currentRoute = currentRouteKey,
                            nextPrayerLabel = com.example.ui.screens.prayerDisplayName(nextPrayerName, strings),
                            nextPrayerCountdown = cdStr,
                            minutesToNextPrayer = minToNext,
                            isFriday = isFriday,
                            hasActiveAudio = audioState.hasActiveTrack,
                            recentRoutes = recentList,
                            soundEnabled = settings.floatingNotifSoundEnabled && !settings.muteAllNotifications,
                            homeMode = settings.homeMode,
                            lastSurahNumber = settings.lastSurah,
                            lastAyahNumber = settings.lastAyah,
                            lastPageNumber = settings.lastPage,
                            lastSurahLabel = lastSurahLabel,
                            showModeSwitch = settings.floatingMenuShowModeSwitch,
                            showPrayerStrip = settings.floatingMenuShowPrayerStrip,
                            showLastRead = settings.floatingMenuShowLastRead,
                            showAudioStrip = settings.floatingMenuShowAudioStrip,
                            autoDimWhenIdle = settings.floatingMenuAutoDim,
                            dockSide = settings.floatingMenuSide,
                            verticalBias = settings.floatingMenuVerticalBias,
                            isRamadanSeason = isRamadanMenuSeason,
                            ramadanRemainingLabel = ramadanMenuLabel,
                        )
                        com.example.ui.components.FloatingQuickMenu(
                            lang = settings.language,
                            enabledKeys = settings.floatingMenuShortcuts,
                            useArabicIndic = settings.useArabicIndicNumerals,
                            menuContext = menuCtx,
                            audioState = audioState,
                            bottomClearanceDp = if (activeScreen is ActiveScreen.QuranReader) 58f else 14f,
                            onToggleAudioPlay = { viewModel.audio.togglePlayPause() },
                            onAudioNext = { viewModel.audio.skipNext() },
                            onToggleSoundBeep = {
                                val next = !settings.floatingNotifSoundEnabled
                                viewModel.setFloatingNotifSoundEnabled(next)
                                if (next) viewModel.previewSoberBeep()
                                viewModel.showMessage(
                                    com.example.i18n.pickLang(
                                        settings.language,
                                        if (next) "تم تفعيل الصوت الهادئ." else "تم كتم صوت التنبيهات.",
                                        if (next) "Bip discret activé." else "Bip discret coupé.",
                                        if (next) "Sober beep enabled." else "Sober beep muted.",
                                        if (next) "Sonido discreto activado." else "Sonido discreto silenciado."
                                    )
                                )
                            },
                            onQuickTasbihPlusOne = {
                                val nextCount = settings.tasbihCount + 1
                                viewModel.saveTasbih(nextCount, settings.tasbihTarget, settings.tasbihPhraseIndex)
                                if (settings.tasbihVibrate) {
                                    com.example.util.AndroidCompatHelper.triggerSoberHaptic(
                                        context,
                                        isStrong = nextCount % settings.tasbihTarget.coerceAtLeast(1) == 0
                                    )
                                }
                                if (settings.floatingNotifSoundEnabled && !settings.muteAllNotifications) {
                                    com.example.service.SoberSoundNotifier.playBeep(
                                        context = context,
                                        kind = com.example.service.SoberBeepKind.SUBTLE_TICK,
                                        muteAllNotifications = settings.muteAllNotifications,
                                        floatingNotifSoundEnabled = settings.floatingNotifSoundEnabled,
                                    )
                                }
                                viewModel.showMessage(
                                    com.example.i18n.pickLang(
                                        settings.language,
                                        "تسبيح: $nextCount",
                                        "Tasbih : $nextCount",
                                        "Tasbih: $nextCount",
                                        "Tasbih: $nextCount"
                                    )
                                )
                            },
                            onSwitchHomeMode = { nextMode ->
                                viewModel.setHomeMode(nextMode)
                                navigateToRootTab(0)
                                viewModel.showMessage(
                                    com.example.i18n.pickLang(
                                        settings.language,
                                        if (nextMode == "student") "تم التبديل إلى وضع طالب العلم." else "تم التبديل إلى الوضع العادي.",
                                        if (nextMode == "student") "Mode Étudiant activé." else "Mode Normal activé.",
                                        if (nextMode == "student") "Student mode enabled." else "Normal mode enabled.",
                                        if (nextMode == "student") "Modo Estudiante activado." else "Modo Normal activado."
                                    )
                                )
                            },
                            onPositionChanged = { side, bias ->
                                viewModel.setFloatingMenuPosition(side, bias)
                            },
                            onOpenSettings = { activeScreen = ActiveScreen.Settings },
                            onSelect = ::navigateRoute,
                        )
                    }

                    // Unified Draggable Floating Audio Player (Radio, Quran, Podcasts & all audio)
                    val isFullAudioScreen = activeScreen is ActiveScreen.AudioPlayer ||
                        activeScreen is ActiveScreen.Podcasts ||
                        activeScreen is ActiveScreen.AudioHub
                    val showAudioPopup = audioPopupMode != com.example.ui.components.AudioPopupMode.HIDDEN &&
                        !suppressChrome &&
                        activeScreen !is ActiveScreen.Onboarding &&
                        (!isFullAudioScreen || audioPopupMode == com.example.ui.components.AudioPopupMode.EXPANDED)
                    if (showAudioPopup) {
                        com.example.ui.components.FloatingAudioPopup(
                            mode = audioPopupMode,
                            audioState = audioState,
                            stations = worldRadios,
                            favoriteRadioIds = settings.favoriteRadioIds,
                            favoriteAudioKeys = settings.favoriteAudioKeys,
                            xFraction = settings.floatingAudioXFraction,
                            yBias = settings.floatingAudioYBias,
                            bottomClearanceDp = if (activeScreen is ActiveScreen.QuranReader) 58f else 14f,
                            lang = settings.language,
                            useArabicIndic = settings.useArabicIndicNumerals,
                            onTogglePlay = { viewModel.audio.togglePlayPause() },
                            onPrev = { viewModel.audio.skipPrevious() },
                            onNext = { viewModel.audio.skipNext() },
                            onSetSpeed = { spd ->
                                viewModel.audio.setPlaybackSpeed(spd)
                                viewModel.setPlaybackSpeed(spd)
                            },
                            onSetSleepTimer = { min ->
                                viewModel.audio.setSleepTimer(min)
                                viewModel.showMessage(
                                    if (min <= 0) {
                                        com.example.i18n.pickLang(
                                            settings.language,
                                            "تم إيقاف مؤقّت النوم.",
                                            "Minuterie d'arrêt désactivée.",
                                            "Sleep timer cancelled.",
                                            "Temporizador cancelado."
                                        )
                                    } else {
                                        com.example.i18n.pickLang(
                                            settings.language,
                                            "سيتوقف الصوت بعد $min دقيقة.",
                                            "Arrêt automatique dans $min min.",
                                            "Auto-stop in $min min.",
                                            "Parada automática en $min min."
                                        )
                                    }
                                )
                            },
                            onToggleFavorite = {
                                val key = com.example.ui.components.buildFavoriteAudioKey(audioState)
                                if (audioState.isRadio) {
                                    audioState.activeRadioId?.takeIf { it.isNotBlank() }?.let { viewModel.toggleFavoriteRadio(it) }
                                }
                                if (key != null) {
                                    viewModel.toggleFavoriteAudioKey(key)
                                }
                            },
                            onPositionChanged = { xFrac, yBias ->
                                viewModel.setFloatingAudioPosition(xFrac, yBias)
                            },
                            onPlayStation = { st -> viewModel.playWorldRadio(st) },
                            onOpenFullAudio = { tabIdx ->
                                audioPopupMode = com.example.ui.components.AudioPopupMode.MINIMIZED
                                activeScreen = ActiveScreen.AudioHub(initialTab = tabIdx)
                            },
                            onSetMode = { nextMode -> audioPopupMode = nextMode },
                            onStopAndClose = {
                                viewModel.audio.stopAndClear()
                                audioPopupMode = com.example.ui.components.AudioPopupMode.HIDDEN
                            },
                        )
                    }

                    // Regional Quran Scripts & Editions Modal Sheet
                    if (showQuranScriptsSheet) {
                        com.example.ui.screens.QuranScriptsSheet(
                            settings = settings,
                            onApplyEdition = { edition ->
                                viewModel.setActiveRiwaya(edition.riwayaId)
                                viewModel.setArabicFont(edition.fontChoice)
                                viewModel.setMushafDarkInkStyle(edition.darkInk)
                                viewModel.showMessage(
                                    com.example.i18n.pickLang(
                                        settings.language,
                                        "تم تفعيل: ${edition.titleAr}",
                                        "Activé : ${edition.titleFr}",
                                        "Applied: ${edition.titleEn}",
                                        "Aplicado: ${edition.titleEs}"
                                    )
                                )
                                showQuranScriptsSheet = false
                            },
                            onDownloadRiwaya = { riwayaId ->
                                viewModel.enqueueRiwayaDownload(riwayaId)
                                viewModel.showMessage(
                                    com.example.i18n.pickLang(
                                        settings.language,
                                        "بدأ تحميل الرواية للاستعمال دون إنترنت.",
                                        "Téléchargement de la riwaya lancé hors ligne.",
                                        "Riwaya download queued for offline reading.",
                                        "Descarga de riwaya iniciada sin conexión."
                                    )
                                )
                            },
                            onDismiss = { showQuranScriptsSheet = false },
                        )
                    }

                    // Quick Action Pop-up Dialogs (accessible from Floating Quick Menu & Home header)
                    if (showQuickThemePopup) {
                        com.example.ui.components.QuickThemePopupDialog(
                            settings = settings,
                            onSelectPalette = { palette ->
                                viewModel.setThemePalette(palette)
                                palette.suggestedMode?.let { viewModel.setThemeMode(it) }
                            },
                            onSelectMode = { viewModel.setThemeMode(it) },
                            onToggleHighContrast = { viewModel.setHighContrast(it) },
                            onToggleNightComfort = { viewModel.setNightComfort(it) },
                            onResetTheme = { viewModel.resetThemeToSystem() },
                            onDismiss = { showQuickThemePopup = false },
                        )
                    }
                    if (showQuickTypographyPopup) {
                        com.example.ui.components.QuickTypographyPopupDialog(
                            settings = settings,
                            onSelectArabicFont = { viewModel.setArabicFont(it) },
                            onSetArabicFontSize = { viewModel.setArabicFontSize(it) },
                            onSetLatinFontScale = { viewModel.setLatinFontScale(it) },
                            onSetLineHeightMultiplier = { viewModel.setLineHeightMultiplier(it) },
                            onToggleArabicDigits = { viewModel.setUseArabicIndicNumerals(!settings.useArabicIndicNumerals) },
                            onResetDefaults = {
                                viewModel.setArabicFont(com.example.ui.theme.ArabicFontChoice.READEX_PRO)
                                viewModel.setArabicFontSize(26f)
                                viewModel.setLatinFontScale(1.0f)
                                viewModel.setLineHeightMultiplier(1.85f)
                                viewModel.setUseArabicIndicNumerals(false)
                            },
                            onDismiss = { showQuickTypographyPopup = false },
                        )
                    }
                    if (showQuickPrayerPopup) {
                        com.example.ui.components.QuickPrayerPopupDialog(
                            settings = settings,
                            prayerTimes = prayerTimes,
                            syncState = nearestMosqueSyncState,
                            onSyncNearestMosque = requestNearestMosqueSync,
                            onTogglePrayerChecked = { key -> viewModel.toggleDailyPrayerChecked(key) },
                            onOpenQibla = { activeScreen = ActiveScreen.Prayer(startOnQibla = true) },
                            onOpenFullPrayers = { activeScreen = ActiveScreen.Prayer(startOnQibla = false) },
                            onDismiss = { showQuickPrayerPopup = false },
                        )
                    }
                    if (showQuickDuaPopup) {
                        com.example.ui.components.QuickDuaPopupDialog(
                            settings = settings,
                            onTasbihPlusOne = {
                                val nextCount = settings.tasbihCount + 1
                                viewModel.saveTasbih(nextCount, settings.tasbihTarget, settings.tasbihPhraseIndex)
                                if (settings.tasbihVibrate) {
                                    com.example.util.AndroidCompatHelper.triggerSoberHaptic(
                                        context,
                                        isStrong = nextCount % settings.tasbihTarget.coerceAtLeast(1) == 0
                                    )
                                }
                                if (settings.floatingNotifSoundEnabled && !settings.muteAllNotifications) {
                                    com.example.service.SoberSoundNotifier.playBeep(
                                        context = context,
                                        kind = com.example.service.SoberBeepKind.SUBTLE_TICK,
                                        muteAllNotifications = settings.muteAllNotifications,
                                        floatingNotifSoundEnabled = settings.floatingNotifSoundEnabled,
                                    )
                                }
                                viewModel.showMessage(
                                    com.example.i18n.pickLang(
                                        settings.language,
                                        "تسبيح: $nextCount",
                                        "Tasbih : $nextCount",
                                        "Tasbih: $nextCount",
                                        "Tasbih: $nextCount"
                                    )
                                )
                            },
                            onCopyMessage = { viewModel.showMessage(it) },
                            onDismiss = { showQuickDuaPopup = false },
                        )
                    }
                    if (showQuickAiPopup) {
                        com.example.ui.components.QuickAiPopupDialog(
                            settings = settings,
                            onAskAiAndOpen = { q ->
                                viewModel.askAi(q)
                                navigateToRootTab(4)
                            },
                            onOpenFullAssistant = { navigateToRootTab(4) },
                            onDismiss = { showQuickAiPopup = false },
                        )
                    }
                    if (showSmartPopup) {
                        com.example.ui.components.SmartIntelligentPopupDialog(
                            settings = settings,
                            prayerTimes = prayerTimes,
                            audioState = audioState,
                            aiState = aiState,
                            latestAiReply = chatMessages.lastOrNull { !it.isUser },
                            onTogglePrayerChecked = { key -> viewModel.toggleDailyPrayerChecked(key) },
                            onToggleAudioPlay = { viewModel.audio.togglePlayPause() },
                            onQuickTasbihPlusOne = {
                                val nextCount = settings.tasbihCount + 1
                                viewModel.saveTasbih(nextCount, settings.tasbihTarget, settings.tasbihPhraseIndex)
                                if (settings.tasbihVibrate) {
                                    com.example.util.AndroidCompatHelper.triggerSoberHaptic(
                                        context,
                                        isStrong = nextCount % settings.tasbihTarget.coerceAtLeast(1) == 0
                                    )
                                }
                                if (settings.floatingNotifSoundEnabled && !settings.muteAllNotifications) {
                                    com.example.service.SoberSoundNotifier.playBeep(
                                        context = context,
                                        kind = if (nextCount % settings.tasbihTarget.coerceAtLeast(1) == 0) {
                                            com.example.service.SoberBeepKind.SUCCESS
                                        } else {
                                            com.example.service.SoberBeepKind.SUBTLE_TICK
                                        },
                                        muteAllNotifications = settings.muteAllNotifications,
                                        floatingNotifSoundEnabled = settings.floatingNotifSoundEnabled,
                                    )
                                }
                            },
                            onAskAiInline = { q -> viewModel.askAi(q) },
                            onStopAi = { viewModel.stopAiGeneration() },
                            onRetryAi = { viewModel.retryLastAi() },
                            onCycleThemeMode = {
                                val modes = com.example.ui.theme.ThemeMode.entries
                                val nextMode = modes[(modes.indexOf(settings.themeMode) + 1) % modes.size]
                                viewModel.setThemeMode(nextMode)
                            },
                            onToggleArabicDigits = { viewModel.setUseArabicIndicNumerals(!settings.useArabicIndicNumerals) },
                            onToggleSoundBeep = {
                                val next = !settings.floatingNotifSoundEnabled
                                viewModel.setFloatingNotifSoundEnabled(next)
                                if (next) viewModel.previewSoberBeep()
                            },
                            onToggleNightComfort = { viewModel.setNightComfort(!settings.nightComfortWarmth) },
                            onNavigateRoute = ::navigateRoute,
                            onCopyMessage = { viewModel.showMessage(it) },
                            onDismiss = { showSmartPopup = false },
                        )
                    }

                    // Global Floating Notification Banner Overlay (top safe area)
                    com.example.ui.components.FloatingNotificationBanner(
                        notification = activeFloatingNotif,
                        lang = settings.language,
                        useArabicIndic = settings.useArabicIndicNumerals,
                        onDismiss = { activeFloatingNotif = null },
                        modifier = Modifier.align(androidx.compose.ui.Alignment.TopCenter)
                    )

                    // Minimalist animated Bismillah splash overlay on first launch frame
                    var splashTimerDone by remember { mutableStateOf(false) }
                    var splashSkipped by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(1450L)
                        splashTimerDone = true
                    }
                    val showSplash = !splashSkipped && (!splashTimerDone || !settingsLoaded)
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showSplash,
                        exit = androidx.compose.animation.fadeOut(
                            animationSpec = androidx.compose.animation.core.tween(durationMillis = 420)
                        ),
                    ) {
                        com.example.ui.components.BismillahSplashScreen(
                            lang = settings.language,
                            onDismiss = { if (settingsLoaded) splashSkipped = true },
                        )
                    }
                }
            }
        }
    }
}
