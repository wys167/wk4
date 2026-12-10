package com.example.week2.test

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

internal object RetrofitClient {
    private const val BASE_URL = "http://192.168.50.251:8000/"

    var json = Json{
        ignoreUnknownKeys = true
    }
    var j = json.asConverterFactory("application/json".toMediaType())
    var templateApi : TemplateApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(j)
        .build()
        .create(TemplateApi::class.java)
}