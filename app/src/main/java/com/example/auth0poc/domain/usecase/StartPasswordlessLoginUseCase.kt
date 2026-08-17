package com.example.auth0poc.domain.usecase

import com.example.auth0poc.domain.model.AuthResult
import com.example.auth0poc.domain.repository.AuthRepository

class StartPasswordlessLoginUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String): AuthResult<Unit> = repository.startPasswordlessLogin(email.trim())
}
