package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalReadingVisuals

/**
 * Shared obsidian-gold backdrop combining the app background color with a very subtle
 * architectural/geometric photo texture so secondary screens match Home & Dashboard.
 */
@Composable
fun SoberScreenBackdrop(
    modifier: Modifier = Modifier,
    @DrawableRes darkImageRes: Int = R.drawable.img_bg_dark_motif,
    @DrawableRes lightImageRes: Int = R.drawable.img_bg_geometric_lattice,
    darkAlpha: Float = 0.36f,
    lightAlpha: Float = 0.05f,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = LocalReadingVisuals.current.isDark
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Image(
            painter = painterResource(id = if (isDark) darkImageRes else lightImageRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (isDark) darkAlpha else lightAlpha),
        )
        content()
    }
}

/**
 * Compact, sober atmospheric banner card used at the top of key sections (Quran, Library,
 * Istighfar, Tasbih, Encyclopedia) with a soft background photo, gold geometric motif, and
 * clean high-contrast scrim.
 */
@Composable
fun SoberHeaderBanner(
    title: String,
    subtitle: String,
    @DrawableRes imageRes: Int,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    accentColor: Color = Color(0xFFD4AF37),
    trailing: (@Composable () -> Unit)? = null,
) {
    val isDark = LocalReadingVisuals.current.isDark
    val scrim = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF0A0E12).copy(alpha = if (isDark) 0.86f else 0.78f),
            Color(0xFF0A0E12).copy(alpha = if (isDark) 0.62f else 0.52f),
        )
    )
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.9.dp, accentColor.copy(alpha = 0.38f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(if (isDark) 0.50f else 0.62f),
            )
            SoberGeometricMotifOverlay(
                color = accentColor,
                alpha = 0.14f,
                showBottomCorner = false,
                modifier = Modifier.matchParentSize(),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(scrim)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.80f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (trailing != null) trailing()
            }
        }
    }
}
