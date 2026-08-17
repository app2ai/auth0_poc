package com.example.auth0poc.domain.model

/**
 * Framework-agnostic representation of an authenticated user session.
 * The domain layer never sees Auth0's `Credentials` type directly -
 * [com.example.auth0poc.data.repository.AuthRepositoryImpl] maps to this,
 * which keeps the dependency rule intact (domain does not depend on data).
 */
data class AuthSession(
    val userId: String,
    val name: String?,
    val email: String?,
    val idToken: String,
    val accessToken: String,
    val expiresAtEpochMillis: Long
)

/** The two pieces of data needed to run a WebAuthn ceremony via Android's Credential Manager. */
data class PasskeyCeremonyOptions(
    val sessionId: String,
    val publicKeyOptionsJson: String
)

sealed class AuthFailure(val message: String) {
    data class Network(val cause: String) : AuthFailure("Network error: $cause")
    data class InvalidCredentials(val cause: String) : AuthFailure(cause)
    data class MfaRequired(val mfaToken: String) : AuthFailure("Multi-factor authentication required")
    data class PasskeyCeremonyCancelled(val cause: String) : AuthFailure("Passkey ceremony cancelled: $cause")
    data class Unknown(val cause: String) : AuthFailure(cause)
}
