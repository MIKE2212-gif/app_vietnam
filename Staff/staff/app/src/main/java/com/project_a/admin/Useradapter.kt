package com.project_a.admin.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat
import androidx.recyclerview.widget.RecyclerView
import com.project_a.R
import com.project_a.models.User
import com.google.firebase.firestore.FirebaseFirestore

class UserAdapter(
    private var userList: MutableList<User>,
    private val onDeleteClick: (User) -> Unit,
    private val onEditClick: (User) -> Unit          // ✅ callback sửa
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    private val db = FirebaseFirestore.getInstance()

    inner class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvAvatar: TextView         = itemView.findViewById(R.id.tvAvatar)
        val tvUserName: TextView       = itemView.findViewById(R.id.tvUserName)
        val tvUserEmail: TextView      = itemView.findViewById(R.id.tvUserEmail)
        val tvUserPhone: TextView      = itemView.findViewById(R.id.tvUserPhone)
        val tvUserRole: TextView       = itemView.findViewById(R.id.tvUserRole)
        val switchStatus: SwitchCompat = itemView.findViewById(R.id.switchStatus)
        val tvStatus: TextView         = itemView.findViewById(R.id.tvStatus)
        val btnDelete: ImageButton     = itemView.findViewById(R.id.btnDelete)
        val btnEdit: ImageButton       = itemView.findViewById(R.id.btnEdit)   // ✅
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_user, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = userList[position]

        holder.tvAvatar.text    = user.user_name.take(2).uppercase()
        holder.tvUserName.text  = user.user_name
        holder.tvUserEmail.text = user.user_email
        holder.tvUserPhone.text = user.user_phone
        holder.tvUserRole.text  = user.user_role

        // Role badge màu
        val (bgColor, textColor) = when (user.user_role.lowercase()) {
            "admin"  -> Color.parseColor("#FAECE7") to Color.parseColor("#993C1D")
            "chef"   -> Color.parseColor("#FAEEDA") to Color.parseColor("#854F0B")
            "staff"  -> Color.parseColor("#E6F1FB") to Color.parseColor("#185FA5")
            else     -> Color.parseColor("#E1F5EE") to Color.parseColor("#0F6E56")
        }
        holder.tvUserRole.setBackgroundColor(bgColor)
        holder.tvUserRole.setTextColor(textColor)

        // Status switch
        holder.switchStatus.setOnCheckedChangeListener(null)
        holder.switchStatus.isChecked = user.status
        updateStatusUI(holder, user.status)

        holder.switchStatus.setOnCheckedChangeListener { _, isChecked ->
            val index = userList.indexOf(user)
            if (index != -1) userList[index] = user.copy(status = isChecked)
            updateStatusUI(holder, isChecked)
            if (user.uid.isNotEmpty()) {
                db.collection("users").document(user.uid).update("status", isChecked)
            }
        }

        holder.btnDelete.setOnClickListener { onDeleteClick(user) }
        holder.btnEdit.setOnClickListener   { onEditClick(user) }  // ✅
    }

    private fun updateStatusUI(holder: UserViewHolder, isActive: Boolean) {
        holder.tvStatus.text = if (isActive) "Đang làm" else "Nghỉ làm"
        holder.tvStatus.setTextColor(
            Color.parseColor(if (isActive) "#0F6E56" else "#A32D2D")
        )
    }

    override fun getItemCount() = userList.size

    fun updateList(newList: MutableList<User>) {
        userList = newList
        notifyDataSetChanged()
    }
}