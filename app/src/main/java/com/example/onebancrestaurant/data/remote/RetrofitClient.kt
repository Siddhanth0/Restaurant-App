package com.example.onebancrestaurant.data.remote

import com.example.onebancrestaurant.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "https://uat.onebanc.ai"
    private const val API_KEY = BuildConfig.API_KEY

    val apiService: ApiService by lazy {

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val original = chain.request()

                val requestBuilder = original.newBuilder()
                    .addHeader("X-Partner-API-Key", API_KEY)
                    .addHeader("Content-Type", "application/json")
                val path = original.url.encodedPath
                val action = path.substringAfterLast("/")
                requestBuilder.addHeader("X-Forward-Proxy-Action", action)

                chain.proceed(requestBuilder.build())
            }
            .addInterceptor(logging)
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
            .create(ApiService::class.java)
    }
}