package com.example.vehiclecompanionapp.data.remote.model

import com.google.gson.annotations.SerializedName

data class BrandedReviewDto(
    @SerializedName("id")
    val id: Int?,
    @SerializedName("rating")
    val rating: Double?,
    @SerializedName("review_date")
    val reviewDate: String?,
    @SerializedName("source_id")
    val sourceId: Int?,
    @SerializedName("source_name")
    val sourceName: String?,
    @SerializedName("source_user")
    val sourceUser: String?,
    @SerializedName("source_user_image_url")
    val sourceUserImageUrl: String?,
    @SerializedName("text")
    val text: String?,
    @SerializedName("url")
    val url: String?
)
