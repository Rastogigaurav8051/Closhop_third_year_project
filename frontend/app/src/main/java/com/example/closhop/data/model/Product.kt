package com.example.closhop.data.model

import com.squareup.moshi.Json

data class Product(
    val id: Int,
    val name: String,
    val description: String? = null,
    val price: String,
    val category: String,
    @Json(name = "imageUrl")
    val imageUrl: String?,
    val rating: String? = "4.5",
    val createdAt: String, // Added to match server response
    val updatedAt: String  // Added to match server response
)
