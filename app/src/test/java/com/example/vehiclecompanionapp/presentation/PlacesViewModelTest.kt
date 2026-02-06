package com.example.vehiclecompanionapp.presentation

import com.example.vehiclecompanionapp.domain.model.Place
import com.example.vehiclecompanionapp.domain.usecase.place.GetPlaceUseCase
import com.example.vehiclecompanionapp.domain.usecase.place.ToggleFavouritePlaceUseCase
import com.example.vehiclecompanionapp.presentation.screens.places.PlacesUiState
import com.example.vehiclecompanionapp.presentation.screens.places.PlacesViewModel
import com.example.vehiclecompanionapp.presentation.screens.places.ViewMode
import com.example.vehiclecompanionapp.util.DataError
import com.example.vehiclecompanionapp.util.Result
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlacesViewModelTest {

    private lateinit var getPlaceUseCase: GetPlaceUseCase
    private lateinit var toggleFavoritePlaceUseCase: ToggleFavouritePlaceUseCase
    private lateinit var viewModel: PlacesViewModel

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        getPlaceUseCase = mockk()
        toggleFavoritePlaceUseCase = mockk(relaxed = true)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is Loading`() = runTest {
        coEvery { getPlaceUseCase(any(), any()) } returns Result.Success(emptyList())

        viewModel = PlacesViewModel(getPlaceUseCase, toggleFavoritePlaceUseCase)

        assertTrue(viewModel.uiState.value is PlacesUiState.Loading)
    }

    @Test
    fun `loadPlaces with success and data updates state to Success`() = runTest {
        val places = listOf(
            Place(id = 1, name = "Restaurant"),
            Place(id = 2, name = "Park")
        )
        coEvery { getPlaceUseCase(any(), any()) } returns Result.Success(places)

        viewModel = PlacesViewModel(getPlaceUseCase, toggleFavoritePlaceUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is PlacesUiState.Success)
        assertEquals(2, (state as PlacesUiState.Success).places.size)
    }

    @Test
    fun `loadPlaces with success but empty list updates state to Empty`() = runTest {
        coEvery { getPlaceUseCase(any(), any()) } returns Result.Success(emptyList())

        viewModel = PlacesViewModel(getPlaceUseCase, toggleFavoritePlaceUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value is PlacesUiState.Empty)
    }

    @Test
    fun `loadPlaces with network error updates state to Error`() = runTest {
        coEvery { getPlaceUseCase(any(), any()) } returns
                Result.Error(DataError.Network.NO_INTERNET)

        viewModel = PlacesViewModel(getPlaceUseCase, toggleFavoritePlaceUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is PlacesUiState.Error)
        assertEquals(
            "No internet connection. Please check your network.",
            (state as PlacesUiState.Error).message
        )
    }

    @Test
    fun `loadPlaces with timeout error shows correct message`() = runTest {
        coEvery { getPlaceUseCase(any(), any()) } returns
                Result.Error(DataError.Network.REQUEST_TIMEOUT)

        viewModel = PlacesViewModel(getPlaceUseCase, toggleFavoritePlaceUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is PlacesUiState.Error)
        assertEquals(
            "Request timed out. Please try again.",
            (state as PlacesUiState.Error).message
        )
    }

    @Test
    fun `selectPlaces updates selectedPoi state`() = runTest {
        val place = Place(id = 1, name = "Test place")
        coEvery { getPlaceUseCase(any(), any()) } returns Result.Success(listOf(place))
        viewModel = PlacesViewModel(getPlaceUseCase, toggleFavoritePlaceUseCase)

        viewModel.selectPlace(place)

        assertEquals(place, viewModel.selectedPlace.first())
    }

    @Test
    fun `clearSelectedPlace sets selectedPoi to null`() = runTest {
        val place = Place(id = 1, name = "Test Place")
        coEvery { getPlaceUseCase(any(), any()) } returns Result.Success(listOf(place))
        viewModel = PlacesViewModel(getPlaceUseCase, toggleFavoritePlaceUseCase)
        viewModel.selectPlace(place)

        viewModel.clearSelectedPoi()

        assertNull(viewModel.selectedPlace.first())
    }

    @Test
    fun `toggleFavorite calls use case and reloads place`() = runTest {
        val place = Place(id = 1, name = "Test POI")
        coEvery { getPlaceUseCase(any(), any()) } returns Result.Success(listOf(place))
        coEvery { toggleFavoritePlaceUseCase(any()) } returns Result.Success(Unit)
        viewModel = PlacesViewModel(getPlaceUseCase, toggleFavoritePlaceUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.toggleFavorite(place)
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify { toggleFavoritePlaceUseCase(place) }
        coVerify(exactly = 2) { getPlaceUseCase(any(), any()) }
    }

    @Test
    fun `toggleViewMode switches between LIST and MAP`() = runTest {
        coEvery { getPlaceUseCase(any(), any()) } returns Result.Success(emptyList())
        viewModel = PlacesViewModel(getPlaceUseCase, toggleFavoritePlaceUseCase)

        assertEquals(ViewMode.LIST, viewModel.viewMode.first())

        viewModel.toggleViewMode()
        assertEquals(ViewMode.MAP, viewModel.viewMode.first())

        viewModel.toggleViewMode()
        assertEquals(ViewMode.LIST, viewModel.viewMode.first())
    }

    @Test
    fun `loadPlaces can be called manually to refresh data`() = runTest {
        val place1 = listOf(Place(id = 1, name = "Place 1"))
        val place2 = listOf(Place(id = 2, name = "Place 2"))
        coEvery { getPlaceUseCase(any(), any()) } returnsMany listOf(
            Result.Success(place1),
            Result.Success(place2)
        )
        viewModel = PlacesViewModel(getPlaceUseCase, toggleFavoritePlaceUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.loadPlaces()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value as PlacesUiState.Success
        assertEquals("POI 2", state.places[0].name)
    }
}
