package com.project_a.UILogin

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.project_a.R
import com.project_a.admin.AdminHomeActivity
import com.project_a.StaffTableActivity
import com.project_a.CustomerHomeActivity
import com.project_a.CustomerTableActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var loginButton: Button
    private lateinit var registerButton: Button
    private lateinit var forgotPasswordText: TextView

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // 1. Ánh xạ View
        emailEditText = findViewById(R.id.editTextEmail)
        passwordEditText = findViewById(R.id.editTextPassword)
        loginButton = findViewById(R.id.buttonLogin)
        registerButton = findViewById(R.id.buttonRegister)
        forgotPasswordText = findViewById(R.id.textForgotPassword)

        // 2. Tự động vào App nếu đã đăng nhập từ trước
        val currentUser = auth.currentUser
        if (currentUser != null) {
            Log.d("LOGIN_FLOW", "Đã đăng nhập: ${currentUser.email}")
            setLoading(true)
            checkUserRoleAndNavigate(currentUser.uid, currentUser.email ?: "")
        }

        // 3. Xử lý nút Đăng nhập
        loginButton.setOnClickListener {
            val emailRaw = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()

            if (emailRaw.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập Email và Mật khẩu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            setLoading(true)
            val emailLc = emailRaw.lowercase()

            // Bước A: Xác thực qua Firebase Auth (Hệ thống mật khẩu chính)
            auth.signInWithEmailAndPassword(emailLc, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val uid = auth.currentUser?.uid ?: ""
                        Log.d("LOGIN_FLOW", "Firebase Auth thành công: $emailLc")
                        checkUserRoleAndNavigate(uid, emailLc)
                    } else {
                        // Bước B: Nếu Firebase Auth lỗi, thử kiểm tra mật khẩu thủ công trong Firestore
                        Log.w("LOGIN_FLOW", "Firebase Auth lỗi: ${task.exception?.message}")
                        loginWithFirestoreFallback(emailRaw, emailLc, password, task.exception?.message ?: "Sai mật khẩu")
                    }
                }
        }

        registerButton.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        forgotPasswordText.setOnClickListener {
            try {
                startActivity(Intent(this, ForgotPasswordOptionActivity::class.java))
            } catch (e: Exception) {
                Toast.makeText(this, "Chức năng đang cập nhật", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loginWithFirestoreFallback(emailOrig: String, emailLc: String, pass: String, authError: String) {
        db.collection("users")
            .whereIn("user_email", listOf(emailOrig, emailLc))
            .get()
            .addOnSuccessListener { result ->
                if (!result.isEmpty) {
                    val doc = result.documents[0]
                    val dbPass = doc.getString("user_pass")
                    if (dbPass == pass) {
                        Log.d("LOGIN_FLOW", "Firestore Fallback thành công")
                        proceedToHome(doc.getString("user_role"))
                    } else {
                        showError("Đăng nhập thất bại: $authError")
                    }
                } else {
                    showError("Tài khoản không tồn tại hoặc sai mật khẩu")
                }
            }
            .addOnFailureListener { e ->
                showError("Lỗi kết nối cơ sở dữ liệu: ${e.message}")
            }
    }

    private fun checkUserRoleAndNavigate(uid: String, email: String) {
        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    proceedToHome(doc.getString("user_role"))
                } else {
                    // Nếu không tìm thấy UID, tìm theo Email
                    db.collection("users").whereIn("user_email", listOf(email, email.lowercase())).get()
                        .addOnSuccessListener { result ->
                            if (!result.isEmpty) {
                                proceedToHome(result.documents[0].getString("user_role"))
                            } else {
                                // Nếu đã Auth thành công mà không có data -> Mặc định là Khách hàng
                                Log.d("LOGIN_FLOW", "Không tìm thấy role, mặc định là customer")
                                proceedToHome("customer")
                            }
                        }
                        .addOnFailureListener { proceedToHome("customer") }
                }
            }
            .addOnFailureListener {
                proceedToHome("customer")
            }
    }

    private fun proceedToHome(role: String?) {
        val r = role?.lowercase()?.trim() ?: "customer"
        Log.d("LOGIN_FLOW", "Điều hướng với quyền: $r")

        val intent = when {
            r == "admin" -> Intent(this, AdminHomeActivity::class.java)
            r.contains("nhân viên") || r.contains("staff") || r.contains("nhan vien") -> 
                Intent(this, StaffTableActivity::class.java)
            else -> Intent(this, CustomerHomeActivity::class.java)
        }

        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun setLoading(isLoading: Boolean) {
        loginButton.isEnabled = !isLoading
        loginButton.text = if (isLoading) "Đang kiểm tra..." else "ĐĂNG NHẬP"
    }

    private fun showError(msg: String) {
        setLoading(false)
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
    }
}
