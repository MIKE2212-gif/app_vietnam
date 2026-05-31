package com.project_a.models

import com.project_a.admin.FoodItem

data class CartItem(
    val foodItem: FoodItem,
    var quantity: Int = 1
)
