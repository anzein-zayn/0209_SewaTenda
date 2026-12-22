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

    fun load() {
        viewModelScope.launch {
            detail = StatusUiDetailUnit.Loading
            detail = try {
                StatusUiDetailUnit.Success(repository.getUnitAlatById(id))
            } catch (e: Exception) {
                StatusUiDetailUnit.Error(e.message ?: "Gagal memuat detail")
            }
        }
    }

    fun ubahStok(delta: Int) {
        viewModelScope.launch {
            try {
                val baru = repository.ubahStok(id, delta)
                detail = StatusUiDetailUnit.Success(baru)
            } catch (e: Exception) {
                detail = StatusUiDetailUnit.Error(e.message ?: "Gagal mengubah stok")
            }
        }
    }

    fun hapus(onSelesai: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.deleteUnitAlat(id)
                onSelesai()
            } catch (e: Exception) {
                detail = StatusUiDetailUnit.Error(e.message ?: "Gagal menghapus unit alat")
            }
        }
    }
}
