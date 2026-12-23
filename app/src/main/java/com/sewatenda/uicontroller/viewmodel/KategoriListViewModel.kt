package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.modeldata.KategoriDto
import com.sewatenda.repositori.RepositoryKategori
import kotlinx.coroutines.launch

class KategoriListViewModel(private val repository: RepositoryKategori) : ViewModel() {
    var daftar by mutableStateOf<StatusUiKategori>(StatusUiKategori.Loading)
        private set
    var query by mutableStateOf("")

    private val semuaItem: List<KategoriDto>
        get() = (daftar as? StatusUiKategori.Success)?.items.orEmpty()

    val tampil: List<KategoriDto>
        get() {
            val kata = query.trim().lowercase()
            if (kata.isBlank()) return semuaItem
            return semuaItem.filter {
                it.nama.lowercase().contains(kata) ||
                    it.deskripsi.orEmpty().lowercase().contains(kata)
            }
        }

    val jumlahKategori: Int get() = semuaItem.size
    val totalUnit: Int get() = semuaItem.sumOf { it.jumlahUnit }

    fun load() {
        viewModelScope.launch {
            if (daftar !is StatusUiKategori.Success) daftar = StatusUiKategori.Loading
            daftar = try {
                StatusUiKategori.Success(repository.getKategori(null))
            } catch (e: Exception) {
                StatusUiKategori.Error(e.message ?: "Gagal memuat kategori")
            }
        }
    }
}
