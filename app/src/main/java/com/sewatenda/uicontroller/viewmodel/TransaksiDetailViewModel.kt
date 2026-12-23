package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.repositori.RepositoryTransaksi
import kotlinx.coroutines.launch

class TransaksiDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: RepositoryTransaksi
) : ViewModel() {
    val id: Int = savedStateHandle.get<Int>("id") ?: 0
    var detail by mutableStateOf<StatusUiDetailTransaksi>(StatusUiDetailTransaksi.Loading)
        private set
    var pesanError by mutableStateOf<String?>(null)
        private set
    var memproses by mutableStateOf(false)
        private set
    var memuatStruk by mutableStateOf(false)
        private set
    var pesanStruk by mutableStateOf<String?>(null)
        private set

    fun load() {
        viewModelScope.launch {
            if (detail !is StatusUiDetailTransaksi.Success) detail = StatusUiDetailTransaksi.Loading
            detail = try {
                StatusUiDetailTransaksi.Success(repository.getTransaksiById(id))
            } catch (e: Exception) {
                StatusUiDetailTransaksi.Error(e.message ?: "Gagal memuat detail")
            }
        }
    }

    // Endpoint status hanya mengembalikan id & status, jadi detail diambil ulang
    // agar nama pelanggan, unit, dan harga tetap lengkap.
    fun ubahStatus(statusBaru: String) {
        viewModelScope.launch {
            memproses = true
            pesanError = null
            try {
                repository.ubahStatus(id, statusBaru)
                detail = StatusUiDetailTransaksi.Success(repository.getTransaksiById(id))
            } catch (e: Exception) {
                pesanError = e.message ?: "Gagal mengubah status"
            } finally {
                memproses = false
            }
        }
    }

    fun unduhStruk(onSukses: (ByteArray) -> Unit) {
        viewModelScope.launch {
            memuatStruk = true
            pesanStruk = null
            try {
                onSukses(repository.unduhStruk(id))
            } catch (e: Exception) {
                pesanStruk = e.message ?: "Gagal mengunduh struk"
            } finally {
                memuatStruk = false
            }
        }
    }

    fun bersihkanPesanStruk() {
        pesanStruk = null
    }

    fun hapus(onSelesai: () -> Unit) {
        viewModelScope.launch {
            memproses = true
            pesanError = null
            try {
                repository.deleteTransaksi(id)
                memproses = false
                onSelesai()
            } catch (e: Exception) {
                memproses = false
                pesanError = e.message ?: "Gagal membatalkan transaksi"
            }
        }
    }

    fun bersihkanError() {
        pesanError = null
    }
}
