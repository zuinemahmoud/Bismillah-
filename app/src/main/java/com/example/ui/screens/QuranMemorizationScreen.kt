package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.catalog.IslamicCatalog
import com.example.data.local.SurahEntity
import com.example.domain.HifzMaskMode
import com.example.domain.HifzMasteryLevel
import com.example.domain.HifzReviewEntry
import com.example.domain.QuranReviewScheduler
import com.example.domain.ReviewQuality
import com.example.i18n.AppLanguage
import com.example.service.QuranRecordingManager
import com.example.ui.theme.LocalReadingVisuals

private fun pickStr(lang: AppLanguage, ar: String, fr: String, en: String): String = when (lang) {
    AppLanguage.AR -> ar
    AppLanguage.EN -> en
    AppLanguage.FR -> fr
}

/**
 * Guided Quran Memorization (Hifz) panel inspired functionally by Mahfaz al-Wahyayn:
 * Read -> Listen -> Repeat -> Mask/Reveal -> Optional private voice check -> Spaced repetition schedule.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuranHifzStudioPanel(
    surahs: List<SurahEntity>,
    activeSurahNumber: Int,
    sampleVerseArabic: String,
    lang: AppLanguage,
    reviewEntries: List<HifzReviewEntry>,
    repeatTarget: Int,
    repeatPauseSec: Int,
    onPlaySurah: (Int) -> Unit,
    onOpenSurah: (Int, Int) -> Unit,
    onUpdateRepeat: (target: Int, pauseSec: Int) -> Unit,
    onSaveReviewEntries: (List<HifzReviewEntry>) -> Unit,
) {
    val context = LocalContext.current
    val visuals = LocalReadingVisuals.current
    val langCode = lang.code
    val targetSurah = remember(surahs, activeSurahNumber) {
        surahs.find { it.number == activeSurahNumber } ?: surahs.firstOrNull()
    }
    val sessionKey = "surah_${targetSurah?.number ?: 1}_1"

    var maskMode by remember { mutableStateOf(HifzMaskMode.VISIBLE) }
    var tempReveal by remember { mutableStateOf(false) }
    var micStatus by remember { mutableStateOf<String?>(null) }

    val recorder = remember { QuranRecordingManager(context) }
    val isRecording by recorder.isRecording.collectAsState()
    val isPlayingRec by recorder.isPlaying.collectAsState()
    var hasRec by remember(sessionKey) { mutableStateOf(recorder.hasRecording(sessionKey)) }

    DisposableEffect(Unit) {
        onDispose { recorder.release() }
    }

    val audioPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val ok = recorder.startRecording(sessionKey)
            micStatus = if (ok) pickStr(lang, "جاري التسجيل محليًا...", "Enregistrement privé actif...", "Private recording active...")
            else pickStr(lang, "تعذر تشغيل الميكروفون", "Impossible de démarrer l'enregistrement", "Unable to start recording")
        } else {
            micStatus = pickStr(lang, "تم رفض إذن الميكروفون", "Permission microphone refusée", "Microphone permission denied")
        }
    }

    val displayedText = remember(sampleVerseArabic, maskMode, tempReveal) {
        QuranReviewScheduler.maskArabicVerse(sampleVerseArabic, maskMode, tempReveal)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Active Surah + Step Guide Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = pickStr(
                        lang,
                        "الحفظ الموجّه · خطوات ثابتة",
                        "Hifz guidé · Méthode en 6 étapes",
                        "Guided Hifz · 6-step method"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = pickStr(
                        lang,
                        "اقرأ ← استمع ← كرر ← أخفِ الكلمات ← سجّل صوتك اختياريًا ← قيّم ثبات الحفظ.",
                        "Lire → Écouter → Répéter → Masquer → S'enregistrer (optionnel) → Planifier la révision.",
                        "Read → Listen → Repeat → Mask words → Optional record → Schedule review."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                )
                targetSurah?.let { s ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (lang == AppLanguage.AR) "${s.nameArabic} · ${s.ayahCount} آيات"
                            else "${s.nameLatin} · ${s.ayahCount} v.",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { onOpenSurah(s.number, 1) },
                                modifier = Modifier.testTag("hifz_open_surah")
                            ) {
                                Text(pickStr(lang, "فتح السورة", "Ouvrir", "Open"))
                            }
                            Button(
                                onClick = { onPlaySurah(s.number) },
                                modifier = Modifier.testTag("hifz_listen_surah")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(pickStr(lang, "استماع", "Écouter", "Listen"))
                            }
                        }
                    }
                }
            }
        }

        // Pedagogical Masking & Reveal Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = visuals.mushafPaper,
            border = BorderStroke(1.dp, visuals.mushafBorder.copy(alpha = 0.55f))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = pickStr(lang, "نمط الإخفاء للتدريب", "Mode de masquage", "Masking practice mode"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    HifzMaskMode.entries.forEach { mode ->
                        FilterChip(
                            selected = maskMode == mode,
                            onClick = {
                                maskMode = mode
                                tempReveal = false
                            },
                            label = { Text(mode.label(langCode), style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("hifz_mask_${mode.key}")
                        )
                    }
                }
                Text(
                    text = displayedText,
                    fontFamily = visuals.arabicFontChoice.toFontFamily(),
                    fontSize = (visuals.arabicFontSizeSp * 0.92f).coerceIn(22f, 34f).sp,
                    lineHeight = (visuals.arabicFontSizeSp * 1.8f).sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
                if (maskMode != HifzMaskMode.VISIBLE) {
                    OutlinedButton(
                        onClick = { tempReveal = !tempReveal },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Icon(
                            if (tempReveal) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (tempReveal) pickStr(lang, "إخفاء مجددًا", "Masquer", "Hide again")
                            else pickStr(lang, "إظهار مؤقت", "Révéler temporairement", "Reveal briefly")
                        )
                    }
                }
            }
        }

        // Repeat & Pause Controls
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = pickStr(lang, "إعدادات التكرار والوقفة", "Répétition & pause", "Repeat & pause"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                val repeatOptions = listOf(1, 3, 5, 10, 20, 0) // 0 = infinite
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeatOptions.forEach { count ->
                        FilterChip(
                            selected = repeatTarget == count,
                            onClick = { onUpdateRepeat(count, repeatPauseSec) },
                            label = { Text(if (count == 0) "∞" else "${count}x") }
                        )
                    }
                }
                val pauseOptions = listOf(0, 2, 4, 6, 10)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    pauseOptions.forEach { sec ->
                        FilterChip(
                            selected = repeatPauseSec == sec,
                            onClick = { onUpdateRepeat(repeatTarget, sec) },
                            label = {
                                Text(
                                    if (sec == 0) pickStr(lang, "دون وقفة", "Sans pause", "No pause")
                                    else "${sec}s"
                                )
                            }
                        )
                    }
                }
            }
        }

        // Optional Private Voice Recording Check
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = pickStr(
                        lang,
                        "التسجيل الصوتي الاختياري (خصوصي على جهازك)",
                        "Enregistrement vocal optionnel (stocké localement)",
                        "Optional voice check (private on device)"
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            if (isRecording) {
                                val f = recorder.stopRecording()
                                hasRec = f != null
                                micStatus = if (hasRec) pickStr(lang, "تم حفظ التسجيل محليًا", "Enregistrement sauvegardé", "Recording saved privately") else null
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    val ok = recorder.startRecording(sessionKey)
                                    micStatus = if (ok) pickStr(lang, "جاري التسجيل...", "Enregistrement...", "Recording...") else null
                                } else {
                                    audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        colors = if (isRecording) ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        else ButtonDefaults.buttonColors(),
                        modifier = Modifier.testTag("hifz_record_btn")
                    ) {
                        Icon(
                            if (isRecording) Icons.Filled.Stop else Icons.Filled.Mic,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (isRecording) pickStr(lang, "إيقاف", "Arrêter", "Stop")
                            else pickStr(lang, "تسجيل", "Enregistrer", "Record")
                        )
                    }
                    if (hasRec) {
                        OutlinedButton(onClick = {
                            if (isPlayingRec) recorder.stopPlayback()
                            else recorder.playRecording(sessionKey)
                        }) {
                            Icon(
                                if (isPlayingRec) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(if (isPlayingRec) pickStr(lang, "إيقاف", "Stop", "Stop") else pickStr(lang, "سماع", "Écouter", "Replay"))
                        }
                        IconButton(onClick = {
                            recorder.deleteRecording(sessionKey)
                            hasRec = false
                            micStatus = pickStr(lang, "تم حذف التسجيل", "Enregistrement supprimé", "Recording deleted")
                        }) {
                            Icon(Icons.Filled.Delete, contentDescription = pickStr(lang, "حذف", "Supprimer", "Delete"))
                        }
                    }
                }
                micStatus?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Self-evaluation to schedule spaced repetition
        if (targetSurah != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = pickStr(
                            lang,
                            "جدولة المراجعة المتباعدة (J+1 / J+3 / J+7 / J+14 / J+30)",
                            "Planifier la révision espacée (J+1 / J+3 / J+7 / J+14 / J+30)",
                            "Schedule spaced review (D+1 / D+3 / D+7 / D+14 / D+30)"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReviewQuality.entries.forEach { q ->
                            OutlinedButton(
                                onClick = {
                                    val key = "surah:${targetSurah.number}"
                                    val existing = reviewEntries.find { it.key == key }
                                        ?: HifzReviewEntry(
                                            key = key,
                                            surah = targetSurah.number,
                                            ayahStart = 1,
                                            ayahEnd = targetSurah.ayahCount,
                                            titleAr = targetSurah.nameArabic,
                                            titleLatin = targetSurah.nameLatin,
                                            hasRecording = hasRec,
                                        )
                                    val updated = QuranReviewScheduler.scheduleNext(existing.copy(hasRecording = hasRec), q)
                                    val nextList = reviewEntries.filterNot { it.key == key } + updated
                                    onSaveReviewEntries(nextList)
                                },
                                modifier = Modifier.weight(1f).testTag("hifz_grade_${q.key}")
                            ) {
                                Text(q.label(langCode), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuranReviewDashboardPanel(
    reviewEntries: List<HifzReviewEntry>,
    pagesReadToday: Int,
    totalPagesRead: Int,
    lang: AppLanguage,
    onOpenSurah: (Int, Int) -> Unit,
    onGradeEntry: (HifzReviewEntry, ReviewQuality) -> Unit,
) {
    val langCode = lang.code
    val due = remember(reviewEntries) { QuranReviewScheduler.dueEntries(reviewEntries) }
    val masteredCount = reviewEntries.count { it.mastery == HifzMasteryLevel.MASTERED }
    val learningCount = reviewEntries.count { it.mastery == HifzMasteryLevel.LEARNING }
    val reviewingCount = reviewEntries.count { it.mastery == HifzMasteryLevel.REVIEWING }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Honest progress summary (Read != Memorized)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = pickStr(lang, "لوحة المتابعة الهادئة", "Tableau de progression serein", "Calm progress overview"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatMiniTile(pickStr(lang, "صفحات اليوم", "Pages aujourd'hui", "Pages today"), pagesReadToday.toString(), Modifier.weight(1f))
                    StatMiniTile(pickStr(lang, "قراءة إجمالية", "Total lu", "Total read"), totalPagesRead.toString(), Modifier.weight(1f))
                    StatMiniTile(pickStr(lang, "قيد الحفظ", "En cours", "Learning"), learningCount.toString(), Modifier.weight(1f))
                    StatMiniTile(pickStr(lang, "مُتقَن", "Consolidé", "Mastered"), masteredCount.toString(), Modifier.weight(1f))
                }
                Text(
                    text = pickStr(
                        lang,
                        "القراءة لا تُحتسب تلقائيًا كحفظ. ($reviewingCount سورة قيد المراجعة الدورية)",
                        "La lecture n'est jamais comptée comme mémorisée. ($reviewingCount en révision espacée)",
                        "Reading is never counted as memorized. ($reviewingCount in spaced review)"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (due.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (reviewEntries.isEmpty()) pickStr(
                            lang,
                            "ابدأ من قسم «الحفظ» لتسجيل أول مقطع في جدول المراجعة.",
                            "Commencez dans l'onglet Hifz pour planifier votre première révision.",
                            "Start in the Hifz tab to schedule your first review."
                        ) else pickStr(
                            lang,
                            "أحسنت! لا توجد مراجعات مستحقة حاليًا.",
                            "Aucune révision en attente pour le moment.",
                            "No reviews due right now."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            due.forEach { entry ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (lang == AppLanguage.AR) entry.titleAr else entry.titleLatin,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${entry.mastery.label(langCode)} · ${entry.reviewCount}×",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(onClick = { onOpenSurah(entry.surah, entry.ayahStart) }) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(pickStr(lang, "مراجعة", "Réviser", "Review"))
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ReviewQuality.entries.forEach { q ->
                                OutlinedButton(
                                    onClick = { onGradeEntry(entry, q) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(q.label(langCode), style = MaterialTheme.typography.labelSmall, maxLines = 1)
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
private fun StatMiniTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
fun QuranReflectionAndTajwidPanel(lang: AppLanguage, activeRiwayaId: String) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = pickStr(
                        lang,
                        "أمانة علمية حول التجويد والروايات",
                        "Transparence Tajwid & Riwayat",
                        "Tajwid & Riwayat transparency"
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = pickStr(
                        lang,
                        "الرواية النشطة: ${if (activeRiwayaId == "warsh") "ورش عن نافع" else activeRiwayaId}. ترقيم صفحات 604 خاص بمصحف حفص فقط ولا يُطبّق على ورش أو قالون. تلوين التجويد أداة تعليمية وليس بديلاً عن مصحف معتمد أو شيخ متقن.",
                        "Riwaya active : $activeRiwayaId. La pagination 604 pages est propre à Hafs et n'est jamais appliquée à Warsh ni Qaloun. Les couleurs de Tajwid sont une aide pédagogique, non un Mushaf certifié.",
                        "Active Riwaya: $activeRiwayaId. The 604-page numbering applies strictly to Hafs and is never applied to Warsh or Qaloun. Tajwid coloring is a pedagogical aid, not a certified Mushaf annotation."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }

        IslamicCatalog.tajwidRules.forEach { rule ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(Color(rule.colorHex))
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = when (lang) {
                                AppLanguage.AR -> rule.nameAr
                                AppLanguage.EN -> rule.nameEn
                                AppLanguage.FR -> rule.nameFr
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when (lang) {
                                AppLanguage.AR -> rule.descAr
                                AppLanguage.EN -> rule.descEn
                                AppLanguage.FR -> rule.descFr
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = rule.exampleAr,
                            fontSize = 18.sp,
                            color = Color(rule.colorHex),
                            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl)
                        )
                    }
                }
            }
        }
    }
}
