package com.example.vehiclecompanionapp.data.location

import com.example.vehiclecompanionapp.domain.LocationProvider
import com.example.vehiclecompanionapp.domain.model.Location
import com.example.vehiclecompanionapp.util.DataError
import com.example.vehiclecompanionapp.util.Result
import javax.inject.Inject

/**
 * Fake location provider for testing and demo purposes.
 *
 * This implementation simulates location access without requiring
 * actual GPS hardware or permissions. Useful for development and testing.
 *
 * In production, replace with AndroidLocationProvider that uses
 * FusedLocationProviderClient.
 */
class FakeLocationProvider @Inject constructor() : LocationProvider {

    private var currentLocation: Location = Location.DEFAULT

    /**
     * Returns a simulated current location.
     * Defaults to Cincinnati
     */
    override suspend fun getCurrentLocation(): Result<Location, DataError.Local> {
        return Result.Success(currentLocation)
    }

    /**
     * Simulates having location permission.
     */
    override suspend fun hasLocationPermission(): Boolean = true

    /**
     * Sets the simulated location (for testing).
     */
    fun setLocation(location: Location) {
        currentLocation = location
    }

    /**
     * Sets the simulated location by city (for testing).
     */
    fun setLocationByCity(city: KnownCity) {
        currentLocation = city.location
    }

    /**
     * Predefined locations for common cities.
     */
    enum class KnownCity(val location: Location) {
        CINCINNATI(Location(39.0965, -84.5173)),
        NEW_YORK(Location(40.7128, -74.0060)),
        LOS_ANGELES(Location(34.0522, -118.2437)),
        CHICAGO(Location(41.8781, -87.6298)),
        MIAMI(Location(25.7617, -80.1918)),
        SAN_FRANCISCO(Location(37.7749, -122.4194)),
        SEATTLE(Location(47.6062, -122.3321)),
        DENVER(Location(39.7392, -104.9903)),
        AUSTIN(Location(30.2672, -97.7431)),
        NASHVILLE(Location(36.1627, -86.7816))
    }
}

