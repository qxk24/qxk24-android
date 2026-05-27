/**
 * ============================================================
 * QXK24 SDK
 * ============================================================
 * Module      : HTTP
 * Platform    : Android (Kotlin)
 * QXK24       : Kernel v1.7.0
 * Founder     : Masa Bayu
 * Created     : 2026-05-27
 * ============================================================
 */

package com.qxk24.sdk

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

internal object QXK24Http {
    private val json = Json { ignoreUnknownKeys = true }
    private val mediaType = "application/json".toMediaType()

    private fun client(): OkHttpClient {
        val timeout = QXK24Config.require().timeoutSeconds
        return OkHttpClient.Builder()
            .connectTimeout(timeout, TimeUnit.SECONDS)
            .readTimeout(timeout, TimeUnit.SECONDS)
            .writeTimeout(timeout, TimeUnit.SECONDS)
            .build()
    }

    private fun url(path: String): String {
        val base = QXK24Config.require().baseUrl.trimEnd('/')
        val p = if (path.startsWith("/")) path else "/$path"
        return base + p
    }

    suspend inline fun <reified T> get(path: String, auth: Boolean = true): T {
        val config = QXK24Config.require()
        val builder = Request.Builder()
            .url(url(path))
            .get()
            .header("Accept", "application/json")
            .header("X-App-Source", config.appSource)
            .header("X-QXK24-Kernel", QXK24Config.KERNEL_VERSION)
        if (auth) {
            builder.header("Authorization", QXK24Config.authorizationHeader())
        }
        return execute(builder.build())
    }

    suspend inline fun <reified T, reified B> post(
        path: String,
        body: B,
        auth: Boolean = true,
        auditId: String? = null,
    ): T {
        val config = QXK24Config.require()
        val payload = json.encodeToString(body)
        val builder = Request.Builder()
            .url(url(path))
            .post(payload.toRequestBody(mediaType))
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .header("X-App-Source", config.appSource)
            .header("X-QXK24-Kernel", QXK24Config.KERNEL_VERSION)
        if (auditId != null) builder.header("X-QXK24-Audit-ID", auditId)
        if (auth) {
            builder.header("Authorization", QXK24Config.authorizationHeader())
        }
        return execute(builder.build())
    }

    suspend inline fun <reified T> postJson(path: String, jsonBody: String, auth: Boolean = true): T {
        val config = QXK24Config.require()
        val builder = Request.Builder()
            .url(url(path))
            .post(jsonBody.toRequestBody(mediaType))
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .header("X-App-Source", config.appSource)
            .header("X-QXK24-Kernel", QXK24Config.KERNEL_VERSION)
        if (auth) {
            builder.header("Authorization", QXK24Config.authorizationHeader())
        }
        return execute(builder.build())
    }

    suspend inline fun <reified T> execute(request: Request): T = withContext(Dispatchers.IO) {
        client().newCall(request).execute().use { response ->
            val text = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                error("[QXK24] HTTP ${response.code}: $text")
            }
            json.decodeFromString<T>(text)
        }
    }
}
