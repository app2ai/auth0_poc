package com.example.auth0poc.presentation.passkey

import com.example.auth0poc.core.mvi.MviViewModel
import com.example.auth0poc.domain.model.AuthResult
import com.example.auth0poc.domain.usecase.LoginWithPasskeyUseCase
import com.example.auth0poc.domain.usecase.RegisterPasskeyUseCase

class PasskeyViewModel(
    private val registerPasskey: RegisterPasskeyUseCase,
    private val loginWithPasskey: LoginWithPasskeyUseCase
) : MviViewModel<PasskeyState, PasskeyIntent, PasskeyEffect>(PasskeyState()) {

    override suspend fun handleIntent(intent: PasskeyIntent) {
        when (intent) {
            is PasskeyIntent.EmailChanged -> setState { copy(email = intent.value, errorMessage = null) }
            is PasskeyIntent.SignUpClicked -> signUp(intent.hostActivity)
            is PasskeyIntent.LoginClicked -> login(intent.hostActivity)
        }
    }

    private suspend fun signUp(hostActivity: Any) {
        setState { copy(isLoading = true, errorMessage = null) }
        when (val result = registerPasskey(hostActivity, state.value.email)) {
            is AuthResult.Success -> {
                setState { copy(isLoading = false) }
                sendEffect(PasskeyEffect.NavigateHome)
            }
            is AuthResult.Failure -> setState { copy(isLoading = false, errorMessage = result.error.message) }
        }
    }

    private suspend fun login(hostActivity: Any) {
        setState { copy(isLoading = true, errorMessage = null) }
        when (val result = loginWithPasskey(hostActivity)) {
            is AuthResult.Success -> {
                setState { copy(isLoading = false) }
                sendEffect(PasskeyEffect.NavigateHome)
            }
            is AuthResult.Failure -> setState { copy(isLoading = false, errorMessage = result.error.message) }
        }
    }
}
