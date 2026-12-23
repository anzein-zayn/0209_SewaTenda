package com.sewatenda.uicontroller.view

import android.util.Patterns
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Validasi {
    fun email(s: String): Boolean = Patterns.EMAIL_ADDRESS.matcher(s.trim()).matches()
    fun kosong(s: String): Boolean = s.isBlank()
    fun angka(s: String): Boolean = s.trim().toIntOrNull() != null
    fun angkaPositif(s: String): Boolean = (s.trim().toIntOrNull() ?: 0) > 0
    fun angkaMinNol(s: String): Boolean = (s.trim().toIntOrNull() ?: -1) >= 0
    fun desimalPositif(s: String): Boolean = (s.trim().toDoubleOrNull() ?: 0.0) > 0.0
    fun tanggal(s: String): Boolean = Regex("""^\d{4}-\d{2}-\d{2}$""").matches(s.trim())

    fun tanggalValid(s: String): Boolean {
        if (!tanggal(s)) return false
        return try {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(s) != null
        } catch (e: Exception) {
            false
        }
    }
}

fun formatTanggalIso(millis: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))

fun formatTanggalTampil(iso: String): String {
    if (!Validasi.tanggal(iso)) return iso
    return try {
        val d = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso)!!
        SimpleDateFormat("d MMM yyyy", Locale("id", "ID")).format(d)
    } catch (e: Exception) {
        iso
    }
}

/**
 * Field tanggal: teks tampilan + date picker Material 3.
 * Nilai yang disimpan tetap format YYYY-MM-DD agar sesuai kontrak REST API.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TanggalField(
    label: String,
    nilai: String,
    onNilai: (String) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false
) {
    var tampil by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = if (nilai.isBlank()) "" else formatTanggalTampil(nilai),
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            isError = isError,
            trailingIcon = {
                IconButton(onClick = { tampil = true }) {
                    Icon(Icons.Default.DateRange, contentDescription = "Pilih tanggal")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            Modifier
                .matchParentSize()
                .clickable { tampil = true }
        )
    }

    if (tampil) {
        val state = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { tampil = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { onNilai(formatTanggalIso(it)) }
                    tampil = false
                }) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { tampil = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

@Composable
fun JudulBagian(teks: String, modifier: Modifier = Modifier) {
    Text(
        text = teks.uppercase(),
        style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
        color = androidx.compose.material3.MaterialTheme.colorScheme.secondary,
        modifier = modifier
    )
}
