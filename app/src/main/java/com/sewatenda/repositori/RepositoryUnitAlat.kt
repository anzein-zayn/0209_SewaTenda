package com.sewatenda.repositori

import com.sewatenda.apiservice.ServiceApiUnitAlat
import com.sewatenda.modeldata.StokRequest
import com.sewatenda.modeldata.UnitAlatDto
import com.sewatenda.modeldata.UnitAlatRequest

interface RepositoryUnitAlat {
    suspend fun getUnitAlat(
        q: String? = null,
        kategoriId: Int? = null,
        kondisi: String? = null
    ): List<UnitAlatDto>
    suspend fun getUnitAlatById(id: Int): UnitAlatDto
    suspend fun createUnitAlat(request: UnitAlatRequest): UnitAlatDto
    suspend fun updateUnitAlat(id: Int, request: UnitAlatRequest): UnitAlatDto
    suspend fun ubahStok(id: Int, delta: Int): UnitAlatDto
    suspend fun deleteUnitAlat(id: Int)
}

class JaringanRepositoryUnitAlat(
    private val service: ServiceApiUnitAlat
) : RepositoryUnitAlat {
    override suspend fun getUnitAlat(
        q: String?, kategoriId: Int?, kondisi: String?
    ): List<UnitAlatDto> {
        val respons = service.getUnitAlat(q, kategoriId, kondisi, 100)
        if (!respons.success) throw Exception(respons.message ?: "Gagal memuat unit alat")
        return respons.data.orEmpty()
    }

    override suspend fun getUnitAlatById(id: Int): UnitAlatDto {
        val respons = service.getUnitAlatById(id)
        if (!respons.success || respons.data == null) {
            throw Exception(respons.message ?: "Unit alat tidak ditemukan")
        }
        return respons.data!!
    }

    override suspend fun createUnitAlat(request: UnitAlatRequest): UnitAlatDto {
        val respons = service.createUnitAlat(request)
        if (!respons.success || respons.data == null) {
            throw Exception(respons.message ?: "Gagal menambah unit alat")
        }
        return respons.data!!
    }

    override suspend fun updateUnitAlat(id: Int, request: UnitAlatRequest): UnitAlatDto {
        val respons = service.updateUnitAlat(id, request)
        if (!respons.success || respons.data == null) {
            throw Exception(respons.message ?: "Gagal mengubah unit alat")
        }
        return respons.data!!
    }

    override suspend fun ubahStok(id: Int, delta: Int): UnitAlatDto {
        val respons = service.ubahStok(id, StokRequest(delta))
        if (!respons.success || respons.data == null) {
            throw Exception(respons.message ?: "Gagal mengubah stok")
        }
        return respons.data!!
    }

    override suspend fun deleteUnitAlat(id: Int) {
        val respons = service.deleteUnitAlat(id)
        if (!respons.isSuccessful) {
            throw Exception(
                pesanErrorHttp(respons.code(), respons.errorBody()?.string(), "Gagal menghapus unit alat")
            )
        }
    }
}
