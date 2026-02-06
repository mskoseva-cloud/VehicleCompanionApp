package com.example.vehiclecompanionapp.domain.model

/**
 * Represents a geographic location with latitude and longitude.
 *
 * @property latitude Latitude coordinate (-90 to 90)
 * @property longitude Longitude coordinate (-180 to 180)
 */
data class Location(
    val latitude: Double,
    val longitude: Double
) {
    /**
     * Creates a bounding box around this location.
     *
     * @param radiusKm Radius in kilometers for the search area
     * @return BoundingBox containing southwest and northeast corners
     */
    fun toBoundingBox(radiusKm: Double = 5.0): BoundingBox {
        // Approximate: 1 degree latitude ≈ 111 km
        // 1 degree longitude varies by latitude
        val latDelta = radiusKm / 111.0
        val lngDelta = radiusKm / (111.0 * kotlin.math.cos(Math.toRadians(latitude)))

        return BoundingBox(
            southWest = Location(
                latitude = latitude - latDelta,
                longitude = longitude - lngDelta
            ),
            northEast = Location(
                latitude = latitude + latDelta,
                longitude = longitude + lngDelta
            )
        )
    }

    /**
     * Formats location as "latitude,longitude" string for API calls.
     */
    fun toApiString(): String = "$longitude,$latitude"

    fun isValid(): Boolean =
        latitude in -90.0..90.0 && longitude in -180.0..180.0

    companion object {
        // Default location: Cincinnati
        val DEFAULT = Location(
            latitude = 39.0965,
            longitude = -84.5173
        )

        /**
         * Creates Location from API string format "longitude,latitude".
         */
        fun fromApiString(apiString: String): Location? {
            val parts = apiString.split(",")
            if (parts.size != 2) return null

            val lng = parts[0].toDoubleOrNull() ?: return null
            val lat = parts[1].toDoubleOrNull() ?: return null

            return Location(latitude = lat, longitude = lng)
        }
    }
}

/**
 * Represents a geographic bounding box defined by two corner points.
 *
 * @property southWest Southwest corner (minimum lat/lng)
 * @property northEast Northeast corner (maximum lat/lng)
 */
data class BoundingBox(
    val southWest: Location,
    val northEast: Location
) {
    /**
     * Converts to API format strings.
     * @return Pair of (swCorner, neCorner) strings
     */
    fun toApiStrings(): Pair<String, String> =
        southWest.toApiString() to northEast.toApiString()

    /**
     * Calculates the center point of this bounding box.
     */
    fun center(): Location = Location(
        latitude = (southWest.latitude + northEast.latitude) / 2,
        longitude = (southWest.longitude + northEast.longitude) / 2
    )

    companion object {
        /**
         * Default bounding box: Cincinnati (~10km radius).
         */
        val DEFAULT = Location.DEFAULT.toBoundingBox(radiusKm = 5.0)
    }
}

