package com.hotel.booking.model

data class Room(
    val id: Int = 0,
    val roomNumber: String,
    val type: String,
    val category: String,
    val pricePerNight: Double,
    val capacity: Int,
    val description: String,
    val amenities: String
) {
    companion object {
        const val TYPE_SINGLE = "Single"
        const val TYPE_DOUBLE = "Double"
        const val TYPE_TWIN = "Twin"
        const val TYPE_SUITE = "Suite"

        const val CAT_STANDARD = "Standard"
        const val CAT_SUPERIOR = "Superior"
        const val CAT_DELUXE = "Deluxe"
        const val CAT_PREMIUM = "Premium"
    }
}
