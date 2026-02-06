package com.example.vehiclecompanionapp.presentation.screens.favorites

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.vehiclecompanionapp.domain.model.Place
import com.example.vehiclecompanionapp.presentation.composables.PlaceCard
import com.example.vehiclecompanionapp.presentation.composables.PlaceDetailBottomSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    viewModel: FavoritesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedPoi by viewModel.selectedPlace.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Favorites") }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val state = uiState) {
                is FavoritesUiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is FavoritesUiState.Empty -> {
                    EmptyFavoritesState(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is FavoritesUiState.Success -> {
                    FavoritesList(
                        favorites = state.favorites,
                        onPoiClick = { viewModel.selectPlace(it) },
                        onRemoveFavorite = { viewModel.removeFavorite(it) }
                    )
                }
            }
        }

        selectedPoi?.let { place ->
            PlaceDetailBottomSheet(
                place = place,
                onDismiss = { viewModel.clearSelectedPoi() },
                onToggleFavorite = {
                    viewModel.removeFavorite(place)
                    viewModel.clearSelectedPoi()
                }
            )
        }
    }
}

@Composable
fun EmptyFavoritesState(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "No favorites yet",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Start exploring places and add them to your favorites",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun FavoritesList(
    favorites: List<Place>,
    onPoiClick: (Place) -> Unit,
    onRemoveFavorite: (Place) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(favorites, key = { it.id }) { place ->
            PlaceCard(
                place = place,
                onClick = { onPoiClick(place) },
                onToggleFavorite = { onRemoveFavorite(place) }
            )
        }
    }
}
