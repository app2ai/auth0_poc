package com.example.auth0poc.presentation.login

import com.example.auth0poc.core.mvi.UiEffect
import com.example.auth0poc.core.mvi.UiIntent
import com.example.auth0poc.core.mvi.UiState

data class LoginState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) : UiState

sealed class LoginIntent : UiIntent {
    data class EmailChanged(val value: String) : LoginIntent()
    data class PasswordChanged(val value: String) : LoginIntent()
    data object SubmitClicked : LoginIntent()
}

sealed class LoginEffect : UiEffect {
    data object NavigateHome : LoginEffect()
    data class ShowMessage(val message: String) : LoginEffect()
}
