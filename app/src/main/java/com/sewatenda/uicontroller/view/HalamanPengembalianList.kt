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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sewatenda.modeldata.PengembalianDto
import com.sewatenda.ui.theme.Amber
import com.sewatenda.ui.theme.Garis
import com.sewatenda.ui.theme.HijauGelap
import com.sewatenda.ui.theme.HijauLembut
import com.sewatenda.ui.theme.HijauUtama
import com.sewatenda.ui.theme.Krem
import com.sewatenda.ui.theme.Lembek
import com.sewatenda.ui.theme.Putih
import com.sewatenda.ui.theme.Tinta
import com.sewatenda.uicontroller.viewmodel.PengembalianListViewModel
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusUiPengembalian
import com.sewatenda.util.formatRupiah
import com.sewatenda.util.formatTanggalPendek

@Composable
fun HalamanPengembalianList(
    keEntry: () -> Unit,
    keDetail: (Int) -> Unit,
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PengembalianListViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    SaatLanjut { viewModel.load() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Krem)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            HeaderHalaman(judul = "Pengembalian & Denda", kembali = kembali)
            when (val status = viewModel.daftar) {
                is StatusUiPengembalian.Loading -> LoadingScreen(Modifier.fillMaxSize())
                is StatusUiPengembalian.Error -> KolomError(status.message) { viewModel.load() }
                is StatusUiPengembalian.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item { KartuTotalDenda(viewModel) }
                        item { Spacer(Modifier.height(2.dp)) }
                        item {
                            KolomCari(
                                nilai = viewModel.query,
                                onNilai = { viewModel.query = it },
                                placeholder = "Cari nama pelanggan atau status denda…",
                                ringkas = true
                            )
                        }
                        item {
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Riwayat Pengembalian",
                                    color = Tinta,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                if (viewModel.query.isNotBlank()) {
                                    Text(
                                        text = "Lihat semua ›",
                                        color = HijauUtama,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.clickable { viewModel.query = "" }
                                    )
                                }
                            }
                        }
                        if (viewModel.grupTampil.isEmpty()) {
                            item {
                                Text(
                                    text = if (viewModel.query.isBlank()) "Belum ada pengembalian."
                                    else "Pengembalian tidak ditemukan.",
                                    color = Lembek,
                                    fontSize = 11.sp,
                                    modifier = Modifier.fillMaxWidth().padding(top = 30.dp)
                                )
                            }
                        } else {
                            viewModel.grupTampil.forEach { (bulan, isi) ->
                                item(key = "bln_$bulan") {
                                    Text(
                                        text = bulan,
                                        color = Lembek,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                                    )
                                }
                                items(isi, key = { "k_${it.id}" }) { item ->
                                    KartuPengembalian(item = item, onClick = { keDetail(item.id) })
                                }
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
private fun KartuTotalDenda(viewModel: PengembalianListViewModel) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(HijauUtama)
    ) {
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(top = 8.dp, end = 38.dp)
                .size(76.dp)
                .clip(CircleShape)
                .background(HijauGelap.copy(alpha = 0.40f))
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 24.dp)
                .size(48.dp)
                .clip(CircleShape)
                .background(Putih.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Text("💵", fontSize = 18.sp)
        }
        Column(modifier = Modifier.padding(start = 20.dp, top = 14.dp, end = 90.dp)) {
            Text(
                text = "TOTAL DENDA BULAN INI",
                color = HijauLembut,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = formatRupiah(viewModel.totalDendaBulanIni),
                color = Putih,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "${viewModel.alatDikembalikanBulanIni} alat dikembalikan · ${viewModel.jumlahKenaDendaBulanIni} kena denda",
                color = HijauLembut,
                fontSize = 9.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun KartuPengembalian(item: PengembalianDto, onClick: () -> Unit) {
    val badge = badgePengembalian(item.denda, item.statusDenda)
    KartuPutih(modifier = Modifier.height(100.dp), radius = 18, padding = 0, onClick = onClick) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = kodeTransaksi(item.transaksiId),
                    color = Lembek,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                BadgePil(
                    teks = labelPengembalian(item.denda, item.statusDenda),
                    warnaTeks = badge.teks,
                    warnaBg = badge.bg,
                    paddingH = 14,
                    modifier = Modifier.width(96.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = item.pelangganNama.orEmpty().ifBlank { "-" },
                color = Tinta,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${item.namaUnit.orEmpty().ifBlank { "-" }} × ${item.jumlah} unit",
                color = Lembek,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Garis))
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "✓ Dikembalikan ${formatTanggalPendek(item.tanggalAktual)}",
                    color = Lembek,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                if (item.denda > 0.0) {
                    Text(
                        text = "Denda ${formatRupiah(item.denda)}",
                        color = Amber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = "Tepat waktu",
                        color = HijauUtama,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
