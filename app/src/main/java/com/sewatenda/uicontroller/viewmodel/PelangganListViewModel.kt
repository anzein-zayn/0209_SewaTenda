package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.repositori.RepositoryPelanggan
import kotlinx.coroutines.launch

class PelangganListViewModel(private val repository: RepositoryPelanggan) : ViewModel() {
    var daftar by mutableStateOf<StatusUiPelanggan>(StatusUiPelanggan.Loading)
        private set
    var query by mutableStateOf("")

    fun load() {
        viewModelScope.launch {
            daftar = StatusUiPelanggan.Loading
            daftar = try {
                StatusUiPelanggan.Success(
                    repository.getPelanggan(query.ifBlank { null })
                )
            } catch (e: Exception) {
                StatusUiPelanggan.Error(e.message ?: "Gagal memuat pelanggan")
            }
        }
    }

    fun hapus(id: Int, onSelesai: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.deletePelanggan(id)
                onSelesai()
            } catch (e: Exception) {
                daftar = StatusUiPelanggan.Error(e.message ?: "Gagal menghapus pelanggan")
            }
        }
    }
}
