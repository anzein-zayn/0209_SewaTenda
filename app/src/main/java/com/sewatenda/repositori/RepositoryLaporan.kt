package com.sewatenda.repositori

import com.sewatenda.apiservice.ServiceApiLaporan
import com.sewatenda.modeldata.LaporanItem
import com.sewatenda.modeldata.RingkasanDashboard

interface RepositoryLaporan {
    suspend fun getRingkasan(): RingkasanDashboard
    suspend fun getLaporanTransaksi(from: String? = null, to: String? = null): List<LaporanItem>
    suspend fun getLaporanPengembalian(from: String? = null, to: String? = null): List<LaporanItem>
}

class JaringanRepositoryLaporan(
    private val service: ServiceApiLaporan
) : RepositoryLaporan {
    override suspend fun getRingkasan(): RingkasanDashboard {
        val respons = service.getRingkasan()
        if (!respons.success || respons.data == null) {
            throw Exception(respons.message ?: "Gagal memuat ringkasan")
        }
        return respons.data!!
    }

    override suspend fun getLaporanTransaksi(from: String?, to: String?): List<LaporanItem> {
        val respons = service.getLaporanTransaksi(from, to)
        if (!respons.success) throw Exception(respons.message ?: "Gagal memuat laporan")
        return respons.data.orEmpty()
    }

    override suspend fun getLaporanPengembalian(from: String?, to: String?): List<LaporanItem> {
        val respons = service.getLaporanPengembalian(from, to)
        if (!respons.success) throw Exception(respons.message ?: "Gagal memuat laporan")
        return respons.data.orEmpty()
    }
}
