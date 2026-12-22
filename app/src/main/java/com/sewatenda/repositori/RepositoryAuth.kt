package com.sewatenda.repositori

import com.sewatenda.apiservice.ServiceApiAuth
import com.sewatenda.modeldata.LoginData
import com.sewatenda.modeldata.LoginRequest
import com.sewatenda.modeldata.RefreshRequest

interface RepositoryAuth {
    suspend fun login(email: String, password: String): LoginData
    suspend fun logout()
    val sudahLogin: Boolean
    val namaPengguna: String?
}

class JaringanRepositoryAuth(
    private val service: ServiceApiAuth,
    private val sesi: SesiManager
) : RepositoryAuth {
    override suspend fun login(email: String, password: String): LoginData {
        val respons = service.login(LoginRequest(email, password))
        val data = respons.data
        if (!respons.success || data == null || data.accessToken.isBlank()) {
            throw Exception(respons.message ?: "Login gagal")
        }
        sesi.simpanSesi(data.accessToken, data.refreshToken, data.user?.nama)
        return data
    }

    override suspend fun logout() {
        try {
            val refresh = sesi.refreshToken.orEmpty()
            if (refresh.isNotBlank()) service.logout(RefreshRequest(refresh))
        } finally {
            sesi.clear()
        }
    }

    override val sudahLogin: Boolean get() = sesi.sudahLogin
    override val namaPengguna: String? get() = sesi.namaPengguna
}
