package com.worldmap.app.data.repository

import android.content.Context
import com.worldmap.app.data.local.dao.OfflineRegionDao
import com.worldmap.app.data.local.entity.OfflineRegionEntity
import com.worldmap.app.domain.model.OfflineRegion
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.osmdroid.tileprovider.cachemanager.CacheManager
import org.osmdroid.tileprovider.modules.SqlTileWriter
import org.osmdroid.util.BoundingBox
import org.osmdroid.views.MapView
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.pow

@Singleton
class MapRepository @Inject constructor(
    private val offlineRegionDao: OfflineRegionDao,
    @ApplicationContext private val context: Context,
) {
    fun getOfflineRegions(): Flow<List<OfflineRegion>> =
        offlineRegionDao.getAllRegions().map { list -> list.map { it.toDomain() } }

    suspend fun saveOfflineRegion(region: OfflineRegion): Long =
        offlineRegionDao.insert(OfflineRegionEntity.fromDomain(region))

    suspend fun deleteOfflineRegion(id: Long) =
        offlineRegionDao.deleteById(id)

    fun estimateTileCount(
        minLat: Double, maxLat: Double,
        minLon: Double, maxLon: Double,
        minZoom: Int, maxZoom: Int,
    ): Int {
        var count = 0
        for (zoom in minZoom..maxZoom) {
            val n = 2.0.pow(zoom)
            val xMin = ((minLon + 180) / 360 * n).toInt()
            val xMax = ((maxLon + 180) / 360 * n).toInt()
            val yMin = ((1 - Math.log(Math.tan(Math.toRadians(maxLat)) + 1 / Math.cos(Math.toRadians(maxLat))) / Math.PI) / 2 * n).toInt()
            val yMax = ((1 - Math.log(Math.tan(Math.toRadians(minLat)) + 1 / Math.cos(Math.toRadians(minLat))) / Math.PI) / 2 * n).toInt()
            count += (xMax - xMin + 1) * (yMax - yMin + 1)
        }
        return count
    }

    suspend fun downloadRegion(
        mapView: MapView,
        boundingBox: BoundingBox,
        minZoom: Int,
        maxZoom: Int,
        onProgress: (Int, Int) -> Unit,
    ) {
        withContext(Dispatchers.IO) {
            val cacheManager = CacheManager(mapView)
            cacheManager.downloadAreaAsync(
                context,
                boundingBox,
                minZoom,
                maxZoom,
                object : CacheManager.CacheManagerCallback {
                    override fun onTaskComplete() {}
                    override fun onTaskFailed(errors: Int) {}
                    override fun updateProgress(progress: Int, currentZoomLevel: Int, zoomMin: Int, zoomMax: Int) {
                        onProgress(progress, currentZoomLevel)
                    }
                    override fun downloadStarted() {}
                    override fun setPossibleTilesInArea(total: Int) {}
                },
            )
        }
    }

    suspend fun clearCache() {
        withContext(Dispatchers.IO) {
            val writer = SqlTileWriter()
            writer.purgeCache()
            writer.onDetach()
        }
    }
}
