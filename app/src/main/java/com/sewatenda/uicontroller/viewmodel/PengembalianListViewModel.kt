package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.modeldata.PengembalianDto
import com.sewatenda.repositori.RepositoryPengembalian
import com.sewatenda.util.bulanIniPrefix
import com.sewatenda.util.formatBulanTahun
import kotlinx.coroutines.launch

class PengembalianListViewModel(private val repository: RepositoryPengembalian) : ViewModel() {
    var daftar by mutableStateOf<StatusUiPengembalian>(StatusUiPengembalian.Loading)
        private set
    var query by mutableStateOf("")

    private val semuaItem: List<PengembalianDto>
        get() = (daftar as? StatusUiPengembalian.Success)?.items.orEmpty()

    private val itemBulanIni: List<PengembalianDto>
        get() = semuaItem.filter { it.tanggalAktual.startsWith(bulanIniPrefix()) }

    val totalDendaBulanIni: Double get() = itemBulanIni.sumOf { it.denda }
    val alatDikembalikanBulanIni: Int get() = itemBulanIni.sumOf { it.jumlah }
    val jumlahKenaDendaBulanIni: Int get() = itemBulanIni.count { it.denda > 0.0 }

    val tampil: List<PengembalianDto>
        get() {
            val kata = query.trim().lowercase()
            return semuaItem
                .filter { k ->
                    if (kata.isBlank()) true
                    else k.pelangganNama.orEmpty().lowercase().contains(kata) ||
                        k.namaUnit.orEmpty().lowercase().contains(kata) ||
                        ("TRX-" + k.transaksiId.toString().padStart(6, '0')).lowercase().contains(kata) ||
                        k.statusDenda.lowercase().contains(kata) ||
                        (if (k.statusDenda == "lunas") "lunas" else "belum bayar").contains(kata) ||
                        (if (k.denda <= 0.0) "tepat waktu" else "denda").contains(kata)
                }
                .sortedWith(
                    compareByDescending<PengembalianDto> { it.tanggalAktual }.thenByDescending { it.id }
                )
        }

    /** Pasangan (nama bulan, daftar item) urut terbaru untuk judul grup. */
    val grupTampil: List<Pair<String, List<PengembalianDto>>>
        get() = tampil.groupBy { formatBulanTahun(it.tanggalAktual) }.toList()

    fun load() {
        viewModelScope.launch {
            if (daftar !is StatusUiPengembalian.Success) daftar = StatusUiPengembalian.Loading
            daftar = try {
                StatusUiPengembalian.Success(repository.getPengembalian(null, null, null, null))
            } catch (e: Exception) {
                StatusUiPengembalian.Error(e.message ?: "Gagal memuat pengembalian")
            }
        }
    }
}
