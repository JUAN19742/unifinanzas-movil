package com.unifinanzas.mobile.util

import com.google.gson.Gson
import com.unifinanzas.mobile.data.remote.dto.ErrorResponse
import retrofit2.Response

/** Turns a Retrofit call into an ApiResult, parsing our backend's ErrorResponse JSON when it fails. */
suspend fun <T> safeCall(block: suspend () -> Response<T>): ApiResult<T> {
    return try {
        val response = block()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                ApiResult.Success(body)
            } else {
                @Suppress("UNCHECKED_CAST")
                ApiResult.Success(Unit as T) // 204 No Content (e.g. DELETE) has no body — that's expected.
            }
        } else {
            val parsed = try {
                Gson().fromJson(response.errorBody()?.string(), ErrorResponse::class.java)
            } catch (e: Exception) {
                null
            }
            ApiResult.Error(parsed?.message ?: "Error ${response.code()}: ${response.message()}")
        }
    } catch (e: Exception) {
        ApiResult.Error("No se pudo conectar con el servidor: ${e.message}")
    }
}
