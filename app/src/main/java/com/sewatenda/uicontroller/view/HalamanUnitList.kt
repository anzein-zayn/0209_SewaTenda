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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sewatenda.modeldata.UnitAlatDto
import com.sewatenda.ui.theme.Coklat
import com.sewatenda.ui.theme.CoklatMuda
import com.sewatenda.ui.theme.HijauMuda
import com.sewatenda.ui.theme.HijauUtama
import com.sewatenda.ui.theme.Krem
import com.sewatenda.ui.theme.Lembek
import com.sewatenda.ui.theme.Merah
import com.sewatenda.ui.theme.Putih
import com.sewatenda.ui.theme.Tinta
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusUiUnit
import com.sewatenda.uicontroller.viewmodel.UnitListViewModel
import com.sewatenda.util.formatRupiah

@Composable
fun HalamanUnitList(
    kategoriAwal: Int,
    keEntry: () -> Unit,
    keDetail: (Int) -> Unit,
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: UnitListViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(kategoriAwal) {
        viewModel.kategoriId = if (kategoriAwal > 0) kategoriAwal.toString() else ""
    }
    SaatLanjut { viewModel.load() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Krem)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            HeaderHalaman(judul = "Unit Alat & Stok", kembali = kembali)
            when (val status = viewModel.daftar) {
                is StatusUiUnit.Loading -> LoadingScreen(Modifier.fillMaxSize())
                is StatusUiUnit.Error -> KolomError(status.message) { viewModel.load() }
                is StatusUiUnit.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            KolomCari(
                                nilai = viewModel.query,
                                onNilai = { viewModel.query = it },
                                placeholder = "Cari unit alat…"
                            )
                        }
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ChipFilter("Semua", viewModel.filterStok == "semua", { viewModel.filterStok = "semua" })
                                ChipFilter("Tersedia", viewModel.filterStok == "tersedia", { viewModel.filterStok = "tersedia" })
                                ChipFilter("Habis", viewModel.filterStok == "habis", { viewModel.filterStok = "habis" })
                            }
                        }
                        item { Spacer(Modifier.height(2.dp)) }
                        if (viewModel.tampil.isEmpty()) {
                            item {
                                Text(
                                    text = if (viewModel.query.isBlank() && viewModel.filterStok == "semua")
                                        "Belum ada unit alat." else "Unit alat tidak ditemukan.",
                                    color = Lembek,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(top = 40.dp)
                                )
                            }
                        } else {
                            items(viewModel.tampil, key = { it.id }) { item ->
                                KartuUnit(item = item, onClick = { keDetail(item.id) })
                            }
                        }
                        item {
                            Text(
                                text = "Menampilkan ${viewModel.tampil.size} dari ${viewModel.totalUnit} unit",
                                color = Lembek,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }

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
private fun KartuUnit(item: UnitAlatDto, onClick: () -> Unit) {
    val habis = item.stok <= 0
    KartuPutih(modifier = Modifier.height(96.dp), radius = 18, padding = 0, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KotakIkon(
                emoji = emojiUnit(item.nama, item.kategori?.nama),
                ukuran = 56,
                radius = 14,
                fontSize = 22
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.nama,
                    color = Tinta,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "Kategori: ${item.kategori?.nama.orEmpty().ifBlank { "-" }}",
                    color = Lembek,
                    fontSize = 10.sp,
                    maxLines = 1
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${formatRupiah(item.hargaSewa)} / hari",
                    color = Coklat,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                BadgePil(
                    teks = if (habis) "Habis" else "Stok ${item.stok}",
                    warnaTeks = if (habis) Merah else HijauUtama,
                    warnaBg = if (habis) CoklatMuda else HijauMuda,
                    paddingH = 12
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Kondisi: ${labelKondisi(item.kondisi)}",
                    color = warnaKondisi(item.kondisi),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}
