package com.example.auth0poc.domain.usecase

import com.example.auth0poc.domain.model.AuthResult
import com.example.auth0poc.domain.model.AuthSession
import com.example.auth0poc.domain.repository.AuthRepository

/**
 * Retrieves the locally persisted session, subject to the device biometric /
 * lock-screen gate configured on the [AuthRepository]. Does not talk to the
 * network unless a token refresh is needed.
 */
class UnlockSessionWithBiometricUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(hostActivity: Any): AuthResult<AuthSession> =
        repository.getSessionWithBiometricGate(hostActivity)
}
