package com.kanika.swipeproductapplication.util


import android.content.Context
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.kanika.swipeproductapplication.data.worker.PendingProductWorker

/**
 * Utility to schedule the WorkManager job for offline synchronization.
 */
object SyncScheduler {

    fun scheduleSyncJob(context: Context) {
        val constraints = Constraints.Builder()
            // Requires network connection
            .setRequiredNetworkType(NetworkType.CONNECTED)
            // Requires device to be charging (optional, but good practice)
            // .setRequiresCharging(true)
            .build()

        val syncWorkRequest = OneTimeWorkRequestBuilder<PendingProductWorker>()
            .setConstraints(constraints)
            .addTag(PendingProductWorker.TAG)
            .build()

        WorkManager.getInstance(context).enqueue(syncWorkRequest)
    }
}