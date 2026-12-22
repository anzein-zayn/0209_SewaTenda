package com.sewatenda.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KategoriRingkas(
    val id: Int = 0,
    val nama: String = ""
)

@Serializable
data class UnitAlatDto(
    val id: Int = 0,
    @SerialName("kategori_id") val kategoriId: Int = 0,
    val nama: String = "",
    val stok: Int = 0,
    val kondisi: String = "baik",
    @SerialName("harga_sewa") val hargaSewa: Double = 0.0,
    val kategori: KategoriRingkas? = null
)

@Serializable
data class UnitAlatRequest(
    @SerialName("kategori_id") val kategoriId: Int,
    val nama: String,
    val stok: Int,
    val kondisi: String,
    @SerialName("harga_sewa") val hargaSewa: Double
)

@Serializable
data class StokRequest(val delta: Int)
