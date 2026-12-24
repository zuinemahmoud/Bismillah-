package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.catalog.IslamicCatalog
import com.example.data.preferences.UserSettings
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface as AndroidSurface
import androidx.compose.ui.platform.LocalView
import com.example.domain.AsrJuristic
import com.example.domain.DailyPrayerTimes
import com.example.domain.PrayerMethod
import com.example.domain.PrayerName
import com.example.domain.PrayerTimeCalculator
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.ui.RafiqViewModel
import com.example.ui.theme.AlignedGreen
import com.example.ui.theme.LocalReadingVisuals
import kotlin.math.abs

@Composable
fun PrayerAndQiblaScreen(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    prayerTimes: DailyPrayerTimes,
    startOnQibla: Boolean = false,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    val context = LocalContext.current
    var tabIndex by remember { mutableIntStateOf(if (startOnQibla) 1 else 0) }
    val city = com.example.data.catalog.IslamicCatalogExtras.allCities.find { it.id == settings.selectedCityId }
        ?: com.example.data.catalog.IslamicCatalogExtras.allCities.first()

    val notifPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            viewModel.setAdhanEnabled(true)
            viewModel.scheduleAdhanNotifications()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(4.dp)) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(if (tabIndex == 0) s.prayerTimes else s.qiblaDirection, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        PrimaryTabRow(selectedTabIndex = tabIndex) {
            Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text(s.prayerTimes) })
            Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text(s.qibla) })
        }

        if (tabIndex == 0) {
            val hijri = remember { PrayerTimeCalculator.gregorianToHijri() }
            val nextPair = prayerTimes.nextPrayer(System.currentTimeMillis())

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Summary
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(hijri.format(settings.language.code), style = MaterialTheme.typography.labelLarge, color = LocalReadingVisuals.current.mushafBorder)
                            Text(
                                "${if (settings.language == AppLanguage.AR) city.nameAr else city.nameLatin} · ${city.country}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Text(
                                "${s.imsak}: ${prayerTimes.formatTime(prayerTimes.imsakMillis)}  ·  ${s.sunrise}: ${prayerTimes.formatTime(prayerTimes.sunriseMillis)}  ·  ${s.iftar}: ${prayerTimes.formatTime(prayerTimes.iftarMillis)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                // 5 prayers detailed rows with daily check-off toggle
                items(prayerTimes.listOfFive()) { (name, ms) ->
                    val isNext = name == nextPair.first
                    val isChecked = name.name in settings.dailyPrayersChecked
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.toggleDailyPrayerChecked(name.name) },
                        shape = RoundedCornerShape(16.dp),
                        color = when {
                            isNext -> MaterialTheme.colorScheme.primaryContainer
                            isChecked -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                            else -> MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(
                            if (isNext) 1.4.dp else 0.6.dp,
                            if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (isChecked) "✓" else "○",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    prayerDisplayName(name, s),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                prayerTimes.formatTime(ms),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // City selector (Moroccan cities first!)
                item {
                    Spacer(Modifier.height(4.dp))
                    Text(s.cityLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(com.example.data.catalog.IslamicCatalogExtras.allCities, key = { it.id }) { c ->
                            FilterChip(
                                selected = c.id == settings.selectedCityId,
                                onClick = { viewModel.setCity(c.id) },
                                label = { Text(if (settings.language == AppLanguage.AR) c.nameAr else c.nameLatin) }
                            )
                        }
                    }
                }

                // Method selector (Habous Morocco default)
                item {
                    Text(s.methodLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PrayerMethod.entries, key = { it.id }) { m ->
                            FilterChip(
                                selected = m.id == settings.calculationMethodId,
                                onClick = { viewModel.setCalculationMethod(m.id) },
                                label = {
                                    Text(
                                        when (settings.language) {
                                            AppLanguage.AR -> m.labelAr
                                            AppLanguage.EN -> m.labelEn
                                            AppLanguage.FR -> m.labelFr
                                        }
                                    )
                                }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("École juridique pour Asr", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AsrJuristic.entries.forEach { school ->
                            FilterChip(
                                selected = settings.asrJuristic.equals(school.id, ignoreCase = true),
                                onClick = { viewModel.setAsrJuristic(school.id) },
                                label = {
                                    Text(
                                        when (settings.language) {
                                            AppLanguage.AR -> school.labelAr
                                            AppLanguage.EN -> school.labelEn
                                            AppLanguage.FR -> school.labelFr
                                        },
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier.testTag("asr_school_${school.id.lowercase()}")
                            )
                        }
                    }
                }

                // Adhan Settings
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(s.adhanNotifications, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                Switch(
                                    checked = settings.adhanEnabled,
                                    onCheckedChange = { enable ->
                                        if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                        ) {
                                            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            viewModel.setAdhanEnabled(enable)
                                        }
                                    }
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(s.fajrSpecialSound, style = MaterialTheme.typography.bodyMedium)
                                Switch(checked = settings.fajrAdhanSpecial, onCheckedChange = { viewModel.setFajrAdhanSpecial(it) })
                            }
                            if (settings.adhanEnabled) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val perPrayer = listOf(
                                        PrayerName.FAJR to settings.adhanFajr,
                                        PrayerName.DHUHR to settings.adhanDhuhr,
                                        PrayerName.ASR to settings.adhanAsr,
                                        PrayerName.MAGHRIB to settings.adhanMaghrib,
                                        PrayerName.ISHA to settings.adhanIsha,
                                    )
                                    items(perPrayer, key = { it.first.name }) { (pName, enabled) ->
                                        FilterChip(
                                            selected = enabled,
                                            onClick = { viewModel.setPrayerAdhanEnabled(pName, !enabled) },
                                            label = { Text(prayerDisplayName(pName, s)) }
                                        )
                                    }
                                }
                            }
                            Text(
                                "${s.preReminder} (distinct de l'Adhan) : ${if (settings.preReminderMinutes == 0) "Désactivé" else "${settings.preReminderMinutes} min avant"}",
                                style = MaterialTheme.typography.labelLarge
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(listOf(0, 5, 10, 15, 30, 45)) { min ->
                                    FilterChip(
                                        selected = settings.preReminderMinutes == min,
                                        onClick = { viewModel.setPreReminderMinutes(min) },
                                        label = { Text(if (min == 0) "Off" else "${min}m") }
                                    )
                                }
                            }
                            if (settings.preReminderMinutes > 0) {
                                androidx.compose.material3.Slider(
                                    value = settings.preReminderMinutes.toFloat(),
                                    onValueChange = { viewModel.setPreReminderMinutes(it.toInt()) },
                                    valueRange = 1f..120f,
                                    modifier = Modifier.testTag("pre_reminder_slider")
                                )
                                Text("Rappel préalable par prière :", style = MaterialTheme.typography.labelMedium)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val prePerPrayer = listOf(
                                        PrayerName.FAJR to settings.preRemindFajr,
                                        PrayerName.DHUHR to settings.preRemindDhuhr,
                                        PrayerName.ASR to settings.preRemindAsr,
                                        PrayerName.MAGHRIB to settings.preRemindMaghrib,
                                        PrayerName.ISHA to settings.preRemindIsha,
                                    )
                                    items(prePerPrayer, key = { "pre_${it.first.name}" }) { (pName, enabled) ->
                                        FilterChip(
                                            selected = enabled,
                                            onClick = { viewModel.setPrayerPreReminderEnabled(pName, !enabled) },
                                            label = { Text(prayerDisplayName(pName, s)) },
                                            modifier = Modifier.testTag("pre_remind_${pName.name.lowercase()}")
                                        )
                                    }
                                }
                            }
                            Text("Son des alertes :", style = MaterialTheme.typography.labelMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("default" to "Défaut", "alarm" to "Alarme", "silent" to "Silencieux").forEach { (mode, lbl) ->
                                    FilterChip(
                                        selected = settings.prayerSoundMode == mode,
                                        onClick = { viewModel.setPrayerSoundMode(mode) },
                                        label = { Text(lbl) }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Vibration des rappels & Adhan", style = MaterialTheme.typography.bodyMedium)
                                Switch(checked = settings.prayerVibrate, onCheckedChange = { viewModel.setPrayerVibrate(it) })
                            }
                            OutlinedButton(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        viewModel.testAdhanAlert()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("test_adhan_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(s.testAdhan)
                            }
                            Text(
                                "Horaires calculés localement (hors ligne) selon la ville choisie. Les alertes utilisent AlarmManager compatible Google Play (l'optimisation batterie Android peut décaler de quelques minutes selon le constructeur).",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            QiblaCompassView(cityLat = city.latitude, cityLng = city.longitude, cityName = city.nameLatin)
        }
    }
}

@Composable
private fun QiblaCompassView(cityLat: Double, cityLng: Double, cityName: String) {
    val s = LocalStrings.current
    val context = LocalContext.current
    val qiblaBearing = remember(cityLat, cityLng) { PrayerTimeCalculator.qiblaBearingDegrees(cityLat, cityLng).toFloat() }
    val distanceKm = remember(cityLat, cityLng) { PrayerTimeCalculator.distanceToKaabaKm(cityLat, cityLng).toInt() }

    var azimuth by remember { mutableFloatStateOf(0f) }
    var lowAccuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_HIGH) }
    var hasSensor by remember { androidx.compose.runtime.mutableStateOf(true) }
    val animatedAzimuth by animateFloatAsState(targetValue = -azimuth, animationSpec = spring(), label = "azimuth")
    val view = LocalView.current

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val dm = context.getSystemService(DisplayManager::class.java)
        val rotSensor = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val mag = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        hasSensor = rotSensor != null || (accel != null && mag != null)
        val gValues = FloatArray(3)
        val mValues = FloatArray(3)
        val rMat = FloatArray(9)
        val remapMat = FloatArray(9)
        val orient = FloatArray(3)
        var hasLast = false
        var smoothedDeg = 0f

        fun updateSmoothed(rawDeg: Float) {
            val normalized = (rawDeg + 360f) % 360f
            if (!hasLast) {
                smoothedDeg = normalized
                hasLast = true
            } else {
                // Shortest angular delta + low-pass damping against magnetic jitter
                var delta = normalized - smoothedDeg
                while (delta > 180f) delta -= 360f
                while (delta < -180f) delta += 360f
                smoothedDeg = (smoothedDeg + delta * 0.18f + 360f) % 360f
            }
            azimuth = smoothedDeg
        }

        fun applyDisplayRemap(src: FloatArray, dst: FloatArray): FloatArray {
            val rotation = dm?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation
                ?: view.display?.rotation
                ?: AndroidSurface.ROTATION_0
            val (axisX, axisY) = when (rotation) {
                AndroidSurface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                AndroidSurface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                AndroidSurface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
            }
            return if (SensorManager.remapCoordinateSystem(src, axisX, axisY, dst)) dst else src
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rMat, event.values)
                        val mapped = applyDisplayRemap(rMat, remapMat)
                        SensorManager.getOrientation(mapped, orient)
                        updateSmoothed(Math.toDegrees(orient[0].toDouble()).toFloat())
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gValues, 0, 3)
                        if (SensorManager.getRotationMatrix(rMat, null, gValues, mValues)) {
                            val mapped = applyDisplayRemap(rMat, remapMat)
                            SensorManager.getOrientation(mapped, orient)
                            updateSmoothed(Math.toDegrees(orient[0].toDouble()).toFloat())
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, mValues, 0, 3)
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                lowAccuracy = accuracy
            }
        }
        if (rotSensor != null) {
            sm.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_UI)
        } else if (accel != null && mag != null) {
            sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
            sm.registerListener(listener, mag, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose { sm.unregisterListener(listener) }
    }

    val diffToQibla = abs(((azimuth - qiblaBearing + 540f) % 360f) - 180f)
    val aligned = hasSensor && diffToQibla < 8f
    val accentColor = LocalReadingVisuals.current.mushafBorder

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().height(170.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.primary
        ) {
            Box {
                Image(
                    painter = painterResource(id = R.drawable.img_kaaba_night),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.35f),
                                LocalReadingVisuals.current.heroScrimStart,
                            )
                        )
                    )
                )
                Column(
                    modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
                ) {
                    Text(cityName, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        "Qibla: ${qiblaBearing.toInt()}° · $distanceKm km → Kaaba",
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor
                    )
                }
            }
        }

        if (!hasSensor) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Text(
                        "Capteur boussole / magnétomètre absent sur cet appareil. Utilisez le relèvement géographique calculé : ${qiblaBearing.toInt()}° depuis le Nord vrai ($distanceKm km vers la Kaaba).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // Animated Compass Rose
        Box(
            modifier = Modifier.size(250.dp),
            contentAlignment = Alignment.Center
        ) {
            val primaryColor = MaterialTheme.colorScheme.primary
            val outlineColor = MaterialTheme.colorScheme.outline
            val northColor = MaterialTheme.colorScheme.error
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = size.minDimension / 2f - 12f
                val cx = size.width / 2f
                val cy = size.height / 2f
                drawCircle(
                    color = if (aligned) AlignedGreen.copy(alpha = 0.14f) else primaryColor.copy(alpha = 0.06f),
                    radius = radius
                )
                drawCircle(
                    color = if (aligned) AlignedGreen else outlineColor.copy(alpha = 0.5f),
                    radius = radius,
                    style = Stroke(width = 4f)
                )
                rotate(degrees = if (hasSensor) animatedAzimuth else 0f, pivot = Offset(cx, cy)) {
                    // North tick
                    drawLine(
                        color = northColor,
                        start = Offset(cx, cy - radius),
                        end = Offset(cx, cy - radius + 24f),
                        strokeWidth = 8f
                    )
                    // Qibla needle
                    rotate(degrees = qiblaBearing, pivot = Offset(cx, cy)) {
                        drawLine(
                            color = accentColor,
                            start = Offset(cx, cy),
                            end = Offset(cx, cy - radius + 28f),
                            strokeWidth = 10f
                        )
                        drawCircle(color = accentColor, radius = 16f, center = Offset(cx, cy - radius + 30f))
                    }
                }
                drawCircle(color = primaryColor, radius = 12f, center = Offset(cx, cy))
            }
            Text(
                text = if (aligned) "✓ QIBLA" else "${qiblaBearing.toInt()}°",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (aligned) AlignedGreen else MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp)
            )
        }

        if (hasSensor && lowAccuracy <= SensorManager.SENSOR_STATUS_ACCURACY_LOW) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                    Text(s.qiblaCalibrationTip, style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
            Text(s.qiblaCalibrationTip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
