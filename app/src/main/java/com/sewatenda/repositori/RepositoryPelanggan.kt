package com.sewatenda.repositori

import com.sewatenda.apiservice.ServiceApiPelanggan
import com.sewatenda.modeldata.PelangganDto
import com.sewatenda.modeldata.PelangganRequest

interface RepositoryPelanggan {
    suspend fun getPelanggan(q: String? = null): List<PelangganDto>
    suspend fun getPelangganById(id: Int): PelangganDto
    suspend fun createPelanggan(request: PelangganRequest): PelangganDto
    suspend fun updatePelanggan(id: Int, request: PelangganRequest): PelangganDto
    suspend fun deletePelanggan(id: Int)
}

class JaringanRepositoryPelanggan(
    private val service: ServiceApiPelanggan
) : RepositoryPelanggan {
    override suspend fun getPelanggan(q: String?): List<PelangganDto> {
        val respons = service.getPelanggan(q, 100)
        if (!respons.success) throw Exception(respons.message ?: "Gagal memuat pelanggan")
        return respons.data.orEmpty()
    }

    override suspend fun getPelangganById(id: Int): PelangganDto {
        val respons = service.getPelangganById(id)
        if (!respons.success || respons.data == null) {
            throw Exception(respons.message ?: "Pelanggan tidak ditemukan")
        }
        return respons.data!!
    }

    override suspend fun createPelanggan(request: PelangganRequest): PelangganDto {
        val respons = service.createPelanggan(request)
        if (!respons.success || respons.data == null) {
            throw Exception(respons.message ?: "Gagal menambah pelanggan")
        }
        return respons.data!!
    }

    override suspend fun updatePelanggan(id: Int, request: PelangganRequest): PelangganDto {
        val respons = service.updatePelanggan(id, request)
        if (!respons.success || respons.data == null) {
            throw Exception(respons.message ?: "Gagal mengubah pelanggan")
        }
        return respons.data!!
    }

    override suspend fun deletePelanggan(id: Int) {
        val respons = service.deletePelanggan(id)
        if (!respons.isSuccessful) {
            throw Exception(
                pesanErrorHttp(respons.code(), respons.errorBody()?.string(), "Gagal menghapus pelanggan")
            )
        }
    }
}
