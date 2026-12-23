package com.sewatenda.uicontroller.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sewatenda.modeldata.KategoriDto
import com.sewatenda.ui.theme.Coklat
import com.sewatenda.ui.theme.CoklatMuda
import com.sewatenda.ui.theme.HijauUtama
import com.sewatenda.ui.theme.Krem
import com.sewatenda.ui.theme.Lembek
import com.sewatenda.ui.theme.Merah
import com.sewatenda.ui.theme.Putih
import com.sewatenda.ui.theme.Tinta
import com.sewatenda.uicontroller.viewmodel.KategoriListViewModel
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusUiKategori

@Composable
fun HalamanKategoriList(
    keEntry: () -> Unit,
    keDetail: (Int) -> Unit,
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KategoriListViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    SaatLanjut { viewModel.load() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Krem)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            HeaderHalaman(
                judul = "Kategori Alat",
                kembali = kembali,
                aksiKotak = true,
                onAksiKotak = keEntry
            )
            when (val status = viewModel.daftar) {
                is StatusUiKategori.Loading -> LoadingScreen(Modifier.fillMaxSize())
                is StatusUiKategori.Error -> KolomError(status.message) { viewModel.load() }
                is StatusUiKategori.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            KolomCari(
                                nilai = viewModel.query,
                                onNilai = { viewModel.query = it },
                                placeholder = "Cari kategori alat…"
                            )
                        }
                        item {
                            Text(
                                text = "${viewModel.jumlahKategori} Kategori · ${viewModel.totalUnit} Unit",
                                color = Lembek,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (viewModel.tampil.isEmpty()) {
                            item {
                                Text(
                                    text = if (viewModel.query.isBlank()) "Belum ada kategori alat."
                                    else "Kategori tidak ditemukan.",
                                    color = Lembek,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(top = 40.dp)
                                )
                            }
                        } else {
                            items(viewModel.tampil, key = { it.id }) { item ->
                                KartuKategori(
                                    item = item,
                                    onClick = { keDetail(item.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Tombol tambah melayang.
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 18.dp)
                .size(56.dp)
                .clip(CircleShape)
                .background(HijauUtama)
                .clickable { keEntry() },
            contentAlignment = Alignment.Center
        ) {
            Text("＋", color = Putih, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun KartuKategori(item: KategoriDto, onClick: () -> Unit) {
    KartuPutih(modifier = Modifier.height(88.dp), radius = 18, padding = 0, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KotakIkon(
                emoji = emojiKategori(item.nama, item.ikon),
                ukuran = 48,
                radius = 14,
                fontSize = 20
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.nama,
                    color = Tinta,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = item.deskripsi.orEmpty().ifBlank { "Tanpa deskripsi" },
                    color = Lembek,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                BadgePil(
                    teks = "${item.jumlahUnit} unit",
                    warnaTeks = Coklat,
                    warnaBg = CoklatMuda,
                    radius = 10
                )
            }
            Spacer(Modifier.width(8.dp))
            Text("›", color = Lembek, fontSize = 22.sp)
        }
    }
}

@Composable
internal fun KolomError(pesan: String, onCobaLagi: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("⚠️", fontSize = 30.sp)
        Spacer(Modifier.height(10.dp))
        Text(
            text = pesan,
            color = Merah,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(14.dp))
        TombolKecil(
            teks = "Coba Lagi",
            onClick = onCobaLagi,
            warnaBg = HijauUtama,
            warnaTeks = Putih,
            tinggi = 38
        )
    }
}
