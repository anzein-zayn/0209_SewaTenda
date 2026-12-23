package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.modeldata.PelangganDto
import com.sewatenda.modeldata.TransaksiDto
import com.sewatenda.repositori.RepositoryPelanggan
import com.sewatenda.repositori.RepositoryTransaksi
import kotlinx.coroutines.launch

class PelangganListViewModel(
    private val repository: RepositoryPelanggan,
    private val repositoryTransaksi: RepositoryTransaksi
) : ViewModel() {
    var daftar by mutableStateOf<StatusUiPelanggan>(StatusUiPelanggan.Loading)
        private set
    var query by mutableStateOf("")
    var urutan by mutableStateOf(0)

    private var transaksi by mutableStateOf<List<TransaksiDto>>(emptyList())

    private val semuaItem: List<PelangganDto>
        get() = (daftar as? StatusUiPelanggan.Success)?.items.orEmpty()

    val labelUrutan: String
        get() = listOf("Terbaru", "Terlama", "Nama A-Z").getOrElse(urutan) { "Terbaru" }

    val jumlahPelanggan: Int get() = semuaItem.size

    val tampil: List<PelangganDto>
        get() {
            val kata = query.trim()
            val digit = kata.filter { it.isDigit() }
            val cocok = semuaItem.filter { p ->
                if (kata.isBlank()) true
                else p.nama.lowercase().contains(kata.lowercase()) ||
                    (digit.isNotBlank() && p.noTelepon.filter { it.isDigit() }.contains(digit)) ||
                    p.noTelepon.contains(kata)
            }
            return when (urutan) {
                1 -> cocok.sortedBy { it.id }
                2 -> cocok.sortedBy { it.nama.lowercase() }
                else -> cocok.sortedByDescending { it.id }
            }
        }

    fun jumlahSewa(pelangganId: Int): Int =
        transaksi.count { it.pelangganId == pelangganId }

    fun terakhirSewa(pelangganId: Int): String? =
        transaksi.filter { it.pelangganId == pelangganId }
            .maxByOrNull { it.tanggalSewa }?.tanggalSewa

    fun load() {
        viewModelScope.launch {
            if (daftar !is StatusUiPelanggan.Success) daftar = StatusUiPelanggan.Loading
            daftar = try {
                StatusUiPelanggan.Success(repository.getPelanggan(null))
            } catch (e: Exception) {
                StatusUiPelanggan.Error(e.message ?: "Gagal memuat pelanggan")
            }
            transaksi = try {
                repositoryTransaksi.getTransaksi(null, null, null, null)
            } catch (e: Exception) {
                emptyList()
            }
        }
    }
}
