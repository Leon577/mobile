package com.worldmap.app.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

interface NominatimApi {
    @GET("search")
    suspend fun search(
        @Query("q") query: String,
        @Query("format") format: String = "json",
        @Query("limit") limit: Int = 10,
        @Query("addressdetails") addressDetails: Int = 1,
    ): List<NominatimPlace>

    /** Обратное геокодирование — поиск POI по координатам */
    @GET("reverse")
    suspend fun reverse(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("format") format: String = "json",
        @Query("addressdetails") addressDetails: Int = 1,
        @Query("zoom") zoom: Int = 18,
    ): NominatimPlace

    /** Поиск POI рядом с точкой (viewbox фильтрация) */
    @GET("search")
    suspend fun searchNearby(
        @Query("q") query: String,
        @Query("format") format: String = "json",
        @Query("limit") limit: Int = 20,
        @Query("addressdetails") addressDetails: Int = 1,
        @Query("viewbox") viewbox: String,
        @Query("bounded") bounded: Int = 1,
    ): List<NominatimPlace>
}

@JsonClass(generateAdapter = true)
data class NominatimPlace(
    @Json(name = "place_id") val placeId: Long,
    @Json(name = "lat") val lat: String,
    @Json(name = "lon") val lon: String,
    @Json(name = "display_name") val displayName: String,
    @Json(name = "type") val type: String? = null,
    @Json(name = "category") val category: String? = null,
    @Json(name = "address") val address: NominatimAddress? = null,
)

@JsonClass(generateAdapter = true)
data class NominatimAddress(
    @Json(name = "road") val road: String? = null,
    @Json(name = "house_number") val houseNumber: String? = null,
    @Json(name = "city") val city: String? = null,
    @Json(name = "town") val town: String? = null,
    @Json(name = "village") val village: String? = null,
    @Json(name = "state") val state: String? = null,
    @Json(name = "country") val country: String? = null,
    @Json(name = "postcode") val postcode: String? = null,
) {
    fun formatShort(): String {
        val parts = mutableListOf<String>()
        road?.let { r ->
            houseNumber?.let { parts.add("$r, $it") } ?: parts.add(r)
        }
        (city ?: town ?: village)?.let { parts.add(it) }
        return parts.joinToString(", ").ifEmpty { country ?: "" }
    }
}
