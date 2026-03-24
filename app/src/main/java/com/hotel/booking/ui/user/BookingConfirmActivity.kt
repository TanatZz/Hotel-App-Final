package com.hotel.booking.ui.user

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.hotel.booking.database.DatabaseHelper
import com.hotel.booking.databinding.ActivityBookingConfirmBinding
import com.hotel.booking.model.Booking
import com.hotel.booking.utils.DateUtils
import com.hotel.booking.utils.SessionManager

class BookingConfirmActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBookingConfirmBinding
    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBookingConfirmBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)
        session = SessionManager(this)

        val roomId = intent.getIntExtra("room_id", -1)
        val checkIn = intent.getStringExtra("check_in") ?: ""
        val checkOut = intent.getStringExtra("check_out") ?: ""

        supportActionBar?.title = "ยืนยันการจอง"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val room = db.getRoomById(roomId) ?: run { finish(); return }
        val nights = DateUtils.calculateNights(checkIn, checkOut)
        val totalPrice = room.pricePerNight * nights

        // Pre-fill summary
        binding.tvSummaryRoom.text = "ห้อง ${room.roomNumber} (${room.type} - ${room.category})"
        binding.tvSummaryDates.text = "${DateUtils.toDisplayFormat(checkIn)} → ${DateUtils.toDisplayFormat(checkOut)}"
        binding.tvSummaryNights.text = "$nights คืน"
        binding.tvSummaryPrice.text = "${DateUtils.formatPrice(room.pricePerNight)} x $nights = ${DateUtils.formatPrice(totalPrice)}"

        // Pre-fill with logged-in user name
        binding.etGuestName.setText(session.getFullName())

        binding.btnConfirmBooking.setOnClickListener {
            val guestName = binding.etGuestName.text.toString().trim()
            val guestPhone = binding.etGuestPhone.text.toString().trim()
            val guestIdCard = binding.etGuestIdCard.text.toString().trim()
            val specialRequest = binding.etSpecialRequest.text.toString().trim()

            if (guestName.isEmpty() || guestPhone.isEmpty() || guestIdCard.isEmpty()) {
                Toast.makeText(this, "กรุณากรอกข้อมูลผู้เข้าพักให้ครบ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (guestIdCard.length != 13) {
                Toast.makeText(this, "เลขบัตรประชาชนต้องมี 13 หลัก", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Double-check availability before booking
            val available = db.getAvailableRooms(checkIn, checkOut)
            if (available.none { it.id == roomId }) {
                Toast.makeText(this, "ขออภัย ห้องนี้ถูกจองแล้วในช่วงเวลาดังกล่าว", Toast.LENGTH_LONG).show()
                finish()
                return@setOnClickListener
            }

            AlertDialog.Builder(this)
                .setTitle("ยืนยันการจอง")
                .setMessage("ต้องการจองห้อง ${room.roomNumber} ใช่หรือไม่?\nยอดรวม: ${DateUtils.formatPrice(totalPrice)}")
                .setPositiveButton("ยืนยัน") { _, _ ->
                    val booking = Booking(
                        userId = session.getUserId(),
                        roomId = roomId,
                        checkInDate = checkIn,
                        checkOutDate = checkOut,
                        totalNights = nights,
                        totalPrice = totalPrice,
                        guestName = guestName,
                        guestPhone = guestPhone,
                        guestIdCard = guestIdCard,
                        specialRequest = specialRequest,
                        status = Booking.STATUS_PENDING,
                        createdAt = DateUtils.getCurrentDateTime()
                    )
                    val result = db.insertBooking(booking)
                    if (result > 0) {
                        Toast.makeText(this, "จองห้องสำเร็จ! รอการยืนยันจากเจ้าหน้าที่", Toast.LENGTH_LONG).show()
                        val intent = Intent(this, MyBookingsActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this, "เกิดข้อผิดพลาด กรุณาลองใหม่", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("ยกเลิก", null)
                .show()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
