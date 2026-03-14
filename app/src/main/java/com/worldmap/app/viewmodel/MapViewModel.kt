package com.worldmap.app.viewmodel

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.worldmap.app.data.repository.MarkerRepository
import com.worldmap.app.data.repository.PoiRepository
import com.worldmap.app.domain.model.MapMarker
import com.worldmap.app.domain.model.NavigationState
import com.worldmap.app.domain.model.PointOfInterest
import com.worldmap.app.domain.model.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.osmdroid.util.GeoPoint
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    private val markerRepository: MarkerRepository,
    private val poiRepository: PoiRepository,
) : ViewModel() {

    val markers: StateFlow<List<MapMarker>> = markerRepository.getAllMarkers()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _centerPoint = MutableStateFlow(GeoPoint(55.7558, 37.6173))
    val centerPoint: StateFlow<GeoPoint> = _centerPoint.asStateFlow()

    private val _zoomLevel = MutableStateFlow(5.0)
    val zoomLevel: StateFlow<Double> = _zoomLevel.asStateFlow()

    private val _showMarkerDialog = MutableStateFlow<GeoPoint?>(null)
    val showMarkerDialog: StateFlow<GeoPoint?> = _showMarkerDialog.asStateFlow()

    // Стиль карты (Стандартная, Спутник, Гибрид, Рельеф, Велосипедная)
    private val _mapStyle = MutableStateFlow("Стандартная")
    val mapStyle: StateFlow<String> = _mapStyle.asStateFlow()

    // POI (объекты на карте)
    private val _pois = MutableStateFlow<List<PointOfInterest>>(emptyList())
    val pois: StateFlow<List<PointOfInterest>> = _pois.asStateFlow()

    private val _selectedPoi = MutableStateFlow<PointOfInterest?>(null)
    val selectedPoi: StateFlow<PointOfInterest?> = _selectedPoi.asStateFlow()

    private val _showPoiSheet = MutableStateFlow(false)
    val showPoiSheet: StateFlow<Boolean> = _showPoiSheet.asStateFlow()

    // Навигация по маршруту
    private val _navigationState = MutableStateFlow(NavigationState())
    val navigationState: StateFlow<NavigationState> = _navigationState.asStateFlow()

    private val _activeRoute = MutableStateFlow<Route?>(null)
    val activeRoute: StateFlow<Route?> = _activeRoute.asStateFlow()

    private var poiSearchJob: Job? = null

    fun onLongPress(point: GeoPoint) {
        _showMarkerDialog.value = point
    }

    fun dismissMarkerDialog() {
        _showMarkerDialog.value = null
    }

    fun addMarker(title: String, description: String, point: GeoPoint) {
        viewModelScope.launch {
            markerRepository.addMarker(
                MapMarker(
                    latitude = point.latitude,
                    longitude = point.longitude,
                    title = title,
                    description = description,
                ),
            )
            _showMarkerDialog.value = null
        }
    }

    fun deleteMarker(id: Long) {
        viewModelScope.launch {
            markerRepository.deleteMarker(id)
        }
    }

    fun moveTo(point: GeoPoint, zoom: Double = 15.0) {
        _centerPoint.value = point
        _zoomLevel.value = zoom
    }

    // === Стиль карты ===

    fun setMapStyle(style: String) {
        _mapStyle.value = style
    }

    // === POI ===

    fun searchPoisNearby(center: GeoPoint, query: String = "*") {
        poiSearchJob?.cancel()
        poiSearchJob = viewModelScope.launch {
            delay(300)
            try {
                val results = poiRepository.searchNearby(center, query)
                _pois.value = results
            } catch (_: Exception) {}
        }
    }

    fun onPoiClick(poi: PointOfInterest) {
        _selectedPoi.value = poi
        _showPoiSheet.value = true
    }

    fun dismissPoiSheet() {
        _showPoiSheet.value = false
        _selectedPoi.value = null
    }

    fun onSingleTap(point: GeoPoint) {
        viewModelScope.launch {
            try {
                val poi = poiRepository.getPlaceInfo(point)
                if (poi != null) {
                    _selectedPoi.value = poi
                    _showPoiSheet.value = true
                }
            } catch (_: Exception) {}
        }
    }

    fun clearPois() {
        _pois.value = emptyList()
    }

    // === Навигация ===

    fun startNavigation(route: Route) {
        _activeRoute.value = route
        _navigationState.value = NavigationState(
            isActive = true,
            route = route,
            remainingDistanceMeters = route.distanceMeters,
            remainingDurationSeconds = route.durationSeconds,
            currentStepIndex = 0,
            currentStep = route.steps.firstOrNull(),
            nextStep = route.steps.getOrNull(1),
        )
    }

    fun updateNavigationLocation(location: Location) {
        val state = _navigationState.value
        if (!state.isActive || state.route == null) return

        val currentLoc = GeoPoint(location.latitude, location.longitude)
        val routePoints = state.route.points

        var minDist = Double.MAX_VALUE
        var closestIdx = 0
        routePoints.forEachIndexed { idx, pt ->
            val d = currentLoc.distanceToAsDouble(pt)
            if (d < minDist) {
                minDist = d
                closestIdx = idx
            }
        }

        // Оставшееся расстояние
        var remainingDist = 0.0
        for (i in closestIdx until routePoints.size - 1) {
            remainingDist += routePoints[i].distanceToAsDouble(routePoints[i + 1])
        }

        val totalDist = state.route.distanceMeters
        val coveredDist = totalDist - remainingDist
        val progress = if (totalDist > 0) (coveredDist / totalDist * 100).toFloat().coerceIn(0f, 100f) else 0f

        val remainingTime = if (totalDist > 0) {
            state.route.durationSeconds * (remainingDist / totalDist)
        } else 0.0

        val totalSteps = state.route.steps.size
        val stepIdx = ((closestIdx.toFloat() / routePoints.size) * totalSteps).toInt()
            .coerceIn(0, totalSteps - 1)

        val isOffRoute = minDist > 50.0

        _navigationState.value = state.copy(
            currentLocation = currentLoc,
            remainingDistanceMeters = remainingDist,
            remainingDurationSeconds = remainingTime,
            coveredDistanceMeters = coveredDist,
            currentStepIndex = stepIdx,
            currentStep = state.route.steps.getOrNull(stepIdx),
            nextStep = state.route.steps.getOrNull(stepIdx + 1),
            distanceToNextStepMeters = minDist,
            bearingDegrees = location.bearing,
            speedKmh = location.speed * 3.6f,
            progressPercent = progress,
            isOffRoute = isOffRoute,
        )

        _centerPoint.value = currentLoc
    }

    fun stopNavigation() {
        _navigationState.value = NavigationState()
        _activeRoute.value = null
    }

    fun isNavigating(): Boolean = _navigationState.value.isActive
}
