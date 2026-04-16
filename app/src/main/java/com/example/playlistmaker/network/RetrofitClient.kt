package com.example.playlistmaker.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val HOST_ADDRESS = "https://itunes.apple.com"

    val apiService: ApiService by lazy {
        instantiateRetrofit().create(ApiService::class.java)
    }

    private fun instantiateRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(HOST_ADDRESS)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}