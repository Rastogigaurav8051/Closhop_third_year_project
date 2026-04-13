package com.example.closhop.data.repository.cart

import com.example.closhop.data.model.AddToCartRequest
import com.example.closhop.data.model.RemoveFromCartRequest
import com.example.closhop.data.model.UpdateCartItemRequest
import com.example.closhop.di.ApiService

class CartRepository(private val apiService: ApiService) {

    suspend fun getCartItems(userId: Int) = apiService.getCartItems(userId)

    suspend fun addToCart(request: AddToCartRequest) = apiService.addToCart(request)

    suspend fun updateCartItem(request: UpdateCartItemRequest) = apiService.updateCartItem(request)

    suspend fun removeFromCart(request: RemoveFromCartRequest) = apiService.removeFromCart(request)
}
