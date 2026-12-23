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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sewatenda.modeldata.TransaksiDto
import com.sewatenda.ui.theme.Coklat
import com.sewatenda.ui.theme.Garis
import com.sewatenda.ui.theme.HijauGelap
import com.sewatenda.ui.theme.HijauLembut
import com.sewatenda.ui.theme.HijauMuda
import com.sewatenda.ui.theme.HijauUtama
import com.sewatenda.ui.theme.Krem
import com.sewatenda.ui.theme.Lembek
import com.sewatenda.ui.theme.Merah
import com.sewatenda.ui.theme.Putih
import com.sewatenda.ui.theme.Tinta
import com.sewatenda.uicontroller.viewmodel.DashboardViewModel
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusUiRingkasan
import com.sewatenda.util.formatRupiah
import com.sewatenda.util.tanggalHariIniPanjang
import androidx.compose.foundation.layout.statusBarsPadding

@Composable
fun HalamanDashboard(
    keSewaBaru: () -> Unit,
    keTambahAlat: () -> Unit,
    kePelanggan: () -> Unit,
    keKembali: () -> Unit,
    keTransaksi: () -> Unit,
    keDetailTransaksi: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    SaatLanjut { viewModel.load() }

    val ringkasan = (viewModel.ringkasan as? StatusUiRingkasan.Success)?.data
    val pesanError = (viewModel.ringkasan as? StatusUiRingkasan.Error)?.message

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Krem)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                // Header hijau + 3 kartu statistik yang menumpuk 44dp.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(284.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                            .background(HijauUtama)
                    ) {
                        // Lingkaran dekoratif.
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 50.dp, y = (-50).dp)
                                .size(160.dp)
                                .clip(CircleShape)
                                .background(HijauGelap.copy(alpha = 0.40f))
                        )
                        Box(
                            Modifier
                                .align(Alignment.BottomStart)
                                .offset(x = (-60).dp, y = 0.dp)
                                .size(130.dp)
                                .clip(CircleShape)
                                .background(HijauGelap.copy(alpha = 0.25f))
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(start = 24.dp, end = 24.dp, top = 26.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Halo, ${viewModel.namaPengguna} 👋",
                                    color = HijauLembut,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Kelola Sewa Hari Ini",
                                    color = Putih,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = tanggalHariIniPanjang(),
                                    color = HijauLembut,
                                    fontSize = 11.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Putih),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = inisialNama(viewModel.namaPengguna),
                                    color = HijauUtama,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        KartuStatistik(
                            angka = ringkasan?.totalUnit?.toString() ?: "…",
                            label = "Stok Alat",
                            warna = HijauUtama,
                            modifier = Modifier.weight(1f)
                        )
                        KartuStatistik(
                            angka = ringkasan?.transaksiAktif?.toString() ?: "…",
                            label = "Sewa Aktif",
                            warna = Coklat,
                            modifier = Modifier.weight(1f)
                        )
                        KartuStatistik(
                            angka = ringkasan?.terlambat?.toString() ?: "…",
                            label = "Terlambat",
                            warna = Merah,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (!pesanError.isNullOrBlank()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = pesanError,
                            color = Merah,
                            fontSize = 10.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Coba lagi",
                            color = HijauUtama,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { viewModel.load() }
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Aksi Cepat",
                    color = Tinta,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TileAksiCepat(
                        emoji = "＋",
                        label = "Sewa Baru",
                        utama = true,
                        onClick = keSewaBaru,
                        modifier = Modifier.weight(1f)
                    )
                    TileAksiCepat(
                        emoji = "📦",
                        label = "Tambah Alat",
                        onClick = keTambahAlat,
                        modifier = Modifier.weight(1f)
                    )
                    TileAksiCepat(
                        emoji = "👥",
                        label = "Pelanggan",
                        onClick = kePelanggan,
                        modifier = Modifier.weight(1f)
                    )
                    TileAksiCepat(
                        emoji = "↩",
                        label = "Kembali",
                        onClick = keKembali,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Spacer(Modifier.height(24.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Transaksi Terbaru",
                        color = Tinta,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Lihat semua ›",
                        color = HijauUtama,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { keTransaksi() }
                    )
                }
                Spacer(Modifier.height(12.dp))
            }

            if (viewModel.transaksiTerbaru.isEmpty()) {
                item {
                    Text(
                        text = "Belum ada transaksi.",
                        color = Lembek,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                    )
                }
            } else {
                items(viewModel.transaksiTerbaru, key = { it.id }) { trx ->
                    KartuTransaksiTerbaru(
                        trx = trx,
                        onClick = { keDetailTransaksi(trx.id) },
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun KartuStatistik(
    angka: String,
    label: String,
    warna: Color,
    modifier: Modifier = Modifier
) {
    KartuPutih(modifier = modifier.height(88.dp), radius = 18, padding = 0) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = angka, color = warna, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(text = label, color = Lembek, fontSize = 10.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun TileAksiCepat(
    emoji: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    utama: Boolean = false
) {
    Column(
        modifier = modifier
            .height(78.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (utama) HijauUtama else HijauMuda)
            .clickable { onClick() }
            .padding(top = 13.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, fontSize = 22.sp, color = if (utama) Putih else HijauUtama)
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            color = if (utama) HijauLembut else HijauUtama,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun KartuTransaksiTerbaru(
    trx: TransaksiDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badge = warnaBadgeStatus(trx.status)
    KartuPutih(modifier = modifier.height(76.dp), radius = 16, padding = 0, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KotakIkon(
                emoji = emojiUnit(trx.unit?.nama.orEmpty()),
                ukuran = 44,
                radius = 12,
                fontSize = 18
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = trx.pelanggan?.nama.orEmpty().ifBlank { "-" },
                    color = Tinta,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${trx.unit?.nama.orEmpty().ifBlank { "-" }} · ${trx.jumlah} unit",
                    color = Lembek,
                    fontSize = 11.sp,
                    maxLines = 1
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = formatRupiah(trx.totalBiaya),
                    color = Coklat,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(8.dp))
            BadgePil(
                teks = labelStatus(trx.status),
                warnaTeks = badge.teks,
                warnaBg = badge.bg
            )
        }
    }
}

