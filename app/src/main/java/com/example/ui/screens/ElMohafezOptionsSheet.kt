package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.ui.components.formatLocalizedDigits
import com.example.ui.theme.ArabicFontChoice

/**
 * Full El-Mohafez Quran reading options panel ("إعدادات القرآن").
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ElMohafezOptionsSheet(
    settings: UserSettings,
    mushafMode: Boolean,
    hifzMaskLevel: Int,
    onSetMushafMode: (Boolean) -> Unit,
    onSetDarkInkStyle: (Boolean) -> Unit,
    onSetArabicFont: (ArabicFontChoice) -> Unit,
    onSetArabicFontSize: (Float) -> Unit,
    onSetLineHeight: (Float) -> Unit,
    onSetTajwid: (Boolean) -> Unit,
    onSetTranslationFr: (Boolean) -> Unit,
    onSetTranslationEn: (Boolean) -> Unit,
    onSetHifzMaskLevel: (Int) -> Unit,
    onSetRepeat: (target: Int, pauseSec: Int) -> Unit,
    onSetAutoScroll: (Boolean) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onSetOrientation: (String) -> Unit,
    onOpenRiwayaSheet: () -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val gold = Color(0xFFD4AA49)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 4.dp)
                .testTag("el_mohafez_options_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = pickLang(lang, "إعدادات القراءة والمصحف", "Options de lecture & Mushaf", "Reading & Mushaf Options", "Opciones de lectura y Mushaf"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            // 1. Reading Mode + Mushaf Appearance (Dark Ink vs Paper)
            Text(
                text = pickLang(lang, "نمط العرض والمصحف", "Mode & apparence du Mushaf", "Mode & Mushaf Appearance", "Modo y apariencia del Mushaf"),
                style = MaterialTheme.typography.labelLarge,
                color = gold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = mushafMode,
                    onClick = { onSetMushafMode(true) },
                    label = { Text(pickLang(lang, "مصحف متصل", "Mushaf continu", "Mushaf pages", "Mushaf continuo")) },
                    modifier = Modifier.testTag("opt_mushaf_mode_on")
                )
                FilterChip(
                    selected = !mushafMode,
                    onClick = { onSetMushafMode(false) },
                    label = { Text(pickLang(lang, "آية بآية", "Verset par verset", "Verse by verse", "Aleya por aleya")) },
                    modifier = Modifier.testTag("opt_mushaf_mode_off")
                )
                FilterChip(
                    selected = settings.mushafDarkInkStyle,
                    onClick = { onSetDarkInkStyle(true) },
                    label = { Text(pickLang(lang, "حبر داكن ذهبي", "Encre noire & or", "Obsidian & gold", "Tinta oscura y oro")) },
                    modifier = Modifier.testTag("opt_dark_ink_on")
                )
                FilterChip(
                    selected = !settings.mushafDarkInkStyle,
                    onClick = { onSetDarkInkStyle(false) },
                    label = { Text(pickLang(lang, "ورق المصحف", "Papier thème", "Theme paper", "Papel del tema")) },
                    modifier = Modifier.testTag("opt_dark_ink_off")
                )
            }

            // 2. Arabic Quran Script (10 bundled fonts)
            HorizontalDivider()
            Text(
                text = pickLang(lang, "خط المصحف", "Écriture coranique", "Quran Script", "Escritura coránica"),
                style = MaterialTheme.typography.labelLarge,
                color = gold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ArabicFontChoice.entries.forEach { font ->
                    FilterChip(
                        selected = settings.arabicFont == font,
                        onClick = { onSetArabicFont(font) },
                        label = {
                            Text(
                                text = font.localizedLabel(lang.code),
                                maxLines = 1
                            )
                        }
                    )
                }
            }

            // 3. Size & Line Height Sliders
            val spStr = formatLocalizedDigits(settings.arabicFontSizeSp.toInt().toString(), arabicDigits)
            val lhStr = formatLocalizedDigits("%.2f".format(settings.lineHeightMultiplier), arabicDigits)
            Text(
                text = pickLang(lang, "حجم الخط: $spStr", "Taille du texte : $spStr", "Font size: $spStr", "Tamaño: $spStr"),
                style = MaterialTheme.typography.labelMedium
            )
            Slider(
                value = settings.arabicFontSizeSp,
                onValueChange = onSetArabicFontSize,
                valueRange = 20f..40f
            )
            Text(
                text = pickLang(lang, "تباعد الأسطر: $lhStr×", "Interligne : $lhStr×", "Line height: $lhStr×", "Interlineado: $lhStr×"),
                style = MaterialTheme.typography.labelMedium
            )
            Slider(
                value = settings.lineHeightMultiplier,
                onValueChange = onSetLineHeight,
                valueRange = 1.6f..2.5f
            )

            // 4. Tajwid, Translations & Riwayah
            HorizontalDivider()
            OptionSwitchRow(
                label = pickLang(lang, "تلوين أحكام التجويد", "Couleurs du Tajwid", "Tajwid Color Highlights", "Colores de Tajwid"),
                checked = settings.tajwidColorsEnabled,
                onCheckedChange = onSetTajwid
            )
            OptionSwitchRow(
                label = pickLang(lang, "عرض الترجمة الفرنسية", "Traduction française", "French translation", "Traducción francesa"),
                checked = settings.showTranslationFr,
                onCheckedChange = onSetTranslationFr
            )
            OptionSwitchRow(
                label = pickLang(lang, "عرض الترجمة الإنجليزية", "Traduction anglaise", "English translation", "Traducción inglesa"),
                checked = settings.showTranslationEn,
                onCheckedChange = onSetTranslationEn
            )
            Surface(
                onClick = {
                    onDismiss()
                    onOpenRiwayaSheet()
                },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(0.6.dp, gold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        pickLang(lang, "الرواية والمصحف", "Riwāya & édition", "Riwayah & Edition", "Riwaya y edición"),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        pickLang(lang, "تغيير", "Changer", "Change", "Cambiar"),
                        style = MaterialTheme.typography.labelLarge,
                        color = gold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // 5. Hifz Masking & Ayah Repeat Loop
            HorizontalDivider()
            Text(
                text = pickLang(lang, "الحفظ والتكرار", "Mémorisation & Répétition", "Memorization & Loop", "Memorización y repetición"),
                style = MaterialTheme.typography.labelLarge,
                color = gold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    0 to pickLang(lang, "نص كامل", "Texte complet", "Full text", "Texto completo"),
                    1 to pickLang(lang, "إخفاء ½", "Masquer ½", "Mask ½", "Ocultar ½"),
                    2 to pickLang(lang, "إخفاء كامل", "Masqué •••", "Hidden •••", "Oculto •••"),
                ).forEach { (lvl, lbl) ->
                    FilterChip(
                        selected = hifzMaskLevel == lvl,
                        onClick = { onSetHifzMaskLevel(lvl) },
                        label = { Text(lbl) }
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(1, 2, 3, 5, 0).forEach { count ->
                    val label = if (count == 0) {
                        pickLang(lang, "تكرار ∞", "Boucle ∞", "Loop ∞", "Bucle ∞")
                    } else {
                        "${formatLocalizedDigits(count.toString(), arabicDigits)}×"
                    }
                    FilterChip(
                        selected = settings.quranRepeatTarget == count,
                        onClick = { onSetRepeat(count, settings.quranRepeatPauseSec) },
                        label = { Text(label) }
                    )
                }
            }

            // 6. Comfort: Keep Screen On, Auto-Scroll, Orientation
            HorizontalDivider()
            OptionSwitchRow(
                label = pickLang(lang, "إبقاء الشاشة مضاءة أثناء القراءة", "Garder l'écran allumé", "Keep screen awake while reading", "Mantener pantalla encendida"),
                checked = settings.mushafKeepScreenOn,
                onCheckedChange = onSetKeepScreenOn
            )
            OptionSwitchRow(
                label = pickLang(lang, "التمرير التلقائي مع التلاوة", "Suivi automatique de l'audio", "Auto-scroll with recitation", "Desplazamiento con audio"),
                checked = settings.autoScrollAudio,
                onCheckedChange = onSetAutoScroll
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "auto" to pickLang(lang, "تلقائي", "Auto", "Auto", "Auto"),
                    "portrait" to pickLang(lang, "عمودي", "Portrait", "Portrait", "Vertical"),
                    "landscape" to pickLang(lang, "أفقي", "Paysage", "Landscape", "Horizontal"),
                ).forEach { (key, lbl) ->
                    FilterChip(
                        selected = settings.readerOrientation == key,
                        onClick = { onSetOrientation(key) },
                        label = { Text(lbl) }
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun OptionSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f).padding(end = 12.dp)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
