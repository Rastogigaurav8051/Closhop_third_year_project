package com.example.closhop.checkout

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import com.example.closhop.data.model.RazorpayOrder
import com.razorpay.Checkout
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener
import org.json.JSONObject

class CheckoutActivity : ComponentActivity(), PaymentResultWithDataListener {

    private lateinit var checkoutViewModel: CheckoutViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        checkoutViewModel = ViewModelProvider(this)[CheckoutViewModel::class.java]

        val razorpayOrderId = intent.getStringExtra("RAZORPAY_ORDER_ID")
        val amount = intent.getDoubleExtra("AMOUNT", 0.0)

        if (razorpayOrderId != null) {
            startPayment(razorpayOrderId, amount)
        } else {
            Toast.makeText(this, "Error: Order ID is missing.", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun startPayment(orderId: String, amount: Double) {
        val checkout = Checkout()
        checkout.setKeyID("rzp_test_RNuaxoLNDY8oTc") // TODO: Replace with your actual Razorpay Key ID

        try {
            val options = JSONObject()
            options.put("name", "CloShop")
            options.put("description", "Order Payment")
            options.put("theme.color", "#000000")
            options.put("currency", "INR")
            options.put("order_id", orderId)
            options.put("amount", (amount * 100).toInt()) // Amount in paise

            val prefill = JSONObject()
            prefill.put("email", "customer@example.com") // TODO: Replace with actual customer email
            prefill.put("contact", "9876543210") // TODO: Replace with actual customer contact
            options.put("prefill", prefill)

            checkout.open(this, options)
        } catch (e: Exception) {
            Toast.makeText(this, "Error in payment: " + e.message, Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }

    override fun onPaymentSuccess(razorpayPaymentId: String?, paymentData: PaymentData?) {
        try {
            Log.i("CheckoutActivity", "Payment Successful: $razorpayPaymentId, Data: ${paymentData?.data}")
            if (paymentData != null) {
                checkoutViewModel.verifyPayment(
                    razorpayOrderId = paymentData.orderId,
                    razorpayPaymentId = paymentData.paymentId,
                    razorpaySignature = paymentData.signature
                )
            }
            Toast.makeText(this, "Payment Successful", Toast.LENGTH_SHORT).show()
            setResult(Activity.RESULT_OK)
            finish()
        } catch (e: Exception) {
            Log.e("CheckoutActivity", "Exception in onPaymentSuccess", e)
        }
    }

    override fun onPaymentError(code: Int, description: String?, paymentData: PaymentData?) {
        try {
            Log.e("CheckoutActivity", "Payment Error: Code: $code, Description: $description, Data: ${paymentData?.data}")
            Toast.makeText(this, "Payment Failed: $description", Toast.LENGTH_LONG).show()
            setResult(Activity.RESULT_CANCELED)
            finish()
        } catch (e: Exception) {
            Log.e("CheckoutActivity", "Exception in onPaymentError", e)
        }
    }
}
