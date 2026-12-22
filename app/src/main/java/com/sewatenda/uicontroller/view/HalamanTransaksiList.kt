package com.sewatenda.uicontroller.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import com.sewatenda.modeldata.TransaksiDto
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusUiTransaksi
import com.sewatenda.uicontroller.viewmodel.TransaksiListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanTransaksiList(
    keEntry: () -> Unit,
    keDetail: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransaksiListViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) { viewModel.load() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.transaksi_title)) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = keEntry) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.btn_simpan))
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = viewModel.query, onValueChange = { viewModel.query = it },
                label = { Text(stringResource(R.string.pencarian_label)) },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = viewModel.status, onValueChange = { viewModel.status = it },
                label = { Text(stringResource(R.string.filter_status)) },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = viewModel.dari, onValueChange = { viewModel.dari = it },
                label = { Text(stringResource(R.string.filter_dari)) },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = viewModel.sampai, onValueChange = { viewModel.sampai = it },
                label = { Text(stringResource(R.string.filter_sampai)) },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = { viewModel.load() }) {
                Text(stringResource(R.string.btn_cari))
            }
            when (val state = viewModel.daftar) {
                is StatusUiTransaksi.Loading -> LoadingScreen(Modifier.fillMaxSize())
                is StatusUiTransaksi.Error -> ErrorScreen(
                    state.message, { viewModel.load() }, Modifier.fillMaxSize()
                )
                is StatusUiTransaksi.Success -> {
                    if (state.items.isEmpty()) {
                        EmptyScreen(stringResource(R.string.deskripsi_no_item), Modifier.fillMaxSize())
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(state.items) { item ->
                                TransaksiCard(item, onClick = { keDetail(item.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TransaksiCard(item: TransaksiDto, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth().clickable { onClick() }) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "${item.kode} • ${item.pelanggan?.nama ?: "-"}",
                style = MaterialTheme.typography.titleMedium)
            Text(text = "${item.unit?.nama ?: "-"} • ${item.jumlah} unit")
            Text(text = "Rp${item.totalBiaya.toLong()} • ${item.status}")
        }
    }
}
