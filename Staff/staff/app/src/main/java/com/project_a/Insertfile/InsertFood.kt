package com.project_a.Insertfile

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class InsertFood {

    fun insertAll() {
        val db = FirebaseFirestore.getInstance()

        val ingredients = listOf(

            // ==================== BREAD ====================
            mapOf(
                "name_vi" to "Bánh mì",
                "name_en" to "Bread",
                "category" to "Food",
                "unit" to "piece",
                "stock_quantity" to 15,
                "minimum_quantity" to 5,
                "created_at" to FieldValue.serverTimestamp()
            ),

            // ==================== FLOUR ====================
            mapOf(
                "name_vi" to "Bột gạo",
                "name_en" to "Rice flour",
                "category" to "Flour",
                "unit" to "g",
                "stock_quantity" to 2700,
                "minimum_quantity" to 900,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Bột mì",
                "name_en" to "Wheat flour",
                "category" to "Flour",
                "unit" to "g",
                "stock_quantity" to 450,
                "minimum_quantity" to 150,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Bột năng",
                "name_en" to "Tapioca starch",
                "category" to "Flour",
                "unit" to "g",
                "stock_quantity" to 750,
                "minimum_quantity" to 250,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Bột nếp",
                "name_en" to "Glutinous rice flour",
                "category" to "Flour",
                "unit" to "g",
                "stock_quantity" to 600,
                "minimum_quantity" to 200,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Bột bắp",
                "name_en" to "Cornstarch",
                "category" to "Flour",
                "unit" to "g",
                "stock_quantity" to 300,
                "minimum_quantity" to 100,
                "created_at" to FieldValue.serverTimestamp()
            ),

            // ==================== MEAT ====================
            mapOf(
                "name_vi" to "Thịt heo quay",
                "name_en" to "Roast pork",
                "category" to "Meat",
                "unit" to "g",
                "stock_quantity" to 1500,
                "minimum_quantity" to 500,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Thịt băm",
                "name_en" to "Minced pork",
                "category" to "Meat",
                "unit" to "g",
                "stock_quantity" to 1200,
                "minimum_quantity" to 400,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Thịt nướng",
                "name_en" to "Grilled pork",
                "category" to "Meat",
                "unit" to "g",
                "stock_quantity" to 1500,
                "minimum_quantity" to 500,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Chả lụa",
                "name_en" to "Vietnamese pork sausage",
                "category" to "Meat",
                "unit" to "g",
                "stock_quantity" to 1000,
                "minimum_quantity" to 300,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Tôm",
                "name_en" to "Shrimp",
                "category" to "Seafood",
                "unit" to "g",
                "stock_quantity" to 1500,
                "minimum_quantity" to 500,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Tôm khô",
                "name_en" to "Dried shrimp",
                "category" to "Seafood",
                "unit" to "g",
                "stock_quantity" to 300,
                "minimum_quantity" to 100,
                "created_at" to FieldValue.serverTimestamp()
            ),

            // ==================== EGGS ====================
            mapOf(
                "name_vi" to "Trứng",
                "name_en" to "Egg",
                "category" to "Protein",
                "unit" to "piece",
                "stock_quantity" to 18,
                "minimum_quantity" to 6,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Trứng cút",
                "name_en" to "Quail egg",
                "category" to "Protein",
                "unit" to "piece",
                "stock_quantity" to 30,
                "minimum_quantity" to 10,
                "created_at" to FieldValue.serverTimestamp()
            ),

            // ==================== VEGETABLE ====================
            mapOf(
                "name_vi" to "Dưa leo",
                "name_en" to "Cucumber",
                "category" to "Vegetable",
                "unit" to "g",
                "stock_quantity" to 900,
                "minimum_quantity" to 300,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Đồ chua",
                "name_en" to "Pickles",
                "category" to "Vegetable",
                "unit" to "g",
                "stock_quantity" to 900,
                "minimum_quantity" to 300,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Rau ngò",
                "name_en" to "Coriander",
                "category" to "Vegetable",
                "unit" to "g",
                "stock_quantity" to 100,
                "minimum_quantity" to 30,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Rau sống",
                "name_en" to "Mixed greens",
                "category" to "Vegetable",
                "unit" to "g",
                "stock_quantity" to 3600,
                "minimum_quantity" to 1200,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Giá",
                "name_en" to "Bean sprouts",
                "category" to "Vegetable",
                "unit" to "g",
                "stock_quantity" to 1000,
                "minimum_quantity" to 350,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Ớt",
                "name_en" to "Chili",
                "category" to "Vegetable",
                "unit" to "g",
                "stock_quantity" to 150,
                "minimum_quantity" to 50,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Mộc nhĩ",
                "name_en" to "Wood ear mushroom",
                "category" to "Vegetable",
                "unit" to "g",
                "stock_quantity" to 150,
                "minimum_quantity" to 50,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Nấm mèo",
                "name_en" to "Black fungus",
                "category" to "Vegetable",
                "unit" to "g",
                "stock_quantity" to 300,
                "minimum_quantity" to 100,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Hành phi",
                "name_en" to "Fried shallot",
                "category" to "Topping",
                "unit" to "g",
                "stock_quantity" to 300,
                "minimum_quantity" to 100,
                "created_at" to FieldValue.serverTimestamp()
            ),

            // ==================== GRAIN ====================
            mapOf(
                "name_vi" to "Nếp",
                "name_en" to "Glutinous rice",
                "category" to "Grain",
                "unit" to "g",
                "stock_quantity" to 3000,
                "minimum_quantity" to 1000,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Đậu xanh",
                "name_en" to "Mung bean",
                "category" to "Bean",
                "unit" to "g",
                "stock_quantity" to 900,
                "minimum_quantity" to 300,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Đậu nành",
                "name_en" to "Soybean",
                "category" to "Bean",
                "unit" to "g",
                "stock_quantity" to 600,
                "minimum_quantity" to 200,
                "created_at" to FieldValue.serverTimestamp()
            ),

            // ==================== SWEET ====================
            mapOf(
                "name_vi" to "Đường",
                "name_en" to "Sugar",
                "category" to "Spice",
                "unit" to "g",
                "stock_quantity" to 600,
                "minimum_quantity" to 200,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Dừa",
                "name_en" to "Coconut",
                "category" to "Fruit",
                "unit" to "g",
                "stock_quantity" to 600,
                "minimum_quantity" to 200,
                "created_at" to FieldValue.serverTimestamp()
            ),

            // ==================== SAUCE ====================
            mapOf(
                "name_vi" to "Nước mắm",
                "name_en" to "Fish sauce",
                "category" to "Sauce",
                "unit" to "ml",
                "stock_quantity" to 540,
                "minimum_quantity" to 180,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Mayonnaise",
                "name_en" to "Mayonnaise",
                "category" to "Sauce",
                "unit" to "ml",
                "stock_quantity" to 300,
                "minimum_quantity" to 100,
                "created_at" to FieldValue.serverTimestamp()
            ),

            // ==================== DRINK ====================
            mapOf(
                "name_vi" to "Sữa đặc",
                "name_en" to "Condensed milk",
                "category" to "Dairy",
                "unit" to "ml",
                "stock_quantity" to 240,
                "minimum_quantity" to 80,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Sữa tươi",
                "name_en" to "Fresh milk",
                "category" to "Dairy",
                "unit" to "ml",
                "stock_quantity" to 600,
                "minimum_quantity" to 200,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Nước cốt dừa",
                "name_en" to "Coconut milk",
                "category" to "Dairy",
                "unit" to "ml",
                "stock_quantity" to 1500,
                "minimum_quantity" to 500,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Cà phê bột",
                "name_en" to "Ground coffee",
                "category" to "Drink",
                "unit" to "g",
                "stock_quantity" to 225,
                "minimum_quantity" to 75,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Trà khô",
                "name_en" to "Tea leaves",
                "category" to "Drink",
                "unit" to "g",
                "stock_quantity" to 60,
                "minimum_quantity" to 20,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Nước lọc",
                "name_en" to "Water",
                "category" to "Liquid",
                "unit" to "ml",
                "stock_quantity" to 3000,
                "minimum_quantity" to 1000,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Đá viên",
                "name_en" to "Ice cube",
                "category" to "Other",
                "unit" to "g",
                "stock_quantity" to 5000,
                "minimum_quantity" to 1500,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Bơ",
                "name_en" to "Butter",
                "category" to "Dairy",
                "unit" to "g",
                "stock_quantity" to 300,
                "minimum_quantity" to 100,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Caramel",
                "name_en" to "Caramel",
                "category" to "Flavor",
                "unit" to "g",
                "stock_quantity" to 150,
                "minimum_quantity" to 50,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Cam",
                "name_en" to "Orange",
                "category" to "Fruit",
                "unit" to "g",
                "stock_quantity" to 900,
                "minimum_quantity" to 300,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Chuối",
                "name_en" to "Banana",
                "category" to "Fruit",
                "unit" to "g",
                "stock_quantity" to 600,
                "minimum_quantity" to 200,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Cốm",
                "name_en" to "Green rice",
                "category" to "Grain",
                "unit" to "g",
                "stock_quantity" to 300,
                "minimum_quantity" to 100,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Dầu ăn",
                "name_en" to "Cooking oil",
                "category" to "Oil",
                "unit" to "ml",
                "stock_quantity" to 600,
                "minimum_quantity" to 200,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Dầu chiên",
                "name_en" to "Frying oil",
                "category" to "Oil",
                "unit" to "ml",
                "stock_quantity" to 600,
                "minimum_quantity" to 200,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Gừng",
                "name_en" to "Ginger",
                "category" to "Spice",
                "unit" to "g",
                "stock_quantity" to 300,
                "minimum_quantity" to 100,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Khoai",
                "name_en" to "Potato",
                "category" to "Vegetable",
                "unit" to "g",
                "stock_quantity" to 600,
                "minimum_quantity" to 200,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Lá dứa",
                "name_en" to "Pandan leaf",
                "category" to "Herb",
                "unit" to "g",
                "stock_quantity" to 150,
                "minimum_quantity" to 50,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Lá gai",
                "name_en" to "Ramie leaf",
                "category" to "Herb",
                "unit" to "g",
                "stock_quantity" to 150,
                "minimum_quantity" to 50,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Mè",
                "name_en" to "Sesame",
                "category" to "Seed",
                "unit" to "g",
                "stock_quantity" to 150,
                "minimum_quantity" to 50,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Men",
                "name_en" to "Yeast",
                "category" to "Other",
                "unit" to "g",
                "stock_quantity" to 30,
                "minimum_quantity" to 10,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Mía",
                "name_en" to "Sugarcane",
                "category" to "Fruit",
                "unit" to "g",
                "stock_quantity" to 900,
                "minimum_quantity" to 300,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Nước cốt chanh",
                "name_en" to "Lime juice",
                "category" to "Liquid",
                "unit" to "ml",
                "stock_quantity" to 300,
                "minimum_quantity" to 100,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Trà sen",
                "name_en" to "Lotus tea",
                "category" to "Drink",
                "unit" to "g",
                "stock_quantity" to 60,
                "minimum_quantity" to 20,
                "created_at" to FieldValue.serverTimestamp()
            ),

            mapOf(
                "name_vi" to "Trà xanh",
                "name_en" to "Green tea",
                "category" to "Drink",
                "unit" to "g",
                "stock_quantity" to 60,
                "minimum_quantity" to 20,
                "created_at" to FieldValue.serverTimestamp()
            ),
        )

        for (item in ingredients) {
            db.collection("Storage").add(item)
        }
    }
}