package com.sewatenda.uicontroller.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sewatenda.R
import com.sewatenda.modeldata.LaporanItem
import com.sewatenda.uicontroller.viewmodel.LaporanViewModel
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusUiLaporan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanLaporan(
    modifier: Modifier = Modifier,
    viewModel: LaporanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(viewModel.jenis) { viewModel.load() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.laporan_title)) }) }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = viewModel.jenis == "transaksi",
                    onClick = { viewModel.jenis = "transaksi" },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) { Text("Transaksi") }
                SegmentedButton(
                    selected = viewModel.jenis == "pengembalian",
                    onClick = { viewModel.jenis = "pengembalian" },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) { Text("Pengembalian") }
            }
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
            when (val state = viewModel.status) {
                is StatusUiLaporan.Loading -> LoadingScreen(Modifier.fillMaxSize())
                is StatusUiLaporan.Error -> ErrorScreen(
                    state.message, { viewModel.load() }, Modifier.fillMaxSize()
                )
                is StatusUiLaporan.Success -> {
                    if (state.items.isEmpty()) {
                        EmptyScreen(stringResource(R.string.deskripsi_no_item), Modifier.fillMaxSize())
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(state.items) { item -> LaporanCard(item) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LaporanCard(item: LaporanItem, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = item.kode ?: "TRX #${item.transaksiId}",
                style = MaterialTheme.typography.titleMedium
            )
            Text(text = item.tanggalSewa ?: item.tanggalAktual ?: "")
            if (item.totalBiaya != null) Text(text = "Total: Rp${item.totalBiaya.toLong()}")
            if (item.denda != null) Text(text = "Denda: Rp${item.denda.toLong()} • ${item.statusDenda}")
        }
    }
}

