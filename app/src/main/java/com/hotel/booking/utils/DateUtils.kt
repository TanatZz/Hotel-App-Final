package com.hotel.booking.utils

import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

object DateUtils {
    const val DB_FORMAT = "yyyy-MM-dd"
    const val DISPLAY_FORMAT = "dd/MM/yyyy"
    const val DISPLAY_FORMAT_FULL = "dd MMMM yyyy"

    fun toDbFormat(displayDate: String): String {
        return try {
            val df = SimpleDateFormat(DISPLAY_FORMAT, Locale("th", "TH"))
            val date = df.parse(displayDate) ?: return displayDate
            SimpleDateFormat(DB_FORMAT, Locale.getDefault()).format(date)
        } catch (e: Exception) {
            displayDate
        }
    }

    fun toDisplayFormat(dbDate: String): String {
        return try {
            val df = SimpleDateFormat(DB_FORMAT, Locale.getDefault())
            val date = df.parse(dbDate) ?: return dbDate
            SimpleDateFormat(DISPLAY_FORMAT, Locale("th", "TH")).format(date)
        } catch (e: Exception) {
            dbDate
        }
    }

    fun toDisplayFormatFull(dbDate: String): String {
        return try {
            val df = SimpleDateFormat(DB_FORMAT, Locale.getDefault())
            val date = df.parse(dbDate) ?: return dbDate
            val locale = Locale("th", "TH")
            SimpleDateFormat(DISPLAY_FORMAT_FULL, locale).format(date)
        } catch (e: Exception) {
            dbDate
        }
    }

    fun calculateNights(checkIn: String, checkOut: String): Int {
        return try {
            val df = SimpleDateFormat(DB_FORMAT, Locale.getDefault())
            val inDate = df.parse(checkIn) ?: return 0
            val outDate = df.parse(checkOut) ?: return 0
            val diff = outDate.time - inDate.time
            TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS).toInt()
        } catch (e: Exception) {
            0
        }
    }

    fun getTodayDbFormat(): String {
        return SimpleDateFormat(DB_FORMAT, Locale.getDefault()).format(Date())
    }

    fun formatPrice(price: Double): String {
        return String.format("%,.0f บาท", price)
    }

    fun isValidDateRange(checkIn: String, checkOut: String): Boolean {
        return try {
            val df = SimpleDateFormat(DB_FORMAT, Locale.getDefault())
            val inDate = df.parse(checkIn) ?: return false
            val outDate = df.parse(checkOut) ?: return false
            outDate.after(inDate)
        } catch (e: Exception) {
            false
        }
    }

    fun isDateNotPast(date: String): Boolean {
        return try {
            val df = SimpleDateFormat(DB_FORMAT, Locale.getDefault())
            val d = df.parse(date) ?: return false
            val today = df.parse(getTodayDbFormat()) ?: return false
            !d.before(today)
        } catch (e: Exception) {
            false
        }
    }

    fun getCurrentDateTime(): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
    }
}
