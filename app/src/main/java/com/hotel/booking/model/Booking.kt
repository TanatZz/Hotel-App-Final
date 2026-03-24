package com.hotel.booking.model

data class Booking(
    val id: Int = 0,
    val userId: Int,
    val roomId: Int,
    val checkInDate: String,
    val checkOutDate: String,
    val totalNights: Int,
    val totalPrice: Double,
    val guestName: String,
    val guestPhone: String,
    val guestIdCard: String,
    val specialRequest: String = "",
    val status: String = STATUS_PENDING,
    val createdAt: String = "",
    // Joined fields
    val roomNumber: String = "",
    val roomType: String = "",
    val roomCategory: String = "",
    val roomPrice: Double = 0.0,
    val userName: String = ""
) {
    companion object {
        const val STATUS_PENDING = "pending"
        const val STATUS_CONFIRMED = "confirmed"
        const val STATUS_CANCELLED = "cancelled"
        const val STATUS_COMPLETED = "completed"
    }
}
