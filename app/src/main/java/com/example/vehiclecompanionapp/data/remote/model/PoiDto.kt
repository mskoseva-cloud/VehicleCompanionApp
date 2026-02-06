package com.example.vehiclecompanionapp.data.remote.model

import com.google.gson.annotations.SerializedName

data class PoiDto(
    @SerializedName("allows_pets")
    val allowsPets: Boolean? = null,
    @SerializedName("bookable")
    val bookable: Boolean? = null,
    @SerializedName("booking_price")
    val bookingPrice: Any? = null,
    @SerializedName("booking_providers")
    val bookingProviders: List<BookingProviderDto>? = null,
    @SerializedName("booking_url")
    val bookingUrl: Any? = null,
    @SerializedName("branding")
    val branding: BrandingDto? = null,
    @SerializedName("category_group")
    val categoryGroup: String? = null,
    @SerializedName("combined_avg_rating")
    val combinedAvgRating: Double? = null,
    @SerializedName("combined_rating_avg")
    val combinedRatingAvg: Any? = null,
    @SerializedName("engagement_score")
    val engagementScore: Any? = null,
    @SerializedName("id")
    val id: Int,
    @SerializedName("is_chain")
    val isChain: Boolean? = null,
    @SerializedName("large_image_url")
    val largeImageUrl: String? = null,
    @SerializedName("loc")
    val loc: List<Double>? = null,
    @SerializedName("name")
    val name: String,
    @SerializedName("open_now")
    val open_now: Boolean? = null,
    @SerializedName("price")
    val price: Int? = null,
    @SerializedName("primary_category")
    val primaryCategory: String? = null,
    @SerializedName("primary_category_display_name")
    val primaryCategoryDisplayName: String? = null,
    @SerializedName("rating")
    val rating: Double? = null,
    @SerializedName("reviews_count")
    val reviewsCount: Int? = null,
    @SerializedName("searchable_price")
    val searchablePrice: Any? = null,
    @SerializedName("segments")
    val segments: List<String>? = null,
    @SerializedName("tags")
    val tags: List<String>? = null,
    @SerializedName("tpc_id")
    val tpcId: String? = null,
    @SerializedName("travel_rank")
    val travelRank: String? = null,
    @SerializedName("uber_rating")
    val uberRating: Int? = null,
    @SerializedName("url")
    val url: String? = null,
    @SerializedName("v_145x145_url")
    val v145x145url: String? = null,
    @SerializedName("v_320x320_url")
    val v320x320url: String? = null
)
