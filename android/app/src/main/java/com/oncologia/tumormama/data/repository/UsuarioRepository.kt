package com.oncologia.tumormama.data.repository

import com.oncologia.tumormama.data.remote.TumorApiService
import com.oncologia.tumormama.domain.model.UsuarioDto
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UsuarioRepository @Inject constructor(
    private val api: TumorApiService
) {
    suspend fun obtenerUsuarios(): Result<List<UsuarioDto>> {
        return runCatching {
            val res = api.obtenerUsuarios()
            val errorMsg = res.error ?: res.mensaje
            if (!errorMsg.isNullOrBlank() && res.data.isEmpty()) {
                throw IllegalStateException(errorMsg)
            }
            res.data
        }.recoverCatching { err ->
            throw IllegalStateException(ApiErrorParser.parseThrowable(err))
        }
    }

    suspend fun guardarUsuario(
        id: Int?,
        usuario: String,
        nombre: String,
        password: String,
        password2: String,
        rol: String
    ): Result<String> {
        return runCatching {
            val campos = buildMap {
                if (id != null) put("id", id.toString())
                put("usuario", usuario.trim())
                put("nombre", nombre.trim())
                put("password", password)
                put("password2", password2)
                put("rol", rol)
            }
            val res = api.guardarUsuario(campos)
            if (!res.ok) {
                throw IllegalStateException(res.error ?: res.mensaje ?: "No se pudo guardar el usuario.")
            }
            res.mensaje ?: "Usuario guardado correctamente."
        }.recoverCatching { err ->
            throw IllegalStateException(ApiErrorParser.parseThrowable(err))
        }
    }

    suspend fun eliminarUsuario(id: Int): Result<String> {
        return runCatching {
            val res = api.eliminarUsuario(id)
            if (!res.ok) {
                throw IllegalStateException(res.error ?: res.mensaje ?: "No se pudo eliminar el usuario.")
            }
            res.mensaje ?: "Usuario eliminado."
        }.recoverCatching { err ->
            throw IllegalStateException(ApiErrorParser.parseThrowable(err))
        }
    }
}
