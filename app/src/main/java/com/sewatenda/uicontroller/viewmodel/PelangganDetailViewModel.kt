package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.repositori.RepositoryPelanggan
import kotlinx.coroutines.launch

class PelangganDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: RepositoryPelanggan
) : ViewModel() {
    val id: Int = savedStateHandle.get<Int>("id") ?: 0
    var detail by mutableStateOf<StatusUiDetailPelanggan>(StatusUiDetailPelanggan.Loading)
        private set
    var pesanError by mutableStateOf<String?>(null)
        private set
    var memproses by mutableStateOf(false)
        private set

    fun load() {
        viewModelScope.launch {
            if (detail !is StatusUiDetailPelanggan.Success) detail = StatusUiDetailPelanggan.Loading
            detail = try {
                StatusUiDetailPelanggan.Success(repository.getPelangganById(id))
            } catch (e: Exception) {
                StatusUiDetailPelanggan.Error(e.message ?: "Gagal memuat detail")
            }
        }
    }

    fun hapus(onSelesai: () -> Unit) {
        viewModelScope.launch {
            memproses = true
            pesanError = null
            try {
                repository.deletePelanggan(id)
                memproses = false
                onSelesai()
            } catch (e: Exception) {
                memproses = false
                pesanError = e.message ?: "Gagal menghapus pelanggan"
            }
        }
    }

    fun bersihkanError() {
        pesanError = null
    }
}
