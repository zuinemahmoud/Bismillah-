package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.preferences.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.pickLang
import com.example.ui.RafiqViewModel
import com.example.ui.components.ProvenancePill
import com.example.ui.components.formatLocalizedDigits

data class IslamicLandmark(
    val id: String,
    val nameAr: String,
    val nameFr: String,
    val nameEn: String,
    val lat: Double,
    val lng: Double,
    val descAr: String,
    val descFr: String,
    val descEn: String,
) {
    fun name(lang: AppLanguage) = pickLang(lang, nameAr, nameFr, nameEn, nameEn)
    fun desc(lang: AppLanguage) = pickLang(lang, descAr, descFr, descEn, descEn)
}

val DefaultIslamicLandmarks = listOf(
    IslamicLandmark(
        id = "makkah",
        nameAr = "المسجد الحرام · مكة المكرمة",
        nameFr = "Al-Masjid Al-Haram · La Mecque",
        nameEn = "Al-Masjid Al-Haram · Makkah",
        lat = 21.4225,
        lng = 39.8262,
        descAr = "قبلة المسلمين في مشارق الأرض ومغاربها، وفيه الكعبة المشرفة.",
        descFr = "La qibla des musulmans et la Kaaba sacrée.",
        descEn = "The focal point of Muslim prayer housing the Holy Kaaba.",
    ),
    IslamicLandmark(
        id = "madinah",
        nameAr = "المسجد النبوي الشريف · المدينة المنورة",
        nameFr = "Al-Masjid An-Nabawi · Médine",
        nameEn = "Al-Masjid An-Nabawi · Al-Madinah",
        lat = 24.4672,
        lng = 39.6112,
        descAr = "مسجد النبي صلى الله عليه وسلم، وفيه الروضة الشريفة.",
        descFr = "La mosquée du Prophète et la Rawdah bénie.",
        descEn = "The Prophet's Mosque containing the blessed Rawdah.",
    ),
    IslamicLandmark(
        id = "aqsa",
        nameAr = "المسجد الأقصى المبارك · القدس الشريف",
        nameFr = "Al-Masjid Al-Aqsa · Jérusalem",
        nameEn = "Al-Aqsa Mosque · Jerusalem",
        lat = 31.7761,
        lng = 35.2358,
        descAr = "ثالث الحرمين الشريفين ومسرى النبي صلى الله عليه وسلم.",
        descFr = "Troisième lieu saint de l'Islam et destination du voyage nocturne.",
        descEn = "Third holiest site in Islam and destination of the Night Journey.",
    ),
)

/**
 * Google Maps Integration Hub (خريطة جوجل والمساجد المعالم القريبة).
 * Allows discovering nearby mosques, Qibla location, and major Islamic landmarks with direct Google Maps intent support.
 */
@Composable
fun GoogleMapsHubScreen(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val lang = settings.language
    val arabicDigits = settings.useArabicIndicNumerals
    val nearbyMosques by viewModel.nearbyMosques.collectAsStateWithLifecycle()
    val syncState by viewModel.nearestMosqueSyncState.collectAsStateWithLifecycle()

    com.example.ui.components.SoberScreenBackdrop(
        darkImageRes = R.drawable.img_bg_dark_motif,
        darkAlpha = 0.35f,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("google_maps_hub_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("google_maps_back_btn")) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = pickLang(lang, "رجوع", "Retour", "Back", "Volver"),
                            )
                        }
                        Text(
                            text = pickLang(lang, "الخريطة والمساجد", "Google Maps & Mosques", "Google Maps & Mosques", "Google Maps y mezquitas"),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Button(
                        onClick = {
                            val gmmIntentUri = Uri.parse("geo:0,0?q=mosques")
                            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply {
                                setPackage("com.google.android.apps.maps")
                            }
                            if (mapIntent.resolveActivity(context.packageManager) != null) {
                                context.startActivity(mapIntent)
                            } else {
                                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=mosques+near+me"))
                                context.startActivity(webIntent)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("open_gmm_app_btn"),
                    ) {
                        Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(pickLang(lang, "فتح الخريطة", "Ouvrir Maps", "Open Maps", "Abrir Maps"))
                    }
                }
            }

            // Card 1: Quick Navigation / Explore Nearby
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = pickLang(lang, "البحث عن المساجد والمواقع القريبة", "Rechercher des mosquées à proximité", "Find Nearby Mosques & Places", "Buscar mezquitas cercanas"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            text = pickLang(
                                lang,
                                "استخدم خرائط جوجل لتحديد اتجاه المساجد ودور العبادة بدقة حول إحداثيات موقعك الحالي.",
                                "Utilisez Google Maps pour localiser précisément les mosquées et lieux de culte autour de vous.",
                                "Use Google Maps to precisely locate mosques and places of worship around your current location.",
                                "Usa Google Maps para localizar con precisión mezquitas y lugares de culto cercanos.",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = {
                                viewModel.syncNearestMosque(forceRefresh = true, silent = false)
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=mosque"))
                                context.startActivity(intent)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Filled.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(pickLang(lang, "بحث عن مساجد في خرائط جوجل", "Rechercher des mosquées sur Google Maps", "Search Mosques on Google Maps", "Buscar mezquitas en Google Maps"))
                        }
                    }
                }
            }

            // Card 2: Major Islamic Landmarks
            item {
                Text(
                    text = pickLang(lang, "المعالم الإسلامية الكبرى", "Grands repères islamiques", "Major Islamic Landmarks", "Grandes hitos islámicos"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            items(DefaultIslamicLandmarks, key = { it.id }) { landmark ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val uri = Uri.parse("geo:${landmark.lat},${landmark.lng}?q=${Uri.encode(landmark.name(lang))}")
                            val intent = Intent(Intent.ACTION_VIEW, uri)
                            if (intent.resolveActivity(context.packageManager) != null) {
                                context.startActivity(intent)
                            } else {
                                val web = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=${landmark.lat},${landmark.lng}"))
                                context.startActivity(web)
                            }
                        }
                        .testTag("landmark_${landmark.id}"),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Filled.Mosque, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = landmark.name(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            ProvenancePill(text = "GPS")
                        }
                        Text(
                            text = landmark.desc(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(onClick = {
                                val web = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=${landmark.lat},${landmark.lng}"))
                                context.startActivity(web)
                            }) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(pickLang(lang, "عرض على الخريطة", "Voir sur la carte", "View on map", "Ver en el mapa"))
                            }
                        }
                    }
                }
            }
        }
    }
}
