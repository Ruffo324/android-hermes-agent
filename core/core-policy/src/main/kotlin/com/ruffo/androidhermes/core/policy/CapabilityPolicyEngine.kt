package com.ruffo.androidhermes.core.policy

import com.ruffo.androidhermes.core.model.ActionRequest
import com.ruffo.androidhermes.core.model.ApprovalMode
import com.ruffo.androidhermes.core.model.CapabilityScope
import com.ruffo.androidhermes.core.model.PolicySnapshot
import com.ruffo.androidhermes.core.model.RiskTier

enum class PolicyDecision {
    ALLOW,
    DENY,
    REQUIRE_APPROVAL,
}

data class PolicyEvaluation(
    val decision: PolicyDecision,
    val reason: String,
    val matchedScope: CapabilityScope? = null,
)

class CapabilityPolicyEngine {
    fun evaluate(
        request: ActionRequest,
        policy: PolicySnapshot,
        nowEpochMillis: Long,
    ): PolicyEvaluation {
        val matchingScopes = policy.scopes.filter { scope ->
            scope.capability == request.capability &&
                scope.clientId == request.clientId &&
                (scope.endpointId == null || scope.endpointId == request.endpointId)
        }

        if (matchingScopes.isEmpty()) {
            return PolicyEvaluation(PolicyDecision.DENY, "No matching capability grant")
        }

        val activeScopes = matchingScopes.filter { it.isActive(nowEpochMillis) }
        if (activeScopes.isEmpty()) {
            return PolicyEvaluation(PolicyDecision.DENY, "Capability grant is revoked or expired")
        }

        val scope = activeScopes.maxByOrNull { it.allowedRiskTier.ordinal }
            ?: return PolicyEvaluation(PolicyDecision.DENY, "No active capability grant")

        if (request.riskTier.ordinal > scope.allowedRiskTier.ordinal) {
            return PolicyEvaluation(PolicyDecision.DENY, "Requested risk tier exceeds grant")
        }

        if (policy.criticalRiskDenied && request.riskTier == RiskTier.CRITICAL) {
            return PolicyEvaluation(PolicyDecision.DENY, "Critical risk actions are disabled")
        }

        val approvalMode = scope.approvalMode
        return when {
            approvalMode == ApprovalMode.ALWAYS ->
                PolicyEvaluation(PolicyDecision.REQUIRE_APPROVAL, "Approval is required by grant", scope)
            approvalMode == ApprovalMode.NEVER ->
                PolicyEvaluation(PolicyDecision.ALLOW, "Allowed by grant", scope)
            policy.highRiskRequiresApproval && request.riskTier.ordinal >= RiskTier.HIGH.ordinal ->
                PolicyEvaluation(PolicyDecision.REQUIRE_APPROVAL, "High risk action requires approval", scope)
            policy.defaultApprovalMode == ApprovalMode.ALWAYS ->
                PolicyEvaluation(PolicyDecision.REQUIRE_APPROVAL, "Approval is required by policy", scope)
            policy.defaultApprovalMode == ApprovalMode.NEVER ->
                PolicyEvaluation(PolicyDecision.ALLOW, "Allowed by policy", scope)
            else ->
                PolicyEvaluation(PolicyDecision.ALLOW, "Allowed by grant", scope)
        }
    }
}
