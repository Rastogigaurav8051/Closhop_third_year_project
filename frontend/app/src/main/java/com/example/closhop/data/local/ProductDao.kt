package com.example.closhop.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.closhop.data.model.ProductEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    // Changed to return a Flow to enable reactive updates.
    @Query("SELECT * FROM products")
    fun getAll(): Flow<List<ProductEntity>>
    
    @Query("DELETE FROM products")
    suspend fun clearAll()
}
