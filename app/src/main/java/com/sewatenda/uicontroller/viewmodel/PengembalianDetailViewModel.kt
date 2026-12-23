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
    var pesanError by mutableStateOf<String?>(null)
        private set
    var memproses by mutableStateOf(false)
        private set

    fun load() {
        viewModelScope.launch {
            if (detail !is StatusUiDetailPengembalian.Success) detail = StatusUiDetailPengembalian.Loading
            detail = try {
                StatusUiDetailPengembalian.Success(repository.getPengembalianById(id))
            } catch (e: Exception) {
                StatusUiDetailPengembalian.Error(e.message ?: "Gagal memuat detail")
            }
        }
    }

    fun lunasiDenda() {
        viewModelScope.launch {
            memproses = true
            pesanError = null
            try {
                detail = StatusUiDetailPengembalian.Success(repository.ubahDenda(id, "lunas"))
            } catch (e: Exception) {
                pesanError = e.message ?: "Gagal melunasi denda"
            } finally {
                memproses = false
            }
        }
    }

    fun hapus(onSelesai: () -> Unit) {
        viewModelScope.launch {
            memproses = true
            pesanError = null
            try {
                repository.deletePengembalian(id)
                memproses = false
                onSelesai()
            } catch (e: Exception) {
                memproses = false
                pesanError = e.message ?: "Gagal menghapus pengembalian"
            }
        }
    }

    fun bersihkanError() {
        pesanError = null
    }
}
