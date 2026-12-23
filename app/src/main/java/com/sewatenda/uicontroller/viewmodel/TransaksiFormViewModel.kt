package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.modeldata.PelangganDto
import com.sewatenda.modeldata.TransaksiRequest
import com.sewatenda.modeldata.UnitAlatDto
import com.sewatenda.repositori.RepositoryPelanggan
import com.sewatenda.repositori.RepositoryTransaksi
import com.sewatenda.repositori.RepositoryUnitAlat
import com.sewatenda.util.durasiSewaHari
import com.sewatenda.util.hariIniIso
import kotlinx.coroutines.launch

data class SnapshotTransaksi(
    val pelangganId: String,
    val unitId: String,
    val jumlah: String,
    val tanggalSewa: String,
    val tanggalKembali: String
)

class TransaksiEntryViewModel(
    repository: RepositoryTransaksi,
    repositoryPelanggan: RepositoryPelanggan,
    repositoryUnit: RepositoryUnitAlat
) : TransaksiFormVm(repository, repositoryPelanggan, repositoryUnit, 0)

class TransaksiEditViewModel(
    savedStateHandle: SavedStateHandle,
    repository: RepositoryTransaksi,
    repositoryPelanggan: RepositoryPelanggan,
    repositoryUnit: RepositoryUnitAlat
) : TransaksiFormVm(
    repository,
    repositoryPelanggan,
    repositoryUnit,
    savedStateHandle.get<Int>("id") ?: 0
)

open class TransaksiFormVm(
    private val repository: RepositoryTransaksi,
    private val repositoryPelanggan: RepositoryPelanggan,
    private val repositoryUnit: RepositoryUnitAlat,
    val id: Int
) : ViewModel() {
    var pelangganId by mutableStateOf("")
    var unitId by mutableStateOf("")
    var jumlah by mutableStateOf("1")
    var tanggalSewa by mutableStateOf(hariIniIso())
    var tanggalKembali by mutableStateOf("")

    var pelangganList by mutableStateOf<List<PelangganDto>>(emptyList())
    var unitList by mutableStateOf<List<UnitAlatDto>>(emptyList())

    var memuat by mutableStateOf(false)
        private set
    var errorMuat by mutableStateOf<String?>(null)
        private set
    var status by mutableStateOf<StatusForm>(StatusForm.Idle)
        private set

    // Data asli transaksi (untuk menghitung stok tersedia saat edit).
    var unitAsliId by mutableStateOf(0)
        private set
    var jumlahAsli by mutableStateOf(0)
        private set
    var statusAsli by mutableStateOf("disewa")
        private set

    private var snapshotAwal = SnapshotTransaksi(
        pelangganId = "",
        unitId = "",
        jumlah = "1",
        tanggalSewa = hariIniIso(),
        tanggalKembali = ""
    )
    private var sudahDimuat = false

    fun bersihkanError() {
        if (status is StatusForm.Error) status = StatusForm.Idle
    }

    fun reset() {
        pelangganId = snapshotAwal.pelangganId
        unitId = snapshotAwal.unitId
        jumlah = snapshotAwal.jumlah
        tanggalSewa = snapshotAwal.tanggalSewa
        tanggalKembali = snapshotAwal.tanggalKembali
        if (status is StatusForm.Error) status = StatusForm.Idle
    }

    fun load() {
        if (sudahDimuat) return
        viewModelScope.launch {
            memuat = true
            errorMuat = null
            try {
                pelangganList = repositoryPelanggan.getPelanggan(null)
                unitList = repositoryUnit.getUnitAlat(null, null, null)
                if (id != 0) {
                    val item = repository.getTransaksiById(id)
                    pelangganId = item.pelangganId.toString()
                    unitId = item.unitId.toString()
                    jumlah = item.jumlah.toString()
                    tanggalSewa = item.tanggalSewa
                    tanggalKembali = item.tanggalRencanaKembali
                    unitAsliId = item.unitId
                    jumlahAsli = item.jumlah
                    statusAsli = item.status
                    snapshotAwal = SnapshotTransaksi(
                        pelangganId = pelangganId,
                        unitId = unitId,
                        jumlah = jumlah,
                        tanggalSewa = tanggalSewa,
                        tanggalKembali = tanggalKembali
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

    /** Stok unit yang benar-benar tersedia (ditambah jumlah lama saat edit unit yang sama). */
    fun stokTersedia(unitIdCari: Int): Int {
        val unit = unitList.firstOrNull { it.id == unitIdCari } ?: return 0
        val tambahan = if (
            id != 0 && unitIdCari == unitAsliId && statusAsli != "dikembalikan"
        ) jumlahAsli else 0
        return unit.stok + tambahan
    }

    fun hargaSatuan(): Double =
        unitList.firstOrNull { it.id == unitId.toIntOrNull() }?.hargaSewa ?: 0.0

    fun durasiPreview(): Int = durasiSewaHari(tanggalSewa, tanggalKembali)

    fun totalPreview(): Double =
        hargaSatuan() * (jumlah.toIntOrNull() ?: 0) * durasiPreview()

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
