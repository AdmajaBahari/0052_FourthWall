package com.example.fourthwall.data.remote

import com.example.fourthwall.data.model.MessageResponse
import com.example.fourthwall.data.model.Progres
import com.example.fourthwall.data.model.ProgresRequest
import com.example.fourthwall.data.model.Ringkasan
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ProgresApi {
    @GET("progres")
    suspend fun list(
        @Query("search") search: String?,
        @Query("status") status: String?
    ): Response<List<Progres>>

    @GET("progres/ringkasan")
    suspend fun ringkasan(): Response<Ringkasan>

    @POST("progres")
    suspend fun create(@Body request: ProgresRequest): Response<Progres>

    @PUT("progres/{id}")
    suspend fun update(@Path("id") id: Int, @Body request: ProgresRequest): Response<Progres>

    @DELETE("progres/{id}")
    suspend fun delete(@Path("id") id: Int): Response<MessageResponse>
}
