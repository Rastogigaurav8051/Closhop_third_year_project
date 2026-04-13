package com.example.closhop

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.example.closhop.navigation.Navigation
import com.example.closhop.ui.theme.CloshopTheme
import com.example.closhop.utils.PermissionManager

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Permission is granted. You can now show notifications.
        } else {
            // Explain to the user that the feature is unavailable because the
            // feature requires a permission that the user has denied.
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        PermissionManager.requestNotificationPermission(this, requestPermissionLauncher)

        val startDestination = intent.getStringExtra("NAVIGATE_TO")

        enableEdgeToEdge()
        setContent {
            CloshopTheme {
                Navigation(startDestination = startDestination)
            }
        }
    }
    
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val startDestination = intent.getStringExtra("NAVIGATE_TO")
        setContent {
             CloshopTheme {
                Navigation(startDestination = startDestination)
            }
        }
    }
}
