package com.worldmap.app.data.tiles

import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.MapTileIndex

/**
 * Коллекция тайловых источников для карты:
 * - Стандартная (Mapnik)
 * - Спутник (Esri World Imagery)
 * - Гибрид (Google Hybrid)
 * - Рельеф (OpenTopoMap)
 * - Велосипедная (CyclOSM)
 */
object MapTileSources {

    /** Стандартная карта OSM */
    val MAPNIK = TileSourceFactory.MAPNIK

    /** Спутниковый снимок (Esri World Imagery — бесплатный) */
    val SATELLITE: OnlineTileSourceBase = object : OnlineTileSourceBase(
        "EsriWorldImagery",
        0, 19, 256, ".jpg",
        arrayOf(
            "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/",
        ),
        "Esri, Maxar, Earthstar Geographics",
    ) {
        override fun getTileURLString(pMapTileIndex: Long): String {
            val zoom = MapTileIndex.getZoom(pMapTileIndex)
            val x = MapTileIndex.getX(pMapTileIndex)
            val y = MapTileIndex.getY(pMapTileIndex)
            return "${baseUrl}$zoom/$y/$x"
        }
    }

    /** Гибридная карта (Google Hybrid — спутник + подписи дорог) */
    val HYBRID: OnlineTileSourceBase = object : OnlineTileSourceBase(
        "GoogleHybrid",
        0, 20, 256, ".png",
        arrayOf(
            "https://mt0.google.com/vt/lyrs=y&hl=ru&",
            "https://mt1.google.com/vt/lyrs=y&hl=ru&",
            "https://mt2.google.com/vt/lyrs=y&hl=ru&",
            "https://mt3.google.com/vt/lyrs=y&hl=ru&",
        ),
        "Google",
    ) {
        override fun getTileURLString(pMapTileIndex: Long): String {
            val zoom = MapTileIndex.getZoom(pMapTileIndex)
            val x = MapTileIndex.getX(pMapTileIndex)
            val y = MapTileIndex.getY(pMapTileIndex)
            return "${baseUrl}x=$x&y=$y&z=$zoom"
        }
    }

    /** Рельефная карта (OpenTopoMap) */
    val TOPO: OnlineTileSourceBase = XYTileSource(
        "OpenTopoMap",
        0, 17, 256, ".png",
        arrayOf(
            "https://a.tile.opentopomap.org/",
            "https://b.tile.opentopomap.org/",
            "https://c.tile.opentopomap.org/",
        ),
        "OpenTopoMap contributors",
    )

    /** Велосипедная карта (CyclOSM) */
    val CYCLOSM: OnlineTileSourceBase = XYTileSource(
        "CyclOSM",
        0, 19, 256, ".png",
        arrayOf(
            "https://a.tile-cyclosm.openstreetmap.fr/cyclosm/",
            "https://b.tile-cyclosm.openstreetmap.fr/cyclosm/",
            "https://c.tile-cyclosm.openstreetmap.fr/cyclosm/",
        ),
        "CyclOSM | OpenStreetMap contributors",
    )

    /** Список всех доступных стилей */
    enum class MapStyle(val label: String, val tileSource: OnlineTileSourceBase) {
        Standard("Стандартная", MAPNIK),
        Satellite("Спутник", SATELLITE),
        Hybrid("Гибрид", HYBRID),
        Topo("Рельеф", TOPO),
        CyclOSM("Велосипедная", CYCLOSM),
    }

    /** Получить тайловый источник по имени стиля */
    fun getByName(name: String): OnlineTileSourceBase {
        return MapStyle.entries.find { it.label == name || it.name == name }?.tileSource ?: MAPNIK
    }
}
