package com.sewatenda.uicontroller.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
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
import com.sewatenda.uicontroller.viewmodel.LoginViewModel
import com.sewatenda.uicontroller.viewmodel.PenyediaViewModel
import com.sewatenda.uicontroller.viewmodel.StatusLogin
import com.sewatenda.util.Validasi
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding

@Composable
fun HalamanLogin(
    onLoginBerhasil: () -> Unit,
    keRegister: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var errEmail by remember { mutableStateOf<String?>(null) }
    var errPassword by remember { mutableStateOf<String?>(null) }
    var ingatSaya by remember { mutableStateOf(true) }
    var tampilPassword by remember { mutableStateOf(false) }
    var infoLupa by remember { mutableStateOf(false) }
    val keyboard = LocalSoftwareKeyboardController.current

    val memuat = viewModel.status is StatusLogin.Loading
    val pesanApi = (viewModel.status as? StatusLogin.Error)?.message

    fun cobaMasuk() {
        errEmail = Validasi.emailWajib(viewModel.email)
        errPassword = Validasi.passwordWajib(viewModel.password)
        if (errEmail == null && errPassword == null) {
            keyboard?.hide()
            viewModel.login(onLoginBerhasil)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Krem)
            .navigationBarsPadding()
    ) {
        // Header hijau dengan sudut bawah membulat.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(268.dp)
                .clip(RoundedCornerShape(bottomStart = 44.dp, bottomEnd = 44.dp))
                .background(HijauUtama)
        ) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 0.dp, end = 0.dp)
                    .size(150.dp)
                    .clip(RoundedCornerShape(75.dp))
                    .background(HijauGelap.copy(alpha = 0.5f))
            )
            Column(modifier = Modifier.statusBarsPadding().padding(horizontal = 24.dp)) {
                Spacer(Modifier.height(26.dp))
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Putih),
                    contentAlignment = Alignment.Center
                ) {
                    Text("⛺", fontSize = 28.sp)
                }
                Spacer(Modifier.height(24.dp))
                Text("Selamat datang kembali", color = HijauLembut, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(4.dp))
                Text("Masuk ke SewaTenda", color = Putih, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(258.dp))
            KartuPutih(
                modifier = Modifier.padding(horizontal = 24.dp),
                radius = 24,
                padding = 24
            ) {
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
                    tinggiMin = 48,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    error = errEmail
                )
                Spacer(Modifier.height(16.dp))
                Text("Password", color = Lembek, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                IsianTeks(
                    nilai = viewModel.password,
                    onNilai = {
                        viewModel.password = it
                        errPassword = null
                    },
                    placeholder = "••••••••",
                    bg = HijauMuda,
                    tampilGaris = false,
                    tinggiMin = 48,
                    visualTransformation = if (tampilPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailing = if (tampilPassword) "🙈" else "👁",
                    onTrailingClick = { tampilPassword = !tampilPassword },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    error = errPassword
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.clickable { ingatSaya = !ingatSaya },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(if (ingatSaya) HijauUtama else Putih)
                                .then(
                                    if (ingatSaya) Modifier
                                    else Modifier.border(1.dp, Garis, RoundedCornerShape(5.dp))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (ingatSaya) Text("✓", color = Putih, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("Ingat saya", color = Lembek, fontSize = 12.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "Lupa password?",
                        color = HijauUtama,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { infoLupa = true }
                    )
                }
                if (!pesanApi.isNullOrBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = pesanApi,
                        color = Merah,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(18.dp))
                TombolPenuh(
                    teks = "Masuk",
                    onClick = { cobaMasuk() },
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
                    teks = "Daftar akun baru",
                    onClick = keRegister,
                    warnaBg = Putih,
                    warnaTeks = HijauUtama,
                    border = true,
                    warnaGaris = Garis,
                    tinggi = 48,
                    radius = 14
                )
            }
            Spacer(Modifier.height(22.dp))
            Text(
                text = "Dengan masuk, Anda menyetujui Syarat & Ketentuan",
                color = Lembek,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
            )
            Spacer(Modifier.height(22.dp))
        }
    }

    if (infoLupa) {
        DialogInfo(
            judul = "Lupa Password?",
            pesan = "Hubungi admin SewaTenda untuk mengatur ulang password akun Anda.",
            onTutup = { infoLupa = false },
            emoji = "🔑"
        )
    }
}


