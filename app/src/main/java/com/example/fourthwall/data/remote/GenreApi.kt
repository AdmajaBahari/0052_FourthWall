package com.example.fourthwall.data.remote

import com.example.fourthwall.data.model.Genre
import com.example.fourthwall.data.model.GenreRequest
import com.example.fourthwall.data.model.MessageResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface GenreApi {
    @GET("genres")
    suspend fun list(@Query("search") search: String?): Response<List<Genre>>

    @POST("genres")
    suspend fun create(@Body request: GenreRequest): Response<Genre>

    @PUT("genres/{id}")
    suspend fun update(@Path("id") id: Int, @Body request: GenreRequest): Response<Genre>

    @DELETE("genres/{id}")
    suspend fun delete(@Path("id") id: Int): Response<MessageResponse>
}