package com.example.mapd.data.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Data model representing a place suggestion from Mapy.cz Search API.
 */
data class MapySearchResult(
    val title: String,
    val subtitle: String,
    val latitude: Double,
    val longitude: Double,
)

/**
 * Data model representing reverse geocoded details from Mapy.cz API.
 */
data class MapyPlaceDetail(
    val title: String,
    val subtitle: String,
    val category: String,
)

/**
 * Repository connecting to official Mapy.cz REST API services.
 */
object MapyRepository {

    private const val API_KEY = "eoFYRWc-aAMHefyYYZG-dLWP4c9j3eLD_bg1Wr6stXo"

    /**
     * Reverse geocode latitude/longitude coordinates to human-readable place names via Mapy.cz API.
     */
    suspend fun reverseGeocode(latitude: Double, longitude: Double): MapyPlaceDetail = withContext(Dispatchers.IO) {
        try {
            val urlString = "https://api.mapy.cz/v1/rgeocode?lon=$longitude&lat=$latitude&lang=ca&apikey=$API_KEY"
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 4000
            connection.readTimeout = 4000

            if (connection.responseCode == 200) {
                val jsonString = connection.inputStream.bufferedReader().use { it.readText() }
                val root = JSONObject(jsonString)
                val items = root.optJSONArray("items")
                if ((items != null) && (items.length() > 0)) {
                    val item = items.getJSONObject(0)
                    val title = item.optString("name", "Punt seleccionat")
                    val label = item.optString("label", "")
                    val type = item.optString("type", "Ubicació")

                    return@withContext MapyPlaceDetail(
                        title = title.ifBlank { "Punt seleccionat" },
                        subtitle = label.ifBlank { "Lat: %.5f, Lon: %.5f".format(latitude, longitude) },
                        category = type,
                    )
                }
            }
        } catch (_: Exception) {
            // Fallback gracefully on network timeout or offline
        }

        return@withContext MapyPlaceDetail(
            title = "Punt al mapa",
            subtitle = "Lat: %.5f  |  Lon: %.5f".format(latitude, longitude),
            category = "Coordenades",
        )
    }

    /**
     * Search location query and return suggestions via Mapy.cz Suggest API.
     */
    suspend fun suggestPlaces(query: String): List<MapySearchResult> = withContext(Dispatchers.IO) {
        if (query.isBlank() || query.length < 2) return@withContext emptyList()

        val results = mutableListOf<MapySearchResult>()
        try {
            val encodedQuery = URLEncoder.encode(query, "UTF-8")
            val urlString = "https://api.mapy.cz/v1/suggest?query=$encodedQuery&lang=ca&limit=5&apikey=$API_KEY"
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 3000
            connection.readTimeout = 3000

            if (connection.responseCode == 200) {
                val jsonString = connection.inputStream.bufferedReader().use { it.readText() }
                val root = JSONObject(jsonString)
                val items = root.optJSONArray("items")
                if (items != null) {
                    for (i in 0 until items.length()) {
                        val item = items.getJSONObject(i)
                        val name = item.optString("name", "")
                        val label = item.optString("label", "")
                        val position = item.optJSONObject("position")
                        if (position != null) {
                            val lat = position.optDouble("lat", 0.0)
                            val lon = position.optDouble("lon", 0.0)
                            if (lat != 0.0 && lon != 0.0) {
                                results.add(
                                    MapySearchResult(
                                        title = name,
                                        subtitle = label,
                                        latitude = lat,
                                        longitude = lon,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        } catch (_: Exception) {
            // Network fallback
        }

        return@withContext results
    }
}
