package com.example.fourthwall.repository

import com.example.fourthwall.data.model.KoleksiManhwaRequest
import com.example.fourthwall.data.model.KoleksiRequest
import com.example.fourthwall.data.remote.ApiConfig
import com.example.fourthwall.data.remote.KoleksiApi

class KoleksiRepository {

    private val api = ApiConfig.retrofit.create(KoleksiApi::class.java)

    suspend fun list(search: String) =
        safeApiCall("Gagal memuat koleksi") { api.list(search.ifBlank { null }) }

    suspend fun detail(id: Int) =
        safeApiCall("Gagal memuat detail koleksi") { api.detail(id) }

    suspend fun create(request: KoleksiRequest) =
        safeApiCall("Gagal membuat koleksi") { api.create(request) }

    suspend fun update(id: Int, request: KoleksiRequest) =
        safeApiCall("Gagal mengubah koleksi") { api.update(id, request) }

    suspend fun delete(id: Int) =
        safeApiCall("Gagal menghapus koleksi") { api.delete(id) }

    suspend fun addManhwa(koleksiId: Int, manhwaId: Int) =
        safeApiCall("Gagal menambah manhwa ke koleksi") {
            api.addManhwa(koleksiId, KoleksiManhwaRequest(manhwaId))
        }

    suspend fun removeManhwa(koleksiId: Int, manhwaId: Int) =
        safeApiCall("Gagal mengeluarkan manhwa dari koleksi") {
            api.removeManhwa(koleksiId, manhwaId)
        }
}
