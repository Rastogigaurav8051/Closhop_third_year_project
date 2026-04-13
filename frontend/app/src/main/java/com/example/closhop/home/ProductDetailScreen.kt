package com.example.closhop.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.closhop.R
import com.example.closhop.data.model.Product
import com.example.closhop.navigation.Screen
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    navController: NavController,
    cartViewModel: CartViewModel,
    productDetailViewModel: ProductDetailViewModel = viewModel()
) {
    val product by productDetailViewModel.product.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(key1 = cartViewModel) {
        cartViewModel.cartEvents.collectLatest { event ->
            when (event) {
                is CartEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
                else -> { /* Other events are handled elsewhere */ }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = Color(0xFFF0EAE2),
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier
                            .background(Color.White, CircleShape)
                            .clip(CircleShape)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        bottomBar = {
            product?.let {
                BottomBar(product = it, cartViewModel = cartViewModel, navController = navController)
            }
        }
    ) { paddingValues ->
        if (product == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            val p = product!!
            var selectedImageIndex by remember { mutableIntStateOf(0) }
            val sizes = listOf("S", "M", "L", "XL", "XXL")
            var selectedSize by remember { mutableStateOf("L") }

            // Special case for local images of men1_1, otherwise use imageUrl
            val isMen1 = p.id.toString() == "men1_1"
            val productImages = if (isMen1) {
                listOf(R.drawable.men1_1, R.drawable.men1_2, R.drawable.men1_3, R.drawable.men1_4, R.drawable.men1_5)
            } else {
                listOf(p.imageUrl) // Use list of one for consistency
            }

            Box(modifier = Modifier.padding(paddingValues)) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.5f).background(Color.White)) {
                        if (isMen1) {
                            Image(
                                painter = painterResource(id = productImages[selectedImageIndex] as Int),
                                contentDescription = "Product Image",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            AsyncImage(
                                model = productImages[selectedImageIndex],
                                contentDescription = "Product Image",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        }
                    }
                    
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                        color = Color.White,
                        shadowElevation = 8.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(p.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                                Text(p.price, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Star, contentDescription = "Rating", tint = Color(0xFFFFC107), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("${p.rating ?: ""} Rating", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                            Text("Select Model", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                sizes.forEach { size ->
                                    val isSelected = selectedSize == size
                                    Button(
                                        onClick = { selectedSize = size },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isSelected) Color.Black else Color.Transparent,
                                            contentColor = if (isSelected) Color.White else Color.Black
                                        ),
                                        border = if (isSelected) null else BorderStroke(1.dp, Color.LightGray)
                                    ) {
                                        Text(text = size)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                text = p.description ?:"High-quality and stylish product designed for everyday comfort and durability. \n" +
                                "Perfect for Men, Women, and Kids, this product offers a modern look with a comfortable fit. \n" +
                                "Made from premium materials, it ensures long-lasting use and a great experience. \n" +
                                "Suitable for all occasions like casual wear, outings, and daily use.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray,
                                lineHeight = 24.sp
                            )
                        }
                    }
                }
                LazyRow(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center)
                        .offset(y = (-80).dp)
                ) {
                    itemsIndexed(productImages) { index, image ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .border(
                                    BorderStroke(
                                        if (selectedImageIndex == index) 2.dp else 0.dp,
                                        if (selectedImageIndex == index) Color.Black else Color.Transparent
                                    ), RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedImageIndex = index }
                                .padding(4.dp)
                        ) {
                             if (isMen1) {
                                Image(
                                    painter = painterResource(id = image as Int),
                                    contentDescription = "Product Thumbnail $index",
                                    modifier = Modifier.size(50.dp).clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Fit
                                )
                            } else {
                                AsyncImage(
                                    model = image,
                                    contentDescription = "Product Thumbnail $index",
                                    modifier = Modifier.size(50.dp).clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BottomBar(product: Product, cartViewModel: CartViewModel, navController: NavController) {
    val cartState by cartViewModel.cartState.collectAsState()
    val isAddingToCart by cartViewModel.isAddingToCart.collectAsState()
    val cartItemCount = (cartState as? CartUiState.Success)?.items?.sumOf { it.quantity } ?: 0

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BadgedBox(badge = { if(cartItemCount > 0) Badge { Text("$cartItemCount") } }) {
                OutlinedButton(
                    onClick = { navController.navigate(Screen.CartScreen.route) },
                    modifier = Modifier.size(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color.LightGray),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = "Add to cart icon", tint = Color.Black)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Button(
                onClick = { cartViewModel.addToCart(product) },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                enabled = !isAddingToCart
            ) {
                if (isAddingToCart) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                } else {
                    Text("Add To Cart", fontSize = 16.sp)
                }
            }
        }
    }
}
