package com.kanika.swipeproductapplication.model
// file: AddProductRequest.kt


import java.io.File

/**
 * Data class representing the data needed to add a new product.
 * Note: Image is handled separately as a MultipartBody.Part in the API service.
 */
data class AddProductRequest(
    val productName: String,
    val productType: String,
    val price: Double,
    val tax: Double,
    val imageFile: File? = null // Optional local file reference
)