package com.example.vehiclecompanionapp.data.remote.api

import com.example.vehiclecompanionapp.data.remote.model.PoiResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface RoadTrippersApi {
    /**
     * Discovers POIs within a geographic bounding box.
     *
     * @param swCorner Southwest corner of bounding box (longitude,latitude)
     * @param neCorner Northeast corner of bounding box (longitude,latitude)
     * @param pageSize Number of results to return
     * @return Response containing list of POIs
     */
    @GET("api/v2/pois/discover")
    suspend fun getPlaces(
        @Query("sw_corner") swCorner: String,
        @Query("ne_corner") neCorner: String,
        @Query("page_size") pageSize: Int = 50
    ): PoiResponse
}
