package com.sewatenda.apiservice

import com.sewatenda.modeldata.ApiResponse
import com.sewatenda.modeldata.LaporanItem
import com.sewatenda.modeldata.RingkasanDashboard
import retrofit2.http.GET
import retrofit2.http.Query

interface ServiceApiLaporan {
    @GET("dashboard/summary")
    suspend fun getRingkasan(): ApiResponse<RingkasanDashboard>

    @GET("laporan/transaksi")
    suspend fun getLaporanTransaksi(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("format") format: String = "json"
    ): ApiResponse<List<LaporanItem>>

    @GET("laporan/pengembalian")
    suspend fun getLaporanPengembalian(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("format") format: String = "json"
    ): ApiResponse<List<LaporanItem>>
}
