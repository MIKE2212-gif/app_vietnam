package com.project_a.models

data class Reservation(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val userPhone: String = "",
    val reservationDate: String = "",
    val reservationTime: String = "",
    val numberOfGuests: Int = 1,
    val table: String = "",
    val notes: String = "",
    val status: String = "Chờ duyệt",
    val createdAt: String = "",
    val updatedAt: String = ""
)
