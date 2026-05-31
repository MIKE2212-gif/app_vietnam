package com.project_a.UILogin

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.project_a.R

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    private lateinit var usernameEditText: EditText
    private lateinit var phoneEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText

    private lateinit var registerButton: Button
    private lateinit var textViewLogin: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.register_login)

        auth = FirebaseAuth.getInstance()

        usernameEditText = findViewById(R.id.editTextUsername)
        phoneEditText    = findViewById(R.id.editTextPhone)
        emailEditText    = findViewById(R.id.editTextEmail)
        passwordEditText = findViewById(R.id.editTextPassword)
        registerButton   = findViewById(R.id.buttonRegister)
        textViewLogin    = findViewById(R.id.textViewLogin)

        registerButton.setOnClickListener {

            val username = usernameEditText.text.toString().trim()
            val phone    = phoneEditText.text.toString().trim()
            val email    = emailEditText.text.toString().trim().lowercase() // Luôn dùng chữ thường
            val password = passwordEditText.text.toString().trim()

            if (username.isEmpty() || phone.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                passwordEditText.error = "Mật khẩu phải từ 6 ký tự"
                return@setOnClickListener
            }

            registerButton.isEnabled = false
            registerButton.text = "Đang tạo tài khoản..."

            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        val uid = auth.currentUser?.uid
                        val userMap = hashMapOf(
                            "uid" to uid,
                            "user_name" to username,
                            "user_email" to email,
                            "user_phone" to phone,
                            "user_pass" to password,
                            "address" to "",
                            "status" to true,
                            "user_role" to "customer"
                        )

                        if (uid != null) {
                            FirebaseFirestore.getInstance()
                                .collection("users")
                                .document(uid)
                                .set(userMap)
                                .addOnSuccessListener {
                                    Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show()
                                    Handler(Looper.getMainLooper()).postDelayed({ navigateToLogin() }, 1500)
                                }
                                .addOnFailureListener {
                                    Toast.makeText(this, "Lỗi lưu dữ liệu: ${it.message}", Toast.LENGTH_LONG).show()
                                    registerButton.isEnabled = true
                                }
                        }
                    } else {
                        Toast.makeText(this, "Đăng ký thất bại: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                        registerButton.isEnabled = true
                        registerButton.text = "Register"
                    }
                }
        }

        textViewLogin.setOnClickListener { navigateToLogin() }
    }

    private fun navigateToLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
