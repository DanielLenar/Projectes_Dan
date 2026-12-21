package com.example.mapd.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.toColorInt
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.mapd.data.model.MapLayer
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.compass.InternalCompassOrientationProvider
import org.osmdroid.views.overlay.gestures.RotationGestureOverlay
import org.osmdroid.views.overlay.mylocation.DirectedLocationOverlay
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider

/**
 * Creates Mapy.cz-style user location marker:
 * A centered blue circle with a small forward triangle rotated towards real-world device orientation.
 */
private fun createMapyLocationMarkerBitmap(context: Context): Bitmap {
    val density = context.resources.displayMetrics.density
    val size = (44 * density).toInt()
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val center = size / 2f
    val circleRadius = 6.5f * density

    // Translucent outer accuracy aura
    val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = "#331976D2".toColorInt()
        style = Paint.Style.FILL
    }
    canvas.drawCircle(center, center, circleRadius + (5f * density), outerPaint)

    // Forward direction triangle attached to the front of the circle
    val trianglePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = "#1976D2".toColorInt()
        style = Paint.Style.FILL
    }
    val trianglePath = Path().apply {
        val tipY = center - (15f * density)
        val baseLeftX = center - (4.5f * density)
        val baseRightX = center + (4.5f * density)
        val baseCenterY = center - (circleRadius - (1f * density))

        moveTo(center, tipY)
        lineTo(baseLeftX, baseCenterY)
        lineTo(baseRightX, baseCenterY)
        close()
    }
    canvas.drawPath(trianglePath, trianglePaint)

    // Solid blue center circle
    val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = "#1976D2".toColorInt()
        style = Paint.Style.FILL
    }
    canvas.drawCircle(center, center, circleRadius, innerPaint)

    // White border ring around center circle
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 2f * density
    }
    canvas.drawCircle(center, center, circleRadius, strokePaint)

    return bitmap
}

/**
 * Jetpack Compose wrapper for osmdroid MapView.
 * Supports map rotation gestures, real-world compass location marker orientation, and camera state callbacks.
 */
@Composable
fun MapViewContainer(
    selectedLayer: MapLayer,
    modifier: Modifier = Modifier,
    onMapViewReady: (MapView) -> Unit = {},
    onMapClick: (GeoPoint) -> Unit = {},
    onMapOrientationChanged: (Float) -> Unit = {},
    onMapCameraChanged: (zoomLevel: Double, latitude: Double) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val compassProvider = remember { InternalCompassOrientationProvider(context) }
    val locationProvider = remember { GpsMyLocationProvider(context) }

    val mapView = remember {
        MapView(context).apply {
            setMultiTouchControls(true)
            zoomController.setVisibility(org.osmdroid.views.CustomZoomButtonsController.Visibility.NEVER)

            // Default position: Catalonia / Pyrenees (Latitude: 42.0, Longitude: 2.1)
            controller.setZoom(11.0)
            controller.setCenter(GeoPoint(42.0000, 2.1000))

            // Two-finger map rotation gesture overlay
            val rotationGestureOverlay = RotationGestureOverlay(this).apply {
                isEnabled = true
            }
            overlays.add(rotationGestureOverlay)

            // User location overlay with Mapy-style blue dot + directional triangle
            val mapyMarker = createMapyLocationMarkerBitmap(context)
            val directedLocationOverlay = DirectedLocationOverlay(context).apply {
                setDirectionArrow(mapyMarker)
                setShowAccuracy(true)
            }
            overlays.add(directedLocationOverlay)

            // GPS location updates
            locationProvider.startLocationProvider { location, _ ->
                if (location != null) {
                    val geoPoint = GeoPoint(location.latitude, location.longitude)
                    directedLocationOverlay.setLocation(geoPoint)
                    directedLocationOverlay.setAccuracy(location.accuracy.toInt())
                    postInvalidate()
                }
            }

            // Real-world compass sensor heading updates for user arrow
            compassProvider.startOrientationProvider { heading, _ ->
                directedLocationOverlay.setBearing(heading)
                postInvalidate()
            }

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

            // Map orientation and camera listener
            addMapListener(
                object : MapListener {
                    override fun onScroll(event: ScrollEvent?): Boolean {
                        onMapOrientationChanged(mapOrientation)
                        onMapCameraChanged(zoomLevelDouble, mapCenter.latitude)
                        return false
                    }

                    override fun onZoom(event: ZoomEvent?): Boolean {
                        onMapOrientationChanged(mapOrientation)
                        onMapCameraChanged(zoomLevelDouble, mapCenter.latitude)
                        return false
                    }
                },
            )
        }
    }

    // Lifecycle handling for osmdroid MapView, GPS and Compass sensor
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> {
                    compassProvider.stopOrientationProvider()
                    locationProvider.stopLocationProvider()
                    mapView.onPause()
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            compassProvider.stopOrientationProvider()
            locationProvider.stopLocationProvider()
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
        onMapCameraChanged(mapView.zoomLevelDouble, mapView.mapCenter.latitude)
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
    )
}
