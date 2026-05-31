package com.project_a.UILogin

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.project_a.R
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ForgotPasswordOptionActivity : AppCompatActivity() {

    private lateinit var emailEditText: EditText
    private lateinit var buttonReset: Button

    private var isProcessing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_option)

        emailEditText = findViewById(R.id.editTextEmail)
        buttonReset = findViewById(R.id.buttonReset)

        // =========================
        // BACK BUTTON (SAFE CHECK)
        // =========================
        val backBtn = findViewById<View?>(R.id.buttonBack)
        backBtn?.setOnClickListener {
            finish()
        }

        buttonReset.setOnClickListener {

            if (isProcessing) return@setOnClickListener

            val email = emailEditText.text.toString().trim()

            if (email.isEmpty()) {
                emailEditText.error = "Enter email"
                return@setOnClickListener
            }

            isProcessing = true
            buttonReset.isEnabled = false
            buttonReset.text = "Sending..."

            checkEmailExists(email)
        }
    }

    // =========================
    // CHECK EMAIL FIREBASE
    // =========================
    private fun checkEmailExists(email: String) {

        FirebaseFirestore.getInstance()
            .collection("users")
            .whereEqualTo("user_email", email)
            .get()
            .addOnSuccessListener { result ->

                if (!result.isEmpty) {

                    Handler(Looper.getMainLooper()).postDelayed({
                        sendOTP(email)
                    }, 800)

                } else {
                    resetButton()
                    Toast.makeText(this, "Email not found", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                resetButton()
                Toast.makeText(this, "Firebase error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // =========================
    // SEND OTP NODEJS
    // =========================
    private fun sendOTP(email: String) {

        val request = hashMapOf("email" to email)

        RetrofitClient.api.sendOtp(request)
            .enqueue(object : Callback<Map<String, Any>> {

                override fun onResponse(
                    call: Call<Map<String, Any>>,
                    response: Response<Map<String, Any>>
                ) {

                    resetButton()

                    val body = response.body()
                    val success = body?.get("success") as? Boolean ?: false

                    if (response.isSuccessful && success) {

                        Toast.makeText(
                            this@ForgotPasswordOptionActivity,
                            "OTP sent",
                            Toast.LENGTH_SHORT
                        ).show()

                        val intent = Intent(
                            this@ForgotPasswordOptionActivity,
                            VerifyEmailActivity::class.java
                        )

                        intent.putExtra("email", email)
                        startActivity(intent)

                    } else {
                        Toast.makeText(this@ForgotPasswordOptionActivity,
                            "Send OTP failed",
                            Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<Map<String, Any>>, t: Throwable) {
                    resetButton()
                    Toast.makeText(this@ForgotPasswordOptionActivity,
                        "Network error: ${t.message}",
                        Toast.LENGTH_LONG).show()
                }
            })
    }

    private fun resetButton() {
        isProcessing = false
        buttonReset.isEnabled = true
        buttonReset.text = "Reset Password"
    }
}