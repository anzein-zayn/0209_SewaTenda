package com.sewatenda.uicontroller.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.window.DialogProperties
import com.sewatenda.ui.theme.Garis
import com.sewatenda.ui.theme.HijauUtama
import com.sewatenda.ui.theme.Lembek
import com.sewatenda.ui.theme.Merah
import com.sewatenda.ui.theme.Putih
import com.sewatenda.ui.theme.Tinta
import com.sewatenda.util.awalHariIniUtcMillis
import com.sewatenda.util.formatTanggalPendek
import com.sewatenda.util.tahunIni
import com.sewatenda.util.tanggalKeUtcMillis
import com.sewatenda.util.utcMillisKeTanggal

/**
 * Isian tanggal bergaya prototipe: kotak putih radius 12dp, tanggal ditampilkan
 * sebagai "18 Nov 2026", dan date picker Material 3 saat diketuk.
 * Nilai yang disimpan tetap ISO YYYY-MM-DD agar sesuai kontrak REST API.
 *
 * @param hanyaMasaDepan true = hanya hari ini dan seterusnya (tanggal sewa / rencana kembali).
 * @param ringkas true = versi kecil untuk baris filter (daftar transaksi & laporan).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IsianTanggal(
    nilai: String,
    onPilih: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Pilih tanggal",
    error: String? = null,
    hanyaMasaDepan: Boolean = false,
    ringkas: Boolean = false,
    label: String? = null,
    ikon: String = "📅"
) {
    var tampil by remember { mutableStateOf(false) }
    val bentuk = RoundedCornerShape(12.dp)
    val tinggi = if (ringkas) 38.dp else 48.dp

    Column(modifier = modifier.fillMaxWidth()) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                color = Tinta,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = tinggi)
                .clip(bentuk)
                .background(Putih)
                .border(1.dp, if (error != null) Merah else Garis, bentuk)
                .clickable { tampil = true }
                .padding(horizontal = if (ringkas) 10.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (nilai.isBlank()) placeholder else formatTanggalPendek(nilai),
                color = if (nilai.isBlank()) Lembek else Tinta,
                fontSize = if (ringkas) 10.sp else 13.sp,
                fontWeight = if (nilai.isBlank()) FontWeight.Normal else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(6.dp))
            Text(ikon, fontSize = if (ringkas) 10.sp else 12.sp, color = Lembek)
        }
        if (!error.isNullOrBlank()) {
            Text(
                text = error,
                color = Merah,
                fontSize = 10.sp,
                lineHeight = 14.sp,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
        }
    }

    if (tampil) {
        val awalHariIni = remember { awalHariIniUtcMillis() }
        val batasTahun = remember { tahunIni() }
        val batasTanggal = remember(hanyaMasaDepan, awalHariIni, batasTahun) {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    if (hanyaMasaDepan) utcTimeMillis >= awalHariIni else true

                override fun isSelectableYear(year: Int): Boolean =
                    if (hanyaMasaDepan) year >= batasTahun else true
            }
        }
        val state = rememberDatePickerState(
            initialSelectedDateMillis = tanggalKeUtcMillis(nilai)
                ?: if (hanyaMasaDepan) awalHariIni else null,
            selectableDates = batasTanggal
        )
        DatePickerDialog(
            onDismissRequest = { tampil = false },
            properties = DialogProperties(usePlatformDefaultWidth = true),
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { onPilih(utcMillisKeTanggal(it)) }
                        tampil = false
                    }
                ) {
                    Text("Pilih", color = HijauUtama, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { tampil = false }) {
                    Text("Batal", color = Lembek)
                }
            }
        ) {
            DatePicker(
                state = state,
                title = {
                    Text(
                        text = label?.let { "Pilih $it" } ?: "Pilih tanggal",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Tinta,
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp, bottom = 4.dp)
                    )
                },
                showModeToggle = false
            )
        }
    }
}

/** Versi ringkas (38dp) untuk baris filter. */
@Composable
fun DatePickerRingkas(
    nilai: String,
    onPilih: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Pilih tanggal",
    error: String? = null,
    hanyaMasaDepan: Boolean = false
) = IsianTanggal(
    nilai = nilai,
    onPilih = onPilih,
    modifier = modifier,
    placeholder = placeholder,
    error = error,
    hanyaMasaDepan = hanyaMasaDepan,
    ringkas = true
)

/** Alias kompatibilitas untuk pemanggilan lama. */
@Composable
fun DatePickerField(
    label: String,
    nilai: String,
    onPilih: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    hanyaMasaDepan: Boolean = false
) = IsianTanggal(
    nilai = nilai,
    onPilih = onPilih,
    modifier = modifier,
    placeholder = "Pilih tanggal",
    error = error,
    hanyaMasaDepan = hanyaMasaDepan,
    label = label
)
