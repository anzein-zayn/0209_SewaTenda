package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.modeldata.KategoriRequest
import com.sewatenda.repositori.RepositoryKategori
import kotlinx.coroutines.launch

class KategoriEntryViewModel(private val repository: RepositoryKategori) : ViewModel() {
    var nama by mutableStateOf("")
    var deskripsi by mutableStateOf("")
    var ikon by mutableStateOf("")
    var aktif by mutableStateOf(true)
    var status by mutableStateOf<StatusForm>(StatusForm.Idle)
        private set

    fun simpan(onSelesai: () -> Unit) {
        viewModelScope.launch {
            status = StatusForm.Loading
            status = try {
                repository.createKategori(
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
                StatusForm.Error(e.message ?: "Gagal menyimpan kategori")
            }
        }
    }
}
