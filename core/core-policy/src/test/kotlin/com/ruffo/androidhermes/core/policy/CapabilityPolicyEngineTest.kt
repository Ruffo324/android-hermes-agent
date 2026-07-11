package com.ruffo.androidhermes.core.policy

import com.ruffo.androidhermes.core.model.ActionRequest
import com.ruffo.androidhermes.core.model.Actor
import com.ruffo.androidhermes.core.model.ApprovalMode
import com.ruffo.androidhermes.core.model.CapabilityScope
import com.ruffo.androidhermes.core.model.PolicySnapshot
import com.ruffo.androidhermes.core.model.RiskTier
import org.junit.Assert.assertEquals
import org.junit.Test

class CapabilityPolicyEngineTest {
    private val engine = CapabilityPolicyEngine()
    private val request = ActionRequest(
        id = "request-1",
        capability = "files.read",
        actor = Actor("actor-1"),
        clientId = "local-client",
        endpointId = "localhost",
    )

    @Test
    fun deniesWhenGrantIsMissing() {
        val evaluation = engine.evaluate(request, PolicySnapshot(), 1_000L)
        assertEquals(PolicyDecision.DENY, evaluation.decision)
    }

    @Test
    fun deniesRevokedOrExpiredGrant() {
        val revoked = scope().copy(revokedAtEpochMillis = 900L)
        val expired = scope().copy(expiresAtEpochMillis = 900L)

        assertEquals(PolicyDecision.DENY, engine.evaluate(request, PolicySnapshot(listOf(revoked)), 1_000L).decision)
        assertEquals(PolicyDecision.DENY, engine.evaluate(request, PolicySnapshot(listOf(expired)), 1_000L).decision)
    }

    @Test
    fun deniesEndpointAndClientMismatch() {
        assertEquals(
            PolicyDecision.DENY,
            engine.evaluate(request, PolicySnapshot(listOf(scope().copy(clientId = "other"))), 1_000L).decision,
        )
        assertEquals(
            PolicyDecision.DENY,
            engine.evaluate(request, PolicySnapshot(listOf(scope().copy(endpointId = "lan"))), 1_000L).decision,
        )
    }

    @Test
    fun allowsLowRiskWithinGrant() {
        val evaluation = engine.evaluate(request, PolicySnapshot(listOf(scope())), 1_000L)
        assertEquals(PolicyDecision.ALLOW, evaluation.decision)
    }

    @Test
    fun requiresApprovalForHighRiskWhenRiskBased() {
        val highRiskRequest = request.copy(riskTier = RiskTier.HIGH)
        val evaluation = engine.evaluate(
            highRiskRequest,
            PolicySnapshot(listOf(scope().copy(allowedRiskTier = RiskTier.HIGH))),
            1_000L,
        )
        assertEquals(PolicyDecision.REQUIRE_APPROVAL, evaluation.decision)
    }

    @Test
    fun deniesRiskAboveGrantAndCriticalByDefault() {
        assertEquals(
            PolicyDecision.DENY,
            engine.evaluate(request.copy(riskTier = RiskTier.MEDIUM), PolicySnapshot(listOf(scope())), 1_000L).decision,
        )
        assertEquals(
            PolicyDecision.DENY,
            engine.evaluate(
                request.copy(riskTier = RiskTier.CRITICAL),
                PolicySnapshot(listOf(scope().copy(allowedRiskTier = RiskTier.CRITICAL))),
                1_000L,
            ).decision,
        )
    }

    @Test
    fun honorsAlwaysAndNeverApprovalModes() {
        assertEquals(
            PolicyDecision.REQUIRE_APPROVAL,
            engine.evaluate(request, PolicySnapshot(listOf(scope().copy(approvalMode = ApprovalMode.ALWAYS))), 1_000L).decision,
        )
        assertEquals(
            PolicyDecision.ALLOW,
            engine.evaluate(
                request.copy(riskTier = RiskTier.HIGH),
                PolicySnapshot(listOf(scope().copy(allowedRiskTier = RiskTier.HIGH, approvalMode = ApprovalMode.NEVER))),
                1_000L,
            ).decision,
        )
    }

    private fun scope() = CapabilityScope(
        capability = "files.read",
        clientId = "local-client",
        endpointId = "localhost",
        allowedRiskTier = RiskTier.LOW,
    )
}
