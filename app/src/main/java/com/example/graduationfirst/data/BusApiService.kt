package com.example.graduationfirst.data

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Url

interface BusApiService {
    @GET
    suspend fun searchBuses(
        @Url endpoint: String,
        @Query("from") from: String?,
        @Query("to") to: String?
    ): ResponseBody
}
