package com.sewatenda.uicontroller.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusForm
import com.sewatenda.uicontroller.viewmodel.TransaksiEditViewModel
import com.sewatenda.uicontroller.viewmodel.TransaksiEntryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanTransaksiEntry(
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransaksiEntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.transaksi_entry_title)) }) }
    ) { padding ->
        FormTransaksi(
            modifier = Modifier.padding(padding),
            pelangganId = viewModel.pelangganId, unitId = viewModel.unitId,
            jumlah = viewModel.jumlah, tanggalSewa = viewModel.tanggalSewa,
            tanggalKembali = viewModel.tanggalKembali, status = viewModel.status,
            onPelangganId = { viewModel.pelangganId = it },
            onUnitId = { viewModel.unitId = it },
            onJumlah = { viewModel.jumlah = it },
            onTanggalSewa = { viewModel.tanggalSewa = it },
            onTanggalKembali = { viewModel.tanggalKembali = it },
            onSimpan = { viewModel.simpan(kembali) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanTransaksiEdit(
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransaksiEditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(viewModel.id) { viewModel.load() }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.transaksi_edit_title)) }) }
    ) { padding ->
        FormTransaksi(
            modifier = Modifier.padding(padding),
            pelangganId = viewModel.pelangganId, unitId = viewModel.unitId,
            jumlah = viewModel.jumlah, tanggalSewa = viewModel.tanggalSewa,
            tanggalKembali = viewModel.tanggalKembali, status = viewModel.status,
            onPelangganId = { viewModel.pelangganId = it },
            onUnitId = { viewModel.unitId = it },
            onJumlah = { viewModel.jumlah = it },
            onTanggalSewa = { viewModel.tanggalSewa = it },
            onTanggalKembali = { viewModel.tanggalKembali = it },
            onSimpan = { viewModel.simpan(kembali) }
        )
    }
}

@Composable
private fun FormTransaksi(
    modifier: Modifier,
    pelangganId: String, unitId: String, jumlah: String,
    tanggalSewa: String, tanggalKembali: String,
    status: StatusForm,
    onPelangganId: (String) -> Unit, onUnitId: (String) -> Unit,
    onJumlah: (String) -> Unit, onTanggalSewa: (String) -> Unit,
    onTanggalKembali: (String) -> Unit, onSimpan: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = pelangganId, onValueChange = onPelangganId,
            label = { Text(stringResource(R.string.field_pelanggan_id)) },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = unitId, onValueChange = onUnitId,
            label = { Text(stringResource(R.string.field_unit_id)) },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = jumlah, onValueChange = onJumlah,
            label = { Text(stringResource(R.string.jumlah_label)) },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = tanggalSewa, onValueChange = onTanggalSewa,
            label = { Text(stringResource(R.string.tanggal_sewa_label)) },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = tanggalKembali, onValueChange = onTanggalKembali,
            label = { Text(stringResource(R.string.tanggal_kembali_label)) },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        when (val s = status) {
            is StatusForm.Error -> Text(s.message, color = MaterialTheme.colorScheme.error)
            is StatusForm.Loading -> Text("Menyimpan…")
            else -> Unit
        }
        Button(onClick = onSimpan, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.btn_simpan))
        }
    }
}
