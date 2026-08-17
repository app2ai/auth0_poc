package com.example.auth0poc.presentation.biometric

import com.example.auth0poc.core.mvi.MviViewModel
import com.example.auth0poc.domain.model.AuthResult
import com.example.auth0poc.domain.usecase.HasStoredSessionUseCase
import com.example.auth0poc.domain.usecase.UnlockSessionWithBiometricUseCase

/**
 * Gates access to the Home screen behind the device's biometric / lock-screen
 * prompt whenever there's a previously saved session. The actual prompt is
 * shown by Auth0's `SecureCredentialsManager` (configured in
 * [com.example.auth0poc.data.credentials.CredentialsManagerFactory]) the
 * moment [UnlockSessionWithBiometricUseCase] asks it for credentials.
 */
class BiometricGateViewModel(
    private val hasStoredSession: HasStoredSessionUseCase,
    private val unlockSessionWithBiometric: UnlockSessionWithBiometricUseCase
) : MviViewModel<BiometricGateState, BiometricGateIntent, BiometricGateEffect>(BiometricGateState()) {

    override suspend fun handleIntent(intent: BiometricGateIntent) {
        when (intent) {
            is BiometricGateIntent.ScreenStarted -> onScreenStarted(intent.hostActivity)
            is BiometricGateIntent.UnlockClicked -> unlock(intent.hostActivity)
        }
    }

    private suspend fun onScreenStarted(hostActivity: Any) {
        if (!hasStoredSession()) {
            setState { copy(isChecking = false) }
            sendEffect(BiometricGateEffect.NavigateToLoginChoice)
            return
        }
        unlock(hostActivity)
    }

    private suspend fun unlock(hostActivity: Any) {
        setState { copy(isChecking = true, errorMessage = null) }
        when (val result = unlockSessionWithBiometric(hostActivity)) {
            is AuthResult.Success -> {
                setState { copy(isChecking = false, unlockedSession = result.value) }
                sendEffect(BiometricGateEffect.NavigateHome)
            }
            is AuthResult.Failure -> setState { copy(isChecking = false, errorMessage = result.error.message) }
        }
    }
}
