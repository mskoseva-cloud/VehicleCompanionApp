package com.example.vehiclecompanionapp.presentation.screens.places

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vehiclecompanionapp.domain.model.Place
import com.example.vehiclecompanionapp.domain.usecase.place.GetPlaceUseCase
import com.example.vehiclecompanionapp.domain.usecase.place.ToggleFavouritePlaceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.example.vehiclecompanionapp.util.DataError.Network
import com.example.vehiclecompanionapp.util.DataError.Network.SERVER_ERROR
import com.example.vehiclecompanionapp.util.DataError.Network.SERIALIZATION
import com.example.vehiclecompanionapp.util.DataError.Network.NO_INTERNET
import com.example.vehiclecompanionapp.util.DataError.Network.REQUEST_TIMEOUT
import com.example.vehiclecompanionapp.util.DataError.Network.UNKNOWN
import com.example.vehiclecompanionapp.util.Result.Success
import com.example.vehiclecompanionapp.util.Result.Error
import javax.inject.Inject

@HiltViewModel
class PlacesViewModel @Inject constructor(
    private val getPlaceUseCase: GetPlaceUseCase,
    private val toggleFavoritePlaceUseCase: ToggleFavouritePlaceUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<PlacesUiState>(PlacesUiState.Loading)
    val uiState: StateFlow<PlacesUiState> = _uiState.asStateFlow()

    private val _selectedPlace = MutableStateFlow<Place?>(null)
    val selectedPlace: StateFlow<Place?> = _selectedPlace.asStateFlow()

    private val _viewMode = MutableStateFlow(ViewMode.LIST)
    val viewMode: StateFlow<ViewMode> = _viewMode.asStateFlow()

    init {
        loadPlaces()
    }

    fun loadPlaces() {
        viewModelScope.launch {
            _uiState.value = PlacesUiState.Loading
            when (val result = getPlaceUseCase()) {
                is Success -> {
                    _uiState.value = if (result.data.isEmpty()) {
                        PlacesUiState.Empty
                    } else {
                        PlacesUiState.Success(result.data)
                    }
                }
                is Error -> {
                    _uiState.value = PlacesUiState.Error(result.error.toMessage())
                }
            }
        }
    }

    fun selectPlace(place: Place) {
        _selectedPlace.value = place
    }

    fun clearSelectedPoi() {
        _selectedPlace.value = null
    }

    fun toggleFavorite(place: Place) {
        viewModelScope.launch {
            toggleFavoritePlaceUseCase(place)
            // reload to update favorite status
            loadPlaces()
        }
    }

    fun toggleViewMode() {
        _viewMode.value = if (_viewMode.value == ViewMode.LIST) ViewMode.MAP else ViewMode.LIST
    }

    private fun Network.toMessage(): String = when (this) {
        REQUEST_TIMEOUT -> "Request timed out. Please try again."
        NO_INTERNET -> "No internet connection. Please check your network."
        SERVER_ERROR -> "Server error. Please try again later."
        SERIALIZATION -> "Failed to parse response."
        UNKNOWN -> "An unknown error occurred."
    }
}

sealed class PlacesUiState {
    object Loading : PlacesUiState()
    object Empty : PlacesUiState()
    data class Success(val places: List<Place>) : PlacesUiState()
    data class Error(val message: String) : PlacesUiState()
}

enum class ViewMode {
    LIST, MAP
}
