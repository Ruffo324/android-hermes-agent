package com.ruffo.androidhermes.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreModelsTest {
    @Test
    fun capabilityScopeReportsActiveUntilRevokedOrExpired() {
        val active = CapabilityScope(
            capability = "files.read",
            clientId = "local",
            expiresAtEpochMillis = 2_000L,
        )

        assertTrue(active.isActive(1_000L))
        assertFalse(active.copy(revokedAtEpochMillis = 1_500L).isActive(1_600L))
        assertFalse(active.isActive(2_000L))
    }

    @Test
    fun actionResultFactoriesSetSuccessFlags() {
        assertTrue(ActionResult.success("request-1").success)
        assertFalse(ActionResult.failure("request-1", "denied").success)
    }

    @Test
    fun enumOrderIsStableForRiskComparison() {
        assertEquals(listOf(RiskTier.LOW, RiskTier.MEDIUM, RiskTier.HIGH, RiskTier.CRITICAL), RiskTier.values().toList())
        assertEquals(listOf(ApprovalMode.NEVER, ApprovalMode.RISK_BASED, ApprovalMode.ALWAYS), ApprovalMode.values().toList())
    }
}
