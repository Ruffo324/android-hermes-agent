package com.ruffo.androidhermes.core.model

import kotlinx.serialization.Serializable

/** Stable identifier for the party requesting or executing an action. */
@Serializable
data class Actor(
    val id: String,
    val displayName: String? = null,
    val type: String = "client",
)

@Serializable
enum class RiskTier {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL,
}

@Serializable
enum class ApprovalMode {
    NEVER,
    RISK_BASED,
    ALWAYS,
}

/** Scope granted to a client for a capability. */
@Serializable
data class CapabilityScope(
    val capability: String,
    val clientId: String,
    val endpointId: String? = null,
    val allowedRiskTier: RiskTier = RiskTier.LOW,
    val approvalMode: ApprovalMode = ApprovalMode.RISK_BASED,
    val grantedAtEpochMillis: Long = 0L,
    val expiresAtEpochMillis: Long? = null,
    val revokedAtEpochMillis: Long? = null,
) {
    fun isActive(nowEpochMillis: Long): Boolean =
        revokedAtEpochMillis == null && (expiresAtEpochMillis == null || expiresAtEpochMillis > nowEpochMillis)
}

@Serializable
data class PolicySnapshot(
    val scopes: List<CapabilityScope> = emptyList(),
    val defaultApprovalMode: ApprovalMode = ApprovalMode.RISK_BASED,
    val highRiskRequiresApproval: Boolean = true,
    val criticalRiskDenied: Boolean = true,
    val version: Long = 1L,
)

@Serializable
data class ActionRequest(
    val id: String,
    val capability: String,
    val actor: Actor,
    val clientId: String,
    val endpointId: String? = null,
    val riskTier: RiskTier = RiskTier.LOW,
    val parameters: Map<String, String> = emptyMap(),
    val createdAtEpochMillis: Long = 0L,
)

@Serializable
data class ActionResult(
    val requestId: String,
    val success: Boolean,
    val message: String? = null,
    val output: Map<String, String> = emptyMap(),
    val completedAtEpochMillis: Long = 0L,
) {
    companion object {
        fun success(
            requestId: String,
            message: String? = null,
            output: Map<String, String> = emptyMap(),
            completedAtEpochMillis: Long = 0L,
        ): ActionResult = ActionResult(requestId, true, message, output, completedAtEpochMillis)

        fun failure(
            requestId: String,
            message: String,
            completedAtEpochMillis: Long = 0L,
        ): ActionResult = ActionResult(requestId, false, message, emptyMap(), completedAtEpochMillis)
    }
}

@Serializable
data class AuditEvent(
    val id: String,
    val requestId: String,
    val capability: String,
    val actor: Actor,
    val clientId: String,
    val endpointId: String? = null,
    val outcome: String,
    val message: String? = null,
    val occurredAtEpochMillis: Long = 0L,
)
