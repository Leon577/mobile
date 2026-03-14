package com.worldmap.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

enum class Screen(val route: String, val title: String, val icon: ImageVector) {
    Map("map", "Карта", Icons.Default.Map),
    Search("search", "Поиск", Icons.Default.Search),
    Routes("routes", "Маршруты", Icons.Default.Route),
    Bookmarks("bookmarks", "Закладки", Icons.Default.Bookmarks),
    Settings("settings", "Настройки", Icons.Default.Settings),
}
