package com.ruffo.androidhermes.platform.endpoint

import java.security.SecureRandom
import java.time.Clock
import java.time.Instant
import java.util.Base64

@JvmInline
value class PairingToken(val value: String)

@JvmInline
value class ClientId(val value: String)

data class EndpointConfig(
    val enabled: Boolean = false,
    val bindHost: String = LOCALHOST,
    val port: Int = 0
) {
    init {
        require(bindHost == LOCALHOST || bindHost == IPV6_LOCALHOST) { "Endpoint must be localhost-only" }
        require(port in 0..65535) { "Port must be in TCP range" }
    }

    companion object {
        const val LOCALHOST = "127.0.0.1"
        const val IPV6_LOCALHOST = "::1"
    }
}

data class PairedClient(
    val id: ClientId,
    val displayName: String,
    val scopes: Set<String>,
    val token: PairingToken,
    val expiresAt: Instant
)

sealed class AuthDecision {
    data class Authorized(val client: PairedClient) : AuthDecision()
    data object MissingToken : AuthDecision()
    data object InvalidToken : AuthDecision()
    data object ExpiredToken : AuthDecision()
    data class MissingScope(val scope: String) : AuthDecision()
}

class PairingTokenIssuer(
    private val clock: Clock = Clock.systemUTC(),
    private val random: SecureRandom = SecureRandom()
) {
    fun issue(
        displayName: String,
        scopes: Set<String>,
        ttlSeconds: Long = DEFAULT_TTL_SECONDS
    ): PairedClient {
        require(displayName.isNotBlank()) { "displayName is required" }
        require(scopes.isNotEmpty()) { "At least one scope is required" }
        require(ttlSeconds > 0) { "ttlSeconds must be positive" }
        val tokenBytes = ByteArray(32).also(random::nextBytes)
        val token = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes)
        return PairedClient(
            id = ClientId("client-${token.take(8)}"),
            displayName = displayName,
            scopes = scopes,
            token = PairingToken(token),
            expiresAt = clock.instant().plusSeconds(ttlSeconds)
        )
    }

    companion object { const val DEFAULT_TTL_SECONDS = 3600L }
}

class EndpointAuthorizer(
    private val clients: () -> Collection<PairedClient>,
    private val clock: Clock = Clock.systemUTC()
) {
    fun authorize(token: String?, requiredScope: String): AuthDecision {
        if (token.isNullOrBlank()) return AuthDecision.MissingToken
        val client = clients().firstOrNull { it.token.value == token } ?: return AuthDecision.InvalidToken
        if (!clock.instant().isBefore(client.expiresAt)) return AuthDecision.ExpiredToken
        if (requiredScope !in client.scopes) return AuthDecision.MissingScope(requiredScope)
        return AuthDecision.Authorized(client)
    }
}
