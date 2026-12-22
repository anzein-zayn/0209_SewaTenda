package com.sewatenda.uicontroller.view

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sewatenda.R
import com.sewatenda.uicontroller.viewmodel.KategoriDetailViewModel
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusUiDetail

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanKategoriDetail(
    keEdit: (Int) -> Unit,
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KategoriDetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val dialogHapus = remember { mutableStateOf(false) }
    LaunchedEffect(viewModel.id) { viewModel.load() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.kategori_detail_title)) }) }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (val state = viewModel.detail) {
                is StatusUiDetail.Loading -> LoadingScreen(Modifier.fillMaxSize())
                is StatusUiDetail.Error -> ErrorScreen(state.message, { viewModel.load() }, Modifier.fillMaxSize())
                is StatusUiDetail.Success -> {
                    val item = state.item
                    Text(text = item.nama, style = MaterialTheme.typography.titleLarge)
                    Text(text = item.deskripsi.orEmpty())
                    Text(text = "${stringResource(R.string.jumlah_unit_label)}: ${item.jumlahUnit}")
                    Text(text = "Status: ${if (item.aktif == 1) "Aktif" else "Nonaktif"}")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
