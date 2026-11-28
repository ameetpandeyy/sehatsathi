package com.ameetpandey.sehatsaathi.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ameetpandey.sehatsaathi.R
import com.ameetpandey.sehatsaathi.model.AppLanguage
import com.ameetpandey.sehatsaathi.model.CarePlaceCategory
import com.ameetpandey.sehatsaathi.model.CareSectorFilter
import com.ameetpandey.sehatsaathi.model.NearbyCarePlace
import com.ameetpandey.sehatsaathi.model.SehatSaathiUiState
import com.ameetpandey.sehatsaathi.ui.components.StatusRecoveryBanner
import com.ameetpandey.sehatsaathi.ui.theme.SehatTheme
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import java.util.Locale
import kotlin.math.hypot

@Composable
fun NearbyCareMapScreen(
    state: SehatSaathiUiState,
    hasGoogleMapsKey: Boolean,
    onDetectLocation: () -> Unit,
    onSelectCategory: (CarePlaceCategory) -> Unit,
    onSelectSector: (CareSectorFilter) -> Unit,
    onSelectPlace: (NearbyCarePlace) -> Unit,
    onToggle3D: () -> Unit,
    onToggleSatellite: () -> Unit,
    onSpeakPlace: (NearbyCarePlace) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val clinical = SehatTheme.clinical
    val context = LocalContext.current

    val filteredPlaces = remember(
        state.nearbyCarePlaces,
        state.selectedCategoryFilter,
        state.selectedSectorFilter
    ) {
        state.nearbyCarePlaces.filter { place ->
            val catOk = state.selectedCategoryFilter == CarePlaceCategory.ALL ||
                place.category == state.selectedCategoryFilter
            val secOk = state.selectedSectorFilter == CareSectorFilter.ALL ||
                place.sector == state.selectedSectorFilter
            catOk && secOk
        }
    }

    val selectedPlace = remember(filteredPlaces, state.selectedMapPlaceId) {
        filteredPlaces.firstOrNull { it.id == state.selectedMapPlaceId }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val mapHeight = (maxHeight * 0.37f).coerceIn(220.dp, 300.dp)

        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Pinned 3D Map Canvas (no scroll conflict with list below)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .height(mapHeight)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .testTag("care_3d_map_container")
            ) {
                if (hasGoogleMapsKey) {
                    Google3DMapView(
                        centerLat = state.mapCenterLat,
                        centerLng = state.mapCenterLng,
                        places = filteredPlaces,
                        selectedPlace = selectedPlace,
                        is3DEnabled = state.is3DMapEnabled,
                        isSatellite = state.isSatelliteMapLayer,
                        onMarkerSelected = onSelectPlace,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Perspective3DFallbackMap(
                        centerLat = state.mapCenterLat,
                        centerLng = state.mapCenterLng,
                        places = filteredPlaces,
                        selectedPlaceId = state.selectedMapPlaceId,
                        is3DEnabled = state.is3DMapEnabled,
                        onSelectPlace = onSelectPlace,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Top-Start City & Live Count Pill
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Place,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = buildString {
                                append(state.detectedCity ?: if (lang == AppLanguage.HINDI) "नज़दीकी क्षेत्र" else "जवळचा परिसर")
                                append(" • ${filteredPlaces.size}")
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Top-End Floating 3D / Layer / GPS Controls
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (state.is3DMapEnabled) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                        },
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onToggle3D)
                            .testTag("map_toggle_3d_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Explore,
                                contentDescription = stringResource(R.string.cd_map_3d_toggle),
                                tint = if (state.is3DMapEnabled) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (state.is3DMapEnabled) "3D" else "2D",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (state.is3DMapEnabled) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                        }
                    }

                    if (hasGoogleMapsKey) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (state.isSatelliteMapLayer) {
                                clinical.accent
                            } else {
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                            },
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onToggleSatellite)
                                .testTag("map_toggle_layer_button")
                        ) {
                            Box(
                                modifier = Modifier.padding(10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Layers,
                                    contentDescription = "Toggle map layer",
                                    tint = if (state.isSatelliteMapLayer) Color.White else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onDetectLocation)
                            .testTag("map_recenter_location_button")
                    ) {
                        Box(
                            modifier = Modifier.padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (state.isDetectingLocation) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.MyLocation,
                                    contentDescription = stringResource(R.string.cd_map_recenter),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Bottom-Start Map Legend & Status
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MapLegendDot(color = Color(0xFF0E5A5A), label = if (lang == AppLanguage.HINDI) "अस्पताल" else "रुग्णालय")
                        MapLegendDot(color = Color(0xFFC85A32), label = "क्लिनिक")
                        MapLegendDot(color = Color(0xFF6D4C9E), label = if (lang == AppLanguage.HINDI) "लैब" else "लॅब")
                    }
                }
            }

            // 2. Category Filter Row (All / Hospitals / Clinics / Labs)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CarePlaceCategory.entries.forEach { category ->
                    val selected = state.selectedCategoryFilter == category
                    val label = if (lang == AppLanguage.HINDI) category.devanagariHindi else category.devanagariMarathi
                    val icon = when (category) {
                        CarePlaceCategory.ALL -> Icons.Filled.Place
                        CarePlaceCategory.HOSPITAL -> Icons.Filled.LocalHospital
                        CarePlaceCategory.CLINIC -> Icons.Filled.MedicalServices
                        CarePlaceCategory.LAB -> Icons.Filled.Biotech
                    }
                    FilterPillChip(
                        label = "$label • ${category.romanLabel}",
                        icon = icon,
                        selected = selected,
                        activeColor = MaterialTheme.colorScheme.primary,
                        tag = "filter_cat_${category.name.lowercase(Locale.US)}",
                        onClick = { onSelectCategory(category) }
                    )
                }
            }

            // 3. Sector Filter Row (All / Government / Private)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CareSectorFilter.entries.forEach { sector ->
                    val selected = state.selectedSectorFilter == sector
                    val label = if (lang == AppLanguage.HINDI) sector.devanagariHindi else sector.devanagariMarathi
                    val icon = when (sector) {
                        CareSectorFilter.ALL -> Icons.Filled.Place
                        CareSectorFilter.GOVERNMENT -> Icons.Filled.AccountBalance
                        CareSectorFilter.PRIVATE -> Icons.Filled.Business
                    }
                    val activeColor = when (sector) {
                        CareSectorFilter.GOVERNMENT -> clinical.safe
                        CareSectorFilter.PRIVATE -> clinical.accent
                        CareSectorFilter.ALL -> MaterialTheme.colorScheme.primary
                    }
                    FilterPillChip(
                        label = "$label • ${sector.romanLabel}",
                        icon = icon,
                        selected = selected,
                        activeColor = activeColor,
                        tag = "filter_sector_${sector.name.lowercase(Locale.US)}",
                        onClick = { onSelectSector(sector) }
                    )
                }
            }

            if (!hasGoogleMapsKey) {
                Text(
                    text = if (lang == AppLanguage.HINDI) {
                        "3D Google Map टाइल्स के लिए AI Studio Secrets में MAPS_API_KEY जोड़ें। अभी लाइव नज़दीकी सूची और 3D प्रीव्यू चालू है।"
                    } else {
                        "3D Google Map टाइल्ससाठी AI Studio Secrets मध्ये MAPS_API_KEY जोडा. सध्या लाइव्ह जवळची यादी आणि 3D प्रिव्ह्यू सुरू आहे."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
                )
            }

            state.mapErrorMessage?.let { err ->
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    StatusRecoveryBanner(message = err)
                }
            }

            // 4. Scrollable Nearby Facilities List
            if (state.isLoadingNearbyPlaces && filteredPlaces.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = if (lang == AppLanguage.HINDI) {
                                "नज़दीकी सरकारी और प्राइवेट अस्पताल, क्लिनिक व लैब खोज रहे हैं…"
                            } else {
                                "जवळचे सरकारी व खाजगी रुग्णालय, क्लिनिक आणि लॅब शोधत आहोत…"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else if (filteredPlaces.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(
                            text = if (lang == AppLanguage.HINDI) {
                                "इस फ़िल्टर में कोई केंद्र नहीं मिला। 'सभी' चुनें या लोकेशन ताज़ा करें।"
                            } else {
                                "या फिल्टरमध्ये केंद्र सापडले नाही. 'सर्व' निवडा किंवा लोकेशन रिफ्रेश करा."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = {
                                onSelectCategory(CarePlaceCategory.ALL)
                                onSelectSector(CareSectorFilter.ALL)
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(if (lang == AppLanguage.HINDI) "सभी दिखाएँ • Show All" else "सर्व दाखवा • Show All")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredPlaces, key = { it.id }) { place ->
                        CarePlaceCard(
                            place = place,
                            language = lang,
                            isSelected = place.id == state.selectedMapPlaceId,
                            onSelect = { onSelectPlace(place) },
                            onSpeak = { onSpeakPlace(place) },
                            onNavigate = {
                                openExternalDirections(context, place)
                            }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun Google3DMapView(
    centerLat: Double,
    centerLng: Double,
    places: List<NearbyCarePlace>,
    selectedPlace: NearbyCarePlace?,
    is3DEnabled: Boolean,
    isSatellite: Boolean,
    onMarkerSelected: (NearbyCarePlace) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mapView = remember { MapView(context) }
    var googleMapRef by remember { mutableStateOf<GoogleMap?>(null) }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_CREATE -> mapView.onCreate(Bundle())
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onPause()
            mapView.onStop()
            mapView.onDestroy()
        }
    }

    LaunchedEffect(googleMapRef, centerLat, centerLng, places, selectedPlace, is3DEnabled, isSatellite) {
        val map = googleMapRef ?: return@LaunchedEffect
        map.mapType = if (isSatellite) GoogleMap.MAP_TYPE_HYBRID else GoogleMap.MAP_TYPE_NORMAL
        map.isBuildingsEnabled = is3DEnabled
        map.isIndoorEnabled = true
        map.uiSettings.isTiltGesturesEnabled = true
        map.uiSettings.isRotateGesturesEnabled = true
        map.uiSettings.isZoomGesturesEnabled = true
        map.uiSettings.isCompassEnabled = true

        map.clear()
        val placeByMarkerId = mutableMapOf<String, NearbyCarePlace>()

        // User / Search Center Marker
        map.addMarker(
            MarkerOptions()
                .position(LatLng(centerLat, centerLng))
                .title("Your Location")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE))
        )

        places.take(30).forEach { place ->
            val hue = when {
                place.category == CarePlaceCategory.LAB -> BitmapDescriptorFactory.HUE_VIOLET
                place.category == CarePlaceCategory.CLINIC -> BitmapDescriptorFactory.HUE_ORANGE
                place.sector == CareSectorFilter.GOVERNMENT -> BitmapDescriptorFactory.HUE_CYAN
                else -> BitmapDescriptorFactory.HUE_RED
            }
            val marker = map.addMarker(
                MarkerOptions()
                    .position(LatLng(place.latitude, place.longitude))
                    .title(place.name)
                    .snippet("${place.sector.romanLabel} ${place.category.romanLabel} • ${formatDistance(place.distanceKm)}")
                    .icon(BitmapDescriptorFactory.defaultMarker(hue))
            )
            if (marker != null) {
                placeByMarkerId[marker.id] = place
                if (selectedPlace?.id == place.id) {
                    marker.showInfoWindow()
                }
            }
        }

        map.setOnMarkerClickListener { clicked ->
            val matched = placeByMarkerId[clicked.id]
            if (matched != null) {
                onMarkerSelected(matched)
            }
            false
        }

        val focusTarget = selectedPlace?.let { LatLng(it.latitude, it.longitude) }
            ?: LatLng(centerLat, centerLng)
        val cameraPosition = CameraPosition.Builder()
            .target(focusTarget)
            .zoom(if (selectedPlace != null) 16.4f else if (is3DEnabled) 15.2f else 13.4f)
            .tilt(if (is3DEnabled) 55f else 0f)
            .bearing(if (is3DEnabled) 24f else 0f)
            .build()
        map.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition))
    }

    AndroidView(
        factory = {
            mapView.apply {
                getMapAsync { gMap ->
                    googleMapRef = gMap
                }
            }
        },
        modifier = modifier
    )
}

@Composable
private fun Perspective3DFallbackMap(
    centerLat: Double,
    centerLng: Double,
    places: List<NearbyCarePlace>,
    selectedPlaceId: String?,
    is3DEnabled: Boolean,
    onSelectPlace: (NearbyCarePlace) -> Unit,
    modifier: Modifier = Modifier
) {
    val maxRangeDeg = remember(places, centerLat, centerLng) {
        val visible = places.take(18)
        val maxDelta = visible.maxOfOrNull { p ->
            maxOf(kotlin.math.abs(p.latitude - centerLat), kotlin.math.abs(p.longitude - centerLng))
        } ?: 0.04
        maxDelta.coerceIn(0.015, 0.25)
    }

    var pinHitTargets by remember { mutableStateOf<List<Pair<Offset, NearbyCarePlace>>>(emptyList()) }

    Canvas(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0B3D3E),
                        Color(0xFF14595A),
                        Color(0xFFE6EFEA)
                    )
                )
            )
            .pointerInput(places, pinHitTargets) {
                detectTapGestures { tapOffset ->
                    val hit = pinHitTargets.minByOrNull { (pos, _) ->
                        hypot(pos.x - tapOffset.x, pos.y - tapOffset.y)
                    }
                    if (hit != null && hypot(hit.first.x - tapOffset.x, hit.first.y - tapOffset.y) < 64f) {
                        onSelectPlace(hit.second)
                    }
                }
            }
    ) {
        val w = size.width
        val h = size.height
        val horizonY = if (is3DEnabled) h * 0.22f else 0f
        val centerX = w * 0.5f
        val centerY = if (is3DEnabled) h * 0.62f else h * 0.52f

        // 3D Perspective Grid Lines
        val gridColor = Color.White.copy(alpha = 0.16f)
        val horizontalRows = 6
        for (i in 1..horizontalRows) {
            val t = i.toFloat() / horizontalRows
            val y = horizonY + (h - horizonY) * (if (is3DEnabled) t * t else t)
            drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.5f)
        }
        val verticalCols = 7
        for (i in -verticalCols..verticalCols) {
            val topX = centerX + i * (w * (if (is3DEnabled) 0.06f else 0.12f))
            val bottomX = centerX + i * (w * 0.22f)
            drawLine(gridColor, Offset(topX, horizonY), Offset(bottomX, h), strokeWidth = 1.5f)
        }

        // Distance Radar Rings
        val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
        listOf(0.18f, 0.34f).forEach { radiusFactor ->
            drawCircle(
                color = Color.White.copy(alpha = 0.26f),
                radius = minOf(w, h) * radiusFactor,
                center = Offset(centerX, centerY),
                style = Stroke(width = 2f, pathEffect = dash)
            )
        }

        // Center User Beacon
        drawCircle(
            color = Color(0xFF42A5F5).copy(alpha = 0.28f),
            radius = 28f,
            center = Offset(centerX, centerY)
        )
        drawCircle(
            color = Color(0xFF1E88E5),
            radius = 12f,
            center = Offset(centerX, centerY)
        )
        drawCircle(
            color = Color.White,
            radius = 5f,
            center = Offset(centerX, centerY)
        )

        // Projected 3D Building Markers for Nearby Facilities
        val computedTargets = mutableListOf<Pair<Offset, NearbyCarePlace>>()
        places.take(18).forEach { place ->
            val normX = ((place.longitude - centerLng) / maxRangeDeg).toFloat().coerceIn(-0.88f, 0.88f)
            val normY = ((centerLat - place.latitude) / maxRangeDeg).toFloat().coerceIn(-0.82f, 0.82f)

            val depthScale = if (is3DEnabled) (0.72f + (normY + 1f) * 0.24f) else 1f
            val px = centerX + normX * (w * 0.40f) * depthScale
            val py = centerY + normY * (h * (if (is3DEnabled) 0.28f else 0.36f))

            computedTargets += Offset(px, py) to place

            val isSelected = place.id == selectedPlaceId
            val pinColor = when {
                place.category == CarePlaceCategory.LAB -> Color(0xFF6D4C9E)
                place.category == CarePlaceCategory.CLINIC -> Color(0xFFC85A32)
                else -> Color(0xFF0E5A5A)
            }

            // 3D Extruded Pillar Shadow when 3D enabled
            if (is3DEnabled) {
                val pillarHeight = if (isSelected) 34f else 22f
                drawLine(
                    color = pinColor.copy(alpha = 0.9f),
                    start = Offset(px, py),
                    end = Offset(px, py - pillarHeight),
                    strokeWidth = if (isSelected) 12f else 8f
                )
            }

            val topOffset = if (is3DEnabled) Offset(px, py - (if (isSelected) 34f else 22f)) else Offset(px, py)
            if (isSelected) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.92f),
                    radius = 18f,
                    center = topOffset
                )
            }
            drawCircle(
                color = pinColor,
                radius = if (isSelected) 13f else 9f,
                center = topOffset
            )
            drawCircle(
                color = Color.White,
                radius = if (isSelected) 4.5f else 3f,
                center = topOffset
            )
        }
        pinHitTargets = computedTargets
    }
}

