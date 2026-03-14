package com.worldmap.app.domain.model

import org.osmdroid.util.GeoPoint

/**
 * Состояние активной навигации по маршруту
 */
data class NavigationState(
    val isActive: Boolean = false,
    val route: Route? = null,
    val currentLocation: GeoPoint? = null,
    val remainingDistanceMeters: Double = 0.0,
    val remainingDurationSeconds: Double = 0.0,
    val coveredDistanceMeters: Double = 0.0,
    val currentStepIndex: Int = 0,
    val currentStep: RouteStep? = null,
    val nextStep: RouteStep? = null,
    val distanceToNextStepMeters: Double = 0.0,
    val bearingDegrees: Float = 0f,
    val speedKmh: Float = 0f,
    val progressPercent: Float = 0f,
    val isOffRoute: Boolean = false,
)
