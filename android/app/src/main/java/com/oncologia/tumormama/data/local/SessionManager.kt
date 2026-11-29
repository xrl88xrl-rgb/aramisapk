package com.oncologia.tumormama.data.local

import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class SesionUsuario(
    val autenticado: Boolean = false,
    val usuario: String = "",
    val nombre: String = "",
    val rol: String = ""
) {
    val esAdministrador: Boolean get() = rol.equals("Administrador", ignoreCase = true)
}

@Singleton
class SessionManager @Inject constructor(
    private val encryptedPrefs: SharedPreferences
) {
    private val _sesion = MutableStateFlow(cargarSesionInicial())
    val sesion: StateFlow<SesionUsuario> = _sesion.asStateFlow()

    private val _sesionExpiradaEvento = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val sesionExpiradaEvento: SharedFlow<String> = _sesionExpiradaEvento.asSharedFlow()

    private var ultimaActividadMs: Long = System.currentTimeMillis()

    private fun cargarSesionInicial(): SesionUsuario {
        val autenticado = encryptedPrefs.getBoolean(KEY_AUTH, false)
        val usuario = encryptedPrefs.getString(KEY_USER, "").orEmpty()
        val nombre = encryptedPrefs.getString(KEY_NAME, "").orEmpty()
        val rol = encryptedPrefs.getString(KEY_ROLE, "").orEmpty()
        return if (autenticado && usuario.isNotBlank()) {
            SesionUsuario(true, usuario, nombre, rol)
        } else {
            SesionUsuario(false)
        }
    }

    /**
     * Guarda metadatos de sesión en EncryptedSharedPreferences.
     * Nunca almacena la contraseña.
     */
    fun guardarSesion(usuario: String, nombre: String, rol: String) {
        encryptedPrefs.edit()
            .putBoolean(KEY_AUTH, true)
            .putString(KEY_USER, usuario)
            .putString(KEY_NAME, nombre)
            .putString(KEY_ROLE, rol)
            .apply()
        ultimaActividadMs = System.currentTimeMillis()
        _sesion.value = SesionUsuario(
            autenticado = true,
            usuario = usuario,
            nombre = nombre,
            rol = rol
        )
    }

    fun cerrarSesion(motivoExpiracion: String? = null) {
        encryptedPrefs.edit()
            .remove(KEY_AUTH)
            .remove(KEY_USER)
            .remove(KEY_NAME)
            .remove(KEY_ROLE)
            .apply()
        _sesion.value = SesionUsuario(autenticado = false)
        if (!motivoExpiracion.isNullOrBlank()) {
            _sesionExpiradaEvento.tryEmit(motivoExpiracion)
        }
    }

    fun registrarActividad() {
        ultimaActividadMs = System.currentTimeMillis()
    }

    fun haExpiradoInactividad(timeoutMs: Long = INACTIVITY_TIMEOUT_MS): Boolean {
        if (!_sesion.value.autenticado) return false
        return (System.currentTimeMillis() - ultimaActividadMs) >= timeoutMs
    }

    fun isBiometricEnabled(): Boolean =
        encryptedPrefs.getBoolean(KEY_BIOMETRIC_ENABLED, false)

    fun setBiometricEnabled(enabled: Boolean) {
        encryptedPrefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).apply()
    }

    companion object {
        const val INACTIVITY_TIMEOUT_MS = 5 * 60 * 1000L // 5 minutos
        private const val KEY_AUTH = "session_auth"
        private const val KEY_USER = "session_user"
        private const val KEY_NAME = "session_name"
        private const val KEY_ROLE = "session_role"
        private const val KEY_BIOMETRIC_ENABLED = "biometric_lock_enabled"
    }
}
