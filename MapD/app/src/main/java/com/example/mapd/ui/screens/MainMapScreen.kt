package com.example.mapd.ui.screens

import android.animation.ValueAnimator
import android.view.animation.DecelerateInterpolator
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mapd.data.model.MapLayer
import com.example.mapd.data.network.MapyPlaceDetail
import com.example.mapd.data.network.MapyRepository
import com.example.mapd.data.network.MapySearchResult
import com.example.mapd.ui.components.LayerSelectionDialog
import com.example.mapd.ui.components.MapControls
import com.example.mapd.ui.components.MapScaleBar
import com.example.mapd.ui.components.MapViewContainer
import com.example.mapd.ui.components.PointDetailSheet
import com.example.mapd.ui.components.TopSearchBar
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.mylocation.DirectedLocationOverlay
import kotlin.math.abs

/**
 * Smoothly animates map rotation back to 0° (North) without modifying zoom level or center position.
 */
private fun animateNorthReset(
    mapView: MapView,
    onOrientationUpdated: (Float) -> Unit,
) {
    val startAngle = mapView.mapOrientation
    var diff = -startAngle % 360f
    if (diff > 180f) diff -= 360f
    if (diff < -180f) diff += 360f

    ValueAnimator.ofFloat(startAngle, startAngle + diff).apply {
        duration = 320L
        interpolator = DecelerateInterpolator()
        addUpdateListener { anim ->
            val angle = anim.animatedValue as Float
            mapView.mapOrientation = angle
            onOrientationUpdated(angle)
        }
        start()
    }
}

/**
 * Main screen composable for MapD.
 * Powered by official Mapy.cz REST API: Tourist tile layers, real place geocoding, and location search suggestions.
 */
@Composable
fun MainMapScreen(
    modifier: Modifier = Modifier,
) {
    var currentLayer by remember { mutableStateOf(MapLayer.MAPY_OUTDOOR) }
    var showLayerDialog by remember { mutableStateOf(value = false) }
    var selectedPoint by remember { mutableStateOf<GeoPoint?>(null) }
    var placeDetail by remember { mutableStateOf<MapyPlaceDetail?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<MapySearchResult>>(emptyList()) }
    var mapViewInstance by remember { mutableStateOf<MapView?>(null) }
    var mapOrientation by remember { mutableFloatStateOf(0f) }
    var currentZoom by remember { mutableDoubleStateOf(11.0) }
    var currentLatitude by remember { mutableDoubleStateOf(42.0) }

    // Fetch place details from Mapy.cz Reverse Geocoding API on long-press
    LaunchedEffect(selectedPoint) {
        if (selectedPoint != null) {
            placeDetail = null
            placeDetail = MapyRepository.reverseGeocode(selectedPoint!!.latitude, selectedPoint!!.longitude)
        } else {
            placeDetail = null
        }
    }

    // Fetch search suggestions from Mapy.cz Suggest API
    LaunchedEffect(searchQuery) {
        if (searchQuery.length >= 2) {
            searchResults = MapyRepository.suggestPlaces(searchQuery)
        } else {
            searchResults = emptyList()
        }
    }

    // Smoothly animate MapControls bottom position when PointDetailSheet opens / closes
    val controlsBottomPadding by animateDpAsState(
        targetValue = if (selectedPoint != null) 175.dp else 28.dp,
        animationSpec = tween(durationMillis = 300),
        label = "controlsBottomPadding",
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Interactive Mapy.cz Map
        MapViewContainer(
            selectedLayer = currentLayer,
            selectedPoint = selectedPoint,
            modifier = Modifier.fillMaxSize(),
            onMapViewReady = { map ->
                mapViewInstance = map
                mapOrientation = map.mapOrientation
                currentZoom = map.zoomLevelDouble
                currentLatitude = map.mapCenter.latitude
            },
            onMapLongClick = { point ->
                selectedPoint = point
            },
            onMapOrientationChanged = { orientation ->
                mapOrientation = orientation
            },
            onMapCameraChanged = { zoom, lat ->
                currentZoom = zoom
                currentLatitude = lat
            },
        )

        // Top Search Bar and Fixed Cartographic Scale Bar
        Column(
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            TopSearchBar(
                query = searchQuery,
                onQueryChanged = { searchQuery = it },
                searchResults = searchResults,
                onSearchResultSelected = { result ->
                    searchQuery = ""
                    searchResults = emptyList()
                    val targetGeoPoint = GeoPoint(result.latitude, result.longitude)
                    selectedPoint = targetGeoPoint
                    mapViewInstance?.let { map ->
                        map.controller.animateTo(targetGeoPoint)
                        map.controller.setZoom(14.0)
                    }
                },
                onMenuClick = {
                    // Menu action
                },
                onLayerClick = {
                    showLayerDialog = true
                },
            )

            // Fixed Scale Bar anchored under Top Search Bar
            MapScaleBar(
                zoomLevel = currentZoom,
                latitude = currentLatitude,
                modifier = Modifier
                    .padding(start = 24.dp, top = 2.dp)
                    .align(Alignment.Start),
            )
        }

        // Bottom-Left Map Controls (Layer Switcher & Compass / My Location - slides UP when sheet is open)
        MapControls(
            mapOrientation = mapOrientation,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = controlsBottomPadding),
            onMyLocationClick = {
                mapViewInstance?.let { map ->
                    val isRotated = abs(map.mapOrientation) > 1.0f
                    if (isRotated) {
                        // Smoothly animate map rotation back to 0° (North) without changing zoom or position
                        animateNorthReset(map) { orientation ->
                            mapOrientation = orientation
                        }
                    } else {
                        // Already oriented North -> center map on user location
                        val locationOverlay = map.overlays.asSequence().filterIsInstance<DirectedLocationOverlay>().firstOrNull()
                        val userGeoPoint = locationOverlay?.location
                        if (userGeoPoint != null) {
                            map.controller.animateTo(userGeoPoint)
                        }
                    }
                }
            },
            onLayerClick = {
                showLayerDialog = true
            },
        )

        // Point Detail Sheet (Mapy-style bottom card displaying reverse geocoded place name)
        selectedPoint?.let { point ->
            PointDetailSheet(
                point = point,
                placeDetail = placeDetail,
                modifier = Modifier.align(Alignment.BottomCenter),
                onDismiss = {
                    selectedPoint = null
                },
            )
        }

        // Layer Switcher Dialog
        if (showLayerDialog) {
            LayerSelectionDialog(
                currentLayer = currentLayer,
                onLayerSelected = { layer ->
                    currentLayer = layer
                    showLayerDialog = false
                },
                onDismissRequest = {
                    showLayerDialog = false
                },
            )
        }
    }
}
