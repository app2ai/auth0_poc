package com.example.auth0poc.domain.usecase

import com.example.auth0poc.domain.model.AuthResult
import com.example.auth0poc.domain.model.AuthSession
import com.example.auth0poc.domain.repository.AuthRepository

class LoginWithUniversalLoginUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(hostActivity: Any): AuthResult<AuthSession> {
        return repository.loginWithUniversalLogin(hostActivity)
    }
}