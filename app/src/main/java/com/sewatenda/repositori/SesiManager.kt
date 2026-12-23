package com.sewatenda.repositori

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

// Token disimpan terenkripsi (bukan Room), sesuai SRS 2.5 / Appendix D.10.
class SesiManager(context: Context) {
    private val pref: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        "sewatenda_sesi",
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun simpanSesi(access: String, refresh: String, nama: String? = null, email: String? = null) {
        pref.edit()
            .putString(KEY_ACCESS, access)
            .putString(KEY_REFRESH, refresh)
            .putString(KEY_NAMA, nama)
            .putString(KEY_EMAIL, email)
            .apply()
    }

    fun simpanAccessToken(access: String) {
        pref.edit().putString(KEY_ACCESS, access).apply()
    }

    val accessToken: String? get() = pref.getString(KEY_ACCESS, null)
    val refreshToken: String? get() = pref.getString(KEY_REFRESH, null)
    val namaPengguna: String? get() = pref.getString(KEY_NAMA, null)
    val emailPengguna: String? get() = pref.getString(KEY_EMAIL, null)
    val sudahLogin: Boolean get() = !accessToken.isNullOrBlank()

    fun clear() = pref.edit().clear().apply()

    private companion object {
        const val KEY_ACCESS = "access_token"
        const val KEY_REFRESH = "refresh_token"
        const val KEY_NAMA = "nama"
        const val KEY_EMAIL = "email"
    }
}
