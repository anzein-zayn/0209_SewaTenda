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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sewatenda.ui.theme.Garis
import com.sewatenda.ui.theme.HijauUtama
import com.sewatenda.ui.theme.Krem
import com.sewatenda.ui.theme.Lembek
import com.sewatenda.ui.theme.Merah
import com.sewatenda.ui.theme.Tinta
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusForm
import com.sewatenda.uicontroller.viewmodel.TransaksiEditViewModel
import com.sewatenda.uicontroller.viewmodel.TransaksiEntryViewModel
import com.sewatenda.uicontroller.viewmodel.TransaksiFormVm
import com.sewatenda.util.Validasi
import com.sewatenda.util.formatRupiah

@Composable
fun HalamanTransaksiEntry(
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransaksiEntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LayarFormTransaksi(viewModel = viewModel, modeEdit = false, kembali = kembali, modifier = modifier)
}

@Composable
fun HalamanTransaksiEdit(
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransaksiEditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LayarFormTransaksi(viewModel = viewModel, modeEdit = true, kembali = kembali, modifier = modifier)
}

@Composable
private fun LayarFormTransaksi(
    viewModel: TransaksiFormVm,
    modeEdit: Boolean,
    kembali: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) { viewModel.load() }

    var errPelanggan by remember { mutableStateOf<String?>(null) }
    var errUnit by remember { mutableStateOf<String?>(null) }
    var errJumlah by remember { mutableStateOf<String?>(null) }
    var errSewa by remember { mutableStateOf<String?>(null) }
    var errKembali by remember { mutableStateOf<String?>(null) }
    var dialogPelanggan by remember { mutableStateOf(false) }
    var dialogUnit by remember { mutableStateOf(false) }

    fun resetForm() {
        viewModel.reset()
        errPelanggan = null
        errUnit = null
        errJumlah = null
        errSewa = null
        errKembali = null
    }

    fun cobaSimpan() {
        val idUnit = viewModel.unitId.toIntOrNull()
        val jumlah = viewModel.jumlah.toIntOrNull()
        errPelanggan = if (viewModel.pelangganId.toIntOrNull() == null) "Pelanggan wajib dipilih" else null
        errUnit = if (idUnit == null) "Unit alat wajib dipilih" else null
        errJumlah = when {
            jumlah == null || jumlah < 1 -> "Jumlah minimal 1"
            idUnit != null && jumlah > viewModel.stokTersedia(idUnit) ->
                "Jumlah melebihi stok tersedia (${viewModel.stokTersedia(idUnit)} unit)"
            else -> null
        }
        errSewa = Validasi.tanggalWajib(viewModel.tanggalSewa, "Tanggal sewa")
        errKembali = Validasi.tanggalWajib(viewModel.tanggalKembali, "Tanggal kembali")
            ?: Validasi.kembaliSetelahSewa(viewModel.tanggalSewa, viewModel.tanggalKembali)
        if (errPelanggan == null && errUnit == null && errJumlah == null &&
            errSewa == null && errKembali == null
        ) {
            viewModel.simpan { kembali() }
        }
    }

    val judul = if (modeEdit) "Ubah Transaksi" else "Buat Transaksi"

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

    val pelangganTerpilih = viewModel.pelangganList
        .firstOrNull { it.id == viewModel.pelangganId.toIntOrNull() }
    val unitTerpilih = viewModel.unitList
        .firstOrNull { it.id == viewModel.unitId.toIntOrNull() }
    val labelPelanggan = pelangganTerpilih?.let { "${it.nama} · ${it.noTelepon}" }.orEmpty()
    val labelUnit = unitTerpilih?.let {
        "${it.nama} · sisa ${viewModel.stokTersedia(it.id)}"
    }.orEmpty()
    val idUnit = viewModel.unitId.toIntOrNull()
    val stokTersedia = idUnit?.let { viewModel.stokTersedia(it) }
    val jumlahInt = viewModel.jumlah.toIntOrNull() ?: 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Krem)
            .imePadding()
    ) {
        HeaderHalaman(
            judul = judul,
            kembali = kembali,
            aksi = "RESET",
            onAksi = { resetForm() },
            warnaAksi = Lembek
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 20.dp)
        ) {
            JudulSeksi("Data Penyewaan")
            Spacer(Modifier.height(14.dp))

            LabelField("Pelanggan", wajib = true)
            Spacer(Modifier.height(6.dp))
            IsianPilih(
                nilai = labelPelanggan,
                onClick = { dialogPelanggan = true },
                placeholder = "Pilih pelanggan",
                error = errPelanggan
            )
            Spacer(Modifier.height(18.dp))

            LabelField("Unit Alat", wajib = true)
            Spacer(Modifier.height(6.dp))
            IsianPilih(
                nilai = labelUnit,
                onClick = { dialogUnit = true },
                placeholder = "Pilih unit alat",
                error = errUnit
            )
            Spacer(Modifier.height(18.dp))

            LabelField("Jumlah Unit")
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IsianStepper(
                    nilai = viewModel.jumlah.ifBlank { "1" },
                    onNilai = {
                        viewModel.jumlah = it
                        errJumlah = null
                        viewModel.bersihkanError()
                    },
                    min = 1,
                    max = stokTersedia?.takeIf { it > 0 }
                )
                Spacer(Modifier.width(16.dp))
                Text(
                    text = if (stokTersedia != null) "Stok tersedia: $stokTersedia unit"
                    else "Pilih unit untuk melihat stok",
                    color = Lembek,
                    fontSize = 10.sp,
                    modifier = Modifier.weight(1f)
                )
            }
            if (errJumlah != null) {
                Text(
                    text = errJumlah.orEmpty(),
                    color = Merah,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                )
            }
            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    LabelField("Tanggal Sewa", wajib = true)
                    Spacer(Modifier.height(6.dp))
                    IsianTanggal(
                        nilai = viewModel.tanggalSewa,
                        onPilih = {
                            viewModel.tanggalSewa = it
                            errSewa = null
                            errKembali = null
                            viewModel.bersihkanError()
                        },
                        hanyaMasaDepan = true,
                        error = errSewa
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    LabelField("Tanggal Kembali", wajib = true)
                    Spacer(Modifier.height(6.dp))
                    IsianTanggal(
                        nilai = viewModel.tanggalKembali,
                        onPilih = {
                            viewModel.tanggalKembali = it
                            errKembali = null
                            viewModel.bersihkanError()
                        },
                        hanyaMasaDepan = true,
                        error = errKembali
                    )
                }
            }
            Spacer(Modifier.height(22.dp))

            KartuPutih(radius = 16, padding = 20) {
                JudulSeksi("Ringkasan Biaya")
                Spacer(Modifier.height(12.dp))
                BarisDetail(
                    label = "Harga sewa / hari",
                    nilai = formatRupiah(viewModel.hargaSatuan()),
                    fontSize = 10
                )
                Spacer(Modifier.height(6.dp))
                BarisDetail(
                    label = "Durasi sewa",
                    nilai = "${viewModel.durasiPreview()} hari",
                    fontSize = 10
                )
                Spacer(Modifier.height(12.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(Garis))
                Spacer(Modifier.height(12.dp))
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
                        text = formatRupiah(viewModel.totalPreview()),
                        color = HijauUtama,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }

        TombolBawah(
            teks = if (modeEdit) "Simpan Perubahan" else "Buat Transaksi",
            onClick = { cobaSimpan() },
            memuat = viewModel.status is StatusForm.Loading,
            pesanError = (viewModel.status as? StatusForm.Error)?.message
        )
    }

    if (dialogPelanggan) {
        DialogPilih(
            judul = "Pilih Pelanggan",
            opsi = viewModel.pelangganList.map { OpsiPilih(it.id, it.nama, it.noTelepon) },
            onPilih = { opsi ->
                viewModel.pelangganId = opsi.id.toString()
                errPelanggan = null
                dialogPelanggan = false
                viewModel.bersihkanError()
            },
            onTutup = { dialogPelanggan = false },
            idTerpilih = viewModel.pelangganId.toIntOrNull(),
            pesanKosong = "Belum ada pelanggan. Tambahkan pelanggan terlebih dahulu."
        )
    }

    if (dialogUnit) {
        DialogPilih(
            judul = "Pilih Unit Alat",
            opsi = viewModel.unitList.map {
                val sisa = viewModel.stokTersedia(it.id)
                OpsiPilih(
                    id = it.id,
                    label = it.nama,
                    keterangan = if (sisa > 0) "Sisa $sisa unit · ${formatRupiah(it.hargaSewa)} / hari"
                    else "Stok habis · ${formatRupiah(it.hargaSewa)} / hari",
                    aktif = sisa > 0 || it.id == viewModel.unitId.toIntOrNull()
                )
            },
            onPilih = { opsi ->
                viewModel.unitId = opsi.id.toString()
                val sisa = viewModel.stokTersedia(opsi.id)
                if (jumlahInt < 1) viewModel.jumlah = "1"
                else if (sisa in 1 until jumlahInt) viewModel.jumlah = sisa.toString()
                errUnit = null
                errJumlah = null
                dialogUnit = false
                viewModel.bersihkanError()
            },
            onTutup = { dialogUnit = false },
            idTerpilih = viewModel.unitId.toIntOrNull(),
            pesanKosong = "Belum ada unit alat. Tambahkan unit alat terlebih dahulu."
        )
    }
}
