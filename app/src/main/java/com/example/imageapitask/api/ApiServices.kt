package com.example.imageapitask.api

import com.example.imageapitask.response.UploadResponse
import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ApiServices {
    @Multipart
    @POST(Endpoints.uploadEndpoint)
    fun uploadFile(
        @Part filePart: MultipartBody.Part
    ): Call<UploadResponse>
}