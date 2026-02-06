package com.example.vehiclecompanionapp.domain.usecase.vehicle

import com.example.vehiclecompanionapp.domain.model.Vehicle
import com.example.vehiclecompanionapp.domain.repository.VehicleRepository
import com.example.vehiclecompanionapp.util.DataError
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import com.example.vehiclecompanionapp.util.Result

class SaveVehicleUseCaseTest {
    private lateinit var repository: VehicleRepository
    private lateinit var useCase: SaveVehicleUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = SaveVehicleUseCase(repository)
    }

    @Test
    fun `invoke with valid new vehicle returns success`() = runTest {
        val vehicle = Vehicle(
            id = 0,
            name = "Test Car",
            make = "Toyota",
            model = "Camry",
            year = 2023
        )
        coEvery { repository.insertVehicle(vehicle) } returns 1L

        val result = useCase(vehicle)

        assertTrue(result is Result.Success)
        assertEquals(1L, (result as Result.Success).data)
        coVerify { repository.insertVehicle(vehicle) }
    }

    @Test
    fun `invoke with valid existing vehicle returns success`() = runTest {
        val vehicle = Vehicle(
            id = 1,
            name = "Test Car",
            make = "Toyota"
        )
        coEvery { repository.updateVehicle(vehicle) } returns Unit

        val result = useCase(vehicle)

        assertTrue(result is Result.Success)
        assertEquals(1L, (result as Result.Success).data)
        coVerify { repository.updateVehicle(vehicle) }
    }

    @Test
    fun `invoke with minimal valid data succeeds`() = runTest {
        val vehicle = Vehicle(name = "My Car")
        coEvery { repository.insertVehicle(vehicle) } returns 1L

        val result = useCase(vehicle)

        assertTrue(result is Result.Success)
    }

    @Test
    fun `invoke handles repository exception`() = runTest {
        val vehicle = Vehicle(name = "Test Car")
        coEvery { repository.insertVehicle(vehicle) } throws Exception("Database error")

        val result = useCase(vehicle)

        assertTrue(result is Result.Error)
        assertEquals(DataError.Local.DATABASE_ERROR, (result as Result.Error).error)
    }

    @Test
    fun `invoke with minimal valid vehicle returns success`() = runTest {
        val vehicle = Vehicle(id = 0, name = "My Car")
        coEvery { repository.insertVehicle(vehicle) } returns 1L

        val result = useCase(vehicle)

        assertTrue(result is Result.Success)
    }

    @Test
    fun `invoke with blank name returns error`() = runTest {
        val vehicle = Vehicle(
            id = 0,
            name = "",
            make = "Toyota"
        )

        val result = useCase(vehicle)

        assertTrue(result is Result.Error)
        assertEquals(DataError.Local.DATABASE_ERROR, (result as Result.Error).error)
        coVerify(exactly = 0) { repository.insertVehicle(any()) }
    }

    @Test
    fun `invoke with whitespace name returns error`() = runTest {
        val vehicle = Vehicle(name = "   ")

        val result = useCase(vehicle)

        assertTrue(result is Result.Error)
    }

    @Test
    fun `invoke with year too low returns error`() = runTest {
        val vehicle = Vehicle(
            name = "Test Car",
            year = 1899
        )

        val result = useCase(vehicle)

        assertTrue(result is Result.Error)
        assertEquals(DataError.Local.DATABASE_ERROR, (result as Result.Error).error)
    }

    @Test
    fun `invoke with year too high returns error`() = runTest {
        val vehicle = Vehicle(
            name = "Test Car",
            year = 2101
        )

        val result = useCase(vehicle)

        assertTrue(result is Result.Error)
    }

    @Test
    fun `invoke with year at lower boundary returns success`() = runTest {
        val vehicle = Vehicle(
            name = "Old Car",
            year = 1900
        )
        coEvery { repository.insertVehicle(vehicle) } returns 1L

        val result = useCase(vehicle)

        assertTrue(result is Result.Success)
    }

    @Test
    fun `invoke with year at upper boundary returns success`() = runTest {
        val vehicle = Vehicle(
            name = "Future Car",
            year = 2100
        )
        coEvery { repository.insertVehicle(vehicle) } returns 1L

        val result = useCase(vehicle)

        assertTrue(result is Result.Success)
    }

    @Test
    fun `invoke with all fields filled returns success`() = runTest {
        val vehicle = Vehicle(
            id = 0,
            name = "Complete Car",
            make = "Toyota",
            model = "Camry",
            year = 2020,
            vin = "VIN123",
            fuelType = "Gasoline",
            imageUri = "image.jpg"
        )
        coEvery { repository.insertVehicle(vehicle) } returns 1L

        val result = useCase(vehicle)

        assertTrue(result is Result.Success)
    }
}
