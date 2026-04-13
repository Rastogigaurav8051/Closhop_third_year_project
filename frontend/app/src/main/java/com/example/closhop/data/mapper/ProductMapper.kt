package com.example.closhop.data.mapper

import com.example.closhop.data.model.Product
import com.example.closhop.data.model.ProductEntity

// Converts a network Product to a database ProductEntity
fun Product.toEntity(): ProductEntity {
    return ProductEntity(
        id = this.id,
        name = this.name,
        description = this.description,
        price = this.price,
        category = this.category,
        imageUrl = this.imageUrl,
        rating = this.rating,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt
    )
}

// Converts a database ProductEntity to a domain/UI Product
fun ProductEntity.toDomainModel(): Product {
    return Product(
        id = this.id,
        name = this.name,
        description = this.description,
        price = this.price,
        category = this.category,
        imageUrl = this.imageUrl,
        rating = this.rating,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt
    )
}
