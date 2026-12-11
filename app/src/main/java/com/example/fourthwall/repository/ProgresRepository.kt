package com.example.fourthwall.repository

import com.example.fourthwall.data.model.ProgresRequest
import com.example.fourthwall.data.remote.ApiConfig
import com.example.fourthwall.data.remote.ProgresApi

class ProgresRepository {

    private val api = ApiConfig.retrofit.create(ProgresApi::class.java)

    // status null berarti "Semua".
    suspend fun list(search: String, status: String?) =
        safeApiCall("Gagal memuat progres") { api.list(search.ifBlank { null }, status) }

    suspend fun ringkasan() =
        safeApiCall("Gagal memuat ringkasan") { api.ringkasan() }

    suspend fun create(request: ProgresRequest) =
        safeApiCall("Gagal menyimpan progres") { api.create(request) }

    suspend fun update(id: Int, request: ProgresRequest) =
        safeApiCall("Gagal menyimpan progres") { api.update(id, request) }

    suspend fun delete(id: Int) =
        safeApiCall("Gagal menghapus progres") { api.delete(id) }
}