package com.sewatenda.apiservice

import com.sewatenda.modeldata.ApiResponse
import com.sewatenda.modeldata.StatusTransaksiRequest
import com.sewatenda.modeldata.TransaksiDto
import com.sewatenda.modeldata.TransaksiRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming
import okhttp3.ResponseBody

interface ServiceApiTransaksi {
    @GET("transaksi")
    suspend fun getTransaksi(
        @Query("q") q: String? = null,
        @Query("status") status: String? = null,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("limit") limit: Int? = null
    ): ApiResponse<List<TransaksiDto>>

    @GET("transaksi/{id}")
    suspend fun getTransaksiById(@Path("id") id: Int): ApiResponse<TransaksiDto>

    @POST("transaksi")
    suspend fun createTransaksi(@Body body: TransaksiRequest): ApiResponse<TransaksiDto>

    @PUT("transaksi/{id}")
    suspend fun updateTransaksi(
        @Path("id") id: Int,
        @Body body: TransaksiRequest
    ): ApiResponse<TransaksiDto>

    @PATCH("transaksi/{id}/status")
    suspend fun ubahStatus(
        @Path("id") id: Int,
        @Body body: StatusTransaksiRequest
    ): ApiResponse<TransaksiDto>

    @DELETE("transaksi/{id}")
    suspend fun deleteTransaksi(@Path("id") id: Int): Response<Unit>

    @Streaming
    @GET("transaksi/{id}/struk")
    suspend fun unduhStruk(@Path("id") id: Int): ResponseBody
}
