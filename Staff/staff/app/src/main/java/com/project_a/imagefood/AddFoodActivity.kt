package com.project_a.imagefood

import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class AddFoodActivity : AppCompatActivity() {

    private val repository = CloudinaryRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // giả sử bạn đã có imageUri
    }

    private fun upload(imageUri: Uri) {
        lifecycleScope.launch {
            val imageUrl = repository.uploadImage(imageUri, this@AddFoodActivity)

            if (imageUrl != null) {
                Log.d("UPLOAD_SUCCESS", imageUrl)
            } else {
                Log.e("UPLOAD_FAIL", "Upload thất bại")
            }
        }
    }
}