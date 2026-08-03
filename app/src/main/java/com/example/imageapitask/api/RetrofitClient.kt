package com.example.imageapitask.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class RetrofitClient private constructor() {
    companion object {
        private var instance: RetrofitClient? = null
        private var myApiServices: ApiServices? = null

        @Synchronized
        fun getInstance(): RetrofitClient? {
            if (instance == null) {
                instance = RetrofitClient()
            }
            return instance
        }
    }

    init {
        val retrofit: Retrofit = Retrofit.Builder().baseUrl(Constants.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        myApiServices = retrofit.create(
            ApiServices::
            class.java
        )
    }

    fun getMyApi(): ApiServices? {
        return myApiServices
    }
}
