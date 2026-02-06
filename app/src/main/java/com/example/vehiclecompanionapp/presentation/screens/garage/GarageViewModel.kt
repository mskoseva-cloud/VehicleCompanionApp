package com.example.vehiclecompanionapp.presentation.screens.garage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vehiclecompanionapp.domain.model.Vehicle
import com.example.vehiclecompanionapp.domain.usecase.vehicle.DeleteVehicleUseCase
import com.example.vehiclecompanionapp.domain.usecase.vehicle.GetAllVehiclesUseCase
import com.example.vehiclecompanionapp.domain.usecase.vehicle.SaveVehicleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.example.vehiclecompanionapp.util.Result.Success
import com.example.vehiclecompanionapp.util.Result.Error
import javax.inject.Inject

@HiltViewModel
class GarageViewModel @Inject constructor(
    private val getAllVehiclesUseCase: GetAllVehiclesUseCase,
    private val saveVehicleUseCase: SaveVehicleUseCase,
    private val deleteVehicleUseCase: DeleteVehicleUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<GarageUiState>(GarageUiState.Loading)
    val uiState: StateFlow<GarageUiState> = _uiState.asStateFlow()

    private val _showAddEditDialog = MutableStateFlow(false)
    val showAddEditDialog: StateFlow<Boolean> = _showAddEditDialog.asStateFlow()

    private val _editingVehicle = MutableStateFlow<Vehicle?>(null)
    val editingVehicle: StateFlow<Vehicle?> = _editingVehicle.asStateFlow()

    init {
        loadVehicles()
    }

    private fun loadVehicles() {
        viewModelScope.launch {
            getAllVehiclesUseCase().collect { vehicles ->
                _uiState.value = if (vehicles.isEmpty()) {
                    GarageUiState.Empty
                } else {
                    GarageUiState.Success(vehicles)
                }
            }
        }
    }

    fun showAddVehicleDialog() {
        _editingVehicle.value = null
        _showAddEditDialog.value = true
    }

    fun showEditVehicleDialog(vehicle: Vehicle) {
        _editingVehicle.value = vehicle
        _showAddEditDialog.value = true
    }

    fun hideDialog() {
        _showAddEditDialog.value = false
        _editingVehicle.value = null
    }

    fun saveVehicle(vehicle: Vehicle) {
        viewModelScope.launch {
            when (val result = saveVehicleUseCase(vehicle)) {
                is Success -> {
                    hideDialog()
                }
                is Error -> {
                    // Handle error - could show a snackbar or error state
                    // For now, just hide dialog
                    hideDialog()
                }
            }
        }
    }

    fun deleteVehicle(vehicle: Vehicle) {
        viewModelScope.launch {
            when (val result = deleteVehicleUseCase(vehicle)) {
                is Success -> {
                    // Successfully deleted
                }
                is Error -> {
                    // Handle error if needed
                }
            }
        }
    }
}

sealed class GarageUiState {
    object Loading : GarageUiState()
    object Empty : GarageUiState()
    data class Success(val vehicles: List<Vehicle>) : GarageUiState()
}
