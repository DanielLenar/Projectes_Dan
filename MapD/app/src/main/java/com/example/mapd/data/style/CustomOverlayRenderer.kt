package com.example.mapd.data.style

import android.graphics.Canvas
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Overlay

/**
 * Base abstract renderer for custom vector map layers (contour lines, custom hiking trails, elevation markers).
 * Enables modular injection of personalized map styles onto osmdroid canvas.
 */
abstract class CustomOverlayRenderer(
    val styleConfig: MapStyleConfig = MapStyleConfig()
) : Overlay() {

    abstract fun renderCustomFeatures(canvas: Canvas, mapView: MapView)

    override fun draw(canvas: Canvas, mapView: MapView, shadow: Boolean) {
        if (shadow) return
        renderCustomFeatures(canvas, mapView)
    }
}
