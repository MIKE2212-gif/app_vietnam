package com.project_a.admin

data class StorageNotification(
    val id: String,
    val type: NotifType,       // CHEF | ORDER | WARN
    val title: String,
    val body: String,
    val timeLabel: String,
    val isRead: Boolean = false,
    val targetIngredientId: String? = null  // null = không liên kết nguyên liệu cụ thể
)

enum class NotifType { CHEF, ORDER, WARN }