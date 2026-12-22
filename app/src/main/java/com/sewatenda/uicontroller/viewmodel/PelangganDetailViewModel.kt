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

    fun load() {
        viewModelScope.launch {
            detail = StatusUiDetailPelanggan.Loading
            detail = try {
                StatusUiDetailPelanggan.Success(repository.getPelangganById(id))
            } catch (e: Exception) {
                StatusUiDetailPelanggan.Error(e.message ?: "Gagal memuat detail")
            }
        }
    }

    fun hapus(onSelesai: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.deletePelanggan(id)
                onSelesai()
            } catch (e: Exception) {
                detail = StatusUiDetailPelanggan.Error(e.message ?: "Gagal menghapus pelanggan")
            }
        }
    }
}
