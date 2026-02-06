package com.example.vehiclecompanionapp.presentation.screens.garage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import com.example.vehiclecompanionapp.domain.model.Vehicle
import com.example.vehiclecompanionapp.presentation.composables.VehicleCard
import com.example.vehiclecompanionapp.presentation.composables.VehicleFormDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GarageScreen(
    viewModel: GarageViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val showDialog by viewModel.showAddEditDialog.collectAsState()
    val editingVehicle by viewModel.editingVehicle.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Garage") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.showAddVehicleDialog() }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Vehicle")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val state = uiState) {
                is GarageUiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is GarageUiState.Empty -> {
                    EmptyGarageState(
                        onAddVehicle = { viewModel.showAddVehicleDialog() },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is GarageUiState.Success -> {
                    VehicleList(
                        vehicles = state.vehicles,
                        onVehicleClick = { viewModel.showEditVehicleDialog(it) },
                        onDeleteVehicle = { viewModel.deleteVehicle(it) }
                    )
                }
            }
        }

        if (showDialog) {
            VehicleFormDialog(
                vehicle = editingVehicle,
                onDismiss = { viewModel.hideDialog() },
                onSave = { viewModel.saveVehicle(it) }
            )
        }
    }
}

@Composable
fun EmptyGarageState(
    onAddVehicle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "No vehicles in your garage",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Add your first vehicle to get started",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onAddVehicle) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add Vehicle")
        }
    }
}

@Composable
fun VehicleList(
    vehicles: List<Vehicle>,
    onVehicleClick: (Vehicle) -> Unit,
    onDeleteVehicle: (Vehicle) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(vehicles, key = { it.id }) { vehicle ->
            VehicleCard(
                vehicle = vehicle,
                onClick = { onVehicleClick(vehicle) },
                onDelete = { onDeleteVehicle(vehicle) }
            )
        }
    }
}
