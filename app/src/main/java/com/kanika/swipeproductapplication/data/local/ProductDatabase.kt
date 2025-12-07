package com.kanika.swipeproductapplication.data.local


import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * The Room Database for the application.
 */
@Database(
    entities = [ProductEntity::class, PendingProductEntity::class],
    version = 1, // Start with version 1
    exportSchema = false
)
abstract class ProductDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun pendingProductDao(): PendingProductDao
}