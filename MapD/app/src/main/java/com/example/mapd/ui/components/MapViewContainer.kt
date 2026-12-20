package com.example.mapd.ui.components

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.mapd.data.model.MapLayer
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

/**
 * Jetpack Compose wrapper for osmdroid MapView.
 * Configures tile sources, multi-touch controls, and user location overlays.
 */
@Composable
fun MapViewContainer(
    selectedLayer: MapLayer,
    modifier: Modifier = Modifier,
    onMapViewReady: (MapView) -> Unit = {},
    onMapClick: (GeoPoint) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember {
        MapView(context).apply {
            setMultiTouchControls(true)
            zoomController.setVisibility(org.osmdroid.views.CustomZoomButtonsController.Visibility.NEVER)
            
            // Default position: Catalonia / Pyrenees (Latitude: 42.0, Longitude: 2.1)
            controller.setZoom(11.0)
            controller.setCenter(GeoPoint(42.0000, 2.1000))

            // Enable my location overlay
            val locationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(context), this).apply {
                enableMyLocation()
            }
            overlays.add(locationOverlay)

            // Register map click receiver overlay
            val mapEventsReceiver = object : MapEventsReceiver {
                override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                    p?.let { onMapClick(it) }
                    return true
                }

                override fun longPressHelper(p: GeoPoint?): Boolean {
                    return false
                }
            }
            overlays.add(MapEventsOverlay(mapEventsReceiver))
        }
    }

    // Lifecycle handling for osmdroid MapView (onResume / onPause)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    // Update tile source when selected layer changes
    LaunchedEffect(selectedLayer) {
        mapView.setTileSource(selectedLayer.toTileSource())
        mapView.invalidate()
    }

    // Pass MapView reference to parent
    LaunchedEffect(mapView) {
        onMapViewReady(mapView)
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier
    )
}
