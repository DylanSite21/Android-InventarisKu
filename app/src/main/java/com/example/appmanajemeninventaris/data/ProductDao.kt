package com.example.appmanajemeninventaris.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM product_table ORDER BY name ASC")
    fun getAllProducts(): Flow<List<Product>>

    @Query("SELECT * FROM product_table WHERE name LIKE :searchQuery OR sku LIKE :searchQuery ORDER BY name ASC")
    fun searchProducts(searchQuery: String): Flow<List<Product>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product)

    @Update
    suspend fun updateProduct(product: Product)

    @Delete
    suspend fun deleteProduct(product: Product)

    @Query("SELECT COUNT(*) FROM product_table")
    fun getProductCount(): Flow<Int>

    @Query("SELECT SUM(price * stock) FROM product_table")
    fun getTotalAssetValue(): Flow<Long?>
}
