package com.example.util

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.view.Display
import android.view.Surface
import android.appwidget.AppWidgetManager
import androidx.core.content.ContextCompat
import com.example.i18n.AppLanguage

/**
 * Pure snapshot of OS capabilities across Android 8.0 (API 26) through Android 16/17+ (API 36/37+).
 */
data class AndroidCompatProfile(
    val sdkInt: Int,
    val marketingVersion: String,
    val isSupportedRange: Boolean,
    val notificationChannelsSupported: Boolean,
    val pinWidgetSupportedApi: Boolean,
    val runtimeNotificationPermissionRequired: Boolean,
    val predictiveBackSupported: Boolean,
    val fgsMediaPlaybackTypeRequired: Boolean,
    val edgeToEdgeEnforcedByOs: Boolean,
    val vibrationEffectSupported: Boolean,
    val vibratorManagerSupported: Boolean,
    val scopedStorageActive: Boolean,
)

/**
 * Centralized backward- and forward-compatibility helper ensuring smooth operation
 * from Android 8.0 (Oreo, API 26) — and down to minSdk 24 — through the latest Android releases.
 */
object AndroidCompatHelper {

    const val MIN_TARGETED_COMPAT_API = Build.VERSION_CODES.O // 26 (Android 8.0)

    fun computeCompatProfile(sdkInt: Int = Build.VERSION.SDK_INT): AndroidCompatProfile {
        return AndroidCompatProfile(
            sdkInt = sdkInt,
            marketingVersion = androidVersionLabel(sdkInt),
            isSupportedRange = sdkInt >= MIN_TARGETED_COMPAT_API,
            notificationChannelsSupported = sdkInt >= Build.VERSION_CODES.O,
            pinWidgetSupportedApi = sdkInt >= Build.VERSION_CODES.O,
            runtimeNotificationPermissionRequired = sdkInt >= Build.VERSION_CODES.TIRAMISU,
            predictiveBackSupported = sdkInt >= Build.VERSION_CODES.TIRAMISU,
            fgsMediaPlaybackTypeRequired = sdkInt >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE,
            edgeToEdgeEnforcedByOs = sdkInt >= Build.VERSION_CODES.VANILLA_ICE_CREAM,
            vibrationEffectSupported = sdkInt >= Build.VERSION_CODES.O,
            vibratorManagerSupported = sdkInt >= Build.VERSION_CODES.S,
            scopedStorageActive = sdkInt >= Build.VERSION_CODES.Q,
        )
    }

    fun androidVersionLabel(sdkInt: Int = Build.VERSION.SDK_INT): String = when (sdkInt) {
        24 -> "7.0"
        25 -> "7.1"
        26 -> "8.0"
        27 -> "8.1"
        28 -> "9"
        29 -> "10"
        30 -> "11"
        31 -> "12"
        32 -> "12L"
        33 -> "13"
        34 -> "14"
        35 -> "15"
        36 -> "16"
        else -> if (sdkInt > 36) "${sdkInt - 20}+" else "$sdkInt"
    }

    fun compatBadgeLabel(lang: AppLanguage, sdkInt: Int = Build.VERSION.SDK_INT): String {
        val ver = androidVersionLabel(sdkInt)
        return when (lang) {
            AppLanguage.AR -> "أندرويد $ver (متوافق 8.0+)"
            AppLanguage.FR -> "Android $ver (Compatible 8.0+)"
            AppLanguage.EN -> "Android $ver (8.0+ Compatible)"
            AppLanguage.ES -> "Android $ver (Compatible 8.0+)"
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun canPinWidgets(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        return runCatching {
            AppWidgetManager.getInstance(context).isRequestPinAppWidgetSupported
        }.getOrDefault(false)
    }

    /**
     * Safely requests launcher widget pinning on Android 8.0+ (API 26+) with an explicit
     * in-method SDK check so Android Lint [NewApi] stays clean for minSdk 24.
     */
    fun requestPinAppWidget(context: Context, provider: ComponentName): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        return runCatching {
            val mgr = AppWidgetManager.getInstance(context)
            mgr.isRequestPinAppWidgetSupported && mgr.requestPinAppWidget(provider, null, null)
        }.getOrDefault(false)
    }

    fun getScreenRotation(context: Context): Int {
        val dm = context.getSystemService(DisplayManager::class.java)
        return dm?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
    }

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return true
        return runCatching { pm.isIgnoringBatteryOptimizations(context.packageName) }.getOrDefault(true)
    }

    /**
     * Opens system notification settings cleanly on Android 8.0+ with fallback to app details.
     */
    fun openAppNotificationSettings(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }.onFailure {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            }
        }
    }

    /**
     * Safe, sober haptic pulse across Android 7–16+ (VibratorManager API 31+, VibrationEffect API 26+, legacy fallback).
     */
    fun triggerSoberHaptic(context: Context, isStrong: Boolean = false) {
        runCatching {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator == null || !vibrator.hasVibrator()) return@runCatching
            val ms = if (isStrong) 36L else 18L
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val amp = if (isStrong) 140 else 80
                vibrator.vibrate(VibrationEffect.createOneShot(ms, amp))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(ms)
            }
        }
    }
}
