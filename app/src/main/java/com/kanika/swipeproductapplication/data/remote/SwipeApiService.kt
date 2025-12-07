package com.kanika.swipeproductapplication.data.remote
// file: SwipeApiService.kt


import com.kanika.swipeproductapplication.model.ProductDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

/**
 * Retrofit interface for the Swipe API endpoints.
 */
interface SwipeApiService {

    // Screen 1: Listing Products
    @GET("get")
    suspend fun getProducts(): Response<List<ProductDto>>

    // Screen 2: Add Product (POST form-data)
    @Multipart
    @POST("add")
    suspend fun addProduct(
        @Part("product_name") productName: RequestBody,
        @Part("product_type") productType: RequestBody,
        @Part("price") price: RequestBody,
        @Part("tax") tax: RequestBody,
        @Part image: MultipartBody.Part? // Optional image file
    ): Response<Map<String, Any>> // Using a generic map for the response body
}