package com.kanika.swipeproductapplication.data.repository

import com.kanika.swipeproductapplication.data.local.PendingProductDao
import com.kanika.swipeproductapplication.data.local.ProductDao
import com.kanika.swipeproductapplication.data.local.ProductEntity
import com.kanika.swipeproductapplication.data.remote.SwipeApiService
import com.kanika.swipeproductapplication.model.AddProductRequest
import com.kanika.swipeproductapplication.data.local.PendingProductEntity
import com.kanika.swipeproductapplication.model.ProductDto // Required import
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.emitAll
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.net.UnknownHostException

/**
 * Repository layer acting as the single source of truth for product data.
 * FIX APPLIED: Corrected the DTO mapping field from 'image' to 'imageUrl'.
 */
class ProductRepository(
    private val apiService: SwipeApiService,
    private val productDao: ProductDao,
    private val pendingProductDao: PendingProductDao
) {

    /**
     * Internal function to handle the network fetch and local caching.
     */
    private suspend fun fetchAndCacheProducts() {
        withContext(Dispatchers.IO) {
            runCatching {
                try {
                    val response = apiService.getProducts()
                    if (response.isSuccessful) {
                        response.body()?.let { dtos ->
                            // 2. Map DTO to Entity
                            val entities = dtos.map { dto ->
                                ProductEntity(
                                    productName = dto.productName,
                                    productType = dto.productType,
                                    price = dto.price,
                                    tax = dto.tax,
                                    // ⭐ FIX APPLIED HERE: Use dto.imageUrl based on your ProductDto definition
                                    imageUrl = dto.imageUrl
                                )
                            }
                            // 3. Cache the new data
                            productDao.clearAll()
                            productDao.insertAll(entities)
                        }
                    }
                } catch (e: Exception) {
                    println("Error fetching products: ${e.message}")
                }
            }
        }
    }

    /**
     * Fetches products from the network and caches them locally.
     * @return Flow of the local cached product list.
     */
    fun getProducts(): Flow<List<ProductEntity>> = flow {
        fetchAndCacheProducts()
        emitAll(productDao.getAllProducts())
    }

    /**
     * Submits a new product to the API.
     */
    suspend fun addProduct(request: AddProductRequest, isOnline: Boolean) {
        if (isOnline) {
            submitProductToApi(request)
            // Refresh the cache after successful online submission
            fetchAndCacheProducts()
        } else {
            // Implement offline saving
            saveProductLocally(request)
        }
    }

    // --- Private Helper Methods ---

    /** Submits the product directly to the API (Online). */
    private suspend fun submitProductToApi(request: AddProductRequest) {
        // Create RequestBody parts for text fields
        val productNamePart = request.productName.toRequestBody("text/plain".toMediaTypeOrNull())
        val productTypePart = request.productType.toRequestBody("text/plain".toMediaTypeOrNull())
        val pricePart = request.price.toString().toRequestBody("text/plain".toMediaTypeOrNull())
        val taxPart = request.tax.toString().toRequestBody("text/plain".toMediaTypeOrNull())

        // Create MultipartBody.Part for the optional image file
        val imagePart = request.imageFile?.let { file ->
            val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
            // The API parameter name for the file is 'image'
            MultipartBody.Part.createFormData("image", file.name, requestFile)
        }

        val response = apiService.addProduct(
            productName = productNamePart,
            productType = productTypePart,
            price = pricePart,
            tax = taxPart,
            image = imagePart
        )

        if (!response.isSuccessful) {
            val errorBody = response.errorBody()?.string() ?: "Unknown error"
            throw UnknownHostException("API Submission failed: ${response.code()}. Details: $errorBody")
        }
    }

    /** Saves the product locally for later sync (Offline). */
    private suspend fun saveProductLocally(request: AddProductRequest) {
        val pendingEntity = PendingProductEntity(
            productName = request.productName,
            productType = request.productType,
            price = request.price,
            tax = request.tax,
            imagePath = request.imageFile?.absolutePath // Save the local path
        )
        pendingProductDao.insert(pendingEntity)
    }

    // --- Methods for WorkManager Sync ---

    suspend fun getAllPendingProducts(): List<PendingProductEntity> {
        return pendingProductDao.getAllPendingProducts()
    }

    suspend fun syncProduct(entity: PendingProductEntity) {
        val imageFile = entity.imagePath?.let { File(it) }

        // Convert the PendingEntity to a temporary AddProductRequest
        val request = AddProductRequest(
            productName = entity.productName,
            productType = entity.productType,
            price = entity.price,
            tax = entity.tax,
            imageFile = imageFile
        )

        // Submit to API
        submitProductToApi(request)

        // Refresh the main cache after successful sync
        fetchAndCacheProducts()

        // If successful, delete from local pending list
        pendingProductDao.delete(entity)

        // Clean up the local image file if it exists
        imageFile?.delete()
    }
}