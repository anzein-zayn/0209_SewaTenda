package com.sewatenda.apiservice

import com.sewatenda.modeldata.ApiResponse
import com.sewatenda.modeldata.PelangganDto
import com.sewatenda.modeldata.PelangganRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiPelanggan {
    @GET("pelanggan")
    suspend fun getPelanggan(
        @Query("q") q: String? = null,
        @Query("limit") limit: Int? = null
    ): ApiResponse<List<PelangganDto>>

    @GET("pelanggan/{id}")
    suspend fun getPelangganById(@Path("id") id: Int): ApiResponse<PelangganDto>

    @POST("pelanggan")
    suspend fun createPelanggan(@Body body: PelangganRequest): ApiResponse<PelangganDto>

    @PUT("pelanggan/{id}")
    suspend fun updatePelanggan(
        @Path("id") id: Int,
        @Body body: PelangganRequest
    ): ApiResponse<PelangganDto>

    @DELETE("pelanggan/{id}")
    suspend fun deletePelanggan(@Path("id") id: Int): Response<Unit>
}
