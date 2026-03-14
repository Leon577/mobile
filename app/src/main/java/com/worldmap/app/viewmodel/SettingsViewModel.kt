package com.worldmap.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.worldmap.app.data.repository.MapRepository
import com.worldmap.app.domain.model.OfflineRegion
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val mapRepository: MapRepository,
) : ViewModel() {

    val offlineRegions: StateFlow<List<OfflineRegion>> = mapRepository.getOfflineRegions()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _mapStyle = MutableStateFlow("Mapnik")
    val mapStyle: StateFlow<String> = _mapStyle.asStateFlow()

    fun setMapStyle(style: String) {
        _mapStyle.value = style
    }

    fun deleteOfflineRegion(id: Long) {
        viewModelScope.launch {
            mapRepository.deleteOfflineRegion(id)
        }
    }

    fun clearCache() {
        viewModelScope.launch {
            mapRepository.clearCache()
        }
    }
}
