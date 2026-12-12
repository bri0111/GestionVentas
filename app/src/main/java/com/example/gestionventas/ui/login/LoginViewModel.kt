package com.example.gestionventas.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.gestionventas.data.local.UserRole
import com.example.gestionventas.data.repository.AuthRepository
import com.example.gestionventas.data.repository.SessionManager


class LoginViewModel(
    private val repo: AuthRepository = AuthRepository()
) : ViewModel() {

    var uiState by mutableStateOf(LoginUiState())
        private set

    fun onUsernameChange(value: String) {
        uiState = uiState.copy(username = value, error = null)
    }

    fun onPasswordChange(value: String) {
        uiState = uiState.copy(password = value, error = null)
    }

    fun submit(onSuccess: (UserRole) -> Unit) {
        uiState = uiState.copy(isLoading = true, error = null)
        val cred = repo.login(uiState.username.trim(), uiState.password)
        uiState = uiState.copy(isLoading = false)

        if (cred != null) {
            SessionManager.rolUsuario = cred.role
            SessionManager.usernameActual = cred.username
            onSuccess(cred.role)
        } else {
            uiState = uiState.copy(error = "Credenciales inválidas")
        }
    }
}