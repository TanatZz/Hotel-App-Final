package com.hotel.booking.ui.shared

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.hotel.booking.databinding.ItemBookingBinding
import com.hotel.booking.model.Booking
import com.hotel.booking.utils.DateUtils

class BookingAdapter(
    private val bookings: List<Booking>,
    private val isAdmin: Boolean = false,
    private val onStatusChange: ((Booking, String) -> Unit)? = null
) : RecyclerView.Adapter<BookingAdapter.VH>() {

    inner class VH(val binding: ItemBookingBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemBookingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val b = bookings[position]
        with(holder.binding) {
            tvBookingId.text = "การจอง #${b.id}"
            tvRoomInfo.text = "ห้อง ${b.roomNumber} (${b.roomType} - ${b.roomCategory})"
            tvGuestName.text = "ผู้เข้าพัก: ${b.guestName}"
            tvDates.text = "${DateUtils.toDisplayFormat(b.checkInDate)} → ${DateUtils.toDisplayFormat(b.checkOutDate)} (${b.totalNights} คืน)"
            tvTotalPrice.text = "ยอดรวม: ${DateUtils.formatPrice(b.totalPrice)}"

            if (isAdmin && b.userName.isNotEmpty()) {
                tvUserName.text = "ผู้จอง: ${b.userName}"
                tvUserName.visibility = android.view.View.VISIBLE
            }

            val (statusText, statusColor) = when (b.status) {
                Booking.STATUS_CONFIRMED -> Pair("✓ ยืนยันแล้ว", Color.parseColor("#2E7D32"))
                Booking.STATUS_CANCELLED -> Pair("✗ ยกเลิกแล้ว", Color.parseColor("#C62828"))
                Booking.STATUS_COMPLETED -> Pair("✔ เสร็จสิ้น", Color.parseColor("#1565C0"))
                else -> Pair("⏳ รอยืนยัน", Color.parseColor("#E65100"))
            }
            tvStatus.text = statusText
            tvStatus.setTextColor(statusColor)

            if (isAdmin && b.status == Booking.STATUS_PENDING) {
                btnConfirm.visibility = android.view.View.VISIBLE
                btnCancel.visibility = android.view.View.VISIBLE
                btnConfirm.setOnClickListener { onStatusChange?.invoke(b, Booking.STATUS_CONFIRMED) }
                btnCancel.setOnClickListener { onStatusChange?.invoke(b, Booking.STATUS_CANCELLED) }
            } else if (!isAdmin && b.status == Booking.STATUS_PENDING) {
                btnCancel.visibility = android.view.View.VISIBLE
                btnConfirm.visibility = android.view.View.GONE
                btnCancel.setOnClickListener { onStatusChange?.invoke(b, Booking.STATUS_CANCELLED) }
            } else {
                btnConfirm.visibility = android.view.View.GONE
                btnCancel.visibility = android.view.View.GONE
            }
        }
    }

    override fun getItemCount() = bookings.size
}
