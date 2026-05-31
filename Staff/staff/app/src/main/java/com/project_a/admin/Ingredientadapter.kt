package com.project_a.admin

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.project_a.R

class IngredientAdapter(
    private val onEdit: (Ingredient) -> Unit,
    private val onDelete: (Ingredient) -> Unit,
    private val onConfirm: (Ingredient) -> Unit
) : ListAdapter<Ingredient, IngredientAdapter.VH>(DIFF) {

    inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvIcon: TextView       = itemView.findViewById(R.id.tvIcon)
        val tvName: TextView       = itemView.findViewById(R.id.tvIngredientName)
        val tvQty: TextView        = itemView.findViewById(R.id.tvQtyInfo)
        val progress: ProgressBar  = itemView.findViewById(R.id.progressStock)
        val tvTag: TextView        = itemView.findViewById(R.id.tvStatusTag)
        val btnConfirm: ImageButton = itemView.findViewById(R.id.btnConfirm)
        val btnEdit: ImageButton   = itemView.findViewById(R.id.btnEdit)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_ingredient, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)

        // Tên + icon (emoji từ Firestore hoặc mapping cứng)
        holder.tvIcon.text = emojiFor(item.nameVi)
        holder.tvName.text = item.nameVi
        holder.tvQty.text  = "Còn: ${formatQty(item.stockQty)} ${item.unit}  ·  Tối thiểu: ${formatQty(item.minQty)} ${item.unit}"

        // Progress bar
        val pct = (item.stockRatio * 100).toInt().coerceIn(0, 100)
        holder.progress.progress = pct

        // Màu progress bar
        val progressColor = when (item.status) {
            StockStatus.CRITICAL  -> "#E24B4A"
            StockStatus.LOW       -> "#EF9F27"
            StockStatus.CONFIRMED -> "#639922"
            StockStatus.OK        -> "#639922"
        }
        holder.progress.progressTintList =
            android.content.res.ColorStateList.valueOf(Color.parseColor(progressColor))

        // Tag trạng thái
        when (item.status) {
            StockStatus.CRITICAL -> {
                holder.tvTag.text = "Hết gấp"
                holder.tvTag.setBackgroundColor(Color.parseColor("#FCEBEB"))
                holder.tvTag.setTextColor(Color.parseColor("#A32D2D"))
            }
            StockStatus.LOW -> {
                holder.tvTag.text = "Sắp hết"
                holder.tvTag.setBackgroundColor(Color.parseColor("#FAEEDA"))
                holder.tvTag.setTextColor(Color.parseColor("#854F0B"))
            }
            StockStatus.CONFIRMED -> {
                holder.tvTag.text = "Đã xác nhận"
                holder.tvTag.setBackgroundColor(Color.parseColor("#C0DD97"))
                holder.tvTag.setTextColor(Color.parseColor("#27500A"))
            }
            StockStatus.OK -> {
                holder.tvTag.text = "Đủ dùng"
                holder.tvTag.setBackgroundColor(Color.parseColor("#EAF3DE"))
                holder.tvTag.setTextColor(Color.parseColor("#3B6D11"))
            }
        }

        // Nút xác nhận bổ sung — chỉ hiện khi thiếu và chưa xác nhận
        val needsConfirm = item.status == StockStatus.CRITICAL || item.status == StockStatus.LOW
        holder.btnConfirm.visibility = if (needsConfirm) View.VISIBLE else View.GONE

        // Card background: xanh khi confirmed
        if (item.status == StockStatus.CONFIRMED) {
            holder.itemView.setBackgroundColor(Color.parseColor("#EAF3DE"))
        } else {
            holder.itemView.setBackgroundColor(Color.WHITE)
        }

        holder.btnConfirm.setOnClickListener { onConfirm(item) }
        holder.btnEdit.setOnClickListener    { onEdit(item) }
        holder.btnDelete.setOnClickListener  { onDelete(item) }
    }

    private fun formatQty(v: Double): String =
        if (v == v.toLong().toDouble()) v.toLong().toString() else "%.1f".format(v)

    /** Trả emoji theo tên — bạn có thể lưu icon trong Firestore thay thế */
    private fun emojiFor(name: String): String {
        val lower = name.lowercase()
        return when {
            lower.contains("gạo")    -> "🍚"
            lower.contains("bò")     -> "🥩"
            lower.contains("heo") || lower.contains("lợn") -> "🐖"
            lower.contains("hành")   -> "🧅"
            lower.contains("tỏi")    -> "🧄"
            lower.contains("mắm") || lower.contains("nước mắm") -> "🫙"
            lower.contains("rau")    -> "🥬"
            lower.contains("trứng")  -> "🥚"
            lower.contains("dầu")    -> "🫒"
            lower.contains("mì")     -> "🍜"
            else                     -> "📦"
        }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Ingredient>() {
            override fun areItemsTheSame(a: Ingredient, b: Ingredient) = a.id == b.id
            override fun areContentsTheSame(a: Ingredient, b: Ingredient) = a == b
        }
    }
}