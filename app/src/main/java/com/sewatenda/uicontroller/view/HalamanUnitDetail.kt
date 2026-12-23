package com.sewatenda.uicontroller.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sewatenda.ui.theme.Coklat
import com.sewatenda.ui.theme.CoklatMuda
import com.sewatenda.ui.theme.Garis
import com.sewatenda.ui.theme.HijauMuda
import com.sewatenda.ui.theme.HijauUtama
import com.sewatenda.ui.theme.Krem
import com.sewatenda.ui.theme.Lembek
import com.sewatenda.ui.theme.Merah
import com.sewatenda.ui.theme.Putih
import com.sewatenda.ui.theme.Tinta
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusUiDetailUnit
import com.sewatenda.uicontroller.viewmodel.UnitDetailViewModel
import com.sewatenda.util.formatRupiah
import androidx.compose.foundation.layout.navigationBarsPadding

@Composable
fun HalamanUnitDetail(
    keEdit: (Int) -> Unit,
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: UnitDetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    SaatLanjut { viewModel.load() }
    var dialogHapus by remember { mutableStateOf(false) }

    val item = (viewModel.detail as? StatusUiDetailUnit.Success)?.item

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Krem)
            .navigationBarsPadding()
    ) {
        HeaderHalaman(
            judul = "Detail Unit Alat",
            kembali = kembali,
            aksi = "Edit",
            onAksi = { keEdit(item?.id ?: viewModel.id) },
            warnaAksi = HijauUtama
        )
        when (val status = viewModel.detail) {
            is StatusUiDetailUnit.Loading -> LoadingScreen(Modifier.weight(1f))
            is StatusUiDetailUnit.Error -> KolomError(status.message) { viewModel.load() }
            is StatusUiDetailUnit.Success -> {
                val data = status.item
                val habis = data.stok <= 0
                val sedangProses = viewModel.memproses
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 24.dp)
                ) {
                    // Kartu identitas unit.
                    KartuPutih(radius = 20, padding = 18) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            KotakIkon(
                                emoji = emojiUnit(data.nama, data.kategori?.nama),
                                ukuran = 68,
                                radius = 20,
                                fontSize = 28
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = data.nama,
                                    color = Tinta,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Kategori: ${data.kategori?.nama.orEmpty().ifBlank { "-" }}",
                                    color = Lembek,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    BadgePil(
                                        teks = if (habis) "Stok Habis" else "Stok ${data.stok}",
                                        warnaTeks = if (habis) Merah else HijauUtama,
                                        warnaBg = if (habis) CoklatMuda else HijauMuda,
                                        paddingH = 12,
                                        fontSize = 10
                                    )
                                    BadgePil(
                                        teks = labelKondisi(data.kondisi),
                                        warnaTeks = warnaKondisi(data.kondisi),
                                        warnaBg = if (data.kondisi == "baik") HijauMuda else CoklatMuda,
                                        paddingH = 12,
                                        fontSize = 10
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))

                    // Kartu detail.
                    KartuPutih(radius = 18, padding = 18) {
                        JudulSeksi("Detail Unit")
                        Spacer(Modifier.height(10.dp))
                        BarisDetail(
                            label = "Kategori",
                            nilai = data.kategori?.nama.orEmpty().ifBlank { "-" },
                            fontSize = 11
                        )
                        Spacer(Modifier.height(4.dp))
                        BarisDetail(
                            label = "Kondisi",
                            nilai = labelKondisi(data.kondisi),
                            warnaNilai = warnaKondisi(data.kondisi),
                            fontSize = 11
                        )
                        Spacer(Modifier.height(4.dp))
                        BarisDetail(
                            label = "Harga sewa / hari",
                            nilai = "${formatRupiah(data.hargaSewa)} / hari",
                            warnaNilai = Coklat,
                            fontSize = 11
                        )
                        Spacer(Modifier.height(4.dp))
                        BarisDetail(
                            label = "Stok tersedia",
                            nilai = "${data.stok} unit",
                            warnaNilai = if (habis) Merah else HijauUtama,
                            fontSize = 11
                        )
                    }
                    Spacer(Modifier.height(14.dp))

                    // Kontrol stok cepat (diproses trigger database).
                    KartuPutih(radius = 18, padding = 18) {
                        JudulSeksi("Atur Stok Cepat")
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TombolStok(
                                teks = "−",
                                aktif = !sedangProses && data.stok > 0,
                                onClick = { viewModel.ubahStok(-1) }
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = data.stok.toString(),
                                    color = if (habis) Merah else HijauUtama,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (sedangProses) "Memproses…" else "unit tersedia",
                                    color = Lembek,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            TombolStok(
                                teks = "＋",
                                aktif = !sedangProses,
                                onClick = { viewModel.ubahStok(1) }
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Garis))
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Stok tidak dapat dikurangi di bawah 0. Pengurangan akan ditolak oleh trigger database MySQL.",
                            color = Lembek,
                            fontSize = 9.sp,
                            lineHeight = 14.sp
                        )
                    }

                    val pesan = viewModel.pesanError
                    if (!pesan.isNullOrBlank()) {
                        Spacer(Modifier.height(14.dp))
                        PesanGalat(pesan)
                    }

                    Spacer(Modifier.height(14.dp))
                    InfoBox("Perubahan stok dicatat otomatis oleh trigger MySQL. Stok berkurang saat transaksi dibuat dan bertambah saat alat dikembalikan.")

                    Spacer(Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TombolPenuh(
                            teks = "Edit Unit",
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
                            memuat = sedangProses
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }

    if (dialogHapus && item != null) {
        DialogHapus(
            judul = "Hapus Unit Alat?",
            pesan = "Unit ${item.nama} akan dihapus permanen. Unit yang sedang disewa tidak dapat dihapus.",
            onKonfirmasi = {
                dialogHapus = false
                viewModel.bersihkanError()
                viewModel.hapus { kembali() }
            },
            onBatal = { dialogHapus = false }
        )
    }
}

@Composable
private fun TombolStok(
    teks: String,
    aktif: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bentuk = RoundedCornerShape(16.dp)
    val warnaTeks: Color = if (aktif) HijauUtama else Lembek.copy(alpha = 0.6f)
    Box(
        modifier = modifier
            .size(56.dp)
            .clip(bentuk)
            .background(if (aktif) HijauMuda else Garis.copy(alpha = 0.5f))
            .border(1.dp, if (aktif) HijauUtama.copy(alpha = 0.35f) else Garis, bentuk)
            .clickable(enabled = aktif) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(teks, color = warnaTeks, fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}

