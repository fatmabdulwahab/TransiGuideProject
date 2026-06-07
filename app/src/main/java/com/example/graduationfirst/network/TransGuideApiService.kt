package com.example.graduationfirst.network

import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

interface TransGuideApiService {
    @POST("api/Location/SearchRoutes")
    suspend fun searchRoutes(
        @Query("pageIndex") pageIndex: Int,
        @Query("pageSize") pageSize: Int,
        @Body request: RouteSearchRequest
    ): Response<JsonElement>
}
