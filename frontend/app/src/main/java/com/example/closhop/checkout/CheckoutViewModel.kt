package com.example.closhop.checkout

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.closhop.data.model.VerifyPaymentRequest
import com.example.closhop.data.repository.payment.PaymentRepository
import com.example.closhop.di.NetworkModule
import com.example.closhop.notification.NotificationHelper
import com.example.closhop.notification.NotificationState
import kotlinx.coroutines.launch

class CheckoutViewModel(application: Application) : AndroidViewModel(application) {

    private val paymentRepository = PaymentRepository(NetworkModule.apiService)
    private val notificationHelper = NotificationHelper(application)

    fun verifyPayment(razorpayOrderId: String, razorpayPaymentId: String, razorpaySignature: String) {
        viewModelScope.launch {
            Log.d("CheckoutViewModel", "Verifying payment with Order ID: $razorpayOrderId")
            try {
                val request = VerifyPaymentRequest(razorpayOrderId, razorpayPaymentId, razorpaySignature)
                val response = paymentRepository.verifyPayment(request)

                if (response.isSuccessful) {
                    Log.i("CheckoutViewModel", "Payment verified successfully.")
                    val numericOrderId = razorpayOrderId.filter { it.isDigit() }.toIntOrNull() ?: 0
                    notificationHelper.showPaymentSuccessfulNotification(numericOrderId)
                    NotificationState.increment() // Increment notification count
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Unknown error"
                    Log.e("CheckoutViewModel", "Failed to verify payment. Code: ${response.code()}, Error: $errorBody")
                }
            } catch (e: Exception) {
                Log.e("CheckoutViewModel", "Network error while verifying payment", e)
            }
        }
    }
}
