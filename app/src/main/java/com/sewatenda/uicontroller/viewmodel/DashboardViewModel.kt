package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.modeldata.TransaksiDto
import com.sewatenda.repositori.RepositoryAuth
import com.sewatenda.repositori.RepositoryLaporan
import com.sewatenda.repositori.RepositoryTransaksi
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val repositoryAuth: RepositoryAuth,
    private val repositoryLaporan: RepositoryLaporan,
    private val repositoryTransaksi: RepositoryTransaksi
) : ViewModel() {
    val namaPengguna: String get() = repositoryAuth.namaPengguna ?: "Admin"
    var ringkasan by mutableStateOf<StatusUiRingkasan>(StatusUiRingkasan.Loading)
        private set
    var transaksiTerbaru by mutableStateOf<List<TransaksiDto>>(emptyList())
        private set

    fun load() {
        viewModelScope.launch {
            ringkasan = try {
                StatusUiRingkasan.Success(repositoryLaporan.getRingkasan())
            } catch (e: Exception) {
                StatusUiRingkasan.Error(e.message ?: "Gagal memuat ringkasan")
            }
            transaksiTerbaru = try {
                repositoryTransaksi.getTransaksi().take(3)
            } catch (e: Exception) {
                emptyList()
            }
        }
    }
}
