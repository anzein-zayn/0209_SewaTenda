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
import com.sewatenda.uicontroller.viewmodel.UnitEditViewModel
import com.sewatenda.uicontroller.viewmodel.UnitEntryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanUnitEntry(
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: UnitEntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.unit_entry_title)) }) }
    ) { padding ->
        FormUnit(
            modifier = Modifier.padding(padding),
            kategoriId = viewModel.kategoriId,
            nama = viewModel.nama,
            stok = viewModel.stok,
            kondisi = viewModel.kondisi,
            harga = viewModel.harga,
            status = viewModel.status,
            onKategoriId = { viewModel.kategoriId = it },
            onNama = { viewModel.nama = it },
            onStok = { viewModel.stok = it },
            onKondisi = { viewModel.kondisi = it },
            onHarga = { viewModel.harga = it },
            onSimpan = { viewModel.simpan(kembali) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanUnitEdit(
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: UnitEditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(viewModel.id) { viewModel.load() }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.unit_edit_title)) }) }
    ) { padding ->
        FormUnit(
            modifier = Modifier.padding(padding),
            kategoriId = viewModel.kategoriId,
            nama = viewModel.nama,
            stok = viewModel.stok,
            kondisi = viewModel.kondisi,
            harga = viewModel.harga,
            status = viewModel.status,
            onKategoriId = { viewModel.kategoriId = it },
            onNama = { viewModel.nama = it },
            onStok = { viewModel.stok = it },
            onKondisi = { viewModel.kondisi = it },
            onHarga = { viewModel.harga = it },
            onSimpan = { viewModel.simpan(kembali) }
        )
    }
}

@Composable
private fun FormUnit(
    modifier: Modifier,
    kategoriId: String,
    nama: String,
    stok: String,
    kondisi: String,
    harga: String,
    status: StatusForm,
    onKategoriId: (String) -> Unit,
    onNama: (String) -> Unit,
    onStok: (String) -> Unit,
    onKondisi: (String) -> Unit,
    onHarga: (String) -> Unit,
    onSimpan: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = kategoriId, onValueChange = onKategoriId,
            label = { Text(stringResource(R.string.field_kategori_id)) },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = nama, onValueChange = onNama,
            label = { Text(stringResource(R.string.nama_label)) },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = stok, onValueChange = onStok,
            label = { Text(stringResource(R.string.stok_label)) },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = kondisi, onValueChange = onKondisi,
            label = { Text(stringResource(R.string.kondisi_label)) },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = harga, onValueChange = onHarga,
            label = { Text(stringResource(R.string.harga_label)) },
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
