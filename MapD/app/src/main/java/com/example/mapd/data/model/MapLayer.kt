package com.example.mapd.data.model

import org.osmdroid.tileprovider.tilesource.ITileSource
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.tileprovider.tilesource.XYTileSource

/**
 * Enum defining the available tile sources for MapD.
 * Default tile layer is OPEN_TOPO_MAP (OpenStreetMap Topographic).
 */
enum class MapLayer(
    val title: String,
    val description: String
) {
    OPEN_TOPO_MAP(
        title = "Topogràfic (OpenTopoMap)",
        description = "Mapa amb corbes de nivell, relleu, senderisme i punts d'interès d'alta visibilitat."
    ),
    OSM_STANDARD(
        title = "Estàndard (OpenStreetMap)",
        description = "Mapa de carrers i ciutats estàndard d'OpenStreetMap."
    ),
    CYCL_OSM(
        title = "Cicloturisme i Natura (CyclOSM)",
        description = "Mapa orientat a activitats a l'aire lliure, ciclisme i rutes."
    );

    fun toTileSource(): ITileSource {
        return when (this) {
            OPEN_TOPO_MAP -> XYTileSource(
                "OpenTopoMap",
                0, 17, 256, ".png",
                arrayOf(
                    "https://a.tile.opentopomap.org/",
                    "https://b.tile.opentopomap.org/",
                    "https://c.tile.opentopomap.org/"
                ),
                "© OpenTopoMap (CC-BY-SA), OpenStreetMap contributors"
            )
            OSM_STANDARD -> TileSourceFactory.MAPNIK
            CYCL_OSM -> XYTileSource(
                "CyclOSM",
                0, 18, 256, ".png",
                arrayOf(
                    "https://a.tile-cyclosm.openstreetmap.fr/cyclosm/",
                    "https://b.tile-cyclosm.openstreetmap.fr/cyclosm/",
                    "https://c.tile-cyclosm.openstreetmap.fr/cyclosm/"
                ),
                "© CyclOSM, OpenStreetMap contributors"
            )
        }
    }
}
