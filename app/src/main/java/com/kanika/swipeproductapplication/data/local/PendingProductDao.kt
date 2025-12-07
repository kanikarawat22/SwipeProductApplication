package com.kanika.swipeproductapplication.data.local


import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

/**
 * DAO for managing products that need to be synced (offline functionality).
 */
@Dao
interface PendingProductDao {

    @Insert
    suspend fun insert(product: PendingProductEntity)

    // Used by WorkManager to fetch all unsynced products
    @Query("SELECT * FROM pending_products")
    suspend fun getAllPendingProducts(): List<PendingProductEntity>

    @Delete
    suspend fun delete(product: PendingProductEntity)
}