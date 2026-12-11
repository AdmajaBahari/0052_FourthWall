package com.example.fourthwall.data.model

data class Genre(
    val id: Int,
    val nama: String,
    val jumlahManhwa: Int
)

data class GenreRequest(val nama: String)

data class MessageResponse(val message: String)