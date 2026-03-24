// User.kt
package com.hotel.booking.data.model

data class User(
    val id: Int = 0,
    val username: String,
    val password: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val role: String = ROLE_USER  // "user" or "admin"
) {
    companion object {
        const val ROLE_USER = "user"
        const val ROLE_ADMIN = "admin"
    }
}
