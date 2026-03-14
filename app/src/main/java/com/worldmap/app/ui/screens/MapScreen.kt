package com.worldmap.app.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.worldmap.app.ui.components.MapStyleSelector
import com.worldmap.app.ui.components.MarkerDialog
import com.worldmap.app.ui.components.NavigationWidget
import com.worldmap.app.ui.components.OsmMapView
import com.worldmap.app.ui.components.PoiBottomSheet
import com.worldmap.app.viewmodel.MapViewModel
import org.osmdroid.views.MapView

@Composable
fun MapScreen(
    viewModel: MapViewModel = hiltViewModel(),
) {
    val markers by viewModel.markers.collectAsState()
    val centerPoint by viewModel.centerPoint.collectAsState()
    val zoomLevel by viewModel.zoomLevel.collectAsState()
    val showMarkerDialog by viewModel.showMarkerDialog.collectAsState()
    val mapStyle by viewModel.mapStyle.collectAsState()
    val pois by viewModel.pois.collectAsState()
    val selectedPoi by viewModel.selectedPoi.collectAsState()
    val showPoiSheet by viewModel.showPoiSheet.collectAsState()
    val navigationState by viewModel.navigationState.collectAsState()
    val activeRoute by viewModel.activeRoute.collectAsState()

    var mapView by remember { mutableStateOf<MapView?>(null) }
    var showStyleSelector by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            )
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        OsmMapView(
            modifier = Modifier.fillMaxSize(),
            centerPoint = centerPoint,
            zoomLevel = zoomLevel,
            markers = markers,
            route = activeRoute,
            pois = pois,
            mapStyle = mapStyle,
            navigationState = navigationState,
            onLongPress = { viewModel.onLongPress(it) },
            onSingleTap = { viewModel.onSingleTap(it) },
            onPoiClick = { viewModel.onPoiClick(it) },
            onMapViewReady = { mapView = it },
        )

        // Селектор стилей карты (вверху)
        AnimatedVisibility(
            visible = showStyleSelector,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 8.dp),
            enter = slideInVertically(initialOffsetY = { -it }),
            exit = slideOutVertically(targetOffsetY = { -it }),
        ) {
            MapStyleSelector(
                currentStyle = mapStyle,
                onStyleSelected = {
                    viewModel.setMapStyle(it)
                    showStyleSelector = false
                },
            )
        }

        // Кнопки управления (справа)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(16.dp),
        ) {
            SmallFloatingActionButton(
                onClick = { showStyleSelector = !showStyleSelector },
            ) {
                Icon(Icons.Default.Layers, contentDescription = "Стиль карты")
            }
            SmallFloatingActionButton(
                onClick = { mapView?.controller?.zoomIn() },
                modifier = Modifier.padding(top = 8.dp),
            ) {
                Icon(Icons.Default.Add, contentDescription = "Увеличить")
            }
            SmallFloatingActionButton(
                onClick = { mapView?.controller?.zoomOut() },
                modifier = Modifier.padding(top = 8.dp),
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Уменьшить")
            }
            SmallFloatingActionButton(
                onClick = { viewModel.searchPoisNearby(centerPoint) },
                modifier = Modifier.padding(top = 8.dp),
            ) {
                Icon(Icons.Default.NearMe, contentDescription = "Объекты рядом")
            }
        }

        // Кнопка «Моё местоположение»
        if (!navigationState.isActive) {
            FloatingActionButton(
                onClick = {
                    mapView?.let { mv ->
                        val overlays = mv.overlays.filterIsInstance<org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay>()
                        overlays.firstOrNull()?.myLocation?.let { loc ->
                            viewModel.moveTo(loc)
                        }
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = "Моё местоположение")
            }
        }

        // Виджет навигации (внизу)
        NavigationWidget(
            navigationState = navigationState,
            onStopNavigation = { viewModel.stopNavigation() },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
        )

        // Панель информации о POI
        if (showPoiSheet && selectedPoi != null) {
            PoiBottomSheet(
                poi = selectedPoi!!,
                onDismiss = { viewModel.dismissPoiSheet() },
                onNavigateTo = { viewModel.dismissPoiSheet() },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (navigationState.isActive) 200.dp else 0.dp),
            )
        }
    }

    showMarkerDialog?.let { point ->
        MarkerDialog(
            onDismiss = { viewModel.dismissMarkerDialog() },
            onConfirm = { title, description ->
                viewModel.addMarker(title, description, point)
            },
        )
    }
}
