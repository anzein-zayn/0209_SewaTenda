package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.repositori.RepositoryPengembalian
import kotlinx.coroutines.launch

class PengembalianDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: RepositoryPengembalian
) : ViewModel() {
    val id: Int = savedStateHandle.get<Int>("id") ?: 0
    var detail by mutableStateOf<StatusUiDetailPengembalian>(StatusUiDetailPengembalian.Loading)
        private set

    fun load() {
        viewModelScope.launch {
            detail = StatusUiDetailPengembalian.Loading
            detail = try {
                StatusUiDetailPengembalian.Success(repository.getPengembalianById(id))
            } catch (e: Exception) {
                StatusUiDetailPengembalian.Error(e.message ?: "Gagal memuat detail")
            }
        }
    }

    fun lunasiDenda() {
        viewModelScope.launch {
            try {
                detail = StatusUiDetailPengembalian.Success(repository.ubahDenda(id, "lunas"))
            } catch (e: Exception) {
                detail = StatusUiDetailPengembalian.Error(e.message ?: "Gagal melunasi denda")
            }
        }
    }

    fun hapus(onSelesai: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.deletePengembalian(id)
                onSelesai()
            } catch (e: Exception) {
                detail = StatusUiDetailPengembalian.Error(e.message ?: "Gagal menghapus pengembalian")
            }
        }
    }
}
