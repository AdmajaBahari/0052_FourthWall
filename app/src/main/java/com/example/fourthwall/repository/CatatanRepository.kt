package com.example.fourthwall.repository

import com.example.fourthwall.data.model.CatatanRequest
import com.example.fourthwall.data.remote.ApiConfig
import com.example.fourthwall.data.remote.CatatanApi

class CatatanRepository {

    private val api = ApiConfig.retrofit.create(CatatanApi::class.java)

    suspend fun list(search: String, manhwaId: Int? = null) =
        safeApiCall("Gagal memuat catatan") { api.list(search.ifBlank { null }, manhwaId) }

    suspend fun detail(id: Int) =
        safeApiCall("Gagal memuat detail catatan") { api.detail(id) }

    suspend fun create(request: CatatanRequest) =
        safeApiCall("Gagal menambah catatan") { api.create(request) }

    suspend fun update(id: Int, request: CatatanRequest) =
        safeApiCall("Gagal mengubah catatan") { api.update(id, request) }

    suspend fun delete(id: Int) =
        safeApiCall("Gagal menghapus catatan") { api.delete(id) }
}
