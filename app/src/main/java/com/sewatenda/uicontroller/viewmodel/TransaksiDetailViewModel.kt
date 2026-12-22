package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.repositori.RepositoryTransaksi
import kotlinx.coroutines.launch

class TransaksiDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: RepositoryTransaksi
) : ViewModel() {
    val id: Int = savedStateHandle.get<Int>("id") ?: 0
    var detail by mutableStateOf<StatusUiDetailTransaksi>(StatusUiDetailTransaksi.Loading)
        private set

    fun load() {
        viewModelScope.launch {
            detail = StatusUiDetailTransaksi.Loading
            detail = try {
                StatusUiDetailTransaksi.Success(repository.getTransaksiById(id))
            } catch (e: Exception) {
                StatusUiDetailTransaksi.Error(e.message ?: "Gagal memuat detail")
            }
        }
    }

    fun ubahStatus(statusBaru: String) {
        viewModelScope.launch {
            try {
                detail = StatusUiDetailTransaksi.Success(repository.ubahStatus(id, statusBaru))
            } catch (e: Exception) {
                detail = StatusUiDetailTransaksi.Error(e.message ?: "Gagal mengubah status")
            }
        }
    }

    fun hapus(onSelesai: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.deleteTransaksi(id)
                onSelesai()
            } catch (e: Exception) {
                detail = StatusUiDetailTransaksi.Error(e.message ?: "Gagal membatalkan transaksi")
            }
        }
    }
}
