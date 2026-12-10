package com.example.week2.test

sealed interface NetworkResult<out T> {
    data class Success<T>(var data: T): NetworkResult<T>
    data class Failure(var error: NetworkError): NetworkResult<Nothing>
}
interface NetworkError{
    data class Http(var code: Int): NetworkError
    data object Parse: NetworkError
    data object Connect: NetworkError
    data object Unknow: NetworkError
}