package com.hotel.booking.ui.admin

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.hotel.booking.database.DatabaseHelper
import com.hotel.booking.databinding.ActivityManageRoomsBinding
import com.hotel.booking.ui.shared.RoomAdapter

class ManageRoomsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityManageRoomsBinding
    private lateinit var db: DatabaseHelper
    private lateinit var adapter: RoomAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManageRoomsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)

        supportActionBar?.title = "จัดการห้องพัก"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        adapter = RoomAdapter(emptyList()) { room ->
            AlertDialog.Builder(this)
                .setTitle("ห้อง ${room.roomNumber}")
                .setItems(arrayOf("แก้ไขห้อง", "ลบห้อง")) { _, which ->
                    when (which) {
                        0 -> {
                            val intent = Intent(this, AddEditRoomActivity::class.java)
                            intent.putExtra("room_id", room.id)
                            startActivity(intent)
                        }
                        1 -> {
                            AlertDialog.Builder(this)
                                .setTitle("ยืนยันการลบ")
                                .setMessage("ต้องการลบห้อง ${room.roomNumber} ใช่หรือไม่?")
                                .setPositiveButton("ลบ") { _, _ ->
                                    db.deleteRoom(room.id)
                                    loadRooms()
                                }
                                .setNegativeButton("ยกเลิก", null)
                                .show()
                        }
                    }
                }.show()
        }

        binding.rvRooms.layoutManager = LinearLayoutManager(this)
        binding.rvRooms.adapter = adapter

        binding.fabAddRoom.setOnClickListener {
            startActivity(Intent(this, AddEditRoomActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadRooms()
    }

    private fun loadRooms() {
        val rooms = db.getAllRooms()
        adapter.updateList(rooms)
        binding.tvRoomCount.text = "ทั้งหมด ${rooms.size} ห้อง"
        binding.tvEmpty.visibility = if (rooms.isEmpty()) View.VISIBLE else View.GONE
        binding.rvRooms.visibility = if (rooms.isEmpty()) View.GONE else View.VISIBLE
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
