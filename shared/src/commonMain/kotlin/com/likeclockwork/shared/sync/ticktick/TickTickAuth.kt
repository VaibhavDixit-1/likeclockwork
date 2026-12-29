package com.likeclockwork.shared.sync.ticktick

import com.likeclockwork.shared.sync.SecretStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object TickTickAuth {

    private const val KEY_CLIENT_ID = "ticktick.client_id"
    private const val KEY_CLIENT_SECRET = "ticktick.client_secret"
    private const val KEY_REDIRECT_URI = "ticktick.redirect_uri"
    private const val KEY_ACCESS_TOKEN = "ticktick.access_token"

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun saveConfig(config: TickTickConfig) {
        SecretStore.put(KEY_CLIENT_ID, config.clientId.trim())
        SecretStore.put(KEY_CLIENT_SECRET, config.clientSecret.trim())
        SecretStore.put(KEY_REDIRECT_URI, config.redirectUri.trim())
    }

    suspend fun getConfig(): TickTickConfig? {
        val clientId = SecretStore.get(KEY_CLIENT_ID)?.takeIf { it.isNotBlank() } ?: return null
        val clientSecret = SecretStore.get(KEY_CLIENT_SECRET)?.takeIf { it.isNotBlank() } ?: return null
        val redirectUri = SecretStore.get(KEY_REDIRECT_URI)?.takeIf { it.isNotBlank() }
            ?: "likeclockwork://ticktick-oauth"
        return TickTickConfig(clientId, clientSecret, redirectUri)
    }

    suspend fun getAccessToken(): String? = SecretStore.get(KEY_ACCESS_TOKEN)?.takeIf { it.isNotBlank() }

    suspend fun isSignedIn(): Boolean = getAccessToken() != null

    suspend fun disconnect() {
        SecretStore.put(KEY_ACCESS_TOKEN, null)
    }

    fun buildAuthorizeUrl(config: TickTickConfig, state: String): String {
        val enc = { s: String -> URLEncoder.encode(s, "UTF-8") }
        return "https://ticktick.com/oauth/authorize" +
            "?scope=${enc("tasks:write tasks:read")}" +
            "&client_id=${enc(config.clientId)}" +
            "&state=${enc(state)}" +
            "&redirect_uri=${enc(config.redirectUri)}" +
            "&response_type=code"
    }

    suspend fun exchangeCodeForToken(code: String): TickTickTokenResponse = withContext(Dispatchers.IO) {
        val config = getConfig() ?: error("TickTick client id/secret not configured")
        val enc = { s: String -> URLEncoder.encode(s, "UTF-8") }
        val body = "client_id=${enc(config.clientId)}" +
            "&client_secret=${enc(config.clientSecret)}" +
            "&code=${enc(code.trim())}" +
            "&grant_type=authorization_code" +
            "&redirect_uri=${enc(config.redirectUri)}"

        val conn = (URL("https://ticktick.com/oauth/token").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 15_000
            readTimeout = 20_000
            setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
        }
        conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
        val status = conn.responseCode
        val text = (if (status in 200..299) conn.inputStream else conn.errorStream)
            ?.bufferedReader()?.use { it.readText() }.orEmpty()
        if (status !in 200..299) {
            error("TickTick OAuth failed ($status): $text")
        }
        val token = json.decodeFromString<TickTickTokenResponse>(text)
        SecretStore.put(KEY_ACCESS_TOKEN, token.access_token)
        token
    }
}
