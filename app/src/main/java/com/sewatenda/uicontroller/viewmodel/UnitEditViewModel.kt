package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.modeldata.UnitAlatRequest
import com.sewatenda.repositori.RepositoryUnitAlat
import kotlinx.coroutines.launch

class UnitEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: RepositoryUnitAlat
) : ViewModel() {
    val id: Int = savedStateHandle.get<Int>("id") ?: 0
    var kategoriId by mutableStateOf("")
    var nama by mutableStateOf("")
    var stok by mutableStateOf("")
    var kondisi by mutableStateOf("baik")
    var harga by mutableStateOf("")
    var status by mutableStateOf<StatusForm>(StatusForm.Idle)
        private set

    fun load() {
        viewModelScope.launch {
            status = StatusForm.Loading
            try {
                val item = repository.getUnitAlatById(id)
                kategoriId = item.kategoriId.toString()
                nama = item.nama
                stok = item.stok.toString()
                kondisi = item.kondisi
                harga = item.hargaSewa.toString()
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
                repository.updateUnitAlat(
                    id,
                    UnitAlatRequest(
                        kategoriId = kategoriId.toIntOrNull() ?: 0,
                        nama = nama.trim(),
                        stok = stok.toIntOrNull() ?: 0,
                        kondisi = kondisi,
                        hargaSewa = harga.toDoubleOrNull() ?: 0.0
                    )
                )
                onSelesai()
                StatusForm.Idle
            } catch (e: Exception) {
                StatusForm.Error(e.message ?: "Gagal mengubah unit alat")
            }
        }
    }
}
