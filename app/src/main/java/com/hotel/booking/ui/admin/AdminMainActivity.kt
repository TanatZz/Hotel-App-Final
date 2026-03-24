package com.hotel.booking.ui.admin

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.hotel.booking.database.DatabaseHelper
import com.hotel.booking.databinding.ActivityAdminMainBinding
import com.hotel.booking.utils.DateUtils
import com.hotel.booking.utils.SessionManager

class AdminMainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdminMainBinding
    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)
        session = SessionManager(this)

        binding.tvAdminName.text = "ยินดีต้อนรับ, ${session.getFullName()}"

        binding.btnManageRooms.setOnClickListener {
            startActivity(Intent(this, ManageRoomsActivity::class.java))
        }
        binding.btnAllBookings.setOnClickListener {
            startActivity(Intent(this, AllBookingsActivity::class.java))
        }
        binding.btnLogout.setOnClickListener {
            session.clearSession()
            val intent = Intent(this, com.hotel.booking.ui.auth.LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        loadDashboard()
    }

    private fun loadDashboard() {
        val stats = db.getDashboardStats()
        binding.tvTotalRooms.text = "${stats["totalRooms"] ?: 0}"
        binding.tvTotalBookings.text = "${stats["totalBookings"] ?: 0}"
        binding.tvConfirmedBookings.text = "${stats["confirmedBookings"] ?: 0}"
        binding.tvPendingBookings.text = "${stats["pendingBookings"] ?: 0}"
        binding.tvTotalRevenue.text = DateUtils.formatPrice((stats["totalRevenue"] as? Double) ?: 0.0)
        binding.tvTotalUsers.text = "${stats["totalUsers"] ?: 0}"
    }
}
