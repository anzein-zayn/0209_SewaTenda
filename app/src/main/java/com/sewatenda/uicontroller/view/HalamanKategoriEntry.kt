package com.sewatenda.uicontroller.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sewatenda.ui.theme.Krem
import com.sewatenda.ui.theme.Lembek
import com.sewatenda.uicontroller.viewmodel.KategoriEntryViewModel
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusForm
import com.sewatenda.util.Validasi

private data class OpsiIkon(val kode: String, val emoji: String)

private val opsiIkonKategori = listOf(
    OpsiIkon("tent", "⛺"),
    OpsiIkon("backpack", "🎒"),
    OpsiIkon("sleep", "🛌"),
    OpsiIkon("mat", "🧘")
)

@Composable
fun HalamanKategoriEntry(
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KategoriEntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var errNama by remember { mutableStateOf<String?>(null) }

    fun cobaSimpan() {
        errNama = Validasi.hurufWajib(viewModel.nama, "Nama kategori")
        if (errNama == null) {
            viewModel.simpan { kembali() }
        }
    }

    LayarFormKategori(
        judul = "Tambah Kategori",
        teksTombol = "Simpan Kategori",
        nama = viewModel.nama,
        onNama = {
            viewModel.nama = Validasi.saringHuruf(it)
            errNama = null
            viewModel.bersihkanError()
        },
        errNama = errNama,
        deskripsi = viewModel.deskripsi,
        onDeskripsi = {
            viewModel.deskripsi = it
            viewModel.bersihkanError()
        },
        ikon = viewModel.ikon,
        onIkon = { viewModel.ikon = it },
        aktif = viewModel.aktif,
        onAktif = { viewModel.aktif = it },
        memuat = viewModel.status is StatusForm.Loading,
        pesanError = (viewModel.status as? StatusForm.Error)?.message,
        onSimpan = { cobaSimpan() },
        onKembali = kembali,
        modifier = modifier
    )
}

@Composable
internal fun LayarFormKategori(
    judul: String,
    teksTombol: String,
    nama: String,
    onNama: (String) -> Unit,
    errNama: String?,
    deskripsi: String,
    onDeskripsi: (String) -> Unit,
    ikon: String,
    onIkon: (String) -> Unit,
    aktif: Boolean,
    onAktif: (Boolean) -> Unit,
    memuat: Boolean,
    pesanError: String?,
    onSimpan: () -> Unit,
    onKembali: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Krem)
            .imePadding()
    ) {
        HeaderHalaman(
            judul = judul,
            kembali = onKembali,
            aksi = "Simpan",
            onAksi = onSimpan
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 20.dp)
        ) {
            JudulSeksi("Informasi Kategori")
            Spacer(Modifier.height(14.dp))
            LabelField("Nama Kategori", wajib = true)
            Spacer(Modifier.height(6.dp))
            IsianTeks(
                nilai = nama,
                onNilai = onNama,
                placeholder = "Contoh: Tenda",
                error = errNama,
                maxLength = 60
            )
            Spacer(Modifier.height(18.dp))
            LabelField("Deskripsi")
            Spacer(Modifier.height(6.dp))
            IsianTeks(
                nilai = deskripsi,
                onNilai = onDeskripsi,
                placeholder = "Tenda dome, flysheet, tarp, dan aksesori tenda lainnya.",
                singleLine = false,
                minLines = 3,
                tinggiMin = 92,
                maxLength = 200
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${deskripsi.length}/200",
                color = Lembek,
                fontSize = 9.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            LabelField("Ikon Kategori")
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                opsiIkonKategori.forEach { opsi ->
                    TileIkon(
                        emoji = opsi.emoji,
                        terpilih = ikon == opsi.kode,
                        onClick = { onIkon(opsi.kode) }
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
            InfoBox("Kategori yang masih memiliki unit alat aktif tidak dapat dihapus.")
            Spacer(Modifier.height(22.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    LabelField("Status Aktif")
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Tampilkan kategori ini di daftar alat",
                        color = Lembek,
                        fontSize = 9.sp
                    )
                }
                ToggleAktif(aktif = aktif, onUbah = onAktif)
            }
            Spacer(Modifier.height(24.dp))
        }
        TombolBawah(
            teks = teksTombol,
            onClick = onSimpan,
            memuat = memuat,
            pesanError = pesanError
        )
    }
}
