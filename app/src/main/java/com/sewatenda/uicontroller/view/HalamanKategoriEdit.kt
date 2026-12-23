package com.sewatenda.uicontroller.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sewatenda.ui.theme.Krem
import com.sewatenda.uicontroller.viewmodel.KategoriEditViewModel
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusForm
import com.sewatenda.util.Validasi

@Composable
fun HalamanKategoriEdit(
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KategoriEditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) { viewModel.load() }

    var errNama by remember { mutableStateOf<String?>(null) }

    fun cobaSimpan() {
        errNama = Validasi.hurufWajib(viewModel.nama, "Nama kategori")
        if (errNama == null) {
            viewModel.simpan { kembali() }
        }
    }

    val status = viewModel.status
    if (!viewModel.siap && status is StatusForm.Loading) {
        Column(modifier = modifier.fillMaxSize().background(Krem)) {
            HeaderHalaman(judul = "Ubah Kategori", kembali = kembali)
            LoadingScreen(Modifier.weight(1f))
        }
        return
    }
    if (!viewModel.siap && status is StatusForm.Error) {
        Column(modifier = modifier.fillMaxSize().background(Krem)) {
            HeaderHalaman(judul = "Ubah Kategori", kembali = kembali)
            KolomError(status.message) { viewModel.load() }
        }
        return
    }

    LayarFormKategori(
        judul = "Ubah Kategori",
        teksTombol = "Simpan Perubahan",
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
        memuat = viewModel.siap && status is StatusForm.Loading,
        pesanError = if (viewModel.siap) (status as? StatusForm.Error)?.message else null,
        onSimpan = { cobaSimpan() },
        onKembali = kembali,
        modifier = modifier
    )
}
