package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.catalog.IslamicCatalog
import com.example.data.catalog.QuranCatalog
import com.example.data.local.DownloadItemEntity
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.convertDigits
import com.example.i18n.formatLocalizedSize
import com.example.i18n.pickLang
import com.example.service.AudioPlaybackState
import com.example.ui.RafiqViewModel
import com.example.ui.components.formatLocalizedDigits

@Composable
fun AudioRadioHubScreen(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    audioState: AudioPlaybackState,
    downloads: List<DownloadItemEntity>,
    initialTab: Int = 0,
    openPodcastPlayer: Boolean = false,
    onOpenDownloads: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    var selectedTab by rememberSaveable(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 3)) }
    val stations by viewModel.worldRadios.collectAsStateWithLifecycle()

    val tabs = listOf(
        Triple(
            pickLang(lang, "التلاوات والمشغّل", "Récitations & Lecteur", "Recitations & Player", "Recitaciones y Reproductor"),
            Icons.Filled.GraphicEq,
            "audio_hub_tab_recitations"
        ),
        Triple(
            pickLang(lang, "الإذاعات المباشرة", "Radios en direct", "Live Radios", "Radios en vivo"),
            Icons.Filled.Radio,
            "audio_hub_tab_radios"
        ),
        Triple(
            pickLang(lang, "البودكاست والقصص", "Podcasts & Histoires", "Podcasts & Stories", "Pódcasts e Historias"),
            Icons.Filled.Podcasts,
            "audio_hub_tab_podcasts"
        ),
        Triple(
            pickLang(lang, "تنزيلات الصوت", "Téléchargements audio", "Audio Downloads", "Descargas de audio"),
            Icons.Filled.CloudDownload,
            "audio_hub_tab_downloads"
        ),
    )

    com.example.ui.components.SoberScreenBackdrop(
        darkImageRes = com.example.R.drawable.img_bg_dark_motif,
        darkAlpha = 0.34f,
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("audio_hub_back_btn")) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = pickLang(lang, "رجوع", "Retour", "Back", "Volver")
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pickLang(lang, "الصوتيات والإذاعة", "Audio & Radio", "Audio & Radio", "Audio y Radio"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatLocalizedDigits(
                        pickLang(
                            lang,
                            "${IslamicCatalog.reciters.size} قرّاء · ${stations.size} إذاعة مباشرة",
                            "${IslamicCatalog.reciters.size} récitateurs · ${stations.size} radios",
                            "${IslamicCatalog.reciters.size} reciters · ${stations.size} radios",
                            "${IslamicCatalog.reciters.size} recitadores · ${stations.size} radios"
                        ),
                        arabicDigits
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onOpenDownloads, modifier = Modifier.testTag("audio_hub_all_downloads_btn")) {
                Icon(
                    Icons.Filled.CloudDownload,
                    contentDescription = pickLang(lang, "إدارة التنزيلات", "Gestion des téléchargements", "Downloads manager", "Gestor de descargas"),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        PrimaryScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, (label, icon, tag) ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    text = { Text(label, maxLines = 1) },
                    modifier = Modifier.testTag(tag)
                )
            }
        }

        when (selectedTab) {
            0 -> AudioPlayerContent(
                viewModel = viewModel,
                settings = settings,
                audioState = audioState,
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
            1 -> WorldRadioContent(
                viewModel = viewModel,
                settings = settings,
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
            2 -> PodcastsContent(
                viewModel = viewModel,
                settings = settings,
                audioState = audioState,
                openPlayerInitially = openPodcastPlayer,
                showHeader = false,
                onBack = onBack,
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
            3 -> AudioDownloadsTab(
                viewModel = viewModel,
                settings = settings,
                downloads = downloads,
                onOpenAllDownloads = onOpenDownloads,
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
        }
    }
    }
}

@Composable
private fun AudioDownloadsTab(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    downloads: List<DownloadItemEntity>,
    onOpenAllDownloads: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val fmt: (String) -> String = { convertDigits(it, arabicDigits) }
    val reciter = IslamicCatalog.reciters.find { it.id == settings.activeReciterId } ?: IslamicCatalog.reciters.first()
    val reciterName = reciter.name(lang)
    val audioDownloads = downloads.filter { it.contentType.contains("AUDIO", ignoreCase = true) || it.url.endsWith(".mp3", ignoreCase = true) }
    val featuredSurahs = listOf(1, 2, 18, 36, 55, 56, 67, 78, 112, 113, 114)

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        pickLang(
                            lang,
                            "تنزيل التلاوات للاستماع دون إنترنت",
                            "Télécharger des récitations hors ligne",
                            "Download recitations for offline listening",
                            "Descargar recitaciones para escuchar sin conexión"
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        fmt(
                            pickLang(
                                lang,
                                "القارئ الحالي: $reciterName. اختر دفعة جاهزة أو حمّل السور منفردة، وللكتب والتفاسير افتح مدير التنزيلات الكامل.",
                                "Récitateur actif : $reciterName. Choisissez un lot rapide ou ouvrez le gestionnaire complet pour les livres et tafsirs.",
                                "Active reciter: $reciterName. Pick a quick audio pack or open the full manager for books and tafsirs.",
                                "Recitador activo: $reciterName. Elige un lote de audio o abre el gestor completo para libros y tafsir."
                            )
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val presets = listOf(
                            fmt(pickLang(lang, "سورة الفاتحة (1)", "Al-Fatiha (1)", "Al-Fatiha (1)", "Al-Fatiha (1)")) to listOf(1),
                            fmt(pickLang(lang, "5 سور مختارة", "5 sourates clés", "5 key surahs", "5 suras clave")) to listOf(1, 18, 36, 55, 67),
                            fmt(pickLang(lang, "10 سور", "10 sourates", "10 surahs", "10 suras")) to listOf(1, 2, 18, 36, 55, 56, 67, 112, 113, 114),
                            fmt(pickLang(lang, "جزء عمّ (78-114)", "Juz 'Amma (78-114)", "Juz 'Amma (78-114)", "Juz 'Amma (78-114)")) to (78..114).toList(),
                            fmt(pickLang(lang, "المصحف كاملاً (114)", "Coran complet (114)", "Full Quran (114)", "Corán completo (114)")) to (1..114).toList(),
                        )
                        items(presets) { (label, list) ->
                            AssistChip(
                                onClick = { viewModel.enqueueSurahAudioRange(list, reciter.id) },
                                label = { Text(label) }
                            )
                        }
                    }
                    OutlinedButton(onClick = onOpenAllDownloads, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(pickLang(lang, "فتح مدير تنزيلات الكتب والتفسير", "Ouvrir tout le centre de téléchargement", "Open full downloads manager", "Abrir gestor completo de descargas"))
                    }
                }
            }
        }

        if (audioDownloads.isNotEmpty()) {
            item {
                Text(
                    fmt(pickLang(lang, "تنزيلات الصوت الجارية والمكتملة (${audioDownloads.size})", "Téléchargements audio (${audioDownloads.size})", "Audio downloads (${audioDownloads.size})", "Descargas de audio (${audioDownloads.size})")),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(audioDownloads.take(8), key = { it.id }) { item ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            val displayDlTitle = if (lang == AppLanguage.AR && item.surahNumber != null) {
                                val sName = QuranCatalog.surahByNumber(item.surahNumber)?.nameArabic
                                if (sName != null) "${item.surahNumber}. سورة $sName" else item.title
                            } else item.title
                            Text(fmt(displayDlTitle), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(formatLocalizedSize(item.downloadedBytes, lang, arabicDigits), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        if (item.status == "DOWNLOADING" || item.status == "QUEUED") {
                            LinearProgressIndicator(
                                progress = { (item.progress / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(5.dp))
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                fmt(pickLang(lang, "سور مختارة · $reciterName", "Sourates individuelles · $reciterName", "Featured surahs · $reciterName", "Suras destacadas · $reciterName")),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(featuredSurahs, key = { "ah_dl_$it" }) { num ->
            val meta = QuranCatalog.surahByNumber(num) ?: return@items
            val surahTitle = if (lang == AppLanguage.AR) "${meta.number}. ${meta.nameArabic}" else "${meta.number}. ${meta.nameLatin}"
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(fmt(surahTitle), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            fmt(pickLang(lang, "${meta.ayahCount} آية", "${meta.ayahCount} versets", "${meta.ayahCount} ayahs", "${meta.ayahCount} aleyas")),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { viewModel.enqueueSurahAudioDownload(num, settings.activeReciterId) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(pickLang(lang, "تحميل", "Télécharger", "Download", "Descargar"))
                    }
                }
            }
        }
    }
}
