package com.kanika.swipeproductapplication.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room Entity for products added while offline (Task 2 data).
 */
@Entity(tableName = "pending_products")
data class PendingProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val productName: String,
    val productType: String,
    val price: Double,
    val tax: Double,
    val imagePath: String? // Local path to the image file
)