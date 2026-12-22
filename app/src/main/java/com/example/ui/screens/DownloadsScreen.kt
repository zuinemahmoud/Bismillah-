package com.example.ui.screens

import android.os.StatFs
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.catalog.HadithCatalog
import com.example.data.catalog.IslamicCatalog
import com.example.data.catalog.QuranCatalog
import com.example.data.catalog.RiwayaCatalog
import com.example.data.local.DownloadItemEntity
import com.example.data.preferences.UserSettings
import com.example.i18n.LocalStrings
import com.example.ui.RafiqViewModel
import com.example.ui.components.ProvenancePill
import com.example.ui.components.formatBytes

@Composable
fun DownloadsScreen(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    downloads: List<DownloadItemEntity>,
    totalBytesUsed: Long,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    val context = LocalContext.current
    val installedRiwayat by viewModel.installedRiwayat.collectAsStateWithLifecycle()
    val hadithMeta by viewModel.hadithMeta.collectAsStateWithLifecycle()
    val metaById = remember(hadithMeta) { hadithMeta.associateBy { it.collectionId } }

    val freeSpaceBytes = remember {
        runCatching {
            val stat = StatFs(context.filesDir.absolutePath)
            stat.availableBytes
        }.getOrDefault(0L)
    }

    val reciter = IslamicCatalog.reciters.find { it.id == settings.activeReciterId } ?: IslamicCatalog.reciters.first()
    val selectedHadithIds = remember {
        mutableStateListOf<String>().apply {
            addAll(HadithCatalog.downloadableCollections.map { it.id })
        }
    }
    val estSelectedHadithBytes = selectedHadithIds.sumOf { id ->
        val c = HadithCatalog.byId(id) ?: return@sumOf 0L
        if (settings.hadithIncludeTranslations) c.estimatedWithTranslationsBytes else c.estimatedArBytes
    }
    val featuredSurahs = listOf(1, 2, 18, 36, 55, 56, 67, 78, 112, 113, 114)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                }
                Text(s.downloadManager, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
        }

        // Storage & Wi-Fi summary
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(s.storageUsed, style = MaterialTheme.typography.labelMedium)
                            Text(formatBytes(totalBytesUsed), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Espace libre appareil", style = MaterialTheme.typography.labelMedium)
                            Text(formatBytes(freeSpaceBytes), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Wifi, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(s.wifiOnly, style = MaterialTheme.typography.bodyMedium)
                        }
                        Switch(
                            checked = settings.wifiOnlyDownloads,
                            onCheckedChange = { viewModel.setWifiOnlyDownloads(it) },
                            modifier = Modifier.testTag("wifi_only_switch")
                        )
                    }
                    Text(
                        "Intégrité locale SHA-256 calculée à la réception (vérifie l'intégrité disque, non comparée à une signature éditeur si absente).",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ===== FULL QURAN DOWNLOAD CENTER =====
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("CORAN COMPLET & RIWĀYĀT", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        ProvenancePill(text = "Hafs & Warsh 114/114")
                    }
                    Text(
                        "Hafs 'an 'Asim (6 236 versets + FR + EN) et Warsh 'an Nafi' (6 236 versets) sont déjà intégrés hors ligne dès le premier lancement. Téléchargez ici les Tafsirs intégraux, d'autres riwāyāt ou l'audio complet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            viewModel.enqueueFullTafsirDownload("ar.muyassar", "Al-Muyassar")
                            viewModel.enqueueFullTafsirDownload("ar.jalalayn", "Al-Jalalayn")
                        },
                        modifier = Modifier.fillMaxWidth().testTag("dl_full_quran_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("TÉLÉCHARGER LE CORAN COMPLET (Tafsirs ~9 Mo)")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { viewModel.enqueueFullReciterDownload(reciter.id) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("114 Audio (${reciter.nameLatin.substringBefore(" ")})", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Text("Riwāyāt supplémentaires (texte arabe intégral)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(RiwayaCatalog.allRiwayat.filter { it.bundledAsset == null }, key = { it.id }) { r ->
                            val isInst = r.id in installedRiwayat
                            FilterChip(
                                selected = isInst,
                                onClick = { if (!isInst) viewModel.enqueueRiwayaDownload(r.id) },
                                label = { Text("${r.nameFr.substringBefore(" '")}${if (isInst) " ✓" else ""}") }
                            )
                        }
                    }
                }
            }
        }

        // ===== COMPLETE HADITH COLLECTIONS DOWNLOAD CENTER =====
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("COLLECTIONS COMPLÈTES DE HADITHS", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Inclure traductions FR / EN (si dispo.)", style = MaterialTheme.typography.bodySmall)
                        Switch(
                            checked = settings.hadithIncludeTranslations,
                            onCheckedChange = { viewModel.setHadithIncludeTranslations(it) }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            selectedHadithIds.clear()
                            selectedHadithIds.addAll(HadithCatalog.downloadableCollections.map { it.id })
                        }) { Text("Tout cocher") }
                        OutlinedButton(onClick = { selectedHadithIds.clear() }) { Text("Aucun") }
                        OutlinedButton(onClick = { viewModel.deleteAllHadithDownloads() }) {
                            Text("Tout effacer", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    Text("Estimation sélection : ${formatBytes(estSelectedHadithBytes)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Button(
                        onClick = { viewModel.enqueueAllHadithCollections(selectedHadithIds.toList(), settings.hadithIncludeTranslations) },
                        enabled = selectedHadithIds.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth().testTag("dl_all_hadith_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("TÉLÉCHARGER TOUTES LES COLLECTIONS (${selectedHadithIds.size})")
                    }

                    HadithCatalog.allCollections.forEach { col ->
                        val meta = metaById[col.id]
                        val isDone = meta?.isComplete == true
                        val isDownloadable = col.availability == "FULL_DOWNLOADABLE"
                        val checked = col.id in selectedHadithIds
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isDownloadable) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { on ->
                                        if (on) { if (!checked) selectedHadithIds.add(col.id) }
                                        else selectedHadithIds.remove(col.id)
                                    }
                                )
                            } else {
                                Spacer(Modifier.width(48.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${col.titleLatin} · ${col.titleAr}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                val sub = when {
                                    isDone -> "Hors ligne : ${meta.totalArabicCount} AR (${meta.downloadedLanguages})"
                                    isDownloadable -> "${col.approxTotalHadiths} env. · ${col.availableLanguages.joinToString("/").uppercase()}"
                                    else -> "Échantillon seul — source ouverte absente"
                                }
                                Text(sub, style = MaterialTheme.typography.labelSmall, color = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (isDone) {
                                IconButton(onClick = { viewModel.deleteHadithCollection(col.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Supprimer ${col.titleLatin}", tint = MaterialTheme.colorScheme.error)
                                }
                            } else if (isDownloadable) {
                                IconButton(onClick = { viewModel.enqueueHadithCollectionDownload(col.id, settings.hadithIncludeTranslations) }) {
                                    Icon(Icons.Filled.CloudDownload, contentDescription = "Télécharger ${col.titleLatin}", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active & Completed Queue
        if (downloads.isNotEmpty()) {
            val overall = downloads.map { it.progress }.average().toInt().coerceIn(0, 100)
            item {
                Text("${s.activeDownloads} (${downloads.size}) · Progression globale : $overall%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                LinearProgressIndicator(
                    progress = { overall / 100f },
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(6.dp).clip(RoundedCornerShape(6.dp))
                )
            }
            items(downloads, key = { it.id }) { item ->
                DownloadRow(
                    item = item,
                    onPause = { viewModel.pauseDownload(item.id) },
                    onResume = { viewModel.resumeDownload(item.id) },
                    onCancel = { viewModel.cancelDownload(item.id) },
                    onDelete = { viewModel.deleteDownload(item) }
                )
            }
        }

        // Individual Featured Surah Audio
        item {
            Spacer(Modifier.height(4.dp))
            Text("Sourates audio individuelles · ${reciter.nameLatin}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(featuredSurahs, key = { "cat_$it" }) { num ->
            val meta = QuranCatalog.surahByNumber(num) ?: return@items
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
                        Text("${meta.number}. ${meta.nameLatin} · ${meta.nameArabic}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${meta.ayahCount} versets · MP3 128 kbps", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(
                        onClick = { viewModel.enqueueSurahAudioDownload(num, settings.activeReciterId) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Audio")
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadRow(
    item: DownloadItemEntity,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = when (item.status) {
                        "COMPLETED" -> Icons.Filled.CheckCircle
                        "FAILED" -> Icons.Filled.ErrorOutline
                        "PAUSED" -> Icons.Filled.Pause
                        else -> Icons.Filled.CloudDownload
                    },
                    contentDescription = null,
                    tint = when (item.status) {
                        "COMPLETED" -> MaterialTheme.colorScheme.primary
                        "FAILED" -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.secondary
                    }
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${item.status} · ${item.subtitle} · ${formatBytes(item.downloadedBytes)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                when (item.status) {
                    "DOWNLOADING", "QUEUED" -> {
                        IconButton(onClick = onPause) { Icon(Icons.Filled.Pause, contentDescription = "Pause") }
                        IconButton(onClick = onCancel) { Icon(Icons.Filled.Close, contentDescription = "Annuler") }
                    }
                    "PAUSED", "FAILED" -> {
                        IconButton(onClick = onResume) { Icon(Icons.Filled.PlayArrow, contentDescription = "Reprendre") }
                        IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = "Supprimer") }
                    }
                    else -> {
                        IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = "Supprimer") }
                    }
                }
            }
            if (item.status == "DOWNLOADING" || item.status == "QUEUED" || item.status == "PAUSED") {
                LinearProgressIndicator(
                    progress = { (item.progress / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(5.dp))
                )
            }
            if (item.sha256 != null) {
                Text(
                    "Empreinte locale SHA-256 : ${item.sha256.take(16)}…",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (item.errorMessage != null) {
                Text(item.errorMessage, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
