package com.example.graduationfirst.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object TransGuideApiClient {
    private const val BASE_URL = "https://transguideapi.runasp.net/"

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val routesRepository: RoutesRepository by lazy {
        RoutesRepository(retrofit.create(TransGuideApiService::class.java))
    }
}
