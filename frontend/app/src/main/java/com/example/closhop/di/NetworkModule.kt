package com.example.closhop.di

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

import okhttp3.logging.HttpLoggingInterceptor

object NetworkModule {

    // Define the base URL for the API
    private const val BASE_URL = "http://10.234.200.145:5000/"

    // Configure Moshi for JSON parsing
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    // Configure Retrofit
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // OkHttpClient with interceptor
    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()
    // Retrofit
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)   // 👈 ye IMPORTANT line hai
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    // Create an in         stance of the ApiService
    val apiService: ApiService = retrofit.create(ApiService::class.java)
}