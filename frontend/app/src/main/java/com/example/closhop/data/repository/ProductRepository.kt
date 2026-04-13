package com.example.closhop.data.repository

import android.content.Context
import com.example.closhop.R
import com.example.closhop.data.local.AppDatabase
import com.example.closhop.data.mapper.toDomainModel
import com.example.closhop.data.mapper.toEntity
import com.example.closhop.data.model.Product
import com.example.closhop.di.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class ProductRepository(context: Context) { // Require context to get DB instance

    private val apiService = NetworkModule.apiService
    private val productDao = AppDatabase.getDatabase(context).productDao()

    /**
     * Fetches products from the network and updates the local database.
     * Then, it returns all products from the local database as the single source of truth.
     */
    private suspend fun refreshProducts(): List<Product> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getProducts()
                if (response.isSuccessful && response.body() != null) {
                    val networkProducts = response.body()!!
                    // Clear old data and insert fresh data
                    productDao.clearAll()
                    productDao.insertAll(networkProducts.map { it.toEntity() })
                }
            } catch (e: Exception) {
                // Network request failed, proceed with local data
                e.printStackTrace()
            }

            // By using .first(), we take only the latest list from the database Flow
            // and return it as a simple List<Product> to satisfy the function signature.
            productDao.getAll().first().map { it.toDomainModel() }
        }
    }

    /**
     * Gets all popular products.
     */
    suspend fun getPopularProducts(): List<Product> {
        return refreshProducts()
    }

    /**
     * Gets a single product by its ID from the local database.
     */
    suspend fun getProductById(productId: String?): Product? {
        // Calling refreshProducts() ensures we have the latest data before finding the product.
        return refreshProducts().find { it.id.toString() == productId }
    }

    /**
     * Searches products from the local database.
     */
    suspend fun searchProducts(query: String): List<Product> {
        val allProducts = refreshProducts()
        return if (query.isBlank()) {
            emptyList()
        } else {
            allProducts.filter {
                it.name.contains(query, ignoreCase = true)
            }
        }
    }

    /**
     * Gets products by category from the local database.
     */
    suspend fun getProductsByCategory(category: String): List<Product> {
        val allProducts = refreshProducts()
        return allProducts.filter { it.category.equals(category, ignoreCase = true) }
    }
    
    // These can remain as they are if they are static
    fun getBrands(): List<Pair<String, Int>> {
        return listOf(
            "Adidas" to R.drawable.cat1,
            "Nike" to R.drawable.cat2,
            "Puma" to R.drawable.cat3,
            "Zara" to R.drawable.cat4,
            "Gucci" to R.drawable.cat5,
            "Fila" to R.drawable.cat6
        )
    }

    fun getBanners(): List<Int> {
        return listOf(
            R.drawable.banner0,
            R.drawable.banner1,
            R.drawable.banner2
        )
    }
}
