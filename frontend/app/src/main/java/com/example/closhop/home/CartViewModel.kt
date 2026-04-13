package com.example.closhop.home

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.closhop.auth.SessionManager
import com.example.closhop.data.model.*
import com.example.closhop.data.repository.ProductRepository
import com.example.closhop.data.repository.cart.CartRepository
import com.example.closhop.data.repository.order.OrderRepository
import com.example.closhop.data.repository.payment.PaymentRepository
import com.example.closhop.di.NetworkModule
import com.example.closhop.notification.NotificationHelper
import com.example.closhop.notification.NotificationState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class CartUiState {
    object Loading : CartUiState()
    data class Success(val items: List<CartItemResponse>) : CartUiState()
    data class Error(val message: String) : CartUiState()
}

sealed class CartEvent {
    data class ShowMessage(val message: String) : CartEvent()
    data class NavigateToCheckout(val razorpayOrder: RazorpayOrder, val amount: Double) : CartEvent()
}

class CartViewModel(application: Application) : AndroidViewModel(application) {

    private val cartRepository = CartRepository(NetworkModule.apiService)
    private val productRepository = ProductRepository(application)
    private val orderRepository = OrderRepository(NetworkModule.apiService)
    private val paymentRepository = PaymentRepository(NetworkModule.apiService)
    private val notificationHelper = NotificationHelper(application)

    private val _cartState = MutableStateFlow<CartUiState>(CartUiState.Loading)
    val cartState: StateFlow<CartUiState> = _cartState.asStateFlow()

    private val _isAddingToCart = MutableStateFlow(false)
    val isAddingToCart: StateFlow<Boolean> = _isAddingToCart.asStateFlow()

    private val _cartEvents = MutableSharedFlow<CartEvent>()
    val cartEvents = _cartEvents.asSharedFlow()

    init {
        getCartItems()
    }

    private fun getUserId(): Int {
        return SessionManager.getUserId(getApplication())
    }

    fun getCartItems() {
        viewModelScope.launch {
            val userId = getUserId()
            if (userId == -1) return@launch // Don't fetch if user is not logged in

            _cartState.value = CartUiState.Loading
            try {
                val response = cartRepository.getCartItems(userId)
                if (response.isSuccessful && response.body() != null) {
                    val cartItemsFromServer = response.body()!!
                    val enrichedCartItems = cartItemsFromServer.mapNotNull { cartItem ->
                        val product = productRepository.getProductById(cartItem.productId.toString())
                        product?.let {
                            cartItem.copy(product = it)
                        }
                    }
                    _cartState.value = CartUiState.Success(enrichedCartItems)
                } else if (response.code() == 404) {
                    _cartState.value = CartUiState.Success(emptyList())
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Unknown error"
                    _cartState.value = CartUiState.Error("Failed to fetch cart items: $errorBody")
                    Log.e("CartViewModel", "Failed to fetch cart. Code: ${response.code()}, Error: $errorBody")
                }
            } catch (e: Exception) {
                _cartState.value = CartUiState.Error("Network error: ${e.message}")
                Log.e("CartViewModel", "Network error fetching cart", e)
            }
        }
    }

    fun createOrderAndInitiatePayment() {
        viewModelScope.launch {
            val userId = getUserId()
            if (userId == -1) return@launch

            Log.d("CartViewModel", "Attempting to create order for user: $userId")
            try {
                val createOrderResponse = orderRepository.createOrder(CreateOrderRequest(userId = userId))

                if (createOrderResponse.isSuccessful && createOrderResponse.body() != null) {
                    val orderResponse = createOrderResponse.body()!!
                    Log.i("CartViewModel", "Order created successfully with ID: ${orderResponse.orderId}")
                    notificationHelper.showOrderSuccessfulNotification(orderResponse.orderId)
                    NotificationState.increment()

                    val currentState = _cartState.value
                    if (currentState is CartUiState.Success) {
                        val totalAmount = currentState.items.sumOf { it.price * it.quantity }
                        initiatePayment(orderResponse.orderId, totalAmount)
                    }

                } else {
                    val errorBody = createOrderResponse.errorBody()?.string() ?: "Unknown error"
                    Log.e("CartViewModel", "Failed to create order. Code: ${createOrderResponse.code()}, Error: $errorBody")
                    _cartEvents.emit(CartEvent.ShowMessage("Failed to create order: $errorBody"))
                }
            } catch (e: Exception) {
                Log.e("CartViewModel", "Network error while creating order", e)
                _cartEvents.emit(CartEvent.ShowMessage("Network error: ${e.message}"))
            }
        }
    }

