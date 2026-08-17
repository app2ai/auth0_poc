package com.example.auth0poc.domain.usecase

import com.example.auth0poc.domain.model.AuthFailure
import com.example.auth0poc.domain.model.AuthResult
import com.example.auth0poc.domain.model.AuthSession
import com.example.auth0poc.domain.port.PasskeyDeviceAuthenticator
import com.example.auth0poc.domain.repository.AuthRepository

/**
 * Orchestrates "log in with an existing passkey":
 * 1. Ask Auth0 for a WebAuthn request challenge.
 * 2. Hand it to the device's Credential Manager to retrieve the stored passkey.
 * 3. Send the signed assertion back to Auth0 to finish login and get a session.
 */
class LoginWithPasskeyUseCase(
    private val repository: AuthRepository,
    private val deviceAuthenticator: PasskeyDeviceAuthenticator
) {
    suspend operator fun invoke(hostActivity: Any): AuthResult<AuthSession> {
        val optionsResult = repository.requestPasskeyLoginOptions()
        val options = when (optionsResult) {
            is AuthResult.Success -> optionsResult.value
            is AuthResult.Failure -> return optionsResult
        }

        val ceremonyResult = deviceAuthenticator.getPasskey(hostActivity, options.publicKeyOptionsJson)
        val authenticationResponseJson = ceremonyResult.getOrElse {
            return AuthResult.Failure(AuthFailure.PasskeyCeremonyCancelled(it.message ?: "unknown"))
        }

        return repository.completePasskeyLogin(options.sessionId, authenticationResponseJson)
    }
}
