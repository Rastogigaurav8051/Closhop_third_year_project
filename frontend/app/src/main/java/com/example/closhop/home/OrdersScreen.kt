package com.example.closhop.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.closhop.data.model.Product

enum class OrderStatus {
    Pending, Shipped, OutForDelivery, Delivered, Cancelled, Returned
}

data class LocalOrder( // Renamed to avoid conflict
    val product: Product,
    val orderId: String,
    val orderPlacedDate: String,
    val quantity: Int,
    val size: String,
    val color: String,
    val status: OrderStatus
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(navController: NavController) {
    // Note: This screen uses local dummy data and is not the final "My Orders" screen.
    val orders = listOf<LocalOrder>() // Empty list to fix compilation

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Orders", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFF5F5F5)
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(orders) { order ->
                OrderCard(order = order)
            }
        }
    }
}

@Composable
fun OrderCard(order: LocalOrder) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = order.product.imageUrl,
                    contentDescription = order.product.name,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(order.product.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Order ID: ₹{order.orderId}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    Text("Placed on: ₹{order.orderPlacedDate}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    Text("Size: ₹{order.size} | Qty: ₹{order.quantity}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                OrderStatusBadge(status = order.status)
                Text("₹%.1f".format(order.product.price.drop(1).toDouble() * order.quantity), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            OrderActions(order = order)
        }
    }
}

@Composable
fun OrderStatusBadge(status: OrderStatus) {
    val (backgroundColor, textColor) = when (status) {
        OrderStatus.Pending -> Color(0xFFFFF3E0) to Color(0xFFE65100)
        OrderStatus.Shipped -> Color(0xFFE3F2FD) to Color(0xFF0D47A1)
        OrderStatus.OutForDelivery -> Color(0xFFE8F5E9) to Color(0xFF1B5E20)
        OrderStatus.Delivered -> Color(0xFFE8F5E9) to Color(0xFF1B5E20)
        OrderStatus.Cancelled -> Color(0xFFFBE9E7) to Color.Red
        OrderStatus.Returned -> Color(0xFFF1F8E9) to Color(0xFF33691E)
    }
    Text(
        text = status.name,
        color = textColor,
        modifier = Modifier
            .background(backgroundColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun OrderActions(order: LocalOrder) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
        when (order.status) {
            OrderStatus.Shipped, OrderStatus.OutForDelivery -> {
                OutlinedButton(onClick = { /* TODO */ }, shape = RoundedCornerShape(8.dp)) {
                    Text("Track Order")
                }
            }
            OrderStatus.Delivered -> {
                OutlinedButton(onClick = { /* TODO */ }, shape = RoundedCornerShape(8.dp)) {
                    Text("Rate Product")
                }
            }
            else -> {}
        }
    }
}
