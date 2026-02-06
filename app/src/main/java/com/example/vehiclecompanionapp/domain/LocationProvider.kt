package com.example.vehiclecompanionapp.domain

import com.example.vehiclecompanionapp.domain.model.Location
import com.example.vehiclecompanionapp.util.DataError
import com.example.vehiclecompanionapp.util.Result

/**
* Repository interface for accessing device location.
*
* Abstracts location services to keep domain layer independent
* of Android location APIs.
*/
interface LocationProvider {

    /**
     * Gets the user's current location.
     *
     * @return Result containing current Location or error
     */
    suspend fun getCurrentLocation(): Result<Location, DataError.Local>

    /**
     * Checks if location permission is granted.
     *
     * @return true if location permission is granted
     */
    suspend fun hasLocationPermission(): Boolean
}
