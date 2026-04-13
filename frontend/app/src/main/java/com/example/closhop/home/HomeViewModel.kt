package com.example.closhop.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.closhop.data.model.Product
import com.example.closhop.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProductRepository(application)

    private val _popularProducts = MutableStateFlow<List<Product>>(emptyList())
    val popularProducts: StateFlow<List<Product>> = _popularProducts

    private val _brands = MutableStateFlow<List<Pair<String, Int>>>(emptyList())
    val brands: StateFlow<List<Pair<String, Int>>> = _brands

    private val _banners = MutableStateFlow<List<Int>>(emptyList())
    val banners: StateFlow<List<Int>> = _banners

    init {
        fetchData()
    }

    private fun fetchData() {
        viewModelScope.launch {
            _popularProducts.value = repository.getPopularProducts()
            _brands.value = repository.getBrands()
            _banners.value = repository.getBanners()
        }
    }
}
