package com.example.fourthwall.data.model

val PROGRES_STATUS = listOf("Reading", "Completed", "On Hold", "Dropped")

data class Progres(
    val id: Int,
    val manhwaId: Int,
    val judul: String,
    val genre: String,
    val coverPath: String?,
    val chapterTerbaru: Int,
    val statusTerbit: String,
    val chapterTerakhir: Int,
    val status: String
)

// manhwaId hanya diisi saat menambah; null tidak dikirim oleh Gson.
data class ProgresRequest(
    val chapterTerakhir: Int,
    val status: String,
    val manhwaId: Int? = null
)

data class Ringkasan(
    val reading: Int,
    val completed: Int,
    val catatan: Int,
    val streak: Int
)