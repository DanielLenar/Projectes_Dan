package com.example.mapd.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.pow

/**
 * Native Jetpack Compose classic cartographic scale bar.
 * Anchored in fixed UI layout to guarantee crisp, non-floating rendering over topo map tiles.
 */
@Composable
fun MapScaleBar(
    zoomLevel: Double,
    latitude: Double,
    modifier: Modifier = Modifier,
) {
    val maxBarWidthDp = 120.dp
    val maxBarWidthPx = with(LocalDensity.current) { maxBarWidthDp.toPx() }

    // Calculate meters per pixel at current latitude and zoom level
    val latRad = Math.toRadians(latitude)
    val groundResolutionMetersPerPx = (156543.03392 * cos(latRad)) / 2.0.pow(zoomLevel)
    val maxDistanceMeters = maxBarWidthPx * groundResolutionMetersPerPx

    val targetDistanceMeters = getBestMetricStep(maxDistanceMeters)
    val actualBarWidthPx = (targetDistanceMeters / groundResolutionMetersPerPx).toFloat()
    val actualBarWidthDp = with(LocalDensity.current) { actualBarWidthPx.toDp() }

    if (actualBarWidthPx <= 0) return

    val labelText = formatDistance(targetDistanceMeters)

    Box(
        modifier = modifier
            .background(
                color = Color.White.copy(alpha = 0.85f),
                shape = RoundedCornerShape(6.dp),
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = labelText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
            )

            Spacer(modifier = Modifier.height(2.dp))

            Canvas(
                modifier = Modifier
                    .width(actualBarWidthDp)
                    .height(6.dp),
            ) {
                val barWidth = size.width
                val barHeight = size.height
                val segmentWidth = barWidth / 4f

                // Draw 4 alternating black and white segment blocks
                for (i in 0 until 4) {
                    val segLeft = i * segmentWidth
                    val color = if ((i % 2) == 0) Color.Black else Color.White
                    drawRect(
                        color = color,
                        topLeft = Offset(segLeft, 0f),
                        size = Size(segmentWidth, barHeight),
                    )
                }

                // Draw black border around the entire bar
                drawRect(
                    color = Color.Black,
                    topLeft = Offset(0f, 0f),
                    size = Size(barWidth, barHeight),
                    style = Stroke(width = 1.5f),
                )
            }
        }
    }
}

private fun getBestMetricStep(maxDistance: Double): Double {
    val steps = doubleArrayOf(
        1.0, 2.0, 5.0, 10.0, 20.0, 50.0, 100.0, 200.0, 500.0,
        1000.0, 2000.0, 5000.0, 10000.0, 20000.0, 50000.0, 100000.0, 200000.0, 500000.0,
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
