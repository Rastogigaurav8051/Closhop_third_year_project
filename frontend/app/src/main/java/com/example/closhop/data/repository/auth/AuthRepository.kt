package com.example.closhop.data.repository.auth

import com.example.closhop.data.model.ForgotPasswordRequest
import com.example.closhop.data.model.LoginRequest
import com.example.closhop.data.model.ResetRequest
import com.example.closhop.data.model.SignupRequest
import com.example.closhop.data.model.User
import com.example.closhop.di.ApiService

class AuthRepository(private val apiService: ApiService) {

    suspend fun login(request: LoginRequest) = apiService.login(request)

    suspend fun signup(request: SignupRequest) = apiService.signup(request)

    suspend fun forgotPassword(request: ForgotPasswordRequest) = apiService.forgotPassword(request)

    suspend fun resetPassword(request: ResetRequest) = apiService.resetPassword(request)
    
    // Updated to pass userId to the API path
    suspend fun updateProfile(userId: Int, user: User) = apiService.updateProfile(userId, user)
}
