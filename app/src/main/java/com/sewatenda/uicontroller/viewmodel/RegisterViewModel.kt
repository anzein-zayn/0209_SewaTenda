package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.repositori.RepositoryAuth
import kotlinx.coroutines.launch

class RegisterViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {
    var nama by mutableStateOf("")
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var konfirmasi by mutableStateOf("")
    var status by mutableStateOf<StatusLogin>(StatusLogin.Idle)
        private set

    fun daftar(onSuccess: () -> Unit) {
        if (password != konfirmasi) {
            status = StatusLogin.Error("Konfirmasi password tidak sama")
            return
        }
        viewModelScope.launch {
            status = StatusLogin.Loading
            status = try {
                repositoryAuth.register(nama.trim(), email.trim(), password)
                onSuccess()
                StatusLogin.Idle
            } catch (e: Exception) {
                StatusLogin.Error(e.message ?: "Registrasi gagal")
            }
        }
    }
}
