package com.sewatenda.repositori

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.sewatenda.apiservice.ServiceApiAuth
import com.sewatenda.modeldata.RefreshRequest
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

// 401 -> refresh token -> ulangi permintaan sekali -> jika gagal, hapus sesi.
class AuthAuthenticator(
    private val sesi: SesiManager,
    private val json: Json
) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.code != 401) return null
        if (response.request.header(HEADER_RETRY) == "1") {
            sesi.clear()
            return null
        }
        val refresh = sesi.refreshToken ?: run { sesi.clear(); return null }
        return try {
            val client = OkHttpClient.Builder()
                .addInterceptor(HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                })
                .build()
            val api = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(ServiceApiAuth::class.java)

            val hasil = runBlocking { api.refresh(RefreshRequest(refresh)) }
            val tokenBaru = hasil.data?.accessToken
            if (hasil.success && !tokenBaru.isNullOrBlank()) {
                sesi.simpanAccessToken(tokenBaru)
                response.request.newBuilder()
                    .header("Authorization", "Bearer $tokenBaru")
                    .header(HEADER_RETRY, "1")
                    .build()
            } else {
                sesi.clear()
                null
            }
        } catch (e: Exception) {
            sesi.clear()
            null
        }
    }

    private companion object {
        const val HEADER_RETRY = "X-SewaTenda-Refresh-Retry"
    }
}
