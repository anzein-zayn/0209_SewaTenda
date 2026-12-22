package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.modeldata.KategoriRequest
import com.sewatenda.repositori.RepositoryKategori
import kotlinx.coroutines.launch

class KategoriEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: RepositoryKategori
) : ViewModel() {
    val id: Int = savedStateHandle.get<Int>("id") ?: 0
    var nama by mutableStateOf("")
    var deskripsi by mutableStateOf("")
    var ikon by mutableStateOf("")
    var aktif by mutableStateOf(true)
    var status by mutableStateOf<StatusForm>(StatusForm.Idle)
        private set

    fun load() {
        viewModelScope.launch {
            status = StatusForm.Loading
            try {
                val item = repository.getKategoriById(id)
                nama = item.nama
                deskripsi = item.deskripsi.orEmpty()
                ikon = item.ikon.orEmpty()
                aktif = item.aktif == 1
                status = StatusForm.Idle
            } catch (e: Exception) {
                status = StatusForm.Error(e.message ?: "Gagal memuat data")
            }
        }
    }

    fun simpan(onSelesai: () -> Unit) {
        viewModelScope.launch {
            status = StatusForm.Loading
            status = try {
                repository.updateKategori(
                    id,
                    KategoriRequest(
                        nama = nama.trim(),
                        deskripsi = deskripsi.ifBlank { null },
                        ikon = ikon.ifBlank { null },
                        aktif = if (aktif) 1 else 0
                    )
                )
                onSelesai()
                StatusForm.Idle
            } catch (e: Exception) {
                StatusForm.Error(e.message ?: "Gagal mengubah kategori")
            }
        }
    }
}
