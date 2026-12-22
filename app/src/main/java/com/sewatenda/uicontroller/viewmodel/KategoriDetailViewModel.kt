package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.repositori.RepositoryKategori
import kotlinx.coroutines.launch

class KategoriDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: RepositoryKategori
) : ViewModel() {
    val id: Int = savedStateHandle.get<Int>("id") ?: 0
    var detail by mutableStateOf<StatusUiDetail>(StatusUiDetail.Loading)
        private set

    fun load() {
        viewModelScope.launch {
            detail = StatusUiDetail.Loading
            detail = try {
                StatusUiDetail.Success(repository.getKategoriById(id))
            } catch (e: Exception) {
                StatusUiDetail.Error(e.message ?: "Gagal memuat detail")
            }
        }
    }

    fun hapus(onSelesai: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.deleteKategori(id)
                onSelesai()
            } catch (e: Exception) {
                detail = StatusUiDetail.Error(e.message ?: "Gagal menghapus kategori")
            }
        }
    }
}
