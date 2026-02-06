package com.example.vehiclecompanionapp.domain.usecase.place

import com.example.vehiclecompanionapp.domain.model.Place
import com.example.vehiclecompanionapp.domain.repository.PlacesRepository
import com.example.vehiclecompanionapp.util.DataError
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import com.example.vehiclecompanionapp.util.Result

class ToggleFavouritePlaceUseCaseTest {
    private lateinit var repository: PlacesRepository
    private lateinit var useCase: ToggleFavouritePlaceUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = ToggleFavouritePlaceUseCase(repository)
    }

    @Test
    fun `invoke with valid place returns success`() = runTest {
        val place = Place(id = 1, name = "Test Place")
        coEvery { repository.toggleFavorite(place) } returns Unit

        val result = useCase(place)

        assertTrue(result is Result.Success)
        coVerify { repository.toggleFavorite(place) }
    }

    @Test
    fun `invoke handles repository exception`() = runTest {
        val place = Place(id = 1, name = "Test POI")
        coEvery { repository.toggleFavorite(place) } throws Exception("Toggle failed")

        val result = useCase(place)

        assertTrue(result is Result.Error)
        assertEquals(DataError.Local.DATABASE_ERROR, (result as Result.Error).error)
    }

    @Test
    fun `invoke toggles favorite on place with complete data`() = runTest {
        val place = Place(
            id = 1,
            name = "Restaurant",
            url = "https://example.com",
            category = "Food",
            rating = 5,
            longitude = -84.5,
            latitude = 39.1
        )
        coEvery { repository.toggleFavorite(place) } returns Unit

        val result = useCase(place)

        assertTrue(result is Result.Success)
    }

    @Test
    fun `invoke toggles favorite on place with minimal data`() = runTest {
        val place = Place(id = 1, name = "Place 2")
        coEvery { repository.toggleFavorite(place) } returns Unit

        val result = useCase(place)

        assertTrue(result is Result.Success)
    }

    @Test
    fun `invoke toggles favorite regardless of current favorite status`() = runTest {
        val favoritePlace = Place(id = 1, name = "Favorite", isFavorite = true)
        val nonFavoritePlace = Place(id = 2, name = "Not Favorite", isFavorite = false)

        coEvery { repository.toggleFavorite(any()) } returns Unit

        val result1 = useCase(favoritePlace)
        val result2 = useCase(nonFavoritePlace)

        assertTrue(result1 is Result.Success)
        assertTrue(result2 is Result.Success)
        coVerify { repository.toggleFavorite(favoritePlace) }
        coVerify { repository.toggleFavorite(nonFavoritePlace) }
    }
}

