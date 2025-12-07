package com.kanika.swipeproductapplication.data.worker

// file: PendingProductWorker.kt

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
// Use the correct package name for your repository
import com.kanika.swipeproductapplication.data.repository.ProductRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Worker responsible for synchronizing locally saved products with the remote API.
 * The ProductRepository is provided via the constructor by KoinWorkerFactory.
 */
class PendingProductWorker(
    appContext: Context,
    workerParams: WorkerParameters,
    // --- CORRECTED: Inject ProductRepository via the constructor ---
    private val repository: ProductRepository
) : CoroutineWorker(appContext, workerParams) {

    // Removed: KoinComponent implementation and by inject()

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {

        // 1. Get all pending products from the local database
        val pendingProducts = repository.getAllPendingProducts()

        if (pendingProducts.isEmpty()) {
            return@withContext Result.success()
        }

        // 2. Iterate and sync each product individually
        var failureCount = 0

        for (product in pendingProducts) {
            try {
                // The repository handles the API submission and deletion from the DB upon success
                repository.syncProduct(product)
            } catch (e: Exception) {
                // If one product submission fails, log it and count the failure
                // Use Timber or a proper logging library in a real app
                println("Error syncing product ${product.id}: ${e.message}")
                failureCount++
            }
        }

        // 3. Determine overall result
        return@withContext if (failureCount > 0) {
            // If some failed, retry the job later
            Result.retry()
        } else {
            // All products synced successfully
            Result.success()
        }
    }

    // Companion object for Worker identification
    companion object {
        const val TAG = "PendingProductWorkerTag"
    }
}