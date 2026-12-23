package com.sewatenda.uicontroller.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sewatenda.ui.theme.Amber
import com.sewatenda.ui.theme.Coklat
import com.sewatenda.ui.theme.CoklatGaris
import com.sewatenda.ui.theme.CoklatMuda
import com.sewatenda.ui.theme.Garis
import com.sewatenda.ui.theme.HijauMuda
import com.sewatenda.ui.theme.HijauUtama
import com.sewatenda.ui.theme.Krem
import com.sewatenda.ui.theme.Lembek
import com.sewatenda.ui.theme.Merah
import com.sewatenda.ui.theme.Putih
import com.sewatenda.ui.theme.Tinta
import com.sewatenda.uicontroller.viewmodel.PengembalianDetailViewModel
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusUiDetailPengembalian
import com.sewatenda.util.formatRupiah
import com.sewatenda.util.formatTanggalPendek
import androidx.compose.foundation.layout.navigationBarsPadding

@Composable
fun HalamanPengembalianDetail(
    keEdit: (Int) -> Unit,
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PengembalianDetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    SaatLanjut { viewModel.load() }
    var dialogHapus by remember { mutableStateOf(false) }

    val item = (viewModel.detail as? StatusUiDetailPengembalian.Success)?.item

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Krem)
            .navigationBarsPadding()
    ) {
        HeaderHalaman(
            judul = "Detail Pengembalian",
            kembali = kembali,
            aksi = "Edit",
            onAksi = { keEdit(item?.id ?: viewModel.id) },
            warnaAksi = HijauUtama
        )
        when (val status = viewModel.detail) {
            is StatusUiDetailPengembalian.Loading -> LoadingScreen(Modifier.weight(1f))
            is StatusUiDetailPengembalian.Error -> KolomError(status.message) { viewModel.load() }
            is StatusUiDetailPengembalian.Success -> {
                val data = status.item
                val badge = badgePengembalian(data.denda, data.statusDenda)
                val lunas = data.statusDenda == "lunas"
                val adaDenda = data.denda > 0.0
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 24.dp)
                ) {
                    // ---- Kartu identitas pengembalian ----
                    KartuPutih(radius = 18, padding = 0) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = kodeTransaksi(data.transaksiId),
                                    color = Lembek,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                BadgePil(
                                    teks = labelPengembalian(data.denda, data.statusDenda),
                                    warnaTeks = badge.teks,
                                    warnaBg = badge.bg,
                                    paddingH = 18,
                                    modifier = Modifier.width(100.dp)
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = data.pelangganNama.orEmpty().ifBlank { "-" },
                                color = Tinta,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "${data.namaUnit.orEmpty().ifBlank { "-" }} × ${data.jumlah} unit",
                                color = Lembek,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(12.dp))
                            Box(Modifier.fillMaxWidth().height(1.dp).background(Garis))
                            Spacer(Modifier.height(9.dp))
                            BarisDetail(
                                label = "Rencana kembali",
                                nilai = formatTanggalPendek(data.tanggalKembaliRencana),
                                fontSize = 10
                            )
                            Spacer(Modifier.height(2.dp))
                            BarisDetail(
                                label = "Aktual kembali",
                                nilai = formatTanggalPendek(data.tanggalAktual),
                                fontSize = 10
                            )
                            Spacer(Modifier.height(2.dp))
                            BarisDetail(
                                label = "Terlambat",
                                nilai = "${data.terlambatHari} hari",
                                warnaNilai = if (data.terlambatHari > 0) Amber else HijauUtama,
                                fontSize = 10
                            )
                            Spacer(Modifier.height(6.dp))
                            Box(Modifier.fillMaxWidth().height(1.dp).background(Garis))
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Catatan",
                                color = Lembek,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = data.catatan.orEmpty().ifBlank { "-" },
                                color = Tinta,
                                fontSize = 10.sp,
                                lineHeight = 15.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))

                    // ---- Kartu denda ----
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(CoklatMuda)
                            .border(1.dp, CoklatGaris, RoundedCornerShape(18.dp))
                            .padding(horizontal = 18.dp, vertical = 16.dp)
                    ) {
                        Column {
                            Text(
                                text = "RINCIAN DENDA",
                                color = Amber,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Total Denda",
                                        color = Coklat,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = formatRupiah(data.denda),
                                        color = if (adaDenda) Amber else HijauUtama,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                BadgePil(
                                    teks = labelStatusDenda(data.statusDenda),
                                    warnaTeks = if (lunas) HijauUtama else Amber,
                                    warnaBg = if (lunas) HijauMuda else Putih,
                                    paddingH = 14,
                                    paddingV = 6,
                                    radius = 12,
                                    fontSize = 10
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Box(Modifier.fillMaxWidth().height(1.dp).background(CoklatGaris))
                            Spacer(Modifier.height(9.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Status Denda",
                                    color = Coklat,
                                    fontSize = 10.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = labelStatusDenda(data.statusDenda),
                                    color = if (lunas) HijauUtama else Amber,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Denda dihitung 20% dari harga sewa per hari untuk setiap hari keterlambatan.",
                                color = Coklat,
                                fontSize = 9.sp,
                                lineHeight = 14.sp
                            )
                        }
                    }

                    val pesan = viewModel.pesanError
                    if (!pesan.isNullOrBlank()) {
                        Spacer(Modifier.height(14.dp))
                        PesanGalat(pesan)
                    }

                    if (adaDenda && !lunas) {
                        Spacer(Modifier.height(18.dp))
                        TombolPenuh(
                            teks = "Lunasi Denda",
                            onClick = {
                                viewModel.bersihkanError()
                                viewModel.lunasiDenda()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            warnaBg = Amber,
                            tinggi = 48,
                            radius = 14,
                            memuat = viewModel.memproses
                        )
                    }

                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TombolPenuh(
                            teks = "Edit Pengembalian",
                            onClick = { keEdit(data.id) },
                            modifier = Modifier.weight(1f),
                            tinggi = 48,
                            radius = 14
                        )
                        TombolPenuh(
                            teks = "Hapus",
                            onClick = { dialogHapus = true },
                            modifier = Modifier.weight(1f),
                            warnaBg = Putih,
                            warnaTeks = Merah,
                            border = true,
                            warnaGaris = Merah,
                            tinggi = 48,
                            radius = 14,
                            aktif = !viewModel.memproses
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    InfoBox("Menghapus data pengembalian akan mengembalikan transaksi ke status disewa dan menahan kembali stok unit secara otomatis.")
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }

    if (dialogHapus && item != null) {
        DialogHapus(
            judul = "Hapus Pengembalian?",
            pesan = "Catatan pengembalian akan dihapus dan transaksi dikembalikan ke status disewa. Stok unit otomatis ditahan kembali.",
            onKonfirmasi = {
                dialogHapus = false
                viewModel.bersihkanError()
                viewModel.hapus { kembali() }
            },
            onBatal = { dialogHapus = false }
        )
    }
}

