package com.sewatenda.uicontroller.viewmodel

import com.sewatenda.modeldata.PelangganDto

sealed interface StatusUiPelanggan {
    object Loading : StatusUiPelanggan
    data class Success(val items: List<PelangganDto> = emptyList()) : StatusUiPelanggan
    data class Error(val message: String = "Gagal memuat data") : StatusUiPelanggan
}

sealed interface StatusUiDetailPelanggan {
    object Loading : StatusUiDetailPelanggan
    data class Success(val item: PelangganDto) : StatusUiDetailPelanggan
    data class Error(val message: String = "Gagal memuat data") : StatusUiDetailPelanggan
}
