package com.sewatenda.repositori

import com.sewatenda.apiservice.ServiceApiAuth
import com.sewatenda.modeldata.LoginData
import com.sewatenda.modeldata.LoginRequest
import com.sewatenda.modeldata.RefreshRequest
import retrofit2.HttpException

interface RepositoryAuth {
    suspend fun register(nama: String, email: String, password: String)
    suspend fun login(email: String, password: String): LoginData
    suspend fun logout()
    val sudahLogin: Boolean
    val namaPengguna: String?
    val emailPengguna: String?
}

class JaringanRepositoryAuth(
    private val service: ServiceApiAuth,
    private val sesi: SesiManager
) : RepositoryAuth {
    override suspend fun register(nama: String, email: String, password: String) {
        val respons = try {
            service.register(
                com.sewatenda.modeldata.RegisterRequest(nama, email, password)
            )
        } catch (e: HttpException) {
            throw Exception(pesanErrorHttp(e.code(), e.response()?.errorBody()?.string(), "Registrasi gagal"))
        }
        if (!respons.success) throw Exception(respons.message ?: "Registrasi gagal")
    }

    override suspend fun login(email: String, password: String): LoginData {
        val respons = try {
            service.login(LoginRequest(email, password))
        } catch (e: HttpException) {
            throw Exception(pesanErrorHttp(e.code(), e.response()?.errorBody()?.string(), "Login gagal"))
        }
        val data = respons.data
        if (!respons.success || data == null || data.accessToken.isBlank()) {
            throw Exception(respons.message ?: "Login gagal")
        }
        sesi.simpanSesi(data.accessToken, data.refreshToken, data.user?.nama, data.user?.email)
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
    override val emailPengguna: String? get() = sesi.emailPengguna
}
