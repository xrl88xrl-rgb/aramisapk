package com.oncologia.tumormama.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oncologia.tumormama.data.local.SessionManager
import com.oncologia.tumormama.data.repository.UsuarioRepository
import com.oncologia.tumormama.domain.model.UsuarioDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UsuariosUiState(
    val usuarios: List<UsuarioDto> = emptyList(),
    val usuarioActualLogin: String = "",
    val cargando: Boolean = false,
    val guardando: Boolean = false,
    val error: String? = null,
    val mensajeSnackbar: String? = null
)

@HiltViewModel
class UsuariosViewModel @Inject constructor(
    private val repository: UsuarioRepository,
    sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        UsuariosUiState(usuarioActualLogin = sessionManager.sesion.value.usuario)
    )
    val uiState: StateFlow<UsuariosUiState> = _uiState.asStateFlow()

    private val regexUsuario = Regex("^[A-Za-z0-9._-]{3,50}$")

    init {
        cargarUsuarios()
    }

    fun cargarUsuarios() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            val res = repository.obtenerUsuarios()
            _uiState.update { current ->
                if (res.isSuccess) {
                    current.copy(cargando = false, usuarios = res.getOrDefault(emptyList()))
                } else {
                    current.copy(
                        cargando = false,
                        error = res.exceptionOrNull()?.message ?: "Error al cargar usuarios."
                    )
                }
            }
        }
    }

    fun validarYGuardarUsuario(
        id: Int?,
        usuario: String,
        nombre: String,
        password: String,
        password2: String,
        rol: String,
        onExito: () -> Unit
    ): String? {
        val u = usuario.trim()
        val n = nombre.trim()
        if (!regexUsuario.matches(u)) {
            return "El usuario debe tener entre 3 y 50 caracteres válidos [A-Za-z0-9._-]."
        }
        if (n.isBlank() || n.length > 100) {
            return "El nombre es obligatorio (máximo 100 caracteres)."
        }
        if (id == null) {
            if (password.length !in 6..72) {
                return "La contraseña debe tener entre 6 y 72 caracteres."
            }
            if (password != password2) {
                return "Las contraseñas no coinciden."
            }
        } else if (password.isNotEmpty() || password2.isNotEmpty()) {
            if (password.length !in 6..72) {
                return "La nueva contraseña debe tener entre 6 y 72 caracteres."
            }
            if (password != password2) {
                return "Las contraseñas no coinciden."
            }
        }

        val listaActual = _uiState.value.usuarios
        val actual = listaActual.find { it.id == id }
        if (actual != null && actual.usuario.equals(_uiState.value.usuarioActualLogin, ignoreCase = true) &&
            !rol.equals("Administrador", ignoreCase = true)
        ) {
            return "No puede quitarse el rol Administrador a sí mismo."
        }

        if (actual != null && actual.rol.equals(rol, ignoreCase = true).not()) {
            val admins = listaActual.count { it.rol.equals("Administrador", ignoreCase = true) }
            val users = listaActual.count { it.rol.equals("Usuario", ignoreCase = true) }
            if (actual.rol.equals("Administrador", ignoreCase = true) && admins <= 1) {
                return "Siempre debe permanecer al menos un Administrador."
            }
            if (actual.rol.equals("Usuario", ignoreCase = true) && users <= 1) {
                return "Siempre debe permanecer al menos un Usuario estándar."
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true) }
            val res = repository.guardarUsuario(id, u, n, password, password2, rol)
            _uiState.update { it.copy(guardando = false) }
            if (res.isSuccess) {
                _uiState.update { it.copy(mensajeSnackbar = res.getOrNull() ?: "Usuario guardado.") }
                cargarUsuarios()
                onExito()
            } else {
                _uiState.update {
                    it.copy(mensajeSnackbar = res.exceptionOrNull()?.message ?: "Error al guardar usuario.")
                }
            }
        }
        return null
    }

    fun eliminarUsuario(target: UsuarioDto) {
        val targetId = target.id ?: return
        val lista = _uiState.value.usuarios
        if (target.usuario.equals(_uiState.value.usuarioActualLogin, ignoreCase = true)) {
            _uiState.update { it.copy(mensajeSnackbar = "No puede eliminarse a sí mismo.") }
            return
        }
        val admins = lista.count { it.rol.equals("Administrador", ignoreCase = true) }
        val users = lista.count { it.rol.equals("Usuario", ignoreCase = true) }
        if (target.rol.equals("Administrador", ignoreCase = true) && admins <= 1) {
            _uiState.update { it.copy(mensajeSnackbar = "Debe existir al menos un Administrador.") }
            return
        }
        if (target.rol.equals("Usuario", ignoreCase = true) && users <= 1) {
            _uiState.update { it.copy(mensajeSnackbar = "Debe existir al menos un Usuario estándar.") }
            return
        }

        viewModelScope.launch {
            val res = repository.eliminarUsuario(targetId)
            if (res.isSuccess) {
                _uiState.update {
                    it.copy(
                        usuarios = it.usuarios.filterNot { u -> u.id == targetId },
                        mensajeSnackbar = res.getOrNull() ?: "Usuario eliminado."
                    )
                }
            } else {
                _uiState.update {
                    it.copy(mensajeSnackbar = res.exceptionOrNull()?.message ?: "Error al eliminar usuario.")
                }
            }
        }
    }

    fun limpiarSnackbar() {
        _uiState.update { it.copy(mensajeSnackbar = null) }
    }
}
