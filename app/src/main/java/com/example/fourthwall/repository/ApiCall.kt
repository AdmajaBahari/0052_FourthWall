package com.example.fourthwall.repository

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException

// Dipakai semua repository supaya penanganan error seragam.
suspend fun <T> safeApiCall(
    fallback: String,
    call: suspend () -> Response<T>
): Result<T> = withContext(Dispatchers.IO) {
    try {
        val response = call()
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body)
        } else {
            Result.failure(Exception(serverMessage(response) ?: fallback))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        Result.failure(Exception("Tidak dapat terhubung ke server"))
    } catch (e: Exception) {
        Result.failure(Exception(fallback))
    }
}

// Ambil field "message" dari JSON error milik backend.
private fun serverMessage(response: Response<*>): String? = try {
    response.errorBody()?.string()?.let { JSONObject(it).optString("message").ifBlank { null } }
} catch (e: Exception) {
    null
}