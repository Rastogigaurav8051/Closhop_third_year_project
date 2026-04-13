package com.example.closhop.splash

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.example.closhop.auth.SessionManager
import com.example.closhop.navigation.Screen
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        // You can add a delay here to show your app logo
        delay(1500)

        val destination = if (SessionManager.isLoggedIn(context)) {
            Screen.HomeScreen.route
        } else {
            Screen.LoginScreen.route
        }

        navController.navigate(destination) {
            // Remove the splash screen from the back stack
            popUpTo(Screen.SplashScreen.route) {
                inclusive = true
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // You can replace this with your app's logo
        CircularProgressIndicator()
    }
}
