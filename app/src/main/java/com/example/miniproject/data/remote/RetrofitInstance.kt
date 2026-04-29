package com.example.miniproject.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {
    val triviaApi: TriviaApi by lazy {
        Retrofit.Builder()
            .baseUrl(TriviaApi.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TriviaApi::class.java)
    }

    val theTriviaApi: TheTriviaApi by lazy {
        Retrofit.Builder()
            .baseUrl(TheTriviaApi.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TheTriviaApi::class.java)
    }
}
