package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.modeldata.TransaksiRequest
import com.sewatenda.repositori.RepositoryTransaksi
import kotlinx.coroutines.launch

class TransaksiEntryViewModel(
    private val repository: RepositoryTransaksi
) : TransaksiFormVm(repository, 0)

class TransaksiEditViewModel(
    savedStateHandle: SavedStateHandle,
    repository: RepositoryTransaksi
) : TransaksiFormVm(repository, savedStateHandle.get<Int>("id") ?: 0)

open class TransaksiFormVm(
    private val repository: RepositoryTransaksi,
    val id: Int
) : ViewModel() {
    var pelangganId by mutableStateOf("")
    var unitId by mutableStateOf("")
    var jumlah by mutableStateOf("1")
    var tanggalSewa by mutableStateOf("")
    var tanggalKembali by mutableStateOf("")
    var status by mutableStateOf<StatusForm>(StatusForm.Idle)
        private set

    fun load() {
        if (id == 0) return
        viewModelScope.launch {
            status = StatusForm.Loading
            try {
                val item = repository.getTransaksiById(id)
                pelangganId = item.pelangganId.toString()
                unitId = item.unitId.toString()
                jumlah = item.jumlah.toString()
                tanggalSewa = item.tanggalSewa
                tanggalKembali = item.tanggalRencanaKembali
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
                val request = TransaksiRequest(
                    pelangganId = pelangganId.toIntOrNull() ?: 0,
                    unitId = unitId.toIntOrNull() ?: 0,
                    jumlah = jumlah.toIntOrNull() ?: 1,
                    tanggalSewa = tanggalSewa,
                    tanggalRencanaKembali = tanggalKembali
                )
                if (id == 0) repository.createTransaksi(request)
                else repository.updateTransaksi(id, request)
                onSelesai()
                StatusForm.Idle
            } catch (e: Exception) {
                StatusForm.Error(e.message ?: "Gagal menyimpan transaksi")
            }
        }
    }
}
