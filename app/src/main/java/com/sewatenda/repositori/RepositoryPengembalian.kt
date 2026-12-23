package com.sewatenda.repositori

import com.sewatenda.apiservice.ServiceApiPengembalian
import com.sewatenda.modeldata.PengembalianDto
import com.sewatenda.modeldata.PengembalianRequest
import com.sewatenda.modeldata.StatusDendaRequest

interface RepositoryPengembalian {
    suspend fun getPengembalian(
        q: String? = null, statusDenda: String? = null,
        from: String? = null, to: String? = null
    ): List<PengembalianDto>
    suspend fun getPengembalianById(id: Int): PengembalianDto
    suspend fun createPengembalian(request: PengembalianRequest): PengembalianDto
    suspend fun updatePengembalian(id: Int, request: PengembalianRequest): PengembalianDto
    suspend fun ubahDenda(id: Int, status: String): PengembalianDto
    suspend fun deletePengembalian(id: Int)
}

class JaringanRepositoryPengembalian(
    private val service: ServiceApiPengembalian
) : RepositoryPengembalian {
    override suspend fun getPengembalian(
        q: String?, statusDenda: String?, from: String?, to: String?
    ): List<PengembalianDto> {
        val respons = service.getPengembalian(q, statusDenda, from, to, 100)
        if (!respons.success) throw Exception(respons.message ?: "Gagal memuat pengembalian")
        return respons.data.orEmpty()
    }

    override suspend fun getPengembalianById(id: Int): PengembalianDto {
        val respons = service.getPengembalianById(id)
        if (!respons.success || respons.data == null) {
            throw Exception(respons.message ?: "Pengembalian tidak ditemukan")
        }
        return respons.data!!
    }

    override suspend fun createPengembalian(request: PengembalianRequest): PengembalianDto {
        val respons = service.createPengembalian(request)
        if (!respons.success || respons.data == null) {
            throw Exception(respons.message ?: "Gagal mencatat pengembalian")
        }
        return respons.data!!
    }

    override suspend fun updatePengembalian(id: Int, request: PengembalianRequest): PengembalianDto {
        val respons = service.updatePengembalian(id, request)
        if (!respons.success || respons.data == null) {
            throw Exception(respons.message ?: "Gagal mengubah pengembalian")
        }
        return respons.data!!
    }

    override suspend fun ubahDenda(id: Int, status: String): PengembalianDto {
        val respons = service.ubahDenda(id, StatusDendaRequest(status))
        if (!respons.success || respons.data == null) {
            throw Exception(respons.message ?: "Gagal mengubah status denda")
        }
        return respons.data!!
    }

    override suspend fun deletePengembalian(id: Int) {
        val respons = service.deletePengembalian(id)
        if (!respons.isSuccessful) {
            throw Exception(
                pesanErrorHttp(respons.code(), respons.errorBody()?.string(), "Gagal menghapus pengembalian")
            )
        }
    }
}
