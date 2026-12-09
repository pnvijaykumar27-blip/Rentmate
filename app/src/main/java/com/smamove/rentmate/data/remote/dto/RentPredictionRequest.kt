package com.smamove.rentmate.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Strongly typed request payload for AI Rental Price Prediction.
 *
 * Serialized to JSON field names expected by the PHP backend (/api/ai/predict-rent.php)
 * and forwarded to the Random Forest Regression ML microservice.
 */
data class RentPredictionRequest(
    @SerializedName("state")
    val state: String = "Tamil Nadu",

    @SerializedName("district")
    val district: String = "",

    @SerializedName("city")
    val city: String,

    @SerializedName("locality")
    val locality: String,

    @SerializedName("street")
    val street: String = "",

    @SerializedName("pin_code")
    val pinCode: String = "",

    @SerializedName("latitude")
    val latitude: Double? = null,

    @SerializedName("longitude")
    val longitude: Double? = null,

    @SerializedName("property_type")
    val propertyType: String,

    @SerializedName("bhk")
    val bhk: Int,

    @SerializedName("bathrooms")
    val bathrooms: Int,

    @SerializedName("area_sqft")
    val areaSqft: Double,

    @SerializedName("furnishing")
    val furnishing: String,

    @SerializedName("parking")
    val parking: String,

    @SerializedName("amenities")
    val amenities: List<String> = emptyList(),

    @SerializedName("property_age")
    val propertyAge: Int = 3,

    @SerializedName("property_id")
    val propertyId: Int? = null,

    @SerializedName("token")
    val token: String? = null
)

