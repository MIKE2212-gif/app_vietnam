package com.project_a.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.project_a.R
import java.text.NumberFormat
import java.util.Locale

class OrderItemsAdapter(
    private val itemsList: List<Map<String, Any>>
) : RecyclerView.Adapter<OrderItemsAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvItemName: TextView = view.findViewById(R.id.tvItemNameOrderDetail)
        val tvQuantity: TextView = view.findViewById(R.id.tvQuantityOrderDetail)
        val tvPrice: TextView = view.findViewById(R.id.tvPriceOrderDetail)
        val tvItemTotal: TextView = view.findViewById(R.id.tvItemTotalOrderDetail)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_order_detail, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = itemsList[position]
        val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))
        
        val name = item["name"] as? String ?: "Món ăn"
        val quantity = (item["quantity"] as? Number)?.toLong() ?: 1
        val price = (item["price"] as? Number)?.toLong() ?: 0
        val itemTotal = quantity * price
        
        holder.tvItemName.text = name
        holder.tvQuantity.text = "x$quantity"
        holder.tvPrice.text = formatter.format(price)
        holder.tvItemTotal.text = formatter.format(itemTotal)
    }

    override fun getItemCount(): Int = itemsList.size
}
