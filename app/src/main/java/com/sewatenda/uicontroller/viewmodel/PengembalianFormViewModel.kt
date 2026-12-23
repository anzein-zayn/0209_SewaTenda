package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.modeldata.PengembalianDto
import com.sewatenda.modeldata.PengembalianRequest
import com.sewatenda.modeldata.TransaksiDto
import com.sewatenda.modeldata.TransaksiPelanggan
import com.sewatenda.modeldata.TransaksiUnit
import com.sewatenda.repositori.RepositoryPengembalian
import com.sewatenda.repositori.RepositoryTransaksi
import com.sewatenda.util.hariIniIso
import com.sewatenda.util.hariTerlambat
import kotlinx.coroutines.launch

private const val TARIF_DENDA = 0.20

class PengembalianEntryViewModel(
    savedStateHandle: SavedStateHandle,
    repository: RepositoryPengembalian,
    repositoryTransaksi: RepositoryTransaksi
) : PengembalianFormVm(
    repository,
    repositoryTransaksi,
    transaksiIdAwal = savedStateHandle.get<Int>("transaksiId") ?: 0,
    id = 0
)

class PengembalianEditViewModel(
    savedStateHandle: SavedStateHandle,
    repository: RepositoryPengembalian,
    repositoryTransaksi: RepositoryTransaksi
) : PengembalianFormVm(
    repository,
    repositoryTransaksi,
    transaksiIdAwal = 0,
    id = savedStateHandle.get<Int>("id") ?: 0
)

open class PengembalianFormVm(
    private val repository: RepositoryPengembalian,
    private val repositoryTransaksi: RepositoryTransaksi,
    private val transaksiIdAwal: Int,
    val id: Int
) : ViewModel() {
    var transaksiId by mutableStateOf("")
    var tanggalAktual by mutableStateOf(hariIniIso())
    var catatan by mutableStateOf("")
    var statusDenda by mutableStateOf("belum_bayar")

    var transaksiList by mutableStateOf<List<TransaksiDto>>(emptyList())
    var transaksiTerpilih by mutableStateOf<TransaksiDto?>(null)
        private set

    var memuat by mutableStateOf(false)
        private set
    var errorMuat by mutableStateOf<String?>(null)
        private set
    var status by mutableStateOf<StatusForm>(StatusForm.Idle)
        private set

    // Data pengembalian lama (untuk mode edit) sebagai cadangan harga & rencana kembali.
    private var pengembalianLama by mutableStateOf<PengembalianDto?>(null)
    private var sudahDimuat = false

    val modeEdit: Boolean get() = id != 0

    fun bersihkanError() {
        if (status is StatusForm.Error) status = StatusForm.Idle
    }

    fun load() {
        if (sudahDimuat) return
        viewModelScope.launch {
            memuat = true
            errorMuat = null
            try {
                if (id == 0) {
                    val semua = repositoryTransaksi.getTransaksi(null, null, null, null)
                    transaksiList = semua.filter { it.status != "dikembalikan" }
                    if (transaksiIdAwal > 0) {
                        val pilih = transaksiList.firstOrNull { it.id == transaksiIdAwal }
                            ?: try {
                                repositoryTransaksi.getTransaksiById(transaksiIdAwal)
                                    .takeIf { it.status != "dikembalikan" }
                            } catch (e: Exception) {
                                null
                            }
                        if (pilih != null) {
                            transaksiId = pilih.id.toString()
                            transaksiTerpilih = pilih
                        }
                    }
                } else {
                    val item = repository.getPengembalianById(id)
                    pengembalianLama = item
                    transaksiId = item.transaksiId.toString()
                    tanggalAktual = item.tanggalAktual
                    catatan = item.catatan.orEmpty()
                    statusDenda = if (item.denda <= 0.0) "lunas" else item.statusDenda
                    val trx = try {
                        repositoryTransaksi.getTransaksiById(item.transaksiId)
                    } catch (e: Exception) {
                        null
                    }
                    transaksiTerpilih = trx ?: TransaksiDto(
                        id = item.transaksiId,
                        kode = "TRX-" + item.transaksiId.toString().padStart(6, '0'),
                        jumlah = item.jumlah,
                        tanggalRencanaKembali = item.tanggalKembaliRencana.orEmpty(),
                        status = "dikembalikan",
                        pelanggan = TransaksiPelanggan(item.pelangganNama.orEmpty()),
                        unit = TransaksiUnit(item.namaUnit.orEmpty(), item.hargaPerHari)
                    )
                }
                sudahDimuat = true
            } catch (e: Exception) {
                errorMuat = e.message ?: "Gagal memuat data"
            } finally {
                memuat = false
            }
        }
    }

    fun pilihTransaksi(trx: TransaksiDto) {
        transaksiId = trx.id.toString()
        transaksiTerpilih = trx
        if (status is StatusForm.Error) status = StatusForm.Idle
    }

    fun tanggalKembaliRencana(): String =
        transaksiTerpilih?.tanggalRencanaKembali?.takeIf { it.isNotBlank() }
            ?: pengembalianLama?.tanggalKembaliRencana.orEmpty()

    fun hargaPerHari(): Double =
        transaksiTerpilih?.unit?.hargaSewa?.takeIf { it > 0.0 }
            ?: pengembalianLama?.hargaPerHari
            ?: 0.0

    fun terlambatHari(): Int = hariTerlambat(tanggalAktual, tanggalKembaliRencana())

    fun denda(): Double = terlambatHari() * hargaPerHari() * TARIF_DENDA

    fun simpan(onSelesai: () -> Unit) {
        viewModelScope.launch {
            status = StatusForm.Loading
            status = try {
                val nilaiDenda = denda()
                val request = PengembalianRequest(
                    transaksiId = transaksiId.toIntOrNull() ?: 0,
                    tanggalAktual = tanggalAktual,
                    catatan = catatan.ifBlank { null },
                    statusDenda = if (nilaiDenda <= 0.0) "lunas" else statusDenda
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
