package com.sewatenda.uicontroller.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sewatenda.repositori.SewaTendaApp

fun CreationExtras.aplikasiSewaTenda(): SewaTendaApp =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SewaTendaApp

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer { LoginViewModel(aplikasiSewaTenda().container.repositoryAuth) }
        initializer { RegisterViewModel(aplikasiSewaTenda().container.repositoryAuth) }
        initializer {
            DashboardViewModel(
                aplikasiSewaTenda().container.repositoryAuth,
                aplikasiSewaTenda().container.repositoryLaporan,
                aplikasiSewaTenda().container.repositoryTransaksi
            )
        }
        initializer {
            ProfilViewModel(
                aplikasiSewaTenda().container.repositoryAuth,
                aplikasiSewaTenda().container.repositoryLaporan
            )
        }

        // ---- kategori ----
        initializer { KategoriListViewModel(aplikasiSewaTenda().container.repositoryKategori) }
        initializer { KategoriEntryViewModel(aplikasiSewaTenda().container.repositoryKategori) }
        initializer {
            KategoriDetailViewModel(
                this.createSavedStateHandle(),
                aplikasiSewaTenda().container.repositoryKategori
            )
        }
        initializer {
            KategoriEditViewModel(
                this.createSavedStateHandle(),
                aplikasiSewaTenda().container.repositoryKategori
            )
        }

        // ---- unit alat ----
        initializer { UnitListViewModel(aplikasiSewaTenda().container.repositoryUnitAlat) }
        initializer {
            UnitEntryViewModel(
                aplikasiSewaTenda().container.repositoryUnitAlat,
                aplikasiSewaTenda().container.repositoryKategori
            )
        }
        initializer {
            UnitDetailViewModel(
                this.createSavedStateHandle(),
                aplikasiSewaTenda().container.repositoryUnitAlat
            )
        }
        initializer {
            UnitEditViewModel(
                this.createSavedStateHandle(),
                aplikasiSewaTenda().container.repositoryUnitAlat,
                aplikasiSewaTenda().container.repositoryKategori
            )
        }

        // ---- pelanggan ----
        initializer {
            PelangganListViewModel(
                aplikasiSewaTenda().container.repositoryPelanggan,
                aplikasiSewaTenda().container.repositoryTransaksi
            )
        }
        initializer { PelangganEntryViewModel(aplikasiSewaTenda().container.repositoryPelanggan) }
        initializer {
            PelangganDetailViewModel(
                this.createSavedStateHandle(),
                aplikasiSewaTenda().container.repositoryPelanggan
            )
        }
        initializer {
            PelangganEditViewModel(
                this.createSavedStateHandle(),
                aplikasiSewaTenda().container.repositoryPelanggan
            )
        }

        // ---- transaksi ----
        initializer { TransaksiListViewModel(aplikasiSewaTenda().container.repositoryTransaksi) }
        initializer {
            TransaksiEntryViewModel(
                aplikasiSewaTenda().container.repositoryTransaksi,
                aplikasiSewaTenda().container.repositoryPelanggan,
                aplikasiSewaTenda().container.repositoryUnitAlat
            )
        }
        initializer {
            TransaksiDetailViewModel(
                this.createSavedStateHandle(),
                aplikasiSewaTenda().container.repositoryTransaksi
            )
        }
        initializer {
            TransaksiEditViewModel(
                this.createSavedStateHandle(),
                aplikasiSewaTenda().container.repositoryTransaksi,
                aplikasiSewaTenda().container.repositoryPelanggan,
                aplikasiSewaTenda().container.repositoryUnitAlat
            )
        }
        initializer {
            StrukViewModel(
                this.createSavedStateHandle(),
                aplikasiSewaTenda().container.repositoryTransaksi
            )
        }

        // ---- pengembalian ----
        initializer {
            PengembalianListViewModel(aplikasiSewaTenda().container.repositoryPengembalian)
        }
        initializer {
            PengembalianEntryViewModel(
                this.createSavedStateHandle(),
                aplikasiSewaTenda().container.repositoryPengembalian,
                aplikasiSewaTenda().container.repositoryTransaksi
            )
        }
        initializer {
            PengembalianDetailViewModel(
                this.createSavedStateHandle(),
                aplikasiSewaTenda().container.repositoryPengembalian
            )
        }
        initializer {
            PengembalianEditViewModel(
                this.createSavedStateHandle(),
                aplikasiSewaTenda().container.repositoryPengembalian,
                aplikasiSewaTenda().container.repositoryTransaksi
            )
        }

        // ---- laporan ----
        initializer { LaporanViewModel(aplikasiSewaTenda().container.repositoryLaporan) }
    }
}
