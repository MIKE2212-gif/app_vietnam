package com.project_a.permissions

import com.project_a.models.UserRole

/**
 * Định nghĩa toàn bộ quyền trong hệ thống theo từng role.
 */
object PermissionManager {

    // ── TÀI KHOẢN ──────────────────────────────────────────────────────────────
    fun canCreateAccount(role: UserRole) = role == UserRole.ADMIN
    fun canEditAccount(role: UserRole)   = role == UserRole.ADMIN
    fun canDeleteAccount(role: UserRole) = role == UserRole.ADMIN
    fun canSetRole(role: UserRole)       = role == UserRole.ADMIN

    // ── MÓN ĂN ─────────────────────────────────────────────────────────────────
    fun canViewMenu(role: UserRole)   = true          // tất cả role
    fun canAddDish(role: UserRole)    = role == UserRole.ADMIN
    fun canEditDish(role: UserRole)   = role == UserRole.ADMIN
    fun canDeleteDish(role: UserRole) = role == UserRole.ADMIN

    // ── BÀN ────────────────────────────────────────────────────────────────────
    fun canViewTable(role: UserRole)   = true         // tất cả role
    fun canAddTable(role: UserRole)    = role == UserRole.ADMIN
    fun canEditTable(role: UserRole)   = role == UserRole.ADMIN
    fun canDeleteTable(role: UserRole) = role == UserRole.ADMIN

    // ── KHO ────────────────────────────────────────────────────────────────────
    fun canViewInventory(role: UserRole) =
        role == UserRole.ADMIN || role == UserRole.CHEF
    fun canAddInventory(role: UserRole)    = role == UserRole.ADMIN
    fun canEditInventory(role: UserRole)   = role == UserRole.ADMIN
    fun canDeleteInventory(role: UserRole) = role == UserRole.ADMIN

    // ── CÔNG THỨC ──────────────────────────────────────────────────────────────
    fun canViewRecipe(role: UserRole)   = role == UserRole.ADMIN
    fun canAddRecipe(role: UserRole)    = role == UserRole.ADMIN
    fun canEditRecipe(role: UserRole)   = role == UserRole.ADMIN
    fun canDeleteRecipe(role: UserRole) = role == UserRole.ADMIN

    // ── CATEGORY ───────────────────────────────────────────────────────────────
    fun canViewCategory(role: UserRole)   = true      // customer cần xem để lọc món
    fun canAddCategory(role: UserRole)    = role == UserRole.ADMIN
    fun canEditCategory(role: UserRole)   = role == UserRole.ADMIN
    fun canDeleteCategory(role: UserRole) = role == UserRole.ADMIN

    // ── ORDER ──────────────────────────────────────────────────────────────────
    fun canViewOrder(role: UserRole) =
        role in setOf(UserRole.ADMIN, UserRole.STAFF, UserRole.CUSTOMER)
    fun canCreateOrder(role: UserRole) =
        role in setOf(UserRole.ADMIN, UserRole.STAFF, UserRole.CUSTOMER)
    fun canEditOrder(role: UserRole)    = role == UserRole.ADMIN
    fun canDeleteOrder(role: UserRole)  = role == UserRole.ADMIN
    fun canControlPayment(role: UserRole) = role == UserRole.ADMIN
    fun canViewInvoice(role: UserRole) =
        role in setOf(UserRole.ADMIN, UserRole.CUSTOMER)
    fun canViewOrderHistory(role: UserRole) =
        role in setOf(UserRole.ADMIN, UserRole.CUSTOMER)

    // ── THÔNG BÁO ──────────────────────────────────────────────────────────────
    fun canViewNotification(role: UserRole) = role == UserRole.ADMIN
    fun canCreateNotification(role: UserRole) =
        role in setOf(UserRole.ADMIN, UserRole.STAFF, UserRole.CHEF)
    fun canEditNotification(role: UserRole)    = role == UserRole.ADMIN
    fun canDeleteNotification(role: UserRole)  = role == UserRole.ADMIN
}