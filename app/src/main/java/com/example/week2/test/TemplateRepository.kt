package com.example.week2.test

import kotlinx.serialization.SerializationException
import okio.IOException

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
        }catch (e: SerializationException){
            return NetworkResult.Failure(NetworkError.Parse)
        }catch (e: Exception){
            return NetworkResult.Failure(NetworkError.Unknow)
        }
    }
    suspend fun delete(tid: Long): NetworkResult<Unit>{
        return try {
            val res = RetrofitClient.templateApi.delete(tid)
            if (res.isSuccessful) NetworkResult.Success(Unit)
            else NetworkResult.Failure(NetworkError.Http(res.code()))
        } catch (e: IOException) {
            NetworkResult.Failure(NetworkError.Connect)
        } catch (e: Exception) {
            NetworkResult.Failure(NetworkError.Unknow)
        }
    }
    suspend fun save(task: Task): NetworkResult<Task>{
        return try {
            // tid=0 是新增，走 POST；已有模板走 PUT
            val res = if (task.tid == 0L) {
                RetrofitClient.templateApi.add(task)
            } else {
                RetrofitClient.templateApi.edit(task.tid, task)
            }
            if (!res.isSuccessful) {
                return NetworkResult.Failure(NetworkError.Http(res.code()))
            }
            val saved = res.body() ?: return NetworkResult.Failure(NetworkError.Parse)
            NetworkResult.Success(saved)
        } catch (e: IOException) {
            NetworkResult.Failure(NetworkError.Connect)
        } catch (e: SerializationException) {
            NetworkResult.Failure(NetworkError.Parse)
        } catch (e: Exception) {
            NetworkResult.Failure(NetworkError.Unknow)
        }
    }
}