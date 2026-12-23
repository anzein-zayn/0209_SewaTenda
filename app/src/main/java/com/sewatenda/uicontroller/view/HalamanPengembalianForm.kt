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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sewatenda.ui.theme.Amber
import com.sewatenda.ui.theme.Coklat
import com.sewatenda.ui.theme.CoklatGaris
import com.sewatenda.ui.theme.CoklatMuda
import com.sewatenda.ui.theme.Garis
import com.sewatenda.ui.theme.Krem
import com.sewatenda.ui.theme.Lembek
import com.sewatenda.ui.theme.Merah
import com.sewatenda.ui.theme.Tinta
import com.sewatenda.uicontroller.viewmodel.PengembalianEditViewModel
import com.sewatenda.uicontroller.viewmodel.PengembalianEntryViewModel
import com.sewatenda.uicontroller.viewmodel.PengembalianFormVm
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusForm
import com.sewatenda.util.Validasi
import com.sewatenda.util.formatRupiah
import com.sewatenda.util.formatTanggalPendek

@Composable
fun HalamanPengembalianEntry(
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PengembalianEntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LayarFormPengembalian(viewModel = viewModel, kembali = kembali, modifier = modifier)
}

@Composable
fun HalamanPengembalianEdit(
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PengembalianEditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LayarFormPengembalian(viewModel = viewModel, kembali = kembali, modifier = modifier)
}

