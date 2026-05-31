package com.project_a

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.project_a.admin.FoodItem
import java.text.NumberFormat
import java.util.Locale

class CustomerMenuAdapter(
    private val foodList: MutableList<FoodItem> = mutableListOf(),
    private val onAddToCart: (FoodItem) -> Unit
) : RecyclerView.Adapter<CustomerMenuAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivFoodImage: ImageView = view.findViewById(R.id.ivFoodImage)
        val tvFoodName: TextView = view.findViewById(R.id.tvFoodName)
        val tvFoodDesc: TextView = view.findViewById(R.id.tvFoodDesc)
        val tvFoodPrice: TextView = view.findViewById(R.id.tvFoodPrice)
        val btnAddToCart: TextView = view.findViewById(R.id.btnAddToCart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_customer_menu, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (position >= foodList.size) return
        
        val food = foodList[position]
        val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))

        holder.tvFoodName.text = food.food_name
        holder.tvFoodPrice.text = "${formatter.format(food.price)} đ"
        holder.tvFoodDesc.text = if (food.category_id.equals("drink", ignoreCase = true)) {
            "Nước uống mát lạnh"
        } else {
            "Bánh ngọt thơm ngon"
        }

        // Load image using Glide
        if (food.imageUrl.isNotEmpty()) {
            Glide.with(holder.ivFoodImage.context)
                .load(food.imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .centerCrop()
                .into(holder.ivFoodImage)
        } else {
            holder.ivFoodImage.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        holder.btnAddToCart.setOnClickListener {
            onAddToCart(food)
        }
    }

    override fun getItemCount(): Int = foodList.size

    fun updateList(newList: List<FoodItem>) {
        foodList.clear()
        foodList.addAll(newList)
        notifyDataSetChanged()
    }
}
