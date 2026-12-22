package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.modeldata.PengembalianRequest
import com.sewatenda.repositori.RepositoryPengembalian
import kotlinx.coroutines.launch

class PengembalianEntryViewModel(
    private val repository: RepositoryPengembalian
) : PengembalianFormVm(repository, 0)

class PengembalianEditViewModel(
    savedStateHandle: SavedStateHandle,
    repository: RepositoryPengembalian
) : PengembalianFormVm(repository, savedStateHandle.get<Int>("id") ?: 0)

open class PengembalianFormVm(
    private val repository: RepositoryPengembalian,
    val id: Int
) : ViewModel() {
    var transaksiId by mutableStateOf("")
    var tanggalAktual by mutableStateOf("")
    var catatan by mutableStateOf("")
    var status by mutableStateOf<StatusForm>(StatusForm.Idle)
        private set

    fun load() {
        if (id == 0) return
        viewModelScope.launch {
            status = StatusForm.Loading
            try {
                val item = repository.getPengembalianById(id)
                transaksiId = item.transaksiId.toString()
                tanggalAktual = item.tanggalAktual
                catatan = item.catatan.orEmpty()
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
                val request = PengembalianRequest(
                    transaksiId = transaksiId.toIntOrNull() ?: 0,
                    tanggalAktual = tanggalAktual,
                    catatan = catatan.ifBlank { null }
                )
                if (id == 0) repository.createPengembalian(request)
                else repository.updatePengembalian(id, request)
                onSelesai()
                StatusForm.Idle
            } catch (e: Exception) {
                StatusForm.Error(e.message ?: "Gagal menyimpan pengembalian")
            }
        }
    }
}
