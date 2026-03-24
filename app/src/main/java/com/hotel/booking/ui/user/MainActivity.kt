package com.hotel.booking.ui.user

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.hotel.booking.databinding.ActivityMainBinding
import com.hotel.booking.utils.DateUtils
import com.hotel.booking.utils.SessionManager
import java.util.*

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var session: SessionManager

    private var checkInDate = ""
    private var checkOutDate = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)
        binding.tvWelcome.text = "สวัสดี, ${session.getFullName()}"

        binding.btnCheckIn.setOnClickListener { showDatePicker(true) }
        binding.btnCheckOut.setOnClickListener { showDatePicker(false) }

        binding.btnSearch.setOnClickListener {
            if (checkInDate.isEmpty() || checkOutDate.isEmpty()) {
                Toast.makeText(this, "กรุณาเลือกวันเช็คอินและเช็คเอาท์", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!DateUtils.isValidDateRange(checkInDate, checkOutDate)) {
                Toast.makeText(this, "วันเช็คเอาท์ต้องหลังวันเช็คอิน", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!DateUtils.isDateNotPast(checkInDate)) {
                Toast.makeText(this, "ไม่สามารถจองวันที่ผ่านมาแล้วได้", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val intent = Intent(this, RoomListActivity::class.java).apply {
                putExtra("check_in", checkInDate)
                putExtra("check_out", checkOutDate)
            }
            startActivity(intent)
        }

        binding.btnMyBookings.setOnClickListener {
            startActivity(Intent(this, MyBookingsActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            session.clearSession()
            val intent = Intent(this, com.hotel.booking.ui.auth.LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    private fun showDatePicker(isCheckIn: Boolean) {
        val cal = Calendar.getInstance()
        val dialog = DatePickerDialog(
            this,
            { _, year, month, day ->
                val date = String.format("%04d-%02d-%02d", year, month + 1, day)
                val display = String.format("%02d/%02d/%04d", day, month + 1, year)
                if (isCheckIn) {
                    checkInDate = date
                    binding.btnCheckIn.text = "เช็คอิน: $display"
                } else {
                    checkOutDate = date
                    binding.btnCheckOut.text = "เช็คเอาท์: $display"
                }
                updateNightsSummary()
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
        dialog.datePicker.minDate = System.currentTimeMillis() - 1000
        dialog.show()
    }

    private fun updateNightsSummary() {
        if (checkInDate.isNotEmpty() && checkOutDate.isNotEmpty()) {
            val nights = DateUtils.calculateNights(checkInDate, checkOutDate)
            if (nights > 0) {
                binding.tvNightsSummary.text = "รวม $nights คืน"
            }
        }
    }
}
