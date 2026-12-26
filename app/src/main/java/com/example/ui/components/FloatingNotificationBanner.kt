package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.service.SoberBeepKind
import kotlinx.coroutines.delay

enum class FloatingNotifType {
    INFO,
    SUCCESS,
    REMINDER,
    WARNING;

    fun toBeepKind(): SoberBeepKind = when (this) {
        INFO -> SoberBeepKind.SOFT_CHIME
        SUCCESS -> SoberBeepKind.SUCCESS
        REMINDER -> SoberBeepKind.ALERT_BELL
        WARNING -> SoberBeepKind.WARNING
    }
}

data class FloatingNotification(
    val id: Long = System.nanoTime(),
    val message: String,
    val title: String? = null,
    val type: FloatingNotifType = inferNotifType(message),
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null,
    val durationMs: Long = 3800L,
    val playSound: Boolean = true,
) {
    companion object {
        fun inferNotifType(message: String): FloatingNotifType {
            val lower = message.lowercase()
            return when {
                lower.contains("أذان") || lower.contains("صلاة") || lower.contains("adhan") ||
                    lower.contains("prière") || lower.contains("prayer") || lower.contains("oración") ||
                    lower.contains("تذكير") || lower.contains("rappel") -> FloatingNotifType.REMINDER
                lower.contains("خطأ") || lower.contains("فشل") || lower.contains("تعذر") ||
                    lower.contains("غير متاح") || lower.contains("erreur") || lower.contains("échec") ||
                    lower.contains("error") || lower.contains("failed") || lower.contains("aucune") -> FloatingNotifType.WARNING
                lower.contains("تم ") || lower.contains("حُفظ") || lower.contains("بارك") ||
                    lower.contains("أُضيفت") || lower.contains("enregistr") || lower.contains("ajout") ||
                    lower.contains("saved") || lower.contains("logged") || lower.contains("guardado") ||
                    lower.contains("✓") -> FloatingNotifType.SUCCESS
                else -> FloatingNotifType.INFO
            }
        }
    }
}

/**
 * Refined, non-intrusive floating notification card anchored at the top safe area.
 * Supports swipe-up to dismiss, auto-dismiss, sober monochrome icon, and antique-gold border accent.
 */
@Composable
fun FloatingNotificationBanner(
    notification: FloatingNotification?,
    lang: AppLanguage,
    useArabicIndic: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(notification?.id) {
        val current = notification ?: return@LaunchedEffect
        delay(current.durationMs.coerceIn(1800L, 9000L))
        onDismiss()
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(
            visible = notification != null,
            enter = slideInVertically(
                initialOffsetY = { -it - 24 },
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
            ) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it - 24 }) + fadeOut(),
        ) {
            notification?.let { notif ->
                val goldAccent = Color(0xFFC9A23F)
                val accentColor = when (notif.type) {
                    FloatingNotifType.SUCCESS -> MaterialTheme.colorScheme.primary
                    FloatingNotifType.REMINDER -> goldAccent
                    FloatingNotifType.WARNING -> MaterialTheme.colorScheme.error
                    FloatingNotifType.INFO -> MaterialTheme.colorScheme.secondary
                }
                val icon = when (notif.type) {
                    FloatingNotifType.SUCCESS -> Icons.Outlined.CheckCircle
                    FloatingNotifType.REMINDER -> Icons.Outlined.NotificationsActive
                    FloatingNotifType.WARNING -> Icons.Outlined.WarningAmber
                    FloatingNotifType.INFO -> Icons.Outlined.Info
                }
                val defaultTitle = when (notif.type) {
                    FloatingNotifType.SUCCESS -> pickLang(lang, "تم بنجاح", "Confirmé", "Done", "Listo")
                    FloatingNotifType.REMINDER -> pickLang(lang, "تنبيه", "Rappel", "Reminder", "Aviso")
                    FloatingNotifType.WARNING -> pickLang(lang, "انتباه", "Attention", "Notice", "Atención")
                    FloatingNotifType.INFO -> pickLang(lang, "بسم الله", "Bismillah", "Bismillah", "Bismillah")
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.97f),
                    tonalElevation = 8.dp,
                    shadowElevation = 10.dp,
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 540.dp)
                        .pointerInput(notif.id) {
                            detectVerticalDragGestures { _, dragAmount ->
                                if (dragAmount < -18f) onDismiss()
                            }
                        }
                        .testTag("floating_notification_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Text(
                                text = formatLocalizedDigits(notif.title ?: defaultTitle, useArabicIndic),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = formatLocalizedDigits(notif.message, useArabicIndic),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (!notif.actionLabel.isNullOrBlank() && notif.onAction != null) {
                            Spacer(Modifier.width(2.dp))
                            TextButton(
                                onClick = {
                                    val act = notif.onAction
                                    onDismiss()
                                    act()
                                }
                            ) {
                                Text(
                                    text = notif.actionLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("floating_notification_dismiss")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = pickLang(lang, "إغلاق التنبيه", "Fermer la notification", "Dismiss notification", "Cerrar aviso"),
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
