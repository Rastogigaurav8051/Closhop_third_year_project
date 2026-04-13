package com.example.closhop.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.closhop.data.model.Product
import com.example.closhop.navigation.Screen
import com.example.closhop.notification.NotificationState
import kotlinx.coroutines.delay

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController?, cartViewModel: CartViewModel, homeViewModel: HomeViewModel = viewModel()) {
    val popularProducts by homeViewModel.popularProducts.collectAsState()
    val brands by homeViewModel.brands.collectAsState()
    val banners by homeViewModel.banners.collectAsState()

    Scaffold(
        topBar = { TopBar(navController) },
        bottomBar = { BottomNavBar(navController) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                BannerSection(banners)
            }

            item {
                OfficialBrandSection(navController, brands)

                // Showing popular items right under Brands section too
                if (popularProducts.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(end = 16.dp)
                    ) {
                        items(popularProducts) { product ->
                            ProductItem(
                                product = product,
                                modifier = Modifier
                                    .width(160.dp)
                                    .clickable { navController?.navigate(Screen.ProductDetailScreen.createRoute(product.id.toString())) }
                            )
                        }
                    }
                }
            }

            item {
                Text("Most Popular", style = MaterialTheme.typography.titleLarge)
            }

            val chunkedProducts = popularProducts.chunked(2)
            items(chunkedProducts) { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    rowItems.forEach { product ->
                        ProductItem(
                            product = product,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { navController?.navigate(Screen.ProductDetailScreen.createRoute(product.id.toString())) }
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(navController: NavController?, userProfileViewModel: UserProfileViewModel = viewModel()) {
    val notificationCount by NotificationState.notificationCount.collectAsState()
    val userProfile by userProfileViewModel.userProfile.collectAsState()

    TopAppBar(
        title = {
            Column {
                Text(text = "Welcome Back", style = MaterialTheme.typography.bodySmall)
                Text(text = userProfile?.name ?: "Guest", style = MaterialTheme.typography.titleMedium)
            }
        },
        actions = {
            IconButton(onClick = { navController?.navigate(Screen.ChatScreen.route) }) {
                Icon(Icons.Default.Chat, contentDescription = "Chatbot", tint = Color.Black)
            }
            IconButton(onClick = { navController?.navigate(Screen.SearchScreen.route) }) {
                Icon(Icons.Default.Search, contentDescription = "Search")
            }
            BadgedBox(badge = {
                if (notificationCount > 0) {
                    Badge { Text("$notificationCount") }
                }
            }) {
                IconButton(onClick = { navController?.navigate(Screen.MyOrdersScreen.route) }) {
                    Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent
        )
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BannerSection(banners: List<Int>, modifier: Modifier = Modifier) {
    val pagerState = rememberPagerState(pageCount = { banners.size })

    LaunchedEffect(pagerState.pageCount) {
        if (pagerState.pageCount > 0) {
            while (true) {
                delay(3000L)
                val nextPage = (pagerState.currentPage + 1) % pagerState.pageCount
                try {
                    pagerState.animateScrollToPage(nextPage)
                } catch (e: Exception) {}
            }
        }
    }

    HorizontalPager(
        state = pagerState,
        modifier = modifier.fillMaxWidth(),
    ) { page ->
        Image(
            painter = painterResource(id = banners[page]),
            contentDescription = "Banner image ${page + 1}",
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp)),
            contentScale = ContentScale.FillWidth
        )
    }
}

@Composable
fun OfficialBrandSection(navController: NavController?, brands: List<Pair<String, Int>>) {
    var selectedBrandIndex by remember { mutableIntStateOf(0) }

    Column {
        Text("Official Brand", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            itemsIndexed(brands) { index, (name, imageRes) ->
                val isSelected = selectedBrandIndex == index
                val backgroundColor = if (isSelected) Color.Black else Color(0xFFF0EAE2)
                val imageTint = if (isSelected) Color.White else Color.Black

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(60.dp)
                        .clickable {
                            selectedBrandIndex = index
                            navController?.navigate(Screen.BrandProductsScreen.createRoute(name))
                         }
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(backgroundColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = imageRes),
                            contentDescription = name,
                            modifier = Modifier.padding(12.dp),
                            contentScale = ContentScale.Fit,
                            colorFilter = ColorFilter.tint(imageTint)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = name,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
fun ProductItem(modifier: Modifier = Modifier, product: Product) {
    Column(modifier = modifier) {
        AsyncImage(
            model = product.imageUrl,
            contentDescription = product.name,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White),
            contentScale = ContentScale.Fit,
            alignment = Alignment.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(product.name, style = MaterialTheme.typography.titleMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Star, contentDescription = "Rating", tint = Color(0xFFFFC107), modifier = Modifier.size(16.dp))
            Text(product.rating ?: "", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            Spacer(modifier = Modifier.weight(1f))
            Text(product.price, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun BottomNavBar(navController: NavController?) {
    var selectedItemIndex by remember { mutableIntStateOf(0) }
    val items = listOf(
        "Explorer" to Icons.Default.Explore,
        "Cart" to Icons.Default.ShoppingCart,
        "Category" to Icons.Default.Category,
        "Orders" to Icons.AutoMirrored.Filled.List,
        "Profile" to Icons.Default.Person
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .background(Color(0xFF212121), shape = RoundedCornerShape(20.dp))
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEachIndexed { index, (text, icon) ->
            val isSelected = selectedItemIndex == index
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .clickable { 
                        selectedItemIndex = index
                        when (text) {
                            "Cart" -> navController?.navigate(Screen.CartScreen.route)
                            "Category" -> navController?.navigate(Screen.CategoryScreen.route)
                            "Orders" -> navController?.navigate(Screen.MyOrdersScreen.route)
                            "Profile" -> navController?.navigate(Screen.ProfileScreen.route)
                        }
                    }
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = text,
                    tint = if (isSelected) Color.White else Color.Gray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = text,
                    color = if (isSelected) Color.White else Color.Gray,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen(cartViewModel = viewModel(), navController = null)
}
