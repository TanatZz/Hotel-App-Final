package com.hotel.booking.ui.user

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.hotel.booking.database.DatabaseHelper
import com.hotel.booking.databinding.ActivityRoomListBinding
import com.hotel.booking.model.Room
import com.hotel.booking.ui.shared.RoomAdapter
import com.hotel.booking.utils.DateUtils

class RoomListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRoomListBinding
    private lateinit var db: DatabaseHelper
    private lateinit var adapter: RoomAdapter
    private var allRooms = listOf<Room>()

    private lateinit var checkIn: String
    private lateinit var checkOut: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRoomListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        checkIn = intent.getStringExtra("check_in") ?: ""
        checkOut = intent.getStringExtra("check_out") ?: ""

        supportActionBar?.title = "ห้องว่าง"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        db = DatabaseHelper(this)

        val nights = DateUtils.calculateNights(checkIn, checkOut)
        binding.tvDateRange.text = "เช็คอิน: ${DateUtils.toDisplayFormat(checkIn)}  →  เช็คเอาท์: ${DateUtils.toDisplayFormat(checkOut)}  ($nights คืน)"

        setupFilters()
        setupRecyclerView()
        loadRooms()
    }

    private fun setupFilters() {
        val types = listOf("ทุกประเภท", Room.TYPE_SINGLE, Room.TYPE_DOUBLE, Room.TYPE_TWIN, Room.TYPE_SUITE)
        val typeAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, types)
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerType.adapter = typeAdapter

        val categories = listOf("ทุกระดับ", Room.CAT_STANDARD, Room.CAT_SUPERIOR, Room.CAT_DELUXE, Room.CAT_PREMIUM)
        val catAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = catAdapter

        val listener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) = applyFilters()
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }
        binding.spinnerType.onItemSelectedListener = listener
        binding.spinnerCategory.onItemSelectedListener = listener
    }

    private fun setupRecyclerView() {
        adapter = RoomAdapter(emptyList()) { room ->
            val intent = Intent(this, RoomDetailActivity::class.java).apply {
                putExtra("room_id", room.id)
                putExtra("check_in", checkIn)
                putExtra("check_out", checkOut)
            }
            startActivity(intent)
        }
        binding.rvRooms.layoutManager = LinearLayoutManager(this)
        binding.rvRooms.adapter = adapter
    }

    private fun loadRooms() {
        allRooms = db.getAvailableRooms(checkIn, checkOut)
        applyFilters()
    }

    private fun applyFilters() {
        val selectedType = binding.spinnerType.selectedItem.toString()
        val selectedCat = binding.spinnerCategory.selectedItem.toString()

        val filtered = allRooms.filter { room ->
            (selectedType == "ทุกประเภท" || room.type == selectedType) &&
            (selectedCat == "ทุกระดับ" || room.category == selectedCat)
        }

        adapter.updateList(filtered)
        binding.tvRoomCount.text = "พบ ${filtered.size} ห้องว่าง"

        if (filtered.isEmpty()) {
            binding.tvEmpty.visibility = View.VISIBLE
            binding.rvRooms.visibility = View.GONE
        } else {
            binding.tvEmpty.visibility = View.GONE
            binding.rvRooms.visibility = View.VISIBLE
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
