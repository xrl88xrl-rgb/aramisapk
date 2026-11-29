package com.oncologia.tumormama.data.repository

import com.oncologia.tumormama.domain.model.ApiWriteResponse
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

/**
 * Normaliza errores del backend PHP que pueden llegar como `{error: "..."}` o `{ok: false, mensaje: "..."}`.
 */
object ApiErrorParser {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun parseThrowable(t: Throwable, fallback: String = "Error de comunicación con el servidor."): String {
        return when (t) {
            is HttpException -> {
                if (t.code() == 401) {
                    "Sesión expirada."
                } else {
                    val body = t.response()?.errorBody()?.string().orEmpty()
                    extractMessage(body) ?: "Error del servidor (${t.code()})."
                }
            }
            is IOException -> "Sin conexión con el servidor clínico. Verifique su red."
            else -> t.message?.takeIf { it.isNotBlank() } ?: fallback
        }
    }

    fun extractMessage(rawJson: String): String? {
        if (rawJson.isBlank()) return null
        return runCatching {
            val parsed = json.decodeFromString<ApiWriteResponse>(rawJson)
            parsed.error?.takeIf { it.isNotBlank() }
                ?: parsed.mensaje?.takeIf { it.isNotBlank() }
        }.getOrNull()
    }
}
