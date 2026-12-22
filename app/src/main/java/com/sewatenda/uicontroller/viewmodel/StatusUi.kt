package com.sewatenda.uicontroller.viewmodel

import com.sewatenda.modeldata.KategoriDto

sealed interface StatusUiKategori {
    object Loading : StatusUiKategori
    data class Success(val items: List<KategoriDto> = emptyList()) : StatusUiKategori
    data class Error(val message: String = "Gagal memuat data") : StatusUiKategori
}

sealed interface StatusUiDetail {
    object Loading : StatusUiDetail
    data class Success(val item: KategoriDto) : StatusUiDetail
    data class Error(val message: String = "Gagal memuat data") : StatusUiDetail
}

sealed interface StatusForm {
    object Idle : StatusForm
    object Loading : StatusForm
    data class Error(val message: String) : StatusForm
}

sealed interface StatusLogin {
    object Idle : StatusLogin
    object Loading : StatusLogin
    data class Error(val message: String) : StatusLogin
}
