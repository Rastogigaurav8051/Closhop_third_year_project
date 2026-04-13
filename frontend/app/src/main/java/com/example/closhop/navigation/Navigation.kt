package com.example.closhop.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.closhop.auth.AuthViewModel
import com.example.closhop.auth.ForgotPasswordScreen
import com.example.closhop.auth.LoginScreen
import com.example.closhop.auth.SignupScreen
import com.example.closhop.home.*
import com.example.closhop.order.OrderScreen
import com.example.closhop.order.OrderViewModel
import com.example.closhop.search.SearchScreen
import com.example.closhop.search.SearchViewModel
import com.example.closhop.splash.SplashScreen

sealed class Screen(val route: String) {
    object SplashScreen : Screen("splash_screen")
    object LoginScreen : Screen("login_screen")
    object SignupScreen : Screen("signup_screen")
    object ForgotPasswordScreen : Screen("forgot_password_screen")
    object HomeScreen : Screen("home_screen")
    object SearchScreen : Screen("search_screen")
    object BrandProductsScreen : Screen("brand_products_screen/{brandName}") {
        fun createRoute(brandName: String) = "brand_products_screen/$brandName"
    }
    object ProductDetailScreen : Screen("product_detail_screen/{productId}") {
        fun createRoute(productId: String) = "product_detail_screen/$productId"
    }
    object CartScreen : Screen("cart_screen")
    object CategoryScreen : Screen("category_screen")
    object ProfileScreen : Screen("profile_screen")
    object MyOrdersScreen : Screen("my_orders_screen")
    object PrivacyPolicyScreen : Screen("privacy_policy_screen")
    object TermsConditionScreen : Screen("terms_condition_screen")
    object ContactUsScreen : Screen("contact_us_screen")
    object ChatScreen : Screen("chat_screen") // Added ChatScreen
}

@Composable
fun Navigation(startDestination: String? = null) {
    val navController = rememberNavController()
    val cartViewModel: CartViewModel = viewModel()
    val authViewModel: AuthViewModel = viewModel()

    val finalStartDestination = startDestination ?: Screen.SplashScreen.route

    NavHost(navController = navController, startDestination = finalStartDestination) {
        composable(Screen.SplashScreen.route) {
            SplashScreen(navController = navController)
        }
        composable(Screen.LoginScreen.route) {
            LoginScreen(navController = navController, authViewModel = authViewModel)
        }
        composable(Screen.SignupScreen.route) {
            SignupScreen(navController = navController, authViewModel = authViewModel)
        }
        composable(Screen.ForgotPasswordScreen.route) {
            ForgotPasswordScreen(navController = navController, authViewModel = authViewModel)
        }
        composable(Screen.HomeScreen.route) {
            HomeScreen(navController = navController, cartViewModel = cartViewModel)
        }
        composable(Screen.SearchScreen.route) {
            val searchViewModel: SearchViewModel = viewModel()
            SearchScreen(navController = navController, searchViewModel = searchViewModel)
        }
        composable(
            route = Screen.BrandProductsScreen.route,
            arguments = listOf(navArgument("brandName") { type = NavType.StringType })
        ) { backStackEntry ->
            BrandProductsScreen(
                brandName = backStackEntry.arguments?.getString("brandName"),
                navController = navController
            )
        }
        composable(
            route = Screen.ProductDetailScreen.route,
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { backStackEntry ->
            val productDetailViewModel: ProductDetailViewModel = viewModel(viewModelStoreOwner = backStackEntry)
            ProductDetailScreen(
                navController = navController,
                cartViewModel = cartViewModel,
                productDetailViewModel = productDetailViewModel
            )
        }
        composable(Screen.CartScreen.route) {
            CartScreen(navController = navController, cartViewModel = cartViewModel)
        }
        composable(Screen.CategoryScreen.route) {
            CategoryScreen(navController = navController)
        }
        composable(Screen.ProfileScreen.route) {
            ProfileScreen(navController = navController)
        }
        composable(Screen.MyOrdersScreen.route) {
            val orderViewModel: OrderViewModel = viewModel()
            OrderScreen(navController = navController, orderViewModel = orderViewModel)
        }
        composable(Screen.PrivacyPolicyScreen.route) {
            PrivacyPolicyScreen(navController = navController)
        }
        composable(Screen.TermsConditionScreen.route) {
            TermsConditionScreen(navController = navController)
        }
        composable(Screen.ContactUsScreen.route) {
            ContactUsScreen(navController = navController)
        }
        composable(Screen.ChatScreen.route) { // Added Composable for Chat
            ChatScreen(navController = navController)
        }
    }
}
