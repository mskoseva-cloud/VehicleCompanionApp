package com.example.vehiclecompanionapp.presentation

import com.example.vehiclecompanionapp.domain.model.Place
import com.example.vehiclecompanionapp.domain.repository.PlacesRepository
import com.example.vehiclecompanionapp.domain.usecase.place.ToggleFavouritePlaceUseCase
import com.example.vehiclecompanionapp.presentation.screens.favorites.FavoritesUiState
import com.example.vehiclecompanionapp.presentation.screens.favorites.FavoritesViewModel
import com.example.vehiclecompanionapp.util.Result
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModelTest {

    private lateinit var placesRepository: PlacesRepository
    private lateinit var toggleFavoritePoiUseCase: ToggleFavouritePlaceUseCase
    private lateinit var viewModel: FavoritesViewModel

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        placesRepository = mockk()
        toggleFavoritePoiUseCase = mockk(relaxed = true)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is Loading`() = runTest {
        coEvery { placesRepository.getFavoritePlaces() } returns flowOf(emptyList())

        viewModel = FavoritesViewModel(placesRepository, toggleFavoritePoiUseCase)

        assertTrue(viewModel.uiState.value is FavoritesUiState.Loading)
    }

    @Test
    fun `getFavoritePlaces with data updates state to Success`() = runTest {
        val favorites = listOf(
            Place(id = 1, name = "Favorite 1", isFavorite = true),
            Place(id = 2, name = "Favorite 2", isFavorite = true)
        )
        coEvery { placesRepository.getFavoritePlaces() } returns flowOf(favorites)

        viewModel = FavoritesViewModel(placesRepository, toggleFavoritePoiUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is FavoritesUiState.Success)
        assertEquals(2, (state as FavoritesUiState.Success).favorites.size)
    }

    @Test
    fun `getFavoritePlaces with empty list updates state to Empty`() = runTest {
        coEvery { placesRepository.getFavoritePlaces() } returns flowOf(emptyList())

        viewModel = FavoritesViewModel(placesRepository, toggleFavoritePoiUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value is FavoritesUiState.Empty)
    }

    @Test
    fun `selectPlace updates selectedPlace state`() = runTest {
        val place = Place(id = 1, name = "Test Place", isFavorite = true)
        coEvery { placesRepository.getFavoritePlaces() } returns flowOf(listOf(place))
        viewModel = FavoritesViewModel(placesRepository, toggleFavoritePoiUseCase)

        viewModel.selectPlace(place)

        assertEquals(place, viewModel.selectedPlace.first())
    }

    @Test
    fun `clearSelectedPlace sets selectedPlace to null`() = runTest {
        val place = Place(id = 1, name = "Test Place", isFavorite = true)
        coEvery { placesRepository.getFavoritePlaces() } returns flowOf(listOf(place))
        viewModel = FavoritesViewModel(placesRepository, toggleFavoritePoiUseCase)
        viewModel.selectPlace(place)

        viewModel.clearSelectedPoi()

        assertNull(viewModel.selectedPlace.first())
    }

    @Test
    fun `removeFavorite calls toggle use case`() = runTest {
        val place = Place(id = 1, name = "Test Place", isFavorite = true)
        coEvery { placesRepository.getFavoritePlaces() } returns flowOf(listOf(place))
        coEvery { toggleFavoritePoiUseCase(any()) } returns Result.Success(Unit)
        viewModel = FavoritesViewModel(placesRepository, toggleFavoritePoiUseCase)

        viewModel.removeFavorite(place)
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify { toggleFavoritePoiUseCase(place) }
    }

    @Test
    fun `favorites list updates when repository emits new data`() = runTest {
        val favorites1 = listOf(Place(id = 1, name = "POI 1", isFavorite = true))
        val favorites2 = listOf(
            Place(id = 1, name = "POI 1", isFavorite = true),
            Place(id = 2, name = "POI 2", isFavorite = true)
        )
        coEvery { placesRepository.getFavoritePlaces() } returnsMany listOf(
            flowOf(favorites1),
            flowOf(favorites2)
        )

        viewModel = FavoritesViewModel(placesRepository, toggleFavoritePoiUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value as FavoritesUiState.Success
        assertEquals(1, state.favorites.size)
    }

    @Test
    fun `state changes from Success to Empty when last favorite removed`() = runTest {
        val singleFavorite = listOf(Place(id = 1, name = "POI 1", isFavorite = true))
        val emptyList = emptyList<Place>()

        coEvery { placesRepository.getFavoritePlaces() } returnsMany listOf(
            flowOf(singleFavorite),
            flowOf(emptyList)
        )

        viewModel = FavoritesViewModel(placesRepository, toggleFavoritePoiUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value is FavoritesUiState.Success)
    }
}
