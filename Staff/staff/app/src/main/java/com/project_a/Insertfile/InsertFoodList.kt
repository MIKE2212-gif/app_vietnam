package com.project_a.Insertfile

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class InsertFoodList {

    fun insertAll() {
        val db = FirebaseFirestore.getInstance()

        val foods = listOf(

            mapOf("food_name" to "Bánh mì", "price" to 15000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970688/banhmi.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh xèo", "price" to 30000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970696/banhxeo.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh cuốn", "price" to 25000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970693/banhcuon.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh giò", "price" to 20000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970697/banhgio.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh tét", "price" to 50000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970693/banhtet.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh chưng", "price" to 50000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970689/banhchung.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh bò", "price" to 20000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970684/banhbo.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh da lợn", "price" to 20000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970692/banhdalon.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh flan", "price" to 20000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970695/banhflan.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh su kem", "price" to 25000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970696/banhxu.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh bao", "price" to 20000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970684/banhbao.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh ít lá gai", "price" to 25000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970686/banhitlagai.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh bèo", "price" to 20000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970690/banhbeo.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh nậm", "price" to 20000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970690/banhnam.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh lọc", "price" to 20000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970687/banhloc.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh canh", "price" to 30000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970691/banhcanh.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh hỏi", "price" to 30000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970698/banhhoi.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh căn", "price" to 25000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970690/banhcan.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh khọt", "price" to 30000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970683/banhkhot.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh tiêu", "price" to 15000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970695/banhtieu.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh cam", "price" to 15000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970685/banhcam.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh chuối chiên", "price" to 15000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970690/banhchuoi.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh khoai", "price" to 15000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970682/banhkhoai.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh đúc", "price" to 20000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970695/banhduc.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh phu thê", "price" to 30000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970692/banhphuthe.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh cốm", "price" to 30000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970691/banhcom.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh dày", "price" to 20000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970693/banhday.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh tai yến", "price" to 20000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970695/banhtaiyen.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Bánh in", "price" to 20000, "category_id" to "food", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777970685/banhin.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            // ===== DRINK =====

            mapOf("food_name" to "Cà phê sữa đá", "price" to 20000, "category_id" to "drink", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777999653/caphesua.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Trà chanh", "price" to 15000, "category_id" to "drink", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777999655/trachanh.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Trà nóng", "price" to 10000, "category_id" to "drink", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777999657/tranong.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Sữa đậu nành", "price" to 18000, "category_id" to "drink", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777999655/suadaunanh.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Trà xanh", "price" to 15000, "category_id" to "drink", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777999658/traxanh.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Cà phê đen", "price" to 20000, "category_id" to "drink", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777999652/capheden.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Trà đá", "price" to 10000, "category_id" to "drink", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777999656/trada.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Trà gừng", "price" to 15000, "category_id" to "drink", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777999656/tragung.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Nước mía", "price" to 15000, "category_id" to "drink", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777999654/nuocmia.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp()),

            mapOf("food_name" to "Nước ép cam", "price" to 25000, "category_id" to "drink", "imageUrl" to "https://res.cloudinary.com/dyh91atuk/image/upload/q_auto/f_auto/v1777999654/nuoccam.jpg", "is_available" to true, "created_at" to FieldValue.serverTimestamp())
        )

        for (food in foods) {
            db.collection("foodlist").add(food)
        }
    }
}