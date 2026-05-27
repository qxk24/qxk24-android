/**
 * ============================================================
 * QXK24 SDK
 * ============================================================
 * Module      : Constitutional Client
 * Platform    : Android (Kotlin)
 * QXK24       : Kernel v1.7.0
 * Founder     : Masa Bayu
 * Created     : 2026-05-27
 * ============================================================
 */

package com.qxk24.sdk

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

@Serializable
private data class GovernBody(
    val flow: String,
    val action: String,
    val context: QXGovernContext,
    val requestId: String? = null,
)

@Serializable
private data class GovernPayload(
    val decision: String,
    val message: String? = null,
    val judgment: String? = null,
    val reason: String? = null,
    @SerialName("requires_override") val requiresOverride: Boolean? = null,
    @SerialName("constitutional_basis") val constitutionalBasis: String? = null,
    val level: Int? = null,
    val auditId: String? = null,
    val era: String? = null,
    val kernelVersion: String? = null,
)

@Serializable
private data class GovernResponse(
    val success: Boolean? = null,
    val result: GovernPayload? = null,
    val data: GovernPayload? = null,
)

class QXK24Client {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun govern(
        flow: String,
        action: String,
        context: QXGovernContext,
        requestId: String? = null,
    ): QXGovernResult {
        return try {
            val response: GovernResponse = QXK24Http.post(
                path = "/api/constitutional/govern",
                body = GovernBody(flow, action, context, requestId),
                auditId = requestId,
            )
            val payload = response.result ?: response.data
                ?: error("[QXK24] govern() returned no payload")
            mapPayload(payload)
        } catch (e: Exception) {
            if (QXK24Config.require().offlineFallback) {
                QXGovernResult(
                    decision = QXDecision.ALLOW,
                    reason = "Kernel offline — local fallback",
                )
            } else {
                throw e
            }
        }
    }

    suspend fun heartbeat(includeAuth: Boolean = false): QXHeartbeat =
        QXK24Http.get("/api/qms/engine/heartbeat", auth = includeAuth)

    suspend fun syncAudit(events: List<QXAuditEvent>): QXAuditSyncResult {
        val body = json.encodeToString(ListSerializer(QXAuditEvent.serializer()), events)
        return QXK24Http.postJson("/api/qms/audit/sync", body)
    }

    suspend fun <T> governedPerform(
        flow: String,
        action: String,
        context: QXGovernContext,
        allowReview: Boolean = false,
        work: suspend () -> T,
    ): Pair<QXGovernResult, T> {
        val result = govern(flow, action, context)
        if (result.isBlocked) throw QXBlockedException(result)
        if (result.isReview && !allowReview) throw QXReviewRequiredException(result)
        return result to work()
    }

    private fun mapPayload(p: GovernPayload): QXGovernResult {
        val decision = runCatching { QXDecision.valueOf(p.decision) }
            .getOrDefault(QXDecision.REVIEW)
        return QXGovernResult(
            decision = decision,
            reason = p.reason ?: p.message,
            requiresOverride = p.requiresOverride ?: (decision == QXDecision.REVIEW),
            constitutionalBasis = p.constitutionalBasis ?: p.judgment,
            level = p.level,
            auditId = p.auditId,
            era = p.era?.let { runCatching { QXEra.valueOf(it) }.getOrNull() },
            kernelVersion = p.kernelVersion,
        )
    }
}
