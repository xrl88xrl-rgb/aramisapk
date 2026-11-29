package com.oncologia.tumormama.data.repository

import com.oncologia.tumormama.data.local.SessionManager
import com.oncologia.tumormama.data.local.SesionUsuario
import com.oncologia.tumormama.data.remote.PersistentEncryptedCookieJar
import com.oncologia.tumormama.data.remote.TumorApiService
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val api: TumorApiService,
    private val sessionManager: SessionManager,
    private val cookieJar: PersistentEncryptedCookieJar
) {
    val sesion: StateFlow<SesionUsuario> = sessionManager.sesion

    suspend fun login(usuario: String, password: String, rol: String): Result<SesionUsuario> {
        return runCatching {
            val response = api.login(
                usuario = usuario.trim(),
                password = password,
                rol = rol
            )
            if (!response.ok || response.rol.isNullOrBlank() || !response.rol.equals(rol, ignoreCase = true)) {
                cookieJar.clear()
                throw IllegalStateException("Usuario, contraseña o rol incorrectos.")
            }
            val nombre = response.nombre?.takeIf { it.isNotBlank() } ?: usuario.trim()
            sessionManager.guardarSesion(
                usuario = usuario.trim(),
                nombre = nombre,
                rol = response.rol
            )
            sessionManager.sesion.value
        }.recoverCatching { err ->
            if (err is IllegalStateException) throw err
            throw IllegalStateException(
                ApiErrorParser.parseThrowable(err, "Usuario, contraseña o rol incorrectos.")
            )
        }
    }

    suspend fun logout() {
        runCatching { api.logout() }
        cookieJar.clear()
        sessionManager.cerrarSesion()
    }
}
