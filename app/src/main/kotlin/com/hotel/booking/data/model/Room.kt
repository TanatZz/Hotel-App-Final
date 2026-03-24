// Room.kt
package com.hotel.booking.data.model

data class Room(
    val id: Int = 0,
    val roomNumber: String,
    val roomType: String,       // SINGLE, DOUBLE, SUITE, DELUXE, STANDARD
    val roomLevel: String,      // STANDARD, SUPERIOR, DELUXE, SUITE
    val pricePerNight: Double,
    val maxGuests: Int,
    val description: String,
    val amenities: String,      // comma-separated: "WiFi,TV,AC,Minibar"
    val imageUrl: String = "",
    val isActive: Boolean = true
) {
    companion object {
        // Room Types
        const val TYPE_SINGLE = "Single"
        const val TYPE_DOUBLE = "Double"
        const val TYPE_TWIN = "Twin"
        const val TYPE_SUITE = "Suite"
        const val TYPE_FAMILY = "Family"

        // Room Levels
        const val LEVEL_STANDARD = "Standard"
        const val LEVEL_SUPERIOR = "Superior"
        const val LEVEL_DELUXE = "Deluxe"
        const val LEVEL_SUITE = "Suite"

        fun getAllTypes() = listOf(TYPE_SINGLE, TYPE_DOUBLE, TYPE_TWIN, TYPE_SUITE, TYPE_FAMILY)
        fun getAllLevels() = listOf(LEVEL_STANDARD, LEVEL_SUPERIOR, LEVEL_DELUXE, LEVEL_SUITE)
    }

    fun getAmenitiesList(): List<String> = amenities.split(",").filter { it.isNotEmpty() }

    fun getTypeIcon(): String = when(roomType) {
        TYPE_SINGLE -> "🛏️"
        TYPE_DOUBLE -> "🛏️🛏️"
        TYPE_TWIN -> "🛌🛌"
        TYPE_SUITE -> "👑"
        TYPE_FAMILY -> "👨‍👩‍👧‍👦"
        else -> "🏨"
    }

    fun getLevelColor(): Int = when(roomLevel) {
        LEVEL_STANDARD -> android.graphics.Color.parseColor("#4CAF50")
        LEVEL_SUPERIOR -> android.graphics.Color.parseColor("#2196F3")
        LEVEL_DELUXE -> android.graphics.Color.parseColor("#9C27B0")
        LEVEL_SUITE -> android.graphics.Color.parseColor("#FF9800")
        else -> android.graphics.Color.parseColor("#607D8B")
    }
}
