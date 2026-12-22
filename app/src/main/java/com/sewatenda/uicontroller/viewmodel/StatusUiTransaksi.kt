package com.sewatenda.uicontroller.viewmodel

import com.sewatenda.modeldata.TransaksiDto

sealed interface StatusUiTransaksi {
    object Loading : StatusUiTransaksi
    data class Success(val items: List<TransaksiDto> = emptyList()) : StatusUiTransaksi
    data class Error(val message: String = "Gagal memuat data") : StatusUiTransaksi
}

sealed interface StatusUiDetailTransaksi {
    object Loading : StatusUiDetailTransaksi
    data class Success(val item: TransaksiDto) : StatusUiDetailTransaksi
    data class Error(val message: String = "Gagal memuat data") : StatusUiDetailTransaksi
}
