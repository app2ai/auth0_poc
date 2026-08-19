package com.example.auth0poc.domain.repository

import com.example.auth0poc.domain.model.AuthResult
import com.example.auth0poc.domain.model.AuthSession
import com.example.auth0poc.domain.model.PasskeyCeremonyOptions

/**
 * Single source of truth for everything auth-related. Use cases depend on
 * this interface, never on the Auth0 SDK directly (Dependency Inversion) -
 * [com.example.auth0poc.data.repository.AuthRepositoryImpl] is the only
 * class that imports `com.auth0.android.*`.
 */
interface AuthRepository {

    // --- Email / password (native "Login with database connection") ---
    suspend fun loginWithPassword(email: String, password: String): AuthResult<AuthSession>

    // --- Universal Login (Auth0-hosted login page, via Custom Tabs) ---
    suspend fun loginWithUniversalLogin(hostActivity: Any): AuthResult<AuthSession>

    // --- Passwordless (native two-step OTP flow) ---
    suspend fun startPasswordlessLogin(email: String): AuthResult<Unit>
    suspend fun verifyPasswordlessCode(email: String, code: String): AuthResult<AuthSession>

    // --- Passkey sign-up (native, two-step: request options from Auth0, then verify the device ceremony) ---
    suspend fun requestPasskeySignUpOptions(email: String): AuthResult<PasskeyCeremonyOptions>
    suspend fun completePasskeySignUp(sessionId: String, registrationResponseJson: String): AuthResult<AuthSession>

    // --- Passkey login (native, mirrors sign-up) ---
    suspend fun requestPasskeyLoginOptions(): AuthResult<PasskeyCeremonyOptions>
    suspend fun completePasskeyLogin(sessionId: String, authenticationResponseJson: String): AuthResult<AuthSession>

    // --- Session / biometric-gated retrieval ---
    /** Returns the locally stored session, prompting the device biometric/lock-screen gate if configured. */
    suspend fun getSessionWithBiometricGate(hostActivity: Any): AuthResult<AuthSession>
    fun hasStoredSession(): Boolean
    fun logout()
}
