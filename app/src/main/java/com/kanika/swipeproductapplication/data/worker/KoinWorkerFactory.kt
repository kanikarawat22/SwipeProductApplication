package com.kanika.swipeproductapplication.data.worker

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.kanika.swipeproductapplication.data.repository.ProductRepository

/**
 * Custom WorkerFactory to allow Koin to provide dependencies (like the Repository)
 * to the PendingProductWorker.
 */
class KoinWorkerFactory(
    private val repository: ProductRepository // Dependencies injected by Koin
) : WorkerFactory() {

    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters
    ): ListenableWorker? {

        // Use a when expression to check the class name and instantiate the correct Worker
        return when (workerClassName) {

            // If the worker is PendingProductWorker, we instantiate it and pass
            // the dependencies (repository) that Koin injected into this factory.
            PendingProductWorker::class.java.name ->
                PendingProductWorker(appContext, workerParameters, repository)

            // Handle other workers if you have them, or return null for the default factory
            else ->
                // Returning null delegates the creation to the default system WorkerFactory
                null
        }
    }
}