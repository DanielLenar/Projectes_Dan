package com.example.mapd.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.drawable.BitmapDrawable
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
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.compass.InternalCompassOrientationProvider
import org.osmdroid.views.overlay.mylocation.DirectedLocationOverlay
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider

/**
 * Creates 1.5x scaled Mapy.cz-style user location marker:
 * A centered blue circle with a forward triangle rotated towards real-world device orientation.
 */
private fun createMapyLocationMarkerBitmap(context: Context): Bitmap {
    val density = context.resources.displayMetrics.density
    val size = (66 * density).toInt() // 1.5x scale (was 44)
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val center = size / 2f
    val circleRadius = 9.75f * density // 1.5x scale

    // Translucent outer accuracy aura
    val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = "#331976D2".toColorInt()
        style = Paint.Style.FILL
    }
    canvas.drawCircle(center, center, circleRadius + (7.5f * density), outerPaint)

    // Forward direction triangle attached to front of circle
    val trianglePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = "#1976D2".toColorInt()
        style = Paint.Style.FILL
    }
    val trianglePath = Path().apply {
        val tipY = center - (22.5f * density)
        val baseLeftX = center - (6.75f * density)
        val baseRightX = center + (6.75f * density)
        val baseCenterY = center - (circleRadius - (1.5f * density))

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
        strokeWidth = 3f * density
    }
    canvas.drawCircle(center, center, circleRadius, strokePaint)

    return bitmap
}

/**
 * Creates red vector pin location marker for selected long-pressed points.
 */
private fun createRedPinMarkerBitmap(context: Context): Bitmap {
    val density = context.resources.displayMetrics.density
    val width = (32 * density).toInt()
    val height = (44 * density).toInt()
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val centerX = width / 2f
    val pinRadius = 13f * density

    val path = Path().apply {
        moveTo(centerX, height.toFloat())
        cubicTo(
            centerX - (14f * density), height - (16f * density),
            centerX - pinRadius, pinRadius,
            centerX - pinRadius, pinRadius,
        )
        arcTo(
            centerX - pinRadius, 0f,
            centerX + pinRadius, pinRadius * 2f,
            180f, 180f, false,
        )
        cubicTo(
            centerX + pinRadius, pinRadius,
            centerX + (14f * density), height - (16f * density),
            centerX, height.toFloat(),
        )
        close()
    }

    val pinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = "#D32F2F".toColorInt()
        style = Paint.Style.FILL
    }
    canvas.drawPath(path, pinPaint)

    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 2f * density
    }
    canvas.drawPath(path, strokePaint)

    val innerCirclePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }
    canvas.drawCircle(centerX, pinRadius, 5f * density, innerCirclePaint)

    return bitmap
}

/**
 * Jetpack Compose wrapper for osmdroid MapView.
 * Configures tile sources, smart rotation gestures, zoom limits, red long-press pin marker, and 1.5x user location marker.
 */
@Composable
fun MapViewContainer(
    selectedLayer: MapLayer,
    selectedPoint: GeoPoint?,
    modifier: Modifier = Modifier,
    onMapViewReady: (MapView) -> Unit = {},
    onMapLongClick: (GeoPoint) -> Unit = {},
    onMapOrientationChanged: (Float) -> Unit = {},
    onMapCameraChanged: (zoomLevel: Double, latitude: Double) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val compassProvider = remember { InternalCompassOrientationProvider(context) }
    val locationProvider = remember { GpsMyLocationProvider(context) }
    val redPinDrawable = remember { BitmapDrawable(context.resources, createRedPinMarkerBitmap(context)) }

    val mapView = remember {
        MapView(context).apply {
            setMultiTouchControls(true)
            zoomController.setVisibility(org.osmdroid.views.CustomZoomButtonsController.Visibility.NEVER)

            // Zoom limits: min 3.0 (prevents multi-world repeat), max 18.5 (stops at 5m step before 2m)
            minZoomLevel = 3.0
            maxZoomLevel = 18.5

            // Default position: Catalonia / Pyrenees (Latitude: 42.0, Longitude: 2.1)
            controller.setZoom(11.0)
            controller.setCenter(GeoPoint(42.0000, 2.1000))

            // Smart rotation gesture overlay (500ms delay / 12° angle threshold to prevent accidental rotation on zoom)
            val smartRotationOverlay = SmartRotationOverlay(this)
            overlays.add(smartRotationOverlay)

            // User location overlay with 1.5x Mapy-style blue dot + directional triangle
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

            // Register map long-press receiver overlay (500ms hold)
            val mapEventsReceiver = object : MapEventsReceiver {
                override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                    return false
                }

                override fun longPressHelper(p: GeoPoint?): Boolean {
                    p?.let { onMapLongClick(it) }
                    return true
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

    // Manage Red Pin Marker for selected long-pressed point
    LaunchedEffect(selectedPoint) {
        // Remove existing pin markers
        mapView.overlays.removeAll { (it is Marker) && (it.title == "SELECTED_POINT") }

        if (selectedPoint != null) {
            val pinMarker = Marker(mapView).apply {
                title = "SELECTED_POINT"
                position = selectedPoint
                icon = redPinDrawable
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }
            mapView.overlays.add(pinMarker)
        }
        mapView.invalidate()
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
