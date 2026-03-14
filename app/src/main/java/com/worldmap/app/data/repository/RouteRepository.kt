package com.worldmap.app.data.repository

import com.worldmap.app.data.remote.NominatimApi
import com.worldmap.app.data.remote.NominatimPlace
import com.worldmap.app.data.remote.OsrmApi
import com.worldmap.app.domain.model.Route
import com.worldmap.app.domain.model.RouteProfile
import com.worldmap.app.domain.model.RouteStep
import org.osmdroid.util.GeoPoint
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RouteRepository @Inject constructor(
    private val nominatimApi: NominatimApi,
    private val osrmApi: OsrmApi,
) {
    suspend fun searchPlaces(query: String): List<NominatimPlace> =
        nominatimApi.search(query)

    suspend fun getRoute(
        from: GeoPoint,
        to: GeoPoint,
        profile: RouteProfile = RouteProfile.Driving,
    ): Route? {
        val coordinates = "${from.longitude},${from.latitude};${to.longitude},${to.latitude}"
        val response = osrmApi.getRoute(profile = profile.value, coordinates = coordinates)

        if (response.code != "Ok" || response.routes.isEmpty()) return null

        val route = response.routes.first()
        val points = decodePolyline(route.geometry)
        val steps = route.legs.flatMap { leg ->
            leg.steps.map { step ->
                RouteStep(
                    instruction = formatInstruction(step.maneuver.type, step.maneuver.modifier, step.name),
                    distanceMeters = step.distance,
                    durationSeconds = step.duration,
                )
            }
        }

        return Route(
            points = points,
            distanceMeters = route.distance,
            durationSeconds = route.duration,
            steps = steps,
        )
    }

    private fun formatInstruction(type: String, modifier: String?, name: String): String {
        val direction = when (modifier) {
            "left" -> "налево"
            "right" -> "направо"
            "straight" -> "прямо"
            "slight left" -> "немного налево"
            "slight right" -> "немного направо"
            "sharp left" -> "резко налево"
            "sharp right" -> "резко направо"
            "uturn" -> "разворот"
            else -> ""
        }
        val action = when (type) {
            "depart" -> "Начало маршрута"
            "arrive" -> "Прибытие"
            "turn" -> "Поверните $direction"
            "continue" -> "Продолжайте $direction"
            "merge" -> "Выезд на дорогу"
            "fork" -> "На развилке $direction"
            "roundabout" -> "На кольце $direction"
            else -> type
        }
        return if (name.isNotEmpty()) "$action на $name" else action
    }

    companion object {
        fun decodePolyline(encoded: String): List<GeoPoint> {
            val points = mutableListOf<GeoPoint>()
            var index = 0
            var lat = 0
            var lng = 0

            while (index < encoded.length) {
                var shift = 0
                var result = 0
                var b: Int
                do {
                    b = encoded[index++].code - 63
                    result = result or ((b and 0x1f) shl shift)
                    shift += 5
                } while (b >= 0x20)
                lat += if (result and 1 != 0) (result shr 1).inv() else result shr 1

                shift = 0
                result = 0
                do {
                    b = encoded[index++].code - 63
                    result = result or ((b and 0x1f) shl shift)
                    shift += 5
                } while (b >= 0x20)
                lng += if (result and 1 != 0) (result shr 1).inv() else result shr 1

                points.add(GeoPoint(lat / 1E5, lng / 1E5))
            }
            return points
        }
    }
}
