package com.example.closhop.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.closhop.auth.SessionManager
import com.example.closhop.data.model.User
import com.example.closhop.data.repository.auth.AuthRepository
import com.example.closhop.di.NetworkModule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepository = AuthRepository(NetworkModule.apiService)
    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile = _userProfile.asStateFlow()

    private val _updateStatus = MutableStateFlow<String?>(null)
    val updateStatus = _updateStatus.asStateFlow()

    init {
        loadUserProfile()
    }

    fun loadUserProfile() {
        val name = SessionManager.getUserName(getApplication())
        val email = SessionManager.getUserEmail(getApplication())
        val address = SessionManager.getAddress(getApplication()) ?: ""
        
        if (name != null && email != null) {
            _userProfile.value = UserProfile(name, email, address)
        } else {
            _userProfile.value = UserProfile(name ?: "Unknown User", email ?: "No email found", address)
        }
    }

    fun updateAddress(address: String, city: String, state: String, pincode: String, phone: String) {
        viewModelScope.launch {
            val context = getApplication<Application>().applicationContext
            val userId = SessionManager.getUserId(context)
            val name = SessionManager.getUserName(context) ?: ""
            val email = SessionManager.getUserEmail(context) ?: ""

            val updatedUser = User(
                id = userId,
                name = name,
                email = email,
                address = address,
                city = city,
                state = state,
                pincode = pincode,
                mobileNumber = phone
            )

            try {
                // Pass both userId (for the URL path) and updatedUser (for the request body)
                val response = authRepository.updateProfile(userId, updatedUser)
                if (response.isSuccessful) {
                    // Local save
                    SessionManager.saveUserAddressDetails(context, address, city, state, pincode, phone)
                    val fullAddress = "$address\n$city, $state\npincode $pincode\n$phone"
                    SessionManager.saveAddress(context, fullAddress)
                    
                    loadUserProfile()
                    _updateStatus.value = "Address updated successfully"
                } else {
                    _updateStatus.value = "Failed to update address on server"
                }
            } catch (e: Exception) {
                _updateStatus.value = "Error: ${e.message}"
            }
        }
    }

    fun logout() {
        SessionManager.logout(getApplication())
    }
    
    fun clearUpdateStatus() {
        _updateStatus.value = null
    }
}
