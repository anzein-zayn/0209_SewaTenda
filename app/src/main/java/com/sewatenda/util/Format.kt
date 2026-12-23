package com.sewatenda.util

import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.max

private val localeId = Locale("id", "ID")
private val polaTanggalPendek = DateTimeFormatter.ofPattern("d MMM yyyy", localeId)
private val polaTanggalPanjang = DateTimeFormatter.ofPattern("d MMMM yyyy", localeId)
private val polaHariTanggal = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", localeId)
private val polaBulanTahun = DateTimeFormatter.ofPattern("MMMM yyyy", localeId)

// Tampilan uang: Rp 35.000 (API tetap bilangan bulat tanpa pemisah).
fun formatRupiah(nilai: Double): String = formatRupiah(nilai.toLong())

fun formatRupiah(nilai: Long): String =
    "Rp " + NumberFormat.getNumberInstance(localeId).format(nilai)

// "35000" -> "35.000" untuk isian harga di form.
fun formatAngkaRibuan(teks: String): String {
    val digit = teks.filter { it.isDigit() }
    if (digit.isEmpty()) return ""
    val angka = digit.toLongOrNull() ?: return ""
    return NumberFormat.getNumberInstance(localeId).format(angka)
}

private fun keTanggal(iso: String?): LocalDate? = try {
    if (iso.isNullOrBlank()) null else LocalDate.parse(iso.substring(0, 10))
} catch (e: Exception) {
    null
}

// "2026-11-20" -> "20 Nov 2026"
fun formatTanggalPendek(iso: String?): String {
    if (iso.isNullOrBlank()) return "-"
    return keTanggal(iso)?.format(polaTanggalPendek) ?: iso
}

// "2026-11-20" -> "20 November 2026"
fun formatTanggalPanjang(iso: String?): String {
    if (iso.isNullOrBlank()) return "-"
    return keTanggal(iso)?.format(polaTanggalPanjang) ?: iso
}

// "2026-11-20" -> "November 2026"
fun formatBulanTahun(iso: String?): String {
    if (iso.isNullOrBlank()) return "-"
    return keTanggal(iso)?.format(polaBulanTahun) ?: "-"
}

// "Kamis, 22 Desember 2026"
fun tanggalHariIniPanjang(): String = LocalDate.now().format(polaHariTanggal)

// "2026-11-18", "2026-11-20" -> "18 Nov – 20 Nov 2026"
fun formatTanggalRentang(mulai: String?, selesai: String?): String {
    val a = keTanggal(mulai)
    val b = keTanggal(selesai)
    if (a == null) return if (b == null) "-" else b.format(polaTanggalPendek)
    if (b == null) return a.format(polaTanggalPendek)
    if (a == b) return a.format(polaTanggalPendek)
    return "${a.format(polaTanggalPendek)} – ${b.format(polaTanggalPendek)}"
}

// Hari ini / Kemarin / n hari lalu / n minggu lalu / n bulan lalu
fun waktuRelatif(iso: String?): String? {
    val tgl = keTanggal(iso) ?: return null
    val hari = ChronoUnit.DAYS.between(tgl, LocalDate.now())
    return when {
        hari <= 0 -> "Hari ini"
        hari == 1L -> "Kemarin"
        hari < 7 -> "$hari hari lalu"
        hari < 30 -> "${hari / 7} minggu lalu"
        hari < 365 -> "${hari / 30} bulan lalu"
        else -> "${hari / 365} tahun lalu"
    }
}

// "124 KB" / "1,2 MB"
fun formatUkuranBytes(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> "${bytes / 1024} KB"
    else -> String.format(localeId, "%.1f MB", bytes / 1048576.0)
}

fun hariIniIso(): String = LocalDate.now().toString()

// "2026-12" untuk membandingkan bulan berjalan.
fun bulanIniPrefix(): String = LocalDate.now().toString().substring(0, 7)

fun durasiSewaHari(sewa: String?, kembali: String?): Int {
    val a = keTanggal(sewa) ?: return 0
    val b = keTanggal(kembali) ?: return 0
    if (b.isBefore(a)) return 0
    return max(1, ChronoUnit.DAYS.between(a, b).toInt() + 1)
}

// Keterlambatan dalam hari (0 bila tidak terlambat).
fun hariTerlambat(aktual: String?, rencana: String?): Int {
    val a = keTanggal(aktual) ?: return 0
    val r = keTanggal(rencana) ?: return 0
    return max(0, ChronoUnit.DAYS.between(r, a).toInt())
}

// ---- bantuan konversi untuk date picker (nilai UTC millis) ----
fun tanggalKeUtcMillis(iso: String?): Long? =
    keTanggal(iso)?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()

fun utcMillisKeTanggal(ms: Long): String =
    Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate().toString()

fun awalHariIniUtcMillis(): Long =
    LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun tahunIni(): Int = LocalDate.now().year
