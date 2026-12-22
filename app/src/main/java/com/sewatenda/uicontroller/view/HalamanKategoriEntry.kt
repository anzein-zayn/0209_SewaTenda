package com.sewatenda.uicontroller.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sewatenda.R
import com.sewatenda.uicontroller.viewmodel.KategoriEntryViewModel
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusForm

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanKategoriEntry(
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KategoriEntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.kategori_entry_title)) }) }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = viewModel.nama,
                onValueChange = { viewModel.nama = it },
                label = { Text(stringResource(R.string.nama_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = viewModel.deskripsi,
                onValueChange = { viewModel.deskripsi = it },
                label = { Text(stringResource(R.string.deskripsi_label)) },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = viewModel.ikon,
                onValueChange = { viewModel.ikon = it },
                label = { Text(stringResource(R.string.ikon_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            androidx.compose.foundation.layout.Row(
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Checkbox(checked = viewModel.aktif, onCheckedChange = { viewModel.aktif = it })
                Text(stringResource(R.string.aktif_label))
            }
            when (val status = viewModel.status) {
                is StatusForm.Error -> Text(
                    status.message,
                    color = MaterialTheme.colorScheme.error
                )
                is StatusForm.Loading -> Text("Menyimpan…")
                else -> Unit
            }
            Button(
                onClick = { viewModel.simpan(kembali) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.btn_simpan))
            }
        }
    }
}
