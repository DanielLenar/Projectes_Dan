package com.example.mapd

import com.example.mapd.data.model.MapLayer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class MapLayerTest {

    @Test
    fun defaultLayerIsMapyOutdoor() {
        val defaultLayer = MapLayer.MAPY_OUTDOOR
        assertEquals("Mapy.cz Turística / Senderisme", defaultLayer.title)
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
    fun mapyOutdoorTileSourceNameMatches() {
        val tileSource = MapLayer.MAPY_OUTDOOR.toTileSource()
        assertEquals("Mapy.cz Tourist", tileSource.name())
    }

    @Test
    fun mapyBasicTileSourceNameMatches() {
        val tileSource = MapLayer.MAPY_BASIC.toTileSource()
        assertEquals("Mapy.cz Basic", tileSource.name())
    }

    @Test
    fun mapyAerialTileSourceNameMatches() {
        val tileSource = MapLayer.MAPY_AERIAL.toTileSource()
        assertEquals("Mapy.cz Aerial", tileSource.name())
    }
}
