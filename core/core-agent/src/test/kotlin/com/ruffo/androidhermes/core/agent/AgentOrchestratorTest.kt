package com.ruffo.androidhermes.core.agent

import com.ruffo.androidhermes.core.model.ActionRequest
import com.ruffo.androidhermes.core.model.ActionResult
import com.ruffo.androidhermes.core.model.Actor
import com.ruffo.androidhermes.core.model.ApprovalMode
import com.ruffo.androidhermes.core.model.AuditEvent
import com.ruffo.androidhermes.core.model.CapabilityScope
import com.ruffo.androidhermes.core.model.PolicySnapshot
import com.ruffo.androidhermes.core.model.RiskTier
import com.ruffo.androidhermes.core.policy.CapabilityPolicyEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentOrchestratorTest {
    private val request = ActionRequest(
        id = "request-1",
        capability = "files.read",
        actor = Actor("actor-1"),
        clientId = "local-client",
        endpointId = "localhost",
    )

    @Test
    fun executesHandlerAfterPolicyAllows() = runBlocking {
        val audits = mutableListOf<AuditEvent>()
        val orchestrator = orchestrator(audits = audits)

        val result = orchestrator.execute(request)

        assertTrue(result.success)
        assertEquals("success", audits.single().outcome)
    }

    @Test
    fun deniesBeforeHandlerWhenPolicyDenies() = runBlocking {
        val audits = mutableListOf<AuditEvent>()
        var called = false
        val orchestrator = orchestrator(
            policy = PolicySnapshot(),
            handler = object : CapabilityHandler {
                override val capability = "files.read"
                override suspend fun execute(request: ActionRequest): ActionResult {
                    called = true
                    return ActionResult.success(request.id)
                }
            },
            audits = audits,
        )

        val result = orchestrator.execute(request)

        assertFalse(result.success)
        assertFalse(called)
        assertEquals("denied", audits.single().outcome)
    }

    @Test
    fun requestsApprovalBeforeExecutingHighRiskAction() = runBlocking {
        val approvedRequest = request.copy(riskTier = RiskTier.HIGH)
        val audits = mutableListOf<AuditEvent>()
        val policy = PolicySnapshot(listOf(scope().copy(allowedRiskTier = RiskTier.HIGH)))
        val orchestrator = orchestrator(policy = policy, audits = audits, approval = true)

        val result = orchestrator.execute(approvedRequest)

        assertTrue(result.success)
        assertEquals("success", audits.single().outcome)
    }

    @Test
    fun recordsDeniedWhenApprovalIsRejected() = runBlocking {
        val rejectedRequest = request.copy(riskTier = RiskTier.HIGH)
        val audits = mutableListOf<AuditEvent>()
        val policy = PolicySnapshot(listOf(scope().copy(allowedRiskTier = RiskTier.HIGH)))
        val orchestrator = orchestrator(policy = policy, audits = audits, approval = false)

        val result = orchestrator.execute(rejectedRequest)

        assertFalse(result.success)
        assertEquals("denied", audits.single().outcome)
    }

    @Test
    fun recordsErrorWhenHandlerThrows() = runBlocking {
        val audits = mutableListOf<AuditEvent>()
        val orchestrator = orchestrator(
            audits = audits,
            handler = object : CapabilityHandler {
                override val capability = "files.read"
                override suspend fun execute(request: ActionRequest): ActionResult = error("boom")
            },
        )

        val result = orchestrator.execute(request)

        assertFalse(result.success)
        assertEquals("error", audits.single().outcome)
    }

    @Test
    fun recordsTimeoutWhenHandlerDoesNotComplete() = runBlocking {
        val audits = mutableListOf<AuditEvent>()
        val orchestrator = orchestrator(
            audits = audits,
            timeoutMillis = 1L,
            handler = object : CapabilityHandler {
                override val capability = "files.read"
                override suspend fun execute(request: ActionRequest): ActionResult {
                    delay(1_000L)
                    return ActionResult.success(request.id)
                }
            },
        )

        val result = orchestrator.execute(request)

        assertFalse(result.success)
        assertEquals("error", audits.single().outcome)
    }

    private fun orchestrator(
        policy: PolicySnapshot = PolicySnapshot(listOf(scope())),
        handler: CapabilityHandler = object : CapabilityHandler {
            override val capability = "files.read"
            override suspend fun execute(request: ActionRequest): ActionResult = ActionResult.success(request.id)
        },
        audits: MutableList<AuditEvent> = mutableListOf(),
        approval: Boolean = true,
        timeoutMillis: Long = 30_000L,
    ) = AgentOrchestrator(
        policyEngine = CapabilityPolicyEngine(),
        policySnapshotProvider = { policy },
        handlers = mapOf(handler.capability to handler),
        auditSink = object : AuditSink {
            override suspend fun record(event: AuditEvent) {
                audits += event
            }
        },
        approvalRequester = object : ApprovalRequester {
            override suspend fun requestApproval(request: ActionRequest, reason: String): Boolean = approval
        },
        clock = { 1_000L },
        timeoutMillis = timeoutMillis,
    )

    private fun scope() = CapabilityScope(
        capability = "files.read",
        clientId = "local-client",
        endpointId = "localhost",
        allowedRiskTier = RiskTier.LOW,
        approvalMode = ApprovalMode.RISK_BASED,
    )
}
