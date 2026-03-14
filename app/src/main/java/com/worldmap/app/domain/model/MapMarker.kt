package com.worldmap.app.domain.model

data class MapMarker(
    val id: Long = 0,
    val latitude: Double,
    val longitude: Double,
    val title: String,
    val description: String = "",
    val color: Int = 0xFF1565C0.toInt(),
    val createdAt: Long = System.currentTimeMillis(),
)
