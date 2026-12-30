# 0209_SewaTenda

**Aplikasi Penyewaan Perlengkapan Pendakian Berbasis Android**

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](#)
[![Bahasa](https://img.shields.io/badge/Bahasa-Kotlin-7F52FF?logo=kotlin&logoColor=white)](#)
[![Antarmuka](https://img.shields.io/badge/Antarmuka-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)](#)
[![Arsitektur](https://img.shields.io/badge/Arsitektur-MVVM-2F6B4F)](#)
[![SRS](https://img.shields.io/badge/SRS-v1.7-8B5E3C)](docs/SewaTenda_SRS_0209.pdf)
[![API](https://img.shields.io/badge/API-0209__API__SewaTenda-777BB4?logo=php&logoColor=white)](https://github.com/anzein-zayn/0209_API_SewaTenda)
[![Status](https://img.shields.io/badge/Status-Selesai-2F6B4F)](#-progress-mingguan-weekly-progress)

---

## 📖 Tentang Proyek

**SewaTenda** adalah aplikasi mobile untuk mengelola usaha penyewaan perlengkapan pendakian —
tenda, carrier, sleeping bag, matras, dan headlamp. Aplikasi ini digunakan oleh **pengelola (admin)**
untuk mencatat stok alat, data pelanggan, transaksi penyewaan, serta pengembalian beserta
**perhitungan denda keterlambatan secara otomatis**.

Proyek ini merupakan **Project Akhir mata kuliah Pengembangan Aplikasi Mobile (PAM) 2026**,
dibangun dengan **Jetpack Compose** dan arsitektur **MVVM**, terhubung ke **REST API** dengan
autentikasi **JWT** dan basis data **MySQL**.

| Keterangan | Isi |
|---|---|
| **Mata Kuliah** | Pengembangan Aplikasi Mobile (PAM) 2026 |
| **Jenis** | Tugas Akademik — Project Akhir |
| **Repositori Mobile** | [`0209_SewaTenda`](https://github.com/anzein-zayn/0209_SewaTenda) — aplikasi Android (4 digit NIM terakhir + nama project) |
| **Repositori API** | [`0209_API_SewaTenda`](https://github.com/anzein-zayn/0209_API_SewaTenda) — REST API backend (4 digit NIM terakhir + `API` + nama project) |
| **Dokumen SRS** | [`docs/SewaTenda_SRS_0209.pdf`](docs/SewaTenda_SRS_0209.pdf) — v1.7, 29 halaman, Appendix A–E |

> **Catatan:** proyek ini dipecah menjadi **dua repositori terpisah** sesuai pedoman —
> **Mobile** untuk aplikasi Android dan **API** untuk backend. Dokumen SRS, mockup, dan
> seluruh kode Android berada di repositori Mobile; kode backend dan skema basis data berada
> di repositori API.

---

## ✨ Fitur Utama

| No | Modul | Deskripsi | Status |
|----|-------|-----------|--------|
| 1 | **Autentikasi** | Login dan register admin, Access Token (JWT, unlimited hingga logout) + Refresh Token (berlaku sampai logout) | ✅ |
| 2 | **Dasbor** | Ringkasan stok, transaksi aktif, keterlambatan, dan total denda | ✅ |
| 3 | **Kategori Alat** | CRUDS kategori (tenda, carrier, sleeping bag, matras, headlamp) | ✅ |
| 4 | **Unit Alat & Stok** | CRUDS unit alat, kondisi alat, harga sewa per hari, stok berkurang otomatis | ✅ |
| 5 | **Pelanggan** | CRUDS data pelanggan beserta riwayat penyewaan | ✅ |
| 6 | **Transaksi Penyewaan** | CRUDS transaksi, perhitungan biaya otomatis, struk PDF | ✅ |
| 7 | **Pengembalian & Denda** | CRUDS pengembalian, denda keterlambatan otomatis, status pembayaran denda | ✅ |
| 8 | **Laporan** | Rekap transaksi dan pendapatan per periode | ✅ |
| 9 | **Profil** | Profil admin, logout, informasi aplikasi | ✅ |
| 10 | **Penyimpanan Berkas** | Menyimpan dan membaca struk PDF di penyimpanan lokal perangkat | ✅ |

> **Keterangan status:** ✅ selesai · 🔄 sedang dikerjakan · ⏳ belum dimulai

### Cakupan CRUDS

Setiap modul data wajib memiliki kelima operasi **CRUDS** (Create, Read, Update, Delete, Search)
sesuai pedoman Bagian D butir 6.

| Modul | Create | Read | Update | Delete | Search |
|-------|--------|------|--------|--------|--------|
| Kategori Alat | ✅ | ✅ | ✅ | ✅ | ✅ |
| Unit Alat & Stok | ✅ | ✅ | ✅ | ✅ | ✅ |
| Pelanggan | ✅ | ✅ | ✅ | ✅ | ✅ |
| Transaksi Penyewaan | ✅ | ✅ | ✅ | ✅ | ✅ |
| Pengembalian & Denda | ✅ | ✅ | ✅ | ✅ | ✅ |

*(Tanda ✅ menandakan kebutuhan sudah **dispesifikasikan** pada SRS §3.1–3.5, **didokumentasikan**
pada activity diagram SRS B.5–B.9, **dirancang** pada mockup 17 layar, dan **diimplementasikan**
pada aplikasi Android serta REST API.)*

---

## 🏗️ Arsitektur

Aplikasi menggunakan pola **MVVM** dengan pemisahan lapisan yang jelas. Tidak ada penyimpanan
lokal terstruktur (Room dilarang sesuai pedoman); satu-satunya input/output berkas adalah
**struk PDF**.

```mermaid
flowchart LR
    subgraph Android["📱 Android — Jetpack Compose"]
        V["Tampilan<br/>Layar Compose"] --> VM["ViewModel<br/>StateFlow"]
        VM --> R["Repositori"]
    end

    subgraph Jaringan["🌐 Jaringan"]
        RA["Retrofit + OkHttp"]
        AI["AuthInterceptor<br/>JWT bearer"]
        RA --- AI
    end

    subgraph Peladen["🖥️ Backend — 0209_API_SewaTenda"]
        EX["REST API PHP"]
        DB[("MySQL")]
        EX --> DB
    end

    R --> RA
    AI -->|"JSON / HTTPS"| EX
    VM -.->|"struk PDF"| FS["📄 Penyimpanan Lokal"]
```

### Alur Data

```
Antarmuka (Compose) → ViewModel (StateFlow<UiState>) → Repositori → Retrofit → REST API → MySQL
                          ↑                                                    │
                          └──────────── respons JSON ───────────────────────────┘
```

**Prinsip yang diterapkan:**

- **Satu sumber kebenaran** di `ViewModel` melalui `StateFlow` + `UiState`
  (Memuat / Berhasil / Gagal / Kosong)
- **Repositori** sebagai satu-satunya pintu akses data (tidak ada pemanggilan API dari lapisan UI)
- **AuthInterceptor** menyisipkan `Authorization: Bearer <access_token>` secara otomatis
- **Alur refresh token**: respons `401` → refresh → ulangi permintaan sekali → jika gagal, logout
- **Navigation Compose** untuk seluruh perpindahan layar (tanpa satu Activity per halaman)

---

## 🧰 Teknologi yang Digunakan

### Sisi Android

| Komponen | Teknologi |
|----------|-----------|
| Bahasa pemrograman | Kotlin |
| Antarmuka | Jetpack Compose + Material 3 |
| Navigasi | Navigation Compose |
| Manajemen status | ViewModel + StateFlow + Coroutines |
| Komunikasi jaringan | Retrofit 2 + OkHttp + Gson |
| Autentikasi | JWT (Access Token unlimited hingga logout, Refresh Token berlaku sampai logout) |
| Penyimpanan | Berkas lokal (struk PDF) — **tanpa Room** |
| Build | Gradle (Kotlin DSL) |

### Sisi Backend

| Komponen | Teknologi |
|----------|-----------|
| Runtime | PHP 8.2 (XAMPP) |
| Basis data | MySQL |
| Autentikasi | JWT (access + refresh token) |
| Format data | REST + JSON |

---

## 🗃️ Model Data

Lima entitas utama yang saling terhubung (rincian lengkap pada **SRS Appendix B** — ERD pada
B.2 dan activity diagram CRUDS pada B.5–B.9):

```mermaid
erDiagram
    KATEGORI_ALAT ||--o{ UNIT_ALAT : "memiliki"
    PELANGGAN    ||--o{ TRANSAKSI : "melakukan"
    UNIT_ALAT    ||--o{ TRANSAKSI : "disewa pada"
    TRANSAKSI    ||--o| PENGEMBALIAN : "menghasilkan"

    KATEGORI_ALAT {
        int id_kategori PK
        string nama_kategori
        string deskripsi
        string ikon
        bool aktif
    }
    UNIT_ALAT {
        int id_unit PK
        int id_kategori FK
        string nama_unit
        int stok
        string kondisi
        decimal harga_per_hari
    }
    PELANGGAN {
        int id_pelanggan PK
        string nama
        string no_telepon
        string alamat
        string catatan
    }
    TRANSAKSI {
        int id_transaksi PK
        int id_pelanggan FK
        int id_unit FK
        int jumlah
        date tanggal_sewa
        date tanggal_kembali
        decimal total_biaya
        string status
    }
    PENGEMBALIAN {
        int id_pengembalian PK
        int id_transaksi FK
        date tanggal_aktual
        int hari_terlambat
        decimal denda
        string status_denda
    }
```

**Aturan bisnis penting:**

- Stok berkurang saat transaksi dibuat, dan bertambah saat alat dikembalikan
- Denda = `hari_terlambat × (harga_per_hari × 20%)`, dihitung otomatis saat pengembalian dicatat
- Kategori atau pelanggan yang masih terhubung dengan data aktif tidak dapat dihapus
  (validasi referensial)

---

## 🔌 Ringkasan REST API

Kontrak lengkap (contoh permintaan/respons, kode status, dan pemetaan requirement) tersedia pada
**SRS Appendix D**. Ringkasannya sebagai berikut.

| Grup | Endpoint | Keterangan |
|------|----------|------------|
| **Autentikasi** | `POST /v1/auth/register`<br/>`POST /v1/auth/login`<br/>`POST /v1/auth/refresh`<br/>`POST /v1/auth/logout` | Registrasi, login, perpanjang token, logout |
| **Kategori** | `GET/POST /v1/kategori`<br/>`GET/PUT/DELETE /v1/kategori/{id}` | CRUDS kategori alat (`?q=` untuk pencarian) |
| **Unit Alat** | `GET/POST /v1/unit-alat`<br/>`GET/PUT/DELETE /v1/unit-alat/{id}`<br/>`PATCH /v1/unit-alat/{id}/stok` | CRUDS unit dan stok (`?q=`, `?kategori_id=`, `?kondisi=`) |
| **Pelanggan** | `GET/POST /v1/pelanggan`<br/>`GET/PUT/DELETE /v1/pelanggan/{id}`<br/>`GET /v1/pelanggan/{id}/transaksi` | CRUDS pelanggan (`?q=`) |
| **Transaksi** | `GET/POST /v1/transaksi`<br/>`GET/PUT/DELETE /v1/transaksi/{id}`<br/>`PATCH /v1/transaksi/{id}/status`, `GET .../struk` | CRUDS transaksi (`?q=`, `?status=`, `?from=&to=`) |
| **Pengembalian** | `GET/POST /v1/pengembalian`<br/>`GET/PUT/DELETE /v1/pengembalian/{id}`<br/>`PATCH /v1/pengembalian/{id}/denda` | CRUDS pengembalian dan denda |
| **Dasbor** | `GET /v1/dashboard/summary` | Ringkasan statistik |
| **Laporan** | `GET /v1/laporan/transaksi?from=&to=`<br/>`GET /v1/laporan/pengembalian` | Rekap per periode |

**Konvensi:** seluruh endpoint (kecuali autentikasi) memerlukan header
`Authorization: Bearer <access_token>`. Respons berhasil menggunakan kode `2xx` dengan isi JSON
`{ "success": true, "data": ... }`, sedangkan kegagalan menggunakan kode `4xx`/`5xx` dengan isi
`{ "success": false, "message": "..." }`.

---

## 📁 Struktur Repositori

Proyek SewaTenda terdiri atas **dua repositori GitHub terpisah**:

| Repositori | Isi | Alamat |
|---|---|---|
| 📱 **Mobile** | Aplikasi Android (Jetpack Compose), dokumen SRS, dan mockup | [`0209_SewaTenda`](https://github.com/anzein-zayn/0209_SewaTenda) |
| 🖥️ **API** | REST API backend (PHP 8.2 + MySQL) | [`0209_API_SewaTenda`](https://github.com/anzein-zayn/0209_API_SewaTenda) |

### 📱 Repositori Mobile — `0209_SewaTenda`

````
0209_SewaTenda/
├── README.md
├── docs/
│   ├── SewaTenda_SRS_0209.pdf          # Software Requirements Specification v1.7 (29 halaman)
│   ├── UI_Preview.png                   # Mockup layar 01–10
│   └── UI_Preview_CRUDS.png             # Mockup layar 11–17 (form dan dialog)
│
└── app/                                 # 📱 Aplikasi Android
    └── src/main/java/com/sewatenda/
        ├── apiservice/                  # Interface Retrofit per modul
        ├── modeldata/                   # DTO permintaan dan respons
        ├── repositori/                  # Repository, SesiManager, ContainerApp
        ├── ui/theme/                    # Color, Type, Theme (hijau–coklat)
        ├── uicontroller/
        │   ├── MainActivity.kt
        │   ├── route/                   # DestinasiNavigasi, PetaNavigasi
        │   ├── view/                    # Halaman & komponen Jetpack Compose
        │   └── viewmodel/               # ViewModel per modul
        └── util/                        # Formatter (Rupiah, tanggal), helper berkas
````

### 🖥️ Repositori API — `0209_API_SewaTenda`

````
0209_API_SewaTenda/
├── README.md
├── koneks.php                           # koneksi mysqli + kunci JWT + tarif denda
├── helpers.php                          # CORS, JSON, JWT, prepared statement
├── sql/
│   ├── schema.sql                       # 7 tabel + relasi + data awal
│   └── triggers.sql                     # 7 trigger stok otomatis
└── v1/
    ├── .htaccess                        # rewrite REST /v1
    ├── health.php
    ├── kategori.php
    ├── unit-alat.php
    ├── unit-alat-stok.php
    ├── pelanggan.php
    ├── pelanggan-transaksi.php
    ├── transaksi.php
    ├── transaksi-status.php
    ├── transaksi-struk.php
    ├── pengembalian.php
    ├── pengembalian-denda.php
    ├── dashboard.php
    ├── laporan.php
    └── auth/                            # register, login, refresh, logout, me
````

---

## 🚀 Cara Menjalankan

### Prasyarat

- **Android Studio** Ladybug atau lebih baru (JDK 17)
- **XAMPP** (PHP 8.2 + Apache) dan **MySQL/MariaDB** 8+
- Perangkat atau emulator Android dengan API 26+

### 1️⃣ Backend dan Basis Data

Backend berada di **repositori terpisah**:
[`0209_API_SewaTenda`](https://github.com/anzein-zayn/0209_API_SewaTenda)

```powershell
# Mengambil repositori API
git clone https://github.com/anzein-zayn/0209_API_SewaTenda.git
cd 0209_API_SewaTenda

# Salin ke htdocs XAMPP
copy-item -Recurse -Force . D:\xampp\htdocs\0209_API_SewaTenda

# Impor basis data
& 'D:\xampp\mysql\bin\mysql.exe' -u root -e "CREATE DATABASE IF NOT EXISTS sewatenda;"
Get-Content sql\schema.sql -Raw |
  & 'D:\xampp\mysql\bin\mysql.exe' -u root -D sewatenda
Get-Content sql\triggers.sql -Raw |
  & 'D:\xampp\mysql\bin\mysql.exe' -u root -D sewatenda
```

Nyalakan Apache & MySQL lewat XAMPP Control Panel, lalu uji:
`GET http://localhost/0209_API_SewaTenda/v1/health` → `{ "success": true }`

### 2️⃣ Aplikasi Android

1. Buka folder proyek di Android Studio.
2. Sesuaikan `BASE_URL` pada
   `app/src/main/java/com/sewatenda/repositori/ContainerApp.kt`:
   - Perangkat fisik via kabel USB (`adb reverse`) → `http://127.0.0.1:1913/0209_API_SewaTenda/v1/`
   - Emulator → `http://10.0.2.2:1913/0209_API_SewaTenda/v1/`
   - Perangkat fisik via jaringan → `http://<IP-LAN-komputer>:1913/0209_API_SewaTenda/v1/`
3. Sesuaikan port Apache bila tidak memakai 80 (di mesin ini: `1913`).
4. Untuk perangkat fisik via USB, hubungkan HP lalu jalankan
   `adb reverse tcp:1913 tcp:1913` (ulangi setelah kabel dicabut/colok ulang).
5. Lakukan sinkronisasi Gradle, lalu tekan **Run** ▶️.
6. Login menggunakan akun awal dari `schema.sql`
   (default: `admin@sewatenda.id` / `admin123`).

---

## 📊 Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek **SewaTenda** yang direkonstruksi secara riil
berdasarkan riwayat `git commit` pada
[`0209_SewaTenda`](https://github.com/anzein-zayn/0209_SewaTenda) (Mobile) dan
[`0209_API_SewaTenda`](https://github.com/anzein-zayn/0209_API_SewaTenda) (API), mulai dari
**pertemuan 9 (12 November 2026) hingga pertemuan 16 (29 Desember 2026)** sesuai pedoman Bagian C.

### 📅 Pertemuan 9 (12 – 18 Nov 2026) — Pembuatan SRS

- **Analisis kebutuhan & penyusunan SRS (tahap awal)**: Penentuan domain penyewaan perlengkapan pendakian, identifikasi aktor dan use case, perumusan requirement fungsional serta nonfungsional, dan penyusunan struktur dokumen sesuai template SRS. 

### 📅 Pertemuan 10 (19 – 25 Nov 2026) — Pembuatan SRS — `0209_SewaTenda`

- **Inisialisasi Repositori & Unggah SRS** (`b5de66b`, `1a0555e`, `73e318b`, `ac59927`, `eace811`): Initial commit, pembuatan dan penghapusan folder `docs/`, serta unggah berkas SRS PDF awal.
- **Penyelesaian SRS & Dokumen Proyek** (`e00d09c`, `c4354b8`, `2003bae`, `e0dbba7`): Penambahan deskripsi, daftar fitur, arsitektur, dan petunjuk instalasi; perbaikan penamaan berkas menjadi `SRS_SewaTenda_20240140209.pdf`.

### 📅 Pertemuan 11 (26 Nov – 2 Des 2026) — `0209_SewaTenda`

- **Mockup Antarmuka 17 Layar** (`a90b851`): Unggah hasil desain 10 layar utama dan 7 layar CRUDS/detail ke dalam `docs/` (`UI_Preview.png`, `UI_Preview_CRUDS.png`).
- **Revisi SRS v1.6** (`ac37436`): Pembaruan README dan dokumen SRS menjadi versi 1.6 — penambahan activity diagram CRUDS pada Appendix B.5–B.9 (29 halaman, 7 gambar).
- **Pemecahan Repositori** (27 Nov): Pemisahan kode menjadi **`0209_SewaTenda`** (Mobile: Android + dokumen) dan **`0209_API_SewaTenda`** (API: PHP + MySQL).
- **Penyesuaian isi SRS**: Access Token unlimited, Refresh Token dicabut saat logout, dan ketentuan dua repositori.

### 📅 Pertemuan 12 (3 – 9 Des 2026) — `0209_API_SewaTenda`

- **Fondasi REST API PHP** (`c85342a`, `055d070`, `3a3bed8`, `d740043`, `8ba0d5b`, `5032f1e`, `c8632df`, `ead374d`): README, skema MySQL 7 tabel, status `terlambat`, koneksi mysqli, tarif denda 20%, helper JSON/CORS/JWT/prepared statement, dan endpoint health.
- **Autentikasi JWT** (`fca5991`, `d5c403d`, `c3802a4`, `ec1fefe`, `e232d0b`, `a6283ac`, `7894859`): registrasi (password minimal 8 karakter, role admin), login access unlimited, refresh token, logout pencabutan token, dan profil pengguna.
- **Lima modul CRUDS** (`082c5c4`, `7daae70`, `7104417`, `890cb61`, `5f9ccea`, `61fce41`, `239af3e`, `6df2185`, `883d7c8`, `6786650`, `07d553d`): kategori, unit alat + stok, pelanggan + riwayat, transaksi + struk PDF, pengembalian + denda; pencarian `?q=` dan guard hapus referensial.
- **Dashboard, laporan, dan routing** (`c4932f3`, `80d6a03`, `287e33c`, `33fecf9`): ringkasan statistik, laporan json/pdf/xlsx, rewrite REST `/v1`, dan sinkronisasi README.
- **Revisi SRS v1.7**: tarif denda 20% ditetapkan dan ISS-02 resolved. Repo API mencapai **30 commit bertahap** dengan pesan Bahasa Indonesia. ✅

### 📅 Pertemuan 13 (10 – 16 Des 2026) — `0209_SewaTenda`

- **Struktur & fondasi Android** (`ae9fd28`, `842c953`, `e05ee23`, `80095a0`, `a14f28c`, `b63e695`): Gradle wrapper, `.gitignore`, manifest + izin internet, sumber daya string/warna/tema, ikon launcher, serta palet hijau–coklat dan tipografi. `minSdk 26`, light mode sesuai SRS.
- **Model & layanan API** (`bde8cc3`, `71aba50`, `2dfe911`, `c99c605`, `80df63a`, `b6dd01f`): DTO sesuai Appendix D dan layanan Retrofit untuk auth, kategori, unit alat, pelanggan, transaksi, pengembalian, serta laporan.
- **Autentikasi & jaringan** (`ed34508`, `a12b973`): `SesiManager` berbasis `EncryptedSharedPreferences`, `AuthInterceptor` Bearer token, dan `AuthAuthenticator` untuk refresh otomatis saat HTTP 401.
- **Injeksi dependencies & UI dasar** (`2eb5a47`, `a567787`, `72fd686`, `e198466`, `c318201`): `ContainerApp`, status UI, ViewModel login/beranda, layar login, serta beranda dengan ringkasan dari `GET /dashboard/summary`.

### 📅 Pertemuan 14 (17 – 23 Des 2026) — `0209_SewaTenda`

- **Fondasi & navigasi aplikasi** (`e526e31`): tema hijau–coklat, komponen bersama, penanganan inset edge-to-edge, dan peta navigasi seluruh layar.
- **Autentikasi lengkap** (`6679cad`): splash, login, register, sesi terenkripsi, dan pesan galat dari respons JSON API.
- **Lima modul CRUDS** (`b50351d`, `84449c2`, `f2de582`, `d631ea7`, `240e2fe`): kategori, unit alat + stok, pelanggan, transaksi, serta pengembalian + denda — daftar, pencarian, form tambah/ubah, detail, dan konfirmasi hapus.

### 📅 Pertemuan 15 (24 – 28 Des 2026) — `0209_SewaTenda` + `0209_API_SewaTenda`

- **Dasbor, profil, laporan, dan struk** (`c010140`, `1e961c8`, `ce3421a`, `5b79247`): ringkasan statistik, profil + logout, laporan transaksi/pengembalian dengan filter tanggal, serta unduh dan buka struk PDF.
- **Trigger stok basis data** (`97d2231`, `67d86e0`): 7 trigger MySQL mengelola stok otomatis saat transaksi dan pengembalian; galat `SQLSTATE 45000` dipetakan menjadi HTTP 409.
- **Penyempurnaan API** (`0c7dc2e`): format respons `{success, data, meta}`, endpoint dasbor dan laporan, serta status `terlambat` efektif.
- **Validasi & penanganan galat**: date picker untuk semua field tanggal, format Rupiah, validasi wajib isi/email/password/telepon/stok/harga, serta penanganan data kosong.

### 📅 Pertemuan 16 (29 Des 2026) — `0209_SewaTenda` + `0209_API_SewaTenda`

- **Pengujian menyeluruh di perangkat fisik** (`adb reverse tcp:1913 tcp:1913`): login, dasbor, kategori, unit alat, transaksi, pengembalian, laporan, profil, dan struk PDF.
- **Perbaikan bug**: endpoint ubah stok mengembalikan data unit lengkap, muat ulang detail unit sebagai fallback, dan pesan galat login/register dibaca dari API.
- **Finalisasi**: APK debug terpasang di HP, build `assembleDebug` sukses, kedua repositori tersinkron ke GitHub, dan SRS v1.7 menjadi dokumen akhir.

> **Keterangan:** ✅ selesai · ⏳ belum dimulai. Hash commit di atas adalah hash asli
> (7 karakter pertama) dari riwayat masing-masing repositori. Jadwal pertemuan 9 dimulai
> 12 November 2026 dan pertemuan 16 berakhir 29 Desember 2026.

---

## 🎨 Desain Antarmuka

Tema **hijau hutan dan coklat tanah** — merepresentasikan suasana alam pendakian.

| Warna | Kode Hex | Penggunaan |
|-------|----------|------------|
| Hijau utama | `#2F6B4F` | App bar, tombol primer, aksen aktif |
| Hijau gelap | `#1F4D38` | Gradasi, elemen sekunder |
| Coklat | `#8B5E3C` | Aksen denda, badge peringatan |
| Krem | `#F7F3EC` | Latar halaman |
| Tinta | `#2A2622` | Teks utama |

Ketujuh belas layar mockup mencakup: Splash, Login, Register, Dasbor, Kategori Alat,
Unit Alat & Stok, Pelanggan, Transaksi Penyewaan, Pengembalian & Denda, Profil,
5 form CRUDS, Detail Transaksi & Struk, serta Konfirmasi Hapus.

---

## 🗺️ Rencana Pengembangan

### 📄 Dokumen dan Desain

- [x] Analisis kebutuhan dan penyusunan SRS (v1.7)
- [x] Activity diagram CRUDS — Appendix B.5–B.9
- [x] Mockup antarmuka 17 layar

### 🖥️ Repositori API — [`0209_API_SewaTenda`](https://github.com/anzein-zayn/0209_API_SewaTenda)

- [x] Skema MySQL 7 tabel + data awal
- [x] Autentikasi JWT (access + refresh token)
- [x] CRUDS Kategori Alat, Unit Alat, Pelanggan
- [x] CRUDS Transaksi Penyewaan dan Pengembalian/Denda
- [x] Endpoint dasbor dan laporan
- [x] Trigger stok otomatis (7 trigger MySQL)

### 📱 Repositori Mobile — [`0209_SewaTenda`](https://github.com/anzein-zayn/0209_SewaTenda)

- [x] Kerangka aplikasi: tema, navigasi, Retrofit, AuthInterceptor
- [x] Autentikasi JWT dan refresh token
- [x] Dasbor dan 5 modul CRUDS
- [x] Penyimpanan berkas struk PDF
- [x] Pengujian dan demo presentasi

---

## 📄 Lisensi dan Catatan Akademik

Proyek ini dibuat untuk keperluan **akademik** (Project Akhir PAM 2026) dan tidak untuk
distribusi komersial. Dokumen SRS, desain antarmuka, dan kode sumber merupakan karya
mahasiswa penulis.

**Rujukan pedoman:** *Pedoman Project Akhir Pengembangan Aplikasi Mobile 2026* —
Bagian C (ketentuan repositori), Bagian D (persyaratan minimal fitur), Bagian F (penilaian).

---

## 👤 Penulis

| Keterangan | Isi |
|---|---|
| **Nama** | Andy Zaky Zein |
| **NIM** | 20240140209 |
| **Kelas** | C |
| **Program Studi** | Teknologi Informasi |
| **Mata Kuliah** | Pengembangan Aplikasi Mobile (PAM) 2026 |
| **Dosen Pengampu** | _\<diisi\>_ |
| **NIDN** | _\<diisi\>_ |

---

<p align="center">
  <sub>© 2026 — SewaTenda · Project Akhir Pengembangan Aplikasi Mobile</sub>
</p>
