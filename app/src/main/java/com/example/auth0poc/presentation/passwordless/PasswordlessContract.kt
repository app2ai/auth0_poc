package com.example.auth0poc.presentation.passwordless

import com.example.auth0poc.core.mvi.UiEffect
import com.example.auth0poc.core.mvi.UiIntent
import com.example.auth0poc.core.mvi.UiState

data class PasswordlessState(
    val email: String = "",
    val code: String = "",
    val codeSent: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) : UiState

sealed class PasswordlessIntent : UiIntent {
    data class EmailChanged(val value: String) : PasswordlessIntent()
    data class CodeChanged(val value: String) : PasswordlessIntent()
    data object SendCodeClicked : PasswordlessIntent()
    data object VerifyCodeClicked : PasswordlessIntent()
}

sealed class PasswordlessEffect : UiEffect {
    data object NavigateHome : PasswordlessEffect()
}
