package com.example.auth0poc.presentation.passwordless

import com.example.auth0poc.core.mvi.MviViewModel
import com.example.auth0poc.domain.model.AuthResult
import com.example.auth0poc.domain.usecase.StartPasswordlessLoginUseCase
import com.example.auth0poc.domain.usecase.VerifyPasswordlessCodeUseCase

class PasswordlessViewModel(
    private val startPasswordlessLogin: StartPasswordlessLoginUseCase,
    private val verifyPasswordlessCode: VerifyPasswordlessCodeUseCase
) : MviViewModel<PasswordlessState, PasswordlessIntent, PasswordlessEffect>(PasswordlessState()) {

    override suspend fun handleIntent(intent: PasswordlessIntent) {
        when (intent) {
            is PasswordlessIntent.EmailChanged -> setState { copy(email = intent.value, errorMessage = null) }
            is PasswordlessIntent.CodeChanged -> setState { copy(code = intent.value, errorMessage = null) }
            PasswordlessIntent.SendCodeClicked -> sendCode()
            PasswordlessIntent.VerifyCodeClicked -> verifyCode()
        }
    }

    private suspend fun sendCode() {
        setState { copy(isLoading = true, errorMessage = null) }
        when (val result = startPasswordlessLogin(state.value.email)) {
            is AuthResult.Success -> setState { copy(isLoading = false, codeSent = true) }
            is AuthResult.Failure -> setState { copy(isLoading = false, errorMessage = result.error.message) }
        }
    }

    private suspend fun verifyCode() {
        setState { copy(isLoading = true, errorMessage = null) }
        when (val result = verifyPasswordlessCode(state.value.email, state.value.code)) {
            is AuthResult.Success -> {
                setState { copy(isLoading = false) }
                sendEffect(PasswordlessEffect.NavigateHome)
            }
            is AuthResult.Failure -> setState { copy(isLoading = false, errorMessage = result.error.message) }
        }
    }
}
