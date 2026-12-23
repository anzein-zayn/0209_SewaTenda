package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.modeldata.PelangganRequest
import com.sewatenda.repositori.RepositoryPelanggan
import kotlinx.coroutines.launch

class PelangganEntryViewModel(
    repository: RepositoryPelanggan
) : PelangganFormVm(repository, 0)

class PelangganEditViewModel(
    savedStateHandle: SavedStateHandle,
    repository: RepositoryPelanggan
) : PelangganFormVm(repository, savedStateHandle.get<Int>("id") ?: 0)

open class PelangganFormVm(
    private val repository: RepositoryPelanggan,
    val id: Int
) : ViewModel() {
    var nama by mutableStateOf("")
    var telepon by mutableStateOf("")
    var alamat by mutableStateOf("")
    var catatan by mutableStateOf("")
    var status by mutableStateOf<StatusForm>(StatusForm.Idle)
        private set
    var memuat by mutableStateOf(false)
        private set

    private var sudahDimuat = false

    fun bersihkanError() {
        if (status is StatusForm.Error) status = StatusForm.Idle
    }

    fun load() {
        if (id == 0 || sudahDimuat) {
            if (id == 0) status = StatusForm.Idle
            return
        }
        viewModelScope.launch {
            memuat = true
            try {
                val item = repository.getPelangganById(id)
                nama = item.nama
                telepon = item.noTelepon
                alamat = item.alamat.orEmpty()
                catatan = item.catatan.orEmpty()
                sudahDimuat = true
                status = StatusForm.Idle
            } catch (e: Exception) {
                status = StatusForm.Error(e.message ?: "Gagal memuat data")
            } finally {
                memuat = false
            }
        }
    }

    fun simpan(onSelesai: () -> Unit) {
        viewModelScope.launch {
            status = StatusForm.Loading
            status = try {
                val request = PelangganRequest(
                    nama = nama.trim(),
                    noTelepon = telepon.trim(),
                    alamat = alamat.ifBlank { null },
                    catatan = catatan.ifBlank { null }
                )
                if (id == 0) repository.createPelanggan(request)
                else repository.updatePelanggan(id, request)
                onSelesai()
                StatusForm.Idle
            } catch (e: Exception) {
                StatusForm.Error(e.message ?: "Gagal menyimpan pelanggan")
            }
        }
    }
}
