package com.worldmap.app.domain.model

data class OfflineRegion(
    val id: Long = 0,
    val name: String,
    val minLat: Double,
    val maxLat: Double,
    val minLon: Double,
    val maxLon: Double,
    val minZoom: Int,
    val maxZoom: Int,
    val tileCount: Int = 0,
    val downloadedAt: Long = System.currentTimeMillis(),
)
