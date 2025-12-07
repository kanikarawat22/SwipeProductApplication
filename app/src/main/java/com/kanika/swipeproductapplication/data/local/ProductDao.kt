package com.kanika.swipeproductapplication.data.local
// file: ProductDao.kt

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * DAO for managing cached product entities.
 */
@Dao
interface ProductDao {

    // Used to observe the list of products for Screen 1
    @Query("SELECT * FROM products ORDER BY productName ASC")
    fun getAllProducts(): Flow<List<ProductEntity>>

    // Used to replace the entire cached list when new data arrives
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    @Query("DELETE FROM products")
    suspend fun clearAll()
}