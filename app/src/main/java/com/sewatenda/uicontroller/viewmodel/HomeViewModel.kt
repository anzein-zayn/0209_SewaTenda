package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.repositori.RepositoryAuth
import com.sewatenda.repositori.RepositoryLaporan
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repositoryAuth: RepositoryAuth,
    private val repositoryLaporan: RepositoryLaporan
) : ViewModel() {
    val namaPengguna: String
        get() = repositoryAuth.namaPengguna ?: "Admin"

    var ringkasan by mutableStateOf<StatusUiRingkasan>(StatusUiRingkasan.Loading)
        private set

    fun loadRingkasan() {
        viewModelScope.launch {
            ringkasan = StatusUiRingkasan.Loading
            ringkasan = try {
                StatusUiRingkasan.Success(repositoryLaporan.getRingkasan())
            } catch (e: Exception) {
                StatusUiRingkasan.Error(e.message ?: "Gagal memuat ringkasan")
            }
        }
    }

    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                repositoryAuth.logout()
            } finally {
                onSuccess()
            }
        }
    }
}
