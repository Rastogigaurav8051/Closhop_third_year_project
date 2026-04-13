package com.example.closhop.data.repository.order

import com.example.closhop.data.model.CreateOrderRequest
import com.example.closhop.data.model.UpdateOrderStatusRequest
import com.example.closhop.di.ApiService

class OrderRepository(private val apiService: ApiService) {

    suspend fun createOrder(request: CreateOrderRequest) = apiService.createOrder(request)

    suspend fun getUserOrders(userId: Int) = apiService.getUserOrders(userId)

    suspend fun updateOrderStatus(request: UpdateOrderStatusRequest) = apiService.updateOrderStatus(request)
}
