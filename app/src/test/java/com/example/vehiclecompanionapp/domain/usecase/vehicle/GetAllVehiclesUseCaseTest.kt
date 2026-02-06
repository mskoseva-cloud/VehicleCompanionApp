package com.example.vehiclecompanionapp.domain.usecase.vehicle

import com.example.vehiclecompanionapp.domain.model.Vehicle
import com.example.vehiclecompanionapp.domain.repository.VehicleRepository
import io.mockk.every
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import io.mockk.mockk

class GetAllVehiclesUseCaseTest {

    private lateinit var repository: VehicleRepository
    private lateinit var useCase: GetAllVehiclesUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = GetAllVehiclesUseCase(repository)
    }

    @Test
    fun `invoke returns vehicles from repository`() = runTest {
        val vehicles = listOf(
            Vehicle(id = 1, name = "Car 1"),
            Vehicle(id = 2, name = "Car 2")
        )
        every { repository.getAllVehicles() } returns flowOf(vehicles)

        val result = useCase().toList()

        assertEquals(1, result.size)
        assertEquals(vehicles, result[0])
    }

    @Test
    fun `invoke returns empty list when no vehicles`() = runTest {
        every { repository.getAllVehicles() } returns flowOf(emptyList())

        val result = useCase().toList()

        assertEquals(1, result.size)
        assertTrue(result[0].isEmpty())
    }

    @Test
    fun `invoke returns vehicles with nullable fields`() = runTest {
        val vehicles = listOf(
            Vehicle(id = 1, name = "Minimal Car"),
            Vehicle(
                id = 2,
                name = "Complete Car",
                make = "Toyota",
                model = "Camry",
                year = 2020
            )
        )
        every { repository.getAllVehicles() } returns flowOf(vehicles)

        val result = useCase().first()

        assertEquals(2, result.size)
        assertNull(result[0].make)
        assertNotNull(result[1].make)
    }
}
