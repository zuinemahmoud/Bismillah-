package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.catalog.RadioCategory
import com.example.data.catalog.WorldRadioStation
import com.example.data.preferences.UserSettings
import com.example.i18n.pickLang
import com.example.ui.RafiqViewModel
import com.example.ui.components.formatLocalizedDigits

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorldRadioScreen(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val stations by viewModel.worldRadios.collectAsStateWithLifecycle()
    val isLoading by viewModel.radioLoading.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = pickLang(
                                lang,
                                "إذاعات إسلامية مباشرة",
                                "Radios islamiques en direct",
                                "Live Islamic Radios",
                                "Radios islámicas en vivo"
                            ),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = formatLocalizedDigits(
                                pickLang(
                                    lang,
                                    "${stations.size} محطة مجانية حول العالم",
                                    "${stations.size} stations gratuites dans le monde",
                                    "${stations.size} free worldwide stations",
                                    "${stations.size} emisoras gratuitas en el mundo"
                                ),
                                arabicDigits
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("radio_back_button")) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = pickLang(lang, "رجوع", "Retour", "Back", "Volver")
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.refreshLiveRadios() },
                        enabled = !isLoading,
                        modifier = Modifier.testTag("radio_refresh_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(
                                Icons.Filled.Refresh,
                                contentDescription = pickLang(
                                    lang,
                                    "تحديث المحطات المباشرة",
                                    "Charger plus de stations en direct",
                                    "Load more live stations",
                                    "Cargar más emisoras en vivo"
                                )
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        com.example.ui.components.SoberScreenBackdrop(
            darkImageRes = com.example.R.drawable.img_bg_dark_motif,
            darkAlpha = 0.34f,
            modifier = Modifier.padding(padding),
        ) {
            WorldRadioContent(
                viewModel = viewModel,
                settings = settings,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun WorldRadioContent(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    modifier: Modifier = Modifier,
) {
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val fmt: (String) -> String = { raw -> formatLocalizedDigits(raw, arabicDigits) }
    val stations by viewModel.worldRadios.collectAsStateWithLifecycle()
    val isLoading by viewModel.radioLoading.collectAsStateWithLifecycle()
    val errorMsg by viewModel.radioError.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf(RadioCategory.ALL) }

    val favorites = settings.favoriteRadioIds

    val filtered = remember(stations, searchQuery, selectedCategory, favorites, lang) {
        val q = searchQuery.trim().lowercase()
        stations.filter { st ->
            val catOk = when (selectedCategory) {
                RadioCategory.ALL -> true
                RadioCategory.FAVORITES -> st.id in favorites
                else -> st.category == selectedCategory
            }
            if (!catOk) return@filter false
            if (q.isEmpty()) true
            else {
                st.name(lang).lowercase().contains(q) ||
                    st.desc(lang).lowercase().contains(q) ||
                    st.nameAr.lowercase().contains(q) ||
                    st.nameFr.lowercase().contains(q) ||
                    st.nameEn.lowercase().contains(q)
            }
        }
    }

    val isRadioPlaying = audioState.isRadio
    val activeTitle = audioState.title
    val activeRadioId = audioState.activeRadioId
    val activeStation = remember(stations, activeRadioId, activeTitle, lang) {
        if (activeRadioId != null) stations.find { it.id == activeRadioId }
        else stations.find { it.name(lang) == activeTitle }
    }
    var lastSelectedStationId by rememberSaveable { mutableStateOf<String?>(null) }
    val retryStation = activeStation ?: stations.find { it.id == lastSelectedStationId }
    val playbackError = audioState.errorMessage?.takeIf {
        isRadioPlaying || it == "INVALID_RADIO_URL" || it.startsWith("STREAM_UNAVAILABLE")
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Now Playing live banner with Sleep Timer
        if (isRadioPlaying && activeTitle.isNotBlank()) {
            item(key = "now_playing") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.error)
                            )
                            Text(
                                text = pickLang(lang, "بث مباشر الآن", "EN DIRECT", "LIVE NOW", "EN VIVO"),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.weight(1f))
                            IconButton(
                                onClick = { viewModel.audio.togglePlayPause() },
                                modifier = Modifier.testTag("radio_toggle_play")
                            ) {
                                Icon(
                                    if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = pickLang(lang, "تشغيل أو إيقاف مؤقت", "Lecture ou pause", "Play or pause", "Reproducir o pausar")
                                )
                            }
                            IconButton(
                                onClick = { viewModel.audio.stopAndClear() },
                                modifier = Modifier.testTag("radio_stop_button")
                            ) {
                                Icon(
                                    Icons.Filled.Stop,
                                    contentDescription = pickLang(lang, "إيقاف البث", "Arrêter", "Stop", "Detener")
                                )
                            }
                        }
                        Text(
                            text = fmt(activeTitle),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        if (audioState.subtitle.isNotBlank()) {
                            Text(
                                text = fmt(audioState.subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Filled.Timer,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            val timerOptions = listOf(0, 15, 30, 60)
                            timerOptions.forEach { mins ->
                                val label = if (mins == 0) {
                                    pickLang(lang, "إيقاف المؤقّت", "Arrêt", "Off", "Apagado")
                                } else {
                                    fmt(pickLang(lang, "$mins د", "$mins min", "${mins}m", "${mins}m"))
                                }
                                val isSelected = (mins == 0 && audioState.sleepTimerRemainingSec == 0) ||
                                    (mins > 0 && audioState.sleepTimerRemainingSec in ((mins - 1) * 60 + 1)..(mins * 60))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { viewModel.audio.setSleepTimer(mins) }
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live catalog refresh banner
        item(key = "sync_banner") {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        Icons.Filled.Radio,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pickLang(
                                lang,
                                "إذاعات مجانية من مختلف أنحاء العالم",
                                "Stations gratuites du monde entier",
                                "Free stations worldwide",
                                "Emisoras gratuitas de todo el mundo"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = fmt(
                                pickLang(
                                    lang,
                                    "حدّث القائمة لتحميل أكثر من 170 إذاعة مباشرة",
                                    "Actualisez pour charger plus de 170 radios en direct",
                                    "Refresh to load over 170 live broadcasts",
                                    "Actualiza para cargar más de 170 radios en vivo"
                                )
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(
                        onClick = { viewModel.refreshLiveRadios() },
                        enabled = !isLoading,
                        modifier = Modifier.testTag("radio_sync_all_button")
                    ) {
                        Text(pickLang(lang, "تحديث", "Actualiser", "Refresh", "Actualizar"))
                    }
                }
            }
        }

        if (playbackError != null) {
            item(key = "playback_error") {
                val localizedPlaybackError = when {
                    playbackError == "INVALID_RADIO_URL" -> pickLang(
                        lang,
                        "رابط هذا البث غير آمن أو غير صالح (يتطلب اتصالاً مشفرًا).",
                        "URL de flux invalide ou non sécurisée (HTTPS requis).",
                        "Invalid or insecure stream URL (HTTPS required).",
                        "URL de transmisión no válida o insegura (se requiere HTTPS)."
                    )
                    playbackError == "AUDIO_SERVICE_UNAVAILABLE" -> pickLang(
                        lang,
                        "خدمة الصوت غير متاحة حالياً. أعد المحاولة.",
                        "Service audio indisponible pour le moment. Réessayez.",
                        "Audio service is currently unavailable. Please retry.",
                        "Servicio de audio no disponible ahora. Reintenta."
                    )
                    playbackError.startsWith("STREAM_UNAVAILABLE") -> pickLang(
                        lang,
                        "تعذّر تشغيل هذا البث المباشر حالياً. تحقق من الشبكة أو جرّب إذاعة أخرى.",
                        "Ce flux direct est temporairement indisponible. Vérifiez votre connexion ou essayez une autre station.",
                        "This live stream is temporarily unavailable. Check your connection or try another station.",
                        "Esta transmisión en vivo no está disponible ahora. Verifica tu conexión o prueba otra emisora."
                    )
                    else -> playbackError
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("radio_playback_error_card")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = localizedPlaybackError,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        if (retryStation != null) {
                            TextButton(
                                onClick = { viewModel.playWorldRadio(retryStation) },
                                modifier = Modifier.testTag("radio_playback_retry_button")
                            ) {
                                Text(pickLang(lang, "إعادة المحاولة", "Réessayer", "Retry", "Reintentar"))
                            }
                        } else {
                            TextButton(onClick = { viewModel.audio.stopAndClear() }) {
                                Text(pickLang(lang, "إغلاق", "Fermer", "Close", "Cerrar"))
                            }
                        }
                    }
                }
            }
        }

        if (errorMsg != null) {
            item(key = "error") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = errorMsg.orEmpty(),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { viewModel.refreshLiveRadios() }) {
                            Text(pickLang(lang, "إعادة المحاولة", "Réessayer", "Retry", "Reintentar"))
                        }
                    }
                }
            }
        }

        // Search bar
        item(key = "search") {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("radio_search_input"),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                placeholder = {
                    Text(
                        pickLang(
                            lang,
                            "ابحث عن إذاعة أو قارئ…",
                            "Rechercher une radio ou un récitateur…",
                            "Search a radio or reciter…",
                            "Buscar una radio o recitador…"
                        )
                    )
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = pickLang(lang, "مسح", "Effacer", "Clear", "Borrar"))
                        }
                    }
                }
            )
        }

        // Category chips
        item(key = "categories") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(RadioCategory.entries) { cat ->
                    val count = when (cat) {
                        RadioCategory.ALL -> stations.size
                        RadioCategory.FAVORITES -> stations.count { it.id in favorites }
                        else -> stations.count { it.category == cat }
                    }
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(fmt("${cat.label(lang)} ($count)")) },
                        modifier = Modifier.testTag("radio_cat_${cat.name.lowercase()}")
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item(key = "empty") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Filled.Radio,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (selectedCategory == RadioCategory.FAVORITES) {
                            pickLang(
                                lang,
                                "لا توجد إذاعات في المفضلة بعد.",
                                "Aucune radio favorite pour le moment.",
                                "No favorite radios yet.",
                                "Aún no hay radios favoritas."
                            )
                        } else {
                            pickLang(
                                lang,
                                "لا توجد نتائج مطابقة.",
                                "Aucune station trouvée.",
                                "No matching stations found.",
                                "No se encontraron emisoras."
                            )
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { station ->
                val isFav = station.id in favorites
                val isCurrent = isRadioPlaying && (
                    if (activeRadioId != null) activeRadioId == station.id
                    else activeTitle == station.name(lang)
                )
                RadioStationCard(
                    station = station,
                    settings = settings,
                    isFavorite = isFav,
                    isCurrent = isCurrent,
                    isPlaying = isCurrent && audioState.isPlaying,
                    onPlay = {
                        lastSelectedStationId = station.id
                        if (isCurrent) viewModel.audio.togglePlayPause()
                        else viewModel.playWorldRadio(station)
                    },
                    onToggleFavorite = { viewModel.toggleFavoriteRadio(station.id) }
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun RadioStationCard(
    station: WorldRadioStation,
    settings: UserSettings,
    isFavorite: Boolean,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val lang = settings.language
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrent) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onPlay() }
            .testTag("radio_station_${station.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = pickLang(lang, "تشغيل", "Écouter", "Listen", "Escuchar"),
                        tint = if (isCurrent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = formatLocalizedDigits(station.name(lang), settings.useArabicIndicNumerals),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatLocalizedDigits(station.desc(lang), settings.useArabicIndicNumerals),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (station.isLiveProbed) {
                        pickLang(
                            lang,
                            "بث مختبَر • اتصال آمن",
                            "Flux testé • HTTPS",
                            "Probed stream • HTTPS",
                            "Transmisión verificada • HTTPS"
                        )
                    } else {
                        pickLang(
                            lang,
                            "دليل مباشر • اتصال آمن",
                            "Annuaire direct • HTTPS",
                            "Live directory • HTTPS",
                            "Directorio en vivo • HTTPS"
                        )
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (station.isLiveProbed) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                    },
                    maxLines = 1
                )
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("radio_fav_${station.id}")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = pickLang(lang, "مفضلة", "Favori", "Favorite", "Favorito"),
                    tint = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
