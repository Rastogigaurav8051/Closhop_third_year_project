package com.example.closhop.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.closhop.data.model.ForgotPasswordRequest
import com.example.closhop.data.model.LoginRequest
import com.example.closhop.data.model.LoginResponse
import com.example.closhop.data.model.SignupRequest
import com.example.closhop.data.model.User
import com.example.closhop.data.repository.auth.AuthRepository
import com.example.closhop.di.NetworkModule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val response: LoginResponse) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel : ViewModel() {

    private val authRepository = AuthRepository(NetworkModule.apiService)

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    fun login(email: String, password: String, context: Context) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val response = authRepository.login(LoginRequest(email, password))
                if (response.isSuccessful && response.body() != null) {
                    val loginResponse = response.body()!!
                    val user = loginResponse.user
                    val token = loginResponse.token
                    
                    SessionManager.saveAuthToken(context, token)
                    SessionManager.saveUserDetails(context, user)
                    SessionManager.login(context) 

                    _authState.value = AuthState.Success(loginResponse)
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Invalid credentials"
                    _authState.value = AuthState.Error(errorBody)
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error("An error occurred: ${e.message}")
            }
        }
    }

    fun signup(name: String, email: String, password: String, context: Context) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val signupResponse = authRepository.signup(SignupRequest(name, email, password))
                if (signupResponse.isSuccessful) {
                    login(email, password, context)
                } else {
                    val errorBody = signupResponse.errorBody()?.string() ?: "An unknown error occurred"
                    _authState.value = AuthState.Error(errorBody)
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error("An error occurred: ${e.message}")
            }
        }
    }

    fun forgotPassword(email: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val response = authRepository.forgotPassword(ForgotPasswordRequest(email))
                if (response.isSuccessful) {
                    _authState.value = AuthState.Success(LoginResponse("", User(0, "", "")))
                } else {
                    val errorBody = response.errorBody()?.string() ?: "An unknown error occurred"
                    _authState.value = AuthState.Error(errorBody)
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error("An error occurred: ${e.message}")
            }
        }
    }

    fun resetAuthState() {
        _authState.value = AuthState.Idle
    }
}
