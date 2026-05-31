package com.project_a.imagefood

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class CloudinaryRepository {

    suspend fun uploadImage(imageUri: Uri, context: Context): String? {
        return withContext(Dispatchers.IO) {
            try {
                val inputStream = context.contentResolver.openInputStream(imageUri)
                val file = File(context.cacheDir, "upload.jpg")

                file.outputStream().use {
                    inputStream?.copyTo(it)
                }

                val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                val body = MultipartBody.Part.createFormData("file", file.name, requestFile)

                val preset = "ml_default" // 🔥 sửa preset của bạn
                    .toRequestBody("text/plain".toMediaTypeOrNull())

                val response = RetrofitInstance.api.uploadImage(body, preset)

                if (response.isSuccessful) {
                    response.body()?.secure_url
                } else {
                    null
                }

            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }
}