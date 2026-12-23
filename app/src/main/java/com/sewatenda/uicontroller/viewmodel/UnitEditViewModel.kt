package com.sewatenda.uicontroller.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.sewatenda.repositori.RepositoryKategori
import com.sewatenda.repositori.RepositoryUnitAlat

class UnitEditViewModel(
    savedStateHandle: SavedStateHandle,
    repository: RepositoryUnitAlat,
    repositoryKategori: RepositoryKategori
) : UnitFormVm(repository, repositoryKategori, savedStateHandle.get<Int>("id") ?: 0)
