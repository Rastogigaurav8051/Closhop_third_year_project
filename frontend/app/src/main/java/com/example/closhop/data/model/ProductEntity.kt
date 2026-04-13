package com.example.closhop.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey
    val id: Int,
    val name: String,
    val description: String?,
    val price: String,
    val category: String,
    val imageUrl: String?,
    val rating: String?,
    val createdAt: String,
    val updatedAt: String
)
