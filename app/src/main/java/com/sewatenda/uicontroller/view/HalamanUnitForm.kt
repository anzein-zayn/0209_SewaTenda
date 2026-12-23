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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sewatenda.ui.theme.Krem
import com.sewatenda.ui.theme.Lembek
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusForm
import com.sewatenda.uicontroller.viewmodel.UnitEditViewModel
import com.sewatenda.uicontroller.viewmodel.UnitEntryViewModel
import com.sewatenda.uicontroller.viewmodel.UnitFormVm
import com.sewatenda.util.Validasi
import com.sewatenda.util.formatAngkaRibuan

@Composable
fun HalamanUnitEntry(
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: UnitEntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LayarFormUnit(viewModel = viewModel, modeEdit = false, kembali = kembali, modifier = modifier)
}

@Composable
fun HalamanUnitEdit(
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: UnitEditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LayarFormUnit(viewModel = viewModel, modeEdit = true, kembali = kembali, modifier = modifier)
}

private val opsiKondisi = listOf(
    "baik" to "Baik",
    "rusak_ringan" to "Rusak Ringan",
    "rusak_berat" to "Rusak Berat"
)

@Composable
private fun LayarFormUnit(
    viewModel: UnitFormVm,
    modeEdit: Boolean,
    kembali: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) { viewModel.load() }

    var errNama by remember { mutableStateOf<String?>(null) }
    var errKategori by remember { mutableStateOf<String?>(null) }
    var errStok by remember { mutableStateOf<String?>(null) }
    var errHarga by remember { mutableStateOf<String?>(null) }
    var dialogKategori by remember { mutableStateOf(false) }

    fun cobaSimpan() {
        errNama = Validasi.hurufWajib(viewModel.nama, "Nama unit")
        errKategori = if (viewModel.kategoriId.toIntOrNull() == null) "Kategori wajib dipilih" else null
        errStok = Validasi.angkaWajib(viewModel.stok.ifBlank { "0" }, "Stok", min = 0)
        errHarga = Validasi.uangWajib(viewModel.harga, "Harga sewa")
        if (errNama == null && errKategori == null && errStok == null && errHarga == null) {
            viewModel.simpan { kembali() }
        }
    }

    val judul = if (modeEdit) "Ubah Unit Alat" else "Tambah Unit Alat"

    if (viewModel.memuat) {
        Column(modifier = modifier.fillMaxSize().background(Krem)) {
            HeaderHalaman(judul = judul, kembali = kembali)
            LoadingScreen(Modifier.weight(1f))
        }
        return
    }
    if (viewModel.errorMuat != null) {
        Column(modifier = modifier.fillMaxSize().background(Krem)) {
            HeaderHalaman(judul = judul, kembali = kembali)
            KolomError(viewModel.errorMuat.orEmpty()) { viewModel.load() }
        }
        return
    }

    val namaKategori = viewModel.kategoriList
        .firstOrNull { it.id == viewModel.kategoriId.toIntOrNull() }?.nama.orEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Krem)
            .imePadding()
    ) {
        HeaderHalaman(
            judul = judul,
            kembali = kembali,
            aksi = "Simpan",
            onAksi = { cobaSimpan() }
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 20.dp)
        ) {
            JudulSeksi("Detail Unit")
            Spacer(Modifier.height(14.dp))

            LabelField("Nama Unit", wajib = true)
            Spacer(Modifier.height(6.dp))
            IsianTeks(
                nilai = viewModel.nama,
                onNilai = {
                    viewModel.nama = Validasi.saringHuruf(it)
                    errNama = null
                    viewModel.bersihkanError()
                },
                placeholder = "Contoh: Tenda Dome 4P",
                error = errNama,
                maxLength = 80
            )
            Spacer(Modifier.height(18.dp))

            LabelField("Kategori", wajib = true)
            Spacer(Modifier.height(6.dp))
            IsianPilih(
                nilai = namaKategori,
                onClick = { dialogKategori = true },
                placeholder = "Pilih kategori",
                error = errKategori
            )
            Spacer(Modifier.height(18.dp))

            LabelField("Stok Tersedia")
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IsianStepper(
                    nilai = viewModel.stok.ifBlank { "0" },
                    onNilai = {
                        viewModel.stok = it
                        errStok = null
                        viewModel.bersihkanError()
                    },
                    min = 0
                )
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (modeEdit) "Stok saat ini di gudang" else "Stok awal di gudang",
                        color = Lembek,
                        fontSize = 10.sp
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "Perubahan tercatat otomatis",
                        color = Lembek,
                        fontSize = 9.sp
                    )
                }
            }
            if (errStok != null) {
                Text(
                    text = errStok.orEmpty(),
                    color = com.sewatenda.ui.theme.Merah,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                )
            }
            Spacer(Modifier.height(18.dp))

            LabelField("Kondisi Alat")
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                opsiKondisi.forEach { (kode, teks) ->
                    PilihanChip(
                        teks = teks,
                        terpilih = viewModel.kondisi == kode,
                        onClick = { viewModel.kondisi = kode }
                    )
                }
            }
            Spacer(Modifier.height(22.dp))

            LabelField("Harga Sewa / Hari", wajib = true)
            Spacer(Modifier.height(6.dp))
            IsianTeks(
                nilai = formatAngkaRibuan(viewModel.harga),
                onNilai = {
                    viewModel.harga = Validasi.saringAngka(it).take(9)
                    errHarga = null
                    viewModel.bersihkanError()
                },
                placeholder = "35.000",
                leading = "Rp",
                trailing = "per hari",
                teksTebal = true,
                ukuranTeks = 15,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                error = errHarga
            )
            Spacer(Modifier.height(20.dp))

            InfoBox("Stok berkurang saat transaksi dibuat dan bertambah saat alat dikembalikan.")
            Spacer(Modifier.height(24.dp))
        }

        TombolBawah(
            teks = if (modeEdit) "Simpan Perubahan" else "Simpan Unit Alat",
            onClick = { cobaSimpan() },
            memuat = viewModel.status is StatusForm.Loading,
            pesanError = (viewModel.status as? StatusForm.Error)?.message
        )
    }

    if (dialogKategori) {
        DialogPilih(
            judul = "Pilih Kategori",
            opsi = viewModel.kategoriList.map {
                OpsiPilih(
                    id = it.id,
                    label = it.nama,
                    keterangan = if (it.aktif == 1) "${it.jumlahUnit} unit" else "Nonaktif",
                    aktif = it.aktif == 1 || it.id == viewModel.kategoriId.toIntOrNull()
                )
            },
            onPilih = { opsi ->
                viewModel.kategoriId = opsi.id.toString()
                errKategori = null
                dialogKategori = false
            },
            onTutup = { dialogKategori = false },
            idTerpilih = viewModel.kategoriId.toIntOrNull(),
            pesanKosong = "Belum ada kategori. Tambahkan kategori terlebih dahulu."
        )
    }
}
