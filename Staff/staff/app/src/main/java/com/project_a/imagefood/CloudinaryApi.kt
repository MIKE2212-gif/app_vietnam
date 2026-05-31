package com.project_a.imagefood

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface CloudinaryApi {

    @Multipart
    @POST("v1_1/dyh91atuk/image/upload")  //
    suspend fun uploadImage(
        @Part file: MultipartBody.Part,
        @Part("upload_preset") preset: RequestBody
    ): Response<CloudinaryResponse>
}