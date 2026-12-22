package com.sewatenda.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sewatenda.repositori.RepositoryAuth
import kotlinx.coroutines.launch

class LoginViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var status by mutableStateOf<StatusLogin>(StatusLogin.Idle)
        private set

    fun login(onSuccess: () -> Unit) {
        viewModelScope.launch {
            status = StatusLogin.Loading
            status = try {
                repositoryAuth.login(email.trim(), password)
                onSuccess()
                StatusLogin.Idle
            } catch (e: Exception) {
                StatusLogin.Error(e.message ?: "Login gagal")
            }
        }
    }
}
