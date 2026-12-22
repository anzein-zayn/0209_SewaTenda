package com.sewatenda.uicontroller.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sewatenda.R
import com.sewatenda.uicontroller.viewmodel.HomeViewModel
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusUiRingkasan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanHome(
    keKategori: () -> Unit,
    keUnit: () -> Unit,
    kePelanggan: () -> Unit,
    keTransaksi: () -> Unit,
    kePengembalian: () -> Unit,
    keLaporan: () -> Unit,
    keLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) { viewModel.loadRingkasan() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.home_title)) }) }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Selamat datang, ${viewModel.namaPengguna}",
                style = MaterialTheme.typography.titleMedium
            )
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.ringkasan_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    when (val s = viewModel.ringkasan) {
                        is StatusUiRingkasan.Loading -> Text("Memuat ringkasan…")
                        is StatusUiRingkasan.Error -> Text(s.message)
                        is StatusUiRingkasan.Success -> {
                            val d = s.data
                            Text("Total unit: ${d.totalUnit}")
                            Text("Transaksi aktif: ${d.transaksiAktif}")
                            Text("Terlambat: ${d.terlambat}")
                            Text("Denda bulan ini: Rp${d.totalDendaBulanIni.toLong()}")
                        }
                    }
                }
            }
            Card(modifier = Modifier.fillMaxWidth().clickable { keKategori() }) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.kategori_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(text = "CRUDS lengkap + pencarian")
                }
            }
            Card(modifier = Modifier.fillMaxWidth().clickable { keUnit() }) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.unit_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(text = "CRUDS unit, stok, dan penyesuaian cepat")
                }
            }
            Card(modifier = Modifier.fillMaxWidth().clickable { kePelanggan() }) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.pelanggan_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(text = "CRUDS data pelanggan + riwayat")
                }
            }
            Card(modifier = Modifier.fillMaxWidth().clickable { keTransaksi() }) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.transaksi_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(text = "CRUDS sewa + struk PDF")
                }
            }
            Card(modifier = Modifier.fillMaxWidth().clickable { kePengembalian() }) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.pengembalian_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(text = "Denda otomatis + pelunasan")
                }
            }
            Card(modifier = Modifier.fillMaxWidth().clickable { keLaporan() }) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.laporan_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(text = "Rekap transaksi dan pengembalian")
                }
            }
            Button(onClick = { viewModel.logout(keLogin) }) {
                Text(stringResource(R.string.btn_logout))
            }
        }
    }
}
