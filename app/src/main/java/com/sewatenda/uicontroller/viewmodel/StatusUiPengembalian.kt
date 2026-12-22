package com.sewatenda.uicontroller.viewmodel

import com.sewatenda.modeldata.PengembalianDto

sealed interface StatusUiPengembalian {
    object Loading : StatusUiPengembalian
    data class Success(val items: List<PengembalianDto> = emptyList()) : StatusUiPengembalian
    data class Error(val message: String = "Gagal memuat data") : StatusUiPengembalian
}

sealed interface StatusUiDetailPengembalian {
    object Loading : StatusUiDetailPengembalian
    data class Success(val item: PengembalianDto) : StatusUiDetailPengembalian
    data class Error(val message: String = "Gagal memuat data") : StatusUiDetailPengembalian
}
