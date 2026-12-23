package com.sewatenda.uicontroller.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sewatenda.ui.theme.Garis
import com.sewatenda.ui.theme.HijauGelap
import com.sewatenda.ui.theme.HijauLembut
import com.sewatenda.ui.theme.HijauMuda
import com.sewatenda.ui.theme.HijauUtama
import com.sewatenda.ui.theme.Krem
import com.sewatenda.ui.theme.Lembek
import com.sewatenda.ui.theme.Merah
import com.sewatenda.ui.theme.Putih
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.RegisterViewModel
import com.sewatenda.uicontroller.viewmodel.StatusLogin
import com.sewatenda.util.Validasi
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding

@Composable
fun HalamanRegister(
    keLogin: () -> Unit,
    onDaftarBerhasil: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var errNama by remember { mutableStateOf<String?>(null) }
    var errEmail by remember { mutableStateOf<String?>(null) }
    var errPassword by remember { mutableStateOf<String?>(null) }
    var errKonfirmasi by remember { mutableStateOf<String?>(null) }
    var errSyarat by remember { mutableStateOf<String?>(null) }
    var setuju by remember { mutableStateOf(false) }
    var tampilPassword by remember { mutableStateOf(false) }
    val keyboard = LocalSoftwareKeyboardController.current

    val memuat = viewModel.status is StatusLogin.Loading
    val pesanApi = (viewModel.status as? StatusLogin.Error)?.message

    fun cobaDaftar() {
        errNama = Validasi.hurufWajib(viewModel.nama, "Nama lengkap")
        errEmail = Validasi.emailWajib(viewModel.email)
        errPassword = Validasi.passwordWajib(viewModel.password)
        errKonfirmasi = Validasi.konfirmasi(viewModel.password, viewModel.konfirmasi)
            ?: Validasi.wajib(viewModel.konfirmasi, "Konfirmasi password")
        errSyarat = if (setuju) null else "Anda harus menyetujui Syarat & Ketentuan"
        if (errNama == null && errEmail == null && errPassword == null &&
            errKonfirmasi == null && errSyarat == null
        ) {
            keyboard?.hide()
            viewModel.daftar(onDaftarBerhasil)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Krem)
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(214.dp)
                .clip(RoundedCornerShape(bottomStart = 44.dp, bottomEnd = 44.dp))
                .background(HijauUtama)
        ) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 0.dp, end = 0.dp)
                    .size(150.dp)
                    .clip(RoundedCornerShape(75.dp))
                    .background(HijauGelap.copy(alpha = 0.45f))
            )
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .size(120.dp)
                    .clip(RoundedCornerShape(60.dp))
                    .background(HijauGelap.copy(alpha = 0.30f))
            )
            Column(modifier = Modifier.statusBarsPadding().padding(horizontal = 24.dp)) {
                Spacer(Modifier.height(22.dp))
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Putih.copy(alpha = 0.18f))
                        .clickable { keLogin() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("‹", color = Putih, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(18.dp))
                Text("Buat Akun", color = Putih, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("Daftar untuk mulai mengelola penyewaan", color = HijauLembut, fontSize = 12.sp)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(222.dp))
            KartuPutih(
                modifier = Modifier.padding(horizontal = 24.dp),
                radius = 24,
                padding = 24
            ) {
                Text("Nama Lengkap", color = Lembek, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                IsianTeks(
                    nilai = viewModel.nama,
                    onNilai = {
                        viewModel.nama = Validasi.saringHuruf(it)
                        errNama = null
                    },
                    placeholder = "Nama lengkap Anda",
                    bg = HijauMuda,
                    tampilGaris = false,
                    error = errNama
                )
                Spacer(Modifier.height(14.dp))
                Text("Email", color = Lembek, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                IsianTeks(
                    nilai = viewModel.email,
                    onNilai = {
                        viewModel.email = Validasi.saringEmail(it)
                        errEmail = null
                    },
                    placeholder = "nama@email.com",
                    bg = HijauMuda,
                    tampilGaris = false,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    error = errEmail
                )
                Spacer(Modifier.height(14.dp))
                Text("Password", color = Lembek, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                IsianTeks(
                    nilai = viewModel.password,
                    onNilai = {
                        viewModel.password = it
                        errPassword = null
                    },
                    placeholder = "Minimal 8 karakter",
                    bg = HijauMuda,
                    tampilGaris = false,
                    visualTransformation = if (tampilPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailing = if (tampilPassword) "🙈" else "👁",
                    onTrailingClick = { tampilPassword = !tampilPassword },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    error = errPassword
                )
                Spacer(Modifier.height(14.dp))
                Text("Konfirmasi Password", color = Lembek, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                IsianTeks(
                    nilai = viewModel.konfirmasi,
                    onNilai = {
                        viewModel.konfirmasi = it
                        errKonfirmasi = null
                    },
                    placeholder = "Ulangi password",
                    bg = HijauMuda,
                    tampilGaris = false,
                    visualTransformation = if (tampilPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    error = errKonfirmasi
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.clickable {
                        setuju = !setuju
                        if (setuju) errSyarat = null
                    },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(if (setuju) HijauUtama else Putih)
                            .then(
                                if (setuju) Modifier
                                else Modifier.border(1.dp, Garis, RoundedCornerShape(5.dp))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (setuju) Text("✓", color = Putih, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("Saya menyetujui Syarat & Ketentuan", color = Lembek, fontSize = 11.sp)
                }
                if (errSyarat != null) {
                    Text(
                        errSyarat.orEmpty(),
                        color = Merah,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                    )
                }
                if (!pesanApi.isNullOrBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = pesanApi,
                        color = Merah,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(16.dp))
                TombolPenuh(
                    teks = "Daftar Sekarang",
                    onClick = { cobaDaftar() },
                    tinggi = 50,
                    radius = 14,
                    memuat = memuat
                )
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.weight(1f).height(1.dp).background(Garis))
                    Text(
                        text = "atau",
                        color = Lembek,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    Box(Modifier.weight(1f).height(1.dp).background(Garis))
                }
                Spacer(Modifier.height(16.dp))
                TombolPenuh(
                    teks = "Sudah punya akun? Masuk",
                    onClick = keLogin,
                    warnaBg = Putih,
                    warnaTeks = HijauUtama,
                    border = true,
                    warnaGaris = Garis,
                    tinggi = 48,
                    radius = 14
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = "© 2026 SewaTenda · Project Akhir PAM",
                color = Lembek,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
            )
            Spacer(Modifier.height(20.dp))
        }
    }
}


