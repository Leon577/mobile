package com.worldmap.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.worldmap.app.domain.model.OfflineRegion

@Entity(tableName = "offline_regions")
data class OfflineRegionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val minLat: Double,
    val maxLat: Double,
    val minLon: Double,
    val maxLon: Double,
    val minZoom: Int,
    val maxZoom: Int,
    val tileCount: Int = 0,
    val downloadedAt: Long = System.currentTimeMillis(),
) {
    fun toDomain() = OfflineRegion(id, name, minLat, maxLat, minLon, maxLon, minZoom, maxZoom, tileCount, downloadedAt)

    companion object {
        fun fromDomain(region: OfflineRegion) = OfflineRegionEntity(
            id = region.id,
            name = region.name,
            minLat = region.minLat,
            maxLat = region.maxLat,
            minLon = region.minLon,
            maxLon = region.maxLon,
            minZoom = region.minZoom,
            maxZoom = region.maxZoom,
            tileCount = region.tileCount,
            downloadedAt = region.downloadedAt,
        )
    }
}
