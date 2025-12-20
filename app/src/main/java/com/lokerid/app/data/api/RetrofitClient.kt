package com.lokerid.app.data.api

import com.google.gson.GsonBuilder
import com.lokerid.app.data.model.ArticleDetail
import com.lokerid.app.data.model.ArticleDetailDeserializer
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Retrofit Client untuk JobFinder API
 * 
 * Base URL: https://fahren-api.vercel.app/
 */
object RetrofitClient {

    // JobFinder API base URL (JobStreet scraper)
    private const val BASE_URL = "https://fahren-api.vercel.app/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("Accept", "application/json")
                .build()
            chain.proceed(request)
        }
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    // Custom Gson with ArticleDetail deserializer
    private val gson = GsonBuilder()
        .registerTypeAdapter(ArticleDetail::class.java, ArticleDetailDeserializer())
        .create()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    val jobApiService: JobApiService by lazy {
        retrofit.create(JobApiService::class.java)
    }
}
