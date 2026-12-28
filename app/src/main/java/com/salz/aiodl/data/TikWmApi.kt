package com.salz.aiodl.data

import retrofit2.http.GET
import retrofit2.http.Query

interface TikWmApi {
    @GET("api/")
    suspend fun fetchInfo(
        @Query("url") url: String,
        @Query("hd") hd: Int = 1
    ): TikWmResponse
}
