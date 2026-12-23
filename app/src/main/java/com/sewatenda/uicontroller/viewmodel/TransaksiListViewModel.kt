package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.modeldata.TransaksiDto
import com.sewatenda.repositori.RepositoryTransaksi
import com.sewatenda.util.bulanIniPrefix
import com.sewatenda.util.formatTanggalPendek
import kotlinx.coroutines.launch

class TransaksiListViewModel(private val repository: RepositoryTransaksi) : ViewModel() {
    var daftar by mutableStateOf<StatusUiTransaksi>(StatusUiTransaksi.Loading)
        private set
    var query by mutableStateOf("")
    var filterStatus by mutableStateOf("semua")
    var dari by mutableStateOf("")
    var sampai by mutableStateOf("")

    private val semuaItem: List<TransaksiDto>
        get() = (daftar as? StatusUiTransaksi.Success)?.items.orEmpty()

    private val cocokFilter: List<TransaksiDto>
        get() {
            val kata = query.trim().lowercase()
            return semuaItem.filter { t ->
                (filterStatus == "semua" || t.status == filterStatus) &&
                    (dari.isBlank() || t.tanggalSewa >= dari) &&
                    (sampai.isBlank() || t.tanggalSewa <= sampai) &&
                    (kata.isBlank() ||
                        t.pelanggan?.nama.orEmpty().lowercase().contains(kata) ||
                        t.unit?.nama.orEmpty().lowercase().contains(kata) ||
                        t.kode.lowercase().contains(kata) ||
                        kodeTransaksiId(t.id).lowercase().contains(kata) ||
                        t.tanggalSewa.contains(kata) ||
                        formatTanggalPendek(t.tanggalSewa).lowercase().contains(kata) ||
                        t.tanggalRencanaKembali.contains(kata) ||
                        formatTanggalPendek(t.tanggalRencanaKembali).lowercase().contains(kata))
            }
        }

    val tampil: List<TransaksiDto>
        get() = cocokFilter.sortedWith(
            compareByDescending<TransaksiDto> { it.tanggalSewa }.thenByDescending { it.id }
        )

    private val tampilBulanIni: List<TransaksiDto>
        get() = tampil.filter { it.tanggalSewa.startsWith(bulanIniPrefix()) }

    val jumlahBulanIni: Int get() = tampilBulanIni.size
    val totalBulanIni: Double get() = tampilBulanIni.sumOf { it.totalBiaya }

    val adaFilterTanggal: Boolean get() = dari.isNotBlank() || sampai.isNotBlank()

    fun bersihkanTanggal() {
        dari = ""
        sampai = ""
    }

    fun load() {
        viewModelScope.launch {
            if (daftar !is StatusUiTransaksi.Success) daftar = StatusUiTransaksi.Loading
            daftar = try {
                StatusUiTransaksi.Success(repository.getTransaksi(null, null, null, null))
            } catch (e: Exception) {
                StatusUiTransaksi.Error(e.message ?: "Gagal memuat transaksi")
            }
        }
    }
}

internal fun kodeTransaksiId(id: Int): String = "TRX-" + id.toString().padStart(6, '0')
