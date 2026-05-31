package com.project_a.UILogin

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.project_a.R

class ResetPasswordActivity : AppCompatActivity() {

    private lateinit var newPass: EditText
    private lateinit var confirmPass: EditText
    private lateinit var button: Button
    private lateinit var buttonBack: ImageView   // 🔥 THÊM BACK BUTTON

    private lateinit var email: String
    private var isUpdating = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reset_password)

        newPass = findViewById(R.id.editNewPassword)
        confirmPass = findViewById(R.id.editConfirmPassword)
        button = findViewById(R.id.buttonResetPassword)

        // 🔙 BACK BUTTON (TRÁNH CRASH)
        buttonBack = findViewById(R.id.buttonBack)
        buttonBack.setOnClickListener {
            finish()
        }

        email = intent.getStringExtra("email") ?: ""

        if (email.isEmpty()) {
            Toast.makeText(this, "Email not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        button.setOnClickListener {

            if (isUpdating) return@setOnClickListener

            val pass1 = newPass.text.toString().trim()
            val pass2 = confirmPass.text.toString().trim()

            if (pass1.isEmpty()) {
                newPass.error = "Enter password"
                return@setOnClickListener
            }

            if (pass1.length < 6) {
                newPass.error = "At least 6 characters"
                return@setOnClickListener
            }

            if (pass1 != pass2) {
                confirmPass.error = "Password not match"
                return@setOnClickListener
            }

            isUpdating = true
            button.isEnabled = false
            button.text = "Updating..."

            updatePasswordToFirestore(email, pass1)
        }
    }

    // =========================
    // UPDATE FIRESTORE
    // =========================
    private fun updatePasswordToFirestore(email: String, newPass: String) {

        FirebaseFirestore.getInstance()
            .collection("users")
            .whereEqualTo("user_email", email)
            .get()
            .addOnSuccessListener { result ->

                if (!result.isEmpty) {

                    for (doc in result.documents) {
                        doc.reference.update("user_pass", newPass)
                    }

                    Toast.makeText(this, "Password updated!", Toast.LENGTH_SHORT).show()

                    val intent = Intent(this, LoginActivity::class.java)
                    intent.flags =
                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)

                } else {
                    resetUI()
                    Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {

                resetUI()
                Toast.makeText(this, "Firebase error: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun resetUI() {
        isUpdating = false
        button.isEnabled = true
        button.text = "Reset Password"
    }
}