package com.example.mapd.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/**
 * Map interaction controls placed at the bottom-left of the screen.
 * Contains Map Layers selector and minimalist Compass/Location button (resets orientation to North when rotated).
 */
@Composable
fun MapControls(
    mapOrientation: Float,
    modifier: Modifier = Modifier,
    onMyLocationClick: () -> Unit = {},
    onLayerClick: () -> Unit = {},
) {
    val isRotated = abs(mapOrientation) > 1.0f

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start,
    ) {
        // Map Layers selector button
        SmallFloatingActionButton(
            onClick = onLayerClick,
            shape = CircleShape,
            containerColor = Color.White,
            contentColor = Color(0xFF2E7D32),
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Layers,
                contentDescription = "Capes de mapa",
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Compass / Location button
        FloatingActionButton(
            onClick = onMyLocationClick,
            shape = CircleShape,
            containerColor = Color.White,
            contentColor = if (isRotated) Color(0xFFD32F2F) else Color(0xFF1976D2),
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
        ) {
            Icon(
                imageVector = if (isRotated) Icons.Default.Explore else Icons.Default.MyLocation,
                contentDescription = if (isRotated) "Reorientar al Nord" else "La meva ubicació",
                modifier = Modifier.graphicsLayer {
                    if (isRotated) {
                        rotationZ = -mapOrientation
                    }
                },
            )
        }
    }
}
