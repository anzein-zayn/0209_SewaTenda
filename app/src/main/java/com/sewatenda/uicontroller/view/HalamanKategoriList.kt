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
import com.sewatenda.modeldata.KategoriDto
import com.sewatenda.uicontroller.viewmodel.KategoriListViewModel
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusUiKategori

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanKategoriList(
    keEntry: () -> Unit,
    keDetail: (Int) -> Unit,
    keHome: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KategoriListViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) { viewModel.load() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.kategori_title)) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = keEntry) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.btn_simpan))
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            OutlinedTextField(
                value = viewModel.query,
                onValueChange = { viewModel.query = it },
                label = { Text(stringResource(R.string.pencarian_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = { viewModel.load(viewModel.query) }) {
                Text(stringResource(R.string.btn_cari))
            }
            when (val state = viewModel.daftar) {
                is StatusUiKategori.Loading -> LoadingScreen(Modifier.fillMaxSize())
                is StatusUiKategori.Error -> ErrorScreen(
                    state.message,
                    { viewModel.load() },
                    Modifier.fillMaxSize()
                )
                is StatusUiKategori.Success -> {
                    if (state.items.isEmpty()) {
                        EmptyScreen(stringResource(R.string.deskripsi_no_item), Modifier.fillMaxSize())
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(state.items) { item ->
                                KategoriCard(item, onClick = { keDetail(item.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KategoriCard(item: KategoriDto, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth().clickable { onClick() }) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = item.nama, style = MaterialTheme.typography.titleMedium)
            if (!item.deskripsi.isNullOrBlank()) {
                Text(text = item.deskripsi, style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                text = "${stringResource(R.string.jumlah_unit_label)}: ${item.jumlahUnit}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
