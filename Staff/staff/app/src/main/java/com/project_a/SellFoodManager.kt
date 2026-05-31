package com.project_a

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore

class SellFoodManager {

    private val db = FirebaseFirestore.getInstance()

    fun sellFood(foodName: String) {

        // 1. Lấy công thức
        db.collection("recipe_ingredients")
            .whereEqualTo("food_name", foodName)
            .get()
            .addOnSuccessListener { recipeDocs ->

                for (recipe in recipeDocs) {

                    val ingredientName = recipe.getString("ingredient_name") ?: continue
                    val quantityNeeded = recipe.getLong("quantity") ?: 0

                    // 2. Tìm nguyên liệu trong kho
                    db.collection("storage")
                        .whereEqualTo("name_vi", ingredientName)
                        .get()
                        .addOnSuccessListener { storageDocs ->

                            for (storage in storageDocs) {

                                val currentStock = storage.getLong("stock_quantity") ?: 0
                                val newStock = currentStock - quantityNeeded

                                // Không cho âm kho
                                if (newStock < 0) {
                                    Log.e("SELL", "Thiếu nguyên liệu: $ingredientName")
                                    continue
                                }

                                // 3. Update kho
                                db.collection("storage")
                                    .document(storage.id)
                                    .update("stock_quantity", newStock)
                                    .addOnSuccessListener {
                                        Log.d("SELL", "Đã trừ $ingredientName")
                                    }
                                    .addOnFailureListener {
                                        Log.e("SELL", "Lỗi update: $ingredientName")
                                    }
                            }
                        }
                }
            }
            .addOnFailureListener {
                Log.e("SELL", "Không lấy được công thức")
            }
    }
}