package com.project_a

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.project_a.models.OrderItem
import java.text.NumberFormat
import java.util.Locale

class CustomerOrderAdapter(
    private val ordersList: MutableList<OrderItem> = mutableListOf()
) : RecyclerView.Adapter<CustomerOrderAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvOrderCode: TextView = view.findViewById(R.id.tvOrderCode)
        val badgeStatus: CardView = view.findViewById(R.id.badgeStatus)
        val tvOrderStatus: TextView = view.findViewById(R.id.tvOrderStatus)
        val tvOrderItemsSummary: TextView = view.findViewById(R.id.tvOrderItemsSummary)
        val tvOrderPrice: TextView = view.findViewById(R.id.tvOrderPrice)
        val tvOrderTime: TextView = view.findViewById(R.id.tvOrderTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_customer_order, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (position >= ordersList.size) return
        
        val order = ordersList[position]
        val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))

        holder.tvOrderCode.text = "Đơn #${order.orderId.takeLast(4).uppercase()}"
        holder.tvOrderStatus.text = order.status
        holder.tvOrderItemsSummary.text = "${order.itemsSummary} · ${order.table}"
        holder.tvOrderPrice.text = "${formatter.format(order.totalPrice)} đ"
        holder.tvOrderTime.text = order.timeString

        // Dynamically style status badge based on status value
        val statusText = order.status.lowercase().trim()
        when {
            statusText.contains("hủy") || statusText.contains("từ chối") -> {
                holder.badgeStatus.setCardBackgroundColor(Color.parseColor("#FEE2E2")) // Light red
                holder.tvOrderStatus.setTextColor(Color.parseColor("#DC2626")) // Dark red
            }
            statusText.contains("phục vụ") || statusText.contains("thành") || statusText.contains("toán") -> {
                holder.badgeStatus.setCardBackgroundColor(Color.parseColor("#D1FAE5")) // Light green
                holder.tvOrderStatus.setTextColor(Color.parseColor("#059669")) // Dark green
            }
            else -> {
                holder.badgeStatus.setCardBackgroundColor(Color.parseColor("#FFF0E6")) // Light orange
                holder.tvOrderStatus.setTextColor(Color.parseColor("#C47A3A")) // Dark orange/brown
            }
        }
    }

    override fun getItemCount(): Int = ordersList.size

    fun updateList(newList: List<OrderItem>) {
        ordersList.clear()
        ordersList.addAll(newList)
        notifyDataSetChanged()
    }
}