    private fun initiatePayment(orderId: Int, amount: Double) {
        viewModelScope.launch {
            Log.d("CartViewModel", "Initiating payment for order ID: $orderId with amount: $amount")
            try {
                val request = InitiatePaymentRequest(orderId, amount, "INR")
                val response = paymentRepository.initiatePayment(request)

                if (response.isSuccessful && response.body() != null) {
                    val paymentResponse = response.body()!!
                    Log.i("CartViewModel", "Payment initiated successfully. Razorpay Order ID: ${paymentResponse.razorpayOrder.id}")
                    _cartEvents.emit(CartEvent.NavigateToCheckout(paymentResponse.razorpayOrder, amount))
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Unknown error"
                    Log.e("CartViewModel", "Failed to initiate payment. Code: ${response.code()}, Error: $errorBody")
                    _cartEvents.emit(CartEvent.ShowMessage("Failed to initiate payment: $errorBody"))
                }
            } catch (e: Exception) {
                Log.e("CartViewModel", "Network error while initiating payment", e)
                _cartEvents.emit(CartEvent.ShowMessage("Network error: ${e.message}"))
            }
        }
    }


    fun addToCart(product: Product) {
        viewModelScope.launch {
            val userId = getUserId()
            if (userId == -1) return@launch

            _isAddingToCart.value = true
            Log.d("CartViewModel", "Attempting to add product: ${product.id}")
            try {
                val request = AddToCartRequest(userId, product.id, 1)
                Log.d("CartViewModel", "Request sent to server: $request")

                val response = cartRepository.addToCart(request)

                if (response.isSuccessful) {
                    val successMsg = response.body()?.message ?: "${product.name} added to cart"
                    _cartEvents.emit(CartEvent.ShowMessage(successMsg))
                    Log.i("CartViewModel", "Add to cart successful: $successMsg")
                    getCartItems()
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Unknown error"
                    _cartEvents.emit(CartEvent.ShowMessage("Failed to add to cart: $errorBody"))
                    Log.e("CartViewModel", "Failed to add item. Code: ${response.code()}, Error: $errorBody")
                }
            } catch (e: Exception) {
                val networkErrorMsg = "Network Error: ${e.message}"
                _cartEvents.emit(CartEvent.ShowMessage(networkErrorMsg))
                Log.e("CartViewModel", networkErrorMsg, e)
            } finally {
                _isAddingToCart.value = false
            }
        }
    }

    fun updateQuantity(productId: Int, newQuantity: Int) {
        viewModelScope.launch {
            val userId = getUserId()
            if (userId == -1) return@launch
            try {
                val request = UpdateCartItemRequest(userId, productId, newQuantity)
                val response = cartRepository.updateCartItem(request)
                if (response.isSuccessful) {
                    getCartItems()
                } else {
                    Log.e("CartViewModel", "Error updating quantity: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("CartViewModel", "Error updating quantity", e)
            }
        }
    }

    fun removeFromCart(productId: Int) {
        viewModelScope.launch {
            val userId = getUserId()
            if (userId == -1) return@launch

            Log.d("CartViewModel", "Attempting to remove product: $productId for user: $userId")
            try {
                val request = RemoveFromCartRequest(userId, productId)
                val response = cartRepository.removeFromCart(request)
                if (response.isSuccessful) {
                    Log.i("CartViewModel", "Successfully removed product: $productId. Refreshing cart.")
                    getCartItems()
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Unknown error"
                    Log.e("CartViewModel", "Failed to remove item. Code: ${response.code()}, Error: $errorBody")
                    _cartEvents.emit(CartEvent.ShowMessage("Failed to remove item: $errorBody"))
                }
            } catch (e: Exception) {
                Log.e("CartViewModel", "Network error while removing item", e)
                _cartEvents.emit(CartEvent.ShowMessage("Network error: ${e.message}"))
            }
        }
    }
}
