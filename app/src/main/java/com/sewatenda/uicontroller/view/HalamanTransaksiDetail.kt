package com.sewatenda.uicontroller.view

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sewatenda.R
import com.sewatenda.repositori.BASE_URL
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusUiDetailTransaksi
import com.sewatenda.uicontroller.viewmodel.TransaksiDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanTransaksiDetail(
    keEdit: (Int) -> Unit,
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransaksiDetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context: Context = LocalContext.current
    val dialogHapus = remember { mutableStateOf(false) }
    LaunchedEffect(viewModel.id) { viewModel.load() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.transaksi_detail_title)) }) }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (val state = viewModel.detail) {
                is StatusUiDetailTransaksi.Loading -> LoadingScreen(Modifier.fillMaxSize())
                is StatusUiDetailTransaksi.Error -> ErrorScreen(
                    state.message, { viewModel.load() }, Modifier.fillMaxSize()
                )
                is StatusUiDetailTransaksi.Success -> {
                    val item = state.item
                    Text(text = item.kode, style = MaterialTheme.typography.titleLarge)
                    Text(text = "Pelanggan: ${item.pelanggan?.nama ?: "-"}")
                    Text(text = "Unit: ${item.unit?.nama ?: "-"}")
                    Text(text = "Jumlah: ${item.jumlah}")
                    Text(text = "Sewa: ${item.tanggalSewa} s.d. ${item.tanggalRencanaKembali}")
                    Text(text = "Total: Rp${item.totalBiaya.toLong()}")
                    Text(text = "Status: ${item.status}")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(onClick = { viewModel.ubahStatus("disewa") }, modifier = Modifier.weight(1f)) {
                            Text("Disewa")
                        }
                        Button(onClick = { viewModel.ubahStatus("dikembalikan") }, modifier = Modifier.weight(1f)) {
                            Text("Kembali")
                        }
                    }
                    Button(
                        onClick = {
                            val url = BASE_URL + "transaksi/${item.id}/struk"
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.btn_struk))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(onClick = { keEdit(item.id) }, modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.btn_ubah))
                        }
                        Button(onClick = { dialogHapus.value = true }, modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.btn_hapus))
                        }
                    }
                }
            }
        }
    }

    if (dialogHapus.value) {
        AlertDialog(
            onDismissRequest = { dialogHapus.value = false },
            title = { Text(stringResource(R.string.konfirmasi_hapus)) },
            confirmButton = {
                TextButton(onClick = { viewModel.hapus(kembali) }) {
                    Text(stringResource(R.string.btn_hapus))
                }
            },
            dismissButton = {
                TextButton(onClick = { dialogHapus.value = false }) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        )
    }
}
