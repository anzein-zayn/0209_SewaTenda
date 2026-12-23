package com.sewatenda.apiservice

import com.sewatenda.modeldata.ApiResponse
import com.sewatenda.modeldata.StokRequest
import com.sewatenda.modeldata.UnitAlatDto
import com.sewatenda.modeldata.UnitAlatRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiUnitAlat {
    @GET("unit-alat")
    suspend fun getUnitAlat(
        @Query("q") q: String? = null,
        @Query("kategori_id") kategoriId: Int? = null,
        @Query("kondisi") kondisi: String? = null,
        @Query("limit") limit: Int? = null
    ): ApiResponse<List<UnitAlatDto>>

    @GET("unit-alat/{id}")
    suspend fun getUnitAlatById(@Path("id") id: Int): ApiResponse<UnitAlatDto>

    @POST("unit-alat")
    suspend fun createUnitAlat(@Body body: UnitAlatRequest): ApiResponse<UnitAlatDto>

    @PUT("unit-alat/{id}")
    suspend fun updateUnitAlat(
        @Path("id") id: Int,
        @Body body: UnitAlatRequest
    ): ApiResponse<UnitAlatDto>

    @PATCH("unit-alat/{id}/stok")
    suspend fun ubahStok(@Path("id") id: Int, @Body body: StokRequest): ApiResponse<UnitAlatDto>

    @DELETE("unit-alat/{id}")
    suspend fun deleteUnitAlat(@Path("id") id: Int): Response<Unit>
}
