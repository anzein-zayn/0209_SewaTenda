package com.sewatenda.uicontroller.route

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sewatenda.repositori.SewaTendaApp as AplikasiSewaTenda
import com.sewatenda.ui.theme.Garis
import com.sewatenda.ui.theme.HijauMuda
import com.sewatenda.ui.theme.HijauUtama
import com.sewatenda.ui.theme.Lembek
import com.sewatenda.ui.theme.Putih
import com.sewatenda.uicontroller.view.HalamanDashboard
import com.sewatenda.uicontroller.view.HalamanKategoriDetail
import com.sewatenda.uicontroller.view.HalamanKategoriEdit
import com.sewatenda.uicontroller.view.HalamanKategoriEntry
import com.sewatenda.uicontroller.view.HalamanKategoriList
import com.sewatenda.uicontroller.view.HalamanLaporan
import com.sewatenda.uicontroller.view.HalamanLogin
import com.sewatenda.uicontroller.view.HalamanPelangganDetail
import com.sewatenda.uicontroller.view.HalamanPelangganEdit
import com.sewatenda.uicontroller.view.HalamanPelangganEntry
import com.sewatenda.uicontroller.view.HalamanPelangganList
import com.sewatenda.uicontroller.view.HalamanPengembalianDetail
import com.sewatenda.uicontroller.view.HalamanPengembalianEdit
import com.sewatenda.uicontroller.view.HalamanPengembalianEntry
import com.sewatenda.uicontroller.view.HalamanPengembalianList
import com.sewatenda.uicontroller.view.HalamanProfil
import com.sewatenda.uicontroller.view.HalamanRegister
import com.sewatenda.uicontroller.view.HalamanSplash
import com.sewatenda.uicontroller.view.HalamanStruk
import com.sewatenda.uicontroller.view.HalamanTransaksiDetail
import com.sewatenda.uicontroller.view.HalamanTransaksiEdit
import com.sewatenda.uicontroller.view.HalamanTransaksiEntry
import com.sewatenda.uicontroller.view.HalamanTransaksiList
import com.sewatenda.uicontroller.view.HalamanUnitDetail
import com.sewatenda.uicontroller.view.HalamanUnitEdit
import com.sewatenda.uicontroller.view.HalamanUnitEntry
import com.sewatenda.uicontroller.view.HalamanUnitList

private val tabUtama = listOf(
    DestinasiDashboard, DestinasiAlat, DestinasiPelangganTab,
    DestinasiTransaksiTab, DestinasiProfil
)

private fun emojiTab(route: String): String = when (route) {
    DestinasiDashboard.route -> "🏠"
    DestinasiAlat.route -> "📦"
    DestinasiPelangganTab.route -> "👥"
    DestinasiTransaksiTab.route -> "📋"
    else -> "👤"
}

