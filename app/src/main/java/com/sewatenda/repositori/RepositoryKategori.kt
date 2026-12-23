package com.sewatenda.repositori

import com.sewatenda.apiservice.ServiceApiKategori
import com.sewatenda.modeldata.KategoriDto
import com.sewatenda.modeldata.KategoriRequest

interface RepositoryKategori {
    suspend fun getKategori(q: String? = null): List<KategoriDto>
    suspend fun getKategoriById(id: Int): KategoriDto
    suspend fun createKategori(request: KategoriRequest): KategoriDto
    suspend fun updateKategori(id: Int, request: KategoriRequest): KategoriDto
    suspend fun deleteKategori(id: Int)
}

class JaringanRepositoryKategori(
    private val service: ServiceApiKategori
) : RepositoryKategori {
    override suspend fun getKategori(q: String?): List<KategoriDto> {
        val respons = service.getKategori(q, 100)
        if (!respons.success) throw Exception(respons.message ?: "Gagal memuat kategori")
        return respons.data.orEmpty()
    }

    override suspend fun getKategoriById(id: Int): KategoriDto {
        val respons = service.getKategoriById(id)
        if (!respons.success || respons.data == null) {
            throw Exception(respons.message ?: "Kategori tidak ditemukan")
        }
        return respons.data!!
    }

    override suspend fun createKategori(request: KategoriRequest): KategoriDto {
        val respons = service.createKategori(request)
        if (!respons.success || respons.data == null) {
            throw Exception(respons.message ?: "Gagal menambah kategori")
        }
        return respons.data!!
    }

    override suspend fun updateKategori(id: Int, request: KategoriRequest): KategoriDto {
        val respons = service.updateKategori(id, request)
        if (!respons.success || respons.data == null) {
            throw Exception(respons.message ?: "Gagal mengubah kategori")
        }
        return respons.data!!
    }

    override suspend fun deleteKategori(id: Int) {
        val respons = service.deleteKategori(id)
        if (!respons.isSuccessful) {
            throw Exception(
                pesanErrorHttp(respons.code(), respons.errorBody()?.string(), "Gagal menghapus kategori")
            )
        }
    }
}
