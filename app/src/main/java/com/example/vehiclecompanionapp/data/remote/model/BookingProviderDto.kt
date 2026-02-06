package com.example.vehiclecompanionapp.data.remote.model

import com.google.gson.annotations.SerializedName

data class BookingProviderDto(
    @SerializedName("id")
    val id: String?,
    @SerializedName("name")
    val name: String?,
    @SerializedName("price")
    val price: Any?,
    @SerializedName("url")
    val url: Any?
)