/** Bilah navigasi bawah buatan sendiri agar mirip prototipe (putih, tile aktif hijau muda). */
@Composable
private fun BilahBawah(
    ruteAktif: String?,
    onPilih: (DestinasiNavigasi) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().background(Putih).navigationBarsPadding()) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Garis))
        Row(
            modifier = Modifier.fillMaxWidth().height(72.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabUtama.forEach { tab ->
                val aktif = tab.route == ruteAktif
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onPilih(tab) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .width(54.dp)
                            .height(40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (aktif) HijauMuda else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = emojiTab(tab.route),
                            fontSize = 16.sp,
                            color = if (aktif) HijauUtama else Lembek
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stringResource(tab.titleRes),
                        color = if (aktif) HijauUtama else Lembek,
                        fontSize = 9.sp,
                        fontWeight = if (aktif) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun SewaTendaApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sudahLogin = remember {
        (context.applicationContext as AplikasiSewaTenda).container.sesiManager.sudahLogin
    }
    val backStack by navController.currentBackStackEntryAsState()
    val ruteSekarang = backStack?.destination?.route

    val tampilkanBottomBar = ruteSekarang != null && (
        tabUtama.any { it.route == ruteSekarang } ||
            ruteSekarang == DestinasiUnitList.routeWithArgs ||
            ruteSekarang == DestinasiPengembalianList.route
        )
    val tabAktif = when (ruteSekarang) {
        DestinasiDashboard.route -> DestinasiDashboard.route
        DestinasiAlat.route,
        DestinasiUnitList.routeWithArgs -> DestinasiAlat.route
        DestinasiPelangganTab.route -> DestinasiPelangganTab.route
        DestinasiTransaksiTab.route,
        DestinasiPengembalianList.route -> DestinasiTransaksiTab.route
        DestinasiProfil.route -> DestinasiProfil.route
        else -> null
    }

    fun keDashboardTab() {
        if (!navController.popBackStack(DestinasiDashboard.route, inclusive = false)) {
            navController.navigate(DestinasiDashboard.route) { launchSingleTop = true }
        }
    }

    fun keTab(tab: DestinasiNavigasi) {
        if (tab.route == DestinasiDashboard.route) {
            keDashboardTab()
        } else {
            navController.navigate(tab.route) {
                popUpTo(DestinasiDashboard.route) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val keDashboard: () -> Unit = { keDashboardTab() }
    val kembaliBiasa: () -> Unit = { navController.popBackStack() }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (tampilkanBottomBar) {
                BilahBawah(ruteAktif = tabAktif, onPilih = { tab -> keTab(tab) })
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = DestinasiSplash.route,
            modifier = Modifier.padding(padding).fillMaxSize()
        ) {
            composable(DestinasiSplash.route) {
                HalamanSplash(
                    onSelesai = {
                        val tujuan = if (sudahLogin) DestinasiDashboard.route else DestinasiLogin.route
                        navController.navigate(tujuan) {
                            popUpTo(DestinasiSplash.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(DestinasiLogin.route) {
                HalamanLogin(
                    onLoginBerhasil = {
                        navController.navigate(DestinasiDashboard.route) {
                            popUpTo(DestinasiLogin.route) { inclusive = true }
                        }
                    },
                    keRegister = { navController.navigate(DestinasiRegister.route) }
                )
            }

            composable(DestinasiRegister.route) {
                HalamanRegister(
                    keLogin = { navController.popBackStack() },
                    onDaftarBerhasil = {
                        navController.navigate(DestinasiLogin.route) {
                            popUpTo(DestinasiRegister.route) { inclusive = true }
                        }
                    }
                )
            }

            // ---------- 5 tab utama ----------
            composable(DestinasiDashboard.route) {
                HalamanDashboard(
                    keSewaBaru = { navController.navigate(DestinasiTransaksiEntry.route) },
                    keTambahAlat = { navController.navigate(DestinasiUnitEntry.route) },
                    kePelanggan = { keTab(DestinasiPelangganTab) },
                    keKembali = { navController.navigate(DestinasiPengembalianList.route) },
                    keTransaksi = { keTab(DestinasiTransaksiTab) },
                    keDetailTransaksi = { id ->
                        navController.navigate(DestinasiTransaksiDetail.route(id))
                    }
                )
            }
            composable(DestinasiAlat.route) {
                HalamanKategoriList(
                    keEntry = { navController.navigate(DestinasiKategoriEntry.route) },
                    keDetail = { id -> navController.navigate(DestinasiUnitList.route(id)) },
                    kembali = keDashboard
                )
            }
            composable(DestinasiPelangganTab.route) {
                HalamanPelangganList(
                    keEntry = { navController.navigate(DestinasiPelangganEntry.route) },
                    keDetail = { id -> navController.navigate(DestinasiPelangganDetail.route(id)) },
                    kembali = keDashboard
                )
            }
            composable(DestinasiTransaksiTab.route) {
                HalamanTransaksiList(
                    keEntry = { navController.navigate(DestinasiTransaksiEntry.route) },
                    keDetail = { id -> navController.navigate(DestinasiTransaksiDetail.route(id)) },
                    kembali = keDashboard
                )
            }
            composable(DestinasiProfil.route) {
                HalamanProfil(
                    keLaporan = { navController.navigate(DestinasiLaporan.route) },
                    keLogin = {
                        navController.navigate(DestinasiLogin.route) {
                            popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                        }
                    }
                )
            }

            // ---------- kategori ----------
            composable(DestinasiKategoriEntry.route) {
                HalamanKategoriEntry(kembali = kembaliBiasa)
            }
            composable(
                route = DestinasiKategoriDetail.routeWithArgs,
                arguments = listOf(navArgument(DestinasiKategoriDetail.itemIdArg) { type = NavType.IntType })
            ) {
                HalamanKategoriDetail(
                    keEdit = { id -> navController.navigate(DestinasiKategoriEdit.route(id)) },
                    kembali = kembaliBiasa
                )
            }
            composable(
                route = DestinasiKategoriEdit.routeWithArgs,
                arguments = listOf(navArgument(DestinasiKategoriEdit.itemIdArg) { type = NavType.IntType })
            ) {
                HalamanKategoriEdit(kembali = kembaliBiasa)
            }

            // ---------- unit alat ----------
            composable(
                route = DestinasiUnitList.routeWithArgs,
                arguments = listOf(navArgument(DestinasiUnitList.argKategori) {
                    type = NavType.IntType; defaultValue = 0
                })
            ) { entry ->
                HalamanUnitList(
                    kategoriAwal = entry.arguments?.getInt(DestinasiUnitList.argKategori) ?: 0,
                    keEntry = { navController.navigate(DestinasiUnitEntry.route) },
                    keDetail = { id -> navController.navigate(DestinasiUnitDetail.route(id)) },
                    kembali = {
                        if (!navController.popBackStack()) keDashboardTab()
                    }
                )
            }
            composable(DestinasiUnitEntry.route) {
                HalamanUnitEntry(kembali = kembaliBiasa)
            }
            composable(
                route = DestinasiUnitDetail.routeWithArgs,
                arguments = listOf(navArgument(DestinasiUnitDetail.itemIdArg) { type = NavType.IntType })
            ) {
                HalamanUnitDetail(
                    keEdit = { id -> navController.navigate(DestinasiUnitEdit.route(id)) },
                    kembali = kembaliBiasa
                )
            }
            composable(
                route = DestinasiUnitEdit.routeWithArgs,
                arguments = listOf(navArgument(DestinasiUnitEdit.itemIdArg) { type = NavType.IntType })
            ) {
                HalamanUnitEdit(kembali = kembaliBiasa)
            }

            // ---------- pelanggan ----------
            composable(DestinasiPelangganEntry.route) {
                HalamanPelangganEntry(kembali = kembaliBiasa)
            }
            composable(
                route = DestinasiPelangganDetail.routeWithArgs,
                arguments = listOf(navArgument(DestinasiPelangganDetail.itemIdArg) { type = NavType.IntType })
            ) {
                HalamanPelangganDetail(
                    keEdit = { id -> navController.navigate(DestinasiPelangganEdit.route(id)) },
                    kembali = kembaliBiasa
                )
            }
            composable(
                route = DestinasiPelangganEdit.routeWithArgs,
                arguments = listOf(navArgument(DestinasiPelangganEdit.itemIdArg) { type = NavType.IntType })
            ) {
                HalamanPelangganEdit(kembali = kembaliBiasa)
            }

            // ---------- transaksi ----------
            composable(DestinasiTransaksiEntry.route) {
                HalamanTransaksiEntry(kembali = kembaliBiasa)
            }
            composable(
                route = DestinasiTransaksiDetail.routeWithArgs,
                arguments = listOf(navArgument(DestinasiTransaksiDetail.itemIdArg) { type = NavType.IntType })
            ) {
                HalamanTransaksiDetail(
                    keEdit = { id -> navController.navigate(DestinasiTransaksiEdit.route(id)) },
                    keKembalikan = { id -> navController.navigate(DestinasiPengembalianEntry.route(id)) },
                    kembali = kembaliBiasa
                )
            }
            composable(
                route = DestinasiTransaksiEdit.routeWithArgs,
                arguments = listOf(navArgument(DestinasiTransaksiEdit.itemIdArg) { type = NavType.IntType })
            ) {
                HalamanTransaksiEdit(kembali = kembaliBiasa)
            }
            composable(
                route = DestinasiStruk.routeWithArgs,
                arguments = listOf(navArgument(DestinasiStruk.itemIdArg) { type = NavType.IntType })
            ) {
                HalamanStruk(kembali = kembaliBiasa)
            }

            // ---------- pengembalian ----------
            composable(DestinasiPengembalianList.route) {
                HalamanPengembalianList(
                    keEntry = { navController.navigate(DestinasiPengembalianEntry.route()) },
                    keDetail = { id -> navController.navigate(DestinasiPengembalianDetail.route(id)) },
                    kembali = keDashboard
                )
            }
            composable(
                route = DestinasiPengembalianEntry.route,
                arguments = listOf(navArgument(DestinasiPengembalianEntry.argTransaksiId) {
                    type = NavType.IntType; defaultValue = 0
                })
            ) {
                HalamanPengembalianEntry(kembali = kembaliBiasa)
            }
            composable(
                route = DestinasiPengembalianDetail.routeWithArgs,
                arguments = listOf(navArgument(DestinasiPengembalianDetail.itemIdArg) { type = NavType.IntType })
            ) {
                HalamanPengembalianDetail(
                    keEdit = { id -> navController.navigate(DestinasiPengembalianEdit.route(id)) },
                    kembali = kembaliBiasa
                )
            }
            composable(
                route = DestinasiPengembalianEdit.routeWithArgs,
                arguments = listOf(navArgument(DestinasiPengembalianEdit.itemIdArg) { type = NavType.IntType })
            ) {
                HalamanPengembalianEdit(kembali = kembaliBiasa)
            }

            // ---------- laporan ----------
            composable(DestinasiLaporan.route) { HalamanLaporan(kembali = kembaliBiasa) }
        }
    }
}
