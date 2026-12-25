package com.example.mapd.data.style

/**
 * Data model defining parameters for custom map styling and vector layer customization.
 * Allows independent styling for contour lines, hiking paths, distances, and POI markers.
 */
data class MapStyleConfig(
    val contourLineIntervalMeters: Int = 10,
    val contourLineColorHex: String = "#8D6E63",
    val contourLineWidthDp: Float = 1.2f,
    val trailStrokeWidthDp: Float = 3.0f,
    val trailColorHex: String = "#E65100",
    val poiMarkerRadiusDp: Float = 8.0f,
    val enableCustomHillshading: Boolean = true,
)
