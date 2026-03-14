package com.worldmap.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.worldmap.app.domain.model.RouteProfile
import com.worldmap.app.viewmodel.MapViewModel
import com.worldmap.app.viewmodel.RouteViewModel
import kotlin.math.roundToInt

@Composable
fun RouteScreen(
    viewModel: RouteViewModel = hiltViewModel(),
    mapViewModel: MapViewModel = hiltViewModel(),
) {
    val fromQuery by viewModel.fromQuery.collectAsState()
    val toQuery by viewModel.toQuery.collectAsState()
    val fromSuggestions by viewModel.fromSuggestions.collectAsState()
    val toSuggestions by viewModel.toSuggestions.collectAsState()
    val route by viewModel.route.collectAsState()
    val profile by viewModel.profile.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val fromPoint by viewModel.fromPoint.collectAsState()
    val toPoint by viewModel.toPoint.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        item {
            OutlinedTextField(
                value = fromQuery,
                onValueChange = viewModel::onFromQueryChange,
                label = { Text("Откуда") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (fromSuggestions.isNotEmpty()) {
            items(fromSuggestions.take(5)) { place ->
                Text(
                    text = place.displayName.split(",").take(2).joinToString(", "),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectFromPlace(place) }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }

        item {
            OutlinedTextField(
                value = toQuery,
                onValueChange = viewModel::onToQueryChange,
                label = { Text("Куда") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (toSuggestions.isNotEmpty()) {
            items(toSuggestions.take(5)) { place ->
                Text(
                    text = place.displayName.split(",").take(2).joinToString(", "),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectToPlace(place) }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                RouteProfile.entries.forEach { p ->
                    FilterChip(
                        selected = profile == p,
                        onClick = { viewModel.setProfile(p) },
                        label = { Text(p.label) },
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = viewModel::buildRoute,
                    enabled = fromPoint != null && toPoint != null && !isLoading,
                    modifier = Modifier.weight(1f),
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(20.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text("Построить маршрут")
                    }
                }
                if (route != null) {
                    TextButton(onClick = viewModel::clearRoute) {
                        Text("Сбросить")
                    }
                }
            }
        }

        error?.let { err ->
            item {
                Text(
                    text = err,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
        }

        route?.let { r ->
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Маршрут",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Расстояние: ${formatDistance(r.distanceMeters)}")
                        Text("Время: ${formatDuration(r.durationSeconds)}")
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { mapViewModel.startNavigation(r) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Navigation,
                                contentDescription = null,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Начать навигацию")
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(r.steps) { step ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                ) {
                    Text(
                        text = step.instruction,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = formatDistance(step.distanceMeters),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                HorizontalDivider()
            }
        }
    }
}

private fun formatDistance(meters: Double): String {
    return if (meters >= 1000) {
        "${(meters / 1000).roundToInt()} км"
    } else {
        "${meters.roundToInt()} м"
    }
}

private fun formatDuration(seconds: Double): String {
    val totalMinutes = (seconds / 60).roundToInt()
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (hours > 0) "${hours} ч ${minutes} мин" else "${minutes} мин"
}
