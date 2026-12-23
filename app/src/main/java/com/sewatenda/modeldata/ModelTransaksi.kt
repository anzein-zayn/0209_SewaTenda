package com.sewatenda.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TransaksiDto(
    val id: Int = 0,
    val kode: String = "",
    @SerialName("pelanggan_id") val pelangganId: Int = 0,
    @SerialName("unit_id") val unitId: Int = 0,
    val jumlah: Int = 0,
    @SerialName("tanggal_sewa") val tanggalSewa: String = "",
    @SerialName("tanggal_rencana_kembali") val tanggalRencanaKembali: String = "",
    @SerialName("total_biaya") val totalBiaya: Double = 0.0,
    val status: String = "disewa",
    val pelanggan: TransaksiPelanggan? = null,
    val unit: TransaksiUnit? = null
)

@Serializable
data class TransaksiPelanggan(
    val nama: String = "",
    val telepon: String = ""
)

@Serializable
data class TransaksiUnit(
    val nama: String = "",
    @SerialName("harga_sewa") val hargaSewa: Double = 0.0
)

@Serializable
data class TransaksiRequest(
    @SerialName("pelanggan_id") val pelangganId: Int,
    @SerialName("unit_id") val unitId: Int,
    val jumlah: Int,
    @SerialName("tanggal_sewa") val tanggalSewa: String,
    @SerialName("tanggal_rencana_kembali") val tanggalRencanaKembali: String
)

@Serializable
data class StatusTransaksiRequest(val status: String)
