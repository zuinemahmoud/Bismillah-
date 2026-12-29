package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.AiDepth
import com.example.ai.AiPersonality
import com.example.ai.AiTone
import com.example.ai.AlFaqihCatalog
import com.example.data.catalog.FiqhSchoolCatalog
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.service.ArabicSpeechManager
import com.example.service.ArabicVoiceOption
import com.example.ui.RafiqViewModel
import com.example.ui.components.formatLocalizedDigits

/**
 * LOT 8 — Unified Al-Faqih Studio Dialog:
 * - Personality, tone, and depth controls
 * - Jurisprudence school orientation (reuses 4 Sunni schools in `FiqhSchoolCatalog`)
 * - Verified Gemini TTS/STT model selectors (`ai.google.dev/gemini-api/docs`) + calm male voice presets
 * - Honest local `ArabicSpeechManager` fallback when no Gemini API key/network is active
 */
@Composable
fun AlFaqihStudioDialog(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    speech: ArabicSpeechManager,
    availableVoices: List<ArabicVoiceOption>,
    selectedVoiceName: String,
    speechRate: Float,
    onDismiss: () -> Unit,
) {
    val lang = settings.language
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                pickLang(
                    lang,
                    "إعدادات الفقيه والصوت",
                    "Studio Al-Faqih & Voix",
                    "Al-Faqih & Voice Studio",
                    "Estudio Al-Faqih y Voz"
                ),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    pickLang(lang, "الشخصية والأسلوب", "Personnalité", "Personality", "Personalidad"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AiPersonality.entries, key = { it.id }) { item ->
                        FilterChip(
                            selected = settings.aiPersonality == item.id,
                            onClick = { viewModel.setAlFaqihPreferences(personality = item.id) },
                            label = { Text(item.label(lang)) },
                            modifier = Modifier.testTag("faqih_personality_${item.id}")
                        )
                    }
                }

                Text(
                    pickLang(lang, "النبرة", "Ton", "Tone", "Tono"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AiTone.entries, key = { it.id }) { item ->
                        FilterChip(
                            selected = settings.aiTone == item.id,
                            onClick = { viewModel.setAlFaqihPreferences(tone = item.id) },
                            label = { Text(item.label(lang)) },
                            modifier = Modifier.testTag("faqih_tone_${item.id}")
                        )
                    }
                }

                Text(
                    pickLang(lang, "العمق والتفصيل", "Profondeur", "Depth", "Profundidad"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AiDepth.entries, key = { it.id }) { item ->
                        FilterChip(
                            selected = settings.aiDepth == item.id,
                            onClick = { viewModel.setAlFaqihPreferences(depth = item.id) },
                            label = { Text(item.label(lang)) },
                            modifier = Modifier.testTag("faqih_depth_${item.id}")
                        )
                    }
                }

                Text(
                    pickLang(lang, "المذهب الفقهي (للمقارنة المتوازنة)", "École juridique (orientation)", "Jurisprudence school", "Escuela jurídica"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = settings.selectedMadhhabId == "unspecified",
                            onClick = { viewModel.setSelectedMadhhab("unspecified") },
                            label = { Text(pickLang(lang, "محايد", "Neutre", "Neutral", "Neutral")) }
                        )
                    }
                    items(FiqhSchoolCatalog.schools, key = { it.id }) { school ->
                        FilterChip(
                            selected = settings.selectedMadhhabId == school.id,
                            onClick = { viewModel.setSelectedMadhhab(school.id) },
                            label = { Text(school.name.get(lang)) }
                        )
                    }
                }

                HorizontalDivider()

                Text(
                    pickLang(
                        lang,
                        "نماذج الصوت الرسمية الموثّقة",
                        "Modèles vocaux Gemini vérifiés",
                        "Verified Gemini speech models",
                        "Modelos de voz Gemini verificados"
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    pickLang(
                        lang,
                        "يتطلب الاتصال عن بُعد مفتاح واجهة برمجية؛ عند غيابه يعمل النطق المحلي تلقائيًا كخيار احتياطي.",
                        "Source officielle : ${AlFaqihCatalog.DOC_VERIFIED_SOURCE}. La synthèse distante exige une clé API ; le moteur Android local sert automatiquement de secours.",
                        "Official source: ${AlFaqihCatalog.DOC_VERIFIED_SOURCE}. Remote Gemini speech requires an API key; local Android TTS/STT acts as automatic fallback.",
                        "Fuente oficial: ${AlFaqihCatalog.DOC_VERIFIED_SOURCE}. La síntesis remota requiere clave API; el motor local actúa como respaldo."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AlFaqihCatalog.ttsModels(), key = { it.id }) { m ->
                        FilterChip(
                            selected = settings.geminiTtsModel == m.id,
                            onClick = { viewModel.setAlFaqihPreferences(ttsModel = m.id) },
                            label = { Text(if (lang == AppLanguage.AR) m.noteAr else m.id) }
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AlFaqihCatalog.sttModels(), key = { it.id }) { m ->
                        FilterChip(
                            selected = settings.geminiSttModel == m.id,
                            onClick = { viewModel.setAlFaqihPreferences(sttModel = m.id) },
                            label = { Text(if (lang == AppLanguage.AR) m.noteAr else m.id) }
                        )
                    }
                }
                Text(
                    pickLang(lang, "صوت رجالي هادئ (إعداد مسبق)", "Voix masculine posée (préréglage)", "Calm male voice preset", "Voz masculina serena"),
                    style = MaterialTheme.typography.labelMedium
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AlFaqihCatalog.calmMaleVoicePresets, key = { it.first }) { (voiceId, _) ->
                        FilterChip(
                            selected = settings.geminiVoiceName == voiceId,
                            onClick = { viewModel.setAlFaqihPreferences(voiceName = voiceId) },
                            label = { Text(AlFaqihCatalog.voiceDisplayName(voiceId, lang)) }
                        )
                    }
                }

                HorizontalDivider()

                Text(
                    pickLang(lang, "محرك النطق المحلي (الاحتياطي)", "Voix locale de secours (Android)", "Local fallback voice (Android)", "Voz local de respaldo"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                if (availableVoices.isEmpty()) {
                    Text(
                        pickLang(
                            lang,
                            "لم يبلغ الجهاز عن أصوات عربية مثبتة حاليًا. يمكنك تثبيت حزمة الصوت العربي من إعدادات النظام.",
                            "Aucune voix arabe installée détectée. Installez un pack vocal arabe dans Android TTS.",
                            "No Arabic TTS voices detected yet. Install an Arabic voice pack in Android TTS settings.",
                            "No se detectaron voces árabes instaladas."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(availableVoices.take(6), key = { it.name }) { v ->
                            FilterChip(
                                selected = selectedVoiceName == v.name,
                                onClick = {
                                    speech.selectVoice(v.name)
                                    viewModel.setTtsPreferences(v.name, speechRate)
                                },
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.minimumInteractiveComponentSize(),
                                label = { Text((if (v.likelyMale) "♂ " else "") + v.displayLabel, maxLines = 1) }
                            )
                        }
                    }
                }
                Text(
                    text = formatLocalizedDigits(
                        pickLang(
                            lang,
                            "سرعة القراءة: ${"%.2f".format(speechRate)}×",
                            "Vitesse : ${"%.2f".format(speechRate)}×",
                            "Speed: ${"%.2f".format(speechRate)}×",
                            "Velocidad: ${"%.2f".format(speechRate)}×"
                        ),
                        settings.useArabicIndicNumerals
                    ),
                    style = MaterialTheme.typography.labelMedium
                )
                Slider(
                    value = speechRate,
                    onValueChange = {
                        speech.setSpeechRate(it)
                        viewModel.setTtsPreferences(selectedVoiceName, it)
                    },
                    valueRange = 0.6f..1.4f
                )
                OutlinedButton(
                    onClick = {
                        speech.speakArabic(
                            "السَّلَامُ عَلَيْكُمْ، أَنَا الفَقِيهُ، مُسَاعِدُكَ التَّوْثِيقِيُّ فِي بِسْمِ اللَّهِ.",
                            pitch = 0.92f
                        )
                    },
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(pickLang(lang, "تجربة الصوت المحلي", "Tester la voix locale", "Test local voice", "Probar voz local"))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(pickLang(lang, "تم", "Fermer", "Done", "Listo"))
            }
        }
    )
}
