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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sewatenda.modeldata.PelangganDto
import com.sewatenda.ui.theme.HijauLembut
import com.sewatenda.ui.theme.HijauMuda
import com.sewatenda.ui.theme.HijauUtama
import com.sewatenda.ui.theme.Krem
import com.sewatenda.ui.theme.Lembek
import com.sewatenda.ui.theme.Putih
import com.sewatenda.ui.theme.Tinta
import com.sewatenda.uicontroller.viewmodel.PelangganListViewModel
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusUiPelanggan
import com.sewatenda.util.waktuRelatif

private val opsiUrutan = listOf(
    OpsiPilih(0, "Terbaru", "Pelanggan yang baru ditambahkan"),
    OpsiPilih(1, "Terlama", "Pelanggan yang paling awal terdaftar"),
    OpsiPilih(2, "Nama A-Z", "Urut berdasarkan nama")
)

@Composable
fun HalamanPelangganList(
    keEntry: () -> Unit,
    keDetail: (Int) -> Unit,
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PelangganListViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    SaatLanjut { viewModel.load() }
    var pilihUrutan by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Krem)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            HeaderHalaman(
                judul = "Pelanggan",
                kembali = kembali,
                aksiKotak = true,
                onAksiKotak = keEntry
            )
            when (val status = viewModel.daftar) {
                is StatusUiPelanggan.Loading -> LoadingScreen(Modifier.fillMaxSize())
                is StatusUiPelanggan.Error -> KolomError(status.message) { viewModel.load() }
                is StatusUiPelanggan.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            KolomCari(
                                nilai = viewModel.query,
                                onNilai = { viewModel.query = it },
                                placeholder = "Cari nama atau nomor telepon…"
                            )
                        }
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${viewModel.jumlahPelanggan} Pelanggan Terdaftar",
                                    color = Lembek,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "Urut: ${viewModel.labelUrutan} ▾",
                                    color = HijauUtama,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.clickable { pilihUrutan = true }
                                )
                            }
                        }
                        if (viewModel.tampil.isEmpty()) {
                            item {
                                Text(
                                    text = if (viewModel.query.isBlank()) "Belum ada pelanggan."
                                    else "Pelanggan tidak ditemukan.",
                                    color = Lembek,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(top = 40.dp)
                                )
                            }
                        } else {
                            items(viewModel.tampil, key = { it.id }) { item ->
                                KartuPelanggan(
                                    item = item,
                                    jumlahSewa = viewModel.jumlahSewa(item.id),
                                    terakhirSewa = viewModel.terakhirSewa(item.id),
                                    onClick = { keDetail(item.id) }
                                )
                            }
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

    if (pilihUrutan) {
        DialogPilih(
            judul = "Urutkan Pelanggan",
            opsi = opsiUrutan,
            onPilih = { opsi ->
                viewModel.urutan = opsi.id
                pilihUrutan = false
            },
            onTutup = { pilihUrutan = false },
            idTerpilih = viewModel.urutan
        )
    }
}

@Composable
private fun KartuPelanggan(
    item: PelangganDto,
    jumlahSewa: Int,
    terakhirSewa: String?,
    onClick: () -> Unit
) {
    KartuPutih(modifier = Modifier.height(86.dp), radius = 18, padding = 0, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(HijauLembut),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = inisialNama(item.nama),
                    color = HijauUtama,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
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
                    text = "📞 ${item.noTelepon}",
                    color = Lembek,
                    fontSize = 10.sp,
                    maxLines = 1
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "Terakhir sewa: ${waktuRelatif(terakhirSewa) ?: "Belum pernah"}",
                    color = Lembek,
                    fontSize = 9.sp,
                    maxLines = 1
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                BadgePil(
                    teks = "$jumlahSewa sewa",
                    warnaTeks = HijauUtama,
                    warnaBg = HijauMuda,
                    paddingH = 12,
                    paddingV = 6,
                    radius = 12
                )
                Spacer(Modifier.height(6.dp))
                Text("›", color = Lembek, fontSize = 16.sp)
            }
        }
    }
}
