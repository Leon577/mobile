package com.worldmap.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.worldmap.app.data.remote.NominatimPlace
import com.worldmap.app.data.repository.RouteRepository
import com.worldmap.app.domain.model.Route
import com.worldmap.app.domain.model.RouteProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.osmdroid.util.GeoPoint
import javax.inject.Inject

@HiltViewModel
class RouteViewModel @Inject constructor(
    private val routeRepository: RouteRepository,
) : ViewModel() {

    private val _fromQuery = MutableStateFlow("")
    val fromQuery: StateFlow<String> = _fromQuery.asStateFlow()

    private val _toQuery = MutableStateFlow("")
    val toQuery: StateFlow<String> = _toQuery.asStateFlow()

    private val _fromPoint = MutableStateFlow<GeoPoint?>(null)
    val fromPoint: StateFlow<GeoPoint?> = _fromPoint.asStateFlow()

    private val _toPoint = MutableStateFlow<GeoPoint?>(null)
    val toPoint: StateFlow<GeoPoint?> = _toPoint.asStateFlow()

    private val _fromSuggestions = MutableStateFlow<List<NominatimPlace>>(emptyList())
    val fromSuggestions: StateFlow<List<NominatimPlace>> = _fromSuggestions.asStateFlow()

    private val _toSuggestions = MutableStateFlow<List<NominatimPlace>>(emptyList())
    val toSuggestions: StateFlow<List<NominatimPlace>> = _toSuggestions.asStateFlow()

    private val _route = MutableStateFlow<Route?>(null)
    val route: StateFlow<Route?> = _route.asStateFlow()

    private val _profile = MutableStateFlow(RouteProfile.Driving)
    val profile: StateFlow<RouteProfile> = _profile.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun onFromQueryChange(query: String) {
        _fromQuery.value = query
        if (query.length >= 2) {
            viewModelScope.launch {
                try {
                    _fromSuggestions.value = routeRepository.searchPlaces(query)
                } catch (_: Exception) {}
            }
        } else {
            _fromSuggestions.value = emptyList()
        }
    }

    fun onToQueryChange(query: String) {
        _toQuery.value = query
        if (query.length >= 2) {
            viewModelScope.launch {
                try {
                    _toSuggestions.value = routeRepository.searchPlaces(query)
                } catch (_: Exception) {}
            }
        } else {
            _toSuggestions.value = emptyList()
        }
    }

    fun selectFromPlace(place: NominatimPlace) {
        _fromPoint.value = GeoPoint(place.lat.toDouble(), place.lon.toDouble())
        _fromQuery.value = place.displayName.split(",").first()
        _fromSuggestions.value = emptyList()
    }

    fun selectToPlace(place: NominatimPlace) {
        _toPoint.value = GeoPoint(place.lat.toDouble(), place.lon.toDouble())
        _toQuery.value = place.displayName.split(",").first()
        _toSuggestions.value = emptyList()
    }

    fun setProfile(profile: RouteProfile) {
        _profile.value = profile
    }

    fun buildRoute() {
        val from = _fromPoint.value ?: return
        val to = _toPoint.value ?: return

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val result = routeRepository.getRoute(from, to, _profile.value)
                if (result != null) {
                    _route.value = result
                } else {
                    _error.value = "Маршрут не найден"
                }
            } catch (e: Exception) {
                _error.value = "Ошибка: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearRoute() {
        _route.value = null
        _fromPoint.value = null
        _toPoint.value = null
        _fromQuery.value = ""
        _toQuery.value = ""
    }
}
