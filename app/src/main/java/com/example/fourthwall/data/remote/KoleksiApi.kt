package com.example.fourthwall.data.remote

import com.example.fourthwall.data.model.Koleksi
import com.example.fourthwall.data.model.KoleksiDetail
import com.example.fourthwall.data.model.KoleksiManhwaRequest
import com.example.fourthwall.data.model.KoleksiRequest
import com.example.fourthwall.data.model.MessageResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface KoleksiApi {
    @GET("koleksi")
    suspend fun list(@Query("search") search: String?): Response<List<Koleksi>>

    @GET("koleksi/{id}")
    suspend fun detail(@Path("id") id: Int): Response<KoleksiDetail>

    @POST("koleksi")
    suspend fun create(@Body request: KoleksiRequest): Response<Koleksi>

    @PUT("koleksi/{id}")
    suspend fun update(@Path("id") id: Int, @Body request: KoleksiRequest): Response<Koleksi>

    @DELETE("koleksi/{id}")
    suspend fun delete(@Path("id") id: Int): Response<MessageResponse>

    @POST("koleksi/{id}/manhwa")
    suspend fun addManhwa(
        @Path("id") id: Int,
        @Body request: KoleksiManhwaRequest
    ): Response<MessageResponse>

    @DELETE("koleksi/{id}/manhwa/{manhwaId}")
    suspend fun removeManhwa(
        @Path("id") id: Int,
        @Path("manhwaId") manhwaId: Int
    ): Response<MessageResponse>
}
