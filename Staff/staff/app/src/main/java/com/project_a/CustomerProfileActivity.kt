package com.project_a

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.project_a.UILogin.LoginActivity
import com.project_a.models.CartManager

class CustomerProfileActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var tvCustomerName: TextView
    private lateinit var tvCustomerEmail: TextView

    private var customerName = "Khách hàng"
    private var customerPhone = ""
    private var customerAddress = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_profile)

        tvCustomerName = findViewById(R.id.tvCustomerName)
        tvCustomerEmail = findViewById(R.id.tvCustomerEmail)

        // Load details
        loadCustomerProfile()

        // 1. Personal Info details
        findViewById<androidx.cardview.widget.CardView>(R.id.btnPersonalInfo).setOnClickListener {
            showPersonalInfoDialog()
        }

        // 2. Order History redirection
        findViewById<androidx.cardview.widget.CardView>(R.id.btnOrderHistory).setOnClickListener {
            val intent = Intent(this, CustomerOrderActivity::class.java)
            startActivity(intent)
        }

        // 3. Notifications toast
        findViewById<androidx.cardview.widget.CardView>(R.id.btnNotificationSetting).setOnClickListener {
            Toast.makeText(this, "Bạn không có thông báo mới nào", Toast.LENGTH_SHORT).show()
        }

        // 4. Logout trigger
        findViewById<androidx.cardview.widget.CardView>(R.id.btnSignOut).setOnClickListener {
            auth.signOut()
            CartManager.clear()
            Toast.makeText(this, "Đã đăng xuất tài khoản", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        setupBottomNavigation()
    }

    override fun onResume() {
        super.onResume()
        updateCartBadge()
    }

    private fun loadCustomerProfile() {
        val user = auth.currentUser
        if (user != null) {
            tvCustomerEmail.text = user.email ?: "Không xác định"

            db.collection("users")
                .document(user.uid)
                .get()
                .addOnSuccessListener { doc ->
                    if (doc != null && doc.exists()) {
                        customerName = doc.getString("user_name") ?: "Khách hàng"
                        customerPhone = doc.getString("user_phone") ?: "Chưa cập nhật"
                        customerAddress = doc.getString("address") ?: "Chưa cập nhật"

                        tvCustomerName.text = customerName
                    }
                }
                .addOnFailureListener { e ->
                    e.printStackTrace()
                    tvCustomerName.text = "Khách hàng"
                }
        }
    }

    private fun showPersonalInfoDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Thông tin cá nhân")
        val infoMessage = """
            Tên: $customerName
            Email: ${auth.currentUser?.email ?: ""}
            Số điện thoại: $customerPhone
            Địa chỉ: ${if (customerAddress.isEmpty()) "Chưa cập nhật" else customerAddress}
            Vai trò: Khách hàng
        """.trimIndent()
        builder.setMessage(infoMessage)
        builder.setPositiveButton("Đóng", null)
        builder.show()
    }

    private fun setupBottomNavigation() {
        val navHome = findViewById<LinearLayout>(R.id.navHome)
        val navMenu = findViewById<LinearLayout>(R.id.navMenu)
        val navCart = findViewById<LinearLayout>(R.id.navCart)
        val navOrder = findViewById<LinearLayout>(R.id.navOrder)
        val navProfile = findViewById<LinearLayout>(R.id.navProfile)

        // Highlight Profile tab (labeled as "Bàn" with table icon in nav bar)
        val ivNavProfile = findViewById<ImageView>(R.id.ivNavProfile)
        val tvNavProfile = findViewById<TextView>(R.id.tvNavProfile)
        ivNavProfile?.setColorFilter(Color.parseColor("#C47A3A"))
        tvNavProfile?.setTextColor(Color.parseColor("#C47A3A"))
        tvNavProfile?.setTypeface(null, Typeface.BOLD)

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
