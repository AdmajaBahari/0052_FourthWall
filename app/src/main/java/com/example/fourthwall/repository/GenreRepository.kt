package com.example.fourthwall.repository

import com.example.fourthwall.data.model.GenreRequest
import com.example.fourthwall.data.remote.ApiConfig
import com.example.fourthwall.data.remote.GenreApi

class GenreRepository {

    private val api = ApiConfig.retrofit.create(GenreApi::class.java)

    suspend fun list(search: String) =
        safeApiCall("Gagal memuat genre") { api.list(search.ifBlank { null }) }

    suspend fun create(nama: String) =
        safeApiCall("Gagal menambah genre") { api.create(GenreRequest(nama)) }

    suspend fun update(id: Int, nama: String) =
        safeApiCall("Gagal mengubah genre") { api.update(id, GenreRequest(nama)) }

    suspend fun delete(id: Int) =
        safeApiCall("Gagal menghapus genre") { api.delete(id) }
}