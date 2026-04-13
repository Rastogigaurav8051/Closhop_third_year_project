package com.example.closhop.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.closhop.data.model.Product
import com.example.closhop.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CategoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProductRepository(application)

    private val _menProducts = MutableStateFlow<List<Product>>(emptyList())
    val menProducts: StateFlow<List<Product>> = _menProducts

    private val _womenProducts = MutableStateFlow<List<Product>>(emptyList())
    val womenProducts: StateFlow<List<Product>> = _womenProducts

    private val _kidsProducts = MutableStateFlow<List<Product>>(emptyList())
    val kidsProducts: StateFlow<List<Product>> = _kidsProducts

    init {
        fetchProducts()
    }

    private fun fetchProducts() {
        viewModelScope.launch {
            _menProducts.value = repository.getProductsByCategory("Men")
            _womenProducts.value = repository.getProductsByCategory("Women")
            _kidsProducts.value = repository.getProductsByCategory("Kids")
        }
    }
}
