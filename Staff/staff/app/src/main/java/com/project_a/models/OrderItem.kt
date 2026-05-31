package com.project_a.models

data class OrderItem(
    val orderId: String = "",
    val userId: String = "",
    val userName: String = "",
    val table: String = "Bàn 3",
    val itemsSummary: String = "",
    val totalPrice: Long = 0,
    val notes: String = "",
    val status: String = "Đang nấu",
    val timeString: String = "",
    val paymentMethod: String = "Tiền mặt",
    val items: List<Map<String, Any>> = emptyList()
)
