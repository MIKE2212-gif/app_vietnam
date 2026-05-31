package com.project_a

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.project_a.models.Reservation

class CustomerReservationAdapter(
    private val reservationsList: MutableList<Reservation> = mutableListOf()
) : RecyclerView.Adapter<CustomerReservationAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvReservationCode: TextView = view.findViewById(R.id.tvReservationCode)
        val badgeStatus: CardView = view.findViewById(R.id.badgeStatus)
        val tvReservationStatus: TextView = view.findViewById(R.id.tvReservationStatus)
        val tvGuestCount: TextView = view.findViewById(R.id.tvGuestCount)
        val tvReservationDate: TextView = view.findViewById(R.id.tvReservationDate)
        val tvReservationTime: TextView = view.findViewById(R.id.tvReservationTime)
        val tvTable: TextView = view.findViewById(R.id.tvTable)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_customer_reservation, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (position >= reservationsList.size) return

        val reservation = reservationsList[position]

        holder.tvReservationCode.text = "Đặt #${reservation.id.takeLast(6).uppercase()}"
        holder.tvReservationStatus.text = reservation.status
        holder.tvGuestCount.text = "${reservation.numberOfGuests} khách"
        holder.tvReservationDate.text = reservation.reservationDate
        holder.tvReservationTime.text = reservation.reservationTime
        holder.tvTable.text = reservation.table.ifEmpty { "Chưa xác định" }

        // Dynamically style status badge based on status value
        val statusText = reservation.status.lowercase().trim()
        when {
            statusText.contains("từ chối") || statusText.contains("huỷ") -> {
                holder.badgeStatus.setCardBackgroundColor(Color.parseColor("#FEE2E2")) // Light red
                holder.tvReservationStatus.setTextColor(Color.parseColor("#DC2626")) // Dark red
            }
            statusText.contains("đã duyệt") || statusText.contains("xác nhận") -> {
                holder.badgeStatus.setCardBackgroundColor(Color.parseColor("#D1FAE5")) // Light green
                holder.tvReservationStatus.setTextColor(Color.parseColor("#059669")) // Dark green
            }
            else -> {
                holder.badgeStatus.setCardBackgroundColor(Color.parseColor("#FFF0E6")) // Light orange
                holder.tvReservationStatus.setTextColor(Color.parseColor("#C47A3A")) // Dark orange/brown
            }
        }
    }

    override fun getItemCount(): Int = reservationsList.size

    fun updateList(newList: List<Reservation>) {
        reservationsList.clear()
        reservationsList.addAll(newList)
        notifyDataSetChanged()
    }
}
