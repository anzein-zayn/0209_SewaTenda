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
    var pesanError by mutableStateOf<String?>(null)
        private set
    var menghapus by mutableStateOf(false)
        private set

    fun load() {
        viewModelScope.launch {
            if (detail !is StatusUiDetail.Success) detail = StatusUiDetail.Loading
            detail = try {
                StatusUiDetail.Success(repository.getKategoriById(id))
            } catch (e: Exception) {
                StatusUiDetail.Error(e.message ?: "Gagal memuat detail")
            }
        }
    }

    fun hapus(onSelesai: () -> Unit) {
        viewModelScope.launch {
            menghapus = true
            pesanError = null
            try {
                repository.deleteKategori(id)
                menghapus = false
                onSelesai()
            } catch (e: Exception) {
                menghapus = false
                pesanError = e.message ?: "Gagal menghapus kategori"
            }
        }
    }

    fun bersihkanError() {
        pesanError = null
    }
}
