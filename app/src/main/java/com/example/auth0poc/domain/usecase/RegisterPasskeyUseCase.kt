package com.example.auth0poc.domain.usecase

import com.example.auth0poc.domain.model.AuthFailure
import com.example.auth0poc.domain.model.AuthResult
import com.example.auth0poc.domain.model.AuthSession
import com.example.auth0poc.domain.port.PasskeyDeviceAuthenticator
import com.example.auth0poc.domain.repository.AuthRepository

/**
 * Orchestrates the full "sign up with a new passkey" ceremony:
 * 1. Ask Auth0 for WebAuthn creation options for this email.
 * 2. Hand those options to the device's Credential Manager to create the passkey.
 * 3. Send the resulting attestation back to Auth0 to finish sign-up and get a session.
 */
class RegisterPasskeyUseCase(
    private val repository: AuthRepository,
    private val deviceAuthenticator: PasskeyDeviceAuthenticator
) {
    suspend operator fun invoke(hostActivity: Any, email: String): AuthResult<AuthSession> {
        val optionsResult = repository.requestPasskeySignUpOptions(email.trim())
        val options = when (optionsResult) {
            is AuthResult.Success -> optionsResult.value
            is AuthResult.Failure -> return optionsResult
        }

        val ceremonyResult = deviceAuthenticator.createPasskey(hostActivity, options.publicKeyOptionsJson)
        val registrationResponseJson = ceremonyResult.getOrElse {
            return AuthResult.Failure(AuthFailure.PasskeyCeremonyCancelled(it.message ?: "unknown"))
        }

        return repository.completePasskeySignUp(options.sessionId, registrationResponseJson)
    }
}
