package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.repositori.RepositoryPengembalian
import kotlinx.coroutines.launch

class PengembalianListViewModel(private val repository: RepositoryPengembalian) : ViewModel() {
    var daftar by mutableStateOf<StatusUiPengembalian>(StatusUiPengembalian.Loading)
        private set
    var query by mutableStateOf("")
    var statusDenda by mutableStateOf("")

    fun load() {
        viewModelScope.launch {
            daftar = StatusUiPengembalian.Loading
            daftar = try {
                StatusUiPengembalian.Success(
                    repository.getPengembalian(
                        q = query.ifBlank { null },
                        statusDenda = statusDenda.ifBlank { null }
                    )
                )
            } catch (e: Exception) {
                StatusUiPengembalian.Error(e.message ?: "Gagal memuat pengembalian")
            }
        }
    }
}
