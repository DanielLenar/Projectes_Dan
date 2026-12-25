package com.example.mapd.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapd.data.network.MapyPlaceDetail
import org.osmdroid.util.GeoPoint

/**
 * Mapy.cz-style bottom card presented when a user long-presses a point on the map.
 * Displays real location place names resolved from Mapy.cz Reverse Geocoding API and signature action buttons.
 */
@Composable
fun PointDetailSheet(
    point: GeoPoint,
    placeDetail: MapyPlaceDetail?,
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit = {},
) {
    val titleText = placeDetail?.title ?: "Carregant nom del lloc..."
    val subtitleText = placeDetail?.subtitle ?: "Lat: %.5f  |  Lon: %.5f".format(point.latitude, point.longitude)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.DarkGray,
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tancar punt seleccionat",
                        tint = Color.Gray,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Mapy.cz signature action buttons (Ruta, Desar, Compartir)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
            ) {
                MapyActionButton(
                    icon = Icons.Default.Directions,
                    label = "Ruta",
                    backgroundColor = Color(0xFF2E7D32),
                    contentColor = Color.White,
                    onClick = { /* Future Mapy routing */ },
                )

                MapyActionButton(
                    icon = Icons.Default.BookmarkBorder,
                    label = "Desar",
                    backgroundColor = Color(0xFFF5F5F5),
                    contentColor = Color(0xFF333333),
                    onClick = { /* Save place */ },
                )

                MapyActionButton(
                    icon = Icons.Default.Share,
                    label = "Compartir",
                    backgroundColor = Color(0xFFF5F5F5),
                    contentColor = Color(0xFF333333),
                    onClick = { /* Share place */ },
                )
            }
        }
    }
}

@Composable
private fun MapyActionButton(
    icon: ImageVector,
    label: String,
    backgroundColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(8.dp),
    ) {
        Card(
            modifier = Modifier.size(48.dp),
            shape = CircleShape,
            colors = CardDefaults.cardColors(containerColor = backgroundColor),
            elevation = CardDefaults.cardElevation(2.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = contentColor,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color.DarkGray,
        )
    }
}
