package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.QuranLexiconEntry
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object MadinahMushafColors {
    val CreamPaper = Color(0xFFFAF6EC)
    val WarmBorder = Color(0xFF8E9162)
    val OliveDark = Color(0xFF4F5D37)
    val OliveMid = Color(0xFF7B8554)
    val AntiqueGold = Color(0xFFB59449)
    val SoftGold = Color(0xFFD4BA72)
    val PlaqueCream = Color(0xFFFCF9F2)
    val CharcoalInk = Color(0xFF181713)
    val HeaderMuted = Color(0xFF4B5C41)
    val HifzVeilSage = Color(0xFFD7E6CE)
    val ActiveAyahSage = Color(0xFFDFECCF)
    val TooltipBlue = Color(0xFF0B6EA8)

    // Pastel thematic Tafsir highlighting bands (matching classic thematic Mushaf palette)
    val ThematicBandsLight = listOf(
        Color(0xFFE3F0E4), // soft sage
        Color(0xFFEBE3F2), // soft lavender
        Color(0xFFF7EAE2), // warm blush peach
        Color(0xFFE1EEF6), // soft sky
    )
    val ThematicBandsDark = listOf(
        Color(0xFF1D3326),
        Color(0xFF2B2238),
        Color(0xFF382721),
        Color(0xFF1D2F3B),
    )
}

/**
 * Classic Madinah Mushaf top metadata strip with dotted underlines:
 * e.g. ٨٢ الانفطار (١٩)  |  ٥٨٧  |  الجزء ٣٠ (حزب ٦٠)
 */
