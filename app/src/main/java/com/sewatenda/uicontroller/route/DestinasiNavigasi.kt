package com.sewatenda.uicontroller.route

import androidx.annotation.StringRes
import com.sewatenda.R

interface DestinasiNavigasi {
    val route: String
    @get:StringRes val titleRes: Int
}

object DestinasiSplash : DestinasiNavigasi {
    override val route = "splash"
    override val titleRes = R.string.app_name
}

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val titleRes = R.string.login_title
}

object DestinasiRegister : DestinasiNavigasi {
    override val route = "register"
    override val titleRes = R.string.register_title
}

// ---- 5 tab bottom navigation ----
object DestinasiDashboard : DestinasiNavigasi {
    override val route = "tab_dashboard"
    override val titleRes = R.string.menu_dashboard
}

object DestinasiAlat : DestinasiNavigasi {
    override val route = "tab_alat"
    override val titleRes = R.string.menu_alat
}

object DestinasiPelangganTab : DestinasiNavigasi {
    override val route = "tab_pelanggan"
    override val titleRes = R.string.menu_pelanggan
}

object DestinasiTransaksiTab : DestinasiNavigasi {
    override val route = "tab_transaksi"
    override val titleRes = R.string.menu_transaksi
}

object DestinasiProfil : DestinasiNavigasi {
    override val route = "tab_profil"
    override val titleRes = R.string.menu_profil
}

// ---- kategori ----
object DestinasiKategoriEntry : DestinasiNavigasi {
    override val route = "kategori_entry"
    override val titleRes = R.string.kategori_entry_title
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

// ---- unit alat (kategoriId 0 = semua) ----
object DestinasiUnitList {
    const val routeWithArgs = "unit_list/{kategoriId}"
    const val argKategori = "kategoriId"
    fun route(kategoriId: Int = 0) = "unit_list/$kategoriId"
}

object DestinasiUnitEntry : DestinasiNavigasi {
    override val route = "unit_entry"
    override val titleRes = R.string.unit_entry_title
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

// ---- pelanggan ----
object DestinasiPelangganEntry : DestinasiNavigasi {
    override val route = "pelanggan_entry"
    override val titleRes = R.string.pelanggan_entry_title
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

// ---- transaksi ----
object DestinasiTransaksiEntry : DestinasiNavigasi {
    override val route = "transaksi_entry"
    override val titleRes = R.string.transaksi_entry_title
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

object DestinasiStruk {
    const val routeWithArgs = "transaksi_struk/{id}"
    const val itemIdArg = "id"
    fun route(id: Int) = "transaksi_struk/$id"
}

// ---- pengembalian ----
object DestinasiPengembalianList : DestinasiNavigasi {
    override val route = "pengembalian_list"
    override val titleRes = R.string.pengembalian_title
}

object DestinasiPengembalianEntry : DestinasiNavigasi {
    override val route = "pengembalian_entry?transaksiId={transaksiId}"
    const val argTransaksiId = "transaksiId"
    fun route(transaksiId: Int = 0) = "pengembalian_entry?transaksiId=$transaksiId"
    override val titleRes = R.string.pengembalian_entry_title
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

// ---- laporan ----
object DestinasiLaporan : DestinasiNavigasi {
    override val route = "laporan"
    override val titleRes = R.string.laporan_title
}
