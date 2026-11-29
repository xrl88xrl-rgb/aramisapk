package com.oncologia.tumormama.data.remote

import com.oncologia.tumormama.data.local.SessionManager
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Intercepta respuestas HTTP 401 ("Sesión expirada"), limpia cookies/sesión y dispara retorno al login.
 */
@Singleton
class SessionAuthInterceptor @Inject constructor(
    private val sessionManager: SessionManager,
    private val cookieJar: PersistentEncryptedCookieJar
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)
        if (response.code == 401 && !request.url.encodedPath.endsWith("login_api.php")) {
            cookieJar.clear()
            sessionManager.cerrarSesion("Sesión expirada. Inicie sesión nuevamente.")
        }
        return response
    }
}
