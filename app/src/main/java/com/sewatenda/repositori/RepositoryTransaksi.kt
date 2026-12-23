package com.sewatenda.repositori

import com.sewatenda.apiservice.ServiceApiTransaksi
import com.sewatenda.modeldata.StatusTransaksiRequest
import com.sewatenda.modeldata.TransaksiDto
import com.sewatenda.modeldata.TransaksiRequest

interface RepositoryTransaksi {
    suspend fun getTransaksi(
        q: String? = null, status: String? = null,
        from: String? = null, to: String? = null
    ): List<TransaksiDto>
    suspend fun getTransaksiById(id: Int): TransaksiDto
    suspend fun createTransaksi(request: TransaksiRequest): TransaksiDto
    suspend fun updateTransaksi(id: Int, request: TransaksiRequest): TransaksiDto
    suspend fun ubahStatus(id: Int, status: String): TransaksiDto
    suspend fun unduhStruk(id: Int): ByteArray
    suspend fun deleteTransaksi(id: Int)
}

class JaringanRepositoryTransaksi(
    private val service: ServiceApiTransaksi
) : RepositoryTransaksi {
    override suspend fun getTransaksi(
        q: String?, status: String?, from: String?, to: String?
    ): List<TransaksiDto> {
        val respons = service.getTransaksi(q, status, from, to, 100)
        if (!respons.success) throw Exception(respons.message ?: "Gagal memuat transaksi")
        return respons.data.orEmpty()
    }

    override suspend fun getTransaksiById(id: Int): TransaksiDto {
        val respons = service.getTransaksiById(id)
        if (!respons.success || respons.data == null) {
            throw Exception(respons.message ?: "Transaksi tidak ditemukan")
        }
        return respons.data!!
    }

    override suspend fun createTransaksi(request: TransaksiRequest): TransaksiDto {
        val respons = service.createTransaksi(request)
        if (!respons.success || respons.data == null) {
            throw Exception(respons.message ?: "Gagal membuat transaksi")
        }
        return respons.data!!
    }

    override suspend fun updateTransaksi(id: Int, request: TransaksiRequest): TransaksiDto {
        val respons = service.updateTransaksi(id, request)
        if (!respons.success || respons.data == null) {
            throw Exception(respons.message ?: "Gagal mengubah transaksi")
        }
        return respons.data!!
    }

    override suspend fun ubahStatus(id: Int, status: String): TransaksiDto {
        val respons = service.ubahStatus(id, StatusTransaksiRequest(status))
        if (!respons.success || respons.data == null) {
            throw Exception(respons.message ?: "Gagal mengubah status")
        }
        return respons.data!!
    }

    override suspend fun unduhStruk(id: Int): ByteArray {
        val body = service.unduhStruk(id)
        return body.use { it.bytes() }
    }

    override suspend fun deleteTransaksi(id: Int) {
        val respons = service.deleteTransaksi(id)
        if (!respons.isSuccessful) {
            throw Exception(
                pesanErrorHttp(respons.code(), respons.errorBody()?.string(), "Gagal membatalkan transaksi")
            )
        }
    }
}
