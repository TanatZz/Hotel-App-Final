package com.hotel.booking.utils

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("hotel_session", Context.MODE_PRIVATE)

    companion object {
        const val KEY_USER_ID = "user_id"
        const val KEY_USERNAME = "username"
        const val KEY_FULL_NAME = "full_name"
        const val KEY_ROLE = "role"
        const val KEY_IS_LOGGED_IN = "is_logged_in"
    }

    fun saveSession(userId: Int, username: String, fullName: String, role: String) {
        prefs.edit().apply {
            putInt(KEY_USER_ID, userId)
            putString(KEY_USERNAME, username)
            putString(KEY_FULL_NAME, fullName)
            putString(KEY_ROLE, role)
            putBoolean(KEY_IS_LOGGED_IN, true)
            apply()
        }
    }

    fun isLoggedIn() = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    fun getUserId() = prefs.getInt(KEY_USER_ID, -1)
    fun getUsername() = prefs.getString(KEY_USERNAME, "") ?: ""
    fun getFullName() = prefs.getString(KEY_FULL_NAME, "") ?: ""
    fun getRole() = prefs.getString(KEY_ROLE, "user") ?: "user"
    fun isAdmin() = getRole() == "admin"

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
