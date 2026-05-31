package com.project_a.admin

data class FoodItem(
    val id: String = "",
    val food_name: String = "",
    val price: Long = 0,
    val category_id: String = "",
    val imageUrl: String = "",
    val is_available: Boolean = true
)