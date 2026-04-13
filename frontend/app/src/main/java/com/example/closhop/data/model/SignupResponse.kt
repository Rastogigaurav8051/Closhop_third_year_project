package com.example.closhop.data.model

import com.squareup.moshi.Json

data class SignupResponse(val message: String, val user: User)

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val address: String? = null,
    @Json(name = "phone") val mobileNumber: String? = null,
    val state: String? = null,
    val city: String? = null,
    @Json(name = "pinCode") val pincode: String? = null
)
