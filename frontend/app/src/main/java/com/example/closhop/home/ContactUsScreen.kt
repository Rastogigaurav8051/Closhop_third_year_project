package com.example.closhop.home

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.telephony.SmsManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.closhop.auth.SessionManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactUsScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    val brandOrange = Color(0xFFFFA500)
    val lightPeach = Color(0xFFFFF8E1)

    // SMS Permission Launcher
    val smsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            sendSmsAuto(context, "8051544657", "Subject: $subject\nMessage: $message")
            subject = ""
            message = ""
            scope.launch { snackbarHostState.showSnackbar("Message sent successfully") }
        } else {
            scope.launch { snackbarHostState.showSnackbar("SMS Permission Denied") }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Contact Us", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = brandOrange)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFFDFDFD))
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Contact Cards
            ContactCard(
                icon = Icons.Default.Email,
                title = "Email Us",
                subtitle = "support@closhop.com",
                brandColor = brandOrange,
                cardColor = lightPeach,
                onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:support@closhop.com")
                    }
                    context.startActivity(intent)
                }
            )

            ContactCard(
                icon = Icons.Default.Call,
                title = "Call Us",
                subtitle = "+91 8051544657",
                brandColor = brandOrange,
                cardColor = lightPeach,
                onClick = {
                    val intent = Intent(Intent.ACTION_DIAL).apply {
                        data = Uri.parse("tel:+918051544657")
                    }
                    context.startActivity(intent)
                }
            )

            ContactCard(
                icon = Icons.Default.Chat,
                title = "WhatsApp",
                subtitle = "+91 8051544657",
                brandColor = brandOrange,
                cardColor = lightPeach,
                onClick = {
                    val url = "https://api.whatsapp.com/send?phone=918051544657"
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        data = Uri.parse(url)
                    }
                    context.startActivity(intent)
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Message Form Section
            Text(
                text = "Send us a Message",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.Black
            )

            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                placeholder = { Text("Subject") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = brandOrange,
                    unfocusedBorderColor = Color.LightGray,
                    unfocusedContainerColor = lightPeach,
                    focusedContainerColor = lightPeach
                )
            )

            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                placeholder = { Text("Your Message") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = brandOrange,
                    unfocusedBorderColor = Color.LightGray,
                    unfocusedContainerColor = lightPeach,
                    focusedContainerColor = lightPeach
                )
            )

            Button(
                onClick = { 
                    if (subject.isNotBlank() && message.isNotBlank()) {
                        val hasPermission = ContextCompat.checkSelfPermission(
                            context, Manifest.permission.SEND_SMS
                        ) == PackageManager.PERMISSION_GRANTED

                        if (hasPermission) {
                            sendSmsAuto(context, "8051544657", "Subject: $subject\nMessage: $message")
                            SessionManager.saveContactMessage(context, subject, message)
                            subject = ""
                            message = ""
                            scope.launch { snackbarHostState.showSnackbar("Message sent!") }
                        } else {
                            smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
                        }
                    } else {
                        scope.launch { snackbarHostState.showSnackbar("Please fill all fields") }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = brandOrange),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Send Message", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

private fun sendSmsAuto(context: android.content.Context, phoneNumber: String, message: String) {
    try {
        val smsManager: SmsManager = context.getSystemService(SmsManager::class.java)
        smsManager.sendTextMessage(phoneNumber, null, message, null, null)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

@Composable
fun ContactCard(
    icon: ImageVector, 
    title: String, 
    subtitle: String, 
    brandColor: Color,
    cardColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = brandColor, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                Text(text = subtitle, fontSize = 14.sp, color = Color.DarkGray)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
        }
    }
}
