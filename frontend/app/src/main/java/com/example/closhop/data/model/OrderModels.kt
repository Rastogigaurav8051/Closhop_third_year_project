package com.example.closhop.data.model

import com.squareup.moshi.Json

// 1. Create Order

data class CreateOrderRequest(
    val userId: Int
)

data class CreateOrderResponse(
    val message: String,
    val orderId: Int
)

// 2. Get User Orders

data class Order(
    val id: Int,
    val userId: Int,
    val status: String,
    @Json(name = "OrderItems")
    val orderItems: List<OrderItem>
)

data class OrderItem(
    val productId: Int, // Changed to Int
    val quantity: Int,
    val price: Double
)

// 3. Update Order Status

data class UpdateOrderStatusRequest(
    val orderId: Int,
    val status: String
)

// 4. Initiate Payment

data class InitiatePaymentRequest(
    val orderId: Int,
    val amount: Double,
    val currency: String
)

data class InitiatePaymentResponse(
    val razorpayOrder: RazorpayOrder
)

data class RazorpayOrder(
    val id: String,
    val amount: Int,
    val currency: String,
    val status: String
)

// 5. Verify Payment

data class VerifyPaymentRequest(
    @Json(name = "razorpay_order_id")
    val razorpayOrderId: String,
    @Json(name = "razorpay_payment_id")
    val razorpayPaymentId: String,
    @Json(name = "razorpay_signature")
    val razorpaySignature: String
)

// 6. Get Payment Status

data class PaymentStatusResponse(
    val status: String
)
