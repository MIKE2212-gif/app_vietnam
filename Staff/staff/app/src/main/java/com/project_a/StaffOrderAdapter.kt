package com.project_a

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.project_a.models.OrderItem
import java.text.NumberFormat
import java.util.Locale

class StaffOrderAdapter(
    private val ordersList: List<OrderItem>,
    private val onActionClick: (String, String) -> Unit,
    private val onItemClick: (String) -> Unit = {}
) : RecyclerView.Adapter<StaffOrderAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTable: TextView = view.findViewById(R.id.tvOrderTableStaff)
        val tvStatus: TextView = view.findViewById(R.id.tvStatusOrderStaff)
        val tvItems: TextView = view.findViewById(R.id.tvItemsStaff)
        val tvPrice: TextView = view.findViewById(R.id.tvTotalPriceStaff)
        val btnAction: Button = view.findViewById(R.id.btnActionOrderStaff)
        val cardView: androidx.cardview.widget.CardView = view.findViewById(R.id.cardOrderStaff)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_staff_order, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val order = ordersList[position]
        val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))

        holder.tvTable.text = order.table
        holder.tvStatus.text = order.status
        holder.tvItems.text = order.itemsSummary
        holder.tvPrice.text = "Tổng: ${formatter.format(order.totalPrice)} đ"

        val status = order.status.lowercase().trim()
        
        when {
            status.contains("chờ xác nhận") -> {
                holder.btnAction.visibility = View.VISIBLE
                holder.btnAction.text = "Xác nhận"
                holder.btnAction.setOnClickListener { onActionClick(order.orderId, "Đang chuẩn bị") }
                holder.tvStatus.setTextColor(Color.parseColor("#6B7280")) // Xám - Chờ xác nhận
            }
            status.contains("chuẩn bị") || status.contains("nấu") || status.contains("chế biến") -> {
                holder.btnAction.visibility = View.VISIBLE
                holder.btnAction.text = "Xong & Phục vụ"
                holder.btnAction.setOnClickListener { onActionClick(order.orderId, "Đã phục vụ") }
                holder.tvStatus.setTextColor(Color.parseColor("#EF4444")) // Đỏ - Đang làm
            }
            status.contains("phục vụ") -> {
                holder.btnAction.visibility = View.VISIBLE
                holder.btnAction.text = "Hoàn tất đơn"
                holder.btnAction.setOnClickListener { onActionClick(order.orderId, "Đã hoàn thành") }
                holder.tvStatus.setTextColor(Color.parseColor("#D97706")) // Cam - Đã giao món
            }
            else -> {
                holder.btnAction.visibility = View.GONE
                holder.tvStatus.setTextColor(Color.parseColor("#65A30D")) // Xanh - Hoàn tất
            }
        }

        // Click vào card để xem chi tiết thanh toán
        holder.cardView.setOnClickListener {
            onItemClick(order.orderId)
        }
    }

    override fun getItemCount(): Int = ordersList.size
}
