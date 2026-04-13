package com.example.closhop.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.closhop.auth.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserProfile(val name: String, val email: String, val address: String)

class UserProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile = _userProfile.asStateFlow()

    init {
        loadUserProfile()
    }

    private fun loadUserProfile() {
        val name = SessionManager.getUserName(getApplication()) ?: "Guest"
        val email = SessionManager.getUserEmail(getApplication()) ?: ""
        val address = SessionManager.getAddress(getApplication()) ?: ""
        _userProfile.value = UserProfile(name, email, address)
    }
}
