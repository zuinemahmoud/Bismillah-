package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.catalog.MatnEntry
import com.example.data.catalog.MutunCatalog
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.service.QuranRecordingManager
import com.example.ui.components.MadinahMushafColors
import com.example.ui.components.drawMinimalistDiamond
import com.example.ui.components.formatLocalizedDigits
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFamily

/**
 * 3-column emerald-green & embossed antique-gold hardcover book shelf for Classical Scientific Texts
 * (المتون العلمية), inspired directly by Screenshot 8.
 */
fun LazyListScope.mutunShelfItems(
    settings: UserSettings,
    searchQuery: String,
    onSelectMatn: (MatnEntry) -> Unit,
) {
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals || lang == AppLanguage.AR
    val q = searchQuery.trim().lowercase()
    val filtered = MutunCatalog.allMutun.filter { m ->
        q.isBlank() ||
            m.titleAr.contains(searchQuery.trim()) ||
            m.shortCoverAr.contains(searchQuery.trim()) ||
            m.authorAr.contains(searchQuery.trim()) ||
            m.titleFr.lowercase().contains(q) ||
            m.titleEn.lowercase().contains(q) ||
            m.fieldAr.contains(searchQuery.trim())
    }

    item(key = "mutun_header_banner") {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF174A33),
            border = BorderStroke(1.dp, MadinahMushafColors.SoftGold.copy(alpha = 0.65f)),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = pickLang(
                        lang,
                        "المتون العلمية الأساسية",
                        "Textes scientifiques classiques (Mutûn)",
                        "Classical Scientific Texts (Mutun)",
                        "Textos científicos clásicos (Mutun)",
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF6E7BE),
                )
                Text(
                    text = pickLang(
                        lang,
                        "تصفّح أهم منظومات التجويد والحديث والفقه والقراءات مع ميزة التسميع الصوتي المحلي.",
                        "Explorez les poèmes de référence (Tajwîd, Hadith, Fiqh, Qirâ'ât) avec auto-enregistrement local.",
                        "Browse foundational poems in Tajwid, Hadith, Fiqh & Qira'at with local self-recording.",
                        "Explora los poemas clásicos de Taywíd, Hadiz y Fiqh con grabación local.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                )
            }
        }
    }

    val rows = filtered.chunked(3)
    rows.forEachIndexed { rowIdx, rowItems ->
        item(key = "mutun_row_$rowIdx") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                rowItems.forEach { matn ->
                    MutunHardcoverCard(
                        matn = matn,
                        lang = lang,
                        arabicDigits = arabicDigits,
                        onClick = { onSelectMatn(matn) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat((3 - rowItems.size).coerceAtLeast(0)) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun MutunHardcoverCard(
    matn: MatnEntry,
    lang: AppLanguage,
    arabicDigits: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val coverDark = Color(matn.coverColorHex)
    val coverLight = Color(matn.coverColorHex).copy(alpha = 0.82f)
    val gold = MadinahMushafColors.SoftGold
    val versesStr = formatLocalizedDigits(matn.verseCount.toString(), arabicDigits)

    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("matn_cover_${matn.id}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.70f),
            shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 10.dp, bottomEnd = 10.dp),
            shadowElevation = 4.dp,
            color = coverDark,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    // Rich embossed emerald hardcover gradient + subtle spine shadow
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF0E2C1E), coverDark, coverLight, coverDark),
                            startX = 0f,
                            endX = w,
                        )
                    )
                    // Spine ridge line
                    drawLine(
                        color = gold.copy(alpha = 0.55f),
                        start = Offset(w * 0.11f, 0f),
                        end = Offset(w * 0.11f, h),
                        strokeWidth = 1.6f,
                    )
                    // Embossed gold outer rectangle frame
                    drawRoundRect(
                        color = gold.copy(alpha = 0.90f),
                        topLeft = Offset(w * 0.16f, h * 0.06f),
                        size = Size(w * 0.77f, h * 0.88f),
                        cornerRadius = CornerRadius(6f, 6f),
                        style = Stroke(width = 2f),
                    )
                    drawRoundRect(
                        color = gold.copy(alpha = 0.45f),
                        topLeft = Offset(w * 0.21f, h * 0.095f),
                        size = Size(w * 0.67f, h * 0.81f),
                        cornerRadius = CornerRadius(4f, 4f),
                        style = Stroke(width = 1f),
                    )
                    // Subtle top & bottom central diamonds
                    drawMinimalistDiamond(Offset(w * 0.545f, h * 0.16f), w * 0.045f, gold.copy(alpha = 0.85f))
                    drawMinimalistDiamond(Offset(w * 0.545f, h * 0.84f), w * 0.045f, gold.copy(alpha = 0.85f))
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 16.dp, end = 10.dp, top = 22.dp, bottom = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = matn.shortCoverAr,
                        fontFamily = AmiriQuranFamily,
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                        color = Color(0xFFF6E7BE),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "$versesStr ${pickLang(lang, "بيت", "v.", "v.", "v.")}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color(0xFFE7D39C).copy(alpha = 0.85f),
                        maxLines = 1,
                    )
                }
            }
        }
        Text(
            text = if (lang == AppLanguage.AR) matn.shortCoverAr else matn.title(lang).substringBefore(" ("),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = matn.field(lang),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatnReaderSheet(
    matn: MatnEntry,
    settings: UserSettings,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals || lang == AppLanguage.AR
    val recorder = remember { QuranRecordingManager(context) }
    val isRecording by recorder.isRecording.collectAsStateWithLifecycle()
    val isPlaying by recorder.isPlaying.collectAsStateWithLifecycle()
    var hasSavedAudio by remember(matn.id) { mutableStateOf(recorder.hasRecording("matn_${matn.id}")) }
    val recKey = "matn_${matn.id}"

    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            recorder.startRecording(recKey)
        } else {
            onShowMessage(
                pickLang(
                    lang,
                    "إذن الميكروفون اختياري لتسميع المتن محليًا.",
                    "L'autorisation du micro est optionnelle pour l'auto-écoute locale.",
                    "Microphone permission is optional for local self-recording.",
                    "El permiso de micrófono es opcional para la grabación local.",
                )
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose { recorder.release() }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = matn.title(lang),
                fontFamily = if (lang == AppLanguage.AR) AmiriFontFamily else null,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF174A33),
            )
            Text(
                text = if (lang == AppLanguage.AR) {
                    "${matn.authorAr} · ${matn.eraAr} · ${formatLocalizedDigits(matn.verseCount.toString(), arabicDigits)} بيتًا · ${matn.fieldAr}"
                } else {
                    "${matn.authorLatin} (${matn.authorAr}) · ${matn.verseCount} v. · ${matn.field(lang)}"
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = matn.overview(lang),
                style = MaterialTheme.typography.bodyMedium,
            )
            HorizontalDivider()

            Text(
                text = pickLang(
                    lang,
                    "مطلع المنظومة:",
                    "Vers d'ouverture authentiques :",
                    "Authentic opening verses:",
                    "Versos iniciales auténticos:",
                ),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MadinahMushafColors.OliveDark,
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MadinahMushafColors.CreamPaper,
                border = BorderStroke(1.dp, MadinahMushafColors.WarmBorder.copy(alpha = 0.6f)),
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        matn.openingVersesAr.forEach { line ->
                            Text(
                                text = line,
                                fontFamily = AmiriFontFamily,
                                fontSize = 18.sp,
                                lineHeight = 30.sp,
                                color = MadinahMushafColors.CharcoalInk,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            // Local voice self-recording check (strictly private on-device)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = pickLang(
                            lang,
                            "تسميع صوتي محلي (محفوظ على جهازك فقط)",
                            "Auto-écoute locale (stockée uniquement sur l'appareil)",
                            "Local voice self-check (stored strictly on device)",
                            "Autoevaluación de voz local (solo en el dispositivo)",
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = {
                                if (isRecording) {
                                    recorder.stopRecording()
                                    hasSavedAudio = recorder.hasRecording(recKey)
                                } else {
                                    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                    if (granted) recorder.startRecording(recKey)
                                    else micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isRecording) Color(0xFFB71C1C) else Color(0xFF174A33)
                            ),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("matn_record_btn"),
                        ) {
                            Icon(
                                imageVector = if (isRecording) Icons.Filled.Stop else Icons.Filled.FiberManualRecord,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (isRecording) pickLang(lang, "إيقاف", "Arrêter", "Stop", "Detener")
                                else pickLang(lang, "تسجيل", "Enregistrer", "Record", "Grabar")
                            )
                        }
                        if (hasSavedAudio && !isRecording) {
                            OutlinedButton(
                                onClick = {
                                    if (isPlaying) recorder.stopPlayback()
                                    else recorder.playRecording(recKey)
                                },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("matn_play_rec_btn"),
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(pickLang(lang, "استماع", "Écouter", "Play", "Reproducir"))
                            }
                            IconButton(
                                onClick = {
                                    recorder.deleteRecording(recKey)
                                    hasSavedAudio = false
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = pickLang(lang, "حذف التسجيل", "Supprimer l'enregistrement", "Delete recording", "Eliminar grabación"),
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = if (lang == AppLanguage.AR) "المصدر: ${matn.sourceAr}" else "${matn.sourceAr}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}
