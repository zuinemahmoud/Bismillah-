package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.QuranCatalog
import com.example.data.local.BookmarkEntity
import com.example.data.local.NoteEntity
import com.example.data.local.ReadingHistoryEntity
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.convertDigits
import com.example.i18n.pickLang
import com.example.ui.components.formatLocalizedDigits
import com.example.ui.theme.AmiriFontFamily
import java.text.DateFormat
import java.util.Date
import java.util.Locale

/**
 * El-Mohafez inspired 2-tab Index Sheet ("قائمة السور" | "الجزء") for direct Mushaf navigation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ElMohafezIndexSheet(
    settings: UserSettings,
    currentSurahNumber: Int,
    onSelectSurah: (surahNumber: Int, startPage: Int) -> Unit,
    onSelectJuz: (juzNumber: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Surahs, 1 = Juz
    var search by remember { mutableStateOf("") }

    val surahs = remember(search) {
        val raw = search.trim()
        val q = convertDigits(raw, false).lowercase()
        if (q.isBlank()) QuranCatalog.allSurahs
        else QuranCatalog.allSurahs.filter {
            it.nameArabic.contains(raw) ||
                it.nameLatin.lowercase().contains(q) ||
                it.number.toString() == q
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 380.dp, max = 600.dp)
                .padding(horizontal = 16.dp)
        ) {
            // Top segmented tabs ("قائمة السور" | "الجزء")
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val s114 = formatLocalizedDigits("114", arabicDigits)
                    val s30 = formatLocalizedDigits("30", arabicDigits)
                    listOf(
                        0 to pickLang(lang, "قائمة السور ($s114)", "Sourates ($s114)", "Surahs ($s114)", "Suras ($s114)"),
                        1 to pickLang(lang, "الأجزاء ($s30)", "Juz ($s30)", "Juz ($s30)", "Yuz ($s30)")
                    ).forEach { (idx, title) ->
                        val active = selectedTab == idx
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTab = idx }
                                .testTag("index_tab_$idx"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            border = if (active) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    placeholder = {
                        Text(pickLang(lang, "ابحث عن سورة أو رقمها...", "Rechercher une sourate...", "Search surah...", "Buscar una sura..."))
                    }
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(surahs, key = { it.number }) { sMeta ->
                        val active = sMeta.number == currentSurahNumber
                        val pTxt = formatLocalizedDigits(sMeta.startPage.toString(), arabicDigits)
                        val aTxt = formatLocalizedDigits(sMeta.ayahCount.toString(), arabicDigits)
                        val jTxt = formatLocalizedDigits(sMeta.startJuz.toString(), arabicDigits)
                        val nTxt = formatLocalizedDigits(sMeta.number.toString(), arabicDigits)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectSurah(sMeta.number, sMeta.startPage) }
                                .testTag("index_surah_${sMeta.number}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                if (active) 1.2.dp else 0.5.dp,
                                if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (active) MaterialTheme.colorScheme.secondary
                                            else MaterialTheme.colorScheme.surfaceContainerHigh
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = nTxt,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (lang == AppLanguage.AR) sMeta.nameArabic else "${sMeta.nameArabic} · ${sMeta.nameLatin}",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = pickLang(
                                            lang,
                                            "صفحة $pTxt | الآيات $aTxt",
                                            "Page $pTxt | $aTxt versets",
                                            "Page $pTxt | $aTxt verses",
                                            "Página $pTxt | $aTxt aleyas"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = pickLang(lang, "جزء $jTxt", "Juz $jTxt", "Juz $jTxt", "Yuz $jTxt"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            } else {
                Spacer(Modifier.height(10.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items((1..30).toList(), key = { "idx_juz_$it" }) { juz ->
                        val startSurah = QuranCatalog.allSurahs.firstOrNull { it.startJuz >= juz } ?: QuranCatalog.allSurahs.last()
                        val jTxt = formatLocalizedDigits(juz.toString(), arabicDigits)
                        val h1Txt = formatLocalizedDigits((juz * 2 - 1).toString(), arabicDigits)
                        val h2Txt = formatLocalizedDigits((juz * 2).toString(), arabicDigits)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectJuz(juz) }
                                .testTag("index_juz_$juz"),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = pickLang(lang, "الجزء $jTxt", "Juz $jTxt", "Juz $jTxt", "Yuz $jTxt"),
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = pickLang(
                                            lang,
                                            "الحزب $h1Txt – $h2Txt · ${startSurah.nameArabic}",
                                            "Hizb $h1Txt–$h2Txt · ${startSurah.nameLatin}",
                                            "Hizb $h1Txt–$h2Txt · ${startSurah.nameLatin}",
                                            "Hizb $h1Txt–$h2Txt · ${startSurah.nameLatin}"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * El-Mohafez inspired 4-tab User Log Sheet ("سجل المستخدم"):
 * المفضلة | الملاحظات | الفواصل | السجل
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ElMohafezUserLogSheet(
    settings: UserSettings,
    bookmarks: List<BookmarkEntity>,
    notes: List<NoteEntity>,
    history: List<ReadingHistoryEntity>,
    onJumpToSurahAyah: (surahNumber: Int, ayahNumber: Int, page: Int?) -> Unit,
    onDeleteBookmark: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onDeleteNote: (noteId: Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    var tab by remember { mutableIntStateOf(0) } // 0=Bookmarks, 1=Notes, 2=Separators, 3=History

    val tabs = listOf(
        0 to pickLang(lang, "المفضلة", "Favoris", "Bookmarks", "Favoritos"),
        1 to pickLang(lang, "الملاحظات", "Notes", "Notes", "Notas"),
        2 to pickLang(lang, "الفواصل", "Marque-pages", "Separators", "Separadores"),
        3 to pickLang(lang, "السجل", "Historique", "History", "Historial")
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 380.dp, max = 580.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = pickLang(lang, "سجل المستخدم", "Journal de lecture", "User Log", "Registro de lectura"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                tabs.forEach { (idx, label) ->
                    FilterChip(
                        selected = tab == idx,
                        onClick = { tab = idx },
                        label = { Text(label) },
                        modifier = Modifier.testTag("user_log_tab_$idx")
                    )
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                when (tab) {
                    0 -> {
                        if (bookmarks.isEmpty()) {
                            item {
                                Text(
                                    text = pickLang(
                                        lang,
                                        "لا توجد آيات مفضلة بعد. اضغط على أي آية لإضافتها.",
                                        "Aucun verset favori pour le moment.",
                                        "No bookmarked verses yet.",
                                        "Sin aleyas favoritas por ahora."
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            items(bookmarks, key = { "log_bm_${it.surahNumber}_${it.ayahNumber}" }) { bm ->
                                val meta = QuranCatalog.surahByNumber(bm.surahNumber)
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onJumpToSurahAyah(bm.surahNumber, bm.ayahNumber, meta?.startPage) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFD4A024))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (lang == AppLanguage.AR) "سورة ${meta?.nameArabic ?: ""}" else "${meta?.nameArabic ?: ""} · ${meta?.nameLatin ?: ""}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFD4A024)
                                            )
                                            val refSub = formatLocalizedDigits("${bm.surahNumber}:${bm.ayahNumber}", arabicDigits)
                                            Text(
                                                text = if (lang == AppLanguage.AR) refSub else bm.label.ifBlank { refSub },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer
                                        ) {
                                            Text(
                                                text = "﴿${formatLocalizedDigits(bm.ayahNumber.toString(), arabicDigits)}﴾",
                                                fontFamily = AmiriFontFamily,
                                                fontSize = 15.sp,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        IconButton(onClick = { onDeleteBookmark(bm.surahNumber, bm.ayahNumber) }) {
                                            Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        if (notes.isEmpty()) {
                            item {
                                Text(
                                    text = pickLang(lang, "لا توجد ملاحظات مسجلة بعد.", "Aucune note enregistrée.", "No notes recorded yet.", "Sin notas registradas."),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            items(notes, key = { "log_note_${it.id}" }) { n ->
                                val meta = QuranCatalog.surahByNumber(n.surahNumber)
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onJumpToSurahAyah(n.surahNumber, n.ayahNumber, meta?.startPage) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(Icons.Filled.EditNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${meta?.nameArabic ?: ""} (${formatLocalizedDigits("${n.surahNumber}:${n.ayahNumber}", arabicDigits)})",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(n.text, style = MaterialTheme.typography.bodySmall)
                                        }
                                        IconButton(onClick = { onDeleteNote(n.id) }) {
                                            Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // Current active Mushaf separator ("فاصل القراءة الحالي") + distinct last pages
                        val activeSurah = QuranCatalog.surahByNumber(settings.lastSurah)
                        val pStr = formatLocalizedDigits(settings.lastPage.toString(), arabicDigits)
                        item {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onJumpToSurahAyah(settings.lastSurah, settings.lastAyah, settings.lastPage) },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, Color(0xFFB71C1C).copy(alpha = 0.7f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(Icons.Filled.Bookmark, contentDescription = null, tint = Color(0xFFD32F2F))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = pickLang(lang, "الفاصل الحالي · صفحة $pStr", "Signet actuel · Page $pStr", "Active Separator · Page $pStr", "Separador activo · Página $pStr"),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFE53935)
                                        )
                                        Text(
                                            text = "${activeSurah?.nameArabic ?: ""} · ${pickLang(lang, "الآية", "Verset", "Ayah", "Aleya")} ${formatLocalizedDigits(settings.lastAyah.toString(), arabicDigits)}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = "﴿${formatLocalizedDigits(settings.lastAyah.toString(), arabicDigits)}﴾",
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 15.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                        items(history.distinctBy { it.page }.take(15), key = { "sep_${it.id}" }) { h ->
                            val meta = QuranCatalog.surahByNumber(h.surahNumber)
                            val hp = formatLocalizedDigits(h.page.toString(), arabicDigits)
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onJumpToSurahAyah(h.surahNumber, h.ayahNumber, h.page) },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = pickLang(lang, "صفحة $hp · ${meta?.nameArabic ?: ""}", "Page $hp · ${meta?.nameLatin ?: ""}", "Page $hp · ${meta?.nameLatin ?: ""}", "Página $hp · ${meta?.nameLatin ?: ""}"),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                }
                            }
                        }
                    }

                    else -> {
                        if (history.isEmpty()) {
                            item {
                                Text(
                                    text = pickLang(lang, "سجل التلاوة فارغ حاليًا.", "Historique de lecture vide.", "Reading history is empty.", "Historial de lectura vacío."),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            items(history.take(30), key = { "hist_${it.id}" }) { h ->
                                val meta = QuranCatalog.surahByNumber(h.surahNumber)
                                val timeStr = remember(h.timestamp, lang, arabicDigits) {
                                    val loc = Locale.forLanguageTag(lang.code)
                                    formatLocalizedDigits(DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, loc).format(Date(h.timestamp)), arabicDigits)
                                }
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onJumpToSurahAyah(h.surahNumber, h.ayahNumber, h.page) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${meta?.nameArabic ?: ""} · ${pickLang(lang, "صفحة", "Page", "Page", "Página")} ${formatLocalizedDigits(h.page.toString(), arabicDigits)}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(timeStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * El-Mohafez Quick Navigation Menu ("القائمة الرئيسية") inside the Quran Reader.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ElMohafezMainMenuSheet(
    settings: UserSettings,
    onOpenQuranHub: () -> Unit,
    onOpenRiwayaSheet: () -> Unit,
    onOpenTafsirStudy: () -> Unit,
    onNavigateRoute: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = settings.language
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = pickLang(lang, "القائمة الرئيسية", "Menu principal", "Main Menu", "Menú principal"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            MenuSheetRow(Icons.AutoMirrored.Filled.MenuBook, pickLang(lang, "فهرس القرآن والختمة", "Index Coran & Khatma", "Quran Index & Khatma", "Índice del Corán y Jatma")) {
                onDismiss()
                onOpenQuranHub()
            }
            MenuSheetRow(Icons.AutoMirrored.Filled.MenuBook, pickLang(lang, "المصاحف والروايات", "Riwāyāt & Éditions", "Mushaf & Riwayat", "Mushaf y Riwayat")) {
                onDismiss()
                onOpenRiwayaSheet()
            }
            MenuSheetRow(Icons.AutoMirrored.Filled.MenuBook, pickLang(lang, "تفاسير وأسباب النزول", "Tafsir & Révélation", "Tafsir & Study", "Tafsir y Revelación")) {
                onDismiss()
                onOpenTafsirStudy()
            }
            MenuSheetRow(Icons.Filled.LocalLibrary, pickLang(lang, "الأحاديث والمكتبة", "Hadiths & Bibliothèque", "Hadith & Library", "Hadices y Biblioteca")) {
                onDismiss()
                onNavigateRoute("library")
            }
            MenuSheetRow(Icons.Filled.CloudDownload, pickLang(lang, "إدارة التحميلات", "Téléchargements", "Download Manager", "Descargas")) {
                onDismiss()
                onNavigateRoute("downloads")
            }
            MenuSheetRow(Icons.Filled.Settings, pickLang(lang, "الإعدادات والمظهر", "Paramètres & Thèmes", "Settings & Themes", "Ajustes y Temas")) {
                onDismiss()
                onNavigateRoute("settings")
            }
            MenuSheetRow(Icons.Filled.Language, pickLang(lang, "اللغة: ${lang.nativeName}", "Langue : ${lang.nativeName}", "Language: ${lang.nativeName}", "Idioma: ${lang.nativeName}")) {
                onDismiss()
                onNavigateRoute("settings")
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text(
                text = pickLang(
                    lang,
                    "بِسْمِ اللَّهِ — مصحفك وأذكارك اليومية",
                    "Bismillah — Compagnon coranique quotidien",
                    "Bismillah — Daily Quran companion",
                    "Bismillah — Compañero coránico diario",
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
    }
}

@Composable
private fun MenuSheetRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
        }
    }
}
