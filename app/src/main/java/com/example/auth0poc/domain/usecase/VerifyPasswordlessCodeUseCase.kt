package com.example.auth0poc.domain.usecase

import com.example.auth0poc.domain.model.AuthResult
import com.example.auth0poc.domain.model.AuthSession
import com.example.auth0poc.domain.repository.AuthRepository

class VerifyPasswordlessCodeUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, code: String): AuthResult<AuthSession> =
        repository.verifyPasswordlessCode(email.trim(), code.trim())
}
