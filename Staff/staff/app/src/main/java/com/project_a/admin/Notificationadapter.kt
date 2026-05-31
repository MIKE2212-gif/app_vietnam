package com.project_a.admin

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.project_a.R

class NotificationAdapter(
    private val onConfirmIngredient: (ingredientId: String, btn: Button) -> Unit
) : ListAdapter<StorageNotification, NotificationAdapter.VH>(DIFF) {

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        val ivIcon: ImageView   = v.findViewById(R.id.ivNotifIcon)
        val tvTitle: TextView   = v.findViewById(R.id.tvNotifTitle)
        val tvTime: TextView    = v.findViewById(R.id.tvNotifTime)
        val tvBody: TextView    = v.findViewById(R.id.tvNotifBody)
        val tvTag: TextView     = v.findViewById(R.id.tvNotifTag)
        val dotUnread: View     = v.findViewById(R.id.viewUnreadDot)
        val btnConfirm: Button  = v.findViewById(R.id.btnConfirmFromNotif)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_notification, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val n = getItem(position)

        holder.tvTitle.text = n.title
        holder.tvTime.text  = n.timeLabel
        holder.tvBody.text  = n.body
        holder.dotUnread.visibility = if (n.isRead) View.GONE else View.VISIBLE

        // Nền item: đậm hơn nếu chưa đọc
        holder.itemView.setBackgroundColor(
            if (!n.isRead) Color.parseColor("#FFF8EE") else Color.WHITE
        )

        // Icon + tag màu theo loại
        when (n.type) {
            NotifType.CHEF -> {
                holder.ivIcon.setBackgroundColor(Color.parseColor("#EEEDFE"))
                holder.ivIcon.setImageResource(R.drawable.ic_chef_hat)
                holder.tvTag.text = "Từ bếp"
                holder.tvTag.setBackgroundColor(Color.parseColor("#EEEDFE"))
                holder.tvTag.setTextColor(Color.parseColor("#3C3489"))
            }
            NotifType.ORDER -> {
                holder.ivIcon.setBackgroundColor(Color.parseColor("#EAF3DE"))
                holder.ivIcon.setImageResource(R.drawable.ic_clipboard)
                holder.tvTag.text = "Đặt hàng"
                holder.tvTag.setBackgroundColor(Color.parseColor("#EAF3DE"))
                holder.tvTag.setTextColor(Color.parseColor("#3B6D11"))
            }
            NotifType.WARN -> {
                holder.ivIcon.setBackgroundColor(Color.parseColor("#FAEEDA"))
                holder.ivIcon.setImageResource(R.drawable.ic_warning)
                holder.tvTag.text = "Cảnh báo kho"
                holder.tvTag.setBackgroundColor(Color.parseColor("#FAEEDA"))
                holder.tvTag.setTextColor(Color.parseColor("#854F0B"))
            }
        }

        // Nút xác nhận bổ sung (chỉ thông báo từ bếp có liên kết nguyên liệu)
        if (n.type == NotifType.CHEF && n.targetIngredientId != null) {
            holder.btnConfirm.visibility = View.VISIBLE
            holder.btnConfirm.setOnClickListener {
                onConfirmIngredient(n.targetIngredientId, holder.btnConfirm)
            }
        } else {
            holder.btnConfirm.visibility = View.GONE
        }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<StorageNotification>() {
            override fun areItemsTheSame(a: StorageNotification, b: StorageNotification) = a.id == b.id
            override fun areContentsTheSame(a: StorageNotification, b: StorageNotification) = a == b
        }
    }
}