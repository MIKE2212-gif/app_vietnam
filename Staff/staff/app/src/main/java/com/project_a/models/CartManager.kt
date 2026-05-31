package com.project_a.models

import com.project_a.admin.FoodItem

object CartManager {
    private val items = mutableListOf<CartItem>()
    var notes: String = ""
    var selectedTable: String = "Bàn 3"

    fun getItems(): List<CartItem> = items

    fun add(foodItem: FoodItem) {
        val existing = items.find { it.foodItem.id == foodItem.id }
        if (existing != null) {
            existing.quantity++
        } else {
            items.add(CartItem(foodItem, 1))
        }
    }

    fun remove(foodItem: FoodItem) {
        val existing = items.find { it.foodItem.id == foodItem.id }
        if (existing != null) {
            existing.quantity--
            if (existing.quantity <= 0) {
                items.remove(existing)
            }
        }
    }

    fun clear() {
        items.clear()
        notes = ""
    }

    fun getTotalPrice(): Long {
        return items.sumOf { it.foodItem.price * it.quantity }
    }
}
