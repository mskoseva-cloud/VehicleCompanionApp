package com.example.vehiclecompanionapp.presentation


import com.example.vehiclecompanionapp.domain.model.Vehicle
import com.example.vehiclecompanionapp.domain.usecase.vehicle.DeleteVehicleUseCase
import com.example.vehiclecompanionapp.domain.usecase.vehicle.GetAllVehiclesUseCase
import com.example.vehiclecompanionapp.domain.usecase.vehicle.SaveVehicleUseCase
import com.example.vehiclecompanionapp.presentation.screens.garage.GarageUiState
import com.example.vehiclecompanionapp.presentation.screens.garage.GarageViewModel
import com.example.vehiclecompanionapp.util.DataError
import com.example.vehiclecompanionapp.util.Result
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GarageViewModelTest {

    private lateinit var getAllVehiclesUseCase: GetAllVehiclesUseCase
    private lateinit var saveVehicleUseCase: SaveVehicleUseCase
    private lateinit var deleteVehicleUseCase: DeleteVehicleUseCase
    private lateinit var viewModel: GarageViewModel

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        getAllVehiclesUseCase = mockk()
        saveVehicleUseCase = mockk()
        deleteVehicleUseCase = mockk()
    }

    @Test
    fun `initial state is Loading then Success when vehicles exist`() = runTest {
        val vehicles = listOf(
            Vehicle(id = 1, name = "Car 1"),
            Vehicle(id = 2, name = "Car 2")
        )
        every { getAllVehiclesUseCase() } returns flowOf(vehicles)

        viewModel = GarageViewModel(getAllVehiclesUseCase, saveVehicleUseCase, deleteVehicleUseCase)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is GarageUiState.Success)
        assertEquals(2, (state as GarageUiState.Success).vehicles.size)
    }

    @Test
    fun `initial state is empty when no vehicles`() = runTest {
        every { getAllVehiclesUseCase() } returns flowOf(emptyList())

        viewModel = GarageViewModel(getAllVehiclesUseCase, saveVehicleUseCase, deleteVehicleUseCase)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is GarageUiState.Empty)
    }

    @Test
    fun `showAddVehicleDialog sets dialog state to true`() = runTest {
        every { getAllVehiclesUseCase() } returns flowOf(emptyList())
        viewModel = GarageViewModel(getAllVehiclesUseCase, saveVehicleUseCase, deleteVehicleUseCase)
        advanceUntilIdle()

        viewModel.showAddVehicleDialog()

        assertTrue(viewModel.showAddEditDialog.value)
        assertNull(viewModel.editingVehicle.value)
    }

    @Test
    fun `showEditVehicleDialog sets editing vehicle and dialog state`() = runTest {
        every { getAllVehiclesUseCase() } returns flowOf(emptyList())
        viewModel = GarageViewModel(getAllVehiclesUseCase, saveVehicleUseCase, deleteVehicleUseCase)
        val vehicle = Vehicle(id = 1, name = "Edit Me")
        advanceUntilIdle()

        viewModel.showEditVehicleDialog(vehicle)

        assertTrue(viewModel.showAddEditDialog.value)
        assertEquals(vehicle, viewModel.editingVehicle.value)
    }

    @Test
    fun `hideDialog resets dialog state`() = runTest {
        every { getAllVehiclesUseCase() } returns flowOf(emptyList())
        viewModel = GarageViewModel(getAllVehiclesUseCase, saveVehicleUseCase, deleteVehicleUseCase)
        advanceUntilIdle()
        viewModel.showAddVehicleDialog()

        viewModel.hideDialog()

        assertFalse(viewModel.showAddEditDialog.value)
        assertNull(viewModel.editingVehicle.value)
    }

    @Test
    fun `saveVehicle with success hides dialog`() = runTest {
        every { getAllVehiclesUseCase() } returns flowOf(emptyList())
        viewModel = GarageViewModel(getAllVehiclesUseCase, saveVehicleUseCase, deleteVehicleUseCase)
        val vehicle = Vehicle(name = "New Car")
        coEvery { saveVehicleUseCase(vehicle) } returns Result.Success(1L)
        advanceUntilIdle()
        viewModel.showAddVehicleDialog()

        viewModel.saveVehicle(vehicle)
        advanceUntilIdle()

        assertFalse(viewModel.showAddEditDialog.value)
        coVerify { saveVehicleUseCase(vehicle) }
    }

    @Test
    fun `saveVehicle with error still hides dialog`() = runTest {
        every { getAllVehiclesUseCase() } returns flowOf(emptyList())
        viewModel = GarageViewModel(getAllVehiclesUseCase, saveVehicleUseCase, deleteVehicleUseCase)
        val vehicle = Vehicle(name = "New Car")
        coEvery { saveVehicleUseCase(vehicle) } returns Result.Error(DataError.Local.DATABASE_ERROR)
        advanceUntilIdle()
        viewModel.showAddVehicleDialog()

        viewModel.saveVehicle(vehicle)
        advanceUntilIdle()

        assertFalse(viewModel.showAddEditDialog.value)
    }

    @Test
    fun `deleteVehicle calls use case`() = runTest {
        every { getAllVehiclesUseCase() } returns flowOf(emptyList())
        viewModel = GarageViewModel(getAllVehiclesUseCase, saveVehicleUseCase, deleteVehicleUseCase)
        val vehicle = Vehicle(id = 1, name = "Delete Me")
        coEvery { deleteVehicleUseCase(vehicle) } returns Result.Success(Unit)
        advanceUntilIdle()

        viewModel.deleteVehicle(vehicle)
        advanceUntilIdle()

        coVerify { deleteVehicleUseCase(vehicle) }
    }

    @Test
    fun `uiState updates when vehicles change`() = runTest {
        val initialVehicles = listOf(Vehicle(id = 1, name = "Car 1"))
        val updatedVehicles = listOf(
            Vehicle(id = 1, name = "Car 1"),
            Vehicle(id = 2, name = "Car 2")
        )
        every { getAllVehiclesUseCase() } returns flowOf(initialVehicles)
        viewModel = GarageViewModel(getAllVehiclesUseCase, saveVehicleUseCase, deleteVehicleUseCase)
        advanceUntilIdle()

        every { getAllVehiclesUseCase() } returns flowOf(updatedVehicles)

        val state = viewModel.uiState.value as GarageUiState.Success
        assertEquals(1, state.vehicles.size)
    }
}
