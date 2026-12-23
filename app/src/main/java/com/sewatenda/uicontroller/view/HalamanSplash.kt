package com.sewatenda.uicontroller.view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sewatenda.ui.theme.HijauFooter
import com.sewatenda.ui.theme.HijauLembut
import com.sewatenda.ui.theme.HijauSplash1
import com.sewatenda.ui.theme.HijauSplash2
import com.sewatenda.ui.theme.HijauSplash3
import com.sewatenda.ui.theme.HijauUtama
import com.sewatenda.ui.theme.Putih
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.navigationBarsPadding

@Composable
fun HalamanSplash(onSelesai: () -> Unit, modifier: Modifier = Modifier) {
    LaunchedEffect(Unit) {
        delay(1800)
        onSelesai()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(HijauUtama)
    ) {
        // Dekorasi lingkaran & siluet gunung seperti prototipe.
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                color = HijauSplash1.copy(alpha = 0.55f),
                radius = w * 0.34f,
                center = Offset(w * -0.02f, h * -0.01f)
            )
            drawCircle(
                color = HijauSplash2.copy(alpha = 0.60f),
                radius = w * 0.26f,
                center = Offset(w * 0.92f, h * 0.16f)
            )
            val gunung1 = Path().apply {
                moveTo(-w * 0.15f, h)
                lineTo(-w * 0.15f, h * 0.86f)
                lineTo(w * 0.18f, h * 0.74f)
                lineTo(w * 0.50f, h * 0.90f)
                lineTo(w * 0.82f, h * 0.80f)
                lineTo(w * 1.15f, h)
                close()
            }
            drawPath(gunung1, HijauSplash2)
            val gunung2 = Path().apply {
                moveTo(w * 0.40f, h)
                lineTo(w * 0.72f, h * 0.82f)
                lineTo(w * 1.10f, h * 0.87f)
                lineTo(w * 1.15f, h)
                close()
            }
            drawPath(gunung2, HijauSplash3)
        }

        Column(
            modifier = Modifier.fillMaxSize().navigationBarsPadding().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(0.30f))
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Putih),
                contentAlignment = Alignment.Center
            ) {
                Text("⛺", fontSize = 44.sp)
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = "SewaTenda",
                color = Putih,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Sewa perlengkapan pendakian, mudah & cepat",
                color = HijauLembut,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.weight(1f))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(Putih.copy(alpha = 0.90f)))
                Box(Modifier.size(8.dp).clip(CircleShape).background(Putih.copy(alpha = 0.55f)))
                Box(Modifier.size(8.dp).clip(CircleShape).background(Putih.copy(alpha = 0.30f)))
            }
            Spacer(Modifier.height(26.dp))
            Text(
                text = "v1.0  ·  Project Akhir PAM 2026",
                color = HijauFooter,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

