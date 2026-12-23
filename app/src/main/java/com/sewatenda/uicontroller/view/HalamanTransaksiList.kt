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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.sewatenda.modeldata.TransaksiDto
import com.sewatenda.ui.theme.Coklat
import com.sewatenda.ui.theme.Garis
import com.sewatenda.ui.theme.HijauUtama
import com.sewatenda.ui.theme.Krem
import com.sewatenda.ui.theme.Lembek
import com.sewatenda.ui.theme.Putih
import com.sewatenda.ui.theme.Tinta
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusUiTransaksi
import com.sewatenda.uicontroller.viewmodel.TransaksiListViewModel
import com.sewatenda.util.formatRupiah
import com.sewatenda.util.formatTanggalRentang

@Composable
fun HalamanTransaksiList(
    keEntry: () -> Unit,
    keDetail: (Int) -> Unit,
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransaksiListViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    SaatLanjut { viewModel.load() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Krem)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            HeaderHalaman(
                judul = "Transaksi",
                kembali = kembali,
                aksiKotak = true,
                onAksiKotak = keEntry
            )
            when (val status = viewModel.daftar) {
                is StatusUiTransaksi.Loading -> LoadingScreen(Modifier.fillMaxSize())
                is StatusUiTransaksi.Error -> KolomError(status.message) { viewModel.load() }
                is StatusUiTransaksi.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            KolomCari(
                                nilai = viewModel.query,
                                onNilai = { viewModel.query = it },
                                placeholder = "Cari nama pelanggan atau tanggal…",
                                ringkas = true
                            )
                        }
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ChipFilter("Semua", viewModel.filterStatus == "semua", { viewModel.filterStatus = "semua" })
                                ChipFilter("Disewa", viewModel.filterStatus == "disewa", { viewModel.filterStatus = "disewa" })
                                ChipFilter("Terlambat", viewModel.filterStatus == "terlambat", { viewModel.filterStatus = "terlambat" })
                                ChipFilter("Kembali", viewModel.filterStatus == "dikembalikan", { viewModel.filterStatus = "dikembalikan" })
                            }
                        }
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DatePickerRingkas(
                                    nilai = viewModel.dari,
                                    onPilih = { viewModel.dari = it },
                                    modifier = Modifier.weight(1f),
                                    placeholder = "Dari tanggal"
                                )
                                DatePickerRingkas(
                                    nilai = viewModel.sampai,
                                    onPilih = { viewModel.sampai = it },
                                    modifier = Modifier.weight(1f),
                                    placeholder = "Sampai tanggal"
                                )
                                if (viewModel.adaFilterTanggal) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Putih)
                                            .clickable { viewModel.bersihkanTanggal() },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("✕", color = Lembek, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${viewModel.jumlahBulanIni} transaksi bulan ini",
                                    color = Lembek,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "Total: ${formatRupiah(viewModel.totalBulanIni)}",
                                    color = HijauUtama,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (viewModel.tampil.isEmpty()) {
                            item {
                                Text(
                                    text = "Transaksi tidak ditemukan.",
                                    color = Lembek,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(top = 40.dp)
                                )
                            }
                        } else {
                            items(viewModel.tampil, key = { it.id }) { item ->
                                KartuTransaksi(item = item, onClick = { keDetail(item.id) })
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
}

@Composable
private fun KartuTransaksi(item: TransaksiDto, onClick: () -> Unit) {
    val badge = warnaBadgeStatus(item.status)
    KartuPutih(modifier = Modifier.height(108.dp), radius = 18, padding = 0, onClick = onClick) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = kodeTransaksi(item.id),
                    color = Lembek,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                BadgePil(
                    teks = labelStatus(item.status),
                    warnaTeks = badge.teks,
                    warnaBg = badge.bg,
                    paddingH = 14,
                    modifier = Modifier.width(94.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = item.pelanggan?.nama.orEmpty().ifBlank { "-" },
                color = Tinta,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "${item.unit?.nama.orEmpty().ifBlank { "-" }} × ${item.jumlah} unit",
                color = Lembek,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(9.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Garis))
            Spacer(Modifier.height(7.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📅 ${formatTanggalRentang(item.tanggalSewa, item.tanggalRencanaKembali)}",
                    color = Lembek,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = formatRupiah(item.totalBiaya),
                    color = Coklat,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
