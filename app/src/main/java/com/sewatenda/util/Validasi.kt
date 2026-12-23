package com.sewatenda.util

/**
 * Aturan validasi umum.
 * Setiap fungsi mengembalikan pesan error, atau null bila valid.
 */
object Validasi {

    // ---- penyaring input (menegakkan jenis isian) ----
    private val hurufSah = Regex("[A-Za-z .'\\-]")
    fun saringHuruf(teks: String): String =
        teks.filter { it.isDigit().not() && (it in " .,'-" || it.isLetter()) }

    fun saringAngka(teks: String): String = teks.filter { it.isDigit() }

    fun saringTelepon(teks: String): String = teks.filter { it.isDigit() || it in " -+" }

    fun saringEmail(teks: String): String = teks.filter { it.isLetterOrDigit() || it in "@._-+" }

    // ---- validasi isi ----
    fun wajib(nilai: String, label: String): String? =
        if (nilai.isBlank()) "$label wajib diisi" else null

    fun hurufWajib(nilai: String, label: String): String? {
        wajib(nilai, label)?.let { return it }
        if (nilai.any { it.isDigit() }) return "$label hanya boleh berisi huruf"
        if (!nilai.all { it in " .,'-" || it.isLetter() }) return "$label tidak boleh memakai simbol"
        if (nilai.trim().length < 2) return "$label minimal 2 karakter"
        return null
    }

    fun angkaWajib(nilai: String, label: String, min: Long = 1): String? {
        wajib(nilai, label)?.let { return it }
        if (!nilai.all { it.isDigit() }) return "$label hanya boleh berisi angka"
        val n = nilai.toLongOrNull() ?: return "$label tidak valid"
        if (n < min) return "$label minimal $min"
        return null
    }

    fun uangWajib(nilai: String, label: String): String? {
        wajib(nilai, label)?.let { return it }
        if (!nilai.all { it.isDigit() }) return "$label hanya boleh berisi angka"
        if ((nilai.toLongOrNull() ?: 0) <= 0) return "$label harus lebih dari 0"
        return null
    }

    fun teleponWajib(nilai: String, label: String): String? {
        wajib(nilai, label)?.let { return it }
        val digit = nilai.count { it.isDigit() }
        if (nilai.any { !it.isDigit() && it !in " -+" }) return "$label hanya boleh angka dan + -"
        if (digit < 10 || digit > 15) return "$label harus 10 sampai 15 digit"
        return null
    }

    fun emailWajib(nilai: String): String? {
        if (nilai.isBlank()) return "Email wajib diisi"
        if (!Regex("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$").matches(nilai)) return "Format email tidak valid"
        return null
    }

    fun passwordWajib(nilai: String): String? {
        if (nilai.isBlank()) return "Password wajib diisi"
        if (nilai.length < 8) return "Password minimal 8 karakter"
        return null
    }

    fun konfirmasi(password: String, konfirmasi: String): String? =
        if (password != konfirmasi) "Konfirmasi password tidak sama" else null

    fun tanggalWajib(iso: String, label: String): String? {
        if (iso.isBlank()) return "$label wajib dipilih"
        if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(iso)) return "Format $label tidak valid"
        return null
    }

    fun kembaliSetelahSewa(sewa: String, kembali: String): String? {
        if (sewa.isBlank() || kembali.isBlank()) return null
        return if (kembali < sewa) "Tanggal kembali tidak boleh sebelum tanggal sewa" else null
    }

    fun daftarError(vararg error: String?): List<String> = error.filterNotNull()
}
