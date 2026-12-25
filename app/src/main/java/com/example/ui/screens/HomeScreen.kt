package com.example.ui.screens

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
) {
    val s = LocalStrings.current
    var showSearchSheet by remember { mutableStateOf(false) }
    var showCustomizeSheet by remember { mutableStateOf(false) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            nowMs = System.currentTimeMillis()
        }
    }

    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val fmt: (String) -> String = { raw -> com.example.i18n.convertDigits(raw, arabicDigits) }
    val city = com.example.data.catalog.IslamicCatalogExtras.allCities.find { it.id == settings.selectedCityId }
        ?: com.example.data.catalog.IslamicCatalogExtras.allCities.first()
    val method = PrayerMethod.fromId(settings.calculationMethodId)
    val hijri = remember(nowMs, settings.hijriOffsetDays) {
        val c = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, settings.hijriOffsetDays) }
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

    val quickTools = listOf(
        QuickToolItem("audio_hub", pickLang(lang, "الصوتيات", "Audio", "Audio", "Audio"), Icons.Filled.GraphicEq),
        QuickToolItem("radio", s.radio, Icons.Filled.Radio),
        QuickToolItem("library", s.navLibrary, Icons.AutoMirrored.Filled.MenuBook),
        QuickToolItem("podcasts", pickLang(lang, "البودكاست", "Podcasts", "Podcasts", "Pódcasts"), Icons.Filled.GraphicEq),
        QuickToolItem("downloads", s.downloads, Icons.Filled.CloudDownload),
        QuickToolItem("calendar", s.hijriCalendar, Icons.Filled.CalendarMonth),
        QuickToolItem("learning", pickLang(lang, "التعلّم", "Apprendre", "Learn", "Aprender"), Icons.Filled.School),
        QuickToolItem("qibla", s.qibla, Icons.Filled.Explore),
        QuickToolItem("tasbih", s.tasbih, Icons.Filled.TouchApp),
        QuickToolItem("tafsir", s.tafsir, Icons.AutoMirrored.Filled.MenuBook),
        QuickToolItem("tajwid", s.tajwid, Icons.Filled.Palette),
        QuickToolItem("memorization", s.memorization, Icons.Filled.RecordVoiceOver),
        QuickToolItem("encyclopedia", pickLang(lang, "الموسوعة", "Encyclopédie", "Encyclopedia", "Enciclopedia"), Icons.Filled.Star),
        QuickToolItem("asma", s.asmaUlHusna, Icons.Filled.Star),
        QuickToolItem("zakat", s.zakat, Icons.Filled.Calculate),
        QuickToolItem("mosques", s.mosques, Icons.Filled.Mosque),
        QuickToolItem("prayer", s.prayerTimes, Icons.Filled.VolunteerActivism),
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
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
        }

        // Universal Search trigger pill
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showSearchSheet = true }
                    .testTag("home_universal_search_bar"),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = pickLang(
                            lang,
                            "ابحث في القرآن، الأنبياء، الصحابة، الكتب، الإذاعات…",
                            "Rechercher : Coran, prophètes, livres, radios…",
                            "Search: Quran, prophets, books, radios…",
                            "Buscar: Corán, profetas, libros, radios…"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 4 Primary Separated Modules Strip: Reading, Audio & Radio, Written Library, Downloads
        item(key = "home_main_modules") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val mainModules = listOf(
                    Triple("quran", pickLang(lang, "القراءة", "Lecture", "Reading", "Lectura"), Icons.AutoMirrored.Filled.MenuBook),
                    Triple("audio_hub", pickLang(lang, "الصوتيات", "Audio & Radio", "Audio & Radio", "Audio y Radio"), Icons.Filled.GraphicEq),
                    Triple("library", pickLang(lang, "الكتب", "Livres", "Books", "Libros"), Icons.Filled.Bookmark),
                    Triple("downloads", pickLang(lang, "التنزيلات", "Hors ligne", "Offline", "Descargas"), Icons.Filled.CloudDownload),
                )
                mainModules.forEach { (route, label, icon) ->
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateRoute(route) }
                            .testTag("home_module_$route"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Hero Banner: Next Prayer & Hijri Date
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateRoute("prayer") }
                    .testTag("home_prayer_hero"),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 4.dp
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(178.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_mosque_dawn),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        alpha = 0.85f
                    )
                    val visuals = LocalReadingVisuals.current
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        visuals.heroScrimStart,
                                        visuals.heroScrimMid,
                                        visuals.heroScrimEnd,
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    text = hijri.format(settings.language.code, arabicDigits),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = LocalReadingVisuals.current.mushafBorder
                                )
                                Text(
                                    text = "${city.name(settings.language)} · ${method.label(settings.language.code)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.86f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = s.nextPrayer,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.82f)
                                )
                                Text(
                                    text = "${prayerDisplayName(nextPrayerName, s)} · ${fmt(prayerTimes.formatTime(nextPrayerMs))}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.Black.copy(alpha = 0.28f),
                                border = BorderStroke(1.dp, LocalReadingVisuals.current.mushafBorder.copy(alpha = 0.75f))
                            ) {
                                Text(
                                    text = "${s.remaining}: $countdownText",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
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
                                            text = fmt(prayerTimes.formatTime(ms)),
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
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_quran_mushaf_banner),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(22.dp)),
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

        // Quick Tools Carousel
                "tools" -> if (settings.homeShowTools) item(key = "card_tools") {
            SectionTitleRow(title = s.quickTools)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(quickTools, key = { it.id }) { tool ->
                    Surface(
                        modifier = Modifier
                            .width(92.dp)
                            .clickable { onNavigateRoute(tool.id) }
                            .testTag("quick_tool_${tool.id}"),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 14.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = tool.icon,
                                    contentDescription = tool.label,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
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
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f),
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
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

        // Hadith of the day
                "hadith" -> if (settings.homeShowHadith) item(key = "card_hadith") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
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
                            color = MaterialTheme.colorScheme.primary
                        )
                        ProvenancePill(text = hadithOfDay.gradingLabel(lang))
                    }
                    ArabicQuranText(
                        text = hadithOfDay.arabic,
                        fontSizeOverrideSp = 21f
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
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Dua of the moment
                "dua" -> if (settings.homeShowDua) item(key = "card_dua") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f))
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
}

fun prayerDisplayName(name: PrayerName, s: com.example.i18n.AppStrings): String = when (name) {
    PrayerName.FAJR -> s.fajr
    PrayerName.SUNRISE -> s.sunrise
    PrayerName.DHUHR -> s.dhuhr
    PrayerName.ASR -> s.asr
    PrayerName.MAGHRIB -> s.maghrib
    PrayerName.ISHA -> s.isha
}
