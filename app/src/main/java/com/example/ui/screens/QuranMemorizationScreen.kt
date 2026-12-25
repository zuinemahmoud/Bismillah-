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
import com.example.data.catalog.RiwayaCatalog
import com.example.data.local.SurahEntity
import com.example.domain.HifzMaskMode
import com.example.domain.HifzMasteryLevel
import com.example.domain.HifzReviewEntry
import com.example.domain.QuranReviewScheduler
import com.example.domain.ReviewQuality
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.service.QuranRecordingManager
import com.example.ui.components.formatLocalizedDigits
import com.example.ui.theme.LocalReadingVisuals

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
    arabicDigits: Boolean = lang == AppLanguage.AR,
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
            micStatus = if (ok) pickLang(lang, "جاري التسجيل محليًا...", "Enregistrement privé actif...", "Private recording active...", "Grabación privada activa...")
            else pickLang(lang, "تعذر تشغيل الميكروفون", "Impossible de démarrer l'enregistrement", "Unable to start recording", "No se pudo iniciar la grabación")
        } else {
            micStatus = pickLang(lang, "تم رفض إذن الميكروفون", "Permission microphone refusée", "Microphone permission denied", "Permiso de micrófono denegado")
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
                    text = pickLang(
                        lang,
                        "الحفظ الموجّه · خطوات ثابتة",
                        "Hifz guidé · Méthode en 6 étapes",
                        "Guided Hifz · 6-step method",
                        "Hifz guiado · Método en 6 pasos"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = pickLang(
                        lang,
                        "اقرأ ← استمع ← كرر ← أخفِ الكلمات ← سجّل صوتك اختياريًا ← قيّم ثبات الحفظ.",
                        "Lire → Écouter → Répéter → Masquer → S'enregistrer (optionnel) → Planifier la révision.",
                        "Read → Listen → Repeat → Mask words → Optional record → Schedule review.",
                        "Leer → Escuchar → Repetir → Ocultar palabras → Grabar (opcional) → Programar repaso."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                )
                targetSurah?.let { s ->
                    val ayahsDisp = formatLocalizedDigits(s.ayahCount.toString(), arabicDigits)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (lang == AppLanguage.AR) "${s.nameArabic} · $ayahsDisp آية"
                            else "${s.nameLatin} · $ayahsDisp ${pickLang(lang, "آية", "v.", "v.", "v.")}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { onOpenSurah(s.number, 1) },
                                modifier = Modifier.testTag("hifz_open_surah")
                            ) {
                                Text(pickLang(lang, "فتح السورة", "Ouvrir", "Open", "Abrir"))
                            }
                            Button(
                                onClick = { onPlaySurah(s.number) },
                                modifier = Modifier.testTag("hifz_listen_surah")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(pickLang(lang, "استماع", "Écouter", "Listen", "Escuchar"))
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
                    text = pickLang(lang, "نمط الإخفاء للتدريب", "Mode de masquage", "Masking practice mode", "Modo de ocultación"),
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
                            if (tempReveal) pickLang(lang, "إخفاء مجددًا", "Masquer", "Hide again", "Ocultar")
                            else pickLang(lang, "إظهار مؤقت", "Révéler temporairement", "Reveal briefly", "Mostrar brevemente")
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
                    text = pickLang(lang, "إعدادات التكرار والوقفة", "Répétition & pause", "Repeat & pause", "Repetición y pausa"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                val repeatOptions = listOf(1, 3, 5, 10, 20, 0) // 0 = infinite
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeatOptions.forEach { count ->
                        val cDisp = formatLocalizedDigits(count.toString(), arabicDigits)
                        FilterChip(
                            selected = repeatTarget == count,
                            onClick = { onUpdateRepeat(count, repeatPauseSec) },
                            label = {
                                Text(
                                    if (count == 0) pickLang(lang, "بلا حد", "∞", "∞", "∞")
                                    else pickLang(lang, "$cDisp مرات", "${cDisp}×", "${cDisp}×", "${cDisp}×")
                                )
                            }
                        )
                    }
                }
                val pauseOptions = listOf(0, 2, 4, 6, 10)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    pauseOptions.forEach { sec ->
                        val sDisp = formatLocalizedDigits(sec.toString(), arabicDigits)
                        FilterChip(
                            selected = repeatPauseSec == sec,
                            onClick = { onUpdateRepeat(repeatTarget, sec) },
                            label = {
                                Text(
                                    if (sec == 0) pickLang(lang, "دون وقفة", "Sans pause", "No pause", "Sin pausa")
                                    else pickLang(lang, "$sDisp ث", "${sDisp}s", "${sDisp}s", "${sDisp}s")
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
                    text = pickLang(
                        lang,
                        "التسجيل الصوتي الاختياري (خصوصي على جهازك)",
                        "Enregistrement vocal optionnel (stocké localement)",
                        "Optional voice check (private on device)",
                        "Grabación de voz opcional (privada en el dispositivo)"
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
                                micStatus = if (hasRec) pickLang(lang, "تم حفظ التسجيل محليًا", "Enregistrement sauvegardé", "Recording saved privately", "Grabación guardada") else null
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    val ok = recorder.startRecording(sessionKey)
                                    micStatus = if (ok) pickLang(lang, "جاري التسجيل...", "Enregistrement...", "Recording...", "Grabando...") else null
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
                            if (isRecording) pickLang(lang, "إيقاف", "Arrêter", "Stop", "Detener")
                            else pickLang(lang, "تسجيل", "Enregistrer", "Record", "Grabar")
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
                            Text(if (isPlayingRec) pickLang(lang, "إيقاف", "Stop", "Stop", "Detener") else pickLang(lang, "سماع", "Écouter", "Replay", "Escuchar"))
                        }
                        IconButton(onClick = {
                            recorder.deleteRecording(sessionKey)
                            hasRec = false
                            micStatus = pickLang(lang, "تم حذف التسجيل", "Enregistrement supprimé", "Recording deleted", "Grabación eliminada")
                        }) {
                            Icon(Icons.Filled.Delete, contentDescription = pickLang(lang, "حذف", "Supprimer", "Delete", "Eliminar"))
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
                    val d1 = formatLocalizedDigits("1", arabicDigits)
                    val d3 = formatLocalizedDigits("3", arabicDigits)
                    val d7 = formatLocalizedDigits("7", arabicDigits)
                    val d14 = formatLocalizedDigits("14", arabicDigits)
                    val d30 = formatLocalizedDigits("30", arabicDigits)
                    Text(
                        text = pickLang(
                            lang,
                            "جدولة المراجعة المتباعدة (بعد $d1 / $d3 / $d7 / $d14 / $d30 يوماً)",
                            "Planifier la révision espacée (J+$d1 / J+$d3 / J+$d7 / J+$d14 / J+$d30)",
                            "Schedule spaced review (D+$d1 / D+$d3 / D+$d7 / D+$d14 / D+$d30)",
                            "Programar repaso espaciado (D+$d1 / D+$d3 / D+$d7 / D+$d14 / D+$d30)"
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
    arabicDigits: Boolean = lang == AppLanguage.AR,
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
                    text = pickLang(lang, "لوحة المتابعة الهادئة", "Tableau de progression serein", "Calm progress overview", "Panel de progreso"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatMiniTile(pickLang(lang, "صفحات اليوم", "Pages aujourd'hui", "Pages today", "Páginas hoy"), formatLocalizedDigits(pagesReadToday.toString(), arabicDigits), Modifier.weight(1f))
                    StatMiniTile(pickLang(lang, "قراءة إجمالية", "Total lu", "Total read", "Total leído"), formatLocalizedDigits(totalPagesRead.toString(), arabicDigits), Modifier.weight(1f))
                    StatMiniTile(pickLang(lang, "قيد الحفظ", "En cours", "Learning", "Aprendiendo"), formatLocalizedDigits(learningCount.toString(), arabicDigits), Modifier.weight(1f))
                    StatMiniTile(pickLang(lang, "مُتقَن", "Consolidé", "Mastered", "Dominado"), formatLocalizedDigits(masteredCount.toString(), arabicDigits), Modifier.weight(1f))
                }
                val revCountDisp = formatLocalizedDigits(reviewingCount.toString(), arabicDigits)
                Text(
                    text = pickLang(
                        lang,
                        "القراءة لا تُحتسب تلقائيًا كحفظ. ($revCountDisp سورة قيد المراجعة الدورية)",
                        "La lecture n'est jamais comptée comme mémorisée. ($revCountDisp en révision espacée)",
                        "Reading is never counted as memorized. ($revCountDisp in spaced review)",
                        "La lectura no se cuenta como memorizada. ($revCountDisp en repaso espaciado)"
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
                        text = if (reviewEntries.isEmpty()) pickLang(
                            lang,
                            "ابدأ من قسم «الحفظ» لتسجيل أول مقطع في جدول المراجعة.",
                            "Commencez dans l'onglet Hifz pour planifier votre première révision.",
                            "Start in the Hifz tab to schedule your first review.",
                            "Comienza en Hifz para programar tu primer repaso."
                        ) else pickLang(
                            lang,
                            "أحسنت! لا توجد مراجعات مستحقة حاليًا.",
                            "Aucune révision en attente pour le moment.",
                            "No reviews due right now.",
                            "No hay repasos pendientes ahora."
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
                                    text = "${entry.mastery.label(langCode)} · ${formatLocalizedDigits(entry.reviewCount.toString(), arabicDigits)}×",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(onClick = { onOpenSurah(entry.surah, entry.ayahStart) }) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(pickLang(lang, "مراجعة", "Réviser", "Review", "Repasar"))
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
    val activeRiwaya = remember(activeRiwayaId) { RiwayaCatalog.byId(activeRiwayaId) }
    val riwayaName = activeRiwaya.name(lang)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = pickLang(
                        lang,
                        "أمانة علمية حول التجويد والروايات",
                        "Transparence Tajwid & Riwayat",
                        "Tajwid & Riwayat transparency",
                        "Transparencia en Taywid y Riwayat"
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = pickLang(
                        lang,
                        "الرواية النشطة: ${activeRiwaya.nameAr}. ترقيم الصفحات المعتاد خاص بمصحف حفص فقط ولا يُطبّق على ورش أو قالون. تلوين التجويد أداة تعليمية مساعدة وليس بديلاً عن مصحف معتمد أو شيخ متقن.",
                        "Riwaya active : $riwayaName. La pagination 604 pages est propre à Hafs et n'est jamais appliquée à Warsh ni Qaloun. Les couleurs de Tajwid sont une aide pédagogique, non un Mushaf certifié.",
                        "Active Riwaya: $riwayaName. The 604-page numbering applies strictly to Hafs and is never applied to Warsh or Qaloun. Tajwid coloring is a pedagogical aid, not a certified Mushaf annotation.",
                        "Riwaya activa: $riwayaName. La paginación de 604 páginas es exclusiva de Hafs. Los colores de Taywid son una ayuda educativa, no un Mushaf certificado."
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
                                AppLanguage.EN, AppLanguage.ES -> rule.nameEn
                                AppLanguage.FR -> rule.nameFr
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when (lang) {
                                AppLanguage.AR -> rule.descAr
                                AppLanguage.EN, AppLanguage.ES -> rule.descEn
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
