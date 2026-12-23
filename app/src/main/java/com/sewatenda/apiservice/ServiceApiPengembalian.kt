package com.sewatenda.apiservice

import com.sewatenda.modeldata.ApiResponse
import com.sewatenda.modeldata.PengembalianDto
import com.sewatenda.modeldata.PengembalianRequest
import com.sewatenda.modeldata.StatusDendaRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiPengembalian {
    @GET("pengembalian")
    suspend fun getPengembalian(
        @Query("q") q: String? = null,
        @Query("status_denda") statusDenda: String? = null,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("limit") limit: Int? = null
    ): ApiResponse<List<PengembalianDto>>

    @GET("pengembalian/{id}")
    suspend fun getPengembalianById(@Path("id") id: Int): ApiResponse<PengembalianDto>

    @POST("pengembalian")
    suspend fun createPengembalian(@Body body: PengembalianRequest): ApiResponse<PengembalianDto>

    @PUT("pengembalian/{id}")
    suspend fun updatePengembalian(
        @Path("id") id: Int,
        @Body body: PengembalianRequest
    ): ApiResponse<PengembalianDto>

    @PATCH("pengembalian/{id}/denda")
    suspend fun ubahDenda(
        @Path("id") id: Int,
        @Body body: StatusDendaRequest
    ): ApiResponse<PengembalianDto>

    @DELETE("pengembalian/{id}")
    suspend fun deletePengembalian(@Path("id") id: Int): Response<Unit>
}
