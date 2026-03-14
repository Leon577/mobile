package com.worldmap.app.data.repository

import android.location.Location
import com.worldmap.app.data.remote.NominatimApi
import com.worldmap.app.data.remote.NominatimPlace
import com.worldmap.app.domain.model.PoiCategory
import com.worldmap.app.domain.model.PointOfInterest
import org.osmdroid.util.GeoPoint
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Репозиторий для поиска POI (точек интереса) поблизости.
 * Использует Nominatim API для обратного геокодирования и поиска.
 */
@Singleton
class PoiRepository @Inject constructor(
    private val nominatimApi: NominatimApi,
) {
    /** Поиск POI рядом с указанной точкой (viewbox ± offset) */
    suspend fun searchNearby(
        center: GeoPoint,
        query: String = "*",
        radiusKm: Double = 2.0,
    ): List<PointOfInterest> {
        val offset = radiusKm / 111.0 // приблизительно 1 градус = 111 км
        val viewbox = "${center.longitude - offset},${center.latitude + offset}," +
                "${center.longitude + offset},${center.latitude - offset}"

        val searchQuery = if (query == "*") "restaurant|hotel|shop|fuel|hospital|bank|parking|park|museum" else query

        return try {
            val places = nominatimApi.searchNearby(
                query = searchQuery,
                viewbox = viewbox,
            )
            places.map { it.toPointOfInterest(center) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /** Получить информацию об объекте по координатам (обратное геокодирование) */
    suspend fun getPlaceInfo(point: GeoPoint): PointOfInterest? {
        return try {
            val place = nominatimApi.reverse(lat = point.latitude, lon = point.longitude)
            place.toPointOfInterest(point)
        } catch (e: Exception) {
            null
        }
    }

    /** Поиск POI по категории */
    suspend fun searchByCategory(
        center: GeoPoint,
        category: String,
        radiusKm: Double = 5.0,
    ): List<PointOfInterest> {
        return searchNearby(center, category, radiusKm)
    }

    private fun NominatimPlace.toPointOfInterest(center: GeoPoint): PointOfInterest {
        val lat = this.lat.toDoubleOrNull() ?: 0.0
        val lon = this.lon.toDoubleOrNull() ?: 0.0
        val results = FloatArray(1)
        Location.distanceBetween(center.latitude, center.longitude, lat, lon, results)

        return PointOfInterest(
            id = placeId,
            latitude = lat,
            longitude = lon,
            name = displayName.split(",").firstOrNull()?.trim() ?: "Без названия",
            type = type ?: "",
            category = PoiCategory.fromOsmType(type),
            address = address?.formatShort() ?: displayName.split(",").drop(1).take(2).joinToString(",").trim(),
            description = displayName,
            distance = results[0],
        )
    }
}
