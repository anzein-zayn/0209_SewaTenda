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
import com.sewatenda.uicontroller.viewmodel.PelangganEditViewModel
import com.sewatenda.uicontroller.viewmodel.PelangganEntryViewModel
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusForm

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanPelangganEntry(
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PelangganEntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.pelanggan_entry_title)) }) }
    ) { padding ->
        FormPelanggan(
            modifier = Modifier.padding(padding),
            nama = viewModel.nama, telepon = viewModel.telepon,
            alamat = viewModel.alamat, catatan = viewModel.catatan,
            status = viewModel.status,
            onNama = { viewModel.nama = it }, onTelepon = { viewModel.telepon = it },
            onAlamat = { viewModel.alamat = it }, onCatatan = { viewModel.catatan = it },
            onSimpan = { viewModel.simpan(kembali) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanPelangganEdit(
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PelangganEditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(viewModel.id) { viewModel.load() }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.pelanggan_edit_title)) }) }
    ) { padding ->
        FormPelanggan(
            modifier = Modifier.padding(padding),
            nama = viewModel.nama, telepon = viewModel.telepon,
            alamat = viewModel.alamat, catatan = viewModel.catatan,
            status = viewModel.status,
            onNama = { viewModel.nama = it }, onTelepon = { viewModel.telepon = it },
            onAlamat = { viewModel.alamat = it }, onCatatan = { viewModel.catatan = it },
            onSimpan = { viewModel.simpan(kembali) }
        )
    }
}

@Composable
private fun FormPelanggan(
    modifier: Modifier,
    nama: String, telepon: String, alamat: String, catatan: String,
    status: StatusForm,
    onNama: (String) -> Unit, onTelepon: (String) -> Unit,
    onAlamat: (String) -> Unit, onCatatan: (String) -> Unit,
    onSimpan: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = nama, onValueChange = onNama,
            label = { Text(stringResource(R.string.nama_label)) },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = telepon, onValueChange = onTelepon,
            label = { Text(stringResource(R.string.telepon_label)) },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = alamat, onValueChange = onAlamat,
            label = { Text(stringResource(R.string.alamat_label)) },
            modifier = Modifier.fillMaxWidth()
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
