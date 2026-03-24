package com.hotel.booking.ui.shared

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.hotel.booking.databinding.ItemRoomBinding
import com.hotel.booking.model.Room
import com.hotel.booking.utils.DateUtils

class RoomAdapter(
    private var rooms: List<Room>,
    private val onClick: (Room) -> Unit
) : RecyclerView.Adapter<RoomAdapter.VH>() {

    inner class VH(val binding: ItemRoomBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemRoomBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val room = rooms[position]
        with(holder.binding) {
            tvRoomNumber.text = "ห้อง ${room.roomNumber}"
            tvRoomType.text = "${room.type} - ${room.category}"
            tvCapacity.text = "รองรับ ${room.capacity} ท่าน"
            tvPrice.text = "${DateUtils.formatPrice(room.pricePerNight)} / คืน"
            tvDescription.text = room.description

            val typeColor = when (room.category) {
                Room.CAT_PREMIUM -> android.R.color.holo_orange_dark
                Room.CAT_DELUXE -> android.R.color.holo_blue_dark
                Room.CAT_SUPERIOR -> android.R.color.holo_green_dark
                else -> android.R.color.darker_gray
            }
            tvCategory.text = room.category
            tvCategory.setBackgroundColor(holder.itemView.context.getColor(typeColor))

            root.setOnClickListener { onClick(room) }
        }
    }

    override fun getItemCount() = rooms.size

    fun updateList(newRooms: List<Room>) {
        rooms = newRooms
        notifyDataSetChanged()
    }
}
