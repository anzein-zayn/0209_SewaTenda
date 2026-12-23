package com.sewatenda.uicontroller.view

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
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
import com.sewatenda.ui.theme.HijauUtama
import com.sewatenda.ui.theme.Krem
import com.sewatenda.ui.theme.Lembek
import com.sewatenda.ui.theme.Putih
import com.sewatenda.ui.theme.Tinta
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusFile
import com.sewatenda.uicontroller.viewmodel.StrukViewModel
import com.sewatenda.util.formatUkuranBytes
import java.io.File
import androidx.compose.foundation.layout.navigationBarsPadding

@Composable
fun HalamanStruk(
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: StrukViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val kode = kodeTransaksi(viewModel.id)
    val namaBerkas = "struk_$kode.pdf"
    val berkas = remember(namaBerkas) { File(File(context.filesDir, "struk"), namaBerkas) }
    var ukuran by remember(namaBerkas) {
        mutableStateOf(if (berkas.exists()) berkas.length() else null)
    }
    var galatSimpan by remember { mutableStateOf<String?>(null) }

    // Simpan isi PDF ke penyimpanan lokal setiap unduhan berhasil.
    LaunchedEffect(viewModel.status) {
        if (viewModel.status is StatusFile.Sukses) {
            val data = viewModel.isi
            if (data != null) {
                try {
                    val dir = File(context.filesDir, "struk").apply { mkdirs() }
                    val target = File(dir, namaBerkas)
                    target.writeBytes(data)
                    ukuran = target.length()
                    galatSimpan = null
                    Toast.makeText(context, "Struk disimpan: $namaBerkas", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    galatSimpan = "Gagal menyimpan struk: ${e.message ?: "kesalahan tidak diketahui"}"
                }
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

    val memuat = viewModel.status is StatusFile.Loading
    val galat = (viewModel.status as? StatusFile.Error)?.message ?: galatSimpan

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Krem)
            .navigationBarsPadding()
    ) {
        HeaderHalaman(judul = "Struk PDF", kembali = kembali)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 24.dp)
        ) {
            KartuPutih(radius = 18, padding = 0) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp)) {
                    JudulSeksi("Berkas Struk")
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        KotakIkon(
                            emoji = "📄",
                            ukuran = 48,
                            radius = 12,
                            fontSize = 20
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = namaBerkas,
                                color = Tinta,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(3.dp))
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
                    Spacer(Modifier.height(14.dp))
                    TombolPenuh(
                        teks = "Unduh PDF",
                        onClick = {
                            galatSimpan = null
                            viewModel.unduh()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        tinggi = 42,
                        radius = 12,
                        memuat = memuat
                    )
                    Spacer(Modifier.height(9.dp))
                    TombolPenuh(
                        teks = "Buka File",
                        onClick = { bukaBerkas() },
                        modifier = Modifier.fillMaxWidth(),
                        warnaBg = Putih,
                        warnaTeks = HijauUtama,
                        border = true,
                        warnaGaris = HijauUtama,
                        tinggi = 42,
                        radius = 12
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "File dapat dibuka kembali kapan saja dari penyimpanan lokal.",
                        color = Lembek,
                        fontSize = 9.sp
                    )
                }
            }

            if (!galat.isNullOrBlank()) {
                Spacer(Modifier.height(14.dp))
                PesanGalat(galat)
            }

            Spacer(Modifier.height(14.dp))
            InfoBox("Struk PDF dibuat oleh server berdasarkan data transaksi. File disimpan di penyimpanan lokal aplikasi sehingga dapat dibuka kembali tanpa koneksi.")
            Spacer(Modifier.height(12.dp))
        }
    }
}

