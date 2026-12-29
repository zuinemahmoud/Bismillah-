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
import androidx.compose.material3.AssistChip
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
import android.content.Intent
import androidx.core.net.toUri
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.data.catalog.HadithCatalog
import com.example.data.catalog.IslamicCatalog
import com.example.data.catalog.QuranCatalog
import com.example.data.catalog.RiwayaCatalog
import com.example.data.catalog.SourceLicenseRegistry
import com.example.data.local.DownloadItemEntity
import com.example.i18n.AppLanguage
import com.example.data.preferences.UserSettings
import com.example.i18n.LocalStrings
import com.example.i18n.formatLocalizedSize
import com.example.i18n.pickLang
import com.example.ui.RafiqViewModel
import com.example.ui.components.ProvenancePill
import com.example.ui.components.formatLocalizedDigits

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
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val context = LocalContext.current
    val installedRiwayat by viewModel.installedRiwayat.collectAsStateWithLifecycle()
    val hadithMeta by viewModel.hadithMeta.collectAsStateWithLifecycle()
    val metaById = remember(hadithMeta) { hadithMeta.associateBy { it.collectionId } }

    val freeSpaceBytes = remember {
        runCatching { StatFs(context.filesDir.absolutePath).availableBytes }.getOrDefault(0L)
    }

    val reciter = IslamicCatalog.reciters.find { it.id == settings.activeReciterId } ?: IslamicCatalog.reciters.first()
    val reciterName = reciter.name(lang)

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

    com.example.ui.components.SoberScreenBackdrop(
        darkImageRes = com.example.R.drawable.img_quran_mushaf_banner,
        darkAlpha = 0.18f,
    ) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = pickLang(lang, "رجوع", "Retour", "Back", "Volver")
                    )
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
                            Text(
                                formatLocalizedSize(totalBytesUsed, lang, arabicDigits),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(pickLang(lang, "المساحة المتاحة", "Espace libre", "Free space", "Espacio libre"), style = MaterialTheme.typography.labelMedium)
                            Text(
                                formatLocalizedSize(freeSpaceBytes, lang, arabicDigits),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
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
                }
            }
        }

        // ===== EASY SURAH AUDIO BATCH PRESETS =====
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            pickLang(lang, "القرآن الكريم والتلاوات الصوتية", "Coran & Audio par lot", "Quran & Batch Audio", "Corán y audio por lotes"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        ProvenancePill(
                            text = formatLocalizedDigits(
                                pickLang(lang, "حفص وورش 114/114", "Hafs & Warsh 114/114", "Hafs & Warsh 114/114", "Hafs y Warsh 114/114"),
                                arabicDigits
                            )
                        )
                    }
                    Text(
                        pickLang(
                            lang,
                            "نص القرآن كاملاً بروايتي حفص وورش جاهز دون إنترنت. اختر بلمسة واحدة عدد السور الصوتية لتحميلها للقارئ $reciterName:",
                            "Hafs et Warsh complets sont déjà hors ligne. Choisissez en un clic combien de sourates audio télécharger ($reciterName) :",
                            "Complete Hafs and Warsh text is already offline. Pick in one tap how many audio surahs to download ($reciterName):",
                            "El texto completo de Hafs y Warsh ya está sin conexión. Elige cuántas suras de audio descargar ($reciterName):"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val audioPresets: List<Pair<String, List<Int>>> = listOf(
                            formatLocalizedDigits(pickLang(lang, "1 سورة", "1 sourate", "1 surah", "1 sura"), arabicDigits) to listOf(1),
                            formatLocalizedDigits(pickLang(lang, "5 سور", "5 sourates", "5 surahs", "5 suras"), arabicDigits) to listOf(1, 18, 36, 55, 67),
                            formatLocalizedDigits(pickLang(lang, "10 سور", "10 sourates", "10 surahs", "10 suras"), arabicDigits) to listOf(1, 2, 18, 36, 55, 56, 67, 112, 113, 114),
                            formatLocalizedDigits(pickLang(lang, "قصار السور (93–114)", "Courtes (93–114)", "Short (93–114)", "Cortas (93–114)"), arabicDigits) to (93..114).toList(),
                            formatLocalizedDigits(pickLang(lang, "جزء عمّ (78–114)", "Juz 'Amma (78–114)", "Juz 'Amma (78–114)", "Yuz 'Amma (78–114)"), arabicDigits) to (78..114).toList(),
                            formatLocalizedDigits(pickLang(lang, "المصحف كاملاً (114)", "Toutes (114)", "All (114)", "Todas (114)"), arabicDigits) to (1..114).toList(),
                        )
                        items(audioPresets) { (label, list) ->
                            AssistChip(
                                onClick = { viewModel.enqueueSurahAudioRange(list, reciter.id) },
                                label = { Text(label) }
                            )
                        }
                    }
                    Button(
                        onClick = {
                            viewModel.enqueueFullTafsirDownload("ar.muyassar", pickLang(lang, "التفسير الميسّر", "Al-Muyassar", "Al-Muyassar", "Al-Muyassar"))
                            viewModel.enqueueFullTafsirDownload("ar.jalalayn", pickLang(lang, "تفسير الجلالين", "Al-Jalalayn", "Al-Jalalayn", "Al-Jalalayn"))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dl_full_quran_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(pickLang(lang, "تحميل التفاسير الكاملة", "Télécharger les Tafsirs complets", "Download full Tafsirs", "Descargar tafsires completos"))
                    }
                    Text(
                        pickLang(lang, "روايات إضافية:", "Riwāyāt supplémentaires :", "Additional riwayahs:", "Riwayas adicionales:"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(RiwayaCatalog.allRiwayat.filter { it.bundledAsset == null }, key = { it.id }) { r ->
                            val isInst = r.id in installedRiwayat
                            val label = r.name(lang)
                            FilterChip(
                                selected = isInst,
                                onClick = { if (!isInst) viewModel.enqueueRiwayaDownload(r.id) },
                                label = { Text("$label${if (isInst) " ✓" else ""}") }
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
                    Text(
                        pickLang(lang, "موسوعات الحديث الكاملة", "Collections complètes de hadiths", "Full Hadith Collections", "Colecciones completas de hadices"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    if (lang != AppLanguage.AR) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                pickLang(lang, "تضمين الترجمات", "Inclure traductions FR / EN", "Include FR / EN translations", "Incluir traducciones"),
                                style = MaterialTheme.typography.bodySmall
                            )
                            Switch(
                                checked = settings.hadithIncludeTranslations,
                                onCheckedChange = { viewModel.setHadithIncludeTranslations(it) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            selectedHadithIds.clear()
                            selectedHadithIds.addAll(HadithCatalog.downloadableCollections.map { it.id })
                        }) { Text(pickLang(lang, "تحديد الكل", "Tout cocher", "Select all", "Todo")) }
                        OutlinedButton(onClick = { selectedHadithIds.clear() }) {
                            Text(pickLang(lang, "إلغاء", "Aucun", "None", "Ninguno"))
                        }
                        OutlinedButton(onClick = { viewModel.deleteAllHadithDownloads() }) {
                            Text(pickLang(lang, "مسح الكل", "Tout effacer", "Clear all", "Borrar"), color = MaterialTheme.colorScheme.error)
                        }
                    }
                    Text(
                        pickLang(
                            lang,
                            "الحجم التقديري: ${formatLocalizedSize(estSelectedHadithBytes, lang, arabicDigits)}",
                            "Estimation sélection : ${formatLocalizedSize(estSelectedHadithBytes, lang, arabicDigits)}",
                            "Estimated size: ${formatLocalizedSize(estSelectedHadithBytes, lang, arabicDigits)}",
                            "Tamaño estimado: ${formatLocalizedSize(estSelectedHadithBytes, lang, arabicDigits)}"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = { viewModel.enqueueAllHadithCollections(selectedHadithIds.toList(), settings.hadithIncludeTranslations) },
                        enabled = selectedHadithIds.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dl_all_hadith_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            formatLocalizedDigits(
                                pickLang(
                                    lang,
                                    "تحميل المحدد (${selectedHadithIds.size})",
                                    "Télécharger la sélection (${selectedHadithIds.size})",
                                    "Download selected (${selectedHadithIds.size})",
                                    "Descargar selección (${selectedHadithIds.size})"
                                ),
                                arabicDigits
                            )
                        )
                    }

                    HadithCatalog.allCollections.forEach { col ->
                        val meta = metaById[col.id]
                        val isDone = meta?.isComplete == true
                        val isDownloadable = col.availability == "FULL_DOWNLOADABLE"
                        val checked = col.id in selectedHadithIds
                        val colTitle = if (lang == AppLanguage.AR) col.titleAr else col.titleLatin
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
                                Text(colTitle, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                val sub = when {
                                    isDone -> formatLocalizedDigits(
                                        pickLang(
                                            lang,
                                            "جاهز دون إنترنت: ${meta.totalArabicCount} حديث",
                                            "Hors ligne : ${meta.totalArabicCount} hadiths",
                                            "Offline: ${meta.totalArabicCount} hadiths",
                                            "Sin conexión: ${meta.totalArabicCount} hadices"
                                        ),
                                        arabicDigits
                                    )
                                    isDownloadable -> formatLocalizedDigits(
                                        pickLang(
                                            lang,
                                            "${col.approxTotalHadiths} حديث تقريباً",
                                            "${col.approxTotalHadiths} env.",
                                            "Approx. ${col.approxTotalHadiths}",
                                            "Aprox. ${col.approxTotalHadiths}"
                                        ),
                                        arabicDigits
                                    )
                                    else -> pickLang(lang, "عينة فقط", "Échantillon seul", "Sample only", "Solo muestra")
                                }
                                Text(sub, style = MaterialTheme.typography.labelSmall, color = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (isDone) {
                                IconButton(onClick = { viewModel.deleteHadithCollection(col.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = pickLang(lang, "حذف", "Supprimer", "Delete", "Eliminar"), tint = MaterialTheme.colorScheme.error)
                                }
                            } else if (isDownloadable) {
                                IconButton(onClick = { viewModel.enqueueHadithCollectionDownload(col.id, settings.hadithIncludeTranslations) }) {
                                    Icon(Icons.Filled.CloudDownload, contentDescription = pickLang(lang, "تحميل", "Télécharger", "Download", "Descargar"), tint = MaterialTheme.colorScheme.primary)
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
                Text(
                    formatLocalizedDigits("${s.activeDownloads} (${downloads.size}) · $overall%", arabicDigits),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                LinearProgressIndicator(
                    progress = { overall / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                )
            }
            items(downloads, key = { it.id }) { item ->
                DownloadRow(
                    item = item,
                    language = lang,
                    arabicDigits = arabicDigits,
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
            Text(
                pickLang(
                    lang,
                    "سور مختارة · $reciterName",
                    "Sourates audio individuelles · $reciterName",
                    "Featured audio surahs · $reciterName",
                    "Suras de audio destacadas · $reciterName"
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(featuredSurahs, key = { "cat_$it" }) { num ->
            val meta = QuranCatalog.surahByNumber(num) ?: return@items
            val surahTitle = formatLocalizedDigits(
                if (lang == AppLanguage.AR) "${meta.number}. ${meta.nameArabic}" else "${meta.number}. ${meta.nameLatin}",
                arabicDigits
            )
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
                        Text(surahTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            formatLocalizedDigits(
                                pickLang(lang, "${meta.ayahCount} آية", "${meta.ayahCount} versets · MP3", "${meta.ayahCount} ayahs · MP3", "${meta.ayahCount} aleyas · MP3"),
                                arabicDigits
                            ),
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
                        Text(pickLang(lang, "تحميل", "Audio", "Audio", "Audio"))
                    }
                }
            }
        }

        // ===== LOT 7: Authorized Sources & Licenses =====
        item {
            AuthorizedSourcesLicensesCard(lang = lang)
        }
    }
    }
}

@Composable
private fun AuthorizedSourcesLicensesCard(lang: AppLanguage) {
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    val sources = remember { SourceLicenseRegistry.lot7AuthorizedSources() }
    Surface(
        modifier = Modifier.fillMaxWidth().testTag("downloads_sources_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        pickLang(lang, "المصادر المعتمدة والتراخيص", "Sources autorisées & licences", "Authorized sources & licenses", "Fuentes autorizadas y licencias"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.testTag("downloads_sources_toggle")
                ) {
                    Text(
                        if (expanded) pickLang(lang, "إخفاء", "Masquer", "Hide", "Ocultar")
                        else pickLang(lang, "عرض", "Voir", "View", "Ver")
                    )
                }
            }
            Text(
                text = SourceLicenseRegistry.redistributionPrinciple(lang.code),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (expanded) {
                sources.forEach { src ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(src.localizedName(lang.code), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${src.status.label(lang.code)} · ${src.accessCategory.label(lang.code)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    src.localizedLicense(lang.code),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                val flags = buildString {
                                    append(
                                        if (src.allowOfflineCache) pickLang(lang, "حفظ محلي متاح", "Hors ligne OK", "Offline OK", "Offline OK")
                                        else pickLang(lang, "عبر الإنترنت فقط", "En ligne seul", "Online only", "Solo en línea")
                                    )
                                    append(" · ")
                                    append(
                                        if (src.allowRedistribution) pickLang(lang, "قابل لإعادة التوزيع", "Redistribuable", "Redistributable", "Redistribuible")
                                        else pickLang(lang, "دون إعادة توزيع", "Non redistribuable", "Not redistributable", "No redistribuible")
                                    )
                                }
                                Text(flags, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            }
                            if (src.officialUrl.startsWith("https://")) {
                                IconButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, src.officialUrl.toUri()))
                                        }
                                    }
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = pickLang(lang, "فتح الرابط الرسمي", "Ouvrir la source officielle", "Open official source", "Abrir fuente oficial")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadRow(
    item: DownloadItemEntity,
    language: AppLanguage,
    arabicDigits: Boolean,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
) {
    val localizedStatus = when (item.status) {
        "COMPLETED" -> pickLang(language, "مكتمل", "Terminé", "Completed", "Completado")
        "DOWNLOADING" -> pickLang(language, "جارٍ التحميل", "En cours", "Downloading", "Descargando")
        "QUEUED" -> pickLang(language, "في الانتظار", "En file", "Queued", "En cola")
        "PAUSED" -> pickLang(language, "متوقف مؤقتاً", "En pause", "Paused", "En pausa")
        "FAILED" -> pickLang(language, "خطأ", "Échec", "Failed", "Error")
        else -> pickLang(language, "قيد المتابعة", item.status, item.status, item.status)
    }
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
                    Text(formatLocalizedDigits(item.title, arabicDigits), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    val metaLine = buildString {
                        append(localizedStatus)
                        append(" · ")
                        append(formatLocalizedSize(item.downloadedBytes, language, arabicDigits))
                        if (item.language.isNotBlank()) {
                            append(" · ")
                            append(if (language == AppLanguage.AR && item.language.equals("ar", true)) "عربي" else item.language.uppercase())
                        }
                        if (!item.sha256.isNullOrBlank()) {
                            append(" · ")
                            append(pickLang(language, "بصمة سليمة", "Intégrité OK", "Integrity OK", "Integridad OK"))
                        }
                    }
                    Text(
                        metaLine,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!item.sha256.isNullOrBlank() && language != AppLanguage.AR) {
                        Text(
                            "SHA-256 (local): ${item.sha256.take(12)}…",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                when (item.status) {
                    "DOWNLOADING", "QUEUED" -> {
                        IconButton(onClick = onPause) { Icon(Icons.Filled.Pause, contentDescription = pickLang(language, "إيقاف مؤقت", "Pause", "Pause", "Pausa")) }
                        IconButton(onClick = onCancel) { Icon(Icons.Filled.Close, contentDescription = pickLang(language, "إلغاء", "Annuler", "Cancel", "Cancelar")) }
                    }
                    "PAUSED", "FAILED" -> {
                        IconButton(onClick = onResume) { Icon(Icons.Filled.PlayArrow, contentDescription = pickLang(language, "استئناف", "Reprendre", "Resume", "Reanudar")) }
                        IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = pickLang(language, "حذف", "Supprimer", "Delete", "Eliminar")) }
                    }
                    else -> {
                        IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = pickLang(language, "حذف", "Supprimer", "Delete", "Eliminar")) }
                    }
                }
            }
            if (item.status == "DOWNLOADING" || item.status == "QUEUED" || item.status == "PAUSED") {
                LinearProgressIndicator(
                    progress = { (item.progress / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(5.dp))
                )
            }
            if (item.errorMessage != null) {
                Text(item.errorMessage, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
