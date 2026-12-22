package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.modeldata.UnitAlatRequest
import com.sewatenda.repositori.RepositoryUnitAlat
import kotlinx.coroutines.launch

class UnitEntryViewModel(private val repository: RepositoryUnitAlat) : ViewModel() {
    var kategoriId by mutableStateOf("")
    var nama by mutableStateOf("")
    var stok by mutableStateOf("")
    var kondisi by mutableStateOf("baik")
    var harga by mutableStateOf("")
    var status by mutableStateOf<StatusForm>(StatusForm.Idle)
        private set

    fun simpan(onSelesai: () -> Unit) {
        viewModelScope.launch {
            status = StatusForm.Loading
            status = try {
                repository.createUnitAlat(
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
                StatusForm.Error(e.message ?: "Gagal menyimpan unit alat")
            }
        }
    }
}
