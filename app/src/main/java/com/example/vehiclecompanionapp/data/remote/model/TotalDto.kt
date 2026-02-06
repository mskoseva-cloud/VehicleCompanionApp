package com.example.vehiclecompanionapp.data.remote.model

import com.google.gson.annotations.SerializedName

data class TotalDto(
    @SerializedName("relation")
    val relation: String?,
    @SerializedName("value")
    val value: Int?
)
