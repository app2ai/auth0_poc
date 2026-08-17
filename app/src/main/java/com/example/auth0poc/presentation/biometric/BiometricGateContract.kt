package com.example.auth0poc.presentation.biometric

import com.example.auth0poc.core.mvi.UiEffect
import com.example.auth0poc.core.mvi.UiIntent
import com.example.auth0poc.core.mvi.UiState
import com.example.auth0poc.domain.model.AuthSession

data class BiometricGateState(
    val isChecking: Boolean = true,
    val unlockedSession: AuthSession? = null,
    val errorMessage: String? = null
) : UiState

sealed class BiometricGateIntent : UiIntent {
    data class ScreenStarted(val hostActivity: Any) : BiometricGateIntent()
    data class UnlockClicked(val hostActivity: Any) : BiometricGateIntent()
}

sealed class BiometricGateEffect : UiEffect {
    data object NavigateHome : BiometricGateEffect()
    /** No stored session yet (fresh install / already logged out) - send the user to pick a login method. */
    data object NavigateToLoginChoice : BiometricGateEffect()
}
