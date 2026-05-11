package com.example.news_app.network

import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApiService {
    @GET("search")
    suspend fun searchNews(
        @Query("section") section: String = "technology",
        @Query("show-fields") fields: String = "thumbnail,trailText",
        @Query("order-by") orderBy: String = "newest",
        @Query("page-size") pageSize: Int = 20
    ): Response<JsonObject>
}
