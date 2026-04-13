package com.example.closhop.data.model

// --- Request Models ---

data class AddToCartRequest(
    val userId: Int,
    val productId: Int,
    val quantity: Int
    // Price is no longer needed, the backend will get it from the DB
)

data class UpdateCartItemRequest(
    val userId: Int,
    val productId: Int,
    val quantity: Int
)

data class RemoveFromCartRequest(
    val userId: Int,
    val productId: Int
)

// --- Response Models ---

data class CartItemResponse(
    val id: Int,
    val cartId: Int,
    val productId: Int,
    val quantity: Int,
    val price: Double,
    val product: Product?
)
