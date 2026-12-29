package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.SunnahMoment
import com.example.domain.SunnahMomentKind
import com.example.i18n.AppLanguage
import com.example.ui.theme.LocalReadingVisuals

/**
 * Sober obsidian-gold contextual card displaying the active Sunnah moment
 * (Morning Adhkar, Evening Adhkar, Friday Al-Kahf, or Night Witr) with authentic source citation.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SunnahMomentCard(
    moment: SunnahMoment,
    lang: AppLanguage,
    onOpenQuran: (surah: Int, ayah: Int) -> Unit,
    onNavigateRoute: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalReadingVisuals.current.isDark
    val goldAccent = Color(0xFFD4AF37)
    val accent = when (moment.kind) {
        SunnahMomentKind.FRIDAY_KAHF -> goldAccent
        SunnahMomentKind.MORNING_ADHKAR -> Color(0xFFE5B85C)
        SunnahMomentKind.EVENING_ADHKAR -> Color(0xFF5FA8D3)
        SunnahMomentKind.NIGHT_WITR -> Color(0xFF8AA8D8)
        SunnahMomentKind.MIDDAY_DHIKR -> Color(0xFF34A87F)
    }
    val backdropRes = when (moment.kind) {
        SunnahMomentKind.FRIDAY_KAHF -> R.drawable.img_hero_mosque_dawn
        SunnahMomentKind.MORNING_ADHKAR -> R.drawable.img_bg_arch_courtyard
        SunnahMomentKind.EVENING_ADHKAR -> R.drawable.img_card_sira_lantern
        SunnahMomentKind.NIGHT_WITR -> R.drawable.img_card_desert_stars
        SunnahMomentKind.MIDDAY_DHIKR -> R.drawable.img_quran_mushaf_banner
    }
    val icon = when (moment.kind) {
        SunnahMomentKind.FRIDAY_KAHF -> Icons.Filled.Mosque
        SunnahMomentKind.MORNING_ADHKAR -> Icons.Filled.WbSunny
        SunnahMomentKind.EVENING_ADHKAR -> Icons.Filled.WbTwilight
        SunnahMomentKind.NIGHT_WITR -> Icons.Filled.NightsStay
        SunnahMomentKind.MIDDAY_DHIKR -> Icons.AutoMirrored.Filled.MenuBook
    }
    val scrim = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (isDark) 0.72f else 0.88f),
            MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (isDark) 0.92f else 0.95f),
        )
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.9.dp, accent.copy(alpha = 0.42f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("sunnah_moment_card_${moment.kind.name.lowercase()}"),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = backdropRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(if (isDark) 0.34f else 0.14f),
            )
            SoberGeometricMotifOverlay(
                color = accent,
                alpha = 0.13f,
                showBottomCorner = false,
                modifier = Modifier.matchParentSize(),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(scrim)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = accent.copy(alpha = 0.18f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = moment.badge(lang),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                            )
                        }
                    }
                }

                Text(
                    text = moment.title(lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Text(
                    text = moment.body(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = moment.reference(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Button(
                        onClick = {
                            val qt = moment.primaryQuranTarget
                            val route = moment.primaryActionRoute
                            if (qt != null) onOpenQuran(qt.first, qt.second)
                            else if (route != null) onNavigateRoute(route)
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = Color(0xFF0E1318),
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("sunnah_moment_primary_btn"),
                    ) {
                        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(moment.primaryActionLabel(lang), fontWeight = FontWeight.Bold)
                    }
                    val secRoute = moment.secondaryActionRoute
                    val secLabel = moment.secondaryActionLabel(lang)
                    if (secRoute != null && secLabel != null) {
                        OutlinedButton(
                            onClick = { onNavigateRoute(secRoute) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("sunnah_moment_secondary_btn"),
                        ) {
                            Text(secLabel)
                        }
                    }
                }
            }
        }
    }
}
