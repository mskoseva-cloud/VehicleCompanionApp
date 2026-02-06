package com.example.vehiclecompanionapp.data

import com.example.vehiclecompanionapp.data.local.dao.VehicleDao
import com.example.vehiclecompanionapp.data.local.entity.VehicleEntity
import com.example.vehiclecompanionapp.data.repository.VehicleRepositoryImpl
import com.example.vehiclecompanionapp.domain.model.Vehicle
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class VehicleRepositoryImplTest {
    private lateinit var vehicleDao: VehicleDao
    private lateinit var repository: VehicleRepositoryImpl

    @Before
    fun setup() {
        vehicleDao = mockk()
        repository = VehicleRepositoryImpl(vehicleDao)
    }

    @Test
    fun `getAllVehicles returns mapped domain models`() = runTest {
        val entities = listOf(
            VehicleEntity(
                id = 1,
                name = "Car 1",
                make = "Toyota",
                model = "Camry",
                year = 2020,
                vin = "123",
                fuelType = "Gasoline"
            ),
            VehicleEntity(
                id = 2,
                name = "Car 2",
                make = "Honda",
                model = "Civic",
                year = 2019,
                vin = null,
                fuelType = "Gasoline"
            )
        )
        coEvery { vehicleDao.getAllVehicles() } returns flowOf(entities)

        val result = repository.getAllVehicles().first()

        assertEquals(2, result.size)
        assertEquals("Car 1", result[0].name)
        assertEquals("Toyota", result[0].make)

        assertEquals("Car 2", result[1].name)
    }

    @Test
    fun `getAllVehicles returns empty list when no vehicles`() = runTest {
        coEvery { vehicleDao.getAllVehicles() } returns flowOf(emptyList())

        val result = repository.getAllVehicles().first()

        assertTrue(result.isEmpty())
    }

    @Test
    fun `getVehicleById returns mapped domain model when found`() = runTest {
        val entity = VehicleEntity(
            id = 1,
            name = "Test Car",
            make = "Ford",
            model = "Focus",
            year = 2021,
            vin = "VIN123",
            fuelType = "Diesel"
        )
        coEvery { vehicleDao.getVehicleById(1) } returns entity

        val result = repository.getVehicleById(1)

        assertNotNull(result)
        assertEquals("Test Car", result?.name)
        assertEquals("Ford", result?.make)
    }

    @Test
    fun `getVehicleById returns null when not found`() = runTest {
        coEvery { vehicleDao.getVehicleById(999) } returns null

        val result = repository.getVehicleById(999)

        assertNull(result)
    }

    @Test
    fun `insertVehicle calls dao and returns id`() = runTest {
        val vehicle = Vehicle(
            name = "New Car",
            make = "Tesla",
            model = "Model 3",
            year = 2022,
            fuelType = "Electric"
        )
        coEvery { vehicleDao.insertVehicle(any()) } returns 5

        val id = repository.insertVehicle(vehicle)

        assertEquals(5, id)
        coVerify {
            vehicleDao.insertVehicle(match {
                it.name == "New Car" &&
                        it.make == "Tesla"
            })
        }
    }

    @Test
    fun `insertVehicle with minimal data works`() = runTest {
        val vehicle = Vehicle(name = "Minimal Car")
        coEvery { vehicleDao.insertVehicle(any()) } returns 10

        val id = repository.insertVehicle(vehicle)

        assertEquals(10, id)
        coVerify {
            vehicleDao.insertVehicle(match {
                it.name == "Minimal Car" &&
                        it.make == null &&
                        it.model == null &&
                        it.year == null
            })
        }
    }

    @Test
    fun `updateVehicle calls dao with mapped entity`() = runTest {
        val vehicle = Vehicle(
            id = 3,
            name = "Updated Car",
            make = "BMW",
            model = "3 Series",
            year = 2023,
            fuelType = "Gasoline"
        )
        coEvery { vehicleDao.updateVehicle(any()) } returns Unit

        repository.updateVehicle(vehicle)

        coVerify {
            vehicleDao.updateVehicle(match {
                it.id == 3L && it.name == "Updated Car"
            })
        }
    }

    @Test
    fun `deleteVehicle calls dao with vehicle id`() = runTest {
        val vehicle = Vehicle(
            id = 7,
            name = "To Delete"
        )
        coEvery { vehicleDao.deleteVehicleById(7) } returns Unit

        repository.deleteVehicle(vehicle)

        coVerify { vehicleDao.deleteVehicleById(7) }
    }

    @Test
    fun `entity to domain mapping handles null fields correctly`() = runTest {
        val entity = VehicleEntity(
            id = 1,
            name = "Partial Car",
            make = "Honda",
            model = null,
            year = null,
            vin = null,
            fuelType = null,
            imageUri = null
        )
        coEvery { vehicleDao.getAllVehicles() } returns flowOf(listOf(entity))

        val result = repository.getAllVehicles().first()

        val vehicle = result[0]
        assertEquals("Partial Car", vehicle.name)
        assertEquals("Honda", vehicle.make)
        assertNull(vehicle.model)
        assertNull(vehicle.year)
    }

    @Test
    fun `domain to entity mapping preserves all fields`() = runTest {
        val vehicle = Vehicle(
            id = 5,
            name = "Complete Car",
            make = "Audi",
            model = "A4",
            year = 2021,
            vin = "AUDI123",
            fuelType = "Diesel",
            imageUri = "content://image.jpg"
        )
        coEvery { vehicleDao.insertVehicle(any()) } returns 5

        repository.insertVehicle(vehicle)

        coVerify {
            vehicleDao.insertVehicle(match {
                it.id == 5L &&
                        it.name == "Complete Car" &&
                        it.make == "Audi" &&
                        it.model == "A4" &&
                        it.year == 2021 &&
                        it.vin == "AUDI123" &&
                        it.fuelType == "Diesel" &&
                        it.imageUri == "content://image.jpg"
            })
        }
    }
}

