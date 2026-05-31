package com.project_a.UILogin

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {

    @POST("send-otp")
    fun sendOtp(
        @Body request: Map<String, String>
    ): Call<Map<String, Any>>

    @POST("verify-otp")
    fun verifyOtp(
        @Body request: Map<String, String>
    ): Call<Map<String, Any>>
}