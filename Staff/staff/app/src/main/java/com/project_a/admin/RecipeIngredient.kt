package com.project_a.admin

data class RecipeIngredient(
    val id: String = "",
    val food_name: String = "",
    val ingredient_name: String = "",
    val quantity: Double = 0.0,
    val unit: String = ""
)