@Composable
private fun LayarFormPengembalian(
    viewModel: PengembalianFormVm,
    kembali: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) { viewModel.load() }

    var errTransaksi by remember { mutableStateOf<String?>(null) }
    var errTanggal by remember { mutableStateOf<String?>(null) }
    var dialogTransaksi by remember { mutableStateOf(false) }

    val modeEdit = viewModel.modeEdit
    val judul = if (modeEdit) "Ubah Pengembalian" else "Catat Pengembalian"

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

    val trx = viewModel.transaksiTerpilih
    val tidakAdaTransaksi = !modeEdit && trx == null && viewModel.transaksiList.isEmpty()

    fun cobaSimpan() {
        errTransaksi = if (viewModel.transaksiId.toIntOrNull() == null) "Transaksi wajib dipilih" else null
        errTanggal = Validasi.tanggalWajib(viewModel.tanggalAktual, "Tanggal aktual kembali")
        if (errTransaksi == null && errTanggal == null && trx != null) {
            viewModel.simpan { kembali() }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Krem)
            .imePadding()
    ) {
        HeaderHalaman(judul = judul, kembali = kembali)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 20.dp)
        ) {
            // Kartu transaksi terpilih.
            KartuPutih(
                radius = 18,
                padding = 0,
                onClick = if (!modeEdit) ({ dialogTransaksi = true }) else null
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "TRANSAKSI",
                                color = Lembek,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = trx?.let { kodeTransaksi(it.id) } ?: "Pilih transaksi",
                                color = Tinta,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (trx != null) {
                            val badge = warnaBadgeStatus(trx.status)
                            BadgePil(
                                teks = labelStatus(trx.status),
                                warnaTeks = badge.teks,
                                warnaBg = badge.bg,
                                paddingH = 14,
                                modifier = Modifier
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (trx != null) {
                            "${trx.pelanggan?.nama.orEmpty().ifBlank { "-" }} · " +
                                "${trx.unit?.nama.orEmpty().ifBlank { "-" }} × ${trx.jumlah} unit"
                        } else {
                            if (modeEdit) "Data transaksi tidak tersedia." else "Ketuk untuk memilih transaksi."
                        },
                        color = Lembek,
                        fontSize = 10.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(12.dp))
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Garis))
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Rencana kembali",
                            color = Lembek,
                            fontSize = 9.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = formatTanggalPendek(viewModel.tanggalKembaliRencana()),
                            color = Tinta,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            if (errTransaksi != null) {
                Text(
                    text = errTransaksi.orEmpty(),
                    color = Merah,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                )
            }
            Spacer(Modifier.height(18.dp))

            if (tidakAdaTransaksi) {
                InfoBox("Tidak ada transaksi aktif yang bisa dikembalikan. Buat transaksi penyewaan terlebih dahulu.")
                Spacer(Modifier.height(16.dp))
            } else {
                LabelField("Tanggal Aktual Kembali", wajib = true)
                Spacer(Modifier.height(6.dp))
                IsianTanggal(
                    nilai = viewModel.tanggalAktual,
                    onPilih = {
                        viewModel.tanggalAktual = it
                        errTanggal = null
                        viewModel.bersihkanError()
                    },
                    error = errTanggal
                )
                Spacer(Modifier.height(18.dp))

                // Kotak perhitungan denda otomatis.
                val telat = viewModel.terlambatHari()
                val denda = viewModel.denda()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CoklatMuda)
                        .border(1.dp, CoklatGaris, RoundedCornerShape(16.dp))
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Column {
                        Text(
                            text = "PERHITUNGAN OTOMATIS",
                            color = Amber,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (telat > 0) {
                                val tarifHari = if (telat > 0) denda / telat else 0.0
                                "Terlambat $telat hari × ${formatRupiah(tarifHari)} / hari"
                            } else {
                                "Tidak terlambat — tidak ada denda."
                            },
                            color = Coklat,
                            fontSize = 10.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        Box(Modifier.fillMaxWidth().height(1.dp).background(CoklatGaris))
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total Denda",
                                color = Tinta,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = formatRupiah(denda),
                                color = Amber,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))

                LabelField("Status Denda")
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PilihanChip(
                        teks = "Belum Bayar",
                        terpilih = viewModel.statusDenda == "belum_bayar",
                        onClick = { viewModel.statusDenda = "belum_bayar" },
                        warnaTerpilih = Amber
                    )
                    PilihanChip(
                        teks = "Lunas",
                        terpilih = viewModel.statusDenda == "lunas",
                        onClick = { viewModel.statusDenda = "lunas" }
                    )
                }
                Spacer(Modifier.height(20.dp))

                LabelField("Catatan")
                Spacer(Modifier.height(6.dp))
                IsianTeks(
                    nilai = viewModel.catatan,
                    onNilai = {
                        viewModel.catatan = it
                        viewModel.bersihkanError()
                    },
                    placeholder = "Carrier dikembalikan lengkap, ada sedikit lumpur.",
                    singleLine = false,
                    minLines = 2,
                    tinggiMin = 72,
                    maxLength = 200
                )
                Spacer(Modifier.height(24.dp))
            }
        }

        TombolBawah(
            teks = if (modeEdit) "Simpan Perubahan" else "Simpan Pengembalian",
            onClick = { cobaSimpan() },
            aktif = !tidakAdaTransaksi,
            memuat = viewModel.status is StatusForm.Loading,
            pesanError = (viewModel.status as? StatusForm.Error)?.message
        )
    }

    if (dialogTransaksi) {
        DialogPilih(
            judul = "Pilih Transaksi Aktif",
            opsi = viewModel.transaksiList.map {
                OpsiPilih(
                    id = it.id,
                    label = "${it.pelanggan?.nama.orEmpty().ifBlank { "-" }} · ${it.unit?.nama.orEmpty().ifBlank { "-" }}",
                    keterangan = "Rencana kembali ${formatTanggalPendek(it.tanggalRencanaKembali)} · ${labelStatus(it.status)}"
                )
            },
            onPilih = { opsi ->
                val dipilih = viewModel.transaksiList.firstOrNull { it.id == opsi.id }
                if (dipilih != null) {
                    viewModel.pilihTransaksi(dipilih)
                    errTransaksi = null
                    viewModel.bersihkanError()
                }
                dialogTransaksi = false
            },
            onTutup = { dialogTransaksi = false },
            idTerpilih = viewModel.transaksiId.toIntOrNull(),
            pesanKosong = "Tidak ada transaksi aktif."
        )
    }
}
