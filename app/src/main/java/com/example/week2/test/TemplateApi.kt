package com.example.week2.test


import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

internal interface TemplateApi {
    @GET("tasks")
    suspend fun search(@Query("search") q: String?): Response<List<Task>>

    @POST("tasks")
    suspend fun add(@Body task: Task): Response<Task>

    @PUT("tasks/{tid}")
    suspend fun edit(@Path("tid") tid: Long,@Body task: Task): Response<Task>

    @DELETE("tasks/{tid}")
    suspend fun delete(@Path("tid")tid: Long): Response<Unit>
}