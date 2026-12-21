package com.example.mapd.ui.screens

import android.animation.ValueAnimator
import android.view.animation.DecelerateInterpolator
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mapd.data.model.MapLayer
import com.example.mapd.ui.components.LayerSelectionDialog
import com.example.mapd.ui.components.MapControls
import com.example.mapd.ui.components.MapScaleBar
import com.example.mapd.ui.components.MapViewContainer
import com.example.mapd.ui.components.TopSearchBar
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
 * Combines osmdroid MapView with fixed UI scale bar, compass rotation reset, and Mapy controls.
 */
@Composable
fun MainMapScreen(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var currentLayer by remember { mutableStateOf(MapLayer.OPEN_TOPO_MAP) }
    var showLayerDialog by remember { mutableStateOf(value = false) }
    var mapViewInstance by remember { mutableStateOf<MapView?>(null) }
    var mapOrientation by remember { mutableFloatStateOf(0f) }
    var currentZoom by remember { mutableDoubleStateOf(11.0) }
    var currentLatitude by remember { mutableDoubleStateOf(42.0) }

    Box(modifier = modifier.fillMaxSize()) {
        // Interactive Topographic Map
        MapViewContainer(
            selectedLayer = currentLayer,
            modifier = Modifier.fillMaxSize(),
            onMapViewReady = { map ->
                mapViewInstance = map
                mapOrientation = map.mapOrientation
                currentZoom = map.zoomLevelDouble
                currentLatitude = map.mapCenter.latitude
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
                onMenuClick = {
                    Toast.makeText(context, "Menú de MapD", Toast.LENGTH_SHORT).show()
                },
                onSearchClick = {
                    Toast.makeText(context, "Funció de cerca en desenvolupament", Toast.LENGTH_SHORT).show()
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

        // Bottom-Left Map Controls (Layer Switcher & Compass / My Location)
        MapControls(
            mapOrientation = mapOrientation,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 28.dp),
            onMyLocationClick = {
                mapViewInstance?.let { map ->
                    val isRotated = abs(map.mapOrientation) > 1.0f
                    if (isRotated) {
                        // Smoothly animate map rotation back to 0° (North) without changing zoom or position
                        animateNorthReset(map) { orientation ->
                            mapOrientation = orientation
                        }
                        Toast.makeText(context, "Mapa orientat al Nord", Toast.LENGTH_SHORT).show()
                    } else {
                        // Already oriented North -> center map on user location
                        val locationOverlay = map.overlays.asSequence().filterIsInstance<DirectedLocationOverlay>().firstOrNull()
                        val userGeoPoint = locationOverlay?.location
                        if (userGeoPoint != null) {
                            map.controller.animateTo(userGeoPoint)
                        } else {
                            Toast.makeText(context, "Cercant ubicació GPS...", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            },
            onLayerClick = {
                showLayerDialog = true
            },
        )

        // Layer Switcher Dialog
        if (showLayerDialog) {
            LayerSelectionDialog(
                currentLayer = currentLayer,
                onLayerSelected = { layer ->
                    currentLayer = layer
                    showLayerDialog = false
                    Toast.makeText(context, "Capa canviada a ${layer.title}", Toast.LENGTH_SHORT).show()
                },
                onDismissRequest = {
                    showLayerDialog = false
                },
            )
        }
    }
}
