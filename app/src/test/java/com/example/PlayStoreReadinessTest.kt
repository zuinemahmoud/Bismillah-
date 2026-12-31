package com.example

import android.Manifest
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PlayStoreReadinessTest {

    @Test
    fun manifestDeclaresZeroProhibitedOrBroadStoragePermissions() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
        }
        val declared = pkgInfo.requestedPermissions?.toSet().orEmpty()

        val prohibited = setOf(
            "android.permission.BIND_ACCESSIBILITY_SERVICE",
            "android.permission.REQUEST_INSTALL_PACKAGES",
            "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE",
            "android.permission.READ_CALL_LOG",
            "android.permission.WRITE_CALL_LOG",
            "android.permission.PROCESS_OUTGOING_CALLS",
            "android.permission.READ_SMS",
            "android.permission.SEND_SMS",
            "android.permission.WRITE_SMS",
            "android.permission.RECEIVE_SMS",
            "android.permission.RECEIVE_WAP_PUSH",
            "android.permission.RECEIVE_MMS",
            "android.permission.MANAGE_EXTERNAL_STORAGE",
            "android.permission.READ_EXTERNAL_STORAGE",
            "android.permission.READ_MEDIA_IMAGES",
            "android.permission.READ_MEDIA_VIDEO",
            "android.permission.QUERY_ALL_PACKAGES",
            "com.google.android.gms.permission.AD_ID",
        )
        prohibited.forEach { perm ->
            assertFalse("Play-prohibited or broad permission present: $perm", declared.contains(perm))
        }
        assertTrue(declared.contains(Manifest.permission.INTERNET))
        assertTrue(declared.contains(Manifest.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK))
    }

    @Test
    fun applicationMetadataEnforcesHttpsCleanTitleAndMediaForegroundType() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Bismillah", appName)
        assertTrue("Play title must be <= 30 chars", appName.length <= 30)

        val appInfo = context.applicationInfo
        assertEquals(
            "Cleartext HTTP traffic must remain disabled for Play Store",
            0,
            appInfo.flags and ApplicationInfo.FLAG_USES_CLEARTEXT_TRAFFIC
        )

        val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(PackageManager.GET_SERVICES.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_SERVICES)
        }
        val audioService = pkgInfo.services?.firstOrNull {
            it.name.endsWith("QuranAudioService")
        }
        assertNotNull("QuranAudioService must be declared", audioService)
        assertTrue(
            "QuranAudioService must declare mediaPlayback foregroundServiceType",
            (audioService!!.foregroundServiceType and ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK) != 0
        )
    }

    @Test
    fun launcherIconsAndWidgetDescriptionsResolveWithoutPlaceholders() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertNotNull(context.getDrawable(R.mipmap.ic_launcher))
        assertNotNull(context.getDrawable(R.mipmap.ic_launcher_round))

        val descIds = listOf(
            R.string.widget_desc_prayer,
            R.string.widget_desc_prayer_compact,
            R.string.widget_desc_prayer_circle,
            R.string.widget_desc_istighfar,
            R.string.widget_desc_hisn,
            R.string.widget_desc_shortcuts,
            R.string.widget_desc_quran_resume,
            R.string.widget_desc_tasbih,
            R.string.widget_desc_hadith_day,
            R.string.widget_desc_al_faqih,
        )
        descIds.forEach { resId ->
            val value = context.getString(resId)
            assertTrue("Widget description resource $resId must not be blank", value.isNotBlank())
        }
    }
}
