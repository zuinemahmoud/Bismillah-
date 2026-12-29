package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.convertDigits
import com.example.i18n.pickLang
import com.example.ui.theme.ArabicFontChoice
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Grouped callbacks for instant writing/typography controls accessible both inline
 * inside the interface and from the dedicated quick typography pop-up dialog.
 */
data class TypographyQuickActions(
    val onSelectArabicFont: (ArabicFontChoice) -> Unit = {},
    val onSetArabicFontSize: (Float) -> Unit = {},
    val onSetLatinFontScale: (Float) -> Unit = {},
    val onSetLineHeightMultiplier: (Float) -> Unit = {},
    val onToggleArabicDigits: () -> Unit = {},
    val onResetDefaults: () -> Unit = {},
    val onOpenPopup: () -> Unit = {},
)

/**
 * Sober Islamic geometric motif overlay drawn with crisp vector lines (8-point star / Rub el Hizb
 * in corners and subtle horizontal lattice hairlines). Keeps text contrast completely intact.
 */
@Composable
fun SoberGeometricMotifOverlay(
    color: Color,
    modifier: Modifier = Modifier,
    alpha: Float = 0.14f,
    showBottomCorner: Boolean = true,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val strokeColor = color.copy(alpha = alpha)
        val strokePx = 1.2.dp.toPx()

        // Top-end delicate 8-point geometric star
        val rTop = (size.minDimension * 0.28f).coerceIn(28.dp.toPx(), 64.dp.toPx())
        drawRubElHizb(
            center = Offset(size.width - rTop * 0.35f, rTop * 0.35f),
            radius = rTop,
            color = strokeColor,
            strokeWidth = strokePx,
        )
        drawCircle(
            color = strokeColor.copy(alpha = alpha * 0.65f),
            radius = rTop * 0.34f,
            center = Offset(size.width - rTop * 0.35f, rTop * 0.35f),
            style = Stroke(width = strokePx * 0.8f),
        )

        // Optional bottom-start balancing half-star
        if (showBottomCorner) {
            val rBot = (size.minDimension * 0.22f).coerceIn(22.dp.toPx(), 48.dp.toPx())
            drawRubElHizb(
                center = Offset(rBot * 0.2f, size.height - rBot * 0.2f),
                radius = rBot,
                color = strokeColor.copy(alpha = alpha * 0.8f),
                strokeWidth = strokePx * 0.9f,
            )
        }
    }
}

