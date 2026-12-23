package com.sewatenda.uicontroller.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sewatenda.ui.theme.Krem
import com.sewatenda.uicontroller.viewmodel.PelangganEditViewModel
import com.sewatenda.uicontroller.viewmodel.PelangganEntryViewModel
import com.sewatenda.uicontroller.viewmodel.PelangganFormVm
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusForm
import com.sewatenda.util.Validasi

@Composable
fun HalamanPelangganEntry(
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PelangganEntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LayarFormPelanggan(viewModel = viewModel, modeEdit = false, kembali = kembali, modifier = modifier)
}

@Composable
fun HalamanPelangganEdit(
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PelangganEditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LayarFormPelanggan(viewModel = viewModel, modeEdit = true, kembali = kembali, modifier = modifier)
}

@Composable
private fun LayarFormPelanggan(
    viewModel: PelangganFormVm,
    modeEdit: Boolean,
    kembali: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) { viewModel.load() }

    var errNama by remember { mutableStateOf<String?>(null) }
    var errTelepon by remember { mutableStateOf<String?>(null) }

    fun cobaSimpan() {
        errNama = Validasi.hurufWajib(viewModel.nama, "Nama lengkap")
        errTelepon = Validasi.teleponWajib(viewModel.telepon, "No. telepon")
        if (errNama == null && errTelepon == null) {
            viewModel.simpan { kembali() }
        }
    }

    val judul = if (modeEdit) "Ubah Pelanggan" else "Tambah Pelanggan"

    if (viewModel.memuat) {
        Column(modifier = modifier.fillMaxSize().background(Krem)) {
            HeaderHalaman(judul = judul, kembali = kembali)
            LoadingScreen(Modifier.weight(1f))
        }
        return
    }

    val status = viewModel.status
    val gagalMuat = modeEdit && !viewModel.memuat && status is StatusForm.Error && viewModel.nama.isBlank()
    if (gagalMuat) {
        Column(modifier = modifier.fillMaxSize().background(Krem)) {
            HeaderHalaman(judul = judul, kembali = kembali)
            KolomError((status as StatusForm.Error).message) { viewModel.load() }
        }
        return
    }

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
            JudulSeksi("Data Pelanggan")
            Spacer(Modifier.height(14.dp))

            LabelField("Nama Lengkap", wajib = true)
            Spacer(Modifier.height(6.dp))
            IsianTeks(
                nilai = viewModel.nama,
                onNilai = {
                    viewModel.nama = Validasi.saringHuruf(it)
                    errNama = null
                    viewModel.bersihkanError()
                },
                placeholder = "Contoh: Rizky Pratama",
                error = errNama,
                maxLength = 60
            )
            Spacer(Modifier.height(18.dp))

            LabelField("No. Telepon", wajib = true)
            Spacer(Modifier.height(6.dp))
            IsianTeks(
                nilai = viewModel.telepon,
                onNilai = {
                    viewModel.telepon = Validasi.saringTelepon(it)
                    errTelepon = null
                    viewModel.bersihkanError()
                },
                placeholder = "0812-3456-7890",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                error = errTelepon,
                maxLength = 20
            )
            Spacer(Modifier.height(18.dp))

            LabelField("Alamat")
            Spacer(Modifier.height(6.dp))
            IsianTeks(
                nilai = viewModel.alamat,
                onNilai = {
                    viewModel.alamat = it
                    viewModel.bersihkanError()
                },
                placeholder = "Jl. Kaliurang Km 5, Sleman, Yogyakarta",
                singleLine = false,
                minLines = 3,
                tinggiMin = 88,
                maxLength = 200
            )
            Spacer(Modifier.height(18.dp))

            LabelField("Catatan")
            Spacer(Modifier.height(6.dp))
            IsianTeks(
                nilai = viewModel.catatan,
                onNilai = {
                    viewModel.catatan = it
                    viewModel.bersihkanError()
                },
                placeholder = "Pelanggan langganan, sering sewa tenda.",
                singleLine = false,
                minLines = 2,
                tinggiMin = 72,
                maxLength = 200
            )
            Spacer(Modifier.height(20.dp))

            InfoBox("Pelanggan yang masih memiliki transaksi aktif tidak dapat dihapus.")
            Spacer(Modifier.height(24.dp))
        }

        TombolBawah(
            teks = if (modeEdit) "Simpan Perubahan" else "Simpan Pelanggan",
            onClick = { cobaSimpan() },
            memuat = status is StatusForm.Loading,
            pesanError = (status as? StatusForm.Error)?.message
        )
    }
}
