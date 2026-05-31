package com.project_a.admin

data class Ingredient(
    val id: String,
    val nameVi: String,                    // name_vi  → tên tiếng Việt (hiển thị chính)
    val nameEn: String = "",               // name_en  → tên tiếng Anh
    val category: String = "",             // category → nhóm (Drink, Food, ...)
    val stockQty: Double,                  // stock_quantity
    val minQty: Double,                    // minimum_quantity
    val unit: String,                      // unit
    val confirmedByAdmin: Boolean = false  // confirmedByAdmin → admin xác nhận bổ sung ngoài app
) {
    /** Tỉ lệ tồn kho 0.0 – 1.0 */
    val stockRatio: Double get() = if (minQty > 0) stockQty / minQty else 1.0

    val status: StockStatus get() = when {
        confirmedByAdmin  -> StockStatus.CONFIRMED
        stockRatio <= 0.3 -> StockStatus.CRITICAL
        stockRatio < 0.6  -> StockStatus.LOW
        else              -> StockStatus.OK
    }
}

enum class StockStatus { OK, LOW, CRITICAL, CONFIRMED }