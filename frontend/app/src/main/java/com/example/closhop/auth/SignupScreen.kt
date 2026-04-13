package com.example.closhop.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.closhop.R
import com.example.closhop.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignupScreen(navController: NavController, authViewModel: AuthViewModel = viewModel()) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rePassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // Validation states for visual feedback
    var nameError by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }
    var rePasswordError by remember { mutableStateOf(false) }

    val authState by authViewModel.authState.collectAsState()
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.background),
            contentDescription = "background",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Sign Up") },
                    navigationIcon = {
                        IconButton(onClick = { 
                            // Go to Login instead of popping back
                            navController.navigate(Screen.LoginScreen.route) {
                                popUpTo(Screen.SignupScreen.route) { inclusive = true }
                            }
                         }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { 
                        name = it
                        nameError = false
                    },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    isError = nameError
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { 
                        email = it
                        emailError = false
                    },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    isError = emailError
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { 
                        password = it
                        passwordError = false
                    },
                    label = { Text("Password") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    visualTransformation = PasswordVisualTransformation(),
                    isError = passwordError
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = rePassword,
                    onValueChange = { 
                        rePassword = it
                        rePasswordError = false
                    },
                    label = { Text("Re-enter Password") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    visualTransformation = PasswordVisualTransformation(),
                    isError = rePasswordError
                )
                Spacer(modifier = Modifier.height(16.dp))

                if (errorMessage != null) {
                    Text(text = errorMessage!!, color = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(8.dp))
                }

                when (authState) {
                    is AuthState.Loading -> {
                        CircularProgressIndicator()
                    }
                    is AuthState.Success -> {
                        LaunchedEffect(Unit) {
                            navController.navigate(Screen.HomeScreen.route) {
                                popUpTo(navController.graph.startDestinationId) { inclusive = true }
                            }
                            authViewModel.resetAuthState()
                        }
                    }
                    is AuthState.Error -> {
                        val error = (authState as AuthState.Error).message
                        Text(text = error, color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    else -> {}
                }

                Button(
                    onClick = { 
                        errorMessage = null
                        nameError = false
                        emailError = false
                        passwordError = false
                        rePasswordError = false

                        val emailPattern = android.util.Patterns.EMAIL_ADDRESS
                        val namePattern = "^[a-zA-Z\\s]*$".toRegex()

                        when {
                            name.isBlank() -> {
                                errorMessage = "Name is required."
                                nameError = true
                            }
                            name.length < 3 -> {
                                errorMessage = "Name must be at least 3 characters long."
                                nameError = true
                            }
                            !name.matches(namePattern) -> {
                                errorMessage = "Name should only contain letters."
                                nameError = true
                            }
                            email.isBlank() -> {
                                errorMessage = "Email is required."
                                emailError = true
                            }
                            !emailPattern.matcher(email).matches() -> {
                                errorMessage = "Please enter a valid email address."
                                emailError = true
                            }
                            password.isBlank() -> {
                                errorMessage = "Password is required."
                                passwordError = true
                            }
                            password.length < 6 -> {
                                errorMessage = "Password must be at least 6 characters."
                                passwordError = true
                            }
                            password != rePassword -> {
                                errorMessage = "Passwords do not match."
                                rePasswordError = true
                            }
                            else -> {
                                authViewModel.signup(name, email, password, context)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                    enabled = authState != AuthState.Loading
                ) {
                    Text(text = "Signup", color = Color.White)
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = { 
                    // Explicitly navigate to LoginScreen
                    navController.navigate(Screen.LoginScreen.route) {
                        popUpTo(Screen.SignupScreen.route) { inclusive = true }
                    }
                }) {
                    Text(text = "Already have an account? Login", color = Color.Black)
                }
            }
        }
    }
}
