package com.sewatenda.uicontroller.view

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sewatenda.ui.theme.Coklat
import com.sewatenda.ui.theme.Garis
import com.sewatenda.ui.theme.HijauUtama
import com.sewatenda.ui.theme.Krem
import com.sewatenda.ui.theme.Lembek
import com.sewatenda.ui.theme.Merah
import com.sewatenda.ui.theme.Putih
import com.sewatenda.ui.theme.Tinta
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusUiDetailTransaksi
import com.sewatenda.uicontroller.viewmodel.TransaksiDetailViewModel
import com.sewatenda.util.durasiSewaHari
import com.sewatenda.util.formatRupiah
import com.sewatenda.util.formatTanggalPendek
import com.sewatenda.util.formatUkuranBytes
import java.io.File
import androidx.compose.foundation.layout.navigationBarsPadding

@Composable
fun HalamanTransaksiDetail(
    keEdit: (Int) -> Unit,
    keKembalikan: (Int) -> Unit,
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransaksiDetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    SaatLanjut { viewModel.load() }

    val context = LocalContext.current
    val kode = kodeTransaksi(viewModel.id)
    val namaBerkas = "struk_$kode.pdf"
    val berkas = remember(namaBerkas) { File(File(context.filesDir, "struk"), namaBerkas) }
    var ukuran by remember(namaBerkas) { mutableStateOf<Long?>(null) }
    var dialogBatal by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel.detail) {
        ukuran = if (berkas.exists()) berkas.length() else null
    }

    fun unduhStruk() {
        viewModel.unduhStruk { bytes ->
            try {
                val dir = File(context.filesDir, "struk").apply { mkdirs() }
                val target = File(dir, namaBerkas)
                target.writeBytes(bytes)
                ukuran = target.length()
                Toast.makeText(context, "Struk disimpan: $namaBerkas", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Gagal menyimpan struk: ${e.message ?: "kesalahan tidak diketahui"}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    fun bukaBerkas() {
        if (!berkas.exists()) {
            Toast.makeText(context, "Unduh struk terlebih dahulu.", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                berkas
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(
                context,
                "Tidak ada aplikasi pembuka PDF di perangkat ini.",
                Toast.LENGTH_SHORT
            ).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Gagal membuka file struk.", Toast.LENGTH_SHORT).show()
        }
    }

    val item = (viewModel.detail as? StatusUiDetailTransaksi.Success)?.item

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Krem)
    ) {
        HeaderHalaman(
            judul = "Detail Transaksi",
            kembali = kembali,
            aksi = "Edit",
            onAksi = { keEdit(item?.id ?: viewModel.id) },
            warnaAksi = HijauUtama
        )
        when (val status = viewModel.detail) {
            is StatusUiDetailTransaksi.Loading -> LoadingScreen(Modifier.weight(1f))
            is StatusUiDetailTransaksi.Error -> KolomError(status.message) { viewModel.load() }
            is StatusUiDetailTransaksi.Success -> {
                val data = status.item
                val badge = warnaBadgeStatus(data.status)
                val durasi = durasiSewaHari(data.tanggalSewa, data.tanggalRencanaKembali)
                val namaUnit = data.unit?.nama.orEmpty().ifBlank { "-" }
                val namaPelanggan = data.pelanggan?.nama.orEmpty().ifBlank { "-" }
                val telepon = data.pelanggan?.telepon.orEmpty().ifBlank { "-" }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 20.dp)
                ) {
                    // ---- Kartu identitas transaksi ----
                    KartuPutih(radius = 18, padding = 0) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = kode,
                                    color = Lembek,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                BadgePil(
                                    teks = labelStatus(data.status),
                                    warnaTeks = badge.teks,
                                    warnaBg = badge.bg,
                                    paddingH = 18,
                                    modifier = Modifier.width(96.dp)
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = namaPelanggan,
                                color = Tinta,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = telepon,
                                color = Lembek,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.height(12.dp))
                            Box(Modifier.fillMaxWidth().height(1.dp).background(Garis))
                            Spacer(Modifier.height(9.dp))
                            Text(
                                text = "Dibuat ${formatTanggalPendek(data.tanggalSewa)} · Admin",
                                color = Lembek,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))

                    // ---- Detail sewa ----
                    KartuPutih(radius = 18, padding = 0) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp)) {
                            JudulSeksi("Detail Sewa")
                            Spacer(Modifier.height(10.dp))
                            BarisDetail("Unit alat", namaUnit)
                            Spacer(Modifier.height(2.dp))
                            BarisDetail("Jumlah", "${data.jumlah} unit")
                            Spacer(Modifier.height(2.dp))
                            BarisDetail("Tanggal sewa", formatTanggalPendek(data.tanggalSewa))
                            Spacer(Modifier.height(2.dp))
                            BarisDetail("Rencana kembali", formatTanggalPendek(data.tanggalRencanaKembali))
                            Spacer(Modifier.height(2.dp))
                            BarisDetail(
                                label = "Status",
                                nilai = labelStatusPanjang(data.status),
                                warnaNilai = HijauUtama
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))

                    // ---- Rincian biaya ----
                    KartuPutih(radius = 18, padding = 0) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp)) {
                            JudulSeksi("Rincian Biaya")
                            Spacer(Modifier.height(10.dp))
                            BarisDetail(
                                label = "$namaUnit × ${data.jumlah} unit",
                                nilai = formatRupiah((data.unit?.hargaSewa ?: 0.0) * data.jumlah),
                                fontSize = 10
                            )
                            Spacer(Modifier.height(2.dp))
                            BarisDetail(
                                label = "Durasi",
                                nilai = "$durasi hari",
                                warnaNilai = Lembek,
                                tebalNilai = false,
                                fontSize = 10
                            )
                            Spacer(Modifier.height(10.dp))
                            Box(Modifier.fillMaxWidth().height(1.dp).background(Garis))
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Total Biaya",
                                    color = Tinta,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = formatRupiah(data.totalBiaya),
                                    color = HijauUtama,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))

                    // ---- Berkas struk ----
                    KartuPutih(radius = 18, padding = 0) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp)) {
                            JudulSeksi("Berkas Struk")
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                KotakIkon(
                                    emoji = "📄",
                                    ukuran = 40,
                                    radius = 10,
                                    fontSize = 16
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = namaBerkas,
                                        color = Tinta,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = if (ukuran != null) {
                                            "PDF · ${formatUkuranBytes(ukuran ?: 0L)} · Tersimpan di perangkat"
                                        } else {
                                            "PDF · Belum diunduh"
                                        },
                                        color = Lembek,
                                        fontSize = 9.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TombolPenuh(
                                    teks = "Unduh PDF",
                                    onClick = { unduhStruk() },
                                    modifier = Modifier.weight(1f),
                                    tinggi = 38,
                                    radius = 12,
                                    memuat = viewModel.memuatStruk
                                )
                                TombolPenuh(
                                    teks = "Buka File",
                                    onClick = { bukaBerkas() },
                                    modifier = Modifier.weight(1f),
                                    warnaBg = Putih,
                                    warnaTeks = HijauUtama,
                                    border = true,
                                    warnaGaris = Garis,
                                    tinggi = 38,
                                    radius = 12
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "File dapat dibuka kembali kapan saja dari penyimpanan lokal.",
                                color = Lembek,
                                fontSize = 9.sp
                            )
                        }
                    }

                    // ---- Pesan galat ----
                    val pesanStruk = viewModel.pesanStruk
                    if (!pesanStruk.isNullOrBlank()) {
                        Spacer(Modifier.height(14.dp))
                        PesanGalat(pesanStruk)
                    }
                    val pesan = viewModel.pesanError
                    if (!pesan.isNullOrBlank()) {
                        Spacer(Modifier.height(14.dp))
                        PesanGalat(pesan)
                    }

                    // ---- Aksi status & pembatalan ----
                    Spacer(Modifier.height(18.dp))
                    if (data.status != "disewa") {
                        TombolPenuh(
                            teks = "Tandai Disewa",
                            onClick = { viewModel.ubahStatus("disewa") },
                            modifier = Modifier.fillMaxWidth(),
                            warnaBg = Putih,
                            warnaTeks = HijauUtama,
                            border = true,
                            warnaGaris = HijauUtama,
                            tinggi = 48,
                            radius = 14,
                            aktif = !viewModel.memproses
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                    TombolPenuh(
                        teks = "Batalkan Transaksi",
                        onClick = { dialogBatal = true },
                        modifier = Modifier.fillMaxWidth(),
                        warnaBg = Putih,
                        warnaTeks = Merah,
                        border = true,
                        warnaGaris = Merah,
                        tinggi = 48,
                        radius = 14,
                        aktif = !viewModel.memproses
                    )
                    Spacer(Modifier.height(10.dp))
                    InfoBox("Pembatalan transaksi akan menghapus transaksi dan mengembalikan stok unit secara otomatis melalui trigger database.")
                    Spacer(Modifier.height(8.dp))
                }

                if (data.status != "dikembalikan") {
                    TombolBawah(
                        teks = "Catat Pengembalian",
                        onClick = { keKembalikan(data.id) }
                    )
                } else {
                    Spacer(Modifier.navigationBarsPadding())
                }
            }
        }
    }

    if (dialogBatal && item != null) {
        DialogHapus(
            judul = "Batalkan Transaksi?",
            pesan = "Transaksi ${kodeTransaksi(item.id)} akan dibatalkan dan dihapus permanen. Stok unit otomatis dikembalikan melalui trigger database.",
            teksKonfirmasi = "Ya, Batalkan",
            onKonfirmasi = {
                dialogBatal = false
                viewModel.bersihkanError()
                viewModel.hapus { kembali() }
            },
            onBatal = { dialogBatal = false }
        )
    }
}

