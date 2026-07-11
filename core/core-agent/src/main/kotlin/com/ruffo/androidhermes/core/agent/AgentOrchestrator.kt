package com.ruffo.androidhermes.core.agent

import com.ruffo.androidhermes.core.model.ActionRequest
import com.ruffo.androidhermes.core.model.ActionResult
import com.ruffo.androidhermes.core.model.AuditEvent
import com.ruffo.androidhermes.core.model.PolicySnapshot
import com.ruffo.androidhermes.core.policy.CapabilityPolicyEngine
import com.ruffo.androidhermes.core.policy.PolicyDecision
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout

interface CapabilityHandler {
    val capability: String
    suspend fun execute(request: ActionRequest): ActionResult
}

interface AuditSink {
    suspend fun record(event: AuditEvent)
}

interface ApprovalRequester {
    suspend fun requestApproval(request: ActionRequest, reason: String): Boolean
}

class AgentOrchestrator(
    private val policyEngine: CapabilityPolicyEngine,
    private val policySnapshotProvider: () -> PolicySnapshot,
    private val handlers: Map<String, CapabilityHandler>,
    private val auditSink: AuditSink,
    private val approvalRequester: ApprovalRequester? = null,
    private val clock: () -> Long = { System.currentTimeMillis() },
    private val timeoutMillis: Long = 30_000L,
) {
    suspend fun execute(request: ActionRequest): ActionResult {
        val policy = policySnapshotProvider()
        val evaluation = policyEngine.evaluate(request, policy, clock())

        when (evaluation.decision) {
            PolicyDecision.DENY -> {
                val result = ActionResult.failure(request.id, evaluation.reason, clock())
                audit(request, "denied", evaluation.reason)
                return result
            }
            PolicyDecision.REQUIRE_APPROVAL -> {
                val approved = approvalRequester?.requestApproval(request, evaluation.reason) == true
                if (!approved) {
                    val message = "Approval required but not granted"
                    val result = ActionResult.failure(request.id, message, clock())
                    audit(request, "denied", message)
                    return result
                }
            }
            PolicyDecision.ALLOW -> Unit
        }

        val handler = handlers[request.capability]
        if (handler == null) {
            val message = "No handler registered for capability"
            val result = ActionResult.failure(request.id, message, clock())
            audit(request, "error", message)
            return result
        }

        return try {
            val result = withTimeout(timeoutMillis) { handler.execute(request) }
            audit(request, if (result.success) "success" else "error", result.message)
            result
        } catch (error: TimeoutCancellationException) {
            val message = "Action timed out"
            val result = ActionResult.failure(request.id, message, clock())
            audit(request, "error", message)
            result
        } catch (error: Exception) {
            val message = error.message ?: "Action failed"
            val result = ActionResult.failure(request.id, message, clock())
            audit(request, "error", message)
            result
        }
    }

    private suspend fun audit(request: ActionRequest, outcome: String, message: String?) {
        auditSink.record(
            AuditEvent(
                id = "${request.id}-$outcome-${clock()}",
                requestId = request.id,
                capability = request.capability,
                actor = request.actor,
                clientId = request.clientId,
                endpointId = request.endpointId,
                outcome = outcome,
                message = message,
                occurredAtEpochMillis = clock(),
            ),
        )
    }
}
