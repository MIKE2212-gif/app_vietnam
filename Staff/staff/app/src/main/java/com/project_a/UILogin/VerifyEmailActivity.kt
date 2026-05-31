package com.project_a.UILogin

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.project_a.R
import com.project_a.UILogin.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class VerifyEmailActivity : AppCompatActivity() {

    private lateinit var otp1: EditText
    private lateinit var otp2: EditText
    private lateinit var otp3: EditText
    private lateinit var otp4: EditText
    private lateinit var otp5: EditText

    private lateinit var buttonVerify: Button
    private lateinit var textResend: TextView
    private lateinit var buttonBack: ImageView

    private lateinit var email: String

    private var isVerifying = false
    private var isResending = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_verify_email)

        otp1 = findViewById(R.id.otp1)
        otp2 = findViewById(R.id.otp2)
        otp3 = findViewById(R.id.otp3)
        otp4 = findViewById(R.id.otp4)
        otp5 = findViewById(R.id.otp5)

        buttonVerify = findViewById(R.id.buttonVerify)
        textResend = findViewById(R.id.textResend)

        // 🔙 BACK BUTTON (SAFE)
        buttonBack = findViewById(R.id.buttonBack)
        buttonBack.setOnClickListener {
            finish()
        }

        email = intent.getStringExtra("email") ?: ""

        if (email.isEmpty()) {
            Toast.makeText(this, "Email missing", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // ⭐ AUTO MOVE OTP
        setupOtpAutoMove()

        // ======================
        // VERIFY OTP
        // ======================
        buttonVerify.setOnClickListener {

            if (isVerifying) return@setOnClickListener

            val inputOTP =
                otp1.text.toString().trim() +
                        otp2.text.toString().trim() +
                        otp3.text.toString().trim() +
                        otp4.text.toString().trim() +
                        otp5.text.toString().trim()

            if (inputOTP.length != 5) {
                Toast.makeText(this, "Enter full OTP", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            isVerifying = true
            buttonVerify.isEnabled = false

            verifyOTP(email, inputOTP)
        }

        // ======================
        // RESEND OTP
        // ======================
        textResend.setOnClickListener {

            if (isResending) return@setOnClickListener

            isResending = true
            resendOTP(email)
        }
    }

    // ======================
    // AUTO OTP MOVE SYSTEM
    // ======================
    private fun setupOtpAutoMove() {

        val otpFields = listOf(otp1, otp2, otp3, otp4, otp5)

        for (i in otpFields.indices) {

            otpFields[i].addTextChangedListener(object : TextWatcher {

                override fun afterTextChanged(s: Editable?) {

                    if (s != null && s.length == 1) {
                        if (i < otpFields.size - 1) {
                            otpFields[i + 1].requestFocus()
                        }
                    }
                }

                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })

            otpFields[i].setOnKeyListener { _, keyCode, event ->

                if (keyCode == KeyEvent.KEYCODE_DEL &&
                    event.action == KeyEvent.ACTION_DOWN &&
                    otpFields[i].text.isEmpty()
                ) {
                    if (i > 0) {
                        otpFields[i - 1].requestFocus()
                        otpFields[i - 1].setText("")
                    }
                }
                false
            }
        }
    }

    // ======================
    // VERIFY OTP API
    // ======================
    private fun verifyOTP(email: String, otp: String) {

        val request = hashMapOf(
            "email" to email,
            "otp" to otp
        )

        RetrofitClient.api.verifyOtp(request)
            .enqueue(object : Callback<Map<String, Any>> {

                override fun onResponse(
                    call: Call<Map<String, Any>>,
                    response: Response<Map<String, Any>>
                ) {

                    isVerifying = false
                    buttonVerify.isEnabled = true

                    val result = response.body()
                    val success = result?.get("success") as? Boolean ?: false

                    if (response.isSuccessful && success) {

                        Toast.makeText(
                            this@VerifyEmailActivity,
                            "OTP Correct!",
                            Toast.LENGTH_SHORT
                        ).show()

                        val intent = Intent(
                            this@VerifyEmailActivity,
                            ResetPasswordActivity::class.java
                        )

                        intent.putExtra("email", email)
                        startActivity(intent)

                    } else {
                        clearOtp()
                        Toast.makeText(
                            this@VerifyEmailActivity,
                            "Wrong OTP!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<Map<String, Any>>, t: Throwable) {

                    isVerifying = false
                    buttonVerify.isEnabled = true

                    Toast.makeText(
                        this@VerifyEmailActivity,
                        "Error: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    // ======================
    // RESEND OTP API
    // ======================
    private fun resendOTP(email: String) {

        val request = hashMapOf("email" to email)

        RetrofitClient.api.sendOtp(request)
            .enqueue(object : Callback<Map<String, Any>> {

                override fun onResponse(
                    call: Call<Map<String, Any>>,
                    response: Response<Map<String, Any>>
                ) {

                    isResending = false

                    val result = response.body()
                    val success = result?.get("success") as? Boolean ?: false

                    Toast.makeText(
                        this@VerifyEmailActivity,
                        if (success) "OTP resent" else "Resend failed",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                override fun onFailure(call: Call<Map<String, Any>>, t: Throwable) {

                    isResending = false

                    Toast.makeText(
                        this@VerifyEmailActivity,
                        "Error: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    // ======================
    // CLEAR OTP
    // ======================
    private fun clearOtp() {
        otp1.setText("")
        otp2.setText("")
        otp3.setText("")
        otp4.setText("")
        otp5.setText("")
        otp1.requestFocus()
    }
}