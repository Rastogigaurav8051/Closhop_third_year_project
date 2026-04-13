package com.example.closhop.home

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.closhop.checkout.CheckoutActivity
import com.example.closhop.data.model.CartItemResponse
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(navController: NavController, cartViewModel: CartViewModel) {
    val cartState by cartViewModel.cartState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        cartViewModel.cartEvents.collectLatest { event ->
            when (event) {
                is CartEvent.ShowMessage -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is CartEvent.NavigateToCheckout -> {
                    val intent = Intent(context, CheckoutActivity::class.java).apply {
                        putExtra("RAZORPAY_ORDER_ID", event.razorpayOrder.id)
                        putExtra("AMOUNT", event.amount)
                    }
                    context.startActivity(intent)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Your Cart", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        bottomBar = { (cartState as? CartUiState.Success)?.let { successState ->
            if (successState.items.isNotEmpty()) {
                Button(
                    onClick = { cartViewModel.createOrderAndInitiatePayment() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                ) {
                    Text("Check Out", fontSize = 18.sp)
                }
            }
        } }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            when (val state = cartState) {
                is CartUiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is CartUiState.Success -> {
                    if (state.items.isEmpty()) {
                        Text("Your cart is empty.", modifier = Modifier.align(Alignment.Center))
                    } else {
                        val itemTotal = state.items.sumOf { it.price * it.quantity }
                        val tax = itemTotal * 0.02 // 2% tax
                        val delivery = 10.0
                        val total = itemTotal + tax + delivery

                        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            items(state.items, key = { it.id }) { item ->
                                CartItemView(
                                    item = item,
                                    onQuantityChanged = { newQuantity ->
                                        cartViewModel.updateQuantity(item.productId, newQuantity)
                                    },
                                    onRemoveClicked = { cartViewModel.removeFromCart(item.productId) }
                                )
                            }
                            item {
                                SummaryView(itemTotal, tax, delivery, total)
                            }
                        }
                    }
                }
                is CartUiState.Error -> {
                    Text(state.message, modifier = Modifier.align(Alignment.Center), color = Color.Red)
                }
            }
        }
    }
}

@Composable
fun CartItemView(item: CartItemResponse, onQuantityChanged: (Int) -> Unit, onRemoveClicked: () -> Unit) {
    item.product?.let { product ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = product.name,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Text(product.price, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                Text("₹%.1f".format(item.price * item.quantity), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
            }
            QuantityStepper(quantity = item.quantity, onQuantityChanged = onQuantityChanged)
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = onRemoveClicked, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Default.Delete, contentDescription = "Remove item", tint = Color.Red)
            }
        }
    }
}

@Composable
fun QuantityStepper(quantity: Int, onQuantityChanged: (Int) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .background(Color(0xFFF0EAE2), RoundedCornerShape(20.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        IconButton(onClick = { if (quantity > 1) onQuantityChanged(quantity - 1) }, modifier = Modifier.size(24.dp)) {
            Icon(Icons.Default.Remove, contentDescription = "Decrease quantity", tint = Color.Black)
        }
        Text(text = quantity.toString(), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
        IconButton(onClick = { onQuantityChanged(quantity + 1) }, modifier = Modifier.size(24.dp)) {
            Icon(Icons.Default.Add, contentDescription = "Increase quantity", tint = Color.White, modifier = Modifier.background(Color.Black, CircleShape))
        }
    }
}

@Composable
fun SummaryView(itemTotal: Double, tax: Double, delivery: Double, total: Double) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Item Total:", style = MaterialTheme.typography.bodyLarge, color = Color.Gray)
            Text("₹%.1f".format(itemTotal), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Tax:", style = MaterialTheme.typography.bodyLarge, color = Color.Gray)
            Text("₹%.1f".format(tax), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Delivery:", style = MaterialTheme.typography.bodyLarge, color = Color.Gray)
            Text("₹%.1f".format(delivery), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Total:", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("₹%.1f".format(total), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}
