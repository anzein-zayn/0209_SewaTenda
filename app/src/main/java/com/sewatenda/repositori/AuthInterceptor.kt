package com.sewatenda.repositori

import okhttp3.Interceptor
import okhttp3.Response

// Menyisipkan Bearer token secara otomatis ke seluruh endpoint selain auth publik.
class AuthInterceptor(private val sesi: SesiManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath
        if (path.contains("/auth/login") ||
            path.contains("/auth/register") ||
            path.contains("/auth/refresh")
        ) {
            return chain.proceed(request)
        }
        val token = sesi.accessToken
        val baru = if (token.isNullOrBlank()) request else request.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()
        return chain.proceed(baru)
    }
}
