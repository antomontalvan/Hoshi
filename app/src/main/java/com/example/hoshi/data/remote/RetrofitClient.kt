package com.example.hoshi.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Creates the Retrofit instance. It's a Singleton ("object"): only one exists in the whole app.
 *
 * "by lazy" means it's built the first time it's used and then reused.
 * GsonConverterFactory converts the JSON responses into the DTO classes.
 */
object RetrofitClient {

    private const val BASE_URL = "https://kitsu.io/api/edge/"

    /** The API ready to use: AnimeRepository calls its functions. */
    val apiService: KitsuApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(KitsuApiService::class.java)
    }
}
