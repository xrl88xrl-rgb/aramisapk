package com.oncologia.tumormama.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oncologia.tumormama.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val usuario: String = "",
    val password: String = "",
    val rol: String = "Administrador",
    val cargando: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onUsuarioChanged(valor: String) {
        _uiState.update { it.copy(usuario = valor, error = null) }
    }

    fun onPasswordChanged(valor: String) {
        _uiState.update { it.copy(password = valor, error = null) }
    }

    fun onRolChanged(valor: String) {
        _uiState.update { it.copy(rol = valor, error = null) }
    }

    fun iniciarSesion() {
        val estado = _uiState.value
        if (estado.usuario.isBlank() || estado.password.isBlank()) {
            _uiState.update { it.copy(error = "Usuario, contraseña o rol incorrectos.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            val result = authRepository.login(estado.usuario, estado.password, estado.rol)
            _uiState.update { current ->
                if (result.isSuccess) {
                    current.copy(cargando = false, password = "", error = null)
                } else {
                    current.copy(
                        cargando = false,
                        error = result.exceptionOrNull()?.message ?: "Usuario, contraseña o rol incorrectos."
                    )
                }
            }
        }
    }
}
