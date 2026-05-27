/**
 * ============================================================
 * QXK24 SDK
 * ============================================================
 * Module      : Types
 * Platform    : Android (Kotlin)
 * QXK24       : Kernel v1.7.0
 * Founder     : Masa Bayu
 * Created     : 2026-05-27
 * ============================================================
 * CONSTITUTIONAL DECLARATION:
 * This module operates under the Alamtologi Constitutional
 * Framework. All actions are governed by QXK24. Knowledge
 * belongs to no human. It flows like water to all.
 * ============================================================
 */

package com.qxk24.sdk

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

enum class QXDecision { ALLOW, REVIEW, BLOCK }

enum class QXEra {
    @SerialName("ERA_1") ERA_1,
    @SerialName("ERA_2") ERA_2,
    @SerialName("ERA_3") ERA_3,
}

@Serializable
data class QXGovernContext(
    val userId: String,
    val userRole: String,
    val module: String,
    val targetId: String? = null,
    val targetType: String? = null,
    val era: QXEra? = null,
    val platform: String? = null,
    val auditId: String? = null,
    val metadata: Map<String, String>? = null,
)

data class QXGovernResult(
    val decision: QXDecision,
    val reason: String? = null,
    val requiresOverride: Boolean = false,
    val constitutionalBasis: String? = null,
    val level: Int? = null,
    val auditId: String? = null,
    val era: QXEra? = null,
    val kernelVersion: String? = null,
) {
    val isAllowed: Boolean get() = decision == QXDecision.ALLOW
    val isReview: Boolean get() = decision == QXDecision.REVIEW
    val isBlocked: Boolean get() = decision == QXDecision.BLOCK
}

@Serializable
data class QXHeartbeat(
    val success: Boolean = true,
    val era: QXEra = QXEra.ERA_1,
    val kernelVersion: String = "v1.7.0",
    val bridgeStatus: String = "unknown",
    val timestamp: String = "",
    val latency: Int? = null,
    val knowledgeHash: String? = null,
    val sealedAt: String? = null,
)

@Serializable
data class QXAuditSyncResult(
    val success: Boolean,
    val synced: Int,
    val failed: Int,
    val message: String? = null,
    val error: String? = null,
)

class QXBlockedException(val result: QXGovernResult) :
    Exception(result.reason ?: "Constitutional BLOCK")

class QXReviewRequiredException(val result: QXGovernResult) :
    Exception(result.reason ?: "Constitutional REVIEW required")

typealias QXAuditEvent = JsonObject
