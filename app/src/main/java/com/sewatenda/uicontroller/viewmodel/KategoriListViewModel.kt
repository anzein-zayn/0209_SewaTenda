package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.modeldata.KategoriDto
import com.sewatenda.repositori.RepositoryKategori
import kotlinx.coroutines.launch

class KategoriListViewModel(private val repository: RepositoryKategori) : ViewModel() {
    var daftar by mutableStateOf<StatusUiKategori>(StatusUiKategori.Loading)
        private set
    var query by mutableStateOf("")

    fun load(kataKunci: String? = query) {
        viewModelScope.launch {
            daftar = StatusUiKategori.Loading
            daftar = try {
                StatusUiKategori.Success(repository.getKategori(kataKunci))
            } catch (e: Exception) {
                StatusUiKategori.Error(e.message ?: "Gagal memuat kategori")
            }
        }
    }

    fun hapus(id: Int, onSelesai: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.deleteKategori(id)
                onSelesai()
            } catch (e: Exception) {
                daftar = StatusUiKategori.Error(e.message ?: "Gagal menghapus kategori")
            }
        }
    }
}
