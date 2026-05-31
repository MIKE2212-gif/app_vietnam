package com.project_a.Insertfile

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore

class InsertRecipeIngredients {

    fun insertAll() {

        val db = FirebaseFirestore.getInstance()

        val recipes = listOf(

            // ==================== BÁNH MÌ ====================
            mapOf("food_name" to "Bánh mì", "ingredient_name" to "Bánh mì", "quantity" to 1, "unit" to "ổ"),
            mapOf("food_name" to "Bánh mì", "ingredient_name" to "Thịt heo quay", "quantity" to 60, "unit" to "g"),
            mapOf("food_name" to "Bánh mì", "ingredient_name" to "Chả lụa", "quantity" to 40, "unit" to "g"),
            mapOf("food_name" to "Bánh mì", "ingredient_name" to "Dưa leo", "quantity" to 40, "unit" to "g"),
            mapOf("food_name" to "Bánh mì", "ingredient_name" to "Đồ chua", "quantity" to 40, "unit" to "g"),
            mapOf("food_name" to "Bánh mì", "ingredient_name" to "Rau ngò", "quantity" to 4, "unit" to "g"),
            mapOf("food_name" to "Bánh mì", "ingredient_name" to "Ớt", "quantity" to 1, "unit" to "trái"),
            mapOf("food_name" to "Bánh mì", "ingredient_name" to "Mayonnaise", "quantity" to 12, "unit" to "ml"),
            mapOf("food_name" to "Bánh mì", "ingredient_name" to "Nước mắm", "quantity" to 8, "unit" to "ml"),

            // ==================== BÁNH XÈO ====================
            mapOf("food_name" to "Bánh xèo", "ingredient_name" to "Bột gạo", "quantity" to 100, "unit" to "g"),
            mapOf("food_name" to "Bánh xèo", "ingredient_name" to "Bột bắp", "quantity" to 25, "unit" to "g"),
            mapOf("food_name" to "Bánh xèo", "ingredient_name" to "Nước cốt dừa", "quantity" to 90, "unit" to "ml"),
            mapOf("food_name" to "Bánh xèo", "ingredient_name" to "Tôm", "quantity" to 50, "unit" to "g"),
            mapOf("food_name" to "Bánh xèo", "ingredient_name" to "Thịt", "quantity" to 50, "unit" to "g"),
            mapOf("food_name" to "Bánh xèo", "ingredient_name" to "Giá", "quantity" to 50, "unit" to "g"),
            mapOf("food_name" to "Bánh xèo", "ingredient_name" to "Rau sống", "quantity" to 200, "unit" to "g"),
            mapOf("food_name" to "Bánh xèo", "ingredient_name" to "Nước mắm", "quantity" to 25, "unit" to "ml"),

            // ==================== BÁNH CUỐN ====================
            mapOf("food_name" to "Bánh cuốn", "ingredient_name" to "Bột gạo", "quantity" to 100, "unit" to "g"),
            mapOf("food_name" to "Bánh cuốn", "ingredient_name" to "Bột năng", "quantity" to 25, "unit" to "g"),
            mapOf("food_name" to "Bánh cuốn", "ingredient_name" to "Thịt băm", "quantity" to 70, "unit" to "g"),
            mapOf("food_name" to "Bánh cuốn", "ingredient_name" to "Mộc nhĩ", "quantity" to 10, "unit" to "g"),
            mapOf("food_name" to "Bánh cuốn", "ingredient_name" to "Hành phi", "quantity" to 10, "unit" to "g"),
            mapOf("food_name" to "Bánh cuốn", "ingredient_name" to "Nước mắm", "quantity" to 12, "unit" to "ml"),

            // ==================== BÁNH GIÒ ====================
            mapOf("food_name" to "Bánh giò", "ingredient_name" to "Bột gạo", "quantity" to 100, "unit" to "g"),
            mapOf("food_name" to "Bánh giò", "ingredient_name" to "Thịt", "quantity" to 80, "unit" to "g"),
            mapOf("food_name" to "Bánh giò", "ingredient_name" to "Mộc nhĩ", "quantity" to 10, "unit" to "g"),
            mapOf("food_name" to "Bánh giò", "ingredient_name" to "Trứng cút", "quantity" to 1, "unit" to "quả"),

            // ==================== BÁNH TÉT ====================
            mapOf("food_name" to "Bánh tét", "ingredient_name" to "Nếp", "quantity" to 275, "unit" to "g"),
            mapOf("food_name" to "Bánh tét", "ingredient_name" to "Đậu xanh", "quantity" to 90, "unit" to "g"),
            mapOf("food_name" to "Bánh tét", "ingredient_name" to "Thịt", "quantity" to 100, "unit" to "g"),

            // ==================== BÁNH CHƯNG ====================
            mapOf("food_name" to "Bánh chưng", "ingredient_name" to "Nếp", "quantity" to 275, "unit" to "g"),
            mapOf("food_name" to "Bánh chưng", "ingredient_name" to "Đậu xanh", "quantity" to 90, "unit" to "g"),
            mapOf("food_name" to "Bánh chưng", "ingredient_name" to "Thịt", "quantity" to 100, "unit" to "g"),

            // ==================== BÁNH BÒ ====================
            mapOf("food_name" to "Bánh bò", "ingredient_name" to "Bột gạo", "quantity" to 100, "unit" to "g"),
            mapOf("food_name" to "Bánh bò", "ingredient_name" to "Đường", "quantity" to 70, "unit" to "g"),
            mapOf("food_name" to "Bánh bò", "ingredient_name" to "Nước cốt dừa", "quantity" to 80, "unit" to "ml"),
            mapOf("food_name" to "Bánh bò", "ingredient_name" to "Men", "quantity" to 4, "unit" to "g"),

            // ==================== BÁNH DA LỢN ====================
            mapOf("food_name" to "Bánh da lợn", "ingredient_name" to "Bột năng", "quantity" to 80, "unit" to "g"),
            mapOf("food_name" to "Bánh da lợn", "ingredient_name" to "Bột gạo", "quantity" to 20, "unit" to "g"),
            mapOf("food_name" to "Bánh da lợn", "ingredient_name" to "Đậu xanh", "quantity" to 80, "unit" to "g"),
            mapOf("food_name" to "Bánh da lợn", "ingredient_name" to "Nước cốt dừa", "quantity" to 100, "unit" to "ml"),

            // ==================== BÁNH FLAN ====================
            mapOf("food_name" to "Bánh flan", "ingredient_name" to "Trứng", "quantity" to 1, "unit" to "quả"),
            mapOf("food_name" to "Bánh flan", "ingredient_name" to "Sữa", "quantity" to 130, "unit" to "ml"),
            mapOf("food_name" to "Bánh flan", "ingredient_name" to "Đường", "quantity" to 35, "unit" to "g"),
            mapOf("food_name" to "Bánh flan", "ingredient_name" to "Caramel", "quantity" to 25, "unit" to "ml"),

            // ==================== BÁNH SU KEM ====================
            mapOf("food_name" to "Bánh su kem", "ingredient_name" to "Bột mì", "quantity" to 70, "unit" to "g"),
            mapOf("food_name" to "Bánh su kem", "ingredient_name" to "Trứng", "quantity" to 1, "unit" to "quả"),
            mapOf("food_name" to "Bánh su kem", "ingredient_name" to "Sữa", "quantity" to 90, "unit" to "ml"),
            mapOf("food_name" to "Bánh su kem", "ingredient_name" to "Bơ", "quantity" to 35, "unit" to "g"),
            mapOf("food_name" to "Bánh su kem", "ingredient_name" to "Đường", "quantity" to 25, "unit" to "g"),

            // ==================== BÁNH BAO ====================
            mapOf("food_name" to "Bánh bao", "ingredient_name" to "Bột mì", "quantity" to 120, "unit" to "g"),
            mapOf("food_name" to "Bánh bao", "ingredient_name" to "Thịt", "quantity" to 80, "unit" to "g"),
            mapOf("food_name" to "Bánh bao", "ingredient_name" to "Trứng cút", "quantity" to 1, "unit" to "quả"),
            mapOf("food_name" to "Bánh bao", "ingredient_name" to "Nấm mèo", "quantity" to 10, "unit" to "g"),

            // ==================== BÁNH ÍT LÁ GAI ====================
            mapOf("food_name" to "Bánh ít lá gai", "ingredient_name" to "Bột nếp", "quantity" to 120, "unit" to "g"),
            mapOf("food_name" to "Bánh ít lá gai", "ingredient_name" to "Đậu xanh", "quantity" to 80, "unit" to "g"),
            mapOf("food_name" to "Bánh ít lá gai", "ingredient_name" to "Dừa", "quantity" to 50, "unit" to "g"),
            mapOf("food_name" to "Bánh ít lá gai", "ingredient_name" to "Đường", "quantity" to 50, "unit" to "g"),

            // ==================== BÁNH BÈO ====================
            mapOf("food_name" to "Bánh bèo", "ingredient_name" to "Bột gạo", "quantity" to 80, "unit" to "g"),
            mapOf("food_name" to "Bánh bèo", "ingredient_name" to "Tôm khô", "quantity" to 20, "unit" to "g"),
            mapOf("food_name" to "Bánh bèo", "ingredient_name" to "Hành phi", "quantity" to 10, "unit" to "g"),

            // ==================== BÁNH NẬM ====================
            mapOf("food_name" to "Bánh nậm", "ingredient_name" to "Bột gạo", "quantity" to 80, "unit" to "g"),
            mapOf("food_name" to "Bánh nậm", "ingredient_name" to "Tôm", "quantity" to 30, "unit" to "g"),
            mapOf("food_name" to "Bánh nậm", "ingredient_name" to "Thịt", "quantity" to 30, "unit" to "g"),

            // ==================== BÁNH LỌC ====================
            mapOf("food_name" to "Bánh lọc", "ingredient_name" to "Bột năng", "quantity" to 100, "unit" to "g"),
            mapOf("food_name" to "Bánh lọc", "ingredient_name" to "Tôm", "quantity" to 50, "unit" to "g"),
            mapOf("food_name" to "Bánh lọc", "ingredient_name" to "Thịt", "quantity" to 40, "unit" to "g"),

            // ==================== BÁNH CANH ====================
            mapOf("food_name" to "Bánh canh", "ingredient_name" to "Bột gạo", "quantity" to 120, "unit" to "g"),
            mapOf("food_name" to "Bánh canh", "ingredient_name" to "Thịt", "quantity" to 80, "unit" to "g"),
            mapOf("food_name" to "Bánh canh", "ingredient_name" to "Rau ngò", "quantity" to 5, "unit" to "g"),

            // ==================== BÁNH HỎI ====================
            mapOf("food_name" to "Bánh hỏi", "ingredient_name" to "Bột gạo", "quantity" to 120, "unit" to "g"),
            mapOf("food_name" to "Bánh hỏi", "ingredient_name" to "Thịt nướng", "quantity" to 100, "unit" to "g"),
            mapOf("food_name" to "Bánh hỏi", "ingredient_name" to "Rau sống", "quantity" to 120, "unit" to "g"),

            // ==================== BÁNH CĂN ====================
            mapOf("food_name" to "Bánh căn", "ingredient_name" to "Bột gạo", "quantity" to 90, "unit" to "g"),
            mapOf("food_name" to "Bánh căn", "ingredient_name" to "Trứng", "quantity" to 1, "unit" to "quả"),
            mapOf("food_name" to "Bánh căn", "ingredient_name" to "Tôm", "quantity" to 45, "unit" to "g"),

            // ==================== BÁNH KHỌT ====================
            mapOf("food_name" to "Bánh khọt", "ingredient_name" to "Bột gạo", "quantity" to 80, "unit" to "g"),
            mapOf("food_name" to "Bánh khọt", "ingredient_name" to "Tôm", "quantity" to 50, "unit" to "g"),
            mapOf("food_name" to "Bánh khọt", "ingredient_name" to "Nước cốt dừa", "quantity" to 50, "unit" to "ml"),

            // ==================== BÁNH TIÊU ====================
            mapOf("food_name" to "Bánh tiêu", "ingredient_name" to "Bột mì", "quantity" to 100, "unit" to "g"),
            mapOf("food_name" to "Bánh tiêu", "ingredient_name" to "Đường", "quantity" to 12, "unit" to "g"),
            mapOf("food_name" to "Bánh tiêu", "ingredient_name" to "Mè", "quantity" to 10, "unit" to "g"),
            mapOf("food_name" to "Bánh tiêu", "ingredient_name" to "Men", "quantity" to 3, "unit" to "g"),
            mapOf("food_name" to "Bánh tiêu", "ingredient_name" to "Dầu ăn", "quantity" to 20, "unit" to "ml"),

            // ==================== BÁNH CAM ====================
            mapOf("food_name" to "Bánh cam", "ingredient_name" to "Bột nếp", "quantity" to 100, "unit" to "g"),
            mapOf("food_name" to "Bánh cam", "ingredient_name" to "Đậu xanh", "quantity" to 60, "unit" to "g"),
            mapOf("food_name" to "Bánh cam", "ingredient_name" to "Đường", "quantity" to 18, "unit" to "g"),
            mapOf("food_name" to "Bánh cam", "ingredient_name" to "Dầu chiên", "quantity" to 30, "unit" to "ml"),

            // ==================== BÁNH CHUỐI CHIÊN ====================
            mapOf("food_name" to "Bánh chuối chiên", "ingredient_name" to "Chuối", "quantity" to 150, "unit" to "g"),
            mapOf("food_name" to "Bánh chuối chiên", "ingredient_name" to "Bột mì", "quantity" to 90, "unit" to "g"),
            mapOf("food_name" to "Bánh chuối chiên", "ingredient_name" to "Đường", "quantity" to 12, "unit" to "g"),

            // ==================== BÁNH KHOAI ====================
            mapOf("food_name" to "Bánh khoai", "ingredient_name" to "Khoai", "quantity" to 100, "unit" to "g"),
            mapOf("food_name" to "Bánh khoai", "ingredient_name" to "Bột mì", "quantity" to 50, "unit" to "g"),
            mapOf("food_name" to "Bánh khoai", "ingredient_name" to "Đường", "quantity" to 12, "unit" to "g"),

            // ==================== BÁNH ĐÚC ====================
            mapOf("food_name" to "Bánh đúc", "ingredient_name" to "Bột gạo", "quantity" to 100, "unit" to "g"),
            mapOf("food_name" to "Bánh đúc", "ingredient_name" to "Thịt băm", "quantity" to 40, "unit" to "g"),
            mapOf("food_name" to "Bánh đúc", "ingredient_name" to "Mộc nhĩ", "quantity" to 10, "unit" to "g"),
            mapOf("food_name" to "Bánh đúc", "ingredient_name" to "Hành phi", "quantity" to 10, "unit" to "g"),
            // ==================== BÁNH PHU THÊ ====================
            mapOf("food_name" to "Bánh phu thê", "ingredient_name" to "Bột năng", "quantity" to 100, "unit" to "g"),
            mapOf("food_name" to "Bánh phu thê", "ingredient_name" to "Đậu xanh", "quantity" to 80, "unit" to "g"),
            mapOf("food_name" to "Bánh phu thê", "ingredient_name" to "Dừa", "quantity" to 50, "unit" to "g"),

            // ==================== BÁNH CỐM ====================
            mapOf("food_name" to "Bánh cốm", "ingredient_name" to "Cốm", "quantity" to 100, "unit" to "g"),
            mapOf("food_name" to "Bánh cốm", "ingredient_name" to "Đậu xanh", "quantity" to 60, "unit" to "g"),
            mapOf("food_name" to "Bánh cốm", "ingredient_name" to "Dừa", "quantity" to 20, "unit" to "g"),

            // ==================== BÁNH DÀY ====================
            mapOf("food_name" to "Bánh dày", "ingredient_name" to "Nếp", "quantity" to 150, "unit" to "g"),
            mapOf("food_name" to "Bánh dày", "ingredient_name" to "Đậu xanh", "quantity" to 60, "unit" to "g"),

            // ==================== BÁNH TAI YẾN ====================
            mapOf("food_name" to "Bánh tai yến", "ingredient_name" to "Bột gạo", "quantity" to 80, "unit" to "g"),
            mapOf("food_name" to "Bánh tai yến", "ingredient_name" to "Đường", "quantity" to 50, "unit" to "g"),
            mapOf("food_name" to "Bánh tai yến", "ingredient_name" to "Nước cốt dừa", "quantity" to 50, "unit" to "ml"),

            // ==================== BÁNH IN ====================
            mapOf("food_name" to "Bánh in", "ingredient_name" to "Bột nếp", "quantity" to 100, "unit" to "g"),
            mapOf("food_name" to "Bánh in", "ingredient_name" to "Đường", "quantity" to 50, "unit" to "g"),

            // ==================== CÀ PHÊ SỮA ĐÁ ====================
            mapOf("food_name" to "Cà phê sữa đá", "ingredient_name" to "Cà phê bột", "quantity" to 25, "unit" to "g"),
            mapOf("food_name" to "Cà phê sữa đá", "ingredient_name" to "Sữa đặc", "quantity" to 20, "unit" to "ml"),
            mapOf("food_name" to "Cà phê sữa đá", "ingredient_name" to "Đá viên", "quantity" to 180, "unit" to "g"),

            // ==================== TRÀ CHANH ====================
            mapOf("food_name" to "Trà chanh", "ingredient_name" to "Trà khô", "quantity" to 7, "unit" to "g"),
            mapOf("food_name" to "Trà chanh", "ingredient_name" to "Nước cốt chanh", "quantity" to 12, "unit" to "ml"),
            mapOf("food_name" to "Trà chanh", "ingredient_name" to "Đường", "quantity" to 20, "unit" to "g"),
            mapOf("food_name" to "Trà chanh", "ingredient_name" to "Đá viên", "quantity" to 180, "unit" to "g"),

            // ==================== TRÀ NÓNG ====================
            mapOf("food_name" to "Trà nóng", "ingredient_name" to "Trà khô", "quantity" to 7, "unit" to "g"),

            // ==================== SỮA ĐẬU NÀNH ====================
            mapOf("food_name" to "Sữa đậu nành", "ingredient_name" to "Đậu nành", "quantity" to 60, "unit" to "g"),
            mapOf("food_name" to "Sữa đậu nành", "ingredient_name" to "Đường", "quantity" to 20, "unit" to "g"),

            // ==================== TRÀ XANH ====================
            mapOf("food_name" to "Trà xanh", "ingredient_name" to "Trà xanh lá", "quantity" to 7, "unit" to "g"),
            mapOf("food_name" to "Trà xanh", "ingredient_name" to "Đường", "quantity" to 15, "unit" to "g"),

            // ==================== CÀ PHÊ ĐEN ====================
            mapOf("food_name" to "Cà phê đen", "ingredient_name" to "Cà phê bột", "quantity" to 25, "unit" to "g"),
            mapOf("food_name" to "Cà phê đen", "ingredient_name" to "Đường", "quantity" to 8, "unit" to "g"),
            mapOf("food_name" to "Cà phê đen", "ingredient_name" to "Đá viên", "quantity" to 180, "unit" to "g"),

            // ==================== TRÀ ĐÁ ====================
            mapOf("food_name" to "Trà đá", "ingredient_name" to "Trà khô", "quantity" to 5, "unit" to "g"),
            mapOf("food_name" to "Trà đá", "ingredient_name" to "Đá viên", "quantity" to 180, "unit" to "g"),

            // ==================== TRÀ GỪNG ====================
            mapOf("food_name" to "Trà gừng", "ingredient_name" to "Trà khô", "quantity" to 5, "unit" to "g"),
            mapOf("food_name" to "Trà gừng", "ingredient_name" to "Gừng", "quantity" to 12, "unit" to "g"),

            // ==================== NƯỚC MÍA ====================
            mapOf("food_name" to "Nước mía", "ingredient_name" to "Mía", "quantity" to 300, "unit" to "g"),

            // ==================== NƯỚC ÉP CAM ====================
            mapOf("food_name" to "Nước ép cam", "ingredient_name" to "Cam", "quantity" to 180, "unit" to "g"),
            mapOf("food_name" to "Nước ép cam", "ingredient_name" to "Đường", "quantity" to 15, "unit" to "g")
        )

        for (item in recipes) {

            db.collection("recipe_ingredients")
                .add(item)
                .addOnSuccessListener {
                    Log.d("INSERT_RECIPE", "Insert thành công")
                }
                .addOnFailureListener {
                    Log.e("INSERT_RECIPE", "Lỗi: ${it.message}")
                }
        }
    }
}