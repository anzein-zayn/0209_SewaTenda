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
import com.sewatenda.modeldata.PengembalianDto
import com.sewatenda.uicontroller.viewmodel.PengembalianListViewModel
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusUiPengembalian

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanPengembalianList(
    keEntry: () -> Unit,
    keDetail: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PengembalianListViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) { viewModel.load() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.pengembalian_title)) }) },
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
                value = viewModel.statusDenda, onValueChange = { viewModel.statusDenda = it },
                label = { Text(stringResource(R.string.filter_status_denda)) },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = { viewModel.load() }) {
                Text(stringResource(R.string.btn_cari))
            }
            when (val state = viewModel.daftar) {
                is StatusUiPengembalian.Loading -> LoadingScreen(Modifier.fillMaxSize())
                is StatusUiPengembalian.Error -> ErrorScreen(
                    state.message, { viewModel.load() }, Modifier.fillMaxSize()
                )
                is StatusUiPengembalian.Success -> {
                    if (state.items.isEmpty()) {
                        EmptyScreen(stringResource(R.string.deskripsi_no_item), Modifier.fillMaxSize())
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(state.items) { item ->
                                PengembalianCard(item, onClick = { keDetail(item.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PengembalianCard(item: PengembalianDto, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth().clickable { onClick() }) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "${item.pelangganNama ?: "-"} • ${item.namaUnit ?: "-"}",
                style = MaterialTheme.typography.titleMedium)
            Text(text = "TRX #${item.transaksiId} • ${item.tanggalAktual}")
            Text(text = "Telat ${item.terlambatHari} hari • Denda Rp${item.denda.toLong()} • ${item.statusDenda}")
        }
    }
}
