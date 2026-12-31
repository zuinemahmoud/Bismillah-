package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.LocalLibrary
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Podcasts
import androidx.compose.material.icons.outlined.Radio
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.catalog.AsbabAlNuzulCatalog
import com.example.data.catalog.IslamicCatalog
import com.example.data.catalog.QuranCatalog
import com.example.i18n.pickLang
import com.example.data.catalog.RiwayaCatalog
import com.example.data.local.DownloadItemEntity
import com.example.data.local.PodcastEpisodeEntity
import com.example.data.local.RecentSearchEntity
import com.example.data.preferences.UserSettings
import com.example.domain.DailyPrayerTimes
import com.example.domain.PrayerMethod
import com.example.domain.PrayerName
import com.example.domain.PrayerTimeCalculator
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.ui.components.ArabicQuranText
import com.example.ui.components.ProvenancePill
import com.example.ui.components.SectionTitleRow
import com.example.ui.theme.LocalReadingVisuals
import kotlinx.coroutines.delay
import java.util.Calendar

private data class QuickToolItem(val id: String, val label: String, val icon: ImageVector)

@Composable
fun HomeScreen(
    settings: UserSettings,
    prayerTimes: DailyPrayerTimes,
    downloads: List<DownloadItemEntity>,
    memorizedAyahsCount: Int = 0,
    isQuranCorpusReady: Boolean = false,
    recentSearches: List<RecentSearchEntity> = emptyList(),
    lastPlayedPodcast: PodcastEpisodeEntity? = null,
    onOpenQuranReader: (surah: Int, ayah: Int) -> Unit,
    onOpenAudioPlayer: () -> Unit,
    onPlayLastSurah: () -> Unit,
    onNavigateRoute: (String) -> Unit,
    onRecordRecentSearch: (String, Int) -> Unit = { _, _ -> },
    onDeleteRecentSearch: (String) -> Unit = {},
    onClearRecentSearches: () -> Unit = {},
    onTogglePrayerChecked: (String) -> Unit = {},
    onSelectHomePreset: (com.example.domain.HomeLayoutPreset) -> Unit = {},
    onMoveHomeCard: (String, Int) -> Unit = { _, _ -> },
    onToggleHomeCard: (String, Boolean) -> Unit = { _, _ -> },
    onResetHomeLayout: () -> Unit = {},
    onAskAi: (String) -> Unit = {},
    onToggleFloatingSound: () -> Unit = {},
    onQuickTasbihPlusOne: () -> Unit = {},
    onSelectHomeMode: (String) -> Unit = {},
    typographyActions: com.example.ui.components.TypographyQuickActions = com.example.ui.components.TypographyQuickActions(
        onOpenPopup = { onNavigateRoute("quick_typography") }
    ),
    nearestMosqueSyncState: com.example.data.remote.NearestMosqueSyncState = com.example.data.remote.NearestMosqueSyncState.Idle,
    onSyncNearestMosque: () -> Unit = {},
    encyclopediaReadProphetIds: Set<String> = emptySet(),
    onMarkStoryRead: (String) -> Unit = {},
) {
    if (settings.homeMode != "student") {
        NormalHomeView(
            settings = settings,
            prayerTimes = prayerTimes,
            onSelectHomeMode = onSelectHomeMode,
            onOpenQuranReader = onOpenQuranReader,
            onNavigateRoute = onNavigateRoute,
            onQuickIstighfarPlusOne = onQuickTasbihPlusOne,
            typographyActions = typographyActions,
            nearestMosqueSyncState = nearestMosqueSyncState,
            onSyncNearestMosque = onSyncNearestMosque,
            encyclopediaReadProphetIds = encyclopediaReadProphetIds,
            onMarkStoryRead = onMarkStoryRead,
        )
        return
    }
    val s = LocalStrings.current
    var showSearchSheet by remember { mutableStateOf(false) }
    var showCustomizeSheet by remember { mutableStateOf(false) }
    var showInlineTypography by remember { mutableStateOf(false) }
    val nowMs = com.example.ui.components.rememberLifecycleTimeMillis(30_000L)

    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val fmt: (String) -> String = { raw -> com.example.i18n.convertDigits(raw, arabicDigits) }
    val activeLoc = remember(
        settings.useCustomLocation, settings.selectedCityId,
        settings.customCountryCode, settings.customCityName, settings.customCityNameAr, settings.customTimeZoneId,
        settings.autoSyncNearestMosque, settings.nearestMosqueActive, settings.nearestMosqueLat,
        settings.nearestMosqueLng, settings.nearestMosqueName, settings.nearestMosqueNameAr,
        settings.nearestMosqueDistanceMeters,
    ) { com.example.data.catalog.WorldRegionsCatalog.resolveActiveLocation(settings) }
    val city = remember(activeLoc) {
        com.example.data.catalog.CityPreset(
            id = settings.selectedCityId,
            nameAr = activeLoc.cityNameAr,
            nameLatin = activeLoc.cityNameLatin,
            country = activeLoc.countryNameLatin,
            latitude = activeLoc.latitude,
            longitude = activeLoc.longitude,
            timeZoneId = activeLoc.timeZoneId,
            defaultMethodId = settings.calculationMethodId,
        )
    }
    val method = PrayerMethod.fromId(settings.calculationMethodId)
    val hijri = remember(nowMs, settings.hijriOffsetDays, activeLoc.timeZoneId) {
        val c = Calendar.getInstance(java.util.TimeZone.getTimeZone(activeLoc.timeZoneId)).apply { add(Calendar.DAY_OF_MONTH, settings.hijriOffsetDays) }
        PrayerTimeCalculator.gregorianToHijri(c)
    }
    val (nextPrayerName, nextPrayerMs) = prayerTimes.nextPrayer(nowMs)
    val diffMinutes = ((nextPrayerMs - nowMs).coerceAtLeast(0L) / 60_000L)
    val hrs = diffMinutes / 60
    val minsRem = diffMinutes % 60
    val countdownText = fmt(
        when (lang) {
            AppLanguage.AR -> "$hrs س %02d د".format(minsRem)
            else -> "${hrs}h %02dm".format(minsRem)
        }
    )

    val dayOfYear = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val hadithOfDay = IslamicCatalog.hadiths[dayOfYear % IslamicCatalog.hadiths.size]
    val wordOfDay = AsbabAlNuzulCatalog.verifiedLexicon[dayOfYear % AsbabAlNuzulCatalog.verifiedLexicon.size]
    val duaOfMoment = com.example.data.catalog.IslamicCatalogExtras.allAdhkar
        .filter { it.category == "dua" || it.category == "morning" }
        .let { list -> list[dayOfYear % list.size] }
    val lastSurah = QuranCatalog.surahByNumber(settings.lastSurah) ?: QuranCatalog.allSurahs.first()
    val reciter = IslamicCatalog.reciters.find { it.id == settings.activeReciterId } ?: IslamicCatalog.reciters.first()
    val activeDl = downloads.filter { it.status == "DOWNLOADING" || it.status == "QUEUED" }
    val cardOrder = remember(settings.homeCardOrderCsv) {
        com.example.domain.HomeDashboardModel.resolveOrder(settings.homeCardOrderCsv)
    }
    val dueHifzReviews = remember(settings.hifzReviewJson, nowMs) {
        com.example.domain.QuranReviewScheduler.dueEntries(
            com.example.domain.QuranReviewScheduler.decode(settings.hifzReviewJson),
            nowMs
        ).size
    }

    val activeRiwaya = remember(settings.activeRiwayaId) { RiwayaCatalog.byId(settings.activeRiwayaId) }

    var expandAllModules by remember { mutableStateOf(false) }
    var showHadithSheet by remember { mutableStateOf(false) }
    val goldAccent = Color(0xFFD4AF37)

    val quickTools = remember(lang, s) {
        listOf(
            QuickToolItem("dashboard", pickLang(lang, "التقدّم", "Graphiques", "Charts", "Gráficos"), Icons.Outlined.BarChart),
            QuickToolItem("ramadan", pickLang(lang, "رمضان", "Ramadan", "Ramadan", "Ramadán"), Icons.Outlined.NightsStay),
            QuickToolItem("hajj_umrah", pickLang(lang, "الحج والعمرة", "Hajj & Omra", "Hajj & Umrah", "Hajj y Umrah"), Icons.Outlined.Mosque),
            QuickToolItem("audio_hub", pickLang(lang, "الصوتيات", "Audio", "Audio", "Audio"), Icons.Outlined.Headphones),
            QuickToolItem("radio", s.radio, Icons.Outlined.Radio),
            QuickToolItem("library", s.navLibrary, Icons.Outlined.LocalLibrary),
            QuickToolItem("podcasts", pickLang(lang, "البودكاست", "Podcasts", "Podcasts", "Pódcasts"), Icons.Outlined.Podcasts),
            QuickToolItem("downloads", s.downloads, Icons.Outlined.CloudDownload),
            QuickToolItem("calendar", s.hijriCalendar, Icons.Outlined.CalendarMonth),
            QuickToolItem("learning", pickLang(lang, "التعلّم", "Apprendre", "Learn", "Aprender"), Icons.Outlined.School),
            QuickToolItem("qibla", s.qibla, Icons.Outlined.Explore),
            QuickToolItem("tasbih", s.tasbih, Icons.Outlined.TouchApp),
            QuickToolItem("adhkar", pickLang(lang, "الأذكار", "Adhkar", "Adhkar", "Adhkar"), Icons.Outlined.VolunteerActivism),
            QuickToolItem("tajwid", s.tajwid, Icons.Outlined.Palette),
            QuickToolItem("memorization", s.memorization, Icons.Outlined.RecordVoiceOver),
            QuickToolItem("encyclopedia", pickLang(lang, "الموسوعة", "Encyclopédie", "Encyclopedia", "Enciclopedia"), Icons.Outlined.GraphicEq),
            QuickToolItem("asma", s.asmaUlHusna, Icons.Outlined.StarOutline),
            QuickToolItem("zakat", s.zakat, Icons.Outlined.Calculate),
            QuickToolItem("mosques", s.mosques, Icons.Outlined.Mosque),
            QuickToolItem("prayer", s.prayerTimes, Icons.Outlined.VolunteerActivism),
            QuickToolItem("widgets", pickLang(lang, "الودجات", "Widgets", "Widgets", "Widgets"), Icons.Outlined.Widgets),
            QuickToolItem("faqih", pickLang(lang, "الفقيه", "Al-Faqih", "Al-Faqih", "Al-Faqih"), Icons.Outlined.AutoAwesome),
            QuickToolItem("settings", s.settings, Icons.Filled.Settings),
        )
    }

    val dailyVerses = remember {
        listOf(
            Triple(2, 286, "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا"),
            Triple(13, 28, "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ"),
            Triple(94, 5, "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ﴿٥﴾ إِنَّ مَعَ الْعُسْرِ يُسْرًا"),
            Triple(3, 8, "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً"),
            Triple(2, 152, "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ"),
            Triple(39, 53, "لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا"),
            Triple(65, 3, "وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ"),
        )
    }
    val verseOfDay = dailyVerses[dayOfYear % dailyVerses.size]

    val isDarkBg = com.example.ui.theme.LocalReadingVisuals.current.isDark
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Image(
            painter = painterResource(
                id = if (isDarkBg) R.drawable.img_bg_dark_motif else R.drawable.img_bg_geometric_lattice
            ),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (isDarkBg) 0.45f else 0.06f)
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        // Top header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.greeting,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = s.appName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                IconButton(
                    onClick = onToggleFloatingSound,
                    modifier = Modifier.testTag("home_beep_toggle_btn")
                ) {
                    Icon(
                        imageVector = if (settings.floatingNotifSoundEnabled && !settings.muteAllNotifications) {
                            Icons.AutoMirrored.Outlined.VolumeUp
                        } else {
                            Icons.AutoMirrored.Outlined.VolumeOff
                        },
                        contentDescription = pickLang(lang, "صوت التنبيهات الهادئ", "Bip des notifications", "Notification beep", "Sonido de avisos"),
                        tint = if (settings.floatingNotifSoundEnabled && !settings.muteAllNotifications) goldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = { showInlineTypography = !showInlineTypography },
                    modifier = Modifier.testTag("home_typography_btn")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FormatSize,
                        contentDescription = pickLang(lang, "التحكم في الخط", "Contrôle de l'écriture", "Font controls", "Control de escritura"),
                        tint = if (showInlineTypography) goldAccent else MaterialTheme.colorScheme.onBackground
                    )
                }
                IconButton(
                    onClick = { onNavigateRoute("quick_themes") },
                    modifier = Modifier.testTag("home_quick_theme_btn")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = pickLang(lang, "تغيير الثيم", "Thèmes", "Themes", "Temas"),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                IconButton(
                    onClick = { showCustomizeSheet = true },
                    modifier = Modifier.testTag("home_customize_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = pickLang(lang, "تخصيص الصفحة الرئيسية", "Personnaliser Ma journée", "Customize Home", "Personalizar Inicio"),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                IconButton(
                    onClick = { onNavigateRoute("downloads") },
                    modifier = Modifier.testTag("home_downloads_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudDownload,
                        contentDescription = s.downloads,
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                IconButton(
                    onClick = { onNavigateRoute("settings") },
                    modifier = Modifier.testTag("home_settings_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = s.settings,
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            AnimatedVisibility(
                visible = showInlineTypography,
                enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(140)),
            ) {
                Column {
                    com.example.ui.components.InlineTypographyBar(
                        settings = settings,
                        actions = typographyActions,
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }
            HomeModeSegmentedBar(
                activeMode = settings.homeMode,
                lang = lang,
                onSelectMode = onSelectHomeMode,
            )
        }

        // Universal Search trigger bar + 1-tap Smart Intelligent Pop-up button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clickable { showSearchSheet = true }
                        .testTag("home_universal_search_bar"),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = pickLang(
                                lang,
                                "ابحث في القرآن، الحديث، الكتب، الإذاعات…",
                                "Rechercher : Coran, Hadith, livres, radios…",
                                "Search: Quran, Hadith, books, radios…",
                                "Buscar: Corán, Hadiz, libros, radios…"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable { onNavigateRoute("smart_popup") }
                        .testTag("home_smart_popup_btn"),
                    shape = RoundedCornerShape(8.dp),
                    color = goldAccent.copy(alpha = 0.16f),
                    border = BorderStroke(1.1.dp, goldAccent.copy(alpha = 0.72f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = pickLang(lang, "النافذة الذكية", "Pop-up Intelligent", "Smart Hub", "Ventana Inteligente"),
                            tint = goldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = pickLang(lang, "الذكي", "Smart", "Smart", "Smart"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Hero Banner: Next Prayer & Hijri Date — High-Contrast Photo Scrim + LARGE Readable Digits
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateRoute("prayer") }
                    .testTag("home_prayer_hero"),
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF0A0F0D),
                border = BorderStroke(1.2.dp, goldAccent.copy(alpha = 0.65f)),
                shadowElevation = 6.dp
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(214.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_mosque_dawn),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        alpha = 0.72f
                    )
                    // Strong multi-stop dark scrim for crisp, professional legibility on any theme
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xD9070B09),
                                        Color(0xB309110E),
                                        Color(0xEC060A08),
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = hijri.format(settings.language.code, arabicDigits),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF3CF6B)
                                )
                                Text(
                                    text = "${activeLoc.locationWithMosqueLabel(settings.language, arabicDigits)} · ${method.label(settings.language.code)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.94f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.clickable { onSyncNearestMosque() }
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color.Black.copy(alpha = 0.48f),
                                border = BorderStroke(0.9.dp, goldAccent.copy(alpha = 0.75f))
                            ) {
                                Text(
                                    text = activeRiwaya.name(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF3CF6B),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column {
                                    Text(
                                        text = s.nextPrayer,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White.copy(alpha = 0.90f)
                                    )
                                    Text(
                                        text = prayerDisplayName(nextPrayerName, s),
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFF3CF6B)
                                    )
                                }
                                Text(
                                    text = fmt(prayerTimes.formatTimeLocalized(nextPrayerMs, settings.use24HourFormat, lang.code)),
                                    fontSize = 38.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color.Black.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.85f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = s.remaining,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White.copy(alpha = 0.92f)
                                    )
                                    Text(
                                        text = countdownText,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFF6D77B)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Contextual Sunnah Moment (Morning Adhkar / Evening Adhkar / Friday Al-Kahf / Night Witr)
        item(key = "home_sunnah_moment") {
            val activeSunnahMoment = remember(prayerTimes, nowMs / 60_000L, activeLoc.timeZoneId) {
                com.example.domain.SunnahMomentProvider.currentMoment(
                    prayerTimes = prayerTimes,
                    nowMs = nowMs,
                    timeZoneId = activeLoc.timeZoneId,
                )
            }
            com.example.ui.components.SunnahMomentCard(
                moment = activeSunnahMoment,
                lang = lang,
                onOpenQuran = onOpenQuranReader,
                onNavigateRoute = onNavigateRoute,
            )
        }

        // Ramadan & Hajj/Omra Seasonal Hub Cards
        item(key = "home_seasonal_modules") {
            com.example.ui.components.SeasonalModulesRow(
                prayerTimes = prayerTimes,
                timeZoneId = activeLoc.timeZoneId,
                hijriOffsetDays = settings.hijriOffsetDays,
                nowMs = nowMs,
                lang = lang,
                useArabicIndic = settings.useArabicIndicNumerals,
                onOpenRamadan = { onNavigateRoute("ramadan") },
                onOpenHajjUmrah = { onNavigateRoute("hajj_umrah") },
                homeMode = settings.homeMode,
            )
        }

        // Transversal Spécial Ramadan banner (when Ramadan is active or within ~3-4 months)
        item(key = "home_special_ramadan") {
            val ramadanMoment = remember(prayerTimes, nowMs / 60_000L, activeLoc.timeZoneId, settings.hijriOffsetDays) {
                com.example.domain.RamadanCalculator.computeMoment(
                    prayerTimes = prayerTimes,
                    nowMs = nowMs,
                    timeZoneId = activeLoc.timeZoneId,
                    hijriOffsetDays = settings.hijriOffsetDays,
                )
            }
            if (com.example.domain.RamadanCalculator.isRamadanSpecialSeason(ramadanMoment)) {
                com.example.ui.components.SpecialRamadanBanner(
                    ramadanMoment = ramadanMoment,
                    lang = lang,
                    useArabicIndic = settings.useArabicIndicNumerals,
                    onOpenRamadan = { onNavigateRoute("ramadan") },
                    onOpenRamadanGuide = { onNavigateRoute("ramadan_guide") },
                    onOpenLearning = { onNavigateRoute("learning") },
                )
            }
        }

        // Front & Center Dual Priority Access: QURAN & HADITH (Bukhari, Muslim, Muwatta, Nawawi...)
        item(key = "home_quran_hadith_front") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateRoute("quran") }
                        .testTag("home_primary_quran_btn"),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary,
                    border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.55f)),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = Color(0xFFF6D77B),
                            modifier = Modifier.size(26.dp)
                        )
                        Column {
                            Text(
                                text = pickLang(lang, "القرآن الكريم", "Coran", "Quran", "Corán"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = pickLang(lang, "قراءة وورش وحفص", "Lire · Editions", "Read · Scripts", "Leer · Ediciones"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.90f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showHadithSheet = true }
                        .testTag("home_primary_hadith_btn"),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.2.dp, goldAccent.copy(alpha = 0.72f)),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = goldAccent,
                            modifier = Modifier.size(26.dp)
                        )
                        Column {
                            Text(
                                text = pickLang(lang, "الحديث النبوي", "Hadith", "Hadith", "Hadiz"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = pickLang(lang, "البخاري · مسلم · موطأ", "Bukhari · Muslim…", "Bukhari · Muslim…", "Bujari · Muslim…"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 4 Primary Separated Modules Strip: Library (Offline Hub), Audio Pop-up, Mushaf Scripts, Downloads
        item(key = "home_main_modules") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val mainModules = listOf(
                    Triple("library", pickLang(lang, "المكتبة", "Bibliothèque", "Library", "Biblioteca"), Icons.Outlined.LocalLibrary),
                    Triple("radio_popup", pickLang(lang, "راديو عائم", "Radio Pop-up", "Radio Pop-up", "Radio flot."), Icons.Outlined.Radio),
                    Triple("quran_scripts", pickLang(lang, "المصاحف", "Éditions", "Scripts", "Ediciones"), Icons.Outlined.Palette),
                    Triple("downloads", pickLang(lang, "التنزيلات", "Hors ligne", "Offline", "Descargas"), Icons.Outlined.CloudDownload),
                )
                mainModules.forEach { (route, label, icon) ->
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateRoute(route) }
                            .testTag("home_module_$route"),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(21.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Active Downloads Alert (only shown when active)
        if (activeDl.isNotEmpty()) {
            item(key = "active_downloads_alert") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateRoute("downloads") },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudDownload,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = fmt("${s.activeDownloads} (${activeDl.size})"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            LinearProgressIndicator(
                                progress = { (activeDl.first().progress / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                            )
                        }
                    }
                }
            }
        }

        // Dynamic ordered dashboard cards (controlled by CustomizeHomeSheet presets & ▲/▼ order)
        cardOrder.forEach { cardKey ->
            when (cardKey) {
                "prayers" -> if (settings.homeShowPrayers) item(key = "card_prayers") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            prayerTimes.listOfFive().forEach { (pName, ms) ->
                                val isNext = pName == nextPrayerName
                                val isDone = pName.name in settings.dailyPrayersChecked
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onTogglePrayerChecked(pName.name) }
                                        .testTag("home_prayer_check_${pName.name.lowercase()}"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = when {
                                        isDone -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f)
                                        isNext -> MaterialTheme.colorScheme.primaryContainer
                                        else -> MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    border = if (isNext || isDone) BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                    else BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = (if (isDone) "✓ " else "") + prayerDisplayName(pName, s),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isNext || isDone) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = if (isNext || isDone) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = fmt(prayerTimes.formatTimeLocalized(ms, settings.use24HourFormat, lang.code)),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            text = fmt(
                                pickLang(
                                    lang,
                                    "اضغط على الصلاة لتسجيل إتمامها (${settings.dailyPrayersChecked.size}/5)",
                                    "Touchez une prière pour cocher votre suivi du jour (${settings.dailyPrayersChecked.size}/5)",
                                    "Tap a prayer to check off today's tracking (${settings.dailyPrayersChecked.size}/5)",
                                    "Toca una oración para marcar tu seguimiento de hoy (${settings.dailyPrayersChecked.size}/5)"
                                )
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                "hifz" -> if (settings.homeShowHifz) item(key = "card_hifz") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateRoute("memorization") }
                            .testTag("home_hifz_card"),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    pickLang(lang, "الحفظ والمراجعة", "Hifz & Révision", "Hifz & Review", "Memorización y Repaso"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    fmt(
                                        pickLang(
                                            lang,
                                            "$memorizedAyahsCount آية مسجّلة · $dueHifzReviews للمراجعة اليوم",
                                            "$memorizedAyahsCount verset(s) suivis · $dueHifzReviews révision(s) due(s)",
                                            "$memorizedAyahsCount verse(s) tracked · $dueHifzReviews due today",
                                            "$memorizedAyahsCount aleyas seguidas · $dueHifzReviews por repasar hoy"
                                        )
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                "faqih" -> if (settings.homeShowFaqih) item(key = "card_faqih") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateRoute("faqih") }
                            .testTag("home_faqih_card"),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    pickLang(lang, "الفقيه — اسأل بصوتك أو كتابةً", "الفقيه — Al-Faqih", "الفقيه — Al-Faqih", "الفقيه — Al-Faqih"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    pickLang(
                                        lang,
                                        "بحث موثّق في القرآن والحديث والكتب (ليس مفتيًا)",
                                        "Assistant documentaire vocal & texte (hors fatwa officielle)",
                                        "Source-grounded voice & text assistant (non-mufti)",
                                        "Asistente documental por voz y texto (no emite fatwas)"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                "events" -> if (settings.homeShowEvents) item(key = "card_events") {
                    val calNow = remember { Calendar.getInstance() }
                    val isFri = calNow.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
                    val isWhite = hijri.day in 13..15
                    val isMonThu = calNow.get(Calendar.DAY_OF_WEEK) == Calendar.MONDAY || calNow.get(Calendar.DAY_OF_WEEK) == Calendar.THURSDAY
                    val eventBanner = fmt(
                        when {
                            isFri -> pickLang(lang, "الجمعة المباركة — يُستحب قراءة سورة الكهف", "Vendredi — Lecture recommandée : Sourate Al-Kahf (18)", "Friday — Recommended: Surah Al-Kahf (18)", "Viernes — Lectura recomendada: Sura Al-Kahf (18)")
                            isWhite -> pickLang(lang, "الأيام البيض (${hijri.day}) — صيام مستحب", "Jour blanc (${hijri.day}e) — Jeûne recommandé", "White Day (${hijri.day}th) — Recommended fast", "Día blanco (${hijri.day}) — Ayuno recomendado")
                            isMonThu -> pickLang(lang, "الإثنين / الخميس — صيام نافلة مستحب", "Lundi / Jeudi — Jeûne surérogatoire recommandé", "Monday / Thursday — Sunnah fast", "Lunes / Jueves — Ayuno voluntario recomendado")
                            else -> pickLang(lang, "التقويم الهجري والمناسبات الإسلامية", "Calendrier hégirien & prochains événements", "Hijri calendar & upcoming events", "Calendario islámico y próximos eventos")
                        }
                    )
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateRoute(if (isFri) "quran" else "calendar") }
                            .testTag("home_events_card"),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(hijri.format(settings.language.code, arabicDigits), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                                Text(eventBanner, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }

                "continue" -> if (settings.homeShowContinue) item(key = "card_continue") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenQuranReader(settings.lastSurah, settings.lastAyah) }
                    .testTag("home_continue_reading_card"),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_quran_mushaf_banner),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(10.dp)),
                        alpha = 0.24f
                    )
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Bookmark,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = s.continueReading,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            ProvenancePill(
                                text = fmt("${activeRiwaya.name(lang).substringBefore(" '")} · ${if (isQuranCorpusReady) "114/114" else "${s.pageLabel} ${settings.lastPage}"}")
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                val surahTitle = if (lang == AppLanguage.AR) "${lastSurah.number}. ${lastSurah.nameArabic}" else "${lastSurah.number}. ${lastSurah.nameLatin}"
                                val surahSub = if (lang == AppLanguage.AR) {
                                    "${s.versesCount}: ${settings.lastAyah}/${lastSurah.ayahCount}"
                                } else {
                                    "${lastSurah.nameArabic} · ${s.versesCount} ${settings.lastAyah}/${lastSurah.ayahCount}"
                                }
                                Text(
                                    text = fmt(surahTitle),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = fmt(surahSub),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { onOpenQuranReader(settings.lastSurah, settings.lastAyah) },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("open_quran_cta")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(s.openQuran)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        val goalPct = (settings.pagesReadToday.toFloat() / settings.dailyGoalPages.coerceAtLeast(1)).coerceIn(0f, 1f)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = s.readingProgress,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = fmt("${settings.pagesReadToday} / ${settings.dailyGoalPages} ${s.pageLabel}"),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(5.dp))
                        LinearProgressIndicator(
                            progress = { goalPct },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }

        // Resume Last Podcast / Islamic Story (if available)
                "podcast" -> if (settings.homeShowPodcast && lastPlayedPodcast != null) {
            item(key = "card_podcast") {
                val mins = (lastPlayedPodcast.lastPositionMs / 60_000L)
                val secs = (lastPlayedPodcast.lastPositionMs / 1_000L) % 60L
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateRoute("podcasts") }
                        .testTag("home_resume_podcast_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Radio, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                pickLang(settings.language, "متابعة الاستماع", "Reprendre l'écoute", "Resume listening", "Continuar escuchando"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(lastPlayedPodcast.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            val modeLabel = if (lastPlayedPodcast.isDownloaded) {
                                pickLang(settings.language, "دون اتصال", "Hors ligne", "Offline", "Sin conexión")
                            } else {
                                pickLang(settings.language, "متصل", "En ligne", "Online", "En línea")
                            }
                            Text(
                                fmt(
                                    pickLang(
                                        settings.language,
                                        "الموضع: %d:%02d · $modeLabel",
                                        "Position : %d:%02d · $modeLabel",
                                        "Position: %d:%02d · $modeLabel",
                                        "Posición: %d:%02d · $modeLabel"
                                    ).format(mins, secs)
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Selected Reciter Card
                "reciter" -> if (settings.homeShowReciter) item(key = "card_reciter") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenAudioPlayer)
                    .testTag("home_reciter_card"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.selectedReciter,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = reciter.name(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = reciter.styleLabel(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(48.dp)
                            .clickable(onClick = onPlayLastSurah)
                            .testTag("home_play_reciter_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = s.play,
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }

        // Expandable Sober Monochrome Grid covering ALL 20 app modules
                "tools" -> if (settings.homeShowTools) item(key = "card_tools") {
            val visibleTools = if (expandAllModules) quickTools else quickTools.take(8)
            SectionTitleRow(
                title = pickLang(lang, "أبواب التطبيق", "Tous les modules", "All Modules", "Todos los módulos"),
                actionLabel = if (expandAllModules) {
                    pickLang(lang, "عرض أقل", "Réduire", "Show less", "Ver menos")
                } else {
                    pickLang(lang, "عرض الكل (${fmt(quickTools.size.toString())})", "Tout (${quickTools.size})", "All (${quickTools.size})", "Todo (${quickTools.size})")
                },
                onAction = { expandAllModules = !expandAllModules }
            )
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                visibleTools.chunked(4).forEach { rowTools ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowTools.forEach { tool ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onNavigateRoute(tool.id) }
                                    .testTag("quick_tool_${tool.id}"),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(goldAccent.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = tool.icon,
                                            contentDescription = tool.label,
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    Text(
                                        text = tool.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        repeat(4 - rowTools.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            // Quick Interactive Tasbih Strip + Daily Companion Pulse side-by-side
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onQuickTasbihPlusOne() }
                        .testTag("home_quick_tasbih_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.7.dp, goldAccent.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Outlined.TouchApp, contentDescription = null, tint = goldAccent, modifier = Modifier.size(18.dp))
                            Text(
                                pickLang(lang, "تسبيح سريع", "Tasbih rapide", "Quick Tasbih", "Tasbih rápido"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = goldAccent,
                                maxLines = 1
                            )
                        }
                        val target = settings.tasbihTarget.coerceAtLeast(1)
                        val cycleCount = settings.tasbihCount % target
                        Text(
                            text = fmt("$cycleCount / $target"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        LinearProgressIndicator(
                            progress = { (cycleCount.toFloat() / target.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp)),
                            color = goldAccent,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateRoute("adhkar") }
                        .testTag("home_companion_pulse_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Outlined.VolunteerActivism, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text(
                                pickLang(lang, "رفيق السنن", "Compagnon", "Sunnah Pulse", "Compañero"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1
                            )
                        }
                        val pDone = settings.dailyPrayersChecked.size
                        val tDone = settings.dailyTasksChecked.size
                        Text(
                            text = fmt(pickLang(lang, "الصلوات $pDone/5 · مهام $tDone", "Prières $pDone/5 · $tDone tâches", "Prayers $pDone/5 · $tDone done", "Oraciones $pDone/5 · $tDone")),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        LinearProgressIndicator(
                            progress = { (pDone / 5f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            // Verse of Reflection Card (authentic Quranic ayah, pure AR default, direct Mushaf & Al-Faqih actions)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenQuranReader(verseOfDay.first, verseOfDay.second) }
                    .testTag("home_verse_of_reflection_card"),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.9.dp, goldAccent.copy(alpha = 0.52f))
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = pickLang(lang, "آية للتأمل", "Verset du jour", "Verse of Reflection", "Aleya del día"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = goldAccent
                        )
                        val vSurah = QuranCatalog.surahByNumber(verseOfDay.first)
                        val vRef = if (lang == AppLanguage.AR) "${vSurah?.nameArabic ?: ""} · ${verseOfDay.first}:${verseOfDay.second}"
                        else "${vSurah?.nameLatin ?: ""} ${verseOfDay.first}:${verseOfDay.second}"
                        ProvenancePill(text = fmt(vRef))
                    }
                    ArabicQuranText(
                        text = verseOfDay.third,
                        fontSizeOverrideSp = 22f,
                        fontFamilyOverride = com.example.ui.theme.AmiriQuranFamily,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        // Discover Today: Verified Arabic Quranic Word of the Day
                "discovery" -> if (settings.homeShowDiscovery) item(key = "card_discovery") {
            val exSurah = wordOfDay.exampleRef.substringBefore(':').toIntOrNull() ?: 1
            val exAyah = wordOfDay.exampleRef.substringAfter(':').toIntOrNull() ?: 1
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenQuranReader(exSurah, exAyah) }
                    .testTag("home_word_of_day_card"),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = pickLang(lang, "كلمة اليوم من القرآن", "Découvrir aujourd'hui", "Word of the Day", "Palabra del día"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        ProvenancePill(text = pickLang(lang, "الجذر: ${wordOfDay.root}", "Racine : ${wordOfDay.root}", "Root: ${wordOfDay.root}", "Raíz: ${wordOfDay.root}"))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(wordOfDay.arabicWord, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        if (lang != AppLanguage.AR) {
                            Text(
                                "${wordOfDay.transliteration} — ${if (lang == AppLanguage.FR) wordOfDay.meaningFr else wordOfDay.meaningEn}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (lang != AppLanguage.AR) {
                        Text(wordOfDay.contextNoteFr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        fmt(
                            pickLang(
                                lang,
                                "مثال من القرآن: ${wordOfDay.exampleRef} (اضغط للقراءة)",
                                "Exemple vérifié : Coran ${wordOfDay.exampleRef} (toucher pour lire)",
                                "Verified example: Quran ${wordOfDay.exampleRef} (tap to read)",
                                "Ejemplo verificado: Corán ${wordOfDay.exampleRef} (toca para leer)"
                            )
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        // Hadith of the day (styled after Salaat First dark & antique-gold Hadith card)
                "hadith" -> if (settings.homeShowHadith) item(key = "card_hadith") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.9.dp, goldAccent.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s.hadithOfDay,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = goldAccent
                        )
                        ProvenancePill(text = hadithOfDay.gradingLabel(lang))
                    }
                    ArabicQuranText(
                        text = "«${hadithOfDay.arabic}»",
                        fontSizeOverrideSp = 21f,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    if (lang != AppLanguage.AR) {
                        Text(
                            text = if (lang == AppLanguage.FR) hadithOfDay.fr else hadithOfDay.en,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "${hadithOfDay.collectionLabel(lang)} · ${hadithOfDay.referenceLabel(lang, arabicDigits)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = goldAccent,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }

        // Dua of the moment
                "dua" -> if (settings.homeShowDua) item(key = "card_dua") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.52f),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.36f))
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = s.duaOfMoment,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    ArabicQuranText(
                        text = duaOfMoment.arabic,
                        fontSizeOverrideSp = 20f
                    )
                    if (lang != AppLanguage.AR) {
                        Text(
                            text = if (lang == AppLanguage.FR) duaOfMoment.fr else duaOfMoment.en,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = duaOfMoment.sourceLabel(lang, arabicDigits),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
            }
        }
    }
    }

    if (showSearchSheet) {
        HomeUniversalSearchSheet(
            langCode = settings.language.code,
            useArabicIndic = settings.useArabicIndicNumerals,
            recentSearches = recentSearches,
            onRecordSearch = onRecordRecentSearch,
            onDeleteRecent = onDeleteRecentSearch,
            onClearRecent = onClearRecentSearches,
            onOpenQuranSurah = onOpenQuranReader,
            onNavigateRoute = onNavigateRoute,
            onAskAi = onAskAi,
            onDismiss = { showSearchSheet = false }
        )
    }

    if (showCustomizeSheet) {
        CustomizeHomeSheet(
            settings = settings,
            onSelectPreset = onSelectHomePreset,
            onMoveCard = onMoveHomeCard,
            onToggleCard = onToggleHomeCard,
            onResetDefaults = onResetHomeLayout,
            onDismiss = { showCustomizeSheet = false }
        )
    }

    if (showHadithSheet) {
        HadithCollectionsSheet(
            lang = lang,
            useArabicIndic = arabicDigits,
            onSelectCollection = { _ ->
                showHadithSheet = false
                onNavigateRoute("hadith")
            },
            onDismiss = { showHadithSheet = false }
        )
    }
}

fun prayerDisplayName(name: PrayerName, s: com.example.i18n.AppStrings): String = when (name) {
    PrayerName.FAJR -> s.fajr
    PrayerName.SUNRISE -> s.sunrise
    PrayerName.DHUHR -> s.dhuhr
    PrayerName.ASR -> s.asr
    PrayerName.MAGHRIB -> s.maghrib
    PrayerName.ISHA -> s.isha
}
