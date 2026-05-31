package com.project_a

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.project_a.UILogin.LoginActivity

class StaffProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_staff_profile)

        // Khởi tạo và làm nổi bật tab "Tôi"
        setupBottomNavigation()

        // Hiển thị thông tin thực tế từ Firebase
        loadStaffProfile()

        // Xử lý sự kiện đăng xuất
        findViewById<Button>(R.id.btnLogout)?.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            Toast.makeText(this, "Đã đăng xuất tài khoản", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun loadStaffProfile() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            val tvEmail = findViewById<TextView>(R.id.tvStaffEmail)
            tvEmail?.text = user.email

            FirebaseFirestore.getInstance().collection("users")
                .document(user.uid)
                .get()
                .addOnSuccessListener { doc ->
                    if (doc != null && doc.exists()) {
                        val name = doc.getString("user_name")
                        val phone = doc.getString("user_phone")
                        val role = doc.getString("user_role")

                        if (!name.isNullOrEmpty()) {
                            findViewById<TextView>(R.id.tvStaffName)?.text = name
                        }
                        if (!phone.isNullOrEmpty()) {
                            findViewById<TextView>(R.id.tvStaffPhone)?.text = phone
                        }
                        if (!role.isNullOrEmpty()) {
                            val roleDisplay = when (role.lowercase().trim()) {
                                "admin" -> "Quản trị viên"
                                "nhân viên", "staff", "nhan vien" -> "Nhân viên Phục vụ"
                                else -> "Khách hàng / Khác"
                            }
                            findViewById<TextView>(R.id.tvStaffRole)?.text = roleDisplay
                        }
                    }
                }
        }
    }

    private fun setupBottomNavigation() {
        val navTable = findViewById<LinearLayout>(R.id.navTable)
        val navRequest = findViewById<LinearLayout>(R.id.navRequest)
        val navMenu = findViewById<LinearLayout>(R.id.navMenu)
        val navProfile = findViewById<LinearLayout>(R.id.navProfile)

        // Nổi bật tab Tôi
        val ivNavProfile = findViewById<ImageView>(R.id.ivNavProfile)
        val tvNavProfile = findViewById<TextView>(R.id.tvNavProfile)
        ivNavProfile?.setColorFilter(Color.parseColor("#C47A3A"))
        tvNavProfile?.setTextColor(Color.parseColor("#C47A3A"))
        tvNavProfile?.setTypeface(null, Typeface.BOLD)

        // Các tab khác ở chế độ thường
        findViewById<ImageView>(R.id.ivNavTable)?.setColorFilter(Color.BLACK)
        findViewById<ImageView>(R.id.ivNavRequest)?.setColorFilter(Color.BLACK)
        findViewById<ImageView>(R.id.ivNavMenu)?.setColorFilter(Color.BLACK)

        // Cài đặt click chuyển màn hình
        navTable?.setOnClickListener {
            val intent = Intent(this, StaffTableActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
        }

        navRequest?.setOnClickListener {
            val intent = Intent(this, StaffTableRequestDetailActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
        }

        navMenu?.setOnClickListener {
            val intent = Intent(this, StaffOrderActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
        }
    }
}
