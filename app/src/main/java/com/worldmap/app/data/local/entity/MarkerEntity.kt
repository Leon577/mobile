package com.worldmap.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.worldmap.app.domain.model.MapMarker

@Entity(tableName = "markers")
data class MarkerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val latitude: Double,
    val longitude: Double,
    val title: String,
    val description: String = "",
    val color: Int = 0xFF1565C0.toInt(),
    val createdAt: Long = System.currentTimeMillis(),
) {
    fun toDomain() = MapMarker(id, latitude, longitude, title, description, color, createdAt)

    companion object {
        fun fromDomain(marker: MapMarker) = MarkerEntity(
            id = marker.id,
            latitude = marker.latitude,
            longitude = marker.longitude,
            title = marker.title,
            description = marker.description,
            color = marker.color,
            createdAt = marker.createdAt,
        )
    }
}
