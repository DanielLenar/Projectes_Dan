package com.example.mapd

import com.example.mapd.data.model.MapLayer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class MapLayerTest {

    @Test
    fun defaultLayerIsOpenTopoMap() {
        val defaultLayer = MapLayer.OPEN_TOPO_MAP
        assertEquals("Topogràfic (OpenTopoMap)", defaultLayer.title)
    }

    @Test
    fun allLayersHaveTileSources() {
        MapLayer.entries.forEach { layer ->
            val tileSource = layer.toTileSource()
            assertNotNull(tileSource)
            assertNotNull(tileSource.name())
        }
    }

    @Test
    fun openTopoMapTileSourceNameMatches() {
        val tileSource = MapLayer.OPEN_TOPO_MAP.toTileSource()
        assertEquals("OpenTopoMap", tileSource.name())
    }

    @Test
    fun osmStandardTileSourceNameMatches() {
        val tileSource = MapLayer.OSM_STANDARD.toTileSource()
        assertEquals("Mapnik", tileSource.name())
    }

    @Test
    fun cyclOsmTileSourceNameMatches() {
        val tileSource = MapLayer.CYCL_OSM.toTileSource()
        assertEquals("CyclOSM", tileSource.name())
    }
}
