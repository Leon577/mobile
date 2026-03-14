package com.worldmap.app.ui.components

import android.graphics.Color
import android.graphics.Paint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.worldmap.app.data.tiles.MapTileSources
import com.worldmap.app.domain.model.MapMarker
import com.worldmap.app.domain.model.NavigationState
import com.worldmap.app.domain.model.PointOfInterest
import com.worldmap.app.domain.model.Route
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

@Composable
fun OsmMapView(
    modifier: Modifier = Modifier,
    centerPoint: GeoPoint,
    zoomLevel: Double,
    markers: List<MapMarker> = emptyList(),
    route: Route? = null,
    pois: List<PointOfInterest> = emptyList(),
    mapStyle: String = "Стандартная",
    navigationState: NavigationState = NavigationState(),
    onLongPress: (GeoPoint) -> Unit = {},
    onSingleTap: (GeoPoint) -> Unit = {},
    onPoiClick: (PointOfInterest) -> Unit = {},
    onMapViewReady: (MapView) -> Unit = {},
) {
    val context = LocalContext.current
    val mapView = remember {
        // Оптимизация: настройка кэша тайлов
        Configuration.getInstance().apply {
            osmdroidTileCache = context.cacheDir.resolve("osmdroid")
            tileFileSystemCacheMaxBytes = 300L * 1024 * 1024 // 300MB кэш
            tileFileSystemCacheTrimBytes = 250L * 1024 * 1024
            tileDownloadThreads = 4.toShort()
            tileFileSystemThreads = 4.toShort()
        }

        MapView(context).apply {
            setTileSource(MapTileSources.getByName(mapStyle))
            setMultiTouchControls(true)
            isHorizontalMapRepetitionEnabled = true
            isVerticalMapRepetitionEnabled = false
            setScrollableAreaLimitLatitude(85.0, -85.0, 0)
            controller.setZoom(zoomLevel)
            controller.setCenter(centerPoint)

            // Оптимизация отрисовки
            isTilesScaledToDpi = true
            setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)

            // GPS-оверлей
            val locationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(context), this)
            locationOverlay.enableMyLocation()
            overlays.add(locationOverlay)

            // Обработчик нажатий
            val eventsOverlay = MapEventsOverlay(object : MapEventsReceiver {
                override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                    p?.let { onSingleTap(it) }
                    return false
                }

                override fun longPressHelper(p: GeoPoint?): Boolean {
                    p?.let { onLongPress(it) }
                    return true
                }
            })
            overlays.add(eventsOverlay)
        }
    }

    // Переключение стиля карты (спутник, гибрид и т.д.)
    LaunchedEffect(mapStyle) {
        val tileSource = MapTileSources.getByName(mapStyle)
        mapView.setTileSource(tileSource)
        mapView.invalidate()
    }

    // Анимация к точке
    LaunchedEffect(centerPoint, zoomLevel) {
        mapView.controller.animateTo(centerPoint, zoomLevel, 500L)
    }

    // Отрисовка пользовательских маркеров
    LaunchedEffect(markers) {
        mapView.overlays.removeAll { it is Marker && (it.id == null || it.id.startsWith("user_")) }
        markers.forEach { mapMarker ->
            val marker = Marker(mapView).apply {
                id = "user_${mapMarker.id}"
                position = GeoPoint(mapMarker.latitude, mapMarker.longitude)
                title = mapMarker.title
                snippet = mapMarker.description
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }
            mapView.overlays.add(marker)
        }
        mapView.invalidate()
    }

    // Отрисовка POI (объектов на карте)
    LaunchedEffect(pois) {
        mapView.overlays.removeAll { it is Marker && it.id?.startsWith("poi_") == true }
        pois.forEach { poi ->
            val marker = Marker(mapView).apply {
                id = "poi_${poi.id}"
                position = GeoPoint(poi.latitude, poi.longitude)
                title = poi.name
                snippet = buildString {
                    append(poi.category.icon)
                    append(" ")
                    append(poi.category.label)
                    if (poi.address.isNotEmpty()) {
                        append("\n")
                        append(poi.address)
                    }
                    if (poi.distance > 0) {
                        append("\n")
                        if (poi.distance >= 1000) {
                            append("%.1f км".format(poi.distance / 1000))
                        } else {
                            append("%.0f м".format(poi.distance))
                        }
                    }
                }
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                setOnMarkerClickListener { _, _ ->
                    onPoiClick(poi)
                    showInfoWindow()
                    true
                }
            }
            mapView.overlays.add(marker)
        }
        mapView.invalidate()
    }

    // Отрисовка маршрута и навигации
    LaunchedEffect(route, navigationState) {
        mapView.overlays.removeAll { it is Polyline }
        if (navigationState.isActive && navigationState.route != null && navigationState.currentLocation != null) {
            val routePoints = navigationState.route.points
            val currentLoc = navigationState.currentLocation

            var minDist = Double.MAX_VALUE
            var closestIdx = 0
            routePoints.forEachIndexed { idx, pt ->
                val d = currentLoc.distanceToAsDouble(pt)
                if (d < minDist) {
                    minDist = d
                    closestIdx = idx
                }
            }

            // Пройденный путь (серый)
            if (closestIdx > 0) {
                val coveredLine = Polyline().apply {
                    id = "nav_covered"
                    setPoints(routePoints.subList(0, closestIdx + 1))
                    outlinePaint.color = Color.parseColor("#9E9E9E")
                    outlinePaint.strokeWidth = 8f
                    outlinePaint.isAntiAlias = true
                    outlinePaint.strokeCap = Paint.Cap.ROUND
                }
                mapView.overlays.add(coveredLine)
            }

            // Оставшийся путь (синий)
            if (closestIdx < routePoints.size - 1) {
                val remainingPoints = mutableListOf(currentLoc)
                remainingPoints.addAll(routePoints.subList(closestIdx + 1, routePoints.size))
                val remainingLine = Polyline().apply {
                    id = "nav_remaining"
                    setPoints(remainingPoints)
                    outlinePaint.color = Color.parseColor("#1565C0")
                    outlinePaint.strokeWidth = 10f
                    outlinePaint.isAntiAlias = true
                    outlinePaint.strokeCap = Paint.Cap.ROUND
                    outlinePaint.strokeJoin = Paint.Join.ROUND
                }
                mapView.overlays.add(remainingLine)
            }

            mapView.controller.animateTo(currentLoc)
        } else {
            route?.let { r ->
                val polyline = Polyline().apply {
                    setPoints(r.points)
                    outlinePaint.color = Color.parseColor("#1565C0")
                    outlinePaint.strokeWidth = 10f
                    outlinePaint.isAntiAlias = true
                    outlinePaint.strokeCap = Paint.Cap.ROUND
                    outlinePaint.strokeJoin = Paint.Join.ROUND
                }
                mapView.overlays.add(polyline)
                if (r.points.isNotEmpty()) {
                    mapView.zoomToBoundingBox(polyline.bounds, true, 100)
                }
            }
        }
        mapView.invalidate()
    }

    DisposableEffect(Unit) {
        onMapViewReady(mapView)
        onDispose {
            mapView.onDetach()
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
    )
}
