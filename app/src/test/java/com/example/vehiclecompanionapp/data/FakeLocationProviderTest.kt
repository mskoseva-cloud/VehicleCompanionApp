package com.example.vehiclecompanionapp.data

import com.example.vehiclecompanionapp.data.location.FakeLocationProvider
import com.example.vehiclecompanionapp.domain.model.Location
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import com.example.vehiclecompanionapp.util.Result

class FakeLocationProviderTest {

    private lateinit var locationProvider: FakeLocationProvider

    @Before
    fun setup() {
        locationProvider = FakeLocationProvider()
    }

    @Test
    fun `getCurrentLocation returns default Cincinnati location initially`() = runTest {
        val result = locationProvider.getCurrentLocation()

        assertTrue(result is Result.Success)
        val location = (result as Result.Success).data
        assertEquals(Location.DEFAULT.latitude, location.latitude, 0.0001)
        assertEquals(Location.DEFAULT.longitude, location.longitude, 0.0001)
    }

    @Test
    fun `setLocation updates current location`() = runTest {
        // NYC
        val newLocation = Location(latitude = 40.7128, longitude = -74.0060)

        locationProvider.setLocation(newLocation)
        val result = locationProvider.getCurrentLocation()

        assertTrue(result is Result.Success)
        val location = (result as Result.Success).data
        assertEquals(40.7128, location.latitude, 0.0001)
        assertEquals(-74.0060, location.longitude, 0.0001)
    }

    @Test
    fun `setLocationByCity updates to correct city coordinates`() = runTest {
        locationProvider.setLocationByCity(FakeLocationProvider.KnownCity.NEW_YORK)
        val result = locationProvider.getCurrentLocation()

        assertTrue(result is Result.Success)
        val location = (result as Result.Success).data
        assertEquals(40.7128, location.latitude, 0.0001)
        assertEquals(-74.0060, location.longitude, 0.0001)
    }

    @Test
    fun `hasLocationPermission always returns true`() = runTest {
        val hasPermission = locationProvider.hasLocationPermission()

        assertTrue(hasPermission)
    }

    @Test
    fun `all known cities have valid coordinates`() = runTest {
        FakeLocationProvider.KnownCity.entries.forEach { city ->
            locationProvider.setLocationByCity(city)
            val result = locationProvider.getCurrentLocation()

            assertTrue("City $city should return success", result is Result.Success)
            val location = (result as Result.Success).data
            assertTrue("Latitude should be valid", location.latitude in -90.0..90.0)
            assertTrue("Longitude should be valid", location.longitude in -180.0..180.0)
        }
    }

    @Test
    fun `switching between cities works correctly`() = runTest {
        // Cincinnati
        locationProvider.setLocationByCity(FakeLocationProvider.KnownCity.CINCINNATI)
        var result = locationProvider.getCurrentLocation()
        var location = (result as Result.Success).data
        assertEquals(39.0965, location.latitude, 0.0001)

        // Los Angeles
        locationProvider.setLocationByCity(FakeLocationProvider.KnownCity.LOS_ANGELES)
        result = locationProvider.getCurrentLocation()
        location = (result as Result.Success).data
        assertEquals(34.0522, location.latitude, 0.0001)

        // Miami
        locationProvider.setLocationByCity(FakeLocationProvider.KnownCity.MIAMI)
        result = locationProvider.getCurrentLocation()
        location = (result as Result.Success).data
        assertEquals(25.7617, location.latitude, 0.0001)
    }

    @Test
    fun `location persists between calls`() = runTest {
        val customLocation = Location(latitude = 50.0, longitude = 10.0)
        locationProvider.setLocation(customLocation)

        val result1 = locationProvider.getCurrentLocation()
        val result2 = locationProvider.getCurrentLocation()

        assertEquals(
            (result1 as Result.Success).data,
            (result2 as Result.Success).data
        )
    }
}
