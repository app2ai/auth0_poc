package com.example.auth0poc.presentation.universal

import com.example.auth0poc.core.mvi.UiEffect
import com.example.auth0poc.core.mvi.UiIntent
import com.example.auth0poc.core.mvi.UiState

data class UniversalLoginState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) : UiState

sealed class UniversalLoginIntent : UiIntent {
    data class LoginClicked(val hostActivity: Any) : UniversalLoginIntent()
}

sealed class UniversalLoginEffect : UiEffect {
    data object NavigateHome : UniversalLoginEffect()
}