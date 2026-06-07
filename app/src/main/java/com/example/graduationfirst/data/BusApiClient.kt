package com.example.graduationfirst.data

import com.example.graduationfirst.BuildConfig
import retrofit2.Retrofit

object BusApiClient {
    val service: BusApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.BUS_API_BASE_URL)
            .build()
            .create(BusApiService::class.java)
    }
}
