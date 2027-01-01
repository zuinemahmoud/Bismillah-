package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.ui.theme.ArabicFontChoice
import com.example.ui.theme.LocalReadingVisuals
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private val SplashGold = Color(0xFFD4AF37)

/**
 * Minimalist modern Islamic geometric splash screen for Bismillah.
 * Features subtle rotating Rub el Hizb octagram motifs, concentric hairline rings,
 * calligraphic AMIRI_QURAN Bismillah reveal, and tap-to-skip ergonomics.
 */
@Composable
fun BismillahSplashScreen(
    lang: AppLanguage,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalReadingVisuals.current.isDark
    val bgTop = if (isDark) Color(0xFF071310) else MaterialTheme.colorScheme.background
    val bgMid = if (isDark) Color(0xFF0B1F1A) else MaterialTheme.colorScheme.surfaceContainerLow
    val bgBottom = if (isDark) Color(0xFF06100E) else MaterialTheme.colorScheme.background
    val primaryInk = if (isDark) Color(0xFFF6F1E4) else MaterialTheme.colorScheme.primary
    val accentLine = if (isDark) SplashGold else MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
    val softGold = if (isDark) SplashGold else Color(0xFFB89228)

    val reveal = remember { Animatable(0f) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        reveal.animateTo(1f, animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, animationSpec = tween(durationMillis = 1400, easing = FastOutSlowInEasing))
    }

    val infinite = rememberInfiniteTransition(label = "bismillah_splash_ambient")
    val slowRotate by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 48_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "splash_rot",
    )
    val breathe by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "splash_breathe",
    )
    val shimmerAlpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.78f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "splash_shimmer",
    )

    val a11yDesc = pickLang(
        lang,
        "شاشة البداية — بِسْمِ اللَّهِ",
        "Écran de bienvenue — Bismillah",
        "Welcome screen — Bismillah",
        "Pantalla de bienvenida — Bismillah",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgMid, bgBottom)))
            .semantics { contentDescription = a11yDesc }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onDismiss,
            )
            .testTag("bismillah_splash_screen"),
        contentAlignment = Alignment.Center,
    ) {
        // Minimalist geometric background canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h * 0.46f)
            val baseR = min(w, h) * 0.38f

            // Soft radial ambient glow behind emblem
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        softGold.copy(alpha = if (isDark) 0.14f else 0.10f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = baseR * 1.45f * breathe,
                ),
                radius = baseR * 1.45f * breathe,
                center = center,
            )

            // Subtle corner hairline arcs & diamond ticks
            val cornerR = min(w, h) * 0.24f
            drawCircle(
                color = accentLine.copy(alpha = 0.10f),
                radius = cornerR,
                center = Offset(0f, 0f),
                style = Stroke(width = 1.dp.toPx()),
            )
            drawCircle(
                color = accentLine.copy(alpha = 0.08f),
                radius = cornerR * 0.72f,
                center = Offset(0f, 0f),
                style = Stroke(width = 0.8.dp.toPx()),
            )
            drawCircle(
                color = accentLine.copy(alpha = 0.10f),
                radius = cornerR,
                center = Offset(w, h),
                style = Stroke(width = 1.dp.toPx()),
            )
            drawCircle(
                color = accentLine.copy(alpha = 0.08f),
                radius = cornerR * 0.72f,
                center = Offset(w, h),
                style = Stroke(width = 0.8.dp.toPx()),
            )

            // Delicate floating diamond dust points around outer orbit
            val dotCount = 8
            val dotOrbit = baseR * 1.18f
            for (i in 0 until dotCount) {
                val angleRad = Math.toRadians((i * (360.0 / dotCount)) + slowRotate * 0.6)
                val dx = center.x + (cos(angleRad) * dotOrbit).toFloat()
                val dy = center.y + (sin(angleRad) * dotOrbit).toFloat()
                val alphaFactor = if (i % 2 == 0) shimmerAlpha * 0.65f else shimmerAlpha * 0.35f
                drawMinimalistDiamond(
                    center = Offset(dx, dy),
                    radius = if (i % 2 == 0) 3.2.dp.toPx() else 2.2.dp.toPx(),
                    color = softGold.copy(alpha = alphaFactor),
                )
            }
        }

        // Main centered emblem + calligraphic wordmark
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
                .alpha(reveal.value)
                .scale(0.92f + 0.08f * reveal.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier.size(204.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.minDimension / 2f

                    // Outer delicate segmented arc ring
                    rotate(degrees = slowRotate * 0.5f, pivot = center) {
                        val arcRectSize = Size(radius * 1.92f, radius * 1.92f)
                        val arcTopLeft = Offset(center.x - arcRectSize.width / 2f, center.y - arcRectSize.height / 2f)
                        for (seg in 0 until 4) {
                            drawArc(
                                color = softGold.copy(alpha = 0.42f),
                                startAngle = seg * 90f + 14f,
                                sweepAngle = 62f,
                                useCenter = false,
                                topLeft = arcTopLeft,
                                size = arcRectSize,
                                style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round),
                            )
                        }
                    }

                    // Minimalist Rub el Hizb octagram (two rotated squares)
                    rotate(degrees = -slowRotate * 0.25f, pivot = center) {
                        drawBismillahOctagram(
                            center = center,
                            halfSide = radius * 0.62f * (0.98f + 0.02f * breathe),
                            color = softGold.copy(alpha = if (isDark) 0.55f else 0.48f),
                            strokeWidth = 1.15.dp.toPx(),
                        )
                    }

                    // Inner hairline circle framing the calligraphy
                    drawCircle(
                        color = accentLine.copy(alpha = 0.26f),
                        radius = radius * 0.56f,
                        center = center,
                        style = Stroke(width = 0.9.dp.toPx()),
                    )
                }

                Text(
                    text = "بِسْمِ اللَّهِ",
                    fontFamily = ArabicFontChoice.AMIRI_QURAN.toFontFamily(),
                    fontSize = 38.sp,
                    color = primaryInk,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = pickLang(
                    lang,
                    "القرآن الكريم · الصلاة · الأذكار",
                    "Bismillah",
                    "Bismillah",
                    "Bismillah",
                ),
                style = if (lang == AppLanguage.AR) {
                    MaterialTheme.typography.titleMedium
                } else {
                    MaterialTheme.typography.headlineSmall
                },
                fontWeight = FontWeight.SemiBold,
                letterSpacing = if (lang == AppLanguage.AR) 0.sp else 2.2.sp,
                color = if (isDark) SplashGold else MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = pickLang(
                    lang,
                    "مصحفك اليومي ورفيق العبادة والعلم النافع",
                    "Coran · Prières · Adhkar · Savoir",
                    "Quran · Prayers · Adhkar · Knowledge",
                    "Corán · Oraciones · Adhkar · Saber",
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = if (isDark) Color(0xFFD6CEC0).copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        // Minimalist bottom hairline progress bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 52.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(2.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(accentLine.copy(alpha = 0.18f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.value.coerceIn(0f, 1f))
                        .height(2.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(softGold),
                )
            }
        }
    }
}

/**
 * Shared minimalist geometric Rub el Hizb octagram drawer (two overlaid squares rotated 45°).
 */
fun DrawScope.drawBismillahOctagram(
    center: Offset,
    halfSide: Float,
    color: Color,
    strokeWidth: Float,
) {
    val squarePath = Path().apply {
        moveTo(center.x - halfSide, center.y - halfSide)
        lineTo(center.x + halfSide, center.y - halfSide)
        lineTo(center.x + halfSide, center.y + halfSide)
        lineTo(center.x - halfSide, center.y + halfSide)
        close()
    }
    drawPath(path = squarePath, color = color, style = Stroke(width = strokeWidth))
    rotate(degrees = 45f, pivot = center) {
        drawPath(path = squarePath, color = color, style = Stroke(width = strokeWidth))
    }
}

/**
 * Small minimalist 4-point diamond accent used across splash and onboarding motifs.
 */
fun DrawScope.drawMinimalistDiamond(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + radius, center.y)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - radius, center.y)
        close()
    }
    drawPath(path = path, color = color)
}
