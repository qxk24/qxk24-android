/**
 * ============================================================
 * QXK24 SDK
 * ============================================================
 * Module      : Configuration
 * Platform    : Android (Kotlin)
 * QXK24       : Kernel v1.7.0
 * Founder     : Masa Bayu
 * Created     : 2026-05-27
 * ============================================================
 */

package com.qxk24.sdk

sealed class QXAuth {
    data class Jwt(val getToken: suspend () -> String) : QXAuth()
    data class ApiKey(val key: String) : QXAuth()
}

data class QXK24Configuration(
    val baseUrl: String = DEFAULT_BASE_URL,
    val auth: QXAuth,
    val appSource: String = "QXK24-SDK-Android",
    val timeoutSeconds: Long = 10,
    val offlineFallback: Boolean = true,
)

object QXK24Config {
    const val DEFAULT_BASE_URL = "https://api.qiubbx.com"
    const val KERNEL_VERSION = "v1.7.0"

    @Volatile
    private var configuration: QXK24Configuration? = null

    fun configure(config: QXK24Configuration) {
        configuration = config
    }

    fun require(): QXK24Configuration =
        configuration ?: error("[QXK24] Call QXK24.configure() before use.")

    suspend fun authorizationHeader(): String = when (val auth = require().auth) {
        is QXAuth.Jwt -> {
            val token = auth.getToken().trim()
            require(token.isNotEmpty()) { "[QXK24] JWT token is empty" }
            "Bearer $token"
        }
        is QXAuth.ApiKey -> {
            val key = auth.key.trim()
            require(key.isNotEmpty()) { "[QXK24] API key is empty" }
            "ApiKey $key"
        }
    }
}
