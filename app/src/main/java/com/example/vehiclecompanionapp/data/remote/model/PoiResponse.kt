package com.example.vehiclecompanionapp.data.remote.model

import com.google.gson.annotations.SerializedName

data class PoiResponse(
    @SerializedName("pois")
    val pois: List<PoiDto>,
    @SerializedName("total")
    val total: TotalDto? = null
)
