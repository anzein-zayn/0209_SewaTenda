package com.sewatenda.apiservice

import com.sewatenda.modeldata.ApiResponse
import com.sewatenda.modeldata.KategoriDto
import com.sewatenda.modeldata.KategoriRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiKategori {
    @GET("kategori")
    suspend fun getKategori(
        @Query("q") q: String? = null,
        @Query("limit") limit: Int? = null
    ): ApiResponse<List<KategoriDto>>

    @GET("kategori/{id}")
    suspend fun getKategoriById(@Path("id") id: Int): ApiResponse<KategoriDto>

    @POST("kategori")
    suspend fun createKategori(@Body body: KategoriRequest): ApiResponse<KategoriDto>

    @PUT("kategori/{id}")
    suspend fun updateKategori(
        @Path("id") id: Int,
        @Body body: KategoriRequest
    ): ApiResponse<KategoriDto>

    // DELETE mengembalikan 204 tanpa body, jadi memakai Response mentah.
    @DELETE("kategori/{id}")
    suspend fun deleteKategori(@Path("id") id: Int): Response<Unit>
}
