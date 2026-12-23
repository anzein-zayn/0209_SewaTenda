package com.sewatenda.uicontroller.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun JudulBagian(teks: String) {
    Text(
        text = teks,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
fun BarisInfo(label: String, nilai: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(text = nilai, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun StatusChip(status: String) {
    val warna = when (status) {
        "terlambat" -> MaterialTheme.colorScheme.error
        "dikembalikan" -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.secondary
    }
    Surface(color = warna.copy(alpha = 0.15f), shape = MaterialTheme.shapes.small) {
        Text(
            text = status,
            color = warna,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

fun durasiHari(sewa: String, kembali: String): Int {
    return try {
        val f = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val a = f.parse(sewa)!!.time
        val b = f.parse(kembali)!!.time
        ((b - a) / 86400000L).toInt() + 1
    } catch (e: Exception) {
        0
    }
}
