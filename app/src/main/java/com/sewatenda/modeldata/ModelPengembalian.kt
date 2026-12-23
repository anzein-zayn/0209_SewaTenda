package com.sewatenda.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PengembalianDto(
    val id: Int = 0,
    @SerialName("transaksi_id") val transaksiId: Int = 0,
    @SerialName("tanggal_aktual") val tanggalAktual: String = "",
    @SerialName("terlambat_hari") val terlambatHari: Int = 0,
    val denda: Double = 0.0,
    @SerialName("status_denda") val statusDenda: String = "belum_bayar",
    val catatan: String? = null,
    @SerialName("pelanggan_nama") val pelangganNama: String? = null,
    @SerialName("nama_unit") val namaUnit: String? = null,
    val jumlah: Int = 0,
    @SerialName("harga_per_hari") val hargaPerHari: Double = 0.0,
    @SerialName("tanggal_kembali_rencana") val tanggalKembaliRencana: String? = null
)

@Serializable
data class PengembalianRequest(
    @SerialName("transaksi_id") val transaksiId: Int,
    @SerialName("tanggal_aktual") val tanggalAktual: String,
    val catatan: String? = null,
    @SerialName("status_denda") val statusDenda: String? = null
)

@Serializable
data class StatusDendaRequest(@SerialName("status_denda") val statusDenda: String)
