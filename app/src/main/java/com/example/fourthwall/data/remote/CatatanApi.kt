package com.example.fourthwall.data.remote

import com.example.fourthwall.data.model.Catatan
import com.example.fourthwall.data.model.CatatanRequest
import com.example.fourthwall.data.model.MessageResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface CatatanApi {
    @GET("catatan")
    suspend fun list(
        @Query("search") search: String?,
        @Query("manhwaId") manhwaId: Int?
    ): Response<List<Catatan>>

    @GET("catatan/{id}")
    suspend fun detail(@Path("id") id: Int): Response<Catatan>

    @POST("catatan")
    suspend fun create(@Body request: CatatanRequest): Response<Catatan>

    @PUT("catatan/{id}")
    suspend fun update(@Path("id") id: Int, @Body request: CatatanRequest): Response<Catatan>

    @DELETE("catatan/{id}")
    suspend fun delete(@Path("id") id: Int): Response<MessageResponse>
}
