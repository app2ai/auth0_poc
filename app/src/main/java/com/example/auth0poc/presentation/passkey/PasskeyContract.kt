package com.example.auth0poc.presentation.passkey

import com.example.auth0poc.core.mvi.UiEffect
import com.example.auth0poc.core.mvi.UiIntent
import com.example.auth0poc.core.mvi.UiState

data class PasskeyState(
    val email: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) : UiState

sealed class PasskeyIntent : UiIntent {
    data class EmailChanged(val value: String) : PasskeyIntent()
    data class SignUpClicked(val hostActivity: Any) : PasskeyIntent()
    data class LoginClicked(val hostActivity: Any) : PasskeyIntent()
}

sealed class PasskeyEffect : UiEffect {
    data object NavigateHome : PasskeyEffect()
}
