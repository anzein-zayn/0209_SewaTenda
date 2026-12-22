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
        initializer {
            HomeViewModel(
                aplikasiSewaTenda().container.repositoryAuth,
                aplikasiSewaTenda().container.repositoryLaporan
            )
        }
        initializer { KategoriListViewModel(aplikasiSewaTenda().container.repositoryKategori) }
        initializer { KategoriEntryViewModel(aplikasiSewaTenda().container.repositoryKategori) }
        initializer { UnitListViewModel(aplikasiSewaTenda().container.repositoryUnitAlat) }
        initializer { UnitEntryViewModel(aplikasiSewaTenda().container.repositoryUnitAlat) }
        initializer { PelangganListViewModel(aplikasiSewaTenda().container.repositoryPelanggan) }
        initializer { PelangganEntryViewModel(aplikasiSewaTenda().container.repositoryPelanggan) }
        initializer { TransaksiListViewModel(aplikasiSewaTenda().container.repositoryTransaksi) }
        initializer { TransaksiEntryViewModel(aplikasiSewaTenda().container.repositoryTransaksi) }
        initializer { PengembalianListViewModel(aplikasiSewaTenda().container.repositoryPengembalian) }
        initializer { PengembalianEntryViewModel(aplikasiSewaTenda().container.repositoryPengembalian) }
        initializer { LaporanViewModel(aplikasiSewaTenda().container.repositoryLaporan) }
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
        initializer {
            UnitDetailViewModel(
                this.createSavedStateHandle(),
                aplikasiSewaTenda().container.repositoryUnitAlat
            )
        }
        initializer {
            UnitEditViewModel(
                this.createSavedStateHandle(),
                aplikasiSewaTenda().container.repositoryUnitAlat
            )
        }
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
        initializer {
            TransaksiDetailViewModel(
                this.createSavedStateHandle(),
                aplikasiSewaTenda().container.repositoryTransaksi
            )
        }
        initializer {
            TransaksiEditViewModel(
                this.createSavedStateHandle(),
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
                aplikasiSewaTenda().container.repositoryPengembalian
            )
        }
    }
}
