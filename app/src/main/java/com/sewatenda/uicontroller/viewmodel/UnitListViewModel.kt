package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.modeldata.UnitAlatDto
import com.sewatenda.repositori.RepositoryUnitAlat
import kotlinx.coroutines.launch

class UnitListViewModel(private val repository: RepositoryUnitAlat) : ViewModel() {
    var daftar by mutableStateOf<StatusUiUnit>(StatusUiUnit.Loading)
        private set
    var query by mutableStateOf("")
    var kategoriId by mutableStateOf("")
    var filterStok by mutableStateOf("semua")

    private val semuaItem: List<UnitAlatDto>
        get() = (daftar as? StatusUiUnit.Success)?.items.orEmpty()

    val tampil: List<UnitAlatDto>
        get() {
            val kid = kategoriId.toIntOrNull()?.takeIf { it > 0 }
            val kata = query.trim().lowercase()
            return semuaItem.filter { unit ->
                (kid == null || unit.kategoriId == kid) &&
                    (kata.isBlank() ||
                        unit.nama.lowercase().contains(kata) ||
                        unit.kategori?.nama.orEmpty().lowercase().contains(kata)) &&
                    when (filterStok) {
                        "tersedia" -> unit.stok > 0
                        "habis" -> unit.stok <= 0
                        else -> true
                    }
            }
        }

    val totalUnit: Int get() = semuaItem.size

    fun load() {
        viewModelScope.launch {
            if (daftar !is StatusUiUnit.Success) daftar = StatusUiUnit.Loading
            daftar = try {
                StatusUiUnit.Success(repository.getUnitAlat(null, null, null))
            } catch (e: Exception) {
                StatusUiUnit.Error(e.message ?: "Gagal memuat unit alat")
            }
        }
    }
}
