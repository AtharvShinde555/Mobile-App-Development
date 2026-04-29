package com.example.miniproject.data.remote

import com.example.miniproject.data.model.TheTriviaApiQuestion
import retrofit2.http.GET
import retrofit2.http.Query

interface TheTriviaApi {
    @GET("api/questions")
    suspend fun getQuestions(
        @Query("limit") limit: Int = 20,
        @Query("categories") categories: String? = null,
        @Query("difficulties") difficulties: String? = null
    ): List<TheTriviaApiQuestion>

    companion object {
        const val BASE_URL = "https://the-trivia-api.com/v2/"
    }
}
