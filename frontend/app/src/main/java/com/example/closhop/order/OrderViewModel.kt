package com.example.closhop.order

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.closhop.auth.SessionManager
import com.example.closhop.data.model.Order
import com.example.closhop.data.model.Product
import com.example.closhop.data.repository.ProductRepository
import com.example.closhop.data.repository.order.OrderRepository
import com.example.closhop.di.NetworkModule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// UI-specific model that combines data for easy display
data class EnrichedOrder(
    val id: Int,
    val status: String,
    val orderItems: List<EnrichedOrderItem>
)

data class EnrichedOrderItem(
    val product: Product,
    val quantity: Int,
    val price: Double
)

sealed class OrderUiState {
    object Loading : OrderUiState()
    data class Success(val orders: List<EnrichedOrder>) : OrderUiState()
    data class Error(val message: String) : OrderUiState()
}

class OrderViewModel(application: Application) : AndroidViewModel(application) {

    private val orderRepository = OrderRepository(NetworkModule.apiService)
    private val productRepository = ProductRepository(application)

    private val _uiState = MutableStateFlow<OrderUiState>(OrderUiState.Loading)
    val uiState: StateFlow<OrderUiState> = _uiState.asStateFlow()

    init {
        getUserOrders()
    }

    private fun getUserId(): Int {
        return SessionManager.getUserId(getApplication())
    }

    fun getUserOrders() {
        viewModelScope.launch {
            val userId = getUserId()
            if (userId == -1) {
                _uiState.value = OrderUiState.Error("User not logged in.")
                return@launch
            }

            _uiState.value = OrderUiState.Loading
            try {
                val response = orderRepository.getUserOrders(userId)
                if (response.isSuccessful && response.body() != null) {
                    val ordersFromApi = response.body()!!
                    val enrichedOrders = ordersFromApi.map { order ->
                        val enrichedItems = order.orderItems.mapNotNull { item ->
                            productRepository.getProductById(item.productId.toString())?.let {
                                EnrichedOrderItem(
                                    product = it,
                                    quantity = item.quantity,
                                    price = item.price
                                )
                            }
                        }
                        EnrichedOrder(
                            id = order.id,
                            status = order.status,
                            orderItems = enrichedItems
                        )
                    }
                    _uiState.value = OrderUiState.Success(enrichedOrders)
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Unknown error"
                    _uiState.value = OrderUiState.Error("Failed to fetch orders: $errorBody")
                    Log.e("OrderViewModel", "Failed to fetch orders. Code: ${response.code()}, Error: $errorBody")
                }
            } catch (e: Exception) {
                _uiState.value = OrderUiState.Error("Network error: ${e.message}")
                Log.e("OrderViewModel", "Network error fetching orders", e)
            }
        }
    }
}
