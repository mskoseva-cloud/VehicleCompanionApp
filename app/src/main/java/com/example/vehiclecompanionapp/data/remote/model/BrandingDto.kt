package com.example.vehiclecompanionapp.data.remote.model

import com.google.gson.annotations.SerializedName

data class BrandingDto(
    @SerializedName("branded_attribution")
    val brandedAttribution: String?,
    @SerializedName("branded_attribution_url")
    val brandedAttributionUrl: String?,
    @SerializedName("branded_reviews")
    val brandedReviews: List<BrandedReviewDto>?
)
