package com.project_a.models

enum class UserRole {
    ADMIN, STAFF, CHEF, CUSTOMER;

    companion object {
        fun fromString(value: String): UserRole =
            entries.firstOrNull { it.name.lowercase() == value.lowercase() }
                ?: CUSTOMER
    }
}

data class User(
    val uid: String = "",
    val user_name: String = "",
    val user_email: String = "",
    val user_phone: String = "",
    val user_pass: String = "",
    val address: String = "",
    val status: Boolean = true,
    val user_role: String = UserRole.CUSTOMER.name.lowercase()
) {
    fun getRole(): UserRole = UserRole.fromString(user_role)
}