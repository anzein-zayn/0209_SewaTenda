package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.repositori.RepositoryLaporan
import kotlinx.coroutines.launch

class LaporanViewModel(private val repository: RepositoryLaporan) : ViewModel() {
    var jenis by mutableStateOf("transaksi")
    var dari by mutableStateOf("")
    var sampai by mutableStateOf("")
    var status by mutableStateOf<StatusUiLaporan>(StatusUiLaporan.Loading)
        private set

    fun load() {
        viewModelScope.launch {
            status = StatusUiLaporan.Loading
            status = try {
                val from = dari.ifBlank { null }
                val to = sampai.ifBlank { null }
                val items = if (jenis == "transaksi") {
                    repository.getLaporanTransaksi(from, to)
                } else {
                    repository.getLaporanPengembalian(from, to)
                }
                StatusUiLaporan.Success(items)
            } catch (e: Exception) {
                StatusUiLaporan.Error(e.message ?: "Gagal memuat laporan")
            }
        }
    }
}
