package com.example.mapd.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mapd.data.model.MapLayer
import com.example.mapd.ui.components.LayerSelectionDialog
import com.example.mapd.ui.components.MapControls
import com.example.mapd.ui.components.MapViewContainer
import com.example.mapd.ui.components.TopSearchBar
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

/**
 * Main screen composable for MapD.
 * Combines the interactive osmdroid MapView with Mapy.cz-style UI elements.
 */
@Composable
fun MainMapScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var currentLayer by remember { mutableStateOf(MapLayer.OPEN_TOPO_MAP) }
    var showLayerDialog by remember { mutableStateOf(false) }
    var mapViewInstance by remember { mutableStateOf<MapView?>(null) }
    var selectedLocation by remember { mutableStateOf<GeoPoint?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        // Interactive Topographic Map
        MapViewContainer(
            selectedLayer = currentLayer,
            modifier = Modifier.fillMaxSize(),
            onMapViewReady = { map ->
                mapViewInstance = map
            },
            onMapClick = { point ->
                selectedLocation = point
            }
        )

        // Top Search Bar
        TopSearchBar(
            modifier = Modifier.align(Alignment.TopCenter),
            onMenuClick = {
                Toast.makeText(context, "Menú de MapD", Toast.LENGTH_SHORT).show()
            },
            onSearchClick = {
                Toast.makeText(context, "Funció de cerca en desenvolupament", Toast.LENGTH_SHORT).show()
            },
            onLayerClick = {
                showLayerDialog = true
            }
        )

        // Right Map Controls
        MapControls(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp),
            onZoomInClick = {
                mapViewInstance?.controller?.zoomIn()
            },
            onZoomOutClick = {
                mapViewInstance?.controller?.zoomOut()
            },
            onMyLocationClick = {
                mapViewInstance?.let { map ->
                    val myLocationOverlay = map.overlays.filterIsInstance<MyLocationNewOverlay>().firstOrNull()
                    val location = myLocationOverlay?.myLocation
                    if (location != null) {
                        map.controller.animateTo(location)
                        map.controller.setZoom(15.0)
                    } else {
                        Toast.makeText(context, "Cercant ubicació GPS...", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onLayerClick = {
                showLayerDialog = true
            }
        )

        // Bottom Info Panel (Mapy-style Location Card)
        Card(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = if (selectedLocation != null) "Punt seleccionat al mapa" else "Mapa Topogràfic actiu",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B5E20)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (selectedLocation != null) {
                        "Latitud: %.4f | Longitud: %.4f".format(selectedLocation?.latitude, selectedLocation?.longitude)
                    } else {
                        "Capa: ${currentLayer.title}. Fes clic a qualsevol punt del mapa per veure les seves coordenades."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.DarkGray
                )
            }
        }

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
                }
            )
        }
    }
}
