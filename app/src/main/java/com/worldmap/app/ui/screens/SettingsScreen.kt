package com.worldmap.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.worldmap.app.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val offlineRegions by viewModel.offlineRegions.collectAsState()
    var showMapStyleDialog by remember { mutableStateOf(false) }
    val currentMapStyle by viewModel.mapStyle.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Text(
                text = "Настройки",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(16.dp),
            )
        }

        item {
            ListItem(
                headlineContent = { Text("Стиль карты") },
                supportingContent = { Text(currentMapStyle) },
                leadingContent = { Icon(Icons.Default.Map, contentDescription = null) },
                modifier = Modifier.clickable { showMapStyleDialog = true },
            )
            HorizontalDivider()
        }

        item {
            ListItem(
                headlineContent = { Text("Очистить кэш карт") },
                supportingContent = { Text("Удалить загруженные тайлы") },
                modifier = Modifier.clickable { viewModel.clearCache() },
            )
            HorizontalDivider()
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Оффлайн-карты",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }

        if (offlineRegions.isEmpty()) {
            item {
                Text(
                    text = "Нет скачанных регионов",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }

        items(offlineRegions) { region ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(region.name, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Зум: ${region.minZoom}-${region.maxZoom} | ${region.tileCount} тайлов",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { viewModel.deleteOfflineRegion(region.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    if (showMapStyleDialog) {
        val styles = listOf("Стандартная", "Спутник", "Гибрид", "Рельеф", "Велосипедная")
        AlertDialog(
            onDismissRequest = { showMapStyleDialog = false },
            title = { Text("Стиль карты") },
            text = {
                Column {
                    styles.forEach { style ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setMapStyle(style)
                                    showMapStyleDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = currentMapStyle == style,
                                onClick = {
                                    viewModel.setMapStyle(style)
                                    showMapStyleDialog = false
                                },
                            )
                            Text(style, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMapStyleDialog = false }) {
                    Text("Закрыть")
                }
            },
        )
    }
}
