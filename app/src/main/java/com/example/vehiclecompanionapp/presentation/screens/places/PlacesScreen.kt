package com.example.vehiclecompanionapp.presentation.screens.places

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Refresh
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.vehiclecompanionapp.domain.model.Place
import com.example.vehiclecompanionapp.presentation.composables.PlaceCard
import com.example.vehiclecompanionapp.presentation.composables.PlaceDetailBottomSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlacesScreen(
    viewModel: PlacesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedPoi by viewModel.selectedPlace.collectAsState()
    val viewMode by viewModel.viewMode.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Places of Interest") },
                actions = {
                    IconButton(onClick = { viewModel.toggleViewMode() }) {
                        Icon(
                            if (viewMode == ViewMode.LIST) Icons.Filled.Map else Icons.Filled.List,
                            contentDescription = "Toggle view mode"
                        )
                    }
                    IconButton(onClick = { viewModel.loadPlaces() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val state = uiState) {
                is PlacesUiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is PlacesUiState.Empty -> {
                    EmptyPlacesState(
                        onRetry = { viewModel.loadPlaces() },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is PlacesUiState.Error -> {
                    ErrorPlacesState(
                        message = state.message,
                        onRetry = { viewModel.loadPlaces() },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is PlacesUiState.Success -> {
                    when (viewMode) {
                        ViewMode.LIST -> {
                            PlacesList(
                                places = state.places,
                                onPlaceClick = { viewModel.selectPlace(it) },
                                onToggleFavorite = { viewModel.toggleFavorite(it) }
                            )
                        }

                        ViewMode.MAP -> {
                            // Map view would go here
                            Text(
                                "Map view - requires Google Maps API key",
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(16.dp)
                            )
                        }
                    }
                }
            }
        }

        selectedPoi?.let { place ->
            PlaceDetailBottomSheet(
                place = place,
                onDismiss = { viewModel.clearSelectedPoi() },
                onToggleFavorite = {
                    viewModel.toggleFavorite(place)
                    viewModel.clearSelectedPoi()
                }
            )
        }
    }
}

@Composable
fun EmptyPlacesState(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "No places found",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}

@Composable
fun ErrorPlacesState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Error loading places",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}

@Composable
fun PlacesList(
    places: List<Place>,
    onPlaceClick: (Place) -> Unit,
    onToggleFavorite: (Place) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(places, key = { it.id }) { place ->
            PlaceCard(
                place = place,
                onClick = { onPlaceClick(place) },
                onToggleFavorite = { onToggleFavorite(place) }
            )
        }
    }
}
