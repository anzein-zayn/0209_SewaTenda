package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.repositori.RepositoryUnitAlat
import kotlinx.coroutines.launch

class UnitListViewModel(private val repository: RepositoryUnitAlat) : ViewModel() {
    var daftar by mutableStateOf<StatusUiUnit>(StatusUiUnit.Loading)
        private set
    var query by mutableStateOf("")
    var kategoriId by mutableStateOf("")
    var kondisi by mutableStateOf("")

    fun load() {
        viewModelScope.launch {
            daftar = StatusUiUnit.Loading
            daftar = try {
                val kid = kategoriId.toIntOrNull()
                StatusUiUnit.Success(
                    repository.getUnitAlat(
                        q = query.ifBlank { null },
                        kategoriId = kid,
                        kondisi = kondisi.ifBlank { null }
                    )
                )
            } catch (e: Exception) {
                StatusUiUnit.Error(e.message ?: "Gagal memuat unit alat")
            }
        }
    }

    fun hapus(id: Int, onSelesai: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.deleteUnitAlat(id)
                onSelesai()
            } catch (e: Exception) {
                daftar = StatusUiUnit.Error(e.message ?: "Gagal menghapus unit alat")
            }
        }
    }
}