@Composable
private fun CarePlaceCard(
    place: NearbyCarePlace,
    language: AppLanguage,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onSpeak: () -> Unit,
    onNavigate: () -> Unit
) {
    val clinical = SehatTheme.clinical
    val categoryColor = when (place.category) {
        CarePlaceCategory.HOSPITAL -> MaterialTheme.colorScheme.primary
        CarePlaceCategory.CLINIC -> clinical.accent
        CarePlaceCategory.LAB -> Color(0xFF6D4C9E)
        CarePlaceCategory.ALL -> MaterialTheme.colorScheme.primary
    }
    val sectorBg = if (place.sector == CareSectorFilter.GOVERNMENT) clinical.safeContainer else clinical.accentContainer
    val sectorFg = if (place.sector == CareSectorFilter.GOVERNMENT) clinical.safe else clinical.accent

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else clinical.subtleDivider
        ),
        shadowElevation = if (isSelected) 4.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onSelect)
            .testTag("care_place_card_${place.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Badges Row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = categoryColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = if (language == AppLanguage.HINDI) {
                                    place.category.devanagariHindi
                                } else {
                                    place.category.devanagariMarathi
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = categoryColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = sectorBg
                        ) {
                            Text(
                                text = if (language == AppLanguage.HINDI) {
                                    "${place.sector.devanagariHindi} • ${place.sector.romanLabel}"
                                } else {
                                    "${place.sector.devanagariMarathi} • ${place.sector.romanLabel}"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = sectorFg,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        place.rating?.let { rating ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = clinical.caution,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = String.format(Locale.US, "%.1f", rating),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Text(
                        text = place.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = place.address,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = formatDistance(place.distanceKm),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onSpeak,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("speak_place_${place.id}"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (language == AppLanguage.HINDI) "सुनें" else "ऐका",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Button(
                    onClick = onNavigate,
                    modifier = Modifier
                        .weight(1.35f)
                        .height(48.dp)
                        .testTag("navigate_place_${place.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Directions,
                        contentDescription = stringResource(R.string.cd_open_directions),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (language == AppLanguage.HINDI) "रास्ता देखें • Map" else "मार्ग पहा • Map",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterPillChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    activeColor: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (selected) activeColor else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.4.dp else 1.dp,
            color = if (selected) activeColor else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else activeColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun MapLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun formatDistance(distanceKm: Double): String = when {
    distanceKm < 1.0 -> String.format(Locale.US, "%.0f m", distanceKm * 1000.0)
    distanceKm < 100.0 -> String.format(Locale.US, "%.1f km", distanceKm)
    else -> String.format(Locale.US, "%.0f km", distanceKm)
}

private fun openExternalDirections(context: android.content.Context, place: NearbyCarePlace) {
    val encodedName = Uri.encode(place.name)
    val geoUri = Uri.parse("geo:${place.latitude},${place.longitude}?q=${place.latitude},${place.longitude}($encodedName)")
    val mapIntent = Intent(Intent.ACTION_VIEW, geoUri)
    try {
        context.startActivity(mapIntent)
    } catch (_: Exception) {
        val webUri = Uri.parse(
            "https://www.google.com/maps/search/?api=1&query=${place.latitude},${place.longitude}"
        )
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
        } catch (_: Exception) {
            // Device has no maps or browser handler
        }
    }
}
