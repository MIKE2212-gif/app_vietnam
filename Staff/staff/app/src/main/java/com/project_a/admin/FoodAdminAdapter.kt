package com.project_a.admin

import android.graphics.BitmapFactory
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat
import androidx.recyclerview.widget.RecyclerView
import com.project_a.R
import java.net.HttpURLConnection
import java.net.URL
import java.text.NumberFormat
import java.util.Locale
import java.util.concurrent.Executors

class FoodAdminAdapter(
    private val foodList: MutableList<FoodItem> = mutableListOf(),
    private val onToggleAvailable: (FoodItem, Boolean) -> Unit,
    private val onDelete: (FoodItem) -> Unit,
    private val onEdit: (FoodItem) -> Unit           // ✅ callback click để sửa
) : RecyclerView.Adapter<FoodAdminAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivFoodImage: ImageView       = view.findViewById(R.id.ivFoodImage)
        val tvFoodName: TextView         = view.findViewById(R.id.tvFoodName)
        val tvFoodPrice: TextView        = view.findViewById(R.id.tvFoodPrice)
        val tvFoodCategory: TextView     = view.findViewById(R.id.tvFoodCategory)
        val tvAvailableLabel: TextView   = view.findViewById(R.id.tvAvailableLabel)
        val switchAvailable: SwitchCompat = view.findViewById(R.id.switchAvailable)
        val btnDelete: ImageButton       = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_food_admin, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val food = foodList[position]
        val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))

        holder.tvFoodName.text     = food.food_name
        holder.tvFoodPrice.text    = "${formatter.format(food.price)} đ"
        holder.tvFoodCategory.text = if (food.category_id == "drink") "🥤 Đồ uống" else "🍽️ Món ăn"

        // ✅ Tag URL để tránh ảnh bị ghi đè khi ViewHolder recycle
        holder.ivFoodImage.tag = food.imageUrl
        holder.ivFoodImage.setImageResource(android.R.drawable.ic_menu_gallery)
        if (food.imageUrl.isNotEmpty()) {
            loadImageFromUrl(food.imageUrl, holder.ivFoodImage)
        }

        // ✅ Tắt listener trước khi set isChecked để tránh trigger loop
        holder.switchAvailable.setOnCheckedChangeListener(null)
        holder.switchAvailable.isChecked = food.is_available
        updateAvailableLabel(holder.tvAvailableLabel, food.is_available)

        holder.switchAvailable.setOnCheckedChangeListener { _, isChecked ->
            updateAvailableLabel(holder.tvAvailableLabel, isChecked)
            onToggleAvailable(food, isChecked)
        }

        holder.btnDelete.setOnClickListener { onDelete(food) }

        // ✅ Click vào item card để mở dialog sửa
        holder.itemView.setOnClickListener { onEdit(food) }
    }

    override fun getItemCount(): Int = foodList.size

    // ✅ Nhận List (bất biến) thay vì MutableList để tránh bị modify từ bên ngoài
    fun updateList(newList: List<FoodItem>) {
        foodList.clear()
        foodList.addAll(newList)
        Log.d("ADAPTER", "updateList: ${foodList.size} items")
        notifyDataSetChanged()
    }

    private fun updateAvailableLabel(tv: TextView, available: Boolean) {
        tv.text = if (available) "Còn bán" else "Ngưng bán"
        tv.setTextColor(if (available) 0xFF2E7D32.toInt() else 0xFFC62828.toInt())
    }

    private fun loadImageFromUrl(url: String, imageView: ImageView) {
        val executor = Executors.newSingleThreadExecutor()
        val handler  = Handler(Looper.getMainLooper())
        executor.execute {
            try {
                val connection = URL(url).openConnection() as HttpURLConnection
                connection.connectTimeout = 8000
                connection.readTimeout    = 8000
                connection.doInput        = true
                connection.connect()
                val bitmap = BitmapFactory.decodeStream(connection.inputStream)
                handler.post {
                    // ✅ Chỉ set ảnh nếu tag vẫn khớp — ViewHolder chưa bị recycle sang item khác
                    if (imageView.tag == url && bitmap != null) {
                        imageView.setImageBitmap(bitmap)
                        imageView.scaleType = ImageView.ScaleType.CENTER_CROP
                    }
                }
            } catch (e: Exception) {
                Log.e("IMAGE_LOAD", "Lỗi load ảnh: $url — ${e.message}")
                handler.post {
                    if (imageView.tag == url) {
                        imageView.setImageResource(android.R.drawable.ic_menu_gallery)
                    }
                }
            }
        }
    }
}