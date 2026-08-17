package com.example.auth0poc.presentation.login

import com.example.auth0poc.core.mvi.MviViewModel
import com.example.auth0poc.domain.model.AuthResult
import com.example.auth0poc.domain.usecase.LoginWithPasswordUseCase

class LoginViewModel(
    private val loginWithPassword: LoginWithPasswordUseCase
) : MviViewModel<LoginState, LoginIntent, LoginEffect>(LoginState()) {

    override suspend fun handleIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.EmailChanged -> setState { copy(email = intent.value, errorMessage = null) }
            is LoginIntent.PasswordChanged -> setState { copy(password = intent.value, errorMessage = null) }
            LoginIntent.SubmitClicked -> submit()
        }
    }

    private suspend fun submit() {
        setState { copy(isLoading = true, errorMessage = null) }
        when (val result = loginWithPassword(state.value.email, state.value.password)) {
            is AuthResult.Success -> {
                setState { copy(isLoading = false) }
                sendEffect(LoginEffect.NavigateHome)
            }
            is AuthResult.Failure -> setState { copy(isLoading = false, errorMessage = result.error.message) }
        }
    }
}
