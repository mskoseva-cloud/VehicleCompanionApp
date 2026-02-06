package com.example.vehiclecompanionapp.domain.usecase.vehicle

import com.example.vehiclecompanionapp.domain.model.Vehicle
import com.example.vehiclecompanionapp.domain.repository.VehicleRepository
import com.example.vehiclecompanionapp.util.DataError
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import com.example.vehiclecompanionapp.util.Result

class DeleteVehicleUseCaseTest {

    private lateinit var repository: VehicleRepository
    private lateinit var useCase: DeleteVehicleUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = DeleteVehicleUseCase(repository)
    }

    @Test
    fun `invoke with valid vehicle returns success`() = runTest {
        val vehicle = Vehicle(id = 1, name = "Test Car")
        coEvery { repository.deleteVehicle(vehicle) } returns Unit

        val result = useCase(vehicle)

        assertTrue(result is Result.Success)
        coVerify { repository.deleteVehicle(vehicle) }
    }

    @Test
    fun `invoke handles repository exception`() = runTest {
        val vehicle = Vehicle(id = 1, name = "Test Car")
        coEvery { repository.deleteVehicle(vehicle) } throws Exception("Delete failed")

        val result = useCase(vehicle)

        assertTrue(result is Result.Error)
        assertEquals(DataError.Local.DATABASE_ERROR, (result as Result.Error).error)
    }

    @Test
    fun `invoke deletes vehicle with minimal data`() = runTest {
        val vehicle = Vehicle(id = 5, name = "Car")
        coEvery { repository.deleteVehicle(vehicle) } returns Unit

        val result = useCase(vehicle)

        assertTrue(result is Result.Success)
    }

    @Test
    fun `invoke deletes vehicle with complete data`() = runTest {
        val vehicle = Vehicle(
            id = 1,
            name = "Complete Car",
            make = "Toyota",
            model = "Camry",
            year = 2020,
            vin = "VIN123",
            fuelType = "Gasoline"
        )
        coEvery { repository.deleteVehicle(vehicle) } returns Unit

        val result = useCase(vehicle)

        assertTrue(result is Result.Success)
    }
}

