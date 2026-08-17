package com.example.auth0poc.domain.usecase

import com.example.auth0poc.domain.model.AuthResult
import com.example.auth0poc.domain.model.AuthSession
import com.example.auth0poc.domain.repository.AuthRepository

class LoginWithPasswordUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): AuthResult<AuthSession> {
        if (email.isBlank() || password.isBlank()) {
            return AuthResult.Failure(com.example.auth0poc.domain.model.AuthFailure.InvalidCredentials("Email and password are required"))
        }
        return repository.loginWithPassword(email.trim(), password)
    }
}
