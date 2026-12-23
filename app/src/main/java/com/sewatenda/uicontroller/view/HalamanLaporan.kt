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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.sewatenda.modeldata.LaporanItem
import com.sewatenda.ui.theme.Amber
import com.sewatenda.ui.theme.Coklat
import com.sewatenda.ui.theme.Garis
import com.sewatenda.ui.theme.HijauUtama
import com.sewatenda.ui.theme.Krem
import com.sewatenda.ui.theme.Lembek
import com.sewatenda.ui.theme.Putih
import com.sewatenda.ui.theme.Tinta
import com.sewatenda.uicontroller.viewmodel.LaporanViewModel
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusUiLaporan
import com.sewatenda.util.formatRupiah
import com.sewatenda.util.formatTanggalPendek
import androidx.compose.foundation.layout.navigationBarsPadding

@Composable
fun HalamanLaporan(
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LaporanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(viewModel.jenis, viewModel.dari, viewModel.sampai) {
        viewModel.load()
    }

    val adaFilter = viewModel.dari.isNotBlank() || viewModel.sampai.isNotBlank()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Krem)
            .navigationBarsPadding()
    ) {
        HeaderHalaman(judul = "Laporan", kembali = kembali)

        // ---- Panel filter ----
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 16.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PilihanChip(
                    teks = "Transaksi",
                    terpilih = viewModel.jenis == "transaksi",
                    onClick = { viewModel.jenis = "transaksi" }
                )
                PilihanChip(
                    teks = "Pengembalian",
                    terpilih = viewModel.jenis == "pengembalian",
                    onClick = { viewModel.jenis = "pengembalian" }
                )
            }
            Spacer(Modifier.height(12.dp))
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
                if (adaFilter) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Putih)
                            .clickable {
                                viewModel.dari = ""
                                viewModel.sampai = ""
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("✕", color = Lembek, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (adaFilter) "Filter tanggal aktif — laporan mengikuti rentang yang dipilih."
                else "Menampilkan seluruh data. Pilih tanggal untuk membatasi rentang laporan.",
                color = Lembek,
                fontSize = 9.sp
            )
        }

        // ---- Isi laporan ----
        when (val status = viewModel.status) {
            is StatusUiLaporan.Loading -> LoadingScreen(Modifier.weight(1f))
            is StatusUiLaporan.Error -> KolomError(status.message) { viewModel.load() }
            is StatusUiLaporan.Success -> {
                if (status.items.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(32.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("📭", fontSize = 34.sp)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Belum ada data laporan untuk periode ini.",
                            color = Lembek,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(14.dp))
                        TombolKecil(
                            teks = "Muat Ulang",
                            onClick = { viewModel.load() },
                            warnaBg = HijauUtama,
                            warnaTeks = Putih,
                            tinggi = 38
                        )
                    }
                } else {
                    val totalTransaksi = status.items.sumOf { it.totalBiaya ?: 0.0 }
                    val totalDenda = status.items.sumOf { it.denda ?: 0.0 }
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 14.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item(key = "ringkasan") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (viewModel.jenis == "transaksi")
                                        "${status.items.size} transaksi"
                                    else "${status.items.size} pengembalian",
                                    color = Lembek,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (viewModel.jenis == "transaksi")
                                        "Total ${formatRupiah(totalTransaksi)}"
                                    else "Denda ${formatRupiah(totalDenda)}",
                                    color = if (viewModel.jenis == "transaksi") HijauUtama else Amber,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        items(status.items, key = { "${viewModel.jenis}_${it.id}" }) { item ->
                            KartuLaporan(item = item, jenis = viewModel.jenis)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuLaporan(item: LaporanItem, jenis: String) {
    if (jenis == "transaksi") {
        val kode = item.kode?.takeIf { it.isNotBlank() }
            ?: kodeTransaksi(item.transaksiId ?: item.id)
        val statusTrx = item.status ?: "disewa"
        val badge = warnaBadgeStatus(statusTrx)
        KartuPutih(radius = 18, padding = 0) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = kode,
                        color = Lembek,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    BadgePil(
                        teks = labelStatus(statusTrx),
                        warnaTeks = badge.teks,
                        warnaBg = badge.bg,
                        paddingH = 14,
                        modifier = Modifier.width(92.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Tanggal sewa",
                    color = Lembek,
                    fontSize = 9.sp
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "📅 ${formatTanggalPendek(item.tanggalSewa)}",
                    color = Tinta,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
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
                        text = "Total biaya",
                        color = Lembek,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = formatRupiah(item.totalBiaya ?: 0.0),
                        color = Coklat,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    } else {
        val kode = kodeTransaksi(item.transaksiId ?: item.id)
        val denda = item.denda ?: 0.0
        val statusDenda = item.statusDenda ?: "belum_bayar"
        val badge = badgePengembalian(denda, statusDenda)
        val telat = item.terlambatHari ?: 0
        KartuPutih(radius = 18, padding = 0) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = kode,
                        color = Lembek,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    BadgePil(
                        teks = labelPengembalian(denda, statusDenda),
                        warnaTeks = badge.teks,
                        warnaBg = badge.bg,
                        paddingH = 14,
                        modifier = Modifier.width(96.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Aktual kembali",
                    color = Lembek,
                    fontSize = 9.sp
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "✓ ${formatTanggalPendek(item.tanggalAktual)}",
                    color = Tinta,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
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
                        text = if (telat > 0) "Terlambat $telat hari" else "Tepat waktu",
                        color = Lembek,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    if (denda > 0.0) {
                        Text(
                            text = "Denda ${formatRupiah(denda)}",
                            color = Amber,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            text = "Tanpa denda",
                            color = HijauUtama,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

