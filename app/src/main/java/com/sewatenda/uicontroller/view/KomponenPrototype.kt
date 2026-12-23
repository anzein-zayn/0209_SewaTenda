package com.sewatenda.uicontroller.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.sewatenda.ui.theme.Amber
import com.sewatenda.ui.theme.Coklat
import com.sewatenda.ui.theme.CoklatMuda
import com.sewatenda.ui.theme.Garis
import com.sewatenda.ui.theme.HijauLembut
import com.sewatenda.ui.theme.HijauMuda
import com.sewatenda.ui.theme.HijauUtama
import com.sewatenda.ui.theme.Lembek
import com.sewatenda.ui.theme.Merah
import com.sewatenda.ui.theme.Putih
import com.sewatenda.ui.theme.Tinta

// =====================================================================
//  Komponen bersama bergaya prototipe SewaTenda (390x844)
// =====================================================================

/** Header putih 64dp + garis bawah 1dp, chevron kembali, judul, aksi opsional. */
@Composable
fun HeaderHalaman(
    judul: String,
    modifier: Modifier = Modifier,
    kembali: (() -> Unit)? = null,
    aksi: String? = null,
    onAksi: (() -> Unit)? = null,
    aksiKotak: Boolean = false,
    onAksiKotak: (() -> Unit)? = null,
    warnaAksi: Color = HijauUtama
) {
    Column(modifier = modifier.fillMaxWidth().background(Putih).statusBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(64.dp).padding(start = 12.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (kembali != null) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { kembali() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("‹", color = HijauUtama, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(4.dp))
            } else {
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = judul,
                color = Tinta,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (aksi != null && onAksi != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onAksi() }
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Text(aksi, color = warnaAksi, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
            if (aksiKotak && onAksiKotak != null) {
                Box(
                    modifier = Modifier
                        .width(54.dp)
                        .height(30.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(HijauMuda)
                        .clickable { onAksiKotak() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("＋", color = HijauUtama, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Garis))
    }
}

/** Kolom pencarian putih dengan ikon kaca pembesar. */
@Composable
fun KolomCari(
    nilai: String,
    onNilai: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    ringkas: Boolean = false
) {
    val tinggi = if (ringkas) 40.dp else 46.dp
    val bentuk = RoundedCornerShape(if (ringkas) 12.dp else 14.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(tinggi)
            .clip(bentuk)
            .background(Putih)
            .border(1.dp, Garis, bentuk)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("🔍", fontSize = if (ringkas) 12.sp else 14.sp, color = Lembek)
        BasicTextField(
            value = nilai,
            onValueChange = onNilai,
            singleLine = true,
            modifier = Modifier.weight(1f),
            textStyle = TextStyle(
                color = Tinta,
                fontSize = if (ringkas) 11.sp else 12.sp,
                fontWeight = FontWeight.Medium
            ),
            cursorBrush = SolidColor(HijauUtama),
            decorationBox = { dalam ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (nilai.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = Lembek,
                            fontSize = if (ringkas) 11.sp else 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    dalam()
                }
            }
        )
    }
}

/** Chip filter pill 30dp; terpilih = hijau penuh. */
@Composable
fun ChipFilter(
    teks: String,
    terpilih: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bentuk = RoundedCornerShape(15.dp)
    Box(
        modifier = modifier
            .height(30.dp)
            .clip(bentuk)
            .background(if (terpilih) HijauUtama else Putih)
            .then(if (terpilih) Modifier else Modifier.border(1.dp, Garis, bentuk))
            .clickable { onClick() }
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = teks,
            color = if (terpilih) Putih else Lembek,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

/** Badge pill kecil (status, jumlah unit, kondisi). */
@Composable
fun BadgePil(
    teks: String,
    warnaTeks: Color,
    warnaBg: Color,
    modifier: Modifier = Modifier,
    paddingH: Int = 10,
    paddingV: Int = 4,
    radius: Int = 11,
    fontSize: Int = 9
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(radius.dp))
            .background(warnaBg)
            .padding(horizontal = paddingH.dp, vertical = paddingV.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = teks,
            color = warnaTeks,
            fontSize = fontSize.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

/** Kotak ikon/emoji dengan latar hijau muda. */
@Composable
fun KotakIkon(
    emoji: String,
    modifier: Modifier = Modifier,
    ukuran: Int = 44,
    radius: Int = 12,
    bg: Color = HijauMuda,
    fontSize: Int = 18
) {
    Box(
        modifier = modifier
            .size(ukuran.dp)
            .clip(RoundedCornerShape(radius.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Text(emoji, fontSize = fontSize.sp, color = HijauUtama)
    }
}

/** Kartu putih datar radius 18dp. */
@Composable
fun KartuPutih(
    modifier: Modifier = Modifier,
    radius: Int = 18,
    padding: Int = 16,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val bentuk = RoundedCornerShape(radius.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(bentuk)
            .background(Putih)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(padding.dp),
        content = content
    )
}

/** Kotak informasi hijau muda. */
@Composable
fun InfoBox(teks: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(HijauMuda)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text("ℹ️", fontSize = 13.sp)
        Spacer(Modifier.width(12.dp))
        Text(
            text = teks,
            color = HijauUtama,
            fontSize = 10.sp,
            lineHeight = 15.sp,
            modifier = Modifier.weight(1f)
        )
    }
}

/** Tombol utama lengket di bagian bawah layar + pesan error opsional. */
@Composable
fun TombolBawah(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    aktif: Boolean = true,
    memuat: Boolean = false,
    pesanError: String? = null,
    teksKedua: String? = null,
    onKedua: (() -> Unit)? = null
) {
    Column(modifier = modifier.fillMaxWidth().background(Putih).navigationBarsPadding()) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Garis))
        Column(modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 14.dp, bottom = 20.dp)) {
            if (!pesanError.isNullOrBlank()) {
                Text(
                    text = pesanError,
                    color = Merah,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
            }
            TombolPenuh(
                teks = teks,
                onClick = onClick,
                aktif = aktif && !memuat,
                memuat = memuat,
                tinggi = 52
            )
            if (teksKedua != null && onKedua != null) {
                Spacer(Modifier.height(8.dp))
                TombolPenuh(
                    teks = teksKedua,
                    onClick = onKedua,
                    warnaBg = Putih,
                    warnaTeks = Lembek,
                    warnaGaris = Garis,
                    border = true,
                    tinggi = 44
                )
            }
        }
    }
}

@Composable
fun JudulSeksi(teks: String, modifier: Modifier = Modifier) {
    Text(
        text = teks.uppercase(),
        color = Lembek,
        fontSize = 9.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.6.sp,
        modifier = modifier
    )
}

@Composable
fun LabelField(teks: String, wajib: Boolean = false, modifier: Modifier = Modifier) {
    Text(
        text = if (wajib) "$teks *" else teks,
        color = Tinta,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
    )
}

/** Isian teks bergaya prototipe (putih/hijau muda, radius 12dp). */
@Composable
fun IsianTeks(
    nilai: String,
    onNilai: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    tinggiMin: Int = 48,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    leading: String? = null,
    trailing: String? = null,
    onTrailingClick: (() -> Unit)? = null,
    error: String? = null,
    teksTebal: Boolean = false,
    bg: Color = Putih,
    tampilGaris: Boolean = true,
    readOnly: Boolean = false,
    maxLength: Int? = null,
    ukuranTeks: Int = 13
) {
    val bentuk = RoundedCornerShape(12.dp)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = tinggiMin.dp)
                .clip(bentuk)
                .background(bg)
                .then(
                    if (tampilGaris) Modifier.border(1.dp, if (error != null) Merah else Garis, bentuk)
                    else Modifier
                )
                .padding(horizontal = 14.dp, vertical = if (singleLine) 0.dp else 12.dp),
            verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (leading != null) {
                Text(leading, color = Lembek, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            BasicTextField(
                value = nilai,
                onValueChange = { baru -> onNilai(if (maxLength != null) baru.take(maxLength) else baru) },
                modifier = Modifier.weight(1f),
                enabled = !readOnly,
                readOnly = readOnly,
                singleLine = singleLine,
                minLines = if (singleLine) 1 else minLines,
                textStyle = TextStyle(
                    color = Tinta,
                    fontSize = (if (singleLine) ukuranTeks else 12).sp,
                    fontWeight = if (teksTebal) FontWeight.Bold else FontWeight.Medium,
                    lineHeight = if (singleLine) (ukuranTeks + 6).sp else 18.sp
                ),
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                visualTransformation = visualTransformation,
                cursorBrush = SolidColor(HijauUtama),
                decorationBox = { dalam ->
                    Box(
                        modifier = if (singleLine) Modifier else Modifier.fillMaxWidth(),
                        contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
                    ) {
                        if (nilai.isEmpty()) {
                            Text(
                                text = placeholder,
                                color = Lembek,
                                fontSize = (if (singleLine) ukuranTeks else 12).sp,
                                fontWeight = FontWeight.Normal,
                                lineHeight = if (singleLine) (ukuranTeks + 6).sp else 18.sp
                            )
                        }
                        dalam()
                    }
                }
            )
            if (trailing != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .then(if (onTrailingClick != null) Modifier.clickable { onTrailingClick() } else Modifier)
                        .padding(horizontal = 2.dp, vertical = 4.dp)
                ) {
                    Text(trailing, color = Lembek, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }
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
}

/** Isian pilih (dropdown) yang membuka dialog pilihan. */
@Composable
fun IsianPilih(
    nilai: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Pilih",
    error: String? = null,
    aktif: Boolean = true
) {
    val bentuk = RoundedCornerShape(12.dp)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(bentuk)
                .background(Putih)
                .border(1.dp, if (error != null) Merah else Garis, bentuk)
                .clickable(enabled = aktif) { onClick() }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = nilai.ifBlank { placeholder },
                color = if (nilai.isBlank()) Lembek else Tinta,
                fontSize = 13.sp,
                fontWeight = if (nilai.isBlank()) FontWeight.Normal else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Text("▾", color = Lembek, fontSize = 14.sp)
        }
        if (!error.isNullOrBlank()) {
            Text(
                text = error,
                color = Merah,
                fontSize = 10.sp,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
        }
    }
}

/** Isian stepper − [angka] + (140x52). */
@Composable
fun IsianStepper(
    nilai: String,
    onNilai: (String) -> Unit,
    modifier: Modifier = Modifier,
    min: Int = 1,
    max: Int? = null
) {
    val angka = nilai.toIntOrNull() ?: 0
    val bentuk = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .width(140.dp)
            .height(52.dp)
            .clip(bentuk)
            .background(Putih)
            .border(1.dp, Garis, bentuk),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(enabled = angka > min) {
                    val baru = (angka - 1).coerceAtLeast(min)
                    onNilai(baru.toString())
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                "−",
                color = if (angka > min) HijauUtama else Lembek.copy(alpha = 0.4f),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Text(angka.toString(), color = Tinta, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(enabled = max == null || angka < max) {
                    val baru = angka + 1
                    if (max == null || baru <= max) onNilai(baru.toString())
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                "+",
                color = if (max == null || angka < max) HijauUtama else Lembek.copy(alpha = 0.4f),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/** Sakelar aktif/nonaktif 54x30. */
@Composable
fun ToggleAktif(
    aktif: Boolean,
    onUbah: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val bentuk = RoundedCornerShape(15.dp)
    Box(
        modifier = modifier
            .width(54.dp)
            .height(30.dp)
            .clip(bentuk)
            .background(if (aktif) HijauUtama else Garis)
            .clickable { onUbah(!aktif) }
            .padding(4.dp),
        contentAlignment = if (aktif) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(Modifier.size(22.dp).clip(CircleShape).background(Putih))
    }
}

/** Chip pilihan (kondisi, status denda) tinggi 36dp. */
@Composable
fun PilihanChip(
    teks: String,
    terpilih: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    warnaTerpilih: Color = HijauUtama
) {
    val bentuk = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .height(36.dp)
            .clip(bentuk)
            .background(if (terpilih) warnaTerpilih else Putih)
            .then(if (terpilih) Modifier else Modifier.border(1.dp, Garis, bentuk))
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = teks,
            color = if (terpilih) Putih else Lembek,
            fontSize = 11.sp,
            fontWeight = if (terpilih) FontWeight.Bold else FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

/** Tile pilihan ikon 56x56. */
@Composable
fun TileIkon(
    emoji: String,
    terpilih: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bentuk = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .size(56.dp)
            .clip(bentuk)
            .background(if (terpilih) HijauMuda else Putih)
            .border(1.dp, if (terpilih) HijauUtama else Garis, bentuk)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(emoji, fontSize = 20.sp, color = HijauUtama)
    }
}

/** Baris label-nilai pada kartu detail. */
@Composable
fun BarisDetail(
    label: String,
    nilai: String,
    modifier: Modifier = Modifier,
    warnaNilai: Color = Tinta,
    tebalNilai: Boolean = true,
    fontSize: Int = 10
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 3.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            color = Lembek,
            fontSize = fontSize.sp,
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = nilai,
            color = warnaNilai,
            fontSize = fontSize.sp,
            fontWeight = if (tebalNilai) FontWeight.SemiBold else FontWeight.Normal,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.58f)
        )
    }
}

/** Tombol kecil (38dp) untuk aksi di dalam kartu. */
@Composable
fun TombolKecil(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    warnaBg: Color = HijauUtama,
    warnaTeks: Color = Putih,
    tinggi: Int = 38,
    radius: Int = 12,
    border: Boolean = false,
    warnaGaris: Color = Garis,
    aktif: Boolean = true
) {
    val bentuk = RoundedCornerShape(radius.dp)
    Box(
        modifier = modifier
            .height(tinggi.dp)
            .clip(bentuk)
            .background(warnaBg)
            .then(if (border) Modifier.border(1.dp, warnaGaris, bentuk) else Modifier)
            .clickable(enabled = aktif) { onClick() }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = teks,
            color = if (aktif) warnaTeks else warnaTeks.copy(alpha = 0.45f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

/** Tombol penuh lebar 100%. */
@Composable
fun TombolPenuh(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    warnaBg: Color = HijauUtama,
    warnaTeks: Color = Putih,
    tinggi: Int = 50,
    radius: Int = 14,
    border: Boolean = false,
    warnaGaris: Color = Garis,
    aktif: Boolean = true,
    memuat: Boolean = false
) {
    val bentuk = RoundedCornerShape(radius.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(tinggi.dp)
            .clip(bentuk)
            .background(if (aktif) warnaBg else warnaBg.copy(alpha = 0.45f))
            .then(if (border) Modifier.border(1.dp, warnaGaris, bentuk) else Modifier)
            .clickable(enabled = aktif) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (memuat) "Memproses…" else teks,
            color = warnaTeks,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// =====================================================================
//  Dialog overlay (hapus, konfirmasi, info, pilih)
// =====================================================================

@Composable
private fun BingkaiDialog(
    onTutup: () -> Unit,
    isi: @Composable ColumnScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onTutup,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onTutup() },
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .width(310.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Putih)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { }
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                content = isi
            )
        }
    }
}

@Composable
fun DialogHapus(
    judul: String,
    pesan: String,
    onKonfirmasi: () -> Unit,
    onBatal: () -> Unit,
    teksKonfirmasi: String = "Ya, Hapus",
    emoji: String = "🗑️"
) {
    DialogKonfirmasi(
        judul = judul,
        pesan = pesan,
        onKonfirmasi = onKonfirmasi,
        onBatal = onBatal,
        teksKonfirmasi = teksKonfirmasi,
        emoji = emoji,
        warnaTombol = Merah
    )
}

@Composable
fun DialogKonfirmasi(
    judul: String,
    pesan: String,
    onKonfirmasi: () -> Unit,
    onBatal: () -> Unit,
    teksKonfirmasi: String = "Ya, Lanjutkan",
    emoji: String = "🗑️",
    warnaTombol: Color = Merah,
    teksBatal: String = "Batal"
) {
    BingkaiDialog(onTutup = onBatal) {
        Box(
            modifier = Modifier.size(56.dp).clip(CircleShape).background(CoklatMuda),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 20.sp, color = Merah)
        }
        Spacer(Modifier.height(16.dp))
        Text(judul, color = Tinta, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(pesan, color = Lembek, fontSize = 10.sp, lineHeight = 15.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(22.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .weight(0.8f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Putih)
                    .border(1.dp, Garis, RoundedCornerShape(12.dp))
                    .clickable { onBatal() },
                contentAlignment = Alignment.Center
            ) {
                Text(teksBatal, color = Lembek, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(warnaTombol)
                    .clickable { onKonfirmasi() },
                contentAlignment = Alignment.Center
            ) {
                Text(teksKonfirmasi, color = Putih, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun DialogInfo(
    judul: String,
    pesan: String,
    onTutup: () -> Unit,
    emoji: String = "ℹ️",
    teksTutup: String = "Mengerti"
) {
    BingkaiDialog(onTutup = onTutup) {
        Box(
            modifier = Modifier.size(56.dp).clip(CircleShape).background(HijauMuda),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 20.sp)
        }
        Spacer(Modifier.height(16.dp))
        Text(judul, color = Tinta, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(pesan, color = Lembek, fontSize = 11.sp, lineHeight = 17.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(22.dp))
        TombolPenuh(teks = teksTutup, onClick = onTutup, tinggi = 44, radius = 12)
    }
}

data class OpsiPilih(
    val id: Int,
    val label: String,
    val keterangan: String? = null,
    val aktif: Boolean = true
)

@Composable
fun DialogPilih(
    judul: String,
    opsi: List<OpsiPilih>,
    onPilih: (OpsiPilih) -> Unit,
    onTutup: () -> Unit,
    idTerpilih: Int? = null,
    pesanKosong: String = "Belum ada pilihan."
) {
    BingkaiDialog(onTutup = onTutup) {
        Text(judul, color = Tinta, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(14.dp))
        if (opsi.isEmpty()) {
            Text(pesanKosong, color = Lembek, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 16.dp))
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                opsi.forEach { item ->
                    val terpilih = item.id == idTerpilih
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (terpilih) HijauMuda else Putih)
                            .border(1.dp, if (terpilih) HijauUtama.copy(alpha = 0.35f) else Garis, RoundedCornerShape(12.dp))
                            .clickable(enabled = item.aktif) { onPilih(item) }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.label,
                                color = if (item.aktif) Tinta else Lembek.copy(alpha = 0.55f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!item.keterangan.isNullOrBlank()) {
                                Spacer(Modifier.height(2.dp))
                                Text(item.keterangan, color = Lembek, fontSize = 9.sp)
                            }
                        }
                        if (terpilih) {
                            Spacer(Modifier.width(8.dp))
                            Text("✓", color = HijauUtama, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        TombolPenuh(
            teks = "Batal",
            onClick = onTutup,
            warnaBg = Putih,
            warnaTeks = Lembek,
            border = true,
            tinggi = 42,
            radius = 12
        )
    }
}

/** Menjalankan blok setiap kali layar kembali aktif (ON_RESUME). */
@Composable
fun SaatLanjut(blok: () -> Unit) {
    val pemilik = LocalLifecycleOwner.current
    val terbaru by rememberUpdatedState(blok)
    DisposableEffect(pemilik) {
        val pengamat = LifecycleEventObserver { _, peristiwa ->
            if (peristiwa == Lifecycle.Event.ON_RESUME) terbaru()
        }
        pemilik.lifecycle.addObserver(pengamat)
        // Saat pertama kali tampil, layar sudah dalam keadaan RESUMED sehingga
        // ON_RESUME tidak terkirim lagi; panggil sekali di sini.
        if (pemilik.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) terbaru()
        onDispose { pemilik.lifecycle.removeObserver(pengamat) }
    }
}

// =====================================================================
//  Pemetaan label, warna, dan emoji
// =====================================================================

data class WarnaBadge(val bg: Color, val teks: Color)

fun inisialNama(nama: String): String =
    nama.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"

fun kodeTransaksi(id: Int): String = "TRX-" + id.toString().padStart(6, '0')

fun emojiKategori(nama: String, ikon: String? = null): String {
    when (ikon?.lowercase()) {
        "tent", "tenda" -> return "⛺"
        "backpack", "carrier", "tas" -> return "🎒"
        "sleep", "sleeping", "sleeping_bag" -> return "🛌"
        "mat", "matras" -> return "🧘"
    }
    val n = nama.lowercase()
    return when {
        "tenda" in n || "flysheet" in n || "tarp" in n -> "⛺"
        "carrier" in n || "tas" in n || "ransel" in n -> "🎒"
        "sleeping" in n -> "🛌"
        "matras" in n -> "🧘"
        "lampu" in n || "headlamp" in n || "lentera" in n -> "🔦"
        "kompor" in n || "masak" in n -> "🔥"
        "kursi" in n || "meja" in n -> "🪑"
        else -> "📦"
    }
}

fun emojiUnit(nama: String, kategori: String? = null): String {
    val dariNama = emojiKategori(nama, null)
    if (dariNama != "📦") return dariNama
    return emojiKategori(kategori.orEmpty(), null)
}

fun labelStatus(status: String): String = when (status) {
    "disewa" -> "Disewa"
    "terlambat" -> "Terlambat"
    "dikembalikan" -> "Kembali"
    else -> status.replaceFirstChar { it.uppercase() }
}

fun labelStatusPanjang(status: String): String = when (status) {
    "disewa" -> "Sedang disewa"
    "terlambat" -> "Terlambat"
    "dikembalikan" -> "Sudah kembali"
    else -> status.replaceFirstChar { it.uppercase() }
}

fun warnaBadgeStatus(status: String): WarnaBadge = when (status) {
    "terlambat" -> WarnaBadge(CoklatMuda, Merah)
    "dikembalikan" -> WarnaBadge(CoklatMuda, Coklat)
    else -> WarnaBadge(HijauMuda, HijauUtama)
}

fun labelKondisi(kondisi: String): String = when (kondisi) {
    "baik" -> "Baik"
    "rusak_ringan" -> "Rusak Ringan"
    "rusak_berat" -> "Rusak Berat"
    else -> kondisi.replaceFirstChar { it.uppercase() }
}

fun warnaKondisi(kondisi: String): Color = if (kondisi == "baik") HijauUtama else Merah

fun labelStatusDenda(statusDenda: String): String = when (statusDenda) {
    "lunas" -> "Lunas"
    "belum_bayar" -> "Belum Bayar"
    else -> statusDenda.replaceFirstChar { it.uppercase() }
}

fun labelPengembalian(denda: Double, statusDenda: String): String = when {
    denda <= 0.0 -> "Tepat Waktu"
    statusDenda == "lunas" -> "Lunas"
    else -> "Belum Bayar"
}

fun badgePengembalian(denda: Double, statusDenda: String): WarnaBadge = when {
    denda <= 0.0 -> WarnaBadge(HijauMuda, HijauUtama)
    statusDenda == "lunas" -> WarnaBadge(HijauMuda, HijauUtama)
    else -> WarnaBadge(CoklatMuda, Merah)
}
