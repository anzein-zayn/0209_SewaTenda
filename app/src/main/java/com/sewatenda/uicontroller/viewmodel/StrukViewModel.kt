package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.repositori.RepositoryTransaksi
import kotlinx.coroutines.launch

sealed interface StatusFile {
    object Idle : StatusFile
    object Loading : StatusFile
    object Sukses : StatusFile
    data class Error(val message: String) : StatusFile
}

class StrukViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryTransaksi: RepositoryTransaksi
) : ViewModel() {
    val id: Int = savedStateHandle.get<Int>("id") ?: 0
    var isi by mutableStateOf<ByteArray?>(null)
        private set
    var status by mutableStateOf<StatusFile>(StatusFile.Idle)
        private set

    fun unduh() {
        viewModelScope.launch {
            status = StatusFile.Loading
            status = try {
                isi = repositoryTransaksi.unduhStruk(id)
                StatusFile.Sukses
            } catch (e: Exception) {
                StatusFile.Error(e.message ?: "Gagal mengunduh struk")
            }
        }
    }
}
