package com.example.closhop.data.repository.payment

import com.example.closhop.data.model.InitiatePaymentRequest
import com.example.closhop.data.model.VerifyPaymentRequest
import com.example.closhop.di.ApiService

class PaymentRepository(private val apiService: ApiService) {

    suspend fun initiatePayment(request: InitiatePaymentRequest) = apiService.initiatePayment(request)

    suspend fun verifyPayment(request: VerifyPaymentRequest) = apiService.verifyPayment(request)

    suspend fun getPaymentStatus(orderId: Int) = apiService.getPaymentStatus(orderId)
}
