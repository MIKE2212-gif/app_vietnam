package com.project_a

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.project_a.admin.FoodItem
import com.project_a.models.CartManager

class CustomerMenuActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    private lateinit var rvMenu: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var tabAll: TextView
    private lateinit var tabFood: TextView
    private lateinit var tabDrink: TextView
    private lateinit var tvEmptyMenu: TextView

    private val allFoods = mutableListOf<FoodItem>()
    private lateinit var adapter: CustomerMenuAdapter
    private var currentCategory = "all"
    private var isLoading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_menu)

        rvMenu = findViewById(R.id.rvMenu)
        etSearch = findViewById(R.id.etSearch)
        tabAll = findViewById(R.id.tabAll)
        tabFood = findViewById(R.id.tabFood)
        tabDrink = findViewById(R.id.tabDrink)

        // Set up RecyclerView
        adapter = CustomerMenuAdapter(mutableListOf()) { foodItem ->
            CartManager.add(foodItem)
            updateCartBadge()
            Toast.makeText(this, "Đã thêm ${foodItem.food_name} vào giỏ hàng", Toast.LENGTH_SHORT).show()
        }
        rvMenu.layoutManager = LinearLayoutManager(this)
        rvMenu.adapter = adapter

        // Set up Category click listeners
        tabAll.setOnClickListener { selectCategory("all") }
        tabFood.setOnClickListener { selectCategory("food") }
        tabDrink.setOnClickListener { selectCategory("drink") }

        // Set up Search listener
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                applyFilter()
            }
        })

        setupBottomNavigation()
        loadFoods()
    }

    override fun onResume() {
        super.onResume()
        updateCartBadge()
    }

    private fun loadFoods() {
        if (isLoading) return
        isLoading = true
        
        db.collection("foodlist")
            .whereEqualTo("is_available", true)
            .get()
            .addOnSuccessListener { snapshot ->
                allFoods.clear()
                for (doc in snapshot.documents) {
                    try {
                        allFoods.add(
                            FoodItem(
                                id = doc.id,
                                food_name = doc.getString("food_name") ?: "Không xác định",
                                price = doc.getLong("price") ?: 0L,
                                category_id = doc.getString("category_id") ?: "",
                                imageUrl = doc.getString("imageUrl") ?: "",
                                is_available = doc.getBoolean("is_available") ?: true
                            )
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                applyFilter()
                isLoading = false
            }
            .addOnFailureListener { e ->
                isLoading = false
                Toast.makeText(this, "Lỗi tải thực đơn: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun selectCategory(category: String) {
        currentCategory = category
        updateTabState(tabAll, category == "all")
        updateTabState(tabFood, category == "food")
        updateTabState(tabDrink, category == "drink")
        applyFilter()
    }

    private fun updateTabState(tab: TextView, isActive: Boolean) {
        if (isActive) {
            tab.setBackgroundResource(R.drawable.bg_floor_tab_active)
            tab.setTextColor(Color.WHITE)
            tab.setTypeface(null, Typeface.BOLD)
        } else {
            tab.setBackgroundResource(R.drawable.bg_menu_item)
            tab.setTextColor(Color.parseColor("#3A2A1A"))
            tab.setTypeface(null, Typeface.NORMAL)
        }
    }

    private fun applyFilter() {
        val query = etSearch.text.toString().trim()
        val filteredByCat = when (currentCategory) {
            "food" -> allFoods.filter { it.category_id.equals("food", ignoreCase = true) }
            "drink" -> allFoods.filter { it.category_id.equals("drink", ignoreCase = true) }
            else -> allFoods.toList()
        }

        val finalResult = if (query.isEmpty()) {
            filteredByCat
        } else {
            filteredByCat.filter { it.food_name.contains(query, ignoreCase = true) }
        }

        adapter.updateList(finalResult)
    }

    private fun setupBottomNavigation() {
        val navHome = findViewById<LinearLayout>(R.id.navHome)
        val navMenu = findViewById<LinearLayout>(R.id.navMenu)
        val navCart = findViewById<LinearLayout>(R.id.navCart)
        val navOrder = findViewById<LinearLayout>(R.id.navOrder)
        val navProfile = findViewById<LinearLayout>(R.id.navProfile)

        // Highlight Menu tab
        val ivNavMenu = findViewById<ImageView>(R.id.ivNavMenu)
        val tvNavMenu = findViewById<TextView>(R.id.tvNavMenu)
        ivNavMenu?.setColorFilter(Color.parseColor("#C47A3A"))
        tvNavMenu?.setTextColor(Color.parseColor("#C47A3A"))
        tvNavMenu?.setTypeface(null, Typeface.BOLD)

        navHome?.setOnClickListener {
            val intent = Intent(this, CustomerHomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
        }

        navCart?.setOnClickListener {
            val intent = Intent(this, CustomerCartActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
        }

        navOrder?.setOnClickListener {
            val intent = Intent(this, CustomerOrderActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
        }

        navProfile?.setOnClickListener {
            val intent = Intent(this, CustomerProfileActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
        }
    }

    private fun updateCartBadge() {
        val count = CartManager.getItems().sumOf { it.quantity }
        val tvBadge = findViewById<TextView>(R.id.tvCartBadge)
        if (count > 0) {
            tvBadge.visibility = TextView.VISIBLE
            tvBadge.text = count.toString()
        } else {
            tvBadge.visibility = TextView.GONE
        }
    }
}
