package com.worldmap.app.data.repository

import com.worldmap.app.data.local.dao.MarkerDao
import com.worldmap.app.data.local.entity.MarkerEntity
import com.worldmap.app.domain.model.MapMarker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MarkerRepository @Inject constructor(
    private val markerDao: MarkerDao,
) {
    fun getAllMarkers(): Flow<List<MapMarker>> =
        markerDao.getAllMarkers().map { list -> list.map { it.toDomain() } }

    fun searchMarkers(query: String): Flow<List<MapMarker>> =
        markerDao.searchMarkers(query).map { list -> list.map { it.toDomain() } }

    suspend fun addMarker(marker: MapMarker): Long =
        markerDao.insert(MarkerEntity.fromDomain(marker))

    suspend fun updateMarker(marker: MapMarker) =
        markerDao.update(MarkerEntity.fromDomain(marker))

    suspend fun deleteMarker(id: Long) =
        markerDao.deleteById(id)
}
