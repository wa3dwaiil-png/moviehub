package com.cyber7.moviehub.data

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

data class SubtitleSearchResponse(
    val data: List<SubtitleData>?
)

data class SubtitleData(
    val id: String,
    val attributes: SubtitleAttributes
)

data class SubtitleAttributes(
    val language: String,
    val download_count: Int,
    val files: List<SubtitleFile>
)

data class SubtitleFile(
    val file_id: Int,
    val file_name: String
)

data class SubtitleDownloadResponse(
    val link: String,
    val file_name: String
)

interface OpenSubtitlesApi {
    @GET("api/v1/subtitles")
    suspend fun search(
        @Header("Api-Key") apiKey: String,
        @Query("imdb_id") imdbId: String? = null,
        @Query("query") query: String? = null,
        @Query("languages") languages: String = "en,ar,fr,es"
    ): SubtitleSearchResponse

    @GET("api/v1/download")
    suspend fun download(
        @Header("Api-Key") apiKey: String,
        @Query("file_id") fileId: Int
    ): SubtitleDownloadResponse
}

object OpenSubtitlesClient {
    private const val BASE_URL = "https://api.opensubtitles.com/"
    private const val API_KEY = "YOUR_OPENSUBTITLES_API_KEY"

    val api: OpenSubtitlesApi by lazy {
        val client = okhttp3.OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("User-Agent", "MovieHub/1.0")
                    .header("Content-Type", "application/json")
                    .build()
                chain.proceed(req)
            }
            .build()

        retrofit2.Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create())
            .build()
            .create(OpenSubtitlesApi::class.java)
    }
}
