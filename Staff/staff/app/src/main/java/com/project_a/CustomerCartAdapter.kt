package com.project_a

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.project_a.models.CartItem
import java.text.NumberFormat
import java.util.Locale

class CustomerCartAdapter(
    private var cartItems: List<CartItem> = emptyList(),
    private val onQuantityChanged: () -> Unit
) : RecyclerView.Adapter<CustomerCartAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivFoodImage: ImageView = view.findViewById(R.id.ivFoodImage)
        val tvFoodName: TextView = view.findViewById(R.id.tvFoodName)
        val tvFoodPrice: TextView = view.findViewById(R.id.tvFoodPrice)
        val tvQuantity: TextView = view.findViewById(R.id.tvQuantity)
        val btnMinus: TextView = view.findViewById(R.id.btnMinus)
        val btnPlus: TextView = view.findViewById(R.id.btnPlus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_customer_cart, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val cartItem = cartItems[position]
        val food = cartItem.foodItem
        val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))

        holder.tvFoodName.text = food.food_name
        holder.tvFoodPrice.text = "${formatter.format(food.price * cartItem.quantity)} đ"
        holder.tvQuantity.text = cartItem.quantity.toString()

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

        holder.btnPlus.setOnClickListener {
            if (position < cartItems.size) {
                cartItem.quantity++
                notifyItemChanged(position)
                onQuantityChanged()
            }
        }

        holder.btnMinus.setOnClickListener {
            if (position < cartItems.size) {
                if (cartItem.quantity > 1) {
                    cartItem.quantity--
                    notifyItemChanged(position)
                    onQuantityChanged()
                } else {
                    com.project_a.models.CartManager.remove(cartItem.foodItem)
                    updateList(com.project_a.models.CartManager.getItems())
                    onQuantityChanged()
                }
            }
        }
    }

    override fun getItemCount(): Int = cartItems.size

    fun updateList(newList: List<CartItem>) {
        cartItems = newList
        notifyDataSetChanged()
    }
}
