package com.example.fourthwall.data.remote

import com.example.fourthwall.data.model.Manhwa
import com.example.fourthwall.data.model.ManhwaRequest
import com.example.fourthwall.data.model.MessageResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ManhwaApi {
    @GET("manhwa")
    suspend fun list(
        @Query("search") search: String?,
        @Query("genreId") genreId: Int?
    ): Response<List<Manhwa>>

    @GET("manhwa/{id}")
    suspend fun detail(@Path("id") id: Int): Response<Manhwa>

    @POST("manhwa")
    suspend fun create(@Body request: ManhwaRequest): Response<Manhwa>

    @PUT("manhwa/{id}")
    suspend fun update(@Path("id") id: Int, @Body request: ManhwaRequest): Response<Manhwa>

    @DELETE("manhwa/{id}")
    suspend fun delete(@Path("id") id: Int): Response<MessageResponse>
}