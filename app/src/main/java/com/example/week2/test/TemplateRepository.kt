package com.example.week2.test

import okio.IOException
import java.text.ParseException

internal class TemplateRepository {
    suspend fun search(q: String): NetworkResult<List<Task>>{
        try {
            val res = RetrofitClient.templateApi.search(q.trim().ifBlank{null})
            if (!res.isSuccessful) {
                return NetworkResult.Failure(NetworkError.Http(res.code()))
            }
            val templateList = res.body() ?: return NetworkResult.Failure(NetworkError.Parse)
            return NetworkResult.Success(templateList)
        }catch (e: IOException){
            return NetworkResult.Failure(NetworkError.Connect)
        }catch (e: ParseException){
            return NetworkResult.Failure(NetworkError.Parse)
        }catch (e: Exception){
            return NetworkResult.Failure(NetworkError.Unknow)
        }
    }
    suspend fun delete(tid: Long){
        val res = RetrofitClient.templateApi.delete(tid)
    }
    suspend fun save(task: Task){
        val res = RetrofitClient.templateApi.edit(task.tid,task)
    }
}