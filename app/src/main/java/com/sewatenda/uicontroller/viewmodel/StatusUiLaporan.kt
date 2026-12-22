package com.sewatenda.uicontroller.viewmodel

import com.sewatenda.modeldata.LaporanItem

sealed interface StatusUiLaporan {
    object Loading : StatusUiLaporan
    data class Success(val items: List<LaporanItem> = emptyList()) : StatusUiLaporan
    data class Error(val message: String = "Gagal memuat data") : StatusUiLaporan
}

sealed interface StatusUiRingkasan {
    object Loading : StatusUiRingkasan
    data class Success(val data: com.sewatenda.modeldata.RingkasanDashboard) : StatusUiRingkasan
    data class Error(val message: String = "Gagal memuat data") : StatusUiRingkasan
}
