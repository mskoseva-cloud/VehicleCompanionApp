package com.example.vehiclecompanionapp.domain.usecase.place

import com.example.vehiclecompanionapp.domain.model.Location
import com.example.vehiclecompanionapp.domain.model.Place
import com.example.vehiclecompanionapp.domain.repository.PlacesRepository
import com.example.vehiclecompanionapp.util.DataError
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import com.example.vehiclecompanionapp.util.Result
import io.mockk.coVerify
import org.junit.Assert.*

class GetPlacesUseCaseTest {
    private lateinit var repository: PlacesRepository
    private lateinit var useCase: GetPlaceUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = GetPlaceUseCase(repository)
    }

    @Test
    fun `invoke returns success with places from repository`() = runTest {
        val places = listOf(
            Place(
                id = 1,
                name = "Test POI",
                url = "https://example.com",
                category = "Restaurant",
                rating = 4,
                longitude = -84.5,
                latitude = 39.1,
                isFavorite = false
            )
        )
        coEvery { repository.getPlaces(null, 5.0) } returns Result.Success(places)

        val result = useCase()

        assertTrue(result is Result.Success)
        assertEquals(places, (result as Result.Success).data)
    }

    @Test
    fun `invoke with custom location passes location to repository`() = runTest {
        val location = Location(latitude = 40.7128, longitude = -74.0060)
        val places = listOf(Place(id = 1, name = "NYC POI"))
        coEvery { repository.getPlaces(location, 5.0) } returns Result.Success(places)

        val result = useCase(location = location)

        assertTrue(result is Result.Success)
        coVerify { repository.getPlaces(location, 5.0) }
    }

    @Test
    fun `invoke with custom radius passes radius to repository`() = runTest {
        val places = listOf(Place(id = 1, name = "POI"))
        coEvery { repository.getPlaces(null, 10.0) } returns Result.Success(places)

        val result = useCase(radiusKm = 10.0)

        assertTrue(result is Result.Success)
        coVerify { repository.getPlaces(null, 10.0) }
    }

    @Test
    fun `invoke with custom location and radius passes both parameters`() = runTest {
        val location = Location(latitude = 34.0522, longitude = -118.2437)
        val places = listOf(Place(id = 1, name = "LA POI"))
        coEvery { repository.getPlaces(location, 15.0) } returns Result.Success(places)

        val result = useCase(location = location, radiusKm = 15.0)

        assertTrue(result is Result.Success)
        coVerify { repository.getPlaces(location, 15.0) }
    }

    @Test
    fun `invoke returns error when repository fails`() = runTest {
        coEvery { repository.getPlaces(null, 5.0) } returns Result.Error(DataError.Network.NO_INTERNET)

        val result = useCase()

        assertTrue(result is Result.Error)
        assertEquals(DataError.Network.NO_INTERNET, (result as Result.Error).error)
    }

    @Test
    fun `invoke returns empty list successfully`() = runTest {
        coEvery { repository.getPlaces(null, 5.0) } returns Result.Success(emptyList())

        val result = useCase()

        assertTrue(result is Result.Success)
        assertTrue((result as Result.Success).data.isEmpty())
    }

    @Test
    fun `invoke returns places with nullable fields`() = runTest {
        val places = listOf(
            Place(id = 1, name = "Minimal POI"),
            Place(
                id = 2,
                name = "Complete POI",
                url = "https://example.com",
                category = "Restaurant",
                rating = 5,
                longitude = -84.5,
                latitude = 39.1
            )
        )
        coEvery { repository.getPlaces(null, 5.0) } returns Result.Success(places)

        val result = useCase()

        assertTrue(result is Result.Success)
        val data = (result as Result.Success).data
        assertEquals(2, data.size)
        assertNull(data[0].url)
        assertNotNull(data[1].url)
    }

    @Test
    fun `invoke handles all network errors`() = runTest {
        val errors = listOf(
            DataError.Network.REQUEST_TIMEOUT,
            DataError.Network.NO_INTERNET,
            DataError.Network.SERVER_ERROR,
            DataError.Network.SERIALIZATION,
            DataError.Network.UNKNOWN
        )

        errors.forEach { error ->
            coEvery { repository.getPlaces(any(), any()) } returns Result.Error(error)

            val result = useCase()

            assertTrue(result is Result.Error)
            assertEquals(error, (result as Result.Error).error)
        }
    }
}
