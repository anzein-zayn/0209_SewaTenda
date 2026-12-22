package com.sewatenda.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SkemaWarna = lightColorScheme(
    primary = HijauUtama,
    onPrimary = Putih,
    primaryContainer = HijauLembut,
    onPrimaryContainer = HijauGelap,
    secondary = Coklat,
    onSecondary = Putih,
    background = Krem,
    onBackground = Tinta,
    surface = Putih,
    onSurface = Tinta,
    surfaceVariant = CoklatMuda,
    onSurfaceVariant = Lembek,
    outline = Garis,
    error = Color(0xFFB03A2E),
    onError = Putih
)

@Composable
fun SewaTendaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Sesuai SRS: light mode saja.
    MaterialTheme(
        colorScheme = SkemaWarna,
        typography = Typography,
        content = content
    )
}
