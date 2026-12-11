package com.example.fourthwall.data.model

data class Manhwa(
    val id: Int,
    val genreId: Int,
    val genre: String,
    val judul: String,
    val author: String,
    val sinopsis: String,
    val coverPath: String?,
    val chapterTerbaru: Int,
    val statusTerbit: String
)

// coverPath null tidak dikirim oleh Gson, jadi cover lama di server tetap tersimpan.
data class ManhwaRequest(
    val genreId: Int,
    val judul: String,
    val author: String,
    val sinopsis: String,
    val chapterTerbaru: Int,
    val statusTerbit: String,
    val coverPath: String? = null
)