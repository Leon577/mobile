package com.worldmap.app.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OsrmApi {
    @GET("route/v1/{profile}/{coordinates}")
    suspend fun getRoute(
        @Path("profile") profile: String,
        @Path("coordinates") coordinates: String,
        @Query("overview") overview: String = "full",
        @Query("geometries") geometries: String = "polyline",
        @Query("steps") steps: Boolean = true,
    ): OsrmRouteResponse
}

@JsonClass(generateAdapter = true)
data class OsrmRouteResponse(
    @Json(name = "code") val code: String,
    @Json(name = "routes") val routes: List<OsrmRoute>,
)

@JsonClass(generateAdapter = true)
data class OsrmRoute(
    @Json(name = "geometry") val geometry: String,
    @Json(name = "distance") val distance: Double,
    @Json(name = "duration") val duration: Double,
    @Json(name = "legs") val legs: List<OsrmLeg>,
)

@JsonClass(generateAdapter = true)
data class OsrmLeg(
    @Json(name = "steps") val steps: List<OsrmStep>,
    @Json(name = "distance") val distance: Double,
    @Json(name = "duration") val duration: Double,
)

@JsonClass(generateAdapter = true)
data class OsrmStep(
    @Json(name = "maneuver") val maneuver: OsrmManeuver,
    @Json(name = "distance") val distance: Double,
    @Json(name = "duration") val duration: Double,
    @Json(name = "name") val name: String,
)

@JsonClass(generateAdapter = true)
data class OsrmManeuver(
    @Json(name = "type") val type: String,
    @Json(name = "modifier") val modifier: String? = null,
)
