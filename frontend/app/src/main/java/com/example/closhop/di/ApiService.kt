package com.example.closhop.di

import com.example.closhop.data.model.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // --- Auth ---
    @POST("auth/signup")
    suspend fun signup(@Body request: SignupRequest): Response<SignupResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): Response<MessageResponse>

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body request: ResetRequest): Response<MessageResponse>
    
    // Backend expects ID in URL path: /users/:id
    @PUT("users/{id}")
    suspend fun updateProfile(@Path("id") userId: Int, @Body user: User): Response<MessageResponse>

    // --- Products ---
    @GET("products")
    suspend fun getProducts(): Response<List<Product>>

    // --- Cart ---
    @GET("cart")
    suspend fun getCartItems(@Query("userId") userId: Int): Response<List<CartItemResponse>>

    @POST("cart/add")
    suspend fun addToCart(@Body request: AddToCartRequest): Response<MessageResponse>

    @PUT("cart/update")
    suspend fun updateCartItem(@Body request: UpdateCartItemRequest): Response<MessageResponse>

    @HTTP(method = "DELETE", path = "cart/remove", hasBody = true)
    suspend fun removeFromCart(@Body request: RemoveFromCartRequest): Response<MessageResponse>

    // --- Order ---
    @POST("order/create")
    suspend fun createOrder(@Body request: CreateOrderRequest): Response<CreateOrderResponse>

    @GET("order")
    suspend fun getUserOrders(@Query("userId") userId: Int): Response<List<Order>>

    @PUT("order/update-status")
    suspend fun updateOrderStatus(@Body request: UpdateOrderStatusRequest): Response<MessageResponse>

    // --- Payment ---
    @POST("payment/initiate")
    suspend fun initiatePayment(@Body request: InitiatePaymentRequest): Response<InitiatePaymentResponse>

    @POST("payment/verify")
    suspend fun verifyPayment(@Body request: VerifyPaymentRequest): Response<MessageResponse>

    @GET("payment")
    suspend fun getPaymentStatus(@Query("orderId") orderId: Int): Response<PaymentStatusResponse>
}
