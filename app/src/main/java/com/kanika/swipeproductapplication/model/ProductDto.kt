package com.kanika.swipeproductapplication.model


import com.google.gson.annotations.SerializedName

/**
 * Data Transfer Object (DTO) for products fetched from the API.
 * This class is used for JSON deserialization by Retrofit.
 */
data class ProductDto(
    @SerializedName("image")
    val imageUrl: String?, // Can be null or empty
    @SerializedName("price")
    val price: Double,
    @SerializedName("product_name")
    val productName: String,
    @SerializedName("product_type")
    val productType: String,
    @SerializedName("tax")
    val tax: Double
)