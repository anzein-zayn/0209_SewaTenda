package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.repositori.RepositoryUnitAlat
import kotlinx.coroutines.launch

class UnitDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: RepositoryUnitAlat
) : ViewModel() {
    val id: Int = savedStateHandle.get<Int>("id") ?: 0
    var detail by mutableStateOf<StatusUiDetailUnit>(StatusUiDetailUnit.Loading)
        private set
    var pesanError by mutableStateOf<String?>(null)
        private set
    var memproses by mutableStateOf(false)
        private set

    fun load() {
        viewModelScope.launch {
            if (detail !is StatusUiDetailUnit.Success) detail = StatusUiDetailUnit.Loading
            detail = try {
                StatusUiDetailUnit.Success(repository.getUnitAlatById(id))
            } catch (e: Exception) {
                StatusUiDetailUnit.Error(e.message ?: "Gagal memuat detail")
            }
        }
    }

    fun ubahStok(delta: Int) {
        viewModelScope.launch {
            memproses = true
            pesanError = null
            try {
                val baru = repository.ubahStok(id, delta)
                // Endpoint stok bisa mengembalikan data parsial; pastikan nama/kategori tetap ada.
                val lengkap = if (baru.nama.isBlank()) repository.getUnitAlatById(id) else baru
                detail = StatusUiDetailUnit.Success(lengkap)
            } catch (e: Exception) {
                pesanError = e.message ?: "Gagal mengubah stok"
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
                repository.deleteUnitAlat(id)
                memproses = false
                onSelesai()
            } catch (e: Exception) {
                memproses = false
                pesanError = e.message ?: "Gagal menghapus unit alat"
            }
        }
    }

    fun bersihkanError() {
        pesanError = null
    }
}
