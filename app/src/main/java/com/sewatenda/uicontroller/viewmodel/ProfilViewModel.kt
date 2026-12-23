package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.repositori.RepositoryAuth
import com.sewatenda.repositori.RepositoryLaporan
import kotlinx.coroutines.launch

class ProfilViewModel(
    private val repositoryAuth: RepositoryAuth,
    private val repositoryLaporan: RepositoryLaporan
) : ViewModel() {
    val nama: String get() = repositoryAuth.namaPengguna ?: "Admin"
    val email: String get() = repositoryAuth.emailPengguna ?: "-"
    var ringkasan by mutableStateOf<StatusUiRingkasan>(StatusUiRingkasan.Loading)
        private set

    fun load() {
        viewModelScope.launch {
            ringkasan = try {
                StatusUiRingkasan.Success(repositoryLaporan.getRingkasan())
            } catch (e: Exception) {
                StatusUiRingkasan.Error(e.message ?: "Gagal memuat ringkasan")
            }
        }
    }

    fun logout(onSelesai: () -> Unit) {
        viewModelScope.launch {
            try {
                repositoryAuth.logout()
            } finally {
                onSelesai()
            }
        }
    }
}
