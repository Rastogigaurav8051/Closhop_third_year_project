package com.example.closhop.auth

import android.content.Context
import android.content.SharedPreferences
import com.example.closhop.data.model.User

object SessionManager {

    private const val PREF_NAME = "CloShopSessionPref"
    private const val KEY_IS_LOGGED_IN = "isLoggedIn"
    private const val KEY_AUTH_TOKEN = "authToken"
    private const val KEY_USER_ID = "userId"
    private const val KEY_USER_NAME = "userName"
    private const val KEY_USER_EMAIL = "userEmail"
    private const val KEY_USER_ADDRESS = "userAddress"
    private const val KEY_USER_MOBILE = "userMobile"
    private const val KEY_USER_STATE = "userState"
    private const val KEY_USER_CITY = "userCity"
    private const val KEY_USER_PINCODE = "userPincode"
    private const val KEY_USER_IMAGE_URI = "userImageUri"
    private const val KEY_LAST_MESSAGE_SUBJECT = "lastMessageSubject"
    private const val KEY_LAST_MESSAGE_BODY = "lastMessageBody"

    private fun getPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun isLoggedIn(context: Context): Boolean {
        return getPreferences(context).getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun saveAuthToken(context: Context, token: String) {
        getPreferences(context).edit().putString(KEY_AUTH_TOKEN, token).apply()
    }

    fun getAuthToken(context: Context): String? {
        return getPreferences(context).getString(KEY_AUTH_TOKEN, null)
    }

    fun saveUserDetails(context: Context, user: User) {
        val editor = getPreferences(context).edit()
        editor.putInt(KEY_USER_ID, user.id)
        editor.putString(KEY_USER_NAME, user.name)
        editor.putString(KEY_USER_EMAIL, user.email)
        user.address?.let { editor.putString(KEY_USER_ADDRESS, it) }
        user.mobileNumber?.let { editor.putString(KEY_USER_MOBILE, it) }
        user.state?.let { editor.putString(KEY_USER_STATE, it) }
        user.city?.let { editor.putString(KEY_USER_CITY, it) }
        user.pincode?.let { editor.putString(KEY_USER_PINCODE, it) }
        editor.apply()
    }

    fun saveUserAddressDetails(context: Context, address: String, city: String, state: String, pincode: String, mobile: String) {
        val editor = getPreferences(context).edit()
        editor.putString(KEY_USER_ADDRESS, address)
        editor.putString(KEY_USER_CITY, city)
        editor.putString(KEY_USER_STATE, state)
        editor.putString(KEY_USER_PINCODE, pincode)
        editor.putString(KEY_USER_MOBILE, mobile)
        editor.apply()
    }

    fun saveAddress(context: Context, address: String) {
        getPreferences(context).edit().putString(KEY_USER_ADDRESS, address).apply()
    }

    fun getUserId(context: Context): Int {
        return getPreferences(context).getInt(KEY_USER_ID, -1)
    }

    fun getUserName(context: Context): String? {
        return getPreferences(context).getString(KEY_USER_NAME, null)
    }

    fun getUserEmail(context: Context): String? {
        return getPreferences(context).getString(KEY_USER_EMAIL, null)
    }

    fun getAddress(context: Context): String? {
        return getPreferences(context).getString(KEY_USER_ADDRESS, null)
    }

    fun getMobileNumber(context: Context): String? {
        return getPreferences(context).getString(KEY_USER_MOBILE, null)
    }

    fun getState(context: Context): String? {
        return getPreferences(context).getString(KEY_USER_STATE, null)
    }

    fun getCity(context: Context): String? {
        return getPreferences(context).getString(KEY_USER_CITY, null)
    }

    fun getPincode(context: Context): String? {
        return getPreferences(context).getString(KEY_USER_PINCODE, null)
    }

    fun saveProfileImageUri(context: Context, uri: String) {
        getPreferences(context).edit().putString(KEY_USER_IMAGE_URI, uri).apply()
    }

    fun getProfileImageUri(context: Context): String? {
        return getPreferences(context).getString(KEY_USER_IMAGE_URI, null)
    }

    fun saveContactMessage(context: Context, subject: String, message: String) {
        val editor = getPreferences(context).edit()
        editor.putString(KEY_LAST_MESSAGE_SUBJECT, subject)
        editor.putString(KEY_LAST_MESSAGE_BODY, message)
        editor.apply()
    }
    
    fun login(context: Context) {
        getPreferences(context).edit().putBoolean(KEY_IS_LOGGED_IN, true).commit()
    }

    fun logout(context: Context) {
        val editor = getPreferences(context).edit()
        editor.clear()
        editor.commit()
    }
}
