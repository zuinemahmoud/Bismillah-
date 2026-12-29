package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.DashboardDayPoint
import com.example.domain.ProgressHistoryCodec
import com.example.i18n.convertDigits

/**
 * Smooth animated circular donut gauge with rounded caps.
 * Uses only MaterialTheme tokens / supplied accents so it adapts cleanly to dark and light themes.
 */
@Composable
fun AnimatedProgressRing(
    progress: Float,
    valueText: String,
    label: String,
    accentColor: Color,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    ringSize: Dp = 84.dp,
    strokeWidth: Dp = 8.dp,
    sublabel: String? = null,
    modifier: Modifier = Modifier,
) {
    val safeTarget = progress.coerceIn(0f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = safeTarget * 360f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "progress_ring_sweep",
    )

    Column(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "$label: $valueText"
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier.size(ringSize),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(ringSize)) {
                val strokePx = strokeWidth.toPx()
                val inset = strokePx / 2f
                val arcSize = Size(size.width - strokePx, size.height - strokePx)
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
                if (animatedSweep > 0.5f) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(accentColor.copy(alpha = 0.72f), accentColor, accentColor.copy(alpha = 0.92f))
                        ),
                        startAngle = -90f,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
                if (!sublabel.isNullOrBlank()) {
                    Text(
                        text = sublabel,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

data class BarDatum(
    val label: String,
    val value: Int,
    val highlight: Boolean = false,
    val isToday: Boolean = false,
)

/**
 * Crisp rounded vertical bar chart rendered via Jetpack Compose Canvas.
 * Supports an optional dashed goal line and automatic scrolling for 30-day windows.
 */
@Composable
fun RoundedBarChart(
    data: List<BarDatum>,
    accentColor: Color,
    highlightColor: Color = accentColor,
    goalValue: Int? = null,
    goalLabel: String? = null,
    chartHeight: Dp = 148.dp,
    useArabicDigits: Boolean = false,
    showValues: Boolean = data.size <= 10,
    modifier: Modifier = Modifier,
) {
    if (data.isEmpty()) return
    val maxDataVal = data.maxOfOrNull { it.value } ?: 0
    val scaleMax = maxOf(maxDataVal, goalValue ?: 0, 1).toFloat()
    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    val baseLineColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
    val isCompactScroll = data.size > 12
    val scrollState = rememberScrollState()

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (goalValue != null && !goalLabel.isNullOrBlank()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .width(16.dp)
                        .height(2.dp)
                        .background(highlightColor.copy(alpha = 0.85f), RoundedCornerShape(2.dp))
                )
                Text(
                    text = goalLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        val barContainerModifier = if (isCompactScroll) {
            Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
        } else {
            Modifier.fillMaxWidth()
        }

        Box(modifier = barContainerModifier) {
            val contentWidthMod = if (isCompactScroll) {
                Modifier.width((data.size * 22).dp)
            } else {
                Modifier.fillMaxWidth()
            }
            Column(modifier = contentWidthMod) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(chartHeight),
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(chartHeight)
                    ) {
                        val topPad = 14.dp.toPx()
                        val bottomPad = 6.dp.toPx()
                        val usableH = (size.height - topPad - bottomPad).coerceAtLeast(10f)
                        val count = data.size
                        val slotW = size.width / count.toFloat()
                        val barW = (slotW * if (count > 12) 0.56f else 0.54f).coerceIn(6.dp.toPx(), 28.dp.toPx())
                        val radius = CornerRadius(barW / 2f, barW / 2f)

                        // Baseline
                        val baselineY = size.height - bottomPad
                        drawLine(
                            color = baseLineColor,
                            start = Offset(0f, baselineY),
                            end = Offset(size.width, baselineY),
                            strokeWidth = 1.dp.toPx(),
                        )

                        // Optional goal threshold dashed line
                        if (goalValue != null && goalValue > 0) {
                            val goalFrac = (goalValue.toFloat() / scaleMax).coerceIn(0f, 1f)
                            val goalY = baselineY - usableH * goalFrac
                            drawLine(
                                color = highlightColor.copy(alpha = 0.72f),
                                start = Offset(0f, goalY),
                                end = Offset(size.width, goalY),
                                strokeWidth = 1.4.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                            )
                        }

                        data.forEachIndexed { idx, item ->
                            val cx = slotW * idx + slotW / 2f
                            val x = cx - barW / 2f

                            // Subtle empty bar slot
                            drawRoundRect(
                                color = trackColor,
                                topLeft = Offset(x, topPad),
                                size = Size(barW, usableH),
                                cornerRadius = radius,
                            )

                            if (item.value > 0) {
                                val frac = (item.value.toFloat() / scaleMax).coerceIn(0f, 1f)
                                val h = (usableH * frac).coerceAtLeast(6.dp.toPx())
                                val y = baselineY - h
                                val color = when {
                                    item.highlight -> highlightColor
                                    item.isToday -> accentColor
                                    else -> accentColor.copy(alpha = 0.72f)
                                }
                                drawRoundRect(
                                    color = color,
                                    topLeft = Offset(x, y),
                                    size = Size(barW, h),
                                    cornerRadius = radius,
                                )
                            } else if (item.isToday) {
                                // Subtle marker dot on today when still 0
                                drawCircle(
                                    color = accentColor.copy(alpha = 0.55f),
                                    radius = 3.dp.toPx(),
                                    center = Offset(cx, baselineY - 4.dp.toPx()),
                                )
                            }
                        }
                    }

                    if (showValues) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter),
                        ) {
                            data.forEach { item ->
                                Text(
                                    text = if (item.value > 0) convertDigits(item.value.toString(), useArabicDigits) else "",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (item.highlight) highlightColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    data.forEachIndexed { idx, item ->
                        val showLbl = !isCompactScroll || idx == 0 || idx == data.lastIndex || (idx % 5 == 0)
                        Text(
                            text = if (showLbl) convertDigits(item.label, useArabicDigits) else "",
                            fontSize = 10.sp,
                            fontWeight = if (item.isToday) FontWeight.Bold else FontWeight.Normal,
                            color = if (item.isToday) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

/**
 * 5-prayer × N-days consistency matrix (heatmap).
 * Gold cells indicate completed prayers; muted outlined cells indicate unlogged ones.
 */
@Composable
fun PrayerHeatmapMatrix(
    dayPoints: List<DashboardDayPoint>,
    prayerLabel: (String) -> String,
    accentColor: Color,
    useArabicDigits: Boolean,
    modifier: Modifier = Modifier,
    onDayClick: ((DashboardDayPoint) -> Unit)? = null,
) {
    val scrollState = rememberScrollState()
    val isScrollable = dayPoints.size > 10
    val emptyFill = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
    val emptyBorder = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        // Fixed left column with 5 prayer names
        Column(
            modifier = Modifier.width(66.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ProgressHistoryCodec.FIVE_PRAYERS.forEach { key ->
                Box(
                    modifier = Modifier.height(22.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = prayerLabel(key),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        val gridModifier = if (isScrollable) {
            Modifier
                .weight(1f)
                .horizontalScroll(scrollState)
        } else {
            Modifier.weight(1f)
        }

        Column(modifier = gridModifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ProgressHistoryCodec.FIVE_PRAYERS.forEach { pKey ->
                Row(
                    modifier = if (isScrollable) Modifier else Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(if (isScrollable) 4.dp else 6.dp),
                ) {
                    dayPoints.forEach { day ->
                        val done = pKey in day.prayersDone
                        val cellMod = if (isScrollable) {
                            Modifier.size(22.dp)
                        } else {
                            Modifier
                                .weight(1f)
                                .height(22.dp)
                        }
                        Box(
                            modifier = cellMod
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (done) accentColor else emptyFill)
                                .border(
                                    width = if (day.isToday) 1.2.dp else 0.7.dp,
                                    color = when {
                                        done -> accentColor
                                        day.isToday -> accentColor.copy(alpha = 0.65f)
                                        else -> emptyBorder
                                    },
                                    shape = RoundedCornerShape(6.dp),
                                )
                                .then(
                                    if (onDayClick != null) {
                                        Modifier
                                            .clickable { onDayClick(day) }
                                            .semantics {
                                                contentDescription = "${day.isoDate} ${prayerLabel(pKey)}"
                                            }
                                    } else Modifier
                                )
                        )
                    }
                }
            }

            // Day labels footer
            Row(
                modifier = if (isScrollable) Modifier else Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (isScrollable) 4.dp else 6.dp),
            ) {
                dayPoints.forEachIndexed { idx, day ->
                    val show = !isScrollable || idx == 0 || idx == dayPoints.lastIndex || (idx % 5 == 0)
                    val labelMod = if (isScrollable) Modifier.width(22.dp) else Modifier.weight(1f)
                    Text(
                        text = if (show) {
                            convertDigits(if (isScrollable) day.dayNumberLabel else day.shortLabel, useArabicDigits)
                        } else "",
                        fontSize = 9.sp,
                        fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal,
                        color = if (day.isToday) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = labelMod.then(
                            if (onDayClick != null) Modifier.clickable { onDayClick(day) } else Modifier
                        ),
                    )
                }
            }
        }
    }
}

/** Smooth animated horizontal stat bar for per-prayer regularity and Khatma progress. */
@Composable
fun HorizontalStatBar(
    label: String,
    valueText: String,
    fraction: Float,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val animFrac by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "stat_bar_frac",
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(trackColor),
        ) {
            if (animFrac > 0.005f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animFrac)
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(accentColor.copy(alpha = 0.78f), accentColor)
                            )
                        )
                )
            }
        }
    }
}
