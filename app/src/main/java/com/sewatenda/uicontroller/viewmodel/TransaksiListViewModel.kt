package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.repositori.RepositoryTransaksi
import kotlinx.coroutines.launch

class TransaksiListViewModel(private val repository: RepositoryTransaksi) : ViewModel() {
    var daftar by mutableStateOf<StatusUiTransaksi>(StatusUiTransaksi.Loading)
        private set
    var query by mutableStateOf("")
    var status by mutableStateOf("")
    var dari by mutableStateOf("")
    var sampai by mutableStateOf("")

    fun load() {
        viewModelScope.launch {
            daftar = StatusUiTransaksi.Loading
            daftar = try {
                StatusUiTransaksi.Success(
                    repository.getTransaksi(
                        q = query.ifBlank { null },
                        status = status.ifBlank { null },
                        from = dari.ifBlank { null },
                        to = sampai.ifBlank { null }
                    )
                )
            } catch (e: Exception) {
                StatusUiTransaksi.Error(e.message ?: "Gagal memuat transaksi")
            }
        }
    }

    fun hapus(id: Int, onSelesai: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.deleteTransaksi(id)
                onSelesai()
            } catch (e: Exception) {
                daftar = StatusUiTransaksi.Error(e.message ?: "Gagal membatalkan transaksi")
            }
        }
    }
}
