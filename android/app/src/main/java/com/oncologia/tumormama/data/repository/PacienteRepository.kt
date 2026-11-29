package com.oncologia.tumormama.data.repository

import com.oncologia.tumormama.data.remote.TumorApiService
import com.oncologia.tumormama.domain.model.PacienteDetalle
import com.oncologia.tumormama.domain.model.PacienteFormulario
import com.oncologia.tumormama.domain.model.PacienteResumen
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PacienteRepository @Inject constructor(
    private val api: TumorApiService
) {
    private val cacheMutex = Mutex()
    private val detalleCache = mutableMapOf<Int, PacienteDetalle>()

    suspend fun obtenerPacientes(): Result<List<PacienteResumen>> {
        return runCatching {
            val res = api.obtenerPacientes()
            val errorMsg = res.error ?: res.mensaje
            if (!errorMsg.isNullOrBlank() && res.data.isEmpty()) {
                throw IllegalStateException(errorMsg)
            }
            res.data
        }.recoverCatching { err ->
            throw IllegalStateException(ApiErrorParser.parseThrowable(err))
        }
    }

    suspend fun obtenerDetalle(id: Int, forzarRecarga: Boolean = false): Result<PacienteDetalle> {
        if (!forzarRecarga) {
            cacheMutex.withLock {
                detalleCache[id]?.let { return Result.success(it) }
            }
        }
        return runCatching {
            val res = api.obtenerPacienteDetalle(id)
            val detalle = res.registro
                ?: throw IllegalStateException(res.error ?: res.mensaje ?: "Registro no encontrado.")
            cacheMutex.withLock {
                detalleCache[id] = detalle
            }
            detalle
        }.recoverCatching { err ->
            throw IllegalStateException(ApiErrorParser.parseThrowable(err))
        }
    }

    suspend fun guardarPaciente(formulario: PacienteFormulario): Result<Int?> {
        return runCatching {
            val res = api.guardarPaciente(formulario.toFormMap())
            if (!res.ok) {
                throw IllegalStateException(res.error ?: res.mensaje ?: "No se pudo guardar el registro.")
            }
            val idAfectado = res.id ?: formulario.id
            if (idAfectado != null) {
                cacheMutex.withLock { detalleCache.remove(idAfectado) }
            }
            idAfectado
        }.recoverCatching { err ->
            throw IllegalStateException(ApiErrorParser.parseThrowable(err))
        }
    }

    suspend fun eliminarPaciente(id: Int): Result<String> {
        return runCatching {
            val res = api.eliminarPaciente(id)
            if (!res.ok) {
                throw IllegalStateException(res.error ?: res.mensaje ?: "No se pudo eliminar el paciente.")
            }
            cacheMutex.withLock { detalleCache.remove(id) }
            res.mensaje ?: "Paciente eliminado correctamente."
        }.recoverCatching { err ->
            throw IllegalStateException(ApiErrorParser.parseThrowable(err))
        }
    }

    suspend fun limpiarCache() {
        cacheMutex.withLock { detalleCache.clear() }
    }
}
