package com.hotel.booking.ui.admin

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.hotel.booking.database.DatabaseHelper
import com.hotel.booking.databinding.ActivityAllBookingsBinding
import com.hotel.booking.model.Booking
import com.hotel.booking.ui.shared.BookingAdapter

class AllBookingsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAllBookingsBinding
    private lateinit var db: DatabaseHelper
    private var allBookings = listOf<Booking>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAllBookingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)

        supportActionBar?.title = "การจองทั้งหมด"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupFilter()
        loadBookings()
    }

    override fun onResume() {
        super.onResume()
        loadBookings()
    }

    private fun setupFilter() {
        val statuses = listOf("ทั้งหมด", "รอยืนยัน", "ยืนยันแล้ว", "ยกเลิก", "เสร็จสิ้น")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, statuses)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerStatus.adapter = adapter
        binding.spinnerStatus.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) { applyFilter(pos) }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }
    }

    private fun loadBookings() {
        allBookings = db.getAllBookings()
        applyFilter(binding.spinnerStatus.selectedItemPosition)
    }

    private fun applyFilter(pos: Int) {
        val filtered = when (pos) {
            1 -> allBookings.filter { it.status == Booking.STATUS_PENDING }
            2 -> allBookings.filter { it.status == Booking.STATUS_CONFIRMED }
            3 -> allBookings.filter { it.status == Booking.STATUS_CANCELLED }
            4 -> allBookings.filter { it.status == Booking.STATUS_COMPLETED }
            else -> allBookings
        }
        binding.tvCount.text = "พบ ${filtered.size} รายการ"
        binding.tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        binding.rvBookings.visibility = if (filtered.isEmpty()) View.GONE else View.VISIBLE

        val bookingAdapter = BookingAdapter(filtered, isAdmin = true) { booking, newStatus ->
            val label = when (newStatus) {
                Booking.STATUS_CONFIRMED -> "ยืนยัน"
                Booking.STATUS_CANCELLED -> "ยกเลิก"
                else -> newStatus
            }
            AlertDialog.Builder(this)
                .setTitle("$label การจอง #${booking.id}")
                .setMessage("ต้องการ${label}การจองนี้ใช่หรือไม่?")
                .setPositiveButton("ยืนยัน") { _, _ ->
                    db.updateBookingStatus(booking.id, newStatus)
                    Toast.makeText(this, "${label}การจองสำเร็จ", Toast.LENGTH_SHORT).show()
                    loadBookings()
                }
                .setNegativeButton("ยกเลิก", null)
                .show()
        }
        binding.rvBookings.layoutManager = LinearLayoutManager(this)
        binding.rvBookings.adapter = bookingAdapter
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
