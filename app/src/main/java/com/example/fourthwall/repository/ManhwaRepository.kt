package com.example.fourthwall.repository

import com.example.fourthwall.data.model.ManhwaRequest
import com.example.fourthwall.data.remote.ApiConfig
import com.example.fourthwall.data.remote.ManhwaApi

class ManhwaRepository {

    private val api = ApiConfig.retrofit.create(ManhwaApi::class.java)

    // genreId null berarti pilihan "Semua".
    suspend fun list(search: String, genreId: Int?) =
        safeApiCall("Gagal memuat manhwa") { api.list(search.ifBlank { null }, genreId) }

    suspend fun detail(id: Int) =
        safeApiCall("Gagal memuat detail manhwa") { api.detail(id) }

    suspend fun create(request: ManhwaRequest) =
        safeApiCall("Gagal menambah manhwa") { api.create(request) }

    suspend fun update(id: Int, request: ManhwaRequest) =
        safeApiCall("Gagal mengubah manhwa") { api.update(id, request) }

    suspend fun delete(id: Int) =
        safeApiCall("Gagal menghapus manhwa") { api.delete(id) }
}