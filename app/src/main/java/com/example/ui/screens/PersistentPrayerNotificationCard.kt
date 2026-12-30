package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.preferences.UserSettings
import com.example.i18n.convertDigits
import com.example.i18n.pickLang
import com.example.service.PersistentPrayerNotificationManager
import com.example.service.PrayerAlarmScheduler
import com.example.util.AndroidCompatHelper
import kotlinx.coroutines.delay

/**
 * LOT 1 settings card for the Persistent Pre-Prayer Countdown Notification.
 * Displays an accurate live preview with fixed green (#129444) countdown text,
 * Android 13+ notification permission check, Android 14+ swipe disclosure,
 * and toggles for enabling/following prayer/city/chronometer.
 */
@Composable
fun PersistentPrayerNotificationCard(
    settings: UserSettings,
    onUpdateConfig: (
        enabled: Boolean?,
        showFollowing: Boolean?,
        showCity: Boolean?,
        useChronometer: Boolean?,
    ) -> Unit,
    onRefreshNow: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    var hasNotifPermission by remember { mutableStateOf(AndroidCompatHelper.hasNotificationPermission(context)) }
    val exactGranted = remember { PrayerAlarmScheduler.canScheduleExactAlarms(context) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        if (granted) {
            onUpdateConfig(true, null, null, null)
            onRefreshNow()
        }
    }

    val nowMs = com.example.ui.components.rememberLifecycleTimeMillis(1_000L)
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner, context) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                hasNotifPermission = AndroidCompatHelper.hasNotificationPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val previewState = remember(
        nowMs / 1_000L,
        settings.language,
        settings.use24HourFormat,
        settings.useArabicIndicNumerals,
        settings.useCustomLocation,
        settings.selectedCityId,
        settings.customLat,
        settings.customLng,
        settings.customTimeZoneId,
        settings.calculationMethodId,
        settings.asrJuristic,
        settings.highLatitudeRule,
        settings.prayerSource,
        settings.alAdhanCachedJson,
        settings.fajrOffsetMin,
        settings.dhuhrOffsetMin,
        settings.asrOffsetMin,
        settings.maghribOffsetMin,
        settings.ishaOffsetMin,
        settings.persistentPrayerNotifShowFollowing,
        settings.persistentPrayerNotifShowCity,
        settings.persistentPrayerNotifUseChronometer,
        exactGranted,
    ) {
        PersistentPrayerNotificationManager.computeCountdownState(
            settings = settings,
            nowMs = nowMs,
            exactAlarmGranted = exactGranted,
        )
    }

    val fixedGreen = Color(PersistentPrayerNotificationManager.FIXED_COUNTDOWN_GREEN_HEX)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = null,
                        tint = fixedGreen,
                    )
                    Column {
                        Text(
                            text = pickLang(
                                lang,
                                "الإشعار الدائم قبل الصلاة",
                                "Notification permanente avant la prière",
                                "Persistent Pre-Prayer Notification",
                                "Notificación permanente antes de la oración",
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = pickLang(
                                lang,
                                "قناة صامتة دون خدمة في المقدمة أو استنزاف للبطارية",
                                "Canal silencieux · Chronometer sans service au premier plan",
                                "Silent channel · Native Chronometer with no foreground service",
                                "Canal silencioso · Cronómetro sin servicio en primer plano",
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Switch(
                    checked = settings.persistentPrayerNotifEnabled,
                    onCheckedChange = { wantEnable ->
                        if (wantEnable && !hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onUpdateConfig(wantEnable, null, null, null)
                        }
                    },
                    modifier = Modifier.testTag("persistent_notif_enabled_switch"),
                )
            }

            if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Text(
                                text = pickLang(
                                    lang,
                                    "إذن الإشعارات مطلوب لعرض شريط العدّ التنازلي الدائم.",
                                    "L'autorisation de notifications est requise pour afficher le compte à rebours permanent.",
                                    "Notification permission is required to display the ongoing countdown.",
                                    "Se requiere permiso de notificaciones para mostrar la cuenta atrás.",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        Button(
                            onClick = { notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("persistent_notif_permission_btn"),
                        ) {
                            Text(pickLang(lang, "السماح بالإشعارات", "Autoriser les notifications", "Allow notifications", "Permitir notificaciones"))
                        }
                    }
                }
            }

            // Live notification preview (mimics the RemoteViews card)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.9.dp, fixedGreen.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth().testTag("persistent_notif_preview_card"),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = previewState.titleLine,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                        )
                        if (previewState.showCity && previewState.cityLabel.isNotBlank()) {
                            Text(
                                text = previewState.cityLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${previewState.remainingPrefix} ${
                                convertDigits(
                                    PersistentPrayerNotificationManager.formatRemainingHms(previewState.remainingMillis, false),
                                    arabicDigits,
                                )
                            }",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = fixedGreen,
                        )
                        Text(
                            text = previewState.formattedPrayerTime,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    if (previewState.showFollowing) {
                        Text(
                            text = previewState.followingLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (settings.silentMode || settings.muteAllNotifications) {
                Text(
                    text = pickLang(
                        lang,
                        "ملاحظة: التنبيهات العامة معطّلة حالياً، لذا تم إخفاء الإشعار الدائم.",
                        "Remarque : le mode silencieux ou la coupure globale des alertes masque actuellement cette notification.",
                        "Note: Global alert mute or silent mode currently hides this ongoing notification.",
                        "Nota: el silencio global oculta actualmente esta notificación.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        pickLang(lang, "عدّاد حيّ لحظي (Chronometer)", "Compteur natif en temps réel", "Live native Chronometer", "Cronómetro en vivo"),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        pickLang(
                            lang,
                            "يعرض الثواني تلقائياً داخل النظام دون إيقاظ المعالج كل ثانية.",
                            "Décompte fluide géré par Android sans réveil chaque seconde.",
                            "Smooth countdown rendered by SystemUI with zero per-second wakeups.",
                            "Cuenta atrás nativa sin despertar el sistema cada segundo.",
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = settings.persistentPrayerNotifUseChronometer,
                    onCheckedChange = { onUpdateConfig(null, null, null, it) },
                    modifier = Modifier.testTag("persistent_notif_chrono_switch"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    pickLang(lang, "إظهار الصلاة التي تليها (ثم: ...)", "Afficher la prière suivante (Ensuite : ...)", "Show following prayer (Then: ...)", "Mostrar oración siguiente"),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                Switch(
                    checked = settings.persistentPrayerNotifShowFollowing,
                    onCheckedChange = { onUpdateConfig(null, it, null, null) },
                    modifier = Modifier.testTag("persistent_notif_following_switch"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    pickLang(lang, "إظهار اسم المدينة", "Afficher la ville active", "Show active city", "Mostrar ciudad activa"),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                Switch(
                    checked = settings.persistentPrayerNotifShowCity,
                    onCheckedChange = { onUpdateConfig(null, null, it, null) },
                    modifier = Modifier.testTag("persistent_notif_city_switch"),
                )
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = pickLang(
                            lang,
                            "في أندرويد ١٤+ يمكن سحب الإشعارات المستمرة لإخفائها؛ يُعاد نشرها تلقائياً عند الصلاة التالية أو فتح التطبيق.",
                            "Sous Android 14+, le système autorise le balayage des notifications continues ; elle se réaffiche automatiquement à la prière suivante ou à l'ouverture de l'app.",
                            "On Android 14+, ongoing notifications can be swiped away by policy; it automatically restores at the next prayer or app resume.",
                            "En Android 14+, si se desliza la notificación, se restaura en la siguiente oración o al abrir la app.",
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    onRefreshNow()
                    onShowMessage(
                        pickLang(
                            lang,
                            "تم تحديث إشعار العدّ التنازلي الدائم.",
                            "Notification compte à rebours actualisée.",
                            "Persistent countdown notification refreshed.",
                            "Notificación de cuenta atrás actualizada.",
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("persistent_notif_refresh_btn"),
                shape = RoundedCornerShape(10.dp),
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    pickLang(
                        lang,
                        "تحديث الإشعار الدائم الآن",
                        "Actualiser la notification maintenant",
                        "Refresh notification now",
                        "Actualizar notificación ahora",
                    )
                )
            }
        }
    }
}