private fun DrawScope.drawRubElHizb(
    center: Offset,
    radius: Float,
    color: Color,
    strokeWidth: Float,
) {
    // Two overlapping squares rotated 45° form the classical Islamic 8-point star
    repeat(2) { pass ->
        val offsetAngle = if (pass == 0) 0.0 else Math.PI / 4.0
        val path = Path()
        for (i in 0..3) {
            val angle = offsetAngle + i * (Math.PI / 2.0) + (Math.PI / 4.0)
            val px = center.x + (cos(angle) * radius).toFloat()
            val py = center.y + (sin(angle) * radius).toFloat()
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        drawPath(path = path, color = color, style = Stroke(width = strokeWidth))
    }
}

/**
 * Compact inline writing-control bar placed directly inside the home interface
 * so users can adjust Arabic size, UI text size, font family, and numeral style effortlessly.
 */
@Composable
fun InlineTypographyBar(
    settings: UserSettings,
    actions: TypographyQuickActions,
    modifier: Modifier = Modifier,
) {
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val fmt: (String) -> String = { raw -> convertDigits(raw, arabicDigits) }
    val goldAccent = Color(0xFFD4AF37)
    val fontList = ArabicFontChoice.entries
    val currentFontIdx = fontList.indexOf(settings.arabicFont).coerceAtLeast(0)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("inline_typography_bar"),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.9.dp, goldAccent.copy(alpha = 0.50f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FormatSize,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = pickLang(
                            lang,
                            "تحكم مباشر في الخط",
                            "Écriture directe",
                            "Direct text control",
                            "Escritura directa"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = actions.onOpenPopup,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("inline_typo_open_popup_btn"),
                ) {
                    Icon(Icons.Outlined.OpenInFull, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = pickLang(lang, "المزيد", "Pop-up", "More", "Más"),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }

            // Direct 1-tap size & script steppers (48.dp min touch targets)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                // Arabic font size stepper
                CompactStepperPill(
                    label = fmt("${settings.arabicFontSizeSp.roundToInt()}sp"),
                    minusDesc = pickLang(lang, "تصغير الخط العربي", "Réduire arabe", "Smaller Arabic", "Menor árabe"),
                    plusDesc = pickLang(lang, "تكبير الخط العربي", "Agrandir arabe", "Larger Arabic", "Mayor árabe"),
                    minusTag = "inline_typo_ar_minus",
                    plusTag = "inline_typo_ar_plus",
                    onMinus = { actions.onSetArabicFontSize((settings.arabicFontSizeSp - 2f).coerceIn(18f, 44f)) },
                    onPlus = { actions.onSetArabicFontSize((settings.arabicFontSizeSp + 2f).coerceIn(18f, 44f)) },
                    modifier = Modifier.weight(1f),
                )
                // UI Latin/interface scale stepper
                CompactStepperPill(
                    label = fmt("${(settings.latinFontScale * 100).roundToInt()}%"),
                    minusDesc = pickLang(lang, "تصغير نص الواجهة", "Réduire texte", "Smaller UI", "Menor interfaz"),
                    plusDesc = pickLang(lang, "تكبير نص الواجهة", "Agrandir texte", "Larger UI", "Mayor interfaz"),
                    minusTag = "inline_typo_ui_minus",
                    plusTag = "inline_typo_ui_plus",
                    onMinus = { actions.onSetLatinFontScale((settings.latinFontScale - 0.05f).coerceIn(0.85f, 1.3f)) },
                    onPlus = { actions.onSetLatinFontScale((settings.latinFontScale + 0.05f).coerceIn(0.85f, 1.3f)) },
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            val nextFont = fontList[(currentFontIdx + 1) % fontList.size]
                            actions.onSelectArabicFont(nextFont)
                        }
                        .testTag("inline_typo_cycle_font"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = settings.arabicFont.localizedLabel(lang.code),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "ع",
                            fontFamily = settings.arabicFont.toFontFamily(),
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                FilterChip(
                    selected = arabicDigits,
                    onClick = actions.onToggleArabicDigits,
                    shape = RoundedCornerShape(8.dp),
                    label = {
                        Text(
                            text = if (arabicDigits) "١٢٣" else "123",
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 48.dp)
                        .testTag("inline_typo_digits_toggle"),
                )
            }
        }
    }
}

@Composable
private fun CompactStepperPill(
    label: String,
    minusDesc: String,
    plusDesc: String,
    minusTag: String,
    plusTag: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clickable(onClick = onMinus)
                    .testTag(minusTag),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "A−",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clickable(onClick = onPlus)
                    .testTag(plusTag),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "A+",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

/**
 * Full-featured quick pop-up dialog for controlling writing / typography anywhere in the app.
 */
@Composable
fun QuickTypographyPopupDialog(
    settings: UserSettings,
    onSelectArabicFont: (ArabicFontChoice) -> Unit,
    onSetArabicFontSize: (Float) -> Unit,
    onSetLatinFontScale: (Float) -> Unit,
    onSetLineHeightMultiplier: (Float) -> Unit,
    onToggleArabicDigits: () -> Unit,
    onResetDefaults: () -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val fmt: (String) -> String = { raw -> convertDigits(raw, arabicDigits) }
    val goldAccent = Color(0xFFD4AF37)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .clip(RoundedCornerShape(14.dp))
                .testTag("quick_typography_popup_dialog"),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.55f)),
            tonalElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            Icons.Outlined.FormatSize,
                            contentDescription = null,
                            tint = goldAccent,
                            modifier = Modifier.size(22.dp),
                        )
                        Column {
                            Text(
                                text = pickLang(
                                    lang,
                                    "إعدادات الخط والكتابة",
                                    "Contrôle de l'écriture",
                                    "Writing & Font Control",
                                    "Control de escritura"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = pickLang(
                                    lang,
                                    "معاينة فورية ومباشرة",
                                    "Aperçu immédiat dans toute l'application",
                                    "Live preview across the app",
                                    "Vista previa inmediata"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("quick_typography_close_btn"),
                    ) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = pickLang(lang, "إغلاق", "Fermer", "Close", "Cerrar"),
                        )
                    }
                }

                // Live Preview Card with subtle dark/light motif backdrop
                val previewIsDark = com.example.ui.theme.LocalReadingVisuals.current.isDark
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Image(
                        painter = painterResource(
                            id = if (previewIsDark) R.drawable.img_bg_dark_motif else R.drawable.img_bg_geometric_lattice
                        ),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .alpha(if (previewIsDark) 0.50f else 0.14f),
                    )
                    SoberGeometricMotifOverlay(
                        color = goldAccent,
                        alpha = 0.22f,
                        showBottomCorner = false,
                        modifier = Modifier.matchParentSize(),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                fontFamily = settings.arabicFont.toFontFamily(),
                                fontSize = settings.arabicFontSizeSp.coerceIn(18f, 40f).sp,
                                lineHeight = (settings.arabicFontSizeSp * settings.lineHeightMultiplier).coerceIn(28f, 90f).sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (lang != AppLanguage.AR) {
                            Text(
                                text = fmt(
                                    pickLang(
                                        lang,
                                        "",
                                        "Au nom d'Allah, le Tout Miséricordieux · 2:286",
                                        "In the name of Allah, the Most Merciful · 2:286",
                                        "En el nombre de Allah, el Misericordioso · 2:286"
                                    )
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }

                // Arabic Font Selector (10 bundled fonts)
                Text(
                    text = pickLang(lang, "الخط العربي", "Police arabe", "Arabic font", "Fuente árabe"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ArabicFontChoice.entries, key = { it.key }) { font ->
                        val selected = settings.arabicFont == font
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                width = if (selected) 1.4.dp else 0.8.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSelectArabicFont(font) }
                                .testTag("quick_typo_font_${font.key}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = "بسم الله",
                                    fontFamily = font.toFontFamily(),
                                    fontSize = 18.sp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = font.localizedLabel(lang.code).substringBefore(" ("),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                // Slider: Arabic font size
                TypographySliderRow(
                    title = pickLang(lang, "حجم الخط العربي", "Taille arabe", "Arabic size", "Tamaño árabe"),
                    valueLabel = fmt("${settings.arabicFontSizeSp.roundToInt()} sp"),
                    value = settings.arabicFontSizeSp,
                    valueRange = 18f..44f,
                    onValueChange = onSetArabicFontSize,
                    testTag = "quick_typo_slider_ar_size",
                )

                // Slider: Interface text scale
                TypographySliderRow(
                    title = pickLang(lang, "حجم خط الواجهة", "Taille de l'interface", "UI text scale", "Escala de interfaz"),
                    valueLabel = fmt("${(settings.latinFontScale * 100).roundToInt()}%"),
                    value = settings.latinFontScale,
                    valueRange = 0.85f..1.30f,
                    onValueChange = onSetLatinFontScale,
                    testTag = "quick_typo_slider_ui_scale",
                )

                // Slider: Line spacing
                TypographySliderRow(
                    title = pickLang(lang, "تباعد الأسطر", "Interligne", "Line spacing", "Interlineado"),
                    valueLabel = fmt("%.1f×".format(settings.lineHeightMultiplier)),
                    value = settings.lineHeightMultiplier,
                    valueRange = 1.5f..2.6f,
                    onValueChange = onSetLineHeightMultiplier,
                    testTag = "quick_typo_slider_line_height",
                )

                // Digits toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onToggleArabicDigits() }
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pickLang(lang, "الأرقام العربية الهندية (١٢٣)", "Chiffres arabes orientaux (١٢٣)", "Arabic-Indic digits (١٢٣)", "Dígitos árabe-índicos (١٢٣)"),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = if (arabicDigits) "٠١٢٣٤٥٦٧٨٩" else "0123456789",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = arabicDigits,
                        onCheckedChange = { onToggleArabicDigits() },
                        modifier = Modifier.testTag("quick_typo_switch_digits"),
                    )
                }

                // Footer buttons: Reset + Done
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onResetDefaults,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("quick_typo_reset_btn"),
                    ) {
                        Icon(Icons.Outlined.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(pickLang(lang, "افتراضي", "Réinitialiser", "Reset", "Restablecer"))
                    }
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("quick_typo_done_btn"),
                    ) {
                        Text(pickLang(lang, "تم", "Terminé", "Done", "Listo"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TypographySliderRow(
    title: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
        )
    }
}
