package com.example.fourthwall.data.model

data class Koleksi(
    val id: Int,
    val nama: String,
    val deskripsi: String,
    val jumlahManhwa: Int,
    val manhwaIds: List<Int> = emptyList(),
    val coverPath: String? = null
)

data class KoleksiDetail(
    val id: Int,
    val nama: String,
    val deskripsi: String,
    val manhwa: List<Manhwa>
)

data class KoleksiRequest(
    val nama: String,
    val deskripsi: String
)

data class KoleksiManhwaRequest(
    val manhwaId: Int
)