@Composable
fun MadinahPageHeaderBar(
    surahNumber: Int,
    surahName: String,
    ayahCount: Int,
    pageNumber: Int,
    juz: Int,
    hizb: Int,
    lang: AppLanguage,
    arabicDigits: Boolean,
    darkInk: Boolean,
    modifier: Modifier = Modifier,
) {
    val inkColor = if (darkInk) Color(0xFFCBBF9D) else MadinahMushafColors.HeaderMuted
    val lineColor = if (darkInk) Color(0xFF5D5742) else MadinahMushafColors.OliveMid.copy(alpha = 0.65f)
    val sNum = formatLocalizedDigits(surahNumber.toString(), arabicDigits)
    val aCnt = formatLocalizedDigits(ayahCount.toString(), arabicDigits)
    val pNum = formatLocalizedDigits(pageNumber.toString(), arabicDigits)
    val jNum = formatLocalizedDigits(juz.toString(), arabicDigits)
    val hNum = formatLocalizedDigits(hizb.toString(), arabicDigits)

    val surahLabel = if (lang == AppLanguage.AR) "$sNum $surahName ($aCnt)" else "$sNum · $surahName ($aCnt)"
    val juzLabel = pickLang(
        lang,
        "الجزء $jNum (حزب $hNum)",
        "Juz $jNum · Hizb $hNum",
        "Juz $jNum · Hizb $hNum",
        "Yuz $jNum · Hizb $hNum",
    )

    CompositionLocalProvider(
        LocalLayoutDirection provides if (lang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    ) {
        Column(modifier = modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                MadinahDottedHeaderCell(
                    text = surahLabel,
                    inkColor = inkColor,
                    dotColor = lineColor,
                    modifier = Modifier.weight(1.25f),
                    align = TextAlign.Start,
                )
                MadinahDottedHeaderCell(
                    text = pNum,
                    inkColor = if (darkInk) Color(0xFFE7D9B4) else MadinahMushafColors.CharcoalInk,
                    dotColor = lineColor,
                    modifier = Modifier.padding(horizontal = 10.dp),
                    align = TextAlign.Center,
                )
                Row(
                    modifier = Modifier.weight(1.25f),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MadinahDottedHeaderCell(
                        text = juzLabel,
                        inkColor = inkColor,
                        dotColor = lineColor,
                        align = TextAlign.End,
                    )
                    Icon(
                        imageVector = Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        tint = inkColor.copy(alpha = 0.72f),
                        modifier = Modifier
                            .padding(start = 3.dp)
                            .size(13.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MadinahDottedHeaderCell(
    text: String,
    inkColor: Color,
    dotColor: Color,
    modifier: Modifier = Modifier,
    align: TextAlign = TextAlign.Center,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = when (align) {
            TextAlign.Start -> Alignment.Start
            TextAlign.End -> Alignment.End
            else -> Alignment.CenterHorizontally
        },
    ) {
        Text(
            text = text,
            fontFamily = AmiriFontFamily,
            fontSize = 11.5.sp,
            color = inkColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
        ) {
            drawLine(
                color = dotColor,
                start = Offset(0f, size.height / 2f),
                end = Offset(size.width, size.height / 2f),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f),
            )
        }
    }
}

/**
 * Classic King Fahd Complex / Madinah Mushaf olive-emerald & antique-gold rectangular surah header banner.
 * Rendered crisply with vector Canvas for razor-sharp quality on every screen density.
 */
@Composable
fun MadinahSurahBanner(
    surahNameAr: String,
    subtitle: String = "",
    darkInk: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val outerBg = if (darkInk) Color(0xFF151714) else Color(0xFFF4EFE0)
    val oliveDark = if (darkInk) Color(0xFF7D8C5B) else MadinahMushafColors.OliveDark
    val oliveMid = if (darkInk) Color(0xFF566341) else MadinahMushafColors.OliveMid
    val gold = if (darkInk) Color(0xFFD4BA72) else MadinahMushafColors.AntiqueGold
    val plaqueBg = if (darkInk) Color(0xFF111310) else MadinahMushafColors.PlaqueCream
    val inkText = if (darkInk) Color(0xFFF4EEDF) else MadinahMushafColors.CharcoalInk

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            val w = size.width
            val h = size.height
            val cy = h / 2f

            // Outer parchment & double olive/gold border
            drawRoundRect(
                color = outerBg,
                topLeft = Offset(2f, 2f),
                size = Size(w - 4f, h - 4f),
                cornerRadius = CornerRadius(6f, 6f),
            )
            drawRoundRect(
                color = oliveDark,
                topLeft = Offset(2f, 2f),
                size = Size(w - 4f, h - 4f),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(width = 2.4f),
            )
            drawRoundRect(
                color = gold.copy(alpha = 0.85f),
                topLeft = Offset(7f, 7f),
                size = Size(w - 14f, h - 14f),
                cornerRadius = CornerRadius(4f, 4f),
                style = Stroke(width = 1.2f),
            )

            // Symmetrical side arabesque lattice medallions (olive & gold floral tracery)
            val wingWidth = w * 0.25f
            val plaqueW = w - (wingWidth * 2f)
            val plaqueLeft = wingWidth
            val plaqueRight = wingWidth + plaqueW

            // Subtle tinted band behind wings
            drawRect(
                color = oliveMid.copy(alpha = if (darkInk) 0.26f else 0.19f),
                topLeft = Offset(9f, 9f),
                size = Size(wingWidth - 8f, h - 18f),
            )
            drawRect(
                color = oliveMid.copy(alpha = if (darkInk) 0.26f else 0.19f),
                topLeft = Offset(plaqueRight - 1f, 9f),
                size = Size(wingWidth - 8f, h - 18f),
            )

            // Symmetrical rosettes inside each wing
            listOf(plaqueLeft * 0.50f, plaqueRight + (w - plaqueRight) * 0.50f).forEach { cx ->
                // Outer 8-petal floral rosette
                val rPetalOrbit = (h * 0.21f)
                for (k in 0 until 8) {
                    val angle = k * PI / 4.0
                    val px = cx + (cos(angle) * rPetalOrbit).toFloat()
                    val py = cy + (sin(angle) * rPetalOrbit).toFloat()
                    drawCircle(
                        color = if (k % 2 == 0) oliveDark.copy(alpha = 0.72f) else gold.copy(alpha = 0.72f),
                        radius = 5.6f,
                        center = Offset(px, py),
                    )
                }
                drawCircle(color = plaqueBg, radius = h * 0.15f, center = Offset(cx, cy))
                drawCircle(color = oliveDark, radius = h * 0.15f, center = Offset(cx, cy), style = Stroke(width = 1.3f))
                drawMinimalistDiamond(
                    center = Offset(cx, cy),
                    radius = h * 0.08f,
                    color = gold,
                )
                // Inner delicate side brackets connecting to plaque edge
                drawCircle(color = oliveMid.copy(alpha = 0.55f), radius = 3.2f, center = Offset(cx - h * 0.34f, cy))
                drawCircle(color = oliveMid.copy(alpha = 0.55f), radius = 3.2f, center = Offset(cx + h * 0.34f, cy))
            }

            // Center pointed scalloped calligraphic cartouche
            val notch = 10f
            val plaquePath = Path().apply {
                moveTo(plaqueLeft + notch, 8f)
                lineTo(plaqueRight - notch, 8f)
                quadraticTo(plaqueRight + 4f, cy, plaqueRight - notch, h - 8f)
                lineTo(plaqueLeft + notch, h - 8f)
                quadraticTo(plaqueLeft - 4f, cy, plaqueLeft + notch, 8f)
                close()
            }
            drawPath(path = plaquePath, color = plaqueBg)
            drawPath(path = plaquePath, color = oliveDark, style = Stroke(width = 1.9f))
            drawRoundRect(
                color = gold.copy(alpha = 0.55f),
                topLeft = Offset(plaqueLeft + 14f, 12f),
                size = Size((plaqueW - 28f).coerceAtLeast(4f), h - 24f),
                cornerRadius = CornerRadius(8f, 8f),
                style = Stroke(width = 0.8f),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth(0.50f)
                .padding(horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "سُورَةُ $surahNameAr",
                fontFamily = AmiriQuranFamily,
                fontSize = 19.sp,
                lineHeight = 24.sp,
                color = inkText,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = oliveDark.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Ornate Madinah Mushaf inline ayah-end rosette marker enclosing Arabic-Indic numerals.
 */
@Composable
fun MadinahAyahRosette(
    numberText: String,
    highlighted: Boolean = false,
    darkInk: Boolean = false,
    sizeDp: Dp = 24.dp,
    modifier: Modifier = Modifier,
) {
    val ringColor = when {
        highlighted -> MadinahMushafColors.AntiqueGold
        darkInk -> Color(0xFFD8C99D)
        else -> MadinahMushafColors.OliveDark
    }
    val innerFill = when {
        highlighted -> MadinahMushafColors.AntiqueGold.copy(alpha = 0.22f)
        darkInk -> Color(0xFF1A1B16)
        else -> MadinahMushafColors.CreamPaper
    }
    val accentDot = when {
        highlighted -> MadinahMushafColors.AntiqueGold
        darkInk -> Color(0xFFD4BA72)
        else -> MadinahMushafColors.OliveMid
    }
    val numColor = when {
        highlighted && !darkInk -> MadinahMushafColors.CharcoalInk
        darkInk -> Color(0xFFF3EEDF)
        else -> MadinahMushafColors.CharcoalInk
    }

    Box(
        modifier = modifier.size(sizeDp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = size.minDimension * 0.42f

            // Subtle scalloped 8-lobe rosette edge
            for (k in 0 until 8) {
                val angle = k * PI / 4.0
                val px = cx + (cos(angle) * r * 0.88f).toFloat()
                val py = cy + (sin(angle) * r * 0.88f).toFloat()
                drawCircle(
                    color = accentDot.copy(alpha = if (k % 2 == 0) 0.80f else 0.50f),
                    radius = size.minDimension * 0.085f,
                    center = Offset(px, py),
                )
            }
            // Inner crisp medallion
            drawCircle(color = innerFill, radius = r * 0.86f, center = Offset(cx, cy))
            drawCircle(color = ringColor, radius = r * 0.86f, center = Offset(cx, cy), style = Stroke(width = 1.2.dp.toPx()))
            // Top & bottom subtle teardrop finials
            drawMinimalistDiamond(Offset(cx, cy - r * 1.02f), size.minDimension * 0.065f, ringColor)
            drawMinimalistDiamond(Offset(cx, cy + r * 1.02f), size.minDimension * 0.065f, ringColor)
        }
        Text(
            text = numberText,
            fontFamily = AmiriFontFamily,
            fontSize = if (numberText.length >= 3) 8.5.sp else 10.sp,
            fontWeight = FontWeight.Bold,
            color = numColor,
            maxLines = 1,
        )
    }
}

/**
 * Floating Gharib al-Quran word meaning popover inspired by screenshot 6.
 */
@Composable
fun GharibWordTooltipCard(
    entries: List<QuranLexiconEntry>,
    lang: AppLanguage,
    onOpenFullStudy: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 460.dp)
            .clickable { onOpenFullStudy() }
            .testTag("gharib_word_tooltip"),
        shape = RoundedCornerShape(16.dp),
        color = MadinahMushafColors.TooltipBlue,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = pickLang(
                        lang,
                        "معاني الكلمات وغريب القرآن",
                        "Sens des mots coraniques",
                        "Quranic word meanings",
                        "Significado de palabras coránicas",
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.92f),
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = pickLang(lang, "إغلاق", "Fermer", "Close", "Cerrar"),
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            entries.take(3).forEach { entry ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        text = "${entry.arabicWord}:",
                        fontFamily = AmiriQuranFamily,
                        fontSize = 18.sp,
                        color = Color(0xFFFFE599),
                    )
                    Text(
                        text = when (lang) {
                            AppLanguage.AR -> entry.root.let { "جذرها ($it) · ${entry.meaningFr}" }.let {
                                // Show pure Arabic lexical explanation when available without Latin leak
                                arabicLexicalGloss(entry.normalizedMatch)
                            }
                            AppLanguage.FR -> entry.meaningFr
                            AppLanguage.EN -> entry.meaningEn
                            AppLanguage.ES -> entry.meaningEn
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Text(
                text = pickLang(
                    lang,
                    "اضغط لعرض التفسير وعلوم السورة الكاملة",
                    "Touchez pour ouvrir l'étude et le Tafsir complet",
                    "Tap to open full Tafsir & Surah Sciences",
                    "Toca para abrir el Tafsir y Ciencias de la Sura",
                ),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.80f),
            )
        }
    }
}

private fun arabicLexicalGloss(normalizedMatch: String): String = when (normalizedMatch) {
    "الحمد" -> "الثناء الكامل على الله تعالى بصفاته وأفعاله مع المحبّة والتعظيم."
    "الرحمن" -> "واسع الرحمة التي عمّت جميع الخلائق في الدنيا."
    "الرحيم" -> "الذي يخصّ المؤمنين برحمته الدائمة في الدنيا والآخرة."
    "الصراط" -> "الطريق المستقيم الواضح الذي لا اعوجاج فيه."
    "التقوي" -> "اتّخاذ وقاية من سخط الله تعالى بامتثال أوامره واجتناب نواهيه."
    "الصبر" -> "حبس النفس على طاعة الله وعن معصيته وعلى أقداره المؤلمة."
    "الشكر" -> "الاعتراف بنعم الله تعالى بالقلب واللسان والعمل."
    "التوكل" -> "صدق الاعتماد على الله تعالى مع الأخذ بالأسباب المشروعة."
    "الهدايه" -> "الدلالة والتوفيق والإرشاد إلى طريق الحق والخير."
    "المغفره" -> "ستر الذنب والتجاوز عنه ومحوه بفضل الله ورحمته."
    "الاحد" -> "المنفرد بالكمال المطلق الذي لا شريك له ولا مثيل."
    "الصمد" -> "السيّد الكامل الذي تصمد إليه الخلائق في حاجاتها كلّها."
    "الكوثر" -> "الخير الكثير العظيم، ومنه نهر الكوثر في الجنّة."
    "العالمين" -> "كل ما سوى الله تعالى من مخلوقات السماوات والأرض."
    "القيوم" -> "القائم بنفسه الغني عن غيره، المقيم لجميع المخلوقات."
    "السلام" -> "السالم من كل نقص وعيب، ومصدر الأمن والطمأنينة."
    "النور" -> "نور الهداية والإيمان الذي يُبدّد ظلمات الجهل والضلال."
    "العلم" -> "إدراك الحقائق النافعة التي تقرّب العبد من ربّه."
    else -> "لفظ قرآني كريم — اضغط لعرض التفسير والمفردات."
}
