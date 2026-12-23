package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.modeldata.KategoriDto
import com.sewatenda.modeldata.UnitAlatRequest
import com.sewatenda.repositori.RepositoryKategori
import com.sewatenda.repositori.RepositoryUnitAlat
import kotlinx.coroutines.launch

class UnitEntryViewModel(
    repository: RepositoryUnitAlat,
    repositoryKategori: RepositoryKategori
) : UnitFormVm(repository, repositoryKategori, 0)

open class UnitFormVm(
    private val repository: RepositoryUnitAlat,
    private val repositoryKategori: RepositoryKategori,
    val id: Int
) : ViewModel() {
    var kategoriId by mutableStateOf("")
    var nama by mutableStateOf("")
    var stok by mutableStateOf("0")
    var kondisi by mutableStateOf("baik")
    // Disimpan sebagai digit mentah, ditampilkan dengan pemisah ribuan.
    var harga by mutableStateOf("")
    var kategoriList by mutableStateOf<List<KategoriDto>>(emptyList())
    var memuat by mutableStateOf(false)
        private set
    var errorMuat by mutableStateOf<String?>(null)
        private set
    var status by mutableStateOf<StatusForm>(StatusForm.Idle)
        private set

    private var sudahDimuat = false

    fun bersihkanError() {
        if (status is StatusForm.Error) status = StatusForm.Idle
    }

    fun load() {
        if (sudahDimuat) return
        viewModelScope.launch {
            memuat = true
            errorMuat = null
            try {
                kategoriList = repositoryKategori.getKategori(null)
                if (id != 0) {
                    val item = repository.getUnitAlatById(id)
                    kategoriId = item.kategoriId.toString()
                    nama = item.nama
                    stok = item.stok.toString()
                    kondisi = item.kondisi
                    harga = item.hargaSewa.toLong().toString()
                }
                sudahDimuat = true
            } catch (e: Exception) {
                errorMuat = e.message ?: "Gagal memuat data"
            } finally {
                memuat = false
            }
        }
    }

    fun simpan(onSelesai: () -> Unit) {
        viewModelScope.launch {
            status = StatusForm.Loading
            status = try {
                val request = UnitAlatRequest(
                    kategoriId = kategoriId.toIntOrNull() ?: 0,
                    nama = nama.trim(),
                    stok = stok.toIntOrNull() ?: 0,
                    kondisi = kondisi,
                    hargaSewa = harga.toDoubleOrNull() ?: 0.0
                )
                if (id == 0) repository.createUnitAlat(request)
                else repository.updateUnitAlat(id, request)
                onSelesai()
                StatusForm.Idle
            } catch (e: Exception) {
                StatusForm.Error(e.message ?: "Gagal menyimpan unit alat")
            }
        }
    }
}
