package com.example.closhop.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.closhop.data.model.Product
import com.example.closhop.data.repository.ProductRepository
import com.example.closhop.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandProductsScreen(
    brandName: String?,
    navController: NavController
) {
    val context = LocalContext.current
    val productRepository = remember { ProductRepository(context) }

    val products by produceState<List<Product>>(initialValue = emptyList(), brandName) {
        // Fetch products by category/brand
        val filtered = productRepository.getProductsByCategory(brandName ?: "")
        
        // If no products found for this specific brand/category, 
        // show all backend products (Popular products) instead of an empty screen
        if (filtered.isEmpty()) {
            value = productRepository.getPopularProducts()
        } else {
            value = filtered
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = brandName ?: "Products", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier
                            .background(Color(0xFFF0EAE2), CircleShape)
                            .clip(CircleShape)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { paddingValues ->
        if (products.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.padding(paddingValues).padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(products) { product ->
                    ProductItem(
                        product = product, 
                        modifier = Modifier.clickable { 
                            navController.navigate(Screen.ProductDetailScreen.createRoute(product.id.toString())) 
                        }
                    )
                }
            }
        }
    }
}
