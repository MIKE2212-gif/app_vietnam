package com.project_a.admin

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.project_a.R
import com.project_a.UILogin.LoginActivity

class AdminHomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_home)

        val menuUser      = findViewById<LinearLayout>(R.id.menuUser)
        val menuFood      = findViewById<LinearLayout>(R.id.menuFood)
        val menuWarehouse = findViewById<LinearLayout>(R.id.menuWarehouse) // Kho
        val btnLogout     = findViewById<ImageButton>(R.id.btnLogout)

        // 👉 Quản lý user
        menuUser.setOnClickListener {
            startActivity(Intent(this, UserManagementActivity::class.java))
        }

        // 👉 Quản lý món ăn
        menuFood.setOnClickListener {
            startActivity(Intent(this, FoodManagementActivity::class.java))
        }

        // 👉 Quản lý kho
        menuWarehouse.setOnClickListener {
            startActivity(Intent(this, StorageActivity::class.java))
        }

        // 👉 Đăng xuất
        btnLogout.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}