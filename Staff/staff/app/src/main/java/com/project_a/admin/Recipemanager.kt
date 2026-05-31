package com.project_a.admin

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore

object RecipeManager {

    private val db = FirebaseFirestore.getInstance()
    private const val TAG = "RecipeManager"

    // ─── STORAGE ─────────────────────────────────────────────────────────────

    fun loadStorageItems(
        onSuccess: (List<StorageItem>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        db.collection("Storage")
            .get()
            .addOnSuccessListener { snapshot ->
                val list: ArrayList<StorageItem> = ArrayList()
                for (doc in snapshot.documents) {
                    try {
                        list.add(
                            StorageItem(
                                id               = doc.id,
                                name_vi          = doc.getString("name_vi") ?: "",
                                name_en          = doc.getString("name_en") ?: "",
                                stock_quantity   = doc.getDouble("stock_quantity") ?: 0.0,
                                minimum_quantity = doc.getDouble("minimum_quantity") ?: 0.0,
                                unit             = doc.getString("unit") ?: "g"
                            )
                        )
                    } catch (e: Exception) {
                        Log.e(TAG, "Parse StorageItem lỗi: ${e.message}")
                    }
                }
                onSuccess(list)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "loadStorageItems thất bại: ${e.message}")
                onError(e)
            }
    }

    // ─── RECIPE INGREDIENTS ───────────────────────────────────────────────────

    fun loadRecipe(
        foodName: String,
        onSuccess: (List<RecipeIngredient>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        db.collection("recipe_ingredients")
            .whereEqualTo("food_name", foodName)
            .get()
            .addOnSuccessListener { snapshot ->
                val list: ArrayList<RecipeIngredient> = ArrayList()
                for (doc in snapshot.documents) {
                    try {
                        list.add(
                            RecipeIngredient(
                                id              = doc.id,
                                food_name       = doc.getString("food_name") ?: "",
                                ingredient_name = doc.getString("ingredient_name") ?: "",
                                quantity        = doc.getDouble("quantity") ?: 0.0,
                                unit            = doc.getString("unit") ?: ""
                            )
                        )
                    } catch (e: Exception) {
                        Log.e(TAG, "Parse RecipeIngredient lỗi: ${e.message}")
                    }
                }
                onSuccess(list)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "loadRecipe($foodName) thất bại: ${e.message}")
                onError(e)
            }
    }

    fun saveRecipe(
        foodName: String,
        ingredients: List<RecipeIngredient>,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        val col = db.collection("recipe_ingredients")
        col.whereEqualTo("food_name", foodName)
            .get()
            .addOnSuccessListener { snapshot ->
                val batch = db.batch()

                for (doc in snapshot.documents) {
                    batch.delete(doc.reference)
                }

                for (ing in ingredients) {
                    val ref = col.document()
                    val data: HashMap<String, Any> = HashMap()
                    data["food_name"]       = foodName
                    data["ingredient_name"] = ing.ingredient_name
                    data["quantity"]        = ing.quantity
                    data["unit"]            = ing.unit
                    batch.set(ref, data)
                }

                batch.commit()
                    .addOnSuccessListener {
                        Log.d(TAG, "saveRecipe($foodName): ${ingredients.size} nguyên liệu")
                        onSuccess()
                    }
                    .addOnFailureListener { e ->
                        Log.e(TAG, "batch.commit thất bại: ${e.message}")
                        onError(e)
                    }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "query cũ thất bại: ${e.message}")
                onError(e)
            }
    }

    fun deleteRecipe(
        foodName: String,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        db.collection("recipe_ingredients")
            .whereEqualTo("food_name", foodName)
            .get()
            .addOnSuccessListener { snapshot ->
                val batch = db.batch()
                for (doc in snapshot.documents) {
                    batch.delete(doc.reference)
                }
                batch.commit()
                    .addOnSuccessListener { onSuccess() }
                    .addOnFailureListener { e -> onError(e) }
            }
            .addOnFailureListener { e -> onError(e) }
    }
}