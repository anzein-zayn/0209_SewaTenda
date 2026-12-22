package com.sewatenda.uicontroller.viewmodel

import com.sewatenda.modeldata.UnitAlatDto

sealed interface StatusUiUnit {
    object Loading : StatusUiUnit
    data class Success(val items: List<UnitAlatDto> = emptyList()) : StatusUiUnit
    data class Error(val message: String = "Gagal memuat data") : StatusUiUnit
}

sealed interface StatusUiDetailUnit {
    object Loading : StatusUiDetailUnit
    data class Success(val item: UnitAlatDto) : StatusUiDetailUnit
    data class Error(val message: String = "Gagal memuat data") : StatusUiDetailUnit
}
