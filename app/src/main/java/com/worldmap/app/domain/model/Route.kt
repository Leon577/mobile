package com.worldmap.app.domain.model

import org.osmdroid.util.GeoPoint

data class Route(
    val points: List<GeoPoint>,
    val distanceMeters: Double,
    val durationSeconds: Double,
    val steps: List<RouteStep>,
)

data class RouteStep(
    val instruction: String,
    val distanceMeters: Double,
    val durationSeconds: Double,
)

enum class RouteProfile(val value: String, val label: String) {
    Driving("driving", "Авто"),
    Walking("foot", "Пешком"),
    Cycling("cycling", "Велосипед"),
}
