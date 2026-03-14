package com.worldmap.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.worldmap.app.data.local.dao.MarkerDao
import com.worldmap.app.data.local.dao.OfflineRegionDao
import com.worldmap.app.data.local.entity.MarkerEntity
import com.worldmap.app.data.local.entity.OfflineRegionEntity

@Database(
    entities = [MarkerEntity::class, OfflineRegionEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun markerDao(): MarkerDao
    abstract fun offlineRegionDao(): OfflineRegionDao
}
