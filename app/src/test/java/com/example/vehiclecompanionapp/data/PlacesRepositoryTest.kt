package com.example.vehiclecompanionapp.data

import com.example.vehiclecompanionapp.data.local.dao.FavoritePlaceDao
import com.example.vehiclecompanionapp.data.local.entity.FavoritePlaceEntity
import com.example.vehiclecompanionapp.data.remote.api.RoadTrippersApi
import com.example.vehiclecompanionapp.data.remote.model.PoiDto
import com.example.vehiclecompanionapp.data.remote.model.PoiResponse
import com.example.vehiclecompanionapp.data.repository.PlacesRepositoryImpl
import com.example.vehiclecompanionapp.domain.LocationProvider
import com.example.vehiclecompanionapp.domain.repository.PlacesRepository
import com.example.vehiclecompanionapp.util.DataError
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import com.example.vehiclecompanionapp.util.Result
import org.junit.Before
import org.junit.Test
import java.io.IOException

class PlacesRepositoryTest {
    private lateinit var mockApi: RoadTrippersApi
    private lateinit var mockFavoritePoiDao: FavoritePlaceDao
    private lateinit var repository: PlacesRepository
    private lateinit var locationProvider: LocationProvider

    @Before
    fun setup() {
        mockApi = mockk()
        mockFavoritePoiDao = mockk()
        locationProvider = mockk()
        repository = PlacesRepositoryImpl(mockApi, mockFavoritePoiDao, locationProvider)
    }

    @Test
    fun `getPlaces returns success with valid data`() = runTest {
        val mockPlaces = listOf(
            PoiDto(
                id = 1,
                name = "Test POI",
                url = "https://example.com",
                primaryCategoryDisplayName = "Restaurant",
                loc = listOf(-84.5, 39.1)
            )
        )
        val mockResponse = PoiResponse(pois = mockPlaces)

        coEvery { mockApi.getPlaces(any(), any(), any()) } returns mockResponse
        coEvery { mockFavoritePoiDao.getAllFavorites() } returns flowOf(emptyList())

        val result = repository.getPlaces()

        assertTrue(result is Result.Success)
        val data = (result as Result.Success).data
        assertEquals(1, data.size)
        assertEquals("Test POI", data[0].name)
        assertEquals("Restaurant", data[0].category)
        assertEquals(4, data[0].rating)
    }

    @Test
    fun `getPlaces returns empty list when API returns no data`() = runTest {
        val mockResponse = PoiResponse(pois = emptyList())

        coEvery { mockApi.getPlaces(any(), any(), any()) } returns mockResponse
        coEvery { mockFavoritePoiDao.getAllFavorites() } returns flowOf(emptyList())

        val result = repository.getPlaces()

        assertTrue(result is Result.Success)
        val data = (result as Result.Success).data
        assertTrue(data.isEmpty())
    }

    @Test
    fun `getPlaces returns network error when API throws IOException`() = runTest {
        coEvery { mockApi.getPlaces(any(), any(), any()) } throws IOException("No internet")

        val result = repository.getPlaces()

        assertTrue(result is Result.Error)
        assertEquals(DataError.Network.NO_INTERNET, (result as Result.Error).error)
    }

    @Test
    fun `getPlaces returns timeout error when timeout occurs`() = runTest {
        coEvery { mockApi.getPlaces(any(), any(), any()) } throws Exception("Request timeout")

        val result = repository.getPlaces()

        assertTrue(result is Result.Error)
        assertEquals(DataError.Network.REQUEST_TIMEOUT, (result as Result.Error).error)
    }

    @Test
    fun `getPlaces returns server error when 500 error occurs`() = runTest {
        coEvery { mockApi.getPlaces(any(), any(), any()) } throws Exception("HTTP 500 error")

        val result = repository.getPlaces()

        assertTrue(result is Result.Error)
        assertEquals(DataError.Network.SERVER_ERROR, (result as Result.Error).error)
    }

    @Test
    fun `getPlaces returns unknown error for other exceptions`() = runTest {
        coEvery { mockApi.getPlaces(any(), any(), any()) } throws Exception("Unknown error")

        val result = repository.getPlaces()

        assertTrue(result is Result.Error)
        assertEquals(DataError.Network.UNKNOWN, (result as Result.Error).error)
    }

    @Test
    fun `getPlaces marks favorites correctly`() = runTest {
        val mockPlaces = listOf(
            PoiDto(
                id = 1,
                name = "Favorite Place",
                url = "https://example.com/1",
                primaryCategoryDisplayName = "Restaurant",
                rating = 5.00,
                loc = listOf(-84.5, 39.1)
            ),
            PoiDto(
                id = 2,
                name = "Regular Place",
                url = "https://example.com/2",
                primaryCategoryDisplayName = "Cafe",
                loc = listOf(-84.6, 39.2)
            )
        )
        val mockResponse = PoiResponse(pois = mockPlaces)

        val mockFavoritePoi = mockk<FavoritePlaceEntity>()
        coEvery { mockFavoritePoi.id } returns 1
        coEvery { mockApi.getPlaces(any(), any(), any()) } returns mockResponse
        coEvery { mockFavoritePoiDao.getAllFavorites() } returns flowOf(listOf(mockFavoritePoi))

        val result = repository.getPlaces()

        assertTrue(result is Result.Success)
        val data = (result as Result.Success).data
        assertEquals(2, data.size)
        assertTrue(data.find { it.id == 1 }?.isFavorite ?: false)
        assertFalse(data.find { it.id == 2 }?.isFavorite ?: true)
    }

    @Test
    fun `getPlaces handles missing location data gracefully`() = runTest {
        val mockPlaces = listOf(
            PoiDto(
                id = 1,
                name = "POI with missing location",
                url = "https://example.com",
                primaryCategoryDisplayName = "Park",
                loc = emptyList() // Empty location array
            )
        )
        val mockResponse = PoiResponse(pois = mockPlaces)

        coEvery { mockApi.getPlaces(any(), any(), any()) } returns mockResponse
        coEvery { mockFavoritePoiDao.getAllFavorites() } returns flowOf(emptyList())

        val result = repository.getPlaces()

        assertTrue(result is Result.Success)
        val data = (result as Result.Success).data
        assertEquals(1, data.size)
    }
}
