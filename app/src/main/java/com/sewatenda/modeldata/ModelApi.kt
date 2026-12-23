package com.sewatenda.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val success: Boolean = false,
    val data: T? = null,
    val message: String? = null,
    val errors: Map<String, String>? = null
)

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class RegisterRequest(val nama: String, val email: String, val password: String)

@Serializable
data class RefreshRequest(@SerialName("refresh_token") val refreshToken: String)

@Serializable
data class UserDto(
    val id: Int = 0,
    val nama: String = "",
    val email: String = "",
    val role: String = ""
)

@Serializable
data class LoginData(
    @SerialName("access_token") val accessToken: String = "",
    @SerialName("refresh_token") val refreshToken: String = "",
    @SerialName("token_type") val tokenType: String = "Bearer",
    @SerialName("berlaku_hingga") val berlakuHingga: String? = null,
    val user: UserDto? = null
)

@Serializable
data class RefreshData(
    @SerialName("access_token") val accessToken: String = "",
    @SerialName("token_type") val tokenType: String = "Bearer",
    @SerialName("berlaku_hingga") val berlakuHingga: String? = null
)

@Serializable
data class KategoriDto(
    val id: Int = 0,
    val nama: String = "",
    val deskripsi: String? = null,
    val ikon: String? = null,
    val aktif: Int = 1,
    @SerialName("jumlah_unit") val jumlahUnit: Int = 0
)

@Serializable
data class KategoriRequest(
    val nama: String,
    val deskripsi: String? = null,
    val ikon: String? = null,
    val aktif: Int = 1
)
