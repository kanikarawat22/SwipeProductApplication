package com.kanika.swipeproductapplication.data.local


import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room Entity for caching fetched products (Screen 1 data).
 */
@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0, // Unique local ID
    val productName: String,
    val productType: String,
    val price: Double,
    val tax: Double,
    val imageUrl: String?
)