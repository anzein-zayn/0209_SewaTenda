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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sewatenda.ui.theme.CoklatMuda
import com.sewatenda.ui.theme.Garis
import com.sewatenda.ui.theme.HijauMuda
import com.sewatenda.ui.theme.HijauUtama
import com.sewatenda.ui.theme.Krem
import com.sewatenda.ui.theme.Lembek
import com.sewatenda.ui.theme.Merah
import com.sewatenda.ui.theme.Putih
import com.sewatenda.ui.theme.Tinta
import com.sewatenda.uicontroller.viewmodel.KategoriDetailViewModel
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusUiDetail
import androidx.compose.foundation.layout.navigationBarsPadding

/** Kotak pesan galat inline untuk layar detail & form. */
@Composable
internal fun PesanGalat(pesan: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CoklatMuda)
            .border(1.dp, Merah.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("⚠️", fontSize = 13.sp)
        Spacer(Modifier.width(10.dp))
        Text(
            text = pesan,
            color = Merah,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun HalamanKategoriDetail(
    keEdit: (Int) -> Unit,
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KategoriDetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    SaatLanjut { viewModel.load() }
    var dialogHapus by remember { mutableStateOf(false) }

    val item = (viewModel.detail as? StatusUiDetail.Success)?.item

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Krem)
            .navigationBarsPadding()
    ) {
        HeaderHalaman(
            judul = "Detail Kategori",
            kembali = kembali,
            aksi = "Edit",
            onAksi = { keEdit(item?.id ?: viewModel.id) },
            warnaAksi = HijauUtama
        )
        when (val status = viewModel.detail) {
            is StatusUiDetail.Loading -> LoadingScreen(Modifier.weight(1f))
            is StatusUiDetail.Error -> KolomError(status.message) { viewModel.load() }
            is StatusUiDetail.Success -> {
                val data = status.item
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 24.dp)
                ) {
                    KartuPutih(radius = 20, padding = 20) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            KotakIkon(
                                emoji = emojiKategori(data.nama, data.ikon),
                                ukuran = 76,
                                radius = 22,
                                fontSize = 32
                            )
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = data.nama,
                                color = Tinta,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = data.deskripsi.orEmpty().ifBlank { "Belum ada deskripsi untuk kategori ini." },
                                color = Lembek,
                                fontSize = 11.sp,
                                lineHeight = 17.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(12.dp))
                            BadgePil(
                                teks = if (data.aktif == 1) "Aktif" else "Nonaktif",
                                warnaTeks = if (data.aktif == 1) HijauUtama else Lembek,
                                warnaBg = if (data.aktif == 1) HijauMuda else Garis,
                                paddingH = 14,
                                paddingV = 5,
                                radius = 12,
                                fontSize = 10
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))

                    KartuPutih(radius = 18, padding = 18) {
                        JudulSeksi("Informasi Kategori")
                        Spacer(Modifier.height(10.dp))
                        BarisDetail(
                            label = "Jumlah unit",
                            nilai = "${data.jumlahUnit} unit",
                            fontSize = 11
                        )
                        Spacer(Modifier.height(4.dp))
                        BarisDetail(
                            label = "Status",
                            nilai = if (data.aktif == 1) "Aktif" else "Nonaktif",
                            warnaNilai = if (data.aktif == 1) HijauUtama else Lembek,
                            fontSize = 11
                        )
                        Spacer(Modifier.height(4.dp))
                        BarisDetail(
                            label = "ID Kategori",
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
                            teks = "Edit Kategori",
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
                            memuat = viewModel.menghapus
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    InfoBox("Kategori yang masih memiliki unit alat tidak dapat dihapus. Pindahkan atau hapus unit alat terlebih dahulu.")
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }

    if (dialogHapus && item != null) {
        DialogHapus(
            judul = "Hapus Kategori?",
            pesan = "Kategori ${item.nama} akan dihapus permanen. Data unit alat di dalamnya tidak ikut terhapus bila masih terhubung.",
            onKonfirmasi = {
                dialogHapus = false
                viewModel.bersihkanError()
                viewModel.hapus { kembali() }
            },
            onBatal = { dialogHapus = false }
        )
    }
}

