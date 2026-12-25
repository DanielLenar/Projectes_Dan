package com.example.mapd.data.model

import org.osmdroid.tileprovider.tilesource.ITileSource
import org.osmdroid.tileprovider.tilesource.XYTileSource

/**
 * Enum defining available tile sources for MapD, powered by official Mapy.cz REST API.
 */
enum class MapLayer(
    val title: String,
    val description: String,
) {
    MAPY_OUTDOOR(
        title = "Mapy.cz Turística / Senderisme",
        description = "Mapa turístic oficial de Mapy.cz amb rutes de muntanya, relleu i camins.",
    ),
    MAPY_BASIC(
        title = "Mapy.cz Estàndard / Ciutats",
        description = "Mapa urbà oficial de Mapy.cz amb detalls de carrers i poblacions.",
    ),
    MAPY_AERIAL(
        title = "Mapy.cz Satèl·lit / Aèria",
        description = "Imatges satèl·lit d'alta resolució i fotografies aèries de Mapy.cz.",
    ),
    ICGC_TOPO(
        title = "Topogràfic ICGC (Catalunya)",
        description = "Mapa cartogràfic oficial de l'Institut Cartogràfic i Geològic de Catalunya.",
    );

    fun toTileSource(): ITileSource {
        val apiKey = "eoFYRWc-aAMHefyYYZG-dLWP4c9j3eLD_bg1Wr6stXo"
        return when (this) {
            MAPY_OUTDOOR -> XYTileSource(
                "Mapy.cz Tourist",
                0, 19, 256, ".png?apikey=$apiKey",
                arrayOf("https://api.mapy.cz/v1/maptiles/outdoor/256/"),
                "© Mapy.cz, Seznam.cz a.s.",
            )
            MAPY_BASIC -> XYTileSource(
                "Mapy.cz Basic",
                0, 19, 256, ".png?apikey=$apiKey",
                arrayOf("https://api.mapy.cz/v1/maptiles/basic/256/"),
                "© Mapy.cz, Seznam.cz a.s.",
            )
            MAPY_AERIAL -> XYTileSource(
                "Mapy.cz Aerial",
                0, 19, 256, ".png?apikey=$apiKey",
                arrayOf("https://api.mapy.cz/v1/maptiles/aerial/256/"),
                "© Mapy.cz, Seznam.cz a.s.",
            )
            ICGC_TOPO -> XYTileSource(
                "ICGC Topogràfic",
                0, 19, 256, ".png",
                arrayOf("https://geoserveis.icgc.cat/icc_mapesmultibasess/service/u/v/tc5m/wmts/topo/GLOBAL_WEBMERCATOR/"),
                "© Institut Cartogràfic i Geològic de Catalunya (ICGC)",
            )
        }
    }
}
