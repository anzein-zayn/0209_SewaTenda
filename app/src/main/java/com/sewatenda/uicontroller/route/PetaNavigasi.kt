package com.sewatenda.uicontroller.route

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sewatenda.uicontroller.view.HalamanHome
import com.sewatenda.uicontroller.view.HalamanKategoriDetail
import com.sewatenda.uicontroller.view.HalamanKategoriEdit
import com.sewatenda.uicontroller.view.HalamanKategoriEntry
import com.sewatenda.uicontroller.view.HalamanKategoriList
import com.sewatenda.uicontroller.view.HalamanLogin
import com.sewatenda.uicontroller.view.HalamanUnitDetail
import com.sewatenda.uicontroller.view.HalamanUnitEdit
import com.sewatenda.uicontroller.view.HalamanUnitEntry
import com.sewatenda.uicontroller.view.HalamanUnitList
import com.sewatenda.uicontroller.view.HalamanPelangganDetail
import com.sewatenda.uicontroller.view.HalamanPelangganEdit
import com.sewatenda.uicontroller.view.HalamanPelangganEntry
import com.sewatenda.uicontroller.view.HalamanPelangganList
import com.sewatenda.uicontroller.view.HalamanTransaksiDetail
import com.sewatenda.uicontroller.view.HalamanTransaksiEdit
import com.sewatenda.uicontroller.view.HalamanTransaksiEntry
import com.sewatenda.uicontroller.view.HalamanTransaksiList
import com.sewatenda.uicontroller.view.HalamanPengembalianDetail
import com.sewatenda.uicontroller.view.HalamanPengembalianEdit
import com.sewatenda.uicontroller.view.HalamanPengembalianEntry
import com.sewatenda.uicontroller.view.HalamanPengembalianList
import com.sewatenda.uicontroller.view.HalamanLaporan

@Composable
fun SewaTendaApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = DestinasiLogin.route,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            HalamanLogin(
                onLoginBerhasil = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                }
            )
        }
        composable(DestinasiHome.route) {
            HalamanHome(
                keKategori = { navController.navigate(DestinasiKategoriList.route) },
                keUnit = { navController.navigate(DestinasiUnitList.route) },
                kePelanggan = { navController.navigate(DestinasiPelangganList.route) },
                keTransaksi = { navController.navigate(DestinasiTransaksiList.route) },
                kePengembalian = { navController.navigate(DestinasiPengembalianList.route) },
                keLaporan = { navController.navigate(DestinasiLaporan.route) },
                keLogin = {
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(DestinasiHome.route) { inclusive = true }
                    }
                }
            )
        }
        composable(DestinasiKategoriList.route) {
            HalamanKategoriList(
                keEntry = { navController.navigate(DestinasiKategoriEntry.route) },
                keDetail = { id -> navController.navigate(DestinasiKategoriDetail.route(id)) },
                keHome = { navController.popBackStack() }
            )
        }
        composable(DestinasiKategoriEntry.route) {
            HalamanKategoriEntry(
                kembali = { navController.popBackStack() }
            )
        }
        composable(
            route = DestinasiKategoriDetail.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiKategoriDetail.itemIdArg) { type = NavType.IntType }
            )
        ) {
            HalamanKategoriDetail(
                keEdit = { id -> navController.navigate(DestinasiKategoriEdit.route(id)) },
                kembali = { navController.popBackStack() }
            )
        }
        composable(
            route = DestinasiKategoriEdit.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiKategoriEdit.itemIdArg) { type = NavType.IntType }
            )
        ) {
            HalamanKategoriEdit(kembali = { navController.popBackStack() })
        }
        composable(DestinasiUnitList.route) {
            HalamanUnitList(
                keEntry = { navController.navigate(DestinasiUnitEntry.route) },
                keDetail = { id -> navController.navigate(DestinasiUnitDetail.route(id)) }
            )
        }
        composable(DestinasiUnitEntry.route) {
            HalamanUnitEntry(kembali = { navController.popBackStack() })
        }
        composable(
            route = DestinasiUnitDetail.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiUnitDetail.itemIdArg) { type = NavType.IntType }
            )
        ) {
            HalamanUnitDetail(
                keEdit = { id -> navController.navigate(DestinasiUnitEdit.route(id)) },
                kembali = { navController.popBackStack() }
            )
        }
        composable(
            route = DestinasiUnitEdit.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiUnitEdit.itemIdArg) { type = NavType.IntType }
            )
        ) {
            HalamanUnitEdit(kembali = { navController.popBackStack() })
        }
        composable(DestinasiPelangganList.route) {
            HalamanPelangganList(
                keEntry = { navController.navigate(DestinasiPelangganEntry.route) },
                keDetail = { id -> navController.navigate(DestinasiPelangganDetail.route(id)) }
            )
        }
        composable(DestinasiPelangganEntry.route) {
            HalamanPelangganEntry(kembali = { navController.popBackStack() })
        }
        composable(
            route = DestinasiPelangganDetail.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiPelangganDetail.itemIdArg) { type = NavType.IntType }
            )
        ) {
            HalamanPelangganDetail(
                keEdit = { id -> navController.navigate(DestinasiPelangganEdit.route(id)) },
                kembali = { navController.popBackStack() }
            )
        }
        composable(
            route = DestinasiPelangganEdit.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiPelangganEdit.itemIdArg) { type = NavType.IntType }
            )
        ) {
            HalamanPelangganEdit(kembali = { navController.popBackStack() })
        }
        composable(DestinasiTransaksiList.route) {
            HalamanTransaksiList(
                keEntry = { navController.navigate(DestinasiTransaksiEntry.route) },
                keDetail = { id -> navController.navigate(DestinasiTransaksiDetail.route(id)) }
            )
        }
        composable(DestinasiTransaksiEntry.route) {
            HalamanTransaksiEntry(kembali = { navController.popBackStack() })
        }
        composable(
            route = DestinasiTransaksiDetail.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiTransaksiDetail.itemIdArg) { type = NavType.IntType }
            )
        ) {
            HalamanTransaksiDetail(
                keEdit = { id -> navController.navigate(DestinasiTransaksiEdit.route(id)) },
                kembali = { navController.popBackStack() }
            )
        }
        composable(
            route = DestinasiTransaksiEdit.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiTransaksiEdit.itemIdArg) { type = NavType.IntType }
            )
        ) {
            HalamanTransaksiEdit(kembali = { navController.popBackStack() })
        }
        composable(DestinasiPengembalianList.route) {
            HalamanPengembalianList(
                keEntry = { navController.navigate(DestinasiPengembalianEntry.route) },
                keDetail = { id -> navController.navigate(DestinasiPengembalianDetail.route(id)) }
            )
        }
        composable(DestinasiPengembalianEntry.route) {
            HalamanPengembalianEntry(kembali = { navController.popBackStack() })
        }
        composable(
            route = DestinasiPengembalianDetail.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiPengembalianDetail.itemIdArg) { type = NavType.IntType }
            )
        ) {
            HalamanPengembalianDetail(
                keEdit = { id -> navController.navigate(DestinasiPengembalianEdit.route(id)) },
                kembali = { navController.popBackStack() }
            )
        }
        composable(
            route = DestinasiPengembalianEdit.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiPengembalianEdit.itemIdArg) { type = NavType.IntType }
            )
        ) {
            HalamanPengembalianEdit(kembali = { navController.popBackStack() })
        }
        composable(DestinasiLaporan.route) {
            HalamanLaporan()
        }
    }
}
