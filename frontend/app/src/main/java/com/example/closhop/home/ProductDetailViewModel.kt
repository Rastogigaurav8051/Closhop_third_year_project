package com.example.closhop.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.closhop.data.model.Product
import com.example.closhop.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProductDetailViewModel(application: Application, savedStateHandle: SavedStateHandle) : AndroidViewModel(application) {

    private val repository = ProductRepository(application)

    private val _product = MutableStateFlow<Product?>(null)
    val product: StateFlow<Product?> = _product

    private val productId: String? = savedStateHandle.get("productId")

    init {
        fetchProduct()
    }

    private fun fetchProduct() {
        viewModelScope.launch {
            _product.value = repository.getProductById(productId)
        }
    }
}
