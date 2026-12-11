package com.example.fourthwall.data.model

data class Catatan(
    val id: Int,
    val manhwaId: Int,
    val manhwaJudul: String,
    val judul: String,
    val isi: String
)

// manhwaId hanya dikirim saat menambah catatan baru; null tidak dikirim oleh Gson.
data class CatatanRequest(
    val judul: String,
    val isi: String,
    val manhwaId: Int? = null
)
