package com.oncologia.tumormama.data.remote

import android.content.SharedPreferences
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
private data class StoredCookie(
    val name: String,
    val value: String,
    val expiresAt: Long,
    val domain: String,
    val path: String,
    val secure: Boolean,
    val httpOnly: Boolean,
    val hostOnly: Boolean
) {
    fun toOkHttpCookie(): Cookie {
        val builder = Cookie.Builder()
            .name(name)
            .value(value)
            .expiresAt(expiresAt)
            .path(path)
        if (hostOnly) builder.hostOnlyDomain(domain) else builder.domain(domain)
        if (secure) builder.secure()
        if (httpOnly) builder.httpOnly()
        return builder.build()
    }

    companion object {
        fun from(cookie: Cookie): StoredCookie = StoredCookie(
            name = cookie.name,
            value = cookie.value,
            expiresAt = cookie.expiresAt,
            domain = cookie.domain,
            path = cookie.path,
            secure = cookie.secure,
            httpOnly = cookie.httpOnly,
            hostOnly = cookie.hostOnly
        )
    }
}

/**
 * CookieJar persistente y cifrado en EncryptedSharedPreferences para PHPSESSID.
 */
@Singleton
class PersistentEncryptedCookieJar @Inject constructor(
    private val encryptedPrefs: SharedPreferences,
    private val json: Json
) : CookieJar {

    private val lock = Any()
    private val cache = mutableMapOf<String, MutableList<Cookie>>()

    init {
        cargarDesdePreferencias()
    }

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        synchronized(lock) {
            val host = url.host
            val actuales = cache.getOrPut(host) { mutableListOf() }
            for (cookie in cookies) {
                actuales.removeAll { it.name == cookie.name && it.path == cookie.path }
                if (cookie.expiresAt >= System.currentTimeMillis()) {
                    actuales.add(cookie)
                }
            }
            persistir()
        }
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        synchronized(lock) {
            val now = System.currentTimeMillis()
            val validas = mutableListOf<Cookie>()
            var huboCambios = false
            cache.values.forEach { list ->
                val iterator = list.iterator()
                while (iterator.hasNext()) {
                    val cookie = iterator.next()
                    if (cookie.expiresAt < now) {
                        iterator.remove()
                        huboCambios = true
                    } else if (cookie.matches(url)) {
                        validas.add(cookie)
                    }
                }
            }
            if (huboCambios) persistir()
            return validas
        }
    }

    fun clear() {
        synchronized(lock) {
            cache.clear()
            encryptedPrefs.edit().remove(KEY_COOKIES).apply()
        }
    }

    private fun cargarDesdePreferencias() {
        val raw = encryptedPrefs.getString(KEY_COOKIES, null) ?: return
        runCatching {
            val stored = json.decodeFromString<Map<String, List<StoredCookie>>>(raw)
            stored.forEach { (host, items) ->
                cache[host] = items.map { it.toOkHttpCookie() }.toMutableList()
            }
        }
    }

    private fun persistir() {
        val serializable = cache.mapValues { (_, list) ->
            list.map { StoredCookie.from(it) }
        }
        encryptedPrefs.edit()
            .putString(KEY_COOKIES, json.encodeToString(serializable))
            .apply()
    }

    companion object {
        private const val KEY_COOKIES = "encrypted_php_cookies"
    }
}
