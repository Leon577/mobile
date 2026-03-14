package com.worldmap.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.worldmap.app.navigation.Screen
import com.worldmap.app.ui.components.BottomNavBar
import com.worldmap.app.ui.screens.BookmarksScreen
import com.worldmap.app.ui.screens.MapScreen
import com.worldmap.app.ui.screens.RouteScreen
import com.worldmap.app.ui.screens.SearchScreen
import com.worldmap.app.ui.screens.SettingsScreen
import com.worldmap.app.ui.theme.WorldMapTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorldMapTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                Scaffold(
                    bottomBar = {
                        BottomNavBar(
                            currentRoute = currentRoute,
                            onNavigate = { screen ->
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                        )
                    },
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Map.route,
                        modifier = Modifier.padding(innerPadding),
                    ) {
                        composable(Screen.Map.route) { MapScreen() }
                        composable(Screen.Search.route) {
                            SearchScreen(
                                onPlaceSelected = { lat, lon ->
                                    navController.navigate(Screen.Map.route)
                                },
                            )
                        }
                        composable(Screen.Routes.route) { RouteScreen() }
                        composable(Screen.Bookmarks.route) { BookmarksScreen() }
                        composable(Screen.Settings.route) { SettingsScreen() }
                    }
                }
            }
        }
    }
}
