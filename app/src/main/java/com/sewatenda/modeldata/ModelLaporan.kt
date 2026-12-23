package com.sewatenda.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RingkasanDashboard(
    @SerialName("total_unit") val totalUnit: Int = 0,
    @SerialName("transaksi_aktif") val transaksiAktif: Int = 0,
    val terlambat: Int = 0,
    @SerialName("total_denda_bulan_ini") val totalDendaBulanIni: Double = 0.0,
    @SerialName("total_transaksi") val totalTransaksi: Int = 0,
    @SerialName("total_pelanggan") val totalPelanggan: Int = 0
)

@Serializable
data class LaporanItem(
    val id: Int = 0,
    val kode: String? = null,
    @SerialName("transaksi_id") val transaksiId: Int? = null,
    @SerialName("tanggal_sewa") val tanggalSewa: String? = null,
    @SerialName("tanggal_aktual") val tanggalAktual: String? = null,
    @SerialName("total_biaya") val totalBiaya: Double? = null,
    @SerialName("terlambat_hari") val terlambatHari: Int? = null,
    val denda: Double? = null,
    val status: String? = null,
    @SerialName("status_denda") val statusDenda: String? = null
)
