package com.hotel.booking.ui.user

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.hotel.booking.database.DatabaseHelper
import com.hotel.booking.databinding.ActivityMyBookingsBinding
import com.hotel.booking.ui.shared.BookingAdapter
import com.hotel.booking.utils.SessionManager

class MyBookingsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMyBookingsBinding
    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyBookingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)
        session = SessionManager(this)

        supportActionBar?.title = "การจองของฉัน"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        loadBookings()
    }

    override fun onResume() {
        super.onResume()
        loadBookings()
    }

    private fun loadBookings() {
        val bookings = db.getBookingsByUserId(session.getUserId())
        if (bookings.isEmpty()) {
            binding.tvEmpty.visibility = View.VISIBLE
            binding.rvBookings.visibility = View.GONE
        } else {
            binding.tvEmpty.visibility = View.GONE
            binding.rvBookings.visibility = View.VISIBLE
            val adapter = BookingAdapter(bookings, isAdmin = false)
            binding.rvBookings.layoutManager = LinearLayoutManager(this)
            binding.rvBookings.adapter = adapter
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
