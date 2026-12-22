package com.sewatenda.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PelangganDto(
    val id: Int = 0,
    val nama: String = "",
    @SerialName("no_telepon") val noTelepon: String = "",
    val alamat: String? = null,
    val catatan: String? = null
)

@Serializable
data class PelangganRequest(
    val nama: String,
    @SerialName("no_telepon") val noTelepon: String,
    val alamat: String? = null,
    val catatan: String? = null
)
