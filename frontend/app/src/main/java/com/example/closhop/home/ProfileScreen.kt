package com.example.closhop.home

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.closhop.R
import com.example.closhop.auth.SessionManager
import com.example.closhop.navigation.Screen

@Composable
fun ProfileScreen(navController: NavController, profileViewModel: ProfileViewModel = viewModel()) {
    val userProfile by profileViewModel.userProfile.collectAsState()
    val updateStatus by profileViewModel.updateStatus.collectAsState()
    val context = LocalContext.current
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showAddressDialog by remember { mutableStateOf(false) }
    var userAddress by remember { mutableStateOf(SessionManager.getAddress(context) ?: "") }
    var profileImageUri by remember { mutableStateOf(SessionManager.getProfileImageUri(context)) }

    val brandPink = Color(0xFFFF4081)

    LaunchedEffect(Unit) {
        profileViewModel.loadUserProfile()
    }

    LaunchedEffect(updateStatus) {
        updateStatus?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            if (it.contains("successfully")) {
                userAddress = SessionManager.getAddress(context) ?: ""
            }
            profileViewModel.clearUpdateStatus()
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                val uriString = it.toString()
                SessionManager.saveProfileImageUri(context, uriString)
                profileImageUri = uriString
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Scaffold { paddingValues -> 
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .background(Color(0xFFF2F2F2))
        ) {
            ProfileHeaderCard(
                userProfile = userProfile,
                profileImageUri = profileImageUri,
                onEditClick = { imagePickerLauncher.launch(arrayOf("image/*")) },
                onBackClick = { navController.popBackStack() }
            )
            AddressSection(
                address = userAddress,
                onAddClick = { showAddressDialog = true }
            )
            MyOrdersSection(navController)
            SupportAndLegals(navController)
            AccountActions(
                onLogoutClick = { showLogoutDialog = true },
                onDeleteClick = { showDeleteDialog = true }
            )
        }

        if (showAddressDialog) {
            var tempAddress by remember { mutableStateOf(SessionManager.getAddress(context)?.split("\n")?.getOrNull(0) ?: "") }
            var tempCity by remember { mutableStateOf(SessionManager.getCity(context) ?: "") }
            var tempState by remember { mutableStateOf(SessionManager.getState(context) ?: "") }
            var tempPinCode by remember { mutableStateOf(SessionManager.getPincode(context) ?: "") }
            var tempPhone by remember { mutableStateOf(SessionManager.getMobileNumber(context) ?: "") }
            
            var addressError by remember { mutableStateOf("") }
            var cityError by remember { mutableStateOf("") }
            var stateError by remember { mutableStateOf("") }
            var pinError by remember { mutableStateOf("") }
            var phoneError by remember { mutableStateOf("") }

            AlertDialog(
                onDismissRequest = { showAddressDialog = false },
                title = { Text("Update Address", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = tempAddress,
                            onValueChange = { 
                                tempAddress = it
                                addressError = if (it.isBlank()) "Required" 
                                              else if (it.isNotEmpty() && it[0].isDigit()) "Cannot start with a number" 
                                              else ""
                            },
                            label = { Text("Enter your address") },
                            modifier = Modifier.fillMaxWidth(),
                            isError = addressError.isNotEmpty(),
                            supportingText = { if(addressError.isNotEmpty()) Text(addressError, color = Color.Red) }
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = tempCity,
                                onValueChange = { 
                                    tempCity = it
                                    cityError = if (it.isBlank()) "Required"
                                               else if (!it.all { char -> char.isLetter() || char.isWhitespace() }) "Only letters allowed"
                                               else ""
                                },
                                label = { Text("City") },
                                modifier = Modifier.weight(1f),
                                isError = cityError.isNotEmpty(),
                                supportingText = { if(cityError.isNotEmpty()) Text(cityError, color = Color.Red, fontSize = 10.sp) }
                            )
                            OutlinedTextField(
                                value = tempState,
                                onValueChange = { 
                                    tempState = it
                                    stateError = if (it.isBlank()) "Required"
                                                else if (!it.all { char -> char.isLetter() || char.isWhitespace() }) "Only letters allowed"
                                                else ""
                                },
                                label = { Text("State") },
                                modifier = Modifier.weight(1f),
                                isError = stateError.isNotEmpty(),
                                supportingText = { if(stateError.isNotEmpty()) Text(stateError, color = Color.Red, fontSize = 10.sp) }
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = tempPinCode,
                                onValueChange = { 
                                    if (it.length <= 6 && it.all { char -> char.isDigit() }) {
                                        tempPinCode = it 
                                        pinError = if (it.length != 6) "Need 6 digits" else ""
                                    }
                                },
                                label = { Text("Pin Code") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                isError = pinError.isNotEmpty(),
                                supportingText = { if(pinError.isNotEmpty()) Text(pinError, color = Color.Red, fontSize = 10.sp) }
                            )
                            OutlinedTextField(
                                value = tempPhone,
                                onValueChange = { 
                                    if (it.length <= 10 && it.all { char -> char.isDigit() }) {
                                        tempPhone = it 
                                        phoneError = if (it.length != 10) "Need 10 digits" else ""
                                    }
                                },
                                label = { Text("Phone") },
                                modifier = Modifier.weight(1.2f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                isError = phoneError.isNotEmpty(),
                                supportingText = { if(phoneError.isNotEmpty()) Text(phoneError, color = Color.Red, fontSize = 10.sp) }
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            addressError = if (tempAddress.isBlank()) "Required" 
                                           else if (tempAddress.isNotEmpty() && tempAddress[0].isDigit()) "Cannot start with a number" 
                                           else ""
                            cityError = if (tempCity.isBlank()) "Required"
                                        else if (!tempCity.all { it.isLetter() || it.isWhitespace() }) "Only letters"
                                        else ""
                            stateError = if (tempState.isBlank()) "Required"
                                         else if (!tempState.all { it.isLetter() || it.isWhitespace() }) "Only letters"
                                         else ""
                            pinError = if (tempPinCode.length != 6) "Need 6 digits" else ""
                            phoneError = if (tempPhone.length != 10) "Need 10 digits" else ""

                            if (addressError.isEmpty() && cityError.isEmpty() && stateError.isEmpty() && pinError.isEmpty() && phoneError.isEmpty()) {
                                profileViewModel.updateAddress(
                                    address = tempAddress,
                                    city = tempCity,
                                    state = tempState,
                                    pincode = tempPinCode,
                                    phone = tempPhone
                                )
                                showAddressDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = brandPink)
                    ) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddressDialog = false }) {
                        Text("Cancel", color = Color.Gray)
                    }
                }
            )
        }

        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                title = { Text("Log Out") },
                text = { Text("Are you sure you want to log out?") },
                confirmButton = {
                    TextButton(
                        onClick = { 
                            showLogoutDialog = false
                            profileViewModel.logout() 
                            navController.navigate(Screen.LoginScreen.route) {
                                popUpTo(navController.graph.startDestinationId) { inclusive = true }
                            }
                        }
                    ) {
                        Text("Log Out", color = brandPink)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showLogoutDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Delete Account") },
                text = { Text("Are you sure you want to delete your account? This action cannot be undone.") },
                confirmButton = {
                    TextButton(
                        onClick = { 
                            showDeleteDialog = false
                            SessionManager.logout(context) 
                            navController.navigate(Screen.SignupScreen.route) {
                                popUpTo(navController.graph.startDestinationId) { inclusive = true }
                            }
                        }
                    ) {
                        Text("Delete", color = Color.Red)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun ProfileHeaderCard(
    userProfile: UserProfile?,
    profileImageUri: String?,
    onEditClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(Color(0xFFFF4081))
            .padding(24.dp)
    ) {
        Column(horizontalAlignment = Alignment.Start) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.White.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Profile",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    if (!profileImageUri.isNullOrEmpty()) {
                        AsyncImage(
                            model = profileImageUri,
                            contentDescription = "Profile Picture",
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop,
                            error = painterResource(id = R.drawable.men1_1)
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.men1_1),
                            contentDescription = "Default Profile Picture",
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier
                            .size(24.dp)
                            .background(Color.White, CircleShape)
                            .padding(4.dp)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = "Change Photo", tint = Color.Black, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Hello", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                    Text(userProfile?.name ?: "Guest", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(userProfile?.email ?: "No email found", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    Icons.Default.Edit, 
                    contentDescription = "Edit Profile", 
                    tint = Color.Black, 
                    modifier = Modifier.size(16.dp).clickable { onEditClick() }
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun AddressSection(address: String, onAddClick: () -> Unit) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("ADDRESS", style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            ProfileRow(
                icon = Icons.Default.LocationOn, 
                text = address.ifEmpty { "Add Address" },
                iconColor = Color.Black,
                onClick = onAddClick
            )
        }
    }
}

@Composable
fun MyOrdersSection(navController: NavController) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("MY ORDERS", style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            ProfileRow(
                icon = Icons.Default.ShoppingBasket, 
                text = "My Orders", 
                iconColor = Color.Black,
                onClick = { navController.navigate(Screen.MyOrdersScreen.route) }
            )
        }
    }
}

@Composable
fun SupportAndLegals(navController: NavController) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("SUPPORT & LEGALS", style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column {
                ProfileRow(
                    icon = Icons.Default.Shield, 
                    text = "Privacy Policy",
                    iconColor = Color.Black,
                    onClick = { navController.navigate(Screen.PrivacyPolicyScreen.route) }
                )
                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 16.dp))
                ProfileRow(
                    icon = Icons.Default.Description, 
                    text = "Terms & Condition",
                    iconColor = Color.Black,
                    onClick = { navController.navigate(Screen.TermsConditionScreen.route) }
                )
                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 16.dp))
                ProfileRow(
                    icon = Icons.Default.Call, 
                    text = "Contact Us",
                    iconColor = Color.Black,
                    onClick = { navController.navigate(Screen.ContactUsScreen.route) }
                )
            }
        }
    }
}

@Composable
fun AccountActions(onLogoutClick: () -> Unit, onDeleteClick: () -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        ProfileRow(
            icon = Icons.Default.Delete, 
            text = "Delete Account", 
            iconColor = Color.Black, 
            textColor = Color.Red,
            onClick = onDeleteClick
        )
        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 16.dp))
        ProfileRow(
            icon = Icons.AutoMirrored.Filled.Logout, 
            text = "Log out", 
            iconColor = Color.Black, 
            textColor = Color.Red, 
            onClick = onLogoutClick
        )
    }
}

@Composable
fun ProfileRow(
    icon: ImageVector, 
    text: String, 
    iconColor: Color = Color.Black, 
    textColor: Color = Color.Black,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = text, tint = iconColor, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = text, 
            style = MaterialTheme.typography.bodyLarge, 
            modifier = Modifier.weight(1f), 
            color = textColor,
            maxLines = 4 // Increased lines to show more info
        )
        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
    }
}
