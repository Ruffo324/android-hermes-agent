package com.ruffo.androidhermes.platform.endpoint

import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import org.junit.Assert.assertTrue
import org.junit.Test

class EndpointAuthorizerTest {
    private val now = Instant.parse("2026-07-11T00:00:00Z")
    private val clock = Clock.fixed(now, ZoneOffset.UTC)

    @Test(expected = IllegalArgumentException::class)
    fun endpointConfigRejectsNonLocalhostBindHosts() {
        EndpointConfig(enabled = true, bindHost = "0.0.0.0", port = 8080)
    }

    @Test
    fun authorizesUnexpiredTokenWithRequiredScope() {
        val client = PairedClient(
            id = ClientId("client-1"),
            displayName = "Local devtool",
            scopes = setOf("audit:read"),
            token = PairingToken("secret-token"),
            expiresAt = now.plusSeconds(60)
        )

        val decision = EndpointAuthorizer({ listOf(client) }, clock).authorize("secret-token", "audit:read")

        assertTrue(decision is AuthDecision.Authorized)
    }

    @Test
    fun rejectsExpiredTokens() {
        val client = PairedClient(
            id = ClientId("client-1"),
            displayName = "Local devtool",
            scopes = setOf("audit:read"),
            token = PairingToken("secret-token"),
            expiresAt = now
        )

        val decision = EndpointAuthorizer({ listOf(client) }, clock).authorize("secret-token", "audit:read")

        assertTrue(decision is AuthDecision.ExpiredToken)
    }
}
