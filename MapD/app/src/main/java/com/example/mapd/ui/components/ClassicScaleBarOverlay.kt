package com.example.mapd.ui.components

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Overlay

/**
 * Custom classic cartographic black-and-white scale bar overlay.
 * Dynamically updates distance units and segment widths based on map zoom.
 */
class ClassicScaleBarOverlay(
    context: Context
) : Overlay() {

    private val density = context.resources.displayMetrics.density
    private val maxBarWidthPx = 130f * density
    private val barHeightPx = 5f * density
    private val offsetX = 16f * density
    private val offsetY = 85f * density

    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        style = Paint.Style.STROKE
        strokeWidth = 1.2f * density
    }

    private val blackFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        style = Paint.Style.FILL
    }

    private val whiteFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        textSize = 11f * density
        textAlign = Paint.Align.CENTER
    }

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(190, 255, 255, 255)
        style = Paint.Style.FILL
    }

    override fun draw(canvas: Canvas, mapView: MapView, shadow: Boolean) {
        if (shadow) return

        val center = mapView.mapCenter
        val latitude = center.latitude
        val zoomLevel = mapView.zoomLevelDouble

        // Calculate meters per pixel at current latitude and zoom level
        val groundResolutionMetersPerPx = 156543.03392 * Math.cos(Math.toRadians(latitude)) / Math.pow(2.0, zoomLevel)
        val maxDistanceMeters = maxBarWidthPx * groundResolutionMetersPerPx

        // Pick best metric step
        val targetDistanceMeters = getBestMetricStep(maxDistanceMeters)
        val actualBarWidthPx = (targetDistanceMeters / groundResolutionMetersPerPx).toFloat()

        if (actualBarWidthPx <= 0) return

        val text = formatDistance(targetDistanceMeters)

        val left = offsetX
        val top = offsetY + (14f * density)
        val right = left + actualBarWidthPx
        val bottom = top + barHeightPx

        // Background card for high contrast on topo map tiles
        val bgPadding = 4f * density
        val bgRect = RectF(
            left - bgPadding,
            offsetY - (2f * density),
            right + bgPadding,
            bottom + bgPadding
        )
        canvas.drawRoundRect(bgRect, 4f * density, 4f * density, bgPaint)

        // Draw distance label text centered above scale bar
        canvas.drawText(text, (left + right) / 2f, offsetY + (10f * density), textPaint)

        // Draw alternating black and white segments (4 segments)
        val segmentWidth = actualBarWidthPx / 4f
        for (i in 0 until 4) {
            val segLeft = left + (i * segmentWidth)
            val segRight = segLeft + segmentWidth
            val paint = if (i % 2 == 0) blackFillPaint else whiteFillPaint
            canvas.drawRect(segLeft, top, segRight, bottom, paint)
        }

        // Draw outer border outline around scale bar
        canvas.drawRect(left, top, right, bottom, strokePaint)
    }

    private fun getBestMetricStep(maxDistance: Double): Double {
        val steps = doubleArrayOf(
            1.0, 2.0, 5.0, 10.0, 20.0, 50.0, 100.0, 200.0, 500.0,
            1000.0, 2000.0, 5000.0, 10000.0, 20000.0, 50000.0, 100000.0, 200000.0, 500000.0
        )
        var best = steps[0]
        for (step in steps) {
            if (step <= maxDistance) {
                best = step
            } else {
                break
            }
        }
        return best
    }

    private fun formatDistance(meters: Double): String {
        return if (meters >= 1000.0) {
            val km = meters / 1000.0
            if (km % 1.0 == 0.0) "${km.toInt()} km" else "%.1f km".format(km)
        } else {
            "${meters.toInt()} m"
        }
    }
}
