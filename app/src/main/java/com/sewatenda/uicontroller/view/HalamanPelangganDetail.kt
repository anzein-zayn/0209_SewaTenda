package com.sewatenda.uicontroller.view

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sewatenda.ui.theme.HijauLembut
import com.sewatenda.ui.theme.HijauUtama
import com.sewatenda.ui.theme.Krem
import com.sewatenda.ui.theme.Lembek
import com.sewatenda.ui.theme.Merah
import com.sewatenda.ui.theme.Putih
import com.sewatenda.ui.theme.Tinta
import com.sewatenda.uicontroller.viewmodel.PelangganDetailViewModel
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusUiDetailPelanggan
import androidx.compose.foundation.layout.navigationBarsPadding

@Composable
fun HalamanPelangganDetail(
    keEdit: (Int) -> Unit,
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PelangganDetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    SaatLanjut { viewModel.load() }
    var dialogHapus by remember { mutableStateOf(false) }

    val item = (viewModel.detail as? StatusUiDetailPelanggan.Success)?.item

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Krem)
            .navigationBarsPadding()
    ) {
        HeaderHalaman(
            judul = "Detail Pelanggan",
            kembali = kembali,
            aksi = "Edit",
            onAksi = { keEdit(item?.id ?: viewModel.id) },
            warnaAksi = HijauUtama
        )
        when (val status = viewModel.detail) {
            is StatusUiDetailPelanggan.Loading -> LoadingScreen(Modifier.weight(1f))
            is StatusUiDetailPelanggan.Error -> KolomError(status.message) { viewModel.load() }
            is StatusUiDetailPelanggan.Success -> {
                val data = status.item
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 24.dp)
                ) {
                    // Kartu identitas pelanggan.
                    KartuPutih(radius = 20, padding = 20) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(HijauLembut),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = inisialNama(data.nama),
                                    color = HijauUtama,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = data.nama.ifBlank { "-" },
                                color = Tinta,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = "📞 ${data.noTelepon.ifBlank { "-" }}",
                                color = Lembek,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))

                    // Kartu detail pelanggan.
                    KartuPutih(radius = 18, padding = 18) {
                        JudulSeksi("Informasi Pelanggan")
                        Spacer(Modifier.height(10.dp))
                        BarisDetail(
                            label = "Alamat",
                            nilai = data.alamat.orEmpty().ifBlank { "-" },
                            tebalNilai = false,
                            fontSize = 11
                        )
                        Spacer(Modifier.height(6.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(com.sewatenda.ui.theme.Garis)
                        )
                        Spacer(Modifier.height(6.dp))
                        BarisDetail(
                            label = "Catatan",
                            nilai = data.catatan.orEmpty().ifBlank { "-" },
                            tebalNilai = false,
                            fontSize = 11
                        )
                        Spacer(Modifier.height(6.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(com.sewatenda.ui.theme.Garis)
                        )
                        Spacer(Modifier.height(6.dp))
                        BarisDetail(
                            label = "ID Pelanggan",
                            nilai = "#${data.id}",
                            fontSize = 11
                        )
                    }

                    val pesan = viewModel.pesanError
                    if (!pesan.isNullOrBlank()) {
                        Spacer(Modifier.height(14.dp))
                        PesanGalat(pesan)
                    }

                    Spacer(Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TombolPenuh(
                            teks = "Edit Pelanggan",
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
                            memuat = viewModel.memproses
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    InfoBox("Pelanggan yang masih memiliki transaksi aktif tidak dapat dihapus.")
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }

    if (dialogHapus && item != null) {
        DialogHapus(
            judul = "Hapus Pelanggan?",
            pesan = "Data ${item.nama} akan dihapus permanen. Riwayat transaksi tetap tersimpan.",
            onKonfirmasi = {
                dialogHapus = false
                viewModel.bersihkanError()
                viewModel.hapus { kembali() }
            },
            onBatal = { dialogHapus = false }
        )
    }
}

