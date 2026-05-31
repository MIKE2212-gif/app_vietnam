package com.project_a

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.project_a.models.CartManager
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CustomerCartActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var rvCart: RecyclerView
    private lateinit var etNotes: EditText
    private lateinit var tvTotalPrice: TextView
    private lateinit var btnOrder: Button
    private lateinit var tvEmptyCart: TextView
    private lateinit var adapter: CustomerCartAdapter

    private var customerName: String = "Khách hàng"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_cart)

        rvCart = findViewById(R.id.rvCart)
        etNotes = findViewById(R.id.etNotes)
        tvTotalPrice = findViewById(R.id.tvTotalPrice)
        btnOrder = findViewById(R.id.btnOrder)
        tvEmptyCart = findViewById(R.id.tvEmptyCart)

        // Setup Back button
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Set up RecyclerView
        adapter = CustomerCartAdapter(CartManager.getItems()) {
            updateCartUI()
        }
        rvCart.layoutManager = LinearLayoutManager(this)
        rvCart.adapter = adapter

        // Set up Order button click
        btnOrder.setOnClickListener {
            placeOrder()
        }

        // Load customer name
        loadCustomerName()

        setupBottomNavigation()
    }

    override fun onResume() {
        super.onResume()
        updateCartUI()
        updateCartBadge()
    }

    private fun loadCustomerName() {
        val user = auth.currentUser
        if (user != null) {
            db.collection("users")
                .document(user.uid)
                .get()
                .addOnSuccessListener { doc ->
                    if (doc != null && doc.exists()) {
                        customerName = doc.getString("user_name") ?: "Khách hàng"
                    }
                }
                .addOnFailureListener { e ->
                    e.printStackTrace()
                }
        }
    }

    private fun updateCartUI() {
        val items = CartManager.getItems()
        if (items.isEmpty()) {
            tvEmptyCart.visibility = View.VISIBLE
            rvCart.visibility = View.GONE
            btnOrder.isEnabled = false
            btnOrder.alpha = 0.5f
        } else {
            tvEmptyCart.visibility = View.GONE
            rvCart.visibility = View.VISIBLE
            btnOrder.isEnabled = true
            btnOrder.alpha = 1.0f
        }

        val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))
        tvTotalPrice.text = "${formatter.format(CartManager.getTotalPrice())} đ"
        updateCartBadge()
    }

    private fun placeOrder() {
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để đặt hàng", Toast.LENGTH_SHORT).show()
            return
        }

        val items = CartManager.getItems()
        if (items.isEmpty()) {
            Toast.makeText(this, "Giỏ hàng trống", Toast.LENGTH_SHORT).show()
            return
        }

        btnOrder.isEnabled = false
        btnOrder.text = "Đang xử lý..."

        // Format items summary
        val summary = items.joinToString(", ") { "${it.quantity} ${it.foodItem.food_name}" }

        // Get current time string (e.g. 10:30 AM)
        val cal = Calendar.getInstance()
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.US)
        val timeString = timeFormat.format(cal.time)

        // Compile order items list map
        val itemsMapList = items.map {
            mapOf(
                "food_id" to it.foodItem.id,
                "food_name" to it.foodItem.food_name,
                "quantity" to it.quantity,
                "price" to it.foodItem.price
            )
        }

        val notesText = etNotes.text.toString().trim()

        val orderData = hashMapOf(
            "user_id" to user.uid,
            "user_name" to customerName,
            "user_email" to (user.email ?: ""),
            "table" to CartManager.selectedTable,
            "items_summary" to summary,
            "total_price" to CartManager.getTotalPrice(),
            "notes" to notesText,
            "status" to "Đang nấu",
            "time_string" to timeString,
            "items" to itemsMapList,
            "created_at" to FieldValue.serverTimestamp()
        )

        db.collection("orders")
            .add(orderData)
            .addOnSuccessListener {
                Toast.makeText(this, "Đặt hàng thành công!", Toast.LENGTH_LONG).show()
                CartManager.clear()
                etNotes.setText("")
                btnOrder.isEnabled = true
                btnOrder.text = "Đặt hàng"
                
                // Redirect to Orders Activity
                val intent = Intent(this, CustomerOrderActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .addOnFailureListener { e ->
                btnOrder.isEnabled = true
                btnOrder.text = "Đặt hàng"
                Toast.makeText(this, "Đặt hàng thất bại: ${e.message}", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }
    }

    private fun setupBottomNavigation() {
        val navHome = findViewById<LinearLayout>(R.id.navHome)
        val navMenu = findViewById<LinearLayout>(R.id.navMenu)
        val navCart = findViewById<LinearLayout>(R.id.navCart)
        val navOrder = findViewById<LinearLayout>(R.id.navOrder)
        val navProfile = findViewById<LinearLayout>(R.id.navProfile)

        // Highlight Cart tab
        val ivNavCart = findViewById<ImageView>(R.id.ivNavCart)
        val tvNavCart = findViewById<TextView>(R.id.tvNavCart)
        ivNavCart?.setColorFilter(Color.parseColor("#C47A3A"))
        tvNavCart?.setTextColor(Color.parseColor("#C47A3A"))
        tvNavCart?.setTypeface(null, Typeface.BOLD)

        navHome?.setOnClickListener {
            val intent = Intent(this, CustomerHomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
        }

        navMenu?.setOnClickListener {
            val intent = Intent(this, CustomerMenuActivity::class.java)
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
