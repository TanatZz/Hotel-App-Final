package com.hotel.booking.ui.admin

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.hotel.booking.database.DatabaseHelper
import com.hotel.booking.databinding.ActivityAddEditRoomBinding
import com.hotel.booking.model.Room

class AddEditRoomActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddEditRoomBinding
    private lateinit var db: DatabaseHelper
    private var roomId = -1
    private var selectedType = Room.TYPE_SINGLE
    private var selectedCategory = Room.CAT_STANDARD

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditRoomBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)
        roomId = intent.getIntExtra("room_id", -1)

        supportActionBar?.title = if (roomId == -1) "เพิ่มห้องพัก" else "แก้ไขห้องพัก"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupSpinners()

        if (roomId != -1) {
            val room = db.getRoomById(roomId)
            room?.let {
                binding.etRoomNumber.setText(it.roomNumber)
                binding.etRoomNumber.isEnabled = false
                binding.etPrice.setText(it.pricePerNight.toString())
                binding.etCapacity.setText(it.capacity.toString())
                binding.etDescription.setText(it.description)
                binding.etAmenities.setText(it.amenities)

                val types = listOf(Room.TYPE_SINGLE, Room.TYPE_DOUBLE, Room.TYPE_TWIN, Room.TYPE_SUITE)
                binding.spinnerType.setSelection(types.indexOf(it.type).coerceAtLeast(0))

                val cats = listOf(Room.CAT_STANDARD, Room.CAT_SUPERIOR, Room.CAT_DELUXE, Room.CAT_PREMIUM)
                binding.spinnerCategory.setSelection(cats.indexOf(it.category).coerceAtLeast(0))
            }
        }

        binding.btnSave.setOnClickListener {
            val roomNumber = binding.etRoomNumber.text.toString().trim()
            val priceStr = binding.etPrice.text.toString().trim()
            val capacityStr = binding.etCapacity.text.toString().trim()
            val description = binding.etDescription.text.toString().trim()
            val amenities = binding.etAmenities.text.toString().trim()

            if (roomNumber.isEmpty() || priceStr.isEmpty() || capacityStr.isEmpty()) {
                Toast.makeText(this, "กรุณากรอกข้อมูลให้ครบ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val price = priceStr.toDoubleOrNull() ?: run {
                Toast.makeText(this, "ราคาไม่ถูกต้อง", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val capacity = capacityStr.toIntOrNull() ?: run {
                Toast.makeText(this, "จำนวนผู้เข้าพักไม่ถูกต้อง", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val room = Room(
                id = roomId,
                roomNumber = roomNumber,
                type = selectedType,
                category = selectedCategory,
                pricePerNight = price,
                capacity = capacity,
                description = description,
                amenities = amenities
            )

            val result = if (roomId == -1) db.insertRoom(room) else db.updateRoom(room).toLong()

            if (result > 0) {
                Toast.makeText(this, if (roomId == -1) "เพิ่มห้องสำเร็จ" else "แก้ไขห้องสำเร็จ", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "เกิดข้อผิดพลาด (เลขห้องซ้ำ?)", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupSpinners() {
        val types = listOf(Room.TYPE_SINGLE, Room.TYPE_DOUBLE, Room.TYPE_TWIN, Room.TYPE_SUITE)
        val typeAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, types)
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerType.adapter = typeAdapter
        binding.spinnerType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) { selectedType = types[pos] }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }

        val cats = listOf(Room.CAT_STANDARD, Room.CAT_SUPERIOR, Room.CAT_DELUXE, Room.CAT_PREMIUM)
        val catAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, cats)
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = catAdapter
        binding.spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) { selectedCategory = cats[pos] }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
