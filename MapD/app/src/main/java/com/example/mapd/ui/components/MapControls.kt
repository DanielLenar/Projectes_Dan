package com.example.mapd.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Mapy.cz-style map interaction controls placed on the right side of the screen.
 * Provides Zoom In, Zoom Out, My Location, and Layer Switcher triggers.
 */
@Composable
fun MapControls(
    modifier: Modifier = Modifier,
    onZoomInClick: () -> Unit = {},
    onZoomOutClick: () -> Unit = {},
    onMyLocationClick: () -> Unit = {},
    onLayerClick: () -> Unit = {}
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End
    ) {
        // Map Layers selector button
        SmallFloatingActionButton(
            onClick = onLayerClick,
            shape = CircleShape,
            containerColor = Color.White,
            contentColor = Color(0xFF2E7D32),
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Layers,
                contentDescription = "Capes de mapa"
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Zoom In
        SmallFloatingActionButton(
            onClick = onZoomInClick,
            shape = CircleShape,
            containerColor = Color.White,
            contentColor = Color(0xFF333333),
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Apropar zoom"
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Zoom Out
        SmallFloatingActionButton(
            onClick = onZoomOutClick,
            shape = CircleShape,
            containerColor = Color.White,
            contentColor = Color(0xFF333333),
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Remove,
                contentDescription = "Allunyar zoom"
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // My Location
        FloatingActionButton(
            onClick = onMyLocationClick,
            shape = CircleShape,
            containerColor = Color.White,
            contentColor = Color(0xFF1976D2),
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MyLocation,
                contentDescription = "La meva ubicació"
            )
        }
    }
}
