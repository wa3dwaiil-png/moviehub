package com.cyber7.moviehub.data

import retrofit2.http.GET
import retrofit2.http.Query

interface YtsApi {
    @GET("api/v2/list_movies.json")
    suspend fun listMovies(
        @Query("query") query: String? = null,
        @Query("limit") limit: Int = 30,
        @Query("page") page: Int = 1,
        @Query("sort_by") sortBy: String = "rating",
        @Query("minimum_rating") minRating: Int = 0
    ): YtsResponse
}

object YtsClient {
    private val domains = listOf(
        "https://yts.mx/",
        "https://yts.bz/",
        "https://yts.lu/",
        "https://yts.rs/"
    )

    fun create(): YtsApi {
        var lastError: Exception? = null
        for (domain in domains) {
            try {
                val client = okhttp3.OkHttpClient.Builder()
                    .addInterceptor { chain ->
                        val req = chain.request().newBuilder()
                            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
                            .header("Accept", "application/json")
                            .build()
                        chain.proceed(req)
                    }
                    .build()

                val retrofit = retrofit2.Retrofit.Builder()
                    .baseUrl(domain)
                    .client(client)
                    .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create())
                    .build()

                return retrofit.create(YtsApi::class.java)
            } catch (e: Exception) {
                lastError = e
            }
        }
        throw lastError ?: IllegalStateException("No YTS domain reachable")
    }
}
