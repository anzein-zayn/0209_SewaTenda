package com.sewatenda.uicontroller.route

import androidx.annotation.StringRes

interface DestinasiNavigasi {
    val route: String
    @get:StringRes val titleRes: Int
}

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val titleRes = com.sewatenda.R.string.login_title
}

object DestinasiHome : DestinasiNavigasi {
    override val route = "home"
    override val titleRes = com.sewatenda.R.string.home_title
}

object DestinasiKategoriList : DestinasiNavigasi {
    override val route = "kategori_list"
    override val titleRes = com.sewatenda.R.string.kategori_title
}

object DestinasiKategoriEntry : DestinasiNavigasi {
    override val route = "kategori_entry"
    override val titleRes = com.sewatenda.R.string.kategori_entry_title
}

object DestinasiKategoriDetail {
    const val routeWithArgs = "kategori_detail/{id}"
    const val itemIdArg = "id"
    fun route(id: Int) = "kategori_detail/$id"
}

object DestinasiKategoriEdit {
    const val routeWithArgs = "kategori_edit/{id}"
    const val itemIdArg = "id"
    fun route(id: Int) = "kategori_edit/$id"
}

object DestinasiUnitList : DestinasiNavigasi {
    override val route = "unit_list"
    override val titleRes = com.sewatenda.R.string.unit_title
}

object DestinasiUnitEntry : DestinasiNavigasi {
    override val route = "unit_entry"
    override val titleRes = com.sewatenda.R.string.unit_entry_title
}

object DestinasiUnitDetail {
    const val routeWithArgs = "unit_detail/{id}"
    const val itemIdArg = "id"
    fun route(id: Int) = "unit_detail/$id"
}

object DestinasiUnitEdit {
    const val routeWithArgs = "unit_edit/{id}"
    const val itemIdArg = "id"
    fun route(id: Int) = "unit_edit/$id"
}

object DestinasiPelangganList : DestinasiNavigasi {
    override val route = "pelanggan_list"
    override val titleRes = com.sewatenda.R.string.pelanggan_title
}

object DestinasiPelangganEntry : DestinasiNavigasi {
    override val route = "pelanggan_entry"
    override val titleRes = com.sewatenda.R.string.pelanggan_entry_title
}

object DestinasiPelangganDetail {
    const val routeWithArgs = "pelanggan_detail/{id}"
    const val itemIdArg = "id"
    fun route(id: Int) = "pelanggan_detail/$id"
}

object DestinasiPelangganEdit {
    const val routeWithArgs = "pelanggan_edit/{id}"
    const val itemIdArg = "id"
    fun route(id: Int) = "pelanggan_edit/$id"
}

object DestinasiTransaksiList : DestinasiNavigasi {
    override val route = "transaksi_list"
    override val titleRes = com.sewatenda.R.string.transaksi_title
}

object DestinasiTransaksiEntry : DestinasiNavigasi {
    override val route = "transaksi_entry"
    override val titleRes = com.sewatenda.R.string.transaksi_entry_title
}

object DestinasiTransaksiDetail {
    const val routeWithArgs = "transaksi_detail/{id}"
    const val itemIdArg = "id"
    fun route(id: Int) = "transaksi_detail/$id"
}

object DestinasiTransaksiEdit {
    const val routeWithArgs = "transaksi_edit/{id}"
    const val itemIdArg = "id"
    fun route(id: Int) = "transaksi_edit/$id"
}

object DestinasiPengembalianList : DestinasiNavigasi {
    override val route = "pengembalian_list"
    override val titleRes = com.sewatenda.R.string.pengembalian_title
}

object DestinasiPengembalianEntry : DestinasiNavigasi {
    override val route = "pengembalian_entry"
    override val titleRes = com.sewatenda.R.string.pengembalian_entry_title
}

object DestinasiPengembalianDetail {
    const val routeWithArgs = "pengembalian_detail/{id}"
    const val itemIdArg = "id"
    fun route(id: Int) = "pengembalian_detail/$id"
}

object DestinasiPengembalianEdit {
    const val routeWithArgs = "pengembalian_edit/{id}"
    const val itemIdArg = "id"
    fun route(id: Int) = "pengembalian_edit/$id"
}

object DestinasiLaporan : DestinasiNavigasi {
    override val route = "laporan"
    override val titleRes = com.sewatenda.R.string.laporan_title
}
