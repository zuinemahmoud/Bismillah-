package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.QuranCatalog
import com.example.data.local.AyahEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.CollectionEntity
import com.example.data.local.SurahEntity
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.i18n.convertDigits
import com.example.i18n.pickLang
import com.example.ui.components.ArabicQuranText
import com.example.ui.components.formatLocalizedDigits
import com.example.ui.theme.AmiriFontFamily
import kotlinx.coroutines.delay

@Composable
fun QuranHubScreen(
    surahs: List<SurahEntity>,
    bookmarks: List<BookmarkEntity>,
    collections: List<CollectionEntity>,
    searchResults: List<AyahEntity>,
    settings: UserSettings,
    onSearch: (String) -> Unit,
    onOpenSurah: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onPlaySurah: (surahNumber: Int) -> Unit,
    onDownloadSurah: (surahNumber: Int) -> Unit,
    onCreateCollection: (title: String, desc: String) -> Unit,
    onDeleteCollection: (Long) -> Unit,
    onRemoveBookmark: (Int, Int) -> Unit,
    onUpdateRepeat: (target: Int, pauseSec: Int) -> Unit = { _, _ -> },
    onSaveHifzReviews: (String) -> Unit = {},
    onUpdateKhatmaConfig: (wirdPages: Int?, remHour: Int?, remMin: Int?) -> Unit = { _, _, _ -> },
    onCompleteWird: () -> Unit = {},
    onResetKhatma: () -> Unit = {},
    onOpenQuranScripts: () -> Unit = {},
    prayerTimes: com.example.domain.DailyPrayerTimes? = null,
    onOpenRamadan: () -> Unit = {},
) {
    val s = LocalStrings.current
    var query by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showNewCollectionDialog by remember { mutableStateOf(false) }
    var showKhatmaSheet by remember { mutableStateOf(false) }

    LaunchedEffect(query) {
        if (query.isNotBlank()) {
            delay(180L)
            onSearch(convertDigits(query.trim(), false))
        }
    }

    val filteredSurahs = remember(surahs, query) {
        if (query.isBlank()) surahs
        else {
            val trimmed = query.trim()
            val normalizedNum = convertDigits(trimmed, false).lowercase()
            surahs.filter {
                it.nameLatin.lowercase().contains(normalizedNum) ||
                    it.nameArabic.contains(trimmed) ||
                    it.meaningFr.lowercase().contains(normalizedNum) ||
                    it.meaningEn.lowercase().contains(normalizedNum) ||
                    it.number.toString() == normalizedNum
            }
        }
    }

    var selectedSpace by remember { mutableIntStateOf(0) } // 0=Reading, 1=Listening, 2=Hifz, 3=Review, 4=Reflection
    val reviewEntries = remember(settings.hifzReviewJson) {
        com.example.domain.QuranReviewScheduler.decode(settings.hifzReviewJson)
    }
    val spaces = remember(settings.language) {
        when (settings.language) {
            AppLanguage.AR -> listOf("القراءة", "الاستماع", "الحفظ", "المراجعة", "التدبر")
            AppLanguage.EN -> listOf("Reading", "Listening", "Hifz", "Review", "Tafsir")
            AppLanguage.FR -> listOf("Lecture", "Écoute", "Hifz", "Révision", "Tadabbur")
            AppLanguage.ES -> listOf("Lectura", "Escucha", "Hifz", "Repaso", "Tadabbur")
        }
    }
    val tabs = listOf(s.tabSurahs, s.tabJuz, s.tabBookmarks, s.tabCollections)

    com.example.ui.components.SoberScreenBackdrop(
        darkImageRes = com.example.R.drawable.img_quran_mushaf_banner,
        darkAlpha = 0.22f,
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = s.quranTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f),
                )
                androidx.compose.material3.OutlinedButton(
                    onClick = onOpenQuranScripts,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("quran_hub_scripts_btn"),
                ) {
                    Text(
                        text = com.example.i18n.pickLang(settings.language, "المصاحف", "Éditions", "Editions", "Ediciones"),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quran_search_input"),
                placeholder = { Text(s.searchQuranHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = s.close)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
            )
        }

        if (query.isBlank()) {
            androidx.compose.foundation.lazy.LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(spaces.size) { idx ->
                    FilterChip(
                        selected = selectedSpace == idx,
                        onClick = { selectedSpace = idx },
                        label = { Text(spaces[idx], maxLines = 1) },
                        modifier = Modifier.testTag("quran_space_$idx")
                    )
                }
            }
            if (selectedSpace == 0) {
                PrimaryTabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.testTag("quran_tab_$idx")
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (query.isNotBlank()) {
                val arabicDigits = settings.useArabicIndicNumerals
                if (filteredSurahs.isNotEmpty()) {
                    item {
                        Text(
                            text = "${s.tabSurahs} (${formatLocalizedDigits(filteredSurahs.size.toString(), arabicDigits)})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(filteredSurahs, key = { "sr_${it.number}" }) { surah ->
                        SurahListRow(
                            surah = surah,
                            lang = settings.language,
                            arabicDigits = arabicDigits,
                            onClick = { onOpenSurah(surah.number, 1) },
                            onPlay = { onPlaySurah(surah.number) },
                            onDownload = { onDownloadSurah(surah.number) }
                        )
                    }
                }
                if (searchResults.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "${s.versesCount} (${formatLocalizedDigits(searchResults.size.toString(), arabicDigits)})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(searchResults, key = { "ay_${it.surahNumber}_${it.ayahNumber}" }) { ayah ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenSurah(ayah.surahNumber, ayah.ayahNumber) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                val meta = QuranCatalog.surahByNumber(ayah.surahNumber)
                                val refDigits = formatLocalizedDigits("${ayah.surahNumber}:${ayah.ayahNumber}", arabicDigits)
                                Text(
                                    text = if (settings.language == AppLanguage.AR) "سورة ${meta?.nameArabic ?: ""} · $refDigits" else "${meta?.nameLatin ?: ""} · $refDigits",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                ArabicQuranText(text = ayah.textUthmani, ayahNumber = ayah.ayahNumber, fontSizeOverrideSp = 22f)
                                if (settings.language != AppLanguage.AR) {
                                    Text(
                                        text = if (settings.language == AppLanguage.EN || settings.language == AppLanguage.ES) ayah.translationEn else ayah.translationFr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
                if (filteredSurahs.isEmpty() && searchResults.isEmpty()) {
                    item {
                        Text(
                            text = pickLang(
                                settings.language,
                                "لا توجد نتائج في السور المحفوظة. حمّل السور كاملة للبحث الشامل في القرآن.",
                                "Aucun résultat dans le cache hors ligne. Téléchargez les sourates complètes pour une recherche intégrale.",
                                "0 results in offline cache. Download full Surahs for complete Arabic/FR/EN search.",
                                "Sin resultados en caché sin conexión. Descarga las suras completas para búsqueda integral."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            } else if (selectedSpace == 1) {
                val arabicDigits = settings.useArabicIndicNumerals
                // Listening space: quick audio playback + reciters + repeat settings
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = pickLang(
                                    settings.language,
                                    "الاستماع والتلاوات",
                                    "Écoute & Récitateurs",
                                    "Audio Listening",
                                    "Escucha y Recitadores"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            val repStr = if (settings.quranRepeatTarget == 0) {
                                pickLang(settings.language, "دون حد", "∞", "∞", "∞")
                            } else {
                                "${formatLocalizedDigits(settings.quranRepeatTarget.toString(), arabicDigits)}×"
                            }
                            val pauseStr = formatLocalizedDigits(settings.quranRepeatPauseSec.toString(), arabicDigits)
                            Text(
                                text = pickLang(
                                    settings.language,
                                    "التكرار: $repStr · الوقفة: $pauseStr ث",
                                    "Répétition : $repStr · Pause : ${pauseStr}s",
                                    "Repeat: $repStr · Pause: ${pauseStr}s",
                                    "Repetición: $repStr · Pausa: ${pauseStr}s"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(onClick = { onPlaySurah(settings.lastSurah) }) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    pickLang(
                                        settings.language,
                                        "تشغيل آخر سورة",
                                        "Lire la dernière sourate",
                                        "Play last Surah",
                                        "Reproducir última sura"
                                    )
                                )
                            }
                        }
                    }
                }
                items(surahs, key = { "listen_${it.number}" }) { surah ->
                    SurahListRow(
                        surah = surah,
                        lang = settings.language,
                        arabicDigits = arabicDigits,
                        onClick = { onPlaySurah(surah.number) },
                        onPlay = { onPlaySurah(surah.number) },
                        onDownload = { onDownloadSurah(surah.number) }
                    )
                }
            } else if (selectedSpace == 2) {
                item {
                    QuranHifzStudioPanel(
                        surahs = surahs,
                        activeSurahNumber = settings.lastSurah,
                        sampleVerseArabic = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ الرَّحْمَٰنِ الرَّحِيمِ",
                        lang = settings.language,
                        arabicDigits = settings.useArabicIndicNumerals,
                        reviewEntries = reviewEntries,
                        repeatTarget = settings.quranRepeatTarget,
                        repeatPauseSec = settings.quranRepeatPauseSec,
                        onPlaySurah = onPlaySurah,
                        onOpenSurah = onOpenSurah,
                        onUpdateRepeat = onUpdateRepeat,
                        onSaveReviewEntries = { list ->
                            onSaveHifzReviews(com.example.domain.QuranReviewScheduler.encode(list))
                        }
                    )
                }
            } else if (selectedSpace == 3) {
                item {
                    QuranReviewDashboardPanel(
                        reviewEntries = reviewEntries,
                        pagesReadToday = settings.pagesReadToday,
                        totalPagesRead = settings.totalPagesRead,
                        lang = settings.language,
                        arabicDigits = settings.useArabicIndicNumerals,
                        onOpenSurah = onOpenSurah,
                        onGradeEntry = { entry, quality ->
                            val updated = com.example.domain.QuranReviewScheduler.scheduleNext(entry, quality)
                            val nextList = reviewEntries.filterNot { it.key == entry.key } + updated
                            onSaveHifzReviews(com.example.domain.QuranReviewScheduler.encode(nextList))
                        }
                    )
                }
            } else if (selectedSpace == 4) {
                item {
                    QuranReflectionAndTajwidPanel(
                        lang = settings.language,
                        activeRiwayaId = settings.activeRiwayaId
                    )
                }
            } else {
                val arabicDigits = settings.useArabicIndicNumerals
                when (selectedTab) {
                    0 -> {
                        item(key = "quran_special_ramadan_card") {
                            val activeLoc = remember(settings.selectedCityId, settings.useCustomLocation, settings.customTimeZoneId) {
                                com.example.data.catalog.WorldRegionsCatalog.resolveActiveLocation(settings)
                            }
                            val nowMs = remember { System.currentTimeMillis() }
                            val times = prayerTimes ?: com.example.domain.DailyPrayerTimes(
                                imsakMillis = nowMs,
                                fajrMillis = nowMs,
                                sunriseMillis = nowMs,
                                dhuhrMillis = nowMs,
                                asrMillis = nowMs,
                                maghribMillis = nowMs,
                                ishaMillis = nowMs,
                                iftarMillis = nowMs,
                                timeZoneId = activeLoc.timeZoneId,
                                method = com.example.domain.PrayerMethod.MWL,
                            )
                            val ramadanMoment = remember(times, settings.hijriOffsetDays, activeLoc.timeZoneId) {
                                com.example.domain.RamadanCalculator.computeMoment(
                                    prayerTimes = times,
                                    nowMs = nowMs,
                                    timeZoneId = activeLoc.timeZoneId,
                                    hijriOffsetDays = settings.hijriOffsetDays,
                                )
                            }
                            if (com.example.domain.RamadanCalculator.isRamadanSpecialSeason(ramadanMoment)) {
                                com.example.ui.components.SpecialRamadanBanner(
                                    ramadanMoment = ramadanMoment,
                                    lang = settings.language,
                                    useArabicIndic = arabicDigits,
                                    onOpenRamadan = onOpenRamadan,
                                )
                            }
                        }
                        item(key = "khatma_wird_card") {
                            ElMohafezKhatmaTrackerCard(
                                settings = settings,
                                onReadWird = { startSurahNum -> onOpenSurah(startSurahNum, 1) },
                                onCompleteWird = onCompleteWird,
                                onOpenManageSheet = { showKhatmaSheet = true }
                            )
                        }
                        items(surahs, key = { it.number }) { surah ->
                            SurahListRow(
                                surah = surah,
                                lang = settings.language,
                                arabicDigits = arabicDigits,
                                onClick = { onOpenSurah(surah.number, 1) },
                                onPlay = { onPlaySurah(surah.number) },
                                onDownload = { onDownloadSurah(surah.number) }
                            )
                        }
                    }
                    1 -> {
                        val juzItems = (1..30).toList()
                        items(juzItems, key = { "juz_$it" }) { juz ->
                            val firstSurah = surahs.firstOrNull { it.startJuz >= juz }
                                ?: surahs.lastOrNull()
                            val jNum = formatLocalizedDigits(juz.toString(), arabicDigits)
                            val h1Num = formatLocalizedDigits((juz * 2 - 1).toString(), arabicDigits)
                            val h2Num = formatLocalizedDigits((juz * 2).toString(), arabicDigits)
                            val surahDisp = if (settings.language == AppLanguage.AR) firstSurah?.nameArabic.orEmpty() else firstSurah?.nameLatin.orEmpty()
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { if (firstSurah != null) onOpenSurah(firstSurah.number, 1) },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = "${s.juzLabel} $jNum",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${s.hizbLabel} $h1Num – $h2Num · $surahDisp",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "الجزء $jNum",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 20.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                    2 -> {
                        if (bookmarks.isEmpty()) {
                            item {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow
                                ) {
                                    Column(
                                        modifier = Modifier.padding(28.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            Icons.Filled.Bookmark,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                            modifier = Modifier.size(40.dp)
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = pickLang(
                                                settings.language,
                                                "لا توجد علامات مرجعية بعد. اضغط على أي آية في القارئ لحفظها.",
                                                "Aucun marque-page pour le moment. Touchez un verset dans le lecteur pour l'enregistrer.",
                                                "No bookmarks yet. Tap any verse in the reader to save it.",
                                                "Sin marcadores aún. Toca cualquier aleya en el lector para guardarla."
                                            ),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            items(bookmarks, key = { "bm_${it.surahNumber}_${it.ayahNumber}" }) { bm ->
                                val meta = QuranCatalog.surahByNumber(bm.surahNumber)
                                val refTxt = formatLocalizedDigits("${bm.surahNumber}:${bm.ayahNumber}", arabicDigits)
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenSurah(bm.surahNumber, bm.ayahNumber) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (settings.language == AppLanguage.AR) "سورة ${meta?.nameArabic ?: ""} · $refTxt" else "${meta?.nameLatin ?: "Surah"} · $refTxt",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (bm.label.isNotBlank() && settings.language != AppLanguage.AR) {
                                                Text(
                                                    text = bm.label,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        IconButton(onClick = { onRemoveBookmark(bm.surahNumber, bm.ayahNumber) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = s.delete)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    3 -> {
                        item {
                            Button(
                                onClick = { showNewCollectionDialog = true },
                                modifier = Modifier.fillMaxWidth().testTag("new_collection_btn"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(s.addToCollection)
                            }
                        }
                        items(collections, key = { "col_${it.id}" }) { col ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(col.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        if (col.description.isNotBlank()) {
                                            Text(col.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    IconButton(onClick = { onDeleteCollection(col.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = s.delete)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewCollectionDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewCollectionDialog = false },
            title = { Text(s.addToCollection) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(pickLang(settings.language, "العنوان", "Titre", "Title", "Título")) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text(pickLang(settings.language, "الوصف", "Description", "Description", "Descripción")) },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank()) onCreateCollection(title, desc)
                    showNewCollectionDialog = false
                }) { Text(s.save) }
            },
            dismissButton = {
                TextButton(onClick = { showNewCollectionDialog = false }) { Text(s.cancelBtn) }
            }
        )
    }

    if (showKhatmaSheet) {
        ElMohafezKhatmaSheet(
            settings = settings,
            onReadWird = { sn ->
                showKhatmaSheet = false
                onOpenSurah(sn, 1)
            },
            onCompleteWird = onCompleteWird,
            onUpdateConfig = onUpdateKhatmaConfig,
            onResetKhatma = {
                onResetKhatma()
                showKhatmaSheet = false
            },
            onDismiss = { showKhatmaSheet = false }
        )
    }
    }
}

@Composable
private fun ElMohafezKhatmaTrackerCard(
    settings: UserSettings,
    onReadWird: (startSurahNumber: Int) -> Unit,
    onCompleteWird: () -> Unit,
    onOpenManageSheet: () -> Unit,
) {
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val wirdSize = settings.khatmaWirdPages.coerceIn(5, 60)
    val startPage = settings.lastPage.coerceIn(1, 604)
    val endPage = (startPage + wirdSize - 1).coerceAtMost(604)
    val fromSurah = remember(startPage) { QuranCatalog.allSurahs.lastOrNull { it.startPage <= startPage } ?: QuranCatalog.allSurahs.first() }
    val toSurah = remember(endPage) { QuranCatalog.allSurahs.lastOrNull { it.startPage <= endPage } ?: QuranCatalog.allSurahs.last() }
    val totalWirds = ((604 + wirdSize - 1) / wirdSize).coerceAtLeast(1)
    val doneWirds = settings.khatmaCompletedWirds.coerceIn(0, totalWirds)
    val pct = ((doneWirds * 100f) / totalWirds).toInt().coerceIn(0, 100)
    val emeraldGreen = Color(0xFF2E7D32)
    val limeHeader = Color(0xFF689F38)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenManageSheet() }
            .testTag("khatma_wird_tracker_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.9.dp, limeHeader.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(limeHeader)
                    .padding(vertical = 8.dp, horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = pickLang(lang, "ختمة القراءة · الورد اليومي", "Khatma · Wird quotidien", "Khatma · Daily Wird", "Jatma · Wird diario"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${pickLang(lang, "الجزء", "Juz", "Juz", "Yuz")} ${formatLocalizedDigits(fromSurah.startJuz.toString(), arabicDigits)}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    val pctSuffix = if (lang == AppLanguage.AR) "٪" else "%"
                    Text(
                        text = "${formatLocalizedDigits(pct.toString(), arabicDigits)}$pctSuffix",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = emeraldGreen
                    )
                }

                // From / To split columns
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val pAbbr = pickLang(lang, "ص", "p.", "p.", "p.")
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pickLang(lang, "من:", "De :", "From:", "Desde:"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${fromSurah.nameArabic} · $pAbbr ${formatLocalizedDigits(startPage.toString(), arabicDigits)}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pickLang(lang, "إلى:", "À :", "To:", "Hasta:"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${toSurah.nameArabic} · $pAbbr ${formatLocalizedDigits(endPage.toString(), arabicDigits)}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { (doneWirds.toFloat() / totalWirds.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = emeraldGreen,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { onReadWird(fromSurah.number) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("khatma_read_wird_btn"),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = emeraldGreen, contentColor = Color.White)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(pickLang(lang, "اقرأ الورد", "Lire le Wird", "Read Wird", "Leer Wird"), fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onCompleteWird,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.testTag("khatma_complete_wird_btn")
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = emeraldGreen)
                        Spacer(Modifier.width(4.dp))
                        Text(pickLang(lang, "أتممته", "Fait ✓", "Done ✓", "Hecho ✓"))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ElMohafezKhatmaSheet(
    settings: UserSettings,
    onReadWird: (Int) -> Unit,
    onCompleteWird: () -> Unit,
    onUpdateConfig: (wirdPages: Int?, remHour: Int?, remMin: Int?) -> Unit,
    onResetKhatma: () -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val wirdSize = settings.khatmaWirdPages.coerceIn(5, 60)
    val startPage = settings.lastPage.coerceIn(1, 604)
    val fromSurah = QuranCatalog.allSurahs.lastOrNull { it.startPage <= startPage } ?: QuranCatalog.allSurahs.first()
    val totalWirds = ((604 + wirdSize - 1) / wirdSize).coerceAtLeast(1)
    val doneWirds = settings.khatmaCompletedWirds.coerceIn(0, totalWirds)
    val remainingWirds = (totalWirds - doneWirds).coerceAtLeast(0)
    val secTotal = settings.khatmaTotalSeconds
    val h = secTotal / 3600
    val m = (secTotal % 3600) / 60
    val sec = secTotal % 60
    val timeStr = formatLocalizedDigits("%02d:%02d:%02d".format(h, m, sec), arabicDigits)

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = pickLang(lang, "تفاصيل وإعدادات الختمة", "Gestion de la Khatma", "Khatma Tracker Settings", "Ajustes de la Jatma"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    KhatmaStatRow(pickLang(lang, "الأوراد المكتملة", "Wirds terminés", "Completed Wirds", "Wirds completados"), formatLocalizedDigits(doneWirds.toString(), arabicDigits))
                    HorizontalDivider()
                    KhatmaStatRow(pickLang(lang, "الأوراد القادمة", "Wirds restants", "Upcoming Wirds", "Wirds restantes"), formatLocalizedDigits(remainingWirds.toString(), arabicDigits))
                    HorizontalDivider()
                    KhatmaStatRow(pickLang(lang, "الوقت المستغرق في الختمة", "Temps total consacré", "Total study time", "Tiempo total de estudio"), timeStr)
                }
            }
            Text(
                text = pickLang(lang, "حجم الورد اليومي (صفحة):", "Pages par Wird :", "Daily Wird size (pages):", "Páginas por Wird diario:"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val pUnit = pickLang(lang, "ص", "p.", "p.", "p.")
                listOf(10, 20, 30, 40).forEach { pages ->
                    FilterChip(
                        selected = wirdSize == pages,
                        onClick = { onUpdateConfig(pages, null, null) },
                        label = { Text("${formatLocalizedDigits(pages.toString(), arabicDigits)} $pUnit") }
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onReadWird(fromSurah.number) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32), contentColor = Color.White)
                ) {
                    Text(pickLang(lang, "اقرأ الورد", "Lire le Wird", "Read Wird", "Leer Wird"), fontWeight = FontWeight.Bold)
                }
                OutlinedButton(onClick = onCompleteWird) {
                    Text(pickLang(lang, "تسجيل ورد ✓", "Valider ✓", "Log Wird ✓", "Registrar ✓"))
                }
            }
            TextButton(
                onClick = onResetKhatma,
                modifier = Modifier.align(Alignment.End)
            ) {
                Icon(Icons.Filled.RestartAlt, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(pickLang(lang, "إعادة تعيين الختمة", "Réinitialiser la Khatma", "Reset Khatma", "Reiniciar Jatma"), color = MaterialTheme.colorScheme.error)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun KhatmaStatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun SurahListRow(
    surah: SurahEntity,
    lang: AppLanguage,
    arabicDigits: Boolean,
    onClick: () -> Unit,
    onPlay: () -> Unit,
    onDownload: () -> Unit,
) {
    val s = LocalStrings.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("surah_row_${surah.number}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = formatLocalizedDigits(surah.number.toString(), arabicDigits),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.width(12.dp))
            val rev = if (surah.revelationType == "meccan") s.mechan else s.medinan
            val ayahsNum = formatLocalizedDigits(surah.ayahCount.toString(), arabicDigits)
            val pageNum = formatLocalizedDigits(surah.startPage.toString(), arabicDigits)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (lang == AppLanguage.AR) surah.nameArabic else surah.nameLatin,
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = if (lang == AppLanguage.AR) AmiriFontFamily else MaterialTheme.typography.titleSmall.fontFamily,
                    fontSize = if (lang == AppLanguage.AR) 20.sp else MaterialTheme.typography.titleSmall.fontSize,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val metaSub = if (lang == AppLanguage.AR) {
                    "$rev · $ayahsNum ${s.versesCount} · ${s.pageLabel} $pageNum"
                } else {
                    val meaning = if (lang == AppLanguage.EN || lang == AppLanguage.ES) surah.meaningEn else surah.meaningFr
                    "$meaning · $rev · $ayahsNum ${s.versesCount} · ${s.pageLabel} $pageNum"
                }
                Text(
                    text = metaSub,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (lang != AppLanguage.AR) {
                Text(
                    text = surah.nameArabic,
                    fontFamily = AmiriFontFamily,
                    fontSize = 22.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
            IconButton(onClick = onPlay, modifier = Modifier.testTag("play_surah_${surah.number}")) {
                Icon(Icons.Filled.PlayArrow, contentDescription = s.play, tint = MaterialTheme.colorScheme.primary)
            }
            if (surah.isOfflineCached) {
                Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = s.offlineReady,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else {
                IconButton(onClick = onDownload, modifier = Modifier.testTag("dl_surah_${surah.number}")) {
                    Icon(
                        Icons.Filled.CloudDownload,
                        contentDescription = s.download,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
