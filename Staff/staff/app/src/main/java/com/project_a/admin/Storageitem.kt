package com.project_a.admin

data class StorageItem(
    val id: String = "",
    val name_vi: String = "",
    val name_en: String = "",
    val stock_quantity: Double = 0.0,
    val minimum_quantity: Double = 0.0,
    val unit: String = ""
)