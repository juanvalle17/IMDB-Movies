package com.example.appimdb.auth

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

sealed class ResultState {
    data object Idle : ResultState()
    data class Success(val token: String) : ResultState()
    data class Error(val message: String) : ResultState()
    data object Registered : ResultState()
}

class AuthViewModel(
    private val repo: LocalAuthRepository,
    private val session: SessionManager
) : ViewModel() {

    private val _loginState = MutableStateFlow<ResultState>(ResultState.Idle)
    val loginState: StateFlow<ResultState> = _loginState

    fun login(username: String, password: String) {
        when {
            username.isBlank() -> _loginState.value = ResultState.Error("Usuario requerido")
            password.length < 6 -> _loginState.value = ResultState.Error("La contraseña debe tener al menos 6 caracteres")
            repo.login(username, password) -> {
                val token = UUID.randomUUID().toString()
                session.saveAuthToken(token)
                _loginState.value = ResultState.Success(token)
            }
            else -> _loginState.value = ResultState.Error("Credenciales inválidas")
        }
    }

    fun logout() {
        session.clearSession()
        _loginState.value = ResultState.Idle
    }

    fun register(username: String, password: String) {
        when {
            username.isBlank() -> _loginState.value = ResultState.Error("Usuario requerido")
            password.length < 6 -> _loginState.value = ResultState.Error("La contraseña debe tener al menos 6 caracteres")
            repo.register(username, password) -> {
                // Registro exitoso: NO iniciar sesión automáticamente
                _loginState.value = ResultState.Registered
            }
            else -> _loginState.value = ResultState.Error("Usuario ya existe")
        }
    }
}