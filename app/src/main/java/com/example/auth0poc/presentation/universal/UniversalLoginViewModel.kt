package com.example.auth0poc.presentation.universal

import com.example.auth0poc.core.mvi.MviViewModel
import com.example.auth0poc.domain.model.AuthResult
import com.example.auth0poc.domain.usecase.LoginWithUniversalLoginUseCase

class UniversalLoginViewModel(
    private val loginWithUniversalLogin: LoginWithUniversalLoginUseCase
) : MviViewModel<UniversalLoginState, UniversalLoginIntent, UniversalLoginEffect>(UniversalLoginState()) {

    override suspend fun handleIntent(intent: UniversalLoginIntent) {
        when (intent) {
            is UniversalLoginIntent.LoginClicked -> login(intent.hostActivity)
        }
    }

    private suspend fun login(hostActivity: Any) {
        setState { copy(isLoading = true, errorMessage = null) }
        when (val result = loginWithUniversalLogin(hostActivity)) {
            is AuthResult.Success -> {
                setState { copy(isLoading = false) }
                sendEffect(UniversalLoginEffect.NavigateHome)
            }
            is AuthResult.Failure -> setState { copy(isLoading = false, errorMessage = result.error.message) }
        }
    }
}