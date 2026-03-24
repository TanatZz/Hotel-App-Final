package com.hotel.booking.ui.user

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.hotel.booking.database.DatabaseHelper
import com.hotel.booking.databinding.ActivityRoomDetailBinding
import com.hotel.booking.utils.DateUtils

class RoomDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRoomDetailBinding
    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRoomDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)
        val roomId = intent.getIntExtra("room_id", -1)
        val checkIn = intent.getStringExtra("check_in") ?: ""
        val checkOut = intent.getStringExtra("check_out") ?: ""

        supportActionBar?.title = "รายละเอียดห้อง"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val room = db.getRoomById(roomId) ?: run { finish(); return }
        val nights = DateUtils.calculateNights(checkIn, checkOut)
        val totalPrice = room.pricePerNight * nights

        binding.tvRoomNumber.text = "ห้อง ${room.roomNumber}"
        binding.tvRoomType.text = "${room.type} - ${room.category}"
        binding.tvCapacity.text = "รองรับ ${room.capacity} ท่าน"
        binding.tvPrice.text = "${DateUtils.formatPrice(room.pricePerNight)} / คืน"
        binding.tvDescription.text = room.description
        binding.tvAmenities.text = room.amenities
        binding.tvDateRange.text = "${DateUtils.toDisplayFormat(checkIn)} → ${DateUtils.toDisplayFormat(checkOut)}"
        binding.tvNights.text = "$nights คืน"
        binding.tvTotalPrice.text = DateUtils.formatPrice(totalPrice)

        binding.btnBook.setOnClickListener {
            val intent = Intent(this, BookingConfirmActivity::class.java).apply {
                putExtra("room_id", roomId)
                putExtra("check_in", checkIn)
                putExtra("check_out", checkOut)
            }
            startActivity(intent)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
