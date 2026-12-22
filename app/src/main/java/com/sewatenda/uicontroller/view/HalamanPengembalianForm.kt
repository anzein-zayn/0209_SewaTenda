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
import com.sewatenda.uicontroller.viewmodel.PengembalianEditViewModel
import com.sewatenda.uicontroller.viewmodel.PengembalianEntryViewModel
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusForm

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanPengembalianEntry(
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PengembalianEntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.pengembalian_entry_title)) }) }
    ) { padding ->
        FormPengembalian(
            modifier = Modifier.padding(padding),
            transaksiId = viewModel.transaksiId, tanggalAktual = viewModel.tanggalAktual,
            catatan = viewModel.catatan, status = viewModel.status,
            onTransaksiId = { viewModel.transaksiId = it },
            onTanggal = { viewModel.tanggalAktual = it },
            onCatatan = { viewModel.catatan = it },
            onSimpan = { viewModel.simpan(kembali) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanPengembalianEdit(
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PengembalianEditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(viewModel.id) { viewModel.load() }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.pengembalian_edit_title)) }) }
    ) { padding ->
        FormPengembalian(
            modifier = Modifier.padding(padding),
            transaksiId = viewModel.transaksiId, tanggalAktual = viewModel.tanggalAktual,
            catatan = viewModel.catatan, status = viewModel.status,
            onTransaksiId = { viewModel.transaksiId = it },
            onTanggal = { viewModel.tanggalAktual = it },
            onCatatan = { viewModel.catatan = it },
            onSimpan = { viewModel.simpan(kembali) }
        )
    }
}

@Composable
private fun FormPengembalian(
    modifier: Modifier,
    transaksiId: String, tanggalAktual: String, catatan: String,
    status: StatusForm,
    onTransaksiId: (String) -> Unit, onTanggal: (String) -> Unit,
    onCatatan: (String) -> Unit, onSimpan: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = transaksiId, onValueChange = onTransaksiId,
            label = { Text(stringResource(R.string.field_transaksi_id)) },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = tanggalAktual, onValueChange = onTanggal,
            label = { Text(stringResource(R.string.tanggal_aktual_label)) },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = catatan, onValueChange = onCatatan,
            label = { Text(stringResource(R.string.catatan_label)) },
            modifier = Modifier.fillMaxWidth()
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
