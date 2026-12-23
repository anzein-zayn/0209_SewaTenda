package com.sewatenda.uicontroller.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sewatenda.ui.theme.Coklat
import com.sewatenda.ui.theme.Garis
import com.sewatenda.ui.theme.HijauGelap
import com.sewatenda.ui.theme.HijauLembut
import com.sewatenda.ui.theme.HijauUtama
import com.sewatenda.ui.theme.Krem
import com.sewatenda.ui.theme.Lembek
import com.sewatenda.ui.theme.Merah
import com.sewatenda.ui.theme.Putih
import com.sewatenda.ui.theme.Tinta
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.ProfilViewModel
import com.sewatenda.uicontroller.viewmodel.StatusUiRingkasan
import androidx.compose.foundation.layout.statusBarsPadding

private data class ItemMenu(val emoji: String, val judul: String, val sub: String)

private val daftarMenu = listOf(
    ItemMenu("👤", "Akun Saya", "Nama, email, dan password"),
    ItemMenu("⚙️", "Pengaturan Aplikasi", "Tema, bahasa, mata uang"),
    ItemMenu("🔔", "Notifikasi", "Pengingat jatuh tempo sewa"),
    ItemMenu("📄", "Laporan & Ekspor", "Unduh laporan PDF / Excel"),
    ItemMenu("❓", "Bantuan", "FAQ dan kontak admin"),
    ItemMenu("ℹ️", "Tentang Aplikasi", "SewaTenda versi 1.0.0")
)

@Composable
fun HalamanProfil(
    keLaporan: () -> Unit,
    keLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfilViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    SaatLanjut { viewModel.load() }

    var info by remember { mutableStateOf<Pair<String, String>?>(null) }
    var konfirmasiKeluar by remember { mutableStateOf(false) }
    val ringkasan = (viewModel.ringkasan as? StatusUiRingkasan.Success)?.data

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Krem)
            .verticalScroll(rememberScrollState())
    ) {
        // Header hijau + kartu statistik yang menumpuk 30dp.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(236.dp)
                    .clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
                    .background(HijauUtama)
            ) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 55.dp, y = (-60).dp)
                        .size(170.dp)
                        .clip(CircleShape)
                        .background(HijauGelap.copy(alpha = 0.40f))
                )
                Box(
                    Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = (-70).dp, y = 60.dp)
                        .size(140.dp)
                        .clip(CircleShape)
                        .background(HijauGelap.copy(alpha = 0.22f))
                )
                Column(modifier = Modifier.statusBarsPadding().padding(start = 24.dp, end = 24.dp, top = 20.dp)) {
                    Text("Profil", color = Putih, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(20.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(Putih),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = inisialNama(viewModel.nama),
                                color = HijauUtama,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = viewModel.nama,
                                color = Putih,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Pemilik Usaha · ${viewModel.email}",
                                color = HijauLembut,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .height(26.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(Putih.copy(alpha = 0.18f))
                                    .clickable {
                                        info = "Edit Profil" to
                                            "Fitur ubah profil belum tersedia. Hubungi admin untuk mengubah nama, email, atau password akun Anda."
                                    }
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Edit Profil",
                                    color = Putih,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            KartuPutih(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp)
                    .height(84.dp),
                radius = 20,
                padding = 0
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    KolomStatistik(
                        nilai = ringkasan?.totalTransaksi?.toString() ?: "…",
                        label = "Transaksi",
                        warna = HijauUtama,
                        modifier = Modifier.weight(1f)
                    )
                    Box(Modifier.width(1.dp).height(52.dp).background(Garis))
                    KolomStatistik(
                        nilai = ringkasan?.totalPelanggan?.toString() ?: "…",
                        label = "Pelanggan",
                        warna = Coklat,
                        modifier = Modifier.weight(1f)
                    )
                    Box(Modifier.width(1.dp).height(52.dp).background(Garis))
                    KolomStatistik(
                        nilai = ringkasan?.totalUnit?.toString() ?: "…",
                        label = "Unit Alat",
                        warna = Tinta,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        KartuPutih(
            modifier = Modifier.padding(horizontal = 24.dp),
            radius = 20,
            padding = 0
        ) {
            daftarMenu.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (item.judul == "Laporan & Ekspor") {
                                keLaporan()
                            } else {
                                info = item.judul to pesanMenu(item.judul)
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.width(32.dp), contentAlignment = Alignment.CenterStart) {
                        Text(item.emoji, fontSize = 15.sp, color = Tinta)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.judul,
                            color = Tinta,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(text = item.sub, color = Lembek, fontSize = 9.sp)
                    }
                    Text("›", color = Lembek, fontSize = 16.sp)
                }
                if (index < daftarMenu.lastIndex) {
                    Box(
                        Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Garis)
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        TombolPenuh(
            teks = "Keluar dari Akun",
            onClick = { konfirmasiKeluar = true },
            modifier = Modifier.padding(horizontal = 24.dp),
            warnaBg = Putih,
            warnaTeks = Merah,
            border = true,
            warnaGaris = Garis,
            tinggi = 50,
            radius = 14
        )

        Spacer(Modifier.height(16.dp))
        Text(
            text = "SewaTenda v1.0 · Project Akhir PAM 2026",
            color = Lembek,
            fontSize = 9.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
        )
        Spacer(Modifier.height(20.dp))
    }

    info?.let { (judul, pesan) ->
        DialogInfo(
            judul = judul,
            pesan = pesan,
            onTutup = { info = null },
            emoji = "ℹ️"
        )
    }

    if (konfirmasiKeluar) {
        DialogKonfirmasi(
            judul = "Keluar dari Akun?",
            pesan = "Anda akan keluar dari SewaTenda dan perlu masuk kembali untuk mengelola penyewaan.",
            onKonfirmasi = {
                konfirmasiKeluar = false
                viewModel.logout { keLogin() }
            },
            onBatal = { konfirmasiKeluar = false },
            teksKonfirmasi = "Ya, Keluar",
            emoji = "🚪",
            warnaTombol = Merah
        )
    }
}

@Composable
private fun KolomStatistik(
    nilai: String,
    label: String,
    warna: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(vertical = 12.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = nilai,
            color = warna,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 14.dp)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            color = Lembek,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(start = 14.dp)
        )
    }
}

private fun pesanMenu(judul: String): String = when (judul) {
    "Akun Saya" -> "Akun Anda dikelola oleh admin SewaTenda. Hubungi admin untuk mengubah nama, email, atau password."
    "Pengaturan Aplikasi" -> "SewaTenda saat ini memakai tema hijau-coklat dan Bahasa Indonesia sebagai bawaan."
    "Notifikasi" -> "Pengingat jatuh tempo sewa akan tampil di Dashboard pada bagian Terlambat."
    "Bantuan" -> "Untuk bantuan, hubungi admin SewaTenda di admin@sewatenda.id."
    "Tentang Aplikasi" -> "SewaTenda v1.0 — aplikasi pengelolaan penyewaan alat pendakian. Project Akhir PAM 2026."
    else -> "-"
}